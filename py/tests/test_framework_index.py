from pathlib import Path
from ai_generator import framework_index


def test_parse_page_object_extracts_methods_and_log_messages(tmp_path, fixture_text):
    file = tmp_path / "SamplePage.java"
    file.write_text(fixture_text("sample_pageobject.java"))

    methods = framework_index.parse_java_file(file)

    by_name = {m.name: m for m in methods}
    assert "clickLogin" in by_name
    assert "Clicked Login button" in by_name["clickLogin"].log_messages
    assert "getWelcomeText" in by_name
    assert "SamplePage" in by_name["clickLogin"].class_name


def test_build_index_walks_directory(tmp_path, fixture_text):
    (tmp_path / "SamplePage.java").write_text(fixture_text("sample_pageobject.java"))

    index = framework_index.build_index([tmp_path])

    assert any(m.name == "clickLogin" for m in index.methods)
    serialized = index.to_dict()
    assert isinstance(serialized, dict)
    assert "methods" in serialized


def test_build_index_accepts_single_file_and_empty(tmp_path, fixture_text):
    f = tmp_path / "SamplePage.java"
    f.write_text(fixture_text("sample_pageobject.java"))

    by_file = framework_index.build_index([f])
    assert any(m.name == "clickLogin" for m in by_file.methods)

    empty = framework_index.build_index([])
    assert empty.methods == []
