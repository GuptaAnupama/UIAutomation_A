from ai_generator.framework_index import TestGraphMeta
from ai_generator import vocab


def test_derive_unions_dedups_and_sorts():
    metas = [
        TestGraphMeta(file="P.java", class_name="ProjectPageTest",
                      page_under_test="ProjectPage", pages_touched=["LoginPage", "ProjectPage"],
                      produces=["project"]),
        TestGraphMeta(file="S.java", class_name="SubmittalsPageTest",
                      page_under_test="SubmittalsPage",
                      pages_touched=["LoginPage", "SubmittalsPage"],
                      produces=["submittal"], consumes=["project"],
                      depends_on=["ProjectPageTest"]),
    ]
    v = vocab.derive_vocabulary(metas)
    assert v.pages == ["LoginPage", "ProjectPage", "SubmittalsPage"]
    assert v.produces == ["project", "submittal"]
    assert v.consumes == ["project"]
    assert v.depends_on == ["ProjectPageTest"]
    assert v.to_dict()["pages"] == ["LoginPage", "ProjectPage", "SubmittalsPage"]


def test_derive_empty():
    v = vocab.derive_vocabulary([])
    assert v.pages == [] and v.produces == [] and v.consumes == [] and v.depends_on == []
