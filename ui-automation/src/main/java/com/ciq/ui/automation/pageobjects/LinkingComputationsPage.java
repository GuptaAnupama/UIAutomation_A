package com.ciq.ui.automation.pageobjects;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFFormulaEvaluator;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.ciq.ui.automation.constants.FrameworkConstants;
import com.ciq.ui.automation.driver.PlaywrightManager;
import com.ciq.ui.automation.exceptions.FrameworkExceptions;
import com.ciq.ui.automation.exceptions.InvalidExcelPathException;
import com.ciq.ui.automation.reports.ExtentLogger;

/**
 * Page object for the Linking Computations validation suite.
 *
 * <p>Mirrors {@link DateBlockPage}'s oracle-data pattern but reads from
 * {@code Linking_Computations.xlsx} (sheet {@code Linking}). The xlsx
 * encodes 20 scenarios, each occupying a 22-row block, exercising
 * Submittal ↔ Material ↔ Activity linking edge cases (no final deadline,
 * linked to N tasks, linked to N materials, manual date overrides, etc.).</p>
 *
 * <h3>Row math per scenario</h3>
 *
 * Given scenario number {@code S} (1-indexed, 1..20):
 * <pre>
 *   baseRow      = (S - 1) * 22 + 1
 *   plannedRow   = baseRow + 14    (Planned Dates row)
 *   projectedRow = baseRow + 16    (Projected Dates row)
 *   actualRow    = baseRow + 18    (Actual Dates row)
 *   inputRow     = baseRow + 12    (Today + SD1..SD5 + Planned Float + MD1..MD3)
 * </pre>
 *
 * <p>Columns: A=Today, B/D/F/H/J = Submittal milestone dates (SM1..SM5),
 * L/N/P/R = Material milestone dates (MM1..MM4), K = Submittal final
 * deadline, S = Material final deadline.</p>
 *
 * <p>Live-validated against {@code Linking_Computations_v.1.0.xlsx} on
 * 2026-06-05; row layout consistent across all 20 scenarios.</p>
 */
public final class LinkingComputationsPage extends BasePage {

    private static final String SHEET = "Linking";
    private static final int ROWS_PER_SCENARIO = 22;
    private static final int PLANNED_ROW_OFFSET   = 14;
    private static final int PROJECTED_ROW_OFFSET = 16;
    private static final int ACTUAL_ROW_OFFSET    = 18;
    private static final int INPUT_ROW_OFFSET     = 12;

    // ============================ PAGE LOCATORS ============================
    // Reused from DateBlockPage's pattern — the UI surface for inspecting
    // a submittal's planned/projected/actual dates is identical.
    private final String submittalTitleLink   = "//a[contains(@class,'gridIdLink')]/div[normalize-space()='%s']";
    private final String submittalPlannedDate = "(//div[@col-id='planned_next_milestone_date']//div)[2]";
    private final String submittalProjectedDate = "(//div[@col-id='projected_next_milestone_date']//div)[2]";
    private final String submittalNextDeadline = "//div[@col-id='next_planned_deadline']//div[contains(@class,'truncated-text-container truncate max-w-full w-full ')]";
    private final String materialPlannedDate = "(//div[@col-id='planned_next_milestone_date']//div)[4]";
    private final String materialProjectedDate = "(//div[@col-id='projected_next_milestone_date']//div)[4]";

    public LinkingComputationsPage() {
        this.page = PlaywrightManager.getPage();
    }

    // ============================ HIGH-LEVEL HELPERS ============================

    /** Compute the starting row of a scenario block in the xlsx (1-indexed). */
    public static int scenarioBaseRow(int scenarioNumber) {
        if (scenarioNumber < 1 || scenarioNumber > 20) {
            throw new IllegalArgumentException("Scenario must be 1..20, got " + scenarioNumber);
        }
        return (scenarioNumber - 1) * ROWS_PER_SCENARIO + 1;
    }

    /** Click the submittal whose title matches the scenario name (e.g. "Scenario1"). */
    public LinkingComputationsPage clickSubmittal(String submittalName) {
        String locator = String.format(submittalTitleLink, submittalName);
        doClick(locator, "Submittal: " + submittalName);
        ExtentLogger.pass("Opened submittal: " + submittalName, true);
        return this;
    }

    // ============================ UI READERS ============================

    public String submittalPlannedDate() {
        return getText(submittalPlannedDate);
    }

    public String submittalProjectedDate() {
        return getText(submittalProjectedDate);
    }

    public String submittalNextDeadline() {
        return getText(submittalNextDeadline);
    }

    public String materialPlannedDate() {
        return getText(materialPlannedDate);
    }

    public String materialProjectedDate() {
        return getText(materialProjectedDate);
    }

    // ============================ XLSX ORACLE READERS ============================

    /**
     * Read an expected date from the Linking_Computations xlsx for the given
     * scenario, row-offset, and column.
     *
     * @param scenarioNumber 1..20
     * @param rowOffset      one of PLANNED_ROW_OFFSET, PROJECTED_ROW_OFFSET, ACTUAL_ROW_OFFSET
     * @param colIndex       0-based column index (0=A, 1=B, ...)
     */
    public String getOracleDate(int scenarioNumber, int rowOffset, int colIndex) {
        int row = scenarioBaseRow(scenarioNumber) + rowOffset;
        return getExcelDateValue(row - 1, colIndex);
    }

    /** Convenience: get the expected Planned Date for SM1 of a scenario (col B = 1). */
    public String expectedSubmittalPlannedDate(int scenarioNumber) {
        return getOracleDate(scenarioNumber, PLANNED_ROW_OFFSET, 1);
    }

    public String expectedSubmittalProjectedDate(int scenarioNumber) {
        return getOracleDate(scenarioNumber, PROJECTED_ROW_OFFSET, 1);
    }

    public String expectedMaterialPlannedDate(int scenarioNumber) {
        return getOracleDate(scenarioNumber, PLANNED_ROW_OFFSET, 11); // col L
    }

    public String expectedMaterialProjectedDate(int scenarioNumber) {
        return getOracleDate(scenarioNumber, PROJECTED_ROW_OFFSET, 11);
    }

    // ============================ POI LOW-LEVEL READER ============================

    /**
     * Read a single cell from the Linking_Computations xlsx, re-evaluating
     * formulas. Returns date strings as "MM-dd-yyyy" (the framework's UI
     * format). Same approach as {@code DateBlockPage.getExcelDataValue}.
     */
    private String getExcelDateValue(int rowZeroBased, int colZeroBased) {
        try (FileInputStream fis = new FileInputStream(FrameworkConstants.getLinkingComputationsExcelPath());
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
            XSSFCell cell = workbook.getSheet(SHEET).getRow(rowZeroBased).getCell(colZeroBased);
            if (cell == null || cell.getCellType() == CellType.BLANK) return "";
            XSSFFormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            // For numeric/date cells, force date formatting; for others, fall back to default.
            if (cell.getCellType() == CellType.FORMULA) {
                CellType cached = cell.getCachedFormulaResultType();
                if (cached == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                    Date d = cell.getDateCellValue();
                    return new SimpleDateFormat("MM-dd-yyyy").format(d);
                }
            } else if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                Date d = cell.getDateCellValue();
                return new SimpleDateFormat("MM-dd-yyyy").format(d);
            }
            DataFormatter df = new DataFormatter();
            return df.formatCellValue(cell, evaluator).replace("/", "-");
        } catch (FileNotFoundException e) {
            throw new InvalidExcelPathException("Linking_Computations.xlsx not found at "
                + FrameworkConstants.getLinkingComputationsExcelPath());
        } catch (IOException e) {
            throw new FrameworkExceptions("I/O reading Linking_Computations.xlsx: " + e.getMessage());
        }
    }
}
