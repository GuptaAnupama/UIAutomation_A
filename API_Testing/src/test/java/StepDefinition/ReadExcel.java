package StepDefinition;

import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;

public class ReadExcel {

    private static Sheet sheet;

    static {
        try {
            FileInputStream fis = new FileInputStream("C:\\Users\\admin\\eclipse-workspace\\API_Testing\\src\\test\\resources\\CIQ_QA_LoginTestCasesData.xlsx");
            Workbook workbook = WorkbookFactory.create(fis);
            sheet = workbook.getSheet("Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getCellData(int rowNum, int colNum) {
        Row row = sheet.getRow(rowNum);
        Cell cell = row.getCell(colNum);
        return cell == null ? "" : cell.toString();
    }
}

