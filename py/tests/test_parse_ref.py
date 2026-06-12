import json
from ai_generator import parse_ref


# --- URL forms ---

def test_qmetry_testcase_detail_url():
    url = ("https://constructiviq.atlassian.net/jira/apps/8b7b816c-2b85-4e73-ae22-aa0e6f0407ec/"
           "53926dc7-47de-4878-9fc2-5033dde60120/TestCaseDetail/gK9bfoKkCQEjZ2/1"
           "?projectId=10000&projectKey=CIQ")
    r = parse_ref.parse(url)
    assert r.qmetry == "gK9bfoKkCQEjZ2"
    assert r.jira is None


def test_jira_browse_url():
    r = parse_ref.parse("https://constructiviq.atlassian.net/browse/CIQ-11316")
    assert r.jira == "CIQ-11316"
    assert r.qmetry is None


# --- Bare keys ---

def test_qmetry_full_key():
    r = parse_ref.parse("CIQ-TC-3370")
    assert r.qmetry == "CIQ-TC-3370"
    assert r.jira is None  # CIQ-TC-3370 must NOT match Jira regex


def test_qmetry_short_key():
    r = parse_ref.parse("automate TC-1234 please")
    assert r.qmetry == "TC-1234"
    assert r.jira is None


def test_jira_bare_key():
    r = parse_ref.parse("ticket CIQ-11316 needs automation")
    assert r.jira == "CIQ-11316"
    assert r.qmetry is None


def test_jira_does_not_steal_qmetry_key():
    # CIQ-TC-3370 contains "CIQ-" but the regex requires digits right after the dash
    r = parse_ref.parse("CIQ-TC-3370")
    assert r.jira is None
    assert r.qmetry == "CIQ-TC-3370"


# --- Both in one input ---

def test_jira_and_qmetry_in_same_input():
    r = parse_ref.parse("Cover CIQ-11316 with QMetry CIQ-TC-27")
    assert r.jira == "CIQ-11316"
    assert r.qmetry == "CIQ-TC-27"


# --- Edge cases ---

def test_empty_input_is_empty():
    assert parse_ref.parse("").is_empty()


def test_no_match_is_empty():
    r = parse_ref.parse("hello world, automate the login flow")
    assert r.is_empty()


def test_manage_testcase_url_without_specific_case_is_empty():
    # the folder/project URL has no TestCaseDetail segment and no key
    r = parse_ref.parse(
        "https://constructiviq.atlassian.net/jira/apps/8b7b816c-…/…/"
        "Manage/TestCase?projectId=10000&projectKey=CIQ"
    )
    assert r.is_empty()


# --- Output helpers ---

def test_to_flags_qmetry_only():
    r = parse_ref.ParsedRef(qmetry="gK9bfoKkCQEjZ2")
    assert r.to_flags() == "--qmetry gK9bfoKkCQEjZ2"


def test_to_flags_jira_only():
    r = parse_ref.ParsedRef(jira="CIQ-11316")
    assert r.to_flags() == "--jira CIQ-11316"


def test_to_flags_both():
    r = parse_ref.ParsedRef(jira="CIQ-11316", qmetry="CIQ-TC-27")
    assert r.to_flags() == "--jira CIQ-11316 --qmetry CIQ-TC-27"


def test_to_flags_empty():
    assert parse_ref.ParsedRef().to_flags() == ""


def test_to_dict_round_trips_via_json():
    r = parse_ref.ParsedRef(qmetry="gK9bfoKkCQEjZ2")
    parsed = json.loads(json.dumps(r.to_dict()))
    assert parsed == {"jira": None, "qmetry": "gK9bfoKkCQEjZ2", "folder": None}


def test_folder_url_extracts_folder_id():
    url = ("https://constructiviq.atlassian.net/jira/apps/x/y/Manage/TestCase"
           "?folderId=1500150&projectId=10000&projectKey=CIQ")
    r = parse_ref.parse(url)
    assert r.folder == "1500150"
    assert r.qmetry is None and r.jira is None


def test_to_flags_emits_folder_flag():
    r = parse_ref.ParsedRef(folder="1500150")
    assert r.to_flags() == "--folder 1500150"


def test_to_flags_combines_folder_with_other_refs():
    r = parse_ref.ParsedRef(jira="CIQ-11316", folder="1500150")
    # folder + jira allowed; order: jira, qmetry, folder
    assert r.to_flags() == "--jira CIQ-11316 --folder 1500150"


def test_is_empty_with_only_folder_is_false():
    assert not parse_ref.ParsedRef(folder="1500150").is_empty()
