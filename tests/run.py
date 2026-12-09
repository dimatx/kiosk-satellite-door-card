"""Run the fake-host tests after building the plugin with the official SDK."""
import os
from pathlib import Path
import subprocess
import tempfile

root = Path(__file__).resolve().parents[1]
sdk_jar = root / "dist" / "kiosk-plugin-sdk-1.jar"
if not sdk_jar.is_file():
    raise SystemExit("Build the plugin with the official SDK before running the tests.")

with tempfile.TemporaryDirectory(prefix="ks-door-test-") as directory:
    subprocess.run([
        "javac", "-encoding", "UTF-8", "--release", "8",
        "-cp", str(sdk_jar), "-d", directory,
        str(root / "src" / "me" / "dimatx" / "ksdoor" / "DoorPlugin.java"),
        str(root / "tests" / "DoorPluginTest.java"),
    ], check=True)
    subprocess.run([
        "java", "-ea", "-cp", os.pathsep.join((directory, str(sdk_jar))),
        "me.dimatx.ksdoor.DoorPluginTest",
    ], check=True)

print("DoorPluginTest passed")
