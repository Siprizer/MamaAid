"""Uses the shrunk release build on an emulated phone, the way a mother would.

Unit tests run the unshrunk code, so they cannot notice if shrinking removed something needed.
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

APP = "com.mamaaid.pregnancy"
API = sys.argv[1]
steps = []


def adb(*args):
    return subprocess.run(["adb", *args], capture_output=True, text=True, timeout=120).stdout


def nodes():
    for _ in range(8):
        adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
        text = adb("shell", "cat", "/sdcard/ui.xml")
        try:
            return list(ET.fromstring(text[text.index("<?xml"):]).iter("node"))
        except (ValueError, ET.ParseError):
            time.sleep(2)
    raise AssertionError("could not read the screen")


def find(label, scroll=True):
    for attempt in range(9):
        for node in nodes():
            if label in (node.get("text"), node.get("content-desc")):
                return node
        if scroll and attempt >= 1:
            adb("shell", "input", "swipe", "500", "1200", "500", "700", "400")
        time.sleep(1.5)
    seen = [n.get("text") or n.get("content-desc") for n in nodes()]
    raise AssertionError(f"'{label}' is not on the screen. Seen: {[s for s in seen if s][:40]}")


def see(label):
    find(label)
    steps.append(f"saw {label}")


def tap(label):
    left, top, right, bottom = map(int, re.findall(r"\d+", find(label).get("bounds")))
    adb("shell", "input", "tap", str((left + right) // 2), str((top + bottom) // 2))
    steps.append(f"tapped {label}")
    time.sleep(2)


def start():
    adb("shell", "am", "start", "-W", "-n", f"{APP}/.MainActivity")
    time.sleep(5)


def picture(name):
    data = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout
    open(f"phone-api{API}-{name}.png", "wb").write(data)


def note(level, title, text):
    print(f"::{level} title={title}::" + text.replace("%", "%25").replace("\r", "").replace("\n", "%0A"))


try:
    adb("logcat", "-c")
    start()
    see("When is your baby due?")
    picture("1-new")
    tap("Add a date")
    tap("My due date")
    tap("Next: Month")
    tap("Next: Month")
    days = [n.get("content-desc") for n in nodes() if re.match(r"^15 \w+ \d{4}$", n.get("content-desc") or "")]
    assert days, "no calendar days on the screen"
    tap(days[0])
    tap(f"Save: {days[0]}")
    see("weeks pregnant")
    tap("Luganda")
    see("wiiki z'olubuto")
    picture("2-luganda")

    adb("shell", "am", "force-stop", APP)
    start()
    see("wiiki z'olubuto")
    steps.append("dates and language survived a restart")
    tap("English")

    tap("Child")
    tap("Add birth date")
    today = [n.get("content-desc") for n in nodes() if re.match(r"^1 \w+ \d{4}$", n.get("content-desc") or "")]
    tap(today[0])
    tap(f"Save: {today[0]}")
    tap("Tuberculosis vaccine, BCG")
    adb("shell", "input", "swipe", "500", "700", "500", "1400", "300")
    see("1 of 24 vaccines given")
    picture("3-child")
    tap("Help")
    tap("Danger signs")
    see("Bleeding from the vagina")
    picture("4-danger")

    crash = [line for line in adb("logcat", "-d").splitlines() if "FATAL EXCEPTION" in line]
    assert not crash, "\n".join(crash)
    note("notice", f"Phone check, Android API {API}", "Passed\n" + "\n".join(steps))
except Exception as problem:  # report every kind of failure the same way
    picture("failed")
    log = "\n".join(line for line in adb("logcat", "-d").splitlines() if " E AndroidRuntime" in line)[:4000]
    note("error", f"Phone check, Android API {API}", f"{type(problem).__name__}: {problem}\nAfter: {steps}\n{log}")
    sys.exit(1)
