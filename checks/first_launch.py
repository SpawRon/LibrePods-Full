"""Smoke-test a fresh install on a disposable GitHub Actions emulator."""
import os
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "io.github.spawron.librepods.full"
ACTIVITY = "me.kavishdevar.librepods.MainActivity"
SCREENS = Path("screenshots")


def adb(*args):
    return subprocess.check_output(["adb", *map(str, args)], timeout=40)


def shell(*args):
    return adb("shell", *args).decode().strip()


def capture(name):
    (SCREENS / f"{name}.png").write_bytes(adb("exec-out", "screencap", "-p"))


def nodes():
    for attempt in range(4):
        shell("uiautomator", "dump", "/sdcard/screen.xml")
        try:
            tree = ET.fromstring(adb("exec-out", "cat", "/sdcard/screen.xml"))
            return [node.attrib for node in tree.iter("node")]
        except (ET.ParseError, subprocess.CalledProcessError):
            time.sleep(1)
    raise RuntimeError("Android did not return UI bounds")


def locate(label, scroll=False):
    for _ in range(16 if scroll else 4):
        items = nodes()
        for item in items:
            if label not in (item.get("text"), item.get("content-desc")):
                continue
            left, top, right, bottom = map(int, re.findall(r"-?\d+", item["bounds"]))
            if right > left and bottom > top:
                return (left + right) // 2, (top + bottom) // 2
        if scroll:
            shell("input", "swipe", 510, 1870, 510, 640, 360)
        time.sleep(0.9)
    raise AssertionError((label, [x["text"][:70] for x in items if x.get("text")]))


def tap(label, scroll=False):
    shell("input", "tap", *locate(label, scroll))
    time.sleep(1.6)


def launch():
    print(shell("am", "start", "-W", "-n", f"{PACKAGE}/{ACTIVITY}"))
    time.sleep(3)


if os.environ.get("GITHUB_ACTIONS") != "true" or not shell("getprop", "ro.kernel.qemu") == "1":
    raise RuntimeError("Requires the disposable CI emulator")
SCREENS.mkdir(exist_ok=True)
try:
    shell("cmd", "uimode", "night", "yes")
    shell("cmd", "locale", "set-app-locales", PACKAGE, "--user", 0, "--locales", "ru-RU")
    for permission in ("CONNECT", "SCAN", "ADVERTISE"):
        shell("pm", "grant", PACKAGE, "android.permission.BLUETOOTH_" + permission)
    launch()
    locate("LibrePods")
    capture("01-welcome")
    tap("Далее")
    locate("Политика конфиденциальности")
    capture("02-privacy")
    shell("input", "keyevent", "BACK")
    time.sleep(1.5)
    tap("Далее")
    tap("Принимаю", scroll=True)
    capture("03-compatibility")
    tap("Пропустить проверку совместимости", scroll=True)
    locate("Разрешения")
    capture("04-permissions")
    tap("Далее", scroll=True)
    locate("Настройки")
    reconnect = "Нажмите, чтобы подключиться снова"
    locate(reconnect)
    assert not any(n.get("text") in ("Устранение неполадок", "AirPods не подключены") for n in nodes())
    capture("05-devices")
    tap(reconnect)
    assert "com.android.settings" in shell("dumpsys", "activity", "top")
    assert any(n.get("package") == "com.android.settings" for n in nodes())
    capture("05-bluetooth")
    shell("input", "keyevent", "BACK")
    time.sleep(1.5)
    locate(reconnect)
    tap("Настройки")
    locate("Обновить LibrePods")
    assert not any("Разблокировать" in n.get("text", "") for n in nodes())
    capture("06-settings")
    shell("input", "keyevent", "BACK")
    time.sleep(1.5)
    locate("Настройки")
    shell("am", "force-stop", PACKAGE)
    launch()
    locate("Настройки")
    locate(reconnect)
    shell("cmd", "locale", "set-app-locales", PACKAGE, "--user", 0, "--locales", "en-US")
    time.sleep(2)
    locate("Tap to reconnect")
    capture("07-reconnect-en")
    assert PACKAGE not in shell("logcat", "-d", "-b", "crash")
    print("Russian setup and relaunch passed")
finally:
    capture("last")
