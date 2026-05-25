from ai_generator.framework_index import TestGraphMeta
from ai_generator import dependency_graph as dg
from ai_generator import impact


def _graph():
    metas = [
        TestGraphMeta(file="L.java", class_name="LoginPageTest",
                      page_under_test="LoginPage", pages_touched=["LoginPage"]),
        TestGraphMeta(file="P.java", class_name="ProjectPageTest",
                      page_under_test="ProjectPage", pages_touched=["ProjectPage"],
                      produces=["projectId"]),
        TestGraphMeta(file="S.java", class_name="SubmittalsPageTest",
                      page_under_test="SubmittalsPage", pages_touched=["SubmittalsPage"],
                      depends_on=["ProjectPageTest"], consumes=["projectId"],
                      requirement_links=["CIQ-11316"]),
    ]
    return dg.build_graph(metas)


def test_component_seed_returns_touching_tests():
    g = _graph()
    seeds = impact.resolve_seeds(g, component="LoginPage")
    assert seeds == [dg.page_id("LoginPage")]
    assert impact.impacted_tests(g, seeds) == ["LoginPageTest"]


def test_change_to_project_ripples_to_dependent_and_consumer():
    g = _graph()
    seeds = impact.resolve_seeds(g, component="ProjectPage")
    tests = impact.impacted_tests(g, seeds)
    # ProjectPageTest touches it; SubmittalsPageTest dependsOn + consumes projectId
    assert tests == ["ProjectPageTest", "SubmittalsPageTest"]


def test_jira_seed_returns_covering_tests():
    g = _graph()
    seeds = impact.resolve_seeds(g, jira="CIQ-11316")
    assert impact.impacted_tests(g, seeds) == ["SubmittalsPageTest"]


def test_changed_components_list_unions_results():
    g = _graph()
    seeds = impact.resolve_seeds(g, changed=["LoginPage", "SubmittalsPage"])
    assert impact.impacted_tests(g, seeds) == ["LoginPageTest", "SubmittalsPageTest"]


def test_unknown_component_resolves_to_no_seeds():
    g = _graph()
    assert impact.resolve_seeds(g, component="NoSuchPage") == []


def test_fuzzy_fallback_matches_page_without_page_suffix():
    g = _graph()
    # "Login" should still resolve to Page:LoginPage via normalization
    seeds = impact.resolve_seeds(g, component="Login")
    assert impact.impacted_tests(g, seeds) == ["LoginPageTest"]
