"""Turns build errors, failed tests and APK sizes into notes on the GitHub run page."""
import glob
import os
import re
import xml.etree.ElementTree as ET


def note(level, title, text):
    text = text.replace("%", "%25").replace("\r", "").replace("\n", "%0A")
    print(f"::{level} title={title}::{text}")


log = open("build.log", errors="replace").read() if os.path.exists("build.log") else ""

errors = [line for line in log.splitlines() if re.match(r"^(e: |ERROR:|.*error: )", line)]
wrong = re.search(r"\* What went wrong:\n(.*?)\n\* Try:", log, re.S)
if errors:
    note("error", "Compile errors", "\n".join(dict.fromkeys(errors))[:12000])
if wrong:
    note("error", "What went wrong", wrong.group(1)[:3000])
warnings = [line for line in log.splitlines() if line.startswith("w: ")]
if warnings:
    note("warning", "Compiler warnings", "\n".join(dict.fromkeys(warnings))[:6000])

passed = 0
failures = []
for path in glob.glob("app/build/test-results/testDebugUnitTest/*.xml"):
    for case in ET.parse(path).getroot().iter("testcase"):
        failure = case.find("failure")
        if failure is None:
            passed += 1
        else:
            name = f"{case.get('classname').split('.')[-1]}: {case.get('name')}"
            failures.append(f"{name}\n{(failure.text or '')[:1100]}")
if failures:
    note("error", f"{len(failures)} failed tests", "\n\n".join(failures)[:30000])
note("notice", "Tests", f"{passed} passed, {len(failures)} failed")

for path in glob.glob("app/build/outputs/apk/*/*.apk"):
    note("notice", os.path.basename(path), f"{os.path.getsize(path) / 1e6:.2f} MB")
