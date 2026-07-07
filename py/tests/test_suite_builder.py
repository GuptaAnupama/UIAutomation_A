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


def _write_test_source(dir_path, name, tags):
    """Write a minimal Java test file carrying the given TestSuite tags."""
    suites = ", ".join(f"TestSuite.{t}" for t in tags)
    dir_path.joinpath(f"{name}.java").write_text(
        "package com.ciq.ui.automation.testcases;\n"
        f"class {name} {{\n"
        f"  @FrameworkAnnotations(suites = {{ {suites} }})\n"
        "  void a() {}\n"
        "}\n",
        encoding="utf-8",
    )


def test_empty_suite_falls_back_to_full_suite(tmp_path):
    # Only a SANITY-tagged test exists; nothing is tagged SMOKE.
    _write_test_source(tmp_path, "FooTest", ["SANITY"])
    xml = suite_builder.build_suite(suite="SMOKE", env="QA", test_src=tmp_path)
    # No SMOKE tests -> keep older execution method: run the full suite,
    # i.e. no group filter at all so every test in the package runs.
    assert '<include name="Smoke"/>' not in xml
    assert "<groups>" not in xml
    assert "com.ciq.ui.automation.testcases" in xml


def test_non_empty_suite_keeps_group_filter(tmp_path):
    # SANITY has a tagged test -> normal group-filtered behaviour.
    _write_test_source(tmp_path, "FooTest", ["SANITY"])
    xml = suite_builder.build_suite(suite="SANITY", env="QA", test_src=tmp_path)
    assert '<include name="Sanity"/>' in xml
    assert '<include name="env-QA"/>' in xml
