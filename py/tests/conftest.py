from pathlib import Path
import pytest

FIXTURE_DIR = Path(__file__).parent / "fixtures"


@pytest.fixture
def fixture_text():
    """Return a callable that loads a fixture file as text."""
    def _load(name: str) -> str:
        return (FIXTURE_DIR / name).read_text(encoding="utf-8")
    return _load


@pytest.fixture
def fixture_json(fixture_text):
    """Return a callable that loads a fixture file as JSON."""
    import json
    def _load(name: str):
        return json.loads(fixture_text(name))
    return _load
