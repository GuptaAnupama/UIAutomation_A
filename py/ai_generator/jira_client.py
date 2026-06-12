"""Atlassian Jira Cloud REST client.

We use Basic auth (email + API token), per Jira Cloud's official scheme.
"""
from __future__ import annotations

from dataclasses import dataclass, field
from typing import List, Optional
import requests

from ai_generator.config import JiraCredentials


class JiraError(RuntimeError): ...
class JiraNotFoundError(JiraError): ...
class JiraAuthError(JiraError): ...


@dataclass
class JiraComment:
    author: str
    body: str


@dataclass
class JiraStory:
    key: str
    summary: str
    description: str
    comments: List[JiraComment] = field(default_factory=list)
    linked_qmetry_case_ids: List[str] = field(default_factory=list)
    # Numeric Jira issue id — needed by QMetry's testcase search filter
    # `requirementIds`, which keys on the numeric id (not the issue key).
    numeric_id: Optional[int] = None


def fetch_issue(key: str, creds: JiraCredentials, tenant: str = "constructiviq") -> JiraStory:
    url = f"https://{tenant}.atlassian.net/rest/api/3/issue/{key}"
    response = requests.get(
        url,
        auth=(creds.email, creds.api_token),
        headers={"Accept": "application/json"},
        timeout=30,
    )
    if response.status_code == 404:
        raise JiraNotFoundError(f"Jira issue not found: {key}")
    if response.status_code in (401, 403):
        raise JiraAuthError(f"Jira auth failed for {key}: {response.status_code}")
    response.raise_for_status()

    data = response.json()
    fields = data.get("fields", {})
    raw_id = data.get("id")
    try:
        numeric_id = int(raw_id) if raw_id is not None else None
    except (TypeError, ValueError):
        numeric_id = None
    return JiraStory(
        key=data["key"],
        summary=fields.get("summary", ""),
        description=_extract_description_text(fields.get("description")),
        comments=_extract_comments(fields.get("comment", {})),
        linked_qmetry_case_ids=[],  # QMetry linkage discovered by qmetry_client, not Jira
        numeric_id=numeric_id,
    )


def _extract_description_text(description) -> str:
    """Jira Cloud returns description as ADF JSON. Extract a flat string."""
    if description is None:
        return ""
    if isinstance(description, str):
        return description
    parts: list[str] = []

    def _walk(node):
        if isinstance(node, dict):
            if node.get("type") == "text" and "text" in node:
                parts.append(node["text"])
            for child in node.get("content", []) or []:
                _walk(child)
        elif isinstance(node, list):
            for child in node:
                _walk(child)

    _walk(description)
    return "\n".join(parts).strip()


def _extract_comments(comment_block: dict) -> List[JiraComment]:
    result: list[JiraComment] = []
    for c in comment_block.get("comments", []) or []:
        author = c.get("author", {}).get("displayName", "unknown")
        body = c.get("body")
        if isinstance(body, dict):
            # ADF body
            extracted: list[str] = []
            def _walk(node):
                if isinstance(node, dict):
                    if node.get("type") == "text" and "text" in node:
                        extracted.append(node["text"])
                    for child in node.get("content", []) or []:
                        _walk(child)
            _walk(body)
            body_text = " ".join(extracted)
        else:
            body_text = str(body or "")
        result.append(JiraComment(author=author, body=body_text))
    return result
