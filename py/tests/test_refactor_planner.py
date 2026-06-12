from ai_generator.framework_index import MethodIndex, MethodInfo
from ai_generator.qmetry_client import QmetryCase, QmetryStep
from ai_generator import refactor_planner


def make_index():
    return MethodIndex(methods=[
        MethodInfo(
            file="LoginPage.java", class_name="LoginPage",
            name="doLogin", params="String u, String p, String s",
            body="{ ExtentLogger.pass(\"Logged in user\", true); return this; }",
            log_messages=["Logged in user"],
        ),
        MethodInfo(
            file="LoginPage.java", class_name="LoginPage",
            name="enterUsername", params="String u",
            body="{ ExtentLogger.pass(\"Entered username\", true); return this; }",
            log_messages=["Entered username"],
        ),
    ])


def test_plans_reuse_when_qmetry_step_matches_existing_log():
    case = QmetryCase(case_id="TC-1", summary="Login flow", steps=[
        QmetryStep(order=1, action="Log in to the application", expected_result="Dashboard"),
        QmetryStep(order=2, action="Enter username 'foo'", expected_result="-"),
    ])

    plan = refactor_planner.plan(case, make_index())

    # Step 1 should map to LoginPage.doLogin via "log in" -> "Logged in user"
    assert any(m.method_name == "doLogin" for m in plan.step_matches)
    # Step 2 should map to LoginPage.enterUsername via "username" overlap
    assert any(m.method_name == "enterUsername" for m in plan.step_matches)


def test_proposes_helper_extraction_when_duplicate_blocks_present():
    duplicated = "page().locator(\"x\").click();"
    index = MethodIndex(methods=[
        MethodInfo(file="P.java", class_name="P", name="a", params="",
                   body="{ " + duplicated + " " + duplicated + " }",
                   log_messages=[]),
    ])
    plan = refactor_planner.plan(QmetryCase(case_id="t", summary="", steps=[]), index, touched_class="P")
    assert plan.refactor_suggestions  # at least one proposal
