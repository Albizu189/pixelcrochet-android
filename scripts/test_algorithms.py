#!/usr/bin/env python3
"""Smoke test for the original thesis algorithm through the Android adapter."""
from pathlib import Path
import importlib.util
import json
import tempfile

import cv2
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location("runner", ROOT / "app/src/main/python/runner.py")
runner = importlib.util.module_from_spec(spec)
spec.loader.exec_module(runner)

with tempfile.TemporaryDirectory() as directory:
    work = Path(directory)
    yarn = np.full((300, 400, 3), 235, dtype=np.uint8)
    yarn[55:245, 45:190] = (45, 55, 190)
    yarn[55:245, 210:355] = (180, 85, 45)
    pattern = np.zeros((40, 40, 3), dtype=np.uint8)
    pattern[:, :20] = (40, 45, 180)
    pattern[:, 20:] = (175, 75, 40)
    yarn_path, pattern_path = work / "yarn.jpg", work / "pattern.jpg"
    cv2.imwrite(str(yarn_path), yarn)
    cv2.imwrite(str(pattern_path), pattern)
    params = {
        "colorCount": 2, "hookIndex": 3, "width": 4, "height": 4,
        "capacities": [8, 8], "roi": {"x": 20, "y": 15, "w": 360, "h": 270},
        "yarnPath": str(yarn_path), "patternPath": str(pattern_path), "workDir": str(work / "engine"),
    }
    palette = json.loads(runner.run_palette(json.dumps(params)))["palette"]
    assert len(palette) == 2
    result = json.loads(runner.run_generation(json.dumps(params)))
    assert len(result["labels"]) == 4 and len(result["labels"][0]) == 4
    assert sum(result["pixelCounts"]) == 16
    assert "Vuelta 1:" in result["instructions"]["es"]["rows"]
    assert "Row 1:" in result["instructions"]["en"]["rows"]
    assert "Diagonal 1:" in result["instructions"]["en"]["c2c"]
    assert all(value > 0 for value in result["meters"]["tapestry"])
    assert Path(result["patternPath"]).is_file()
    assert result["sourceHash"] == "a6a5c2f9345c06f0bf152530f146a6c0ac1b69a37cf2a830d08bc2795c2a6237"
    print("OK: palette, heuristic quantization, ES/EN instructions, C2C and materials")
    print("Pixels by color:", result["pixelCounts"])
    print("Tapestry meters:", result["meters"]["tapestry"])
