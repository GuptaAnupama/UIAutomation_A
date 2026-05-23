"""QMetry Open API client for QTM4J Cloud.

Endpoint paths are the most common QTM4J shape — adjust to your tenant's
config screen if they differ. The 5xx / 429 retry loop uses simple exponential
backoff (1s / 4s / 16s).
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


def _get(url: str, creds: QmetryCredentials, params=None) -> dict:
    backoff = [1, 4, 16]
    for i, wait in enumerate([0] + backoff):
        if wait:
            time.sleep(wait)
        resp = requests.get(
            url,
            headers={"apiKey": creds.api_key, "Accept": "application/json"},
            params=params or {},
            timeout=30,
        )
        if resp.status_code == 404:
            raise QmetryNotFoundError(f"Not found: {url}")
        if resp.status_code in (401, 403):
            raise QmetryAuthError(f"QMetry auth failed: {resp.status_code}")
        if resp.status_code == 429 and i < len(backoff):
            continue
        resp.raise_for_status()
        return resp.json()
    raise QmetryError(f"Exhausted retries for {url}")


def fetch_case(case_id: str, creds: QmetryCredentials) -> QmetryCase:
    url = f"{creds.base_url}/testcase/{case_id}"
    data = _get(url, creds)
    return _to_case(case_id, data)


def linked_cases(jira_key: str, creds: QmetryCredentials) -> List[str]:
    url = f"{creds.base_url}/linkedtestcases"
    data = _get(url, creds, params={"issueKey": jira_key})
    # Tolerant shape extraction — covers common QMetry response variants
    cases = data.get("testCases") or data.get("cases") or data.get("data") or []
    if isinstance(cases, dict):
        cases = cases.get("items") or []
    ids: list[str] = []
    for c in cases:
        if isinstance(c, dict):
            cid = c.get("key") or c.get("testCaseKey") or c.get("id")
            if cid:
                ids.append(str(cid))
    return ids


def _to_case(case_id: str, data: dict) -> QmetryCase:
    summary = data.get("summary") or data.get("name") or ""
    steps_raw = data.get("steps") or data.get("testCaseSteps") or []
    if isinstance(steps_raw, dict):
        steps_raw = steps_raw.get("items") or []
    steps: list[QmetryStep] = []
    for idx, s in enumerate(steps_raw, start=1):
        if not isinstance(s, dict):
            continue
        steps.append(QmetryStep(
            order=int(s.get("order") or idx),
            action=str(s.get("description") or s.get("action") or s.get("step") or "").strip(),
            expected_result=str(s.get("expectedResult") or s.get("expected") or "").strip(),
            data=str(s.get("inputData") or s.get("data") or "").strip(),
        ))
    return QmetryCase(case_id=str(data.get("key") or data.get("id") or case_id),
                      summary=summary, steps=steps)
