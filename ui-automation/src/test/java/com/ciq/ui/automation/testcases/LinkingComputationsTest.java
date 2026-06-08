package com.ciq.ui.automation.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.frameworkannotation.TestGraph;
import com.ciq.ui.automation.pageobjects.DashboardPage;
import com.ciq.ui.automation.pageobjects.LinkingComputationsPage;
import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;

/**
 * Validates Submittal ↔ Material ↔ Activity linking computations against
 * the {@code Linking_Computations.xlsx} oracle. Mirrors
 * {@link DateBlockTest}'s pattern: each scenario in the xlsx has a
 * correspondingly-named submittal on QA env (e.g. "Scenario1", "Scenario2"…),
 * the test opens it, reads the rendered Planned/Projected dates, and
 * compares to the formula-evaluated values from the xlsx.
 *
 * <p>One reference test is wired (TC equivalent: Scenario 1, "No final
 * deadline"). Scenarios 2–20 follow the same shape — see the commented
 * template at the end of this file and {@link LinkingComputationsPage#scenarioBaseRow(int)}
 * for the row-offset arithmetic.</p>
 */
@TestGraph(pageUnderTest = "LinkingComputationsPage",
    pagesTouched = {"LoginPage","ProjectPage","DashboardPage","LinkingComputationsPage"},
    consumes = {"project","linking-test-data"})
public final class LinkingComputationsTest extends BaseTest {

    private LinkingComputationsTest() {}

    /**
     * QMetry: Linking Scenario 1 — Submittal with no final deadline,
     * verifies the planned and projected dates render correctly.
     *
     * <p>Test data prerequisites (data row in {@code testdata.xlsx}):
     * a project (e.g. "Date-Block Scenarios v 2.1_Cloned-5" under the
     * Integration subscription, same env as the existing DateBlockTest
     * suite) containing a submittal named "Scenario1" linked per the
     * scenario description in the xlsx.</p>
     */
    @FrameworkAnnotations(author = {"Ragini"},
        category = { CategoryType.REGRESSION, CategoryType.Submittals },
        suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
    @Test(priority = 1, groups = { "UITest" })
    public void verifyLinkingScenario1(Map<String, String> data) throws InterruptedException {
        new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
        new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
        new DashboardPage().clickOnSubmittalsMenu();

        LinkingComputationsPage page = new LinkingComputationsPage();
        page.clickSubmittal("Scenario1");

        // Submittal planned/projected
        Assertions.assertThat(page.submittalPlannedDate())
            .isEqualTo(page.expectedSubmittalPlannedDate(1));
        Assertions.assertThat(page.submittalProjectedDate())
            .isEqualTo(page.expectedSubmittalProjectedDate(1));
        // Material planned/projected
        Assertions.assertThat(page.materialPlannedDate())
            .isEqualTo(page.expectedMaterialPlannedDate(1));
        Assertions.assertThat(page.materialProjectedDate())
            .isEqualTo(page.expectedMaterialProjectedDate(1));
    }

    // ============================ Scenarios 2..20 ============================
    //
    // Template (copy + change the scenario number; the row offsets resolve
    // automatically via LinkingComputationsPage.scenarioBaseRow):
    //
    //   @FrameworkAnnotations(author = {"Ragini"},
    //       category = { CategoryType.REGRESSION, CategoryType.Submittals },
    //       suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
    //   @Test(priority = N, groups = { "UITest" })
    //   public void verifyLinkingScenarioN(Map<String, String> data) throws InterruptedException {
    //       new LoginPage().doLogin(...).clickContinueBtn();
    //       new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
    //       new DashboardPage().clickOnSubmittalsMenu();
    //       LinkingComputationsPage page = new LinkingComputationsPage();
    //       page.clickSubmittal("ScenarioN");
    //       Assertions.assertThat(page.submittalPlannedDate())
    //           .isEqualTo(page.expectedSubmittalPlannedDate(N));
    //       // ... etc
    //   }
    //
    // Scenarios + their xlsx base rows (1-indexed):
    //   2  (row 23 ) — Linked to one or more tasks [S - (n)T]
    //   3  (row 45 ) — Linked to one or more materials [S - (n)M*]
    //   4  (row 67 ) — Linked to one or more empty materials
    //   5  (row 89 ) — Linked to materials and tasks
    //   6  (row 111) — Linked to materials which are linked to tasks
    //   7  (row 133) — Manual date, no links
    //   8  (row 155) — Linked to tasks + manual date
    //   9  (row 177) — Linked to materials + manual date
    //   10 (row 199) — Materials + tasks + manual date
    //   11 (row 221) — Materials → tasks chain
    //   12 (row 243) — Materials → tasks chain (variant)
    //   13 (row 265) — No final deadline (material flavour)
    //   14 (row 287) — Material linked to tasks
    //   15 (row 309) — Material linked to tasks (variant)
    //   16 (row 331) — Material linked to submittals + tasks
    //   17 (row 366) — Material manual date, no links
    //   18 (row 388) — Material linked to tasks + manual date
    //   19 (row 410) — Material linked to submittals + manual date
    //   20 (row 445) — Material linked to submittals + tasks
    //
    // Add each as a separate @Test method (matching DateBlockTest's pattern)
    // OR refactor into one parameterised method that reads the scenario
    // number from the data row — both work with the existing DataProvider.
}
