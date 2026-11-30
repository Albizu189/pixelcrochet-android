#!/usr/bin/env python3
"""Restore the byte-exact scientific cell from the verified source archive."""

from __future__ import annotations

import base64
import hashlib
import io
from pathlib import Path
import tarfile

ROOT = Path(__file__).resolve().parents[1]
ARCHIVE_SHA256 = "bd7aff44395c3a18e101b8644fcda72ce03c4a88ebf19cd88fce96e818d5d7ad"
CELL_SHA256 = "a6a5c2f9345c06f0bf152530f146a6c0ac1b69a37cf2a830d08bc2795c2a6237"
MEMBER = "app/src/main/python/original_cell.py"
TARGET = ROOT / MEMBER


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def main() -> None:
    fragments = sorted((ROOT / ".import").glob("chunk-*"))
    if not fragments:
        raise SystemExit("Missing verified source fragments in .import/")
    encoded = b"".join(part for fragment in fragments for part in fragment.read_bytes().split())
    archive = base64.b64decode(encoded, validate=True)
    if sha256(archive) != ARCHIVE_SHA256:
        raise SystemExit("Verified source archive checksum mismatch; nothing was written.")

    with tarfile.open(fileobj=io.BytesIO(archive), mode="r:xz") as bundle:
        member = next((item for item in bundle.getmembers()
                       if item.isfile() and item.name.lstrip("./") == MEMBER), None)
        if member is None:
            raise SystemExit("The verified archive does not contain original_cell.py.")
        extracted = bundle.extractfile(member)
        if extracted is None:
            raise SystemExit("Could not read original_cell.py from the verified archive.")
        source = extracted.read()

    if sha256(source) != CELL_SHA256:
        raise SystemExit("Scientific cell checksum mismatch; nothing was written.")
    if TARGET.exists() and TARGET.read_bytes() == source:
        print(f"Scientific cell verified: {CELL_SHA256}")
        return

    TARGET.parent.mkdir(parents=True, exist_ok=True)
    temporary = TARGET.with_suffix(".py.tmp")
    temporary.write_bytes(source)
    temporary.replace(TARGET)
    print(f"Scientific cell restored and verified: {CELL_SHA256}")


if __name__ == "__main__":
    main()
