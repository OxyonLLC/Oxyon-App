"""Build and verify the two Windows debug APKs without installing them."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
from xml.etree import ElementTree


HUB = Path(__file__).resolve().parents[1]
PROJECTS = [(HUB, "io.oxyon.hub"), (HUB / "companion-dev/android", "com.oxyon.companion")]


def verify(sdk):
    for level in (36, 37):
        with (sdk / f"platforms/android-{level}/android.jar").open("rb") as platform:
            if platform.read(2) != b"PK":
                raise ValueError(f"Invalid Android {level} platform archive")
    versions = [path for path in (sdk / "build-tools").iterdir()
                if re.fullmatch(r"\d+\.\d+\.\d+", path.name)
                and (path / "aapt.exe").is_file() and (path / "apksigner.bat").is_file()]
    if not versions:
        raise ValueError("Android Build Tools with aapt and apksigner are required")
    tools = max(versions, key=lambda path: tuple(map(int, path.name.split("."))))
    env = {**os.environ, "ANDROID_HOME": str(sdk), "ANDROID_SDK_ROOT": str(sdk)}
    for root, package in PROJECTS:
        subprocess.run([root / "gradlew.bat", "--no-daemon", ":app:assembleDebug", ":app:lintDebug"],
                       cwd=root, env=env, check=True)
        folder = root / "app/build/outputs/apk/debug"
        metadata = json.loads((folder / "output-metadata.json").read_text("utf-8"))
        if metadata["applicationId"] != package or metadata["variantName"] != "debug":
            raise ValueError(f"Unexpected output metadata for {package}")
        element, = metadata["elements"]
        apk = folder / element["outputFile"]
        if apk.resolve().parent != folder.resolve():
            raise ValueError(f"Unexpected output location for {package}")
        badging = subprocess.check_output([tools / "aapt.exe", "dump", "badging", apk],
                                          env=env, text=True, encoding="utf-8")
        if not re.search(rf"^package: name='{re.escape(package)}' ", badging, re.M) or not re.search(
                r"^application-debuggable\s*$", badging, re.M):
            raise ValueError(f"Packaged manifest failed debug identity check for {package}")
        subprocess.run([tools / "apksigner.bat", "verify", "--verbose", apk], env=env, check=True)
        issues = ElementTree.parse(root / "app/build/reports/lint-results-debug.xml").findall("issue")
        if any(issue.get("severity") in {"Fatal", "Error"} for issue in issues):
            raise ValueError(f"Lint errors for {package}")
        print(json.dumps({"package": package, "apk": str(apk), "version": element["versionName"],
                          "sha256": hashlib.sha256(apk.read_bytes()).hexdigest(),
                          "lintWarnings": sum(i.get("severity") == "Warning" for i in issues)}), flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--sdk", type=Path, default=os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT")
                        or Path(os.environ.get("LOCALAPPDATA", ".")) / "Android/Sdk")
    try:
        verify(parser.parse_args().sdk)
    except (OSError, ValueError, KeyError, subprocess.CalledProcessError) as error:
        sys.exit(f"Android build verification stopped: {error}")
