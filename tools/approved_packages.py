"""The approved ZIP packages carry founder corrections that their old builders do not know."""
import os
from pathlib import Path


def refuse_overwrite(package) -> None:
    """Stop an old builder before it replaces an approved package and loses its validated ending."""
    if Path(package).exists() and os.environ.get("VITRINE_REBUILD_APPROVED_PACKAGE") != "1":
        raise SystemExit(
            f"APPROVED_PACKAGE_KEPT: {Path(package).name} holds validated corrections; this old builder would erase them. "
            "After a deliberate rebuild (VITRINE_REBUILD_APPROVED_PACKAGE=1), run tools/sequence_endings.py."
        )
