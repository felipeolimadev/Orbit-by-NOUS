#!/usr/bin/env python3
"""NOUS Guard: deterministic dependency rules and advisory source diagnostics."""
import argparse
from pathlib import Path
import re
import subprocess
import sys

COORD = "com.nous:designsystem"
REGISTRY = "https://maven.pkg.github.com/felipeolimadev/Design-System-NOUS"

def scan(path, text, consumer=True):
    findings = []
    def add(rule, pattern, severity="error"):
        for match in re.finditer(pattern, text, re.M):
            findings.append((severity, rule, text.count("\n", 0, match.start()) + 1))
    if path.endswith((".gradle", ".gradle.kts")) and consumer:
        add("NousLocalDependency", r"^\s*mavenLocal\s*\(")
        add("NousLocalDependency", r'(?i)^\s*includeBuild\s*\([^\n]*(?:design.system.nous|nous.design.system)')
        add("NousLocalDependency", r'(?i)^\s*(?:implementation|api)\s*\(\s*(?:files|fileTree)\s*\([^\n]*(?:designsystem|design.system.nous)')
        add("NousDynamicDependency", r'com\.nous:(?:designsystem|backdrop):[^"\'\n]*(?:\+|latest\.|SNAPSHOT)')
        add("NousLegacyCoordinate", r'com\.felipeserver\.nous:designsystem')
        add("NousWrongRegistry", r'https://maven\.pkg\.github\.com/felipeolimadev/NOUS-DesignSystem')
    if consumer and path.endswith(".kt") and "/src/main/" in "/" + path:
        add("NousLegacyDesignSystem", r"^\s*import\s+com\.felipeserver\.nous\.designsystem\.")
        add("NousDirectHazeUsage", r"^\s*import\s+dev\.chrisbanes\.haze\.", "warning")
        if "/theme/" not in path.lower():
            add("NousHardcodedColor", r"\bColor\s*\(\s*0x[0-9a-fA-F]{6,8}\s*\)", "warning")
            add("NousHardcodedShape", r"\bRoundedCornerShape\s*\(\s*\d+\.dp\s*\)", "warning")
    return findings

def tracked(root):
    return subprocess.check_output(["git", "-C", str(root), "ls-files", "-z"], text=True).split("\0")

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("root", type=Path, nargs="?", default=Path.cwd())
    parser.add_argument("--consumer", action="store_true")
    parser.add_argument("--strict", action="store_true", help="Treat advisory migration findings as errors")
    args = parser.parse_args()
    failures = 0
    for path in tracked(args.root):
        if not path.endswith((".kt", ".gradle", ".gradle.kts")):
            continue
        f = args.root / path
        if not f.is_file():
            continue
        for severity, rule, line in scan(path, f.read_text(encoding="utf-8"), args.consumer):
            print(f"{path}:{line}: {severity}: {rule}")
            failures += severity == "error" or args.strict
    if args.consumer:
        settings = args.root / "settings.gradle.kts"
        if not settings.is_file() or REGISTRY not in settings.read_text(encoding="utf-8"):
            print("error: canonical registry not configured in settings.gradle.kts")
            failures += 1
        if not (args.root / "gradle/nous-design-system.lock.json").is_file():
            print("error: missing committed NOUS lock")
            failures += 1
    print("NOUS Guard: " + ("blocked" if failures else "passed deterministic checks"))
    return int(bool(failures))

if __name__ == "__main__":
    sys.exit(main())
