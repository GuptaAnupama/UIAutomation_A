"""QMetry Test Management for Jira (QTM4J) Cloud Open API client.

Confirmed contract (2026-05-25):
- Base URL: https://qtmcloud.qmetry.com/rest/api/latest  (US; AU = syd-qtmcloud)
  stored in ~/.config/qmetry/base_url
- Auth: header `apiKey: <key>` alone authorises GET/read calls. (Jira Basic
  auth is only required for write operations.)
- A test case id is QMetry's encoded id (e.g. gK9bfoKkCQEjZ2 == CIQ-TC-27).

Read flow for one test case:
  1. GET  /testcases/{id}                         -> [ {versionNo, isLatestVersion} ]
  2. GET  /testcases/{id}/versions/{no}           -> { data: {key, summary, ...} }
  3. POST /testcases/{id}/versions/{no}/teststeps/search  body {startAt,maxResults}
                                                  -> { data: [ {seqNo, stepDetails,
                                                       testData, expectedResult} ] }
"""
from __future__ import annotations

import time
from dataclasses import dataclass, field
from typing import List
import requests

from ai_generator.config import QmetryCredentials


class QmetryError(RuntimeError): ...
class QmetryNotFoundError(QmetryError): ...
class QmetryAuthError(QmetryError): ...


@dataclass
class QmetryStep:
    order: int
    action: str
    expected_result: str
    data: str = ""


@dataclass
class QmetryCase:
    case_id: str
    summary: str
    steps: List[QmetryStep] = field(default_factory=list)
    precondition: str = ""
    postcondition: str = ""


def _request(method: str, url: str, creds: QmetryCredentials, json_body=None):
    backoff = [1, 4, 16]
    for i, wait in enumerate([0] + backoff):
        if wait:
            time.sleep(wait)
        resp = requests.request(
            method, url,
            headers={"apiKey": creds.api_key, "Accept": "application/json"},
            json=json_body,
            timeout=30,
        )
        if resp.status_code == 404:
            raise QmetryNotFoundError(f"Not found: {url}")
        if resp.status_code in (401, 403):
            raise QmetryAuthError(f"QMetry auth failed ({resp.status_code}) for {url}")
        if resp.status_code == 429 and i < len(backoff):
            continue
        resp.raise_for_status()
        return resp.json()
    raise QmetryError(f"Exhausted retries for {url}")


def _latest_version(versions: list) -> int:
    if not versions:
        return 1
    for v in versions:
        if isinstance(v, dict) and v.get("isLatestVersion"):
            return int(v.get("versionNo", 1))
    return max(int(v.get("versionNo", 1)) for v in versions if isinstance(v, dict))


def fetch_case(case_id: str, creds: QmetryCredentials) -> QmetryCase:
    """Fetch a QTM4J test case (latest version) with its steps."""
    base = creds.base_url
    versions = _request("GET", f"{base}/testcases/{case_id}", creds)
    no = _latest_version(versions if isinstance(versions, list) else [])

    detail = _request("GET", f"{base}/testcases/{case_id}/versions/{no}", creds)
    data = detail.get("data", {}) if isinstance(detail, dict) else {}
    key = data.get("key") or case_id
    summary = data.get("summary") or data.get("name") or ""
    precondition = str(data.get("precondition") or "").strip()
    postcondition = str(data.get("postcondition") or "").strip()

    steps_resp = _request(
        "POST",
        f"{base}/testcases/{case_id}/versions/{no}/teststeps/search",
        creds,
        json_body={"startAt": 0, "maxResults": 200},
    )
    steps_raw = steps_resp.get("data", []) if isinstance(steps_resp, dict) else []
    steps = [
        QmetryStep(
            order=int(s.get("seqNo") or idx),
            action=str(s.get("stepDetails") or "").strip(),
            expected_result=str(s.get("expectedResult") or "").strip(),
            data=str(s.get("testData") or "").strip(),
        )
        for idx, s in enumerate(steps_raw, start=1)
        if isinstance(s, dict)
    ]
    return QmetryCase(case_id=key, summary=summary, steps=steps,
                      precondition=precondition, postcondition=postcondition)


def list_folder_cases(folder_id: int, project_id: int, creds: QmetryCredentials,
                      *, include_child: bool = True,
                      page_size: int = 50, max_cases: int = 500) -> list[dict]:
    """List light-weight test-case rows in a QMetry folder.

    Paginates `POST /testcases/search` until `total` or `max_cases` reached.
    Returns dicts with keys: id, key, summary, is_automated.
    """
    base = creds.base_url
    start = 0
    rows: list[dict] = []
    while True:
        resp = _request(
            "POST",
            # NOTE: do NOT include `customFields` in fields= — the live API
            # rejects the body with HTTP 400 'Invalid request body' if it's
            # present (verified 2026-05-29). Custom-field values are
            # currently null on the sampled cases anyway.
            f"{base}/testcases/search?startAt={start}&maxResults={page_size}"
            "&fields=key,summary,id,isAutomated",
            creds,
            json_body={"filter": {
                "projectId": project_id,
                "folderId": folder_id,
                "withChild": include_child,
            }},
        )
        if not isinstance(resp, dict):
            break
        for raw in (resp.get("data") or []):
            if not isinstance(raw, dict):
                continue
            rows.append({
                "id": str(raw.get("id") or ""),
                "key": str(raw.get("key") or ""),
                "summary": str(raw.get("summary") or ""),
                # Live API returns the field as `automated` even when requested
                # as `isAutomated` — read both for resilience.
                "is_automated": bool(raw.get("isAutomated") or raw.get("automated")),
            })
            if len(rows) >= max_cases:
                return rows
        total = int(resp.get("total") or 0)
        start += int(resp.get("maxResults") or page_size)
        if start >= total or not (resp.get("data") or []):
            break
    return rows


def linked_cases(jira_key: str, creds: QmetryCredentials,
                 *, requirement_id: int | None = None,
                 project_id: int = 10000,
                 max_cases: int = 200) -> List[str]:
    """Discover QTM4J test cases linked to a Jira issue.

    QTM4J stores Jira linkage as "requirements" keyed by the NUMERIC Jira
    issue id (not the human-readable key). Live-verified against CIQ-10767
    on 2026-06-03 — `requirementIds` is the correct filter field for
    `POST /testcases/search`. Other names we tried (`linkedJiraIssueKeys`,
    `linkedRequirementKeys`) are silently ignored by the API and return
    every test case in the project.

    Pass `requirement_id` when known (jira_client.JiraStory.numeric_id
    carries it). Without it, this function returns an empty list because
    the issue-key->numeric-id mapping requires Jira credentials, which
    aren't available here.
    """
    if requirement_id is None:
        return []
    base = creds.base_url
    start = 0
    page_size = 50
    ids: list[str] = []
    while True:
        resp = _request(
            "POST",
            f"{base}/testcases/search?startAt={start}&maxResults={page_size}"
            "&fields=key,summary,id,isAutomated",
            creds,
            json_body={"filter": {
                "projectId": project_id,
                "requirementIds": [requirement_id],
            }},
        )
        if not isinstance(resp, dict):
            break
        for row in (resp.get("data") or []):
            if not isinstance(row, dict):
                continue
            key = row.get("key")
            if key:
                ids.append(str(key))
            if len(ids) >= max_cases:
                return ids
        total = int(resp.get("total") or 0)
        start += int(resp.get("maxResults") or page_size)
        if start >= total or not (resp.get("data") or []):
            break
    return ids
