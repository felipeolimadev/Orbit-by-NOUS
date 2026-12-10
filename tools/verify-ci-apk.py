#!/usr/bin/env python3
"""Fail closed on stale/wrong APKs; inspect manifest and actual DEX class definitions."""
import argparse
import hashlib
import json
import pathlib
import re
import struct
import subprocess
import zipfile
import os

REQUIRED_CLASSES = {
    "Lcom/nous/customtabs/RoutingPolicy;",
    "Lcom/nous/customtabs/TabSessions;",
    "Lcom/nous/customtabs/TabLauncher;",
    "Lcom/nous/customtabs/OrbitActionActivity;",
    "Lcom/nous/customtabs/LinkChooserActivity;",
    "Lcom/nous/customtabs/ui/components/IntelligentSettingsKt;",
    "Lcom/nous/customtabs/ui/components/SitePreferencesKt;",
    "Lcom/nous/customtabs/LinkToolsActivity;",
    "Lcom/nous/customtabs/SettingsBackup;",
    "Lcom/nous/customtabs/FolioBridge;",
    "Lcom/nous/customtabs/DownloadPolicy;",
    "Lcom/nous/customtabs/OrbitLinkEngine;",
    "Lcom/nous/customtabs/LinkAnalysis;",
    "Lcom/nous/customtabs/ui/components/GettingStartedKt;",
    "Lcom/nous/customtabs/SitePresets;",
    "Lcom/nous/customtabs/ui/components/PopularSitesKt;",
    "Lcom/nous/customtabs/ui/components/AboutOrbitCardKt;",
}

def dex_symbols(data):
    if data[:4] != b"dex\n" or len(data) < 112:
        raise ValueError("Invalid DEX")
    def u32(i):
        return struct.unpack_from("<I", data, i)[0]
    count, off = u32(56), u32(60)
    strings = []
    for index in range(count):
        p = u32(off + 4 * index)
        while data[p] & 128:
            p += 1
        p += 1
        end = data.index(0, p)
        strings.append(data[p:end])
    types = [strings[u32(u32(68) + 4*i)] for i in range(u32(64))]
    classes = {types[u32(u32(100) + 32*i)] for i in range(u32(96))}
    return classes, set(strings)

def signer_fingerprints(report):
    result = {}
    # Older tools identify signers by number; newer tools may label each
    # verified signature scheme separately (for example "V2 Signer:").
    counts = re.findall(r"(?im)^\s*Number of signers:\s*(\d+)\s*$", report)
    if counts and (len(counts) != 1 or int(counts[0]) != 1):
        raise ValueError("Expected exactly one APK signer")
    for line in report.splitlines():
        match = re.fullmatch(r"\s*Signer\s+#(\d+)\s+certificate\s+SHA-?256\s+digest:\s*([0-9a-fA-F: ]+)\s*", line, re.IGNORECASE)
        if match:
            index = int(match[1])
        else:
            match = re.fullmatch(r"\s*V[1234](?:\.\d+)?\s+Signer(?:\s+#(\d+))?:\s*certificate\s+SHA-?256\s+digest:\s*([0-9a-fA-F: ]+)\s*", line, re.IGNORECASE)
            if not match:
                continue
            if counts != ["1"]:
                raise ValueError("Scheme-specific certificate requires explicit single-signer count")
            index = int(match[1] or "1")
        digest = re.sub(r"[: ]", "", match[2]).lower()
        if not re.fullmatch(r"[0-9a-f]{64}", digest):
            raise ValueError("Invalid signer certificate digest")
        if index in result and result[index] != digest:
            raise ValueError("Conflicting certificate digests across verified schemes")
        result[index] = digest
    return result

def main():
    p = argparse.ArgumentParser()
    p.add_argument("apk", type=pathlib.Path)
    p.add_argument("--commit", required=True)
    p.add_argument("--run-number", required=True, type=int)
    p.add_argument("--attempt", required=True, type=int)
    p.add_argument("--fingerprint", required=True, type=pathlib.Path)
    p.add_argument("--output", required=True, type=pathlib.Path)
    args = p.parse_args()
    tools = pathlib.Path(os.environ["ANDROID_HOME"]) / "build-tools"
    candidates = sorted((x for x in tools.iterdir() if all((x/n).is_file() for n in ("aapt","aapt2","apksigner"))), key=lambda x: tuple(int(n) for n in re.findall(r"\d+",x.name)))
    if not candidates:
        raise SystemExit("Android build tools unavailable")
    tool = candidates[-1]
    badging = subprocess.check_output([str(tool/"aapt"),"dump","badging",str(args.apk)],text=True)
    version_name = f"1.0.0-ci.{args.run_number}.{args.attempt}"
    version_code = args.run_number*1000+args.attempt
    expected = f"name='com.nous.customtabs' versionCode='{version_code}' versionName='{version_name}'"
    if expected not in badging:
        raise SystemExit("Wrong APK package/version")
    lock = json.loads(pathlib.Path("gradle/nous-design-system.lock.json").read_text())
    classes, strings = set(), set()
    with zipfile.ZipFile(args.apk) as archive:
        for name in archive.namelist():
            if re.fullmatch(r"classes(?:\d+)?\.dex",name):
                c,s=dex_symbols(archive.read(name)); classes.update(c); strings.update(s)
    if b"Lcom/nous/customtabs/OrbitHostActivity;" in classes:
        raise SystemExit("Retired Orbit Host activity found in APK")
    missing = REQUIRED_CLASSES - {x.decode("ascii",errors="ignore") for x in classes}
    if missing:
        raise SystemExit("Missing feature classes: "+", ".join(sorted(missing)))
    markers = [args.commit, lock["version"], lock["source_sha"]]
    if any(x.encode("ascii") not in strings for x in markers):
        raise SystemExit("APK provenance markers do not match source and dependency lock")
    resources = subprocess.check_output([str(tool/"aapt2"),"dump","resources",str(args.apk)],text=True)
    for resource in ("nav_home","nav_rules","nav_settings","about_orbit","warmup_title","orbit_actions_title","mode_adaptive","personalize_site","conflict_title","tools_title","backup_title","mode_native","dock_toggle","popular_sites","download_settings","lab_title","link_sheet_destination","link_sheet_original","link_sheet_clean"):
        if not re.search(r"\bstring/"+resource+r"\b",resources):
            raise SystemExit("Missing feature resource: "+resource)
    report = subprocess.check_output([str(tool/"apksigner"),"verify","--verbose","--print-certs",str(args.apk)],text=True)
    expected_fingerprint = args.fingerprint.read_text().strip().lower()
    fingerprints = signer_fingerprints(report)
    if fingerprints != {1: expected_fingerprint} or not re.fullmatch(r"[0-9a-f]{64}", expected_fingerprint):
        raise SystemExit(f"APK certificate mismatch: expected SHA-256 {expected_fingerprint}; detected {fingerprints}; recognized signer count {len(fingerprints)}")
    with args.apk.open("rb") as f:
        digest=hashlib.file_digest(f,"sha256").hexdigest()
    info={"package":"com.nous.customtabs","version_code":version_code,"version_name":version_name,"commit":args.commit,"design_system":lock,"signing_sha256":expected_fingerprint,"apk_sha256":digest,"features":sorted(REQUIRED_CLASSES),"verified":True}
    args.output.write_text(json.dumps(info,indent=2)+"\n")
    print("Verified APK package, version, DEX features, resource IDs, provenance and signing certificate")

if __name__=="__main__":
    main()
