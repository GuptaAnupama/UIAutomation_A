from ai_generator import framework_index


def test_parse_testgraph_extracts_all_fields(tmp_path, fixture_text):
    f = tmp_path / "SubmittalsPageTest.java"
    f.write_text(fixture_text("sample_testgraph.java"))

    metas = framework_index.parse_testgraph_file(f)

    assert len(metas) == 1
    m = metas[0]
    assert m.class_name == "SubmittalsPageTest"
    assert m.page_under_test == "SubmittalsPage"
    assert m.pages_touched == ["SubmittalsPage", "DashboardPage"]
    assert m.depends_on == ["ProjectPageTest"]
    assert m.produces == ["submittalId"]
    assert m.consumes == ["projectId"]
    assert m.requirement_links == ["CIQ-11316"]
    assert "logged in" in m.precondition
    assert "Draft" in m.postcondition


def test_build_testgraph_index_walks_directory(tmp_path, fixture_text):
    (tmp_path / "SubmittalsPageTest.java").write_text(fixture_text("sample_testgraph.java"))
    metas = framework_index.build_testgraph_index([tmp_path])
    assert any(m.class_name == "SubmittalsPageTest" for m in metas)


def test_parse_testgraph_file_without_annotation_returns_empty(tmp_path):
    f = tmp_path / "Plain.java"
    f.write_text("package x;\npublic class Plain { void a() {} }\n")
    assert framework_index.parse_testgraph_file(f) == []
