"""Configuration loaders for Jira/QMetry credentials and framework env URLs."""
from __future__ import annotations

import os
import re
from dataclasses import dataclass
from pathlib import Path
from typing import Optional


class MissingCredentialsError(RuntimeError):
    """Raised when required credentials are not present on disk."""


@dataclass(frozen=True)
class JiraCredentials:
    email: str
    api_token: str


@dataclass(frozen=True)
class QmetryCredentials:
    api_key: str
    base_url: str


def _config_dir() -> Path:
    return Path(os.environ.get("HOME", str(Path.home()))) / ".config"


def load_jira_credentials() -> JiraCredentials:
    jira_dir = _config_dir() / "jira"
    email_path = jira_dir / "email"
    token_path = jira_dir / "api_token"
    if not email_path.exists() or not token_path.exists():
        raise MissingCredentialsError(
            f"Expected files at ~/.config/jira/email and ~/.config/jira/api_token"
        )
    return JiraCredentials(
        email=email_path.read_text(encoding="utf-8").strip(),
        api_token=token_path.read_text(encoding="utf-8").strip(),
    )


def load_qmetry_credentials() -> QmetryCredentials:
    qm_dir = _config_dir() / "qmetry"
    key_path = qm_dir / "api_key"
    base_path = qm_dir / "base_url"
    if not key_path.exists() or not base_path.exists():
        raise MissingCredentialsError(
            f"Expected files at ~/.config/qmetry/api_key and ~/.config/qmetry/base_url"
        )
    return QmetryCredentials(
        api_key=key_path.read_text(encoding="utf-8").strip(),
        base_url=base_path.read_text(encoding="utf-8").strip().rstrip("/"),
    )


REPO_ROOT = Path(__file__).resolve().parents[2]
URL_CONSTANTS = REPO_ROOT / "ui-automation/src/main/java/com/ciq/ui/automation/constants/URLConstants.java"


CONFIG_PROPERTIES = REPO_ROOT / "ui-automation/src/test/resources/Config/config.properties"


def read_automation_dev_env() -> Optional[str]:
    """Return the `automation_dev_env` value from config.properties (upper-cased),
    or None if absent. Used when `--env` is not passed to the CLI.
    """
    if not CONFIG_PROPERTIES.exists():
        return None
    for line in CONFIG_PROPERTIES.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#") or line.startswith("!"):
            continue
        if "=" not in line:
            continue
        k, v = line.split("=", 1)
        if k.strip() == "automation_dev_env":
            v = v.strip().strip('"').strip("'")
            return v.upper() or None
    return None


def resolve_env_url(env: str) -> str:
    """Grep URLConstants.java for a string literal matching the env name.

    Falls back to a known-default mapping if no match found.
    """
    defaults = {
        "DEMO": "https://demo.constructiviq.com",
        "QA":   "https://qa.constructiviq.com",
        "PERF": "https://perf.constructiviq.com",
        "PROD": "https://app.constructiviq.com",
    }
    if URL_CONSTANTS.exists():
        text = URL_CONSTANTS.read_text(encoding="utf-8")
        # Look for lines like:  String QA_URL = "https://qa.constructiviq.com";
        pattern = rf'(?i){re.escape(env)}[A-Z_]*_URL\s*=\s*"([^"]+)"'
        m = re.search(pattern, text)
        if m:
            return m.group(1)
    if env.upper() not in defaults:
        raise ValueError(f"Unknown env: {env}")
    return defaults[env.upper()]
