from ai_generator import context_pack
from ai_generator.jira_client import JiraStory, JiraComment
from ai_generator.qmetry_client import QmetryCase, QmetryStep
from ai_generator.framework_index import MethodIndex, MethodInfo
from ai_generator.refactor_planner import RefactorPlan, StepMatch


def test_renders_prompt_with_jira_story_and_qmetry_steps(tmp_path):
    story = JiraStory(
        key="CIQ-11316", summary="Sample story",
        description="As a user I want X", comments=[JiraComment(author="A", body="ok")],
    )
    cases = [QmetryCase(case_id="TC-1", summary="Login", steps=[
        QmetryStep(order=1, action="Log in", expected_result="Dashboard"),
    ])]
    index = MethodIndex(methods=[
        MethodInfo(file="LoginPage.java", class_name="LoginPage",
                   name="doLogin", params="String u,String p,String s",
                   body="{}", log_messages=["Logged in user"]),
    ])
    plan = RefactorPlan(step_matches=[StepMatch(
        step_order=1, step_action="Log in",
        method_name="doLogin", method_class="LoginPage", score=0.5,
    )])

    out_dir = context_pack.write_pack(
        out_root=tmp_path,
        key="CIQ-11316",
        env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=story,
        qmetry_cases=cases,
        index=index,
        refactor_plan=plan,
        requires_login=True,
    )

    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "CIQ-11316" in prompt
    assert "Sample story" in prompt
    assert "TC-1" in prompt
    assert "qa.constructiviq.com" in prompt
    # methods are grouped by class: a "**LoginPage**" header + "doLogin" entry
    assert "LoginPage" in prompt
    assert "doLogin" in prompt
    assert "AuthenticatedBaseTest" in prompt
    # @TestGraph generation instruction is present
    assert "@TestGraph" in prompt
    # requirementLinks pre-filled with the Jira key when --jira used
    assert "CIQ-11316" in prompt

    # Structured files
    assert (out_dir / "framework-index.json").exists()
    assert (out_dir / "qmetry-steps.md").exists()
    assert (out_dir / "jira-story.md").exists()


def test_omits_jira_story_section_when_absent(tmp_path):
    cases = [QmetryCase(case_id="TC-1", summary="x", steps=[])]
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None,
        qmetry_cases=cases,
        index=MethodIndex(),
        refactor_plan=RefactorPlan(),
        requires_login=False,
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "Jira Story" not in prompt
    assert not (out_dir / "jira-story.md").exists()
    assert (out_dir / "qmetry-steps.md").exists()


def test_manual_scope_omits_inventory_and_adds_manual_block(tmp_path):
    from ai_generator.qmetry_client import QmetryCase, QmetryStep
    from ai_generator.framework_index import MethodIndex
    from ai_generator.refactor_planner import RefactorPlan
    cases = [QmetryCase(case_id="TC-1", summary="x",
                        steps=[QmetryStep(order=1, action="do", expected_result="ok")])]
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None, qmetry_cases=cases,
        index=MethodIndex(), refactor_plan=RefactorPlan(),
        requires_login=False, scope="manual",
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "**Scope:** manual" in prompt
    assert "ask the developer" in prompt.lower()
    assert "Reuse First" not in prompt  # inventory section suppressed in manual mode


def test_confirm_mapping_block_present_in_all_modes(tmp_path):
    from ai_generator.qmetry_client import QmetryCase
    from ai_generator.framework_index import MethodIndex
    from ai_generator.refactor_planner import RefactorPlan
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None, qmetry_cases=[QmetryCase(case_id="TC-1", summary="x", steps=[])],
        index=MethodIndex(), refactor_plan=RefactorPlan(),
        requires_login=False, scope="framework",
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "Confirm the mapping" in prompt


def test_graph_metadata_section_renders_prefill_and_vocab(tmp_path):
    from ai_generator.qmetry_client import QmetryCase
    from ai_generator.framework_index import MethodIndex
    from ai_generator.refactor_planner import RefactorPlan
    from ai_generator.vocab import Vocabulary
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None, qmetry_cases=[QmetryCase(case_id="TC-1", summary="x", steps=[])],
        index=MethodIndex(), refactor_plan=RefactorPlan(),
        requires_login=False, scope="framework",
        prefilled_page="DashboardPage",
        prefilled_requirements=["CIQ-3370"],
        vocab=Vocabulary(pages=["LoginPage"], produces=["project"],
                         consumes=["project"], depends_on=[]),
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "Graph metadata for @TestGraph" in prompt
    assert "DashboardPage" in prompt           # pre-filled page
    assert "CIQ-3370" in prompt                # pre-filled requirement
    assert "Produces?" in prompt and "Consumes?" in prompt
    assert "project" in prompt                 # vocab suggestion


def test_graph_metadata_renders_with_empty_vocab(tmp_path):
    from ai_generator.qmetry_client import QmetryCase
    from ai_generator.framework_index import MethodIndex
    from ai_generator.refactor_planner import RefactorPlan
    out_dir = context_pack.write_pack(
        out_root=tmp_path, key="TC-1", env="QA",
        env_url="https://qa.constructiviq.com",
        jira_story=None, qmetry_cases=[QmetryCase(case_id="TC-1", summary="x", steps=[])],
        index=MethodIndex(), refactor_plan=RefactorPlan(),
        requires_login=False, scope="manual",
    )
    prompt = (out_dir / "prompt.md").read_text(encoding="utf-8")
    assert "Produces?" in prompt
    assert "(none yet)" in prompt              # empty vocab still asks
