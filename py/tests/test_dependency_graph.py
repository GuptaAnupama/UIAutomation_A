from ai_generator.framework_index import TestGraphMeta
from ai_generator import dependency_graph as dg


def _metas():
    return [
        TestGraphMeta(file="P.java", class_name="ProjectPageTest",
                      page_under_test="ProjectPage", pages_touched=["ProjectPage"],
                      produces=["projectId"]),
        TestGraphMeta(file="S.java", class_name="SubmittalsPageTest",
                      page_under_test="SubmittalsPage", pages_touched=["SubmittalsPage"],
                      depends_on=["ProjectPageTest"], consumes=["projectId"],
                      requirement_links=["CIQ-11316"]),
    ]


def test_node_id_helpers():
    assert dg.tc_id("X") == "TestCase:X"
    assert dg.page_id("LoginPage") == "Page:LoginPage"
    assert dg.req_id("CIQ-1") == "Requirement:CIQ-1"
    assert dg.node_kind("Page:LoginPage") == "Page"


def test_build_graph_creates_touches_edges():
    g = dg.build_graph(_metas())
    # ProjectPageTest depends on (touches) ProjectPage
    assert dg.page_id("ProjectPage") in g.edges[dg.tc_id("ProjectPageTest")]
    # reverse: ProjectPage's predecessors include ProjectPageTest
    assert dg.tc_id("ProjectPageTest") in g.predecessors(dg.page_id("ProjectPage"))


def test_build_graph_creates_dependson_and_data_edges():
    g = dg.build_graph(_metas())
    # SubmittalsPageTest dependsOn ProjectPageTest  (X->Y means X depends on Y)
    assert dg.tc_id("ProjectPageTest") in g.edges[dg.tc_id("SubmittalsPageTest")]
    # consumes: SubmittalsPageTest -> DataArtifact:projectId
    assert dg.data_id("projectId") in g.edges[dg.tc_id("SubmittalsPageTest")]
    # produces: DataArtifact:projectId -> ProjectPageTest (data depends on producer)
    assert dg.tc_id("ProjectPageTest") in g.edges[dg.data_id("projectId")]
    # covers: SubmittalsPageTest -> Requirement:CIQ-11316
    assert dg.req_id("CIQ-11316") in g.edges[dg.tc_id("SubmittalsPageTest")]


def test_build_graph_is_cycle_safe():
    metas = [
        TestGraphMeta(file="A.java", class_name="A", depends_on=["B"]),
        TestGraphMeta(file="B.java", class_name="B", depends_on=["A"]),
    ]
    g = dg.build_graph(metas)  # must not raise
    assert dg.tc_id("B") in g.edges[dg.tc_id("A")]
    assert dg.tc_id("A") in g.edges[dg.tc_id("B")]
