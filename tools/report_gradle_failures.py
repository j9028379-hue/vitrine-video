#!/usr/bin/env python3
"""Turn Gradle and test failures into GitHub annotations, readable without the full log."""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

lines = []
for log in map(Path, sys.argv[1:]):
    if log.is_file():
        text = log.read_text(encoding="utf-8", errors="replace").splitlines()
        lines += [l for l in text if re.match(r"e: |ERROR|error:|.*\.java:\d+: error|Missing class", l)]
        for i, l in enumerate(text):
            if "What went wrong" in l:
                lines.append(" / ".join(text[i + 1:i + 7]))
for report in Path().glob("vitrine-*/build/test-results/**/*.xml"):
    for case in ET.parse(report).getroot().iter("testcase"):
        for failure in case.findall("failure") + case.findall("error"):
            trace = [l.strip() for l in (failure.text or "").splitlines()]
            place = next((l for l in trace if "com.vitrinevideo" in l and "Test" in l), "")
            lines.append(f"{case.get('classname')}.{case.get('name')}: {trace[0] if trace else ''} {place}")
unique = list(dict.fromkeys(l[:600] for l in lines))
# GitHub keeps ten annotations per step: several failures share one.
for start in range(0, min(len(unique), 60), 6):
    print("::error::" + "%0A".join(l.replace("%", "%25") for l in unique[start:start + 6]))
print(f"{len(unique)} failure lines")
