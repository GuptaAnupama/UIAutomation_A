package com.ciq.ui.automation.testcases;

@TestGraph(
    pageUnderTest = "SubmittalsPage",
    pagesTouched = {"SubmittalsPage", "DashboardPage"},
    dependsOn = {"ProjectPageTest"},
    produces = {"submittalId"},
    consumes = {"projectId"},
    requirementLinks = {"CIQ-11316"},
    precondition = "User logged in and a project exists",
    postcondition = "A submittal exists in Draft"
)
public final class SubmittalsPageTest extends AuthenticatedBaseTest {
    public void createSubmittal() {}
}
