from ai_generator import suite_builder


def test_build_sanity_qa_includes_both_groups():
    xml = suite_builder.build_suite(suite="SANITY", env="QA")
    assert "<include name=\"Sanity\"/>" in xml
    assert "<include name=\"env-QA\"/>" in xml


def test_build_regression_no_env_only_suite_group():
    xml = suite_builder.build_suite(suite="REGRESSION", env=None)
    assert "<include name=\"Regression\"/>" in xml
    assert "env-" not in xml


def test_write_to_file(tmp_path):
    path = suite_builder.write_suite(
        out_path=tmp_path / "testng-sanity-qa.xml",
        suite="SANITY", env="QA",
    )
    text = path.read_text(encoding="utf-8")
    assert path.exists()
    assert text.startswith("<?xml")
    assert "Sanity" in text and "env-QA" in text


def test_build_suite_from_classes_lists_each_class():
    xml = suite_builder.build_suite_from_classes(["LoginPageTest", "ProjectPageTest"],
                                                 suite_name="Impact")
    assert 'name="Impact"' in xml
    assert "com.ciq.ui.automation.testcases.LoginPageTest" in xml
    assert "com.ciq.ui.automation.testcases.ProjectPageTest" in xml


def test_write_suite_from_classes(tmp_path):
    path = suite_builder.write_suite_from_classes(tmp_path / "testng-impact.xml",
                                                  ["LoginPageTest"], suite_name="Impact")
    text = path.read_text(encoding="utf-8")
    assert path.exists()
    assert text.startswith("<?xml")
    assert "LoginPageTest" in text
