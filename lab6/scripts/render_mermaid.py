#!/usr/bin/env python3
import base64
import json
import pathlib
import sys
import time
import urllib.request
import zlib


ROOT = pathlib.Path(__file__).resolve().parents[1]
MERMAID_DIR = ROOT / "mermaid"
OUT_DIR = ROOT / "report_assets"

DIAGRAMS = [
    "solve_overview",
    "euler",
    "improved_euler",
    "runge_kutta4",
    "runge_rule",
    "adams",
    "milne",
]


def encode_live_state(code: str) -> str:
    payload = {
        "code": code,
        "mermaid": {"theme": "default"},
        "autoSync": True,
        "updateDiagram": True,
    }
    raw = json.dumps(payload, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    compressed = zlib.compressobj(level=9, wbits=-15)
    data = compressed.compress(raw) + compressed.flush()
    encoded = base64.urlsafe_b64encode(data).decode("ascii").rstrip("=")
    return "pako:" + encoded


def encode_image_payload(code: str) -> str:
    return base64.urlsafe_b64encode(code.encode("utf-8")).decode("ascii").rstrip("=")


def fetch(url: str) -> bytes:
    request = urllib.request.Request(url, headers={"User-Agent": "codex-lab6-mermaid-render"})
    last_error = None
    for attempt in range(1, 5):
        try:
            with urllib.request.urlopen(request, timeout=180) as response:
                body = response.read()
            if len(body) < 1000:
                raise RuntimeError(f"unexpectedly small response for {url}: {len(body)} bytes")
            return body
        except Exception as error:
            last_error = error
            if attempt < 4:
                time.sleep(2 * attempt)
    raise RuntimeError(f"failed to fetch {url}") from last_error


def main() -> int:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    links = []
    for name in DIAGRAMS:
        source = MERMAID_DIR / f"{name}.mmd"
        code = source.read_text(encoding="utf-8")
        live_state = encode_live_state(code)
        image_payload = encode_image_payload(code)
        edit_url = f"https://mermaid.live/edit#{live_state}"
        png_url = f"https://mermaid.ink/img/{image_payload}?type=png"
        target = OUT_DIR / f"{name}.png"
        target.write_bytes(fetch(png_url))
        links.append(edit_url)
        print(f"saved {target}")

    (MERMAID_DIR / "links.txt").write_text("\n".join(links) + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
