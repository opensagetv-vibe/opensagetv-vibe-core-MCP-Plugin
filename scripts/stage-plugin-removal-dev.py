#!/usr/bin/env python3
"""Stage the current MCP JAR as a normal SageTV development-catalog update.

This prepares catalog input only. Installation and restart remain separate,
activity-guarded SageTV plugin-manager operations. Never writes installed JARs.
"""
import argparse
import hashlib
import importlib.util
import json
import stat
from pathlib import Path
import xml.etree.ElementTree as ET


ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT.parent.parent / "workspace" / ROOT.name
PLUGIN = "OpenSageTVVibeCoreMCPPlugin"


def load(path, name):
    spec = importlib.util.spec_from_file_location(name, path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def stage(sftp, catalog_path, package_dir, package_uri, version, payload, receipt):
    if not stat.S_ISREG(sftp.lstat(catalog_path).st_mode):
        raise RuntimeError("Development catalog is not a regular file")
    if not stat.S_ISDIR(sftp.lstat(package_dir).st_mode):
        raise RuntimeError("Development package directory is not a directory")
    with sftp.open(catalog_path, "rb") as stream:
        original = stream.read()
    root = ET.fromstring(original, parser=ET.XMLParser(target=ET.TreeBuilder(insert_comments=True)))
    entries = [entry for entry in root.findall("SageTVPlugin")
               if entry.findtext("Identifier") == PLUGIN]
    if len(entries) != 1 or len(entries[0].findall("Package")) != 1:
        raise RuntimeError("Expected exactly one MCP development descriptor and package")
    entry = entries[0]
    if entry.findtext("PluginType") != "Standard" or entry.findtext("Version") == version:
        raise RuntimeError("Unexpected MCP descriptor or version already staged")
    package = entry.find("Package")
    if package.findtext("PackageType") != "JAR":
        raise RuntimeError("Expected only a SageTV JAR package")
    filename = f"{PLUGIN}-jar-{version}.zip"
    destination = package_dir + "/" + filename
    try:
        sftp.lstat(destination)
    except FileNotFoundError:
        pass
    else:
        raise RuntimeError("Package target exists; inspect previous attempt")
    entry.find("Version").text = version
    package.find("Location").text = package_uri + filename
    package.find("MD5").text = hashlib.md5(payload).hexdigest()
    replacement = ET.tostring(root, encoding="utf-8", xml_declaration=True)
    receipt.parent.mkdir(parents=True, exist_ok=True)
    if receipt.exists():
        raise RuntimeError("Receipt exists; inspect previous attempt")
    with sftp.open(catalog_path, "rb") as stream:
        if stream.read() != original:
            raise RuntimeError("Concurrent catalog change; refuse stage")
    with sftp.open(destination, "wb") as stream:
        stream.set_pipelined(True)
        stream.write(payload)
    with sftp.open(destination, "rb") as stream:
        if hashlib.sha256(stream.read()).digest() != hashlib.sha256(payload).digest():
            raise RuntimeError("Staged package hash mismatch")
    # The original catalog is retained locally before changing remote input.
    original_path = receipt.with_suffix(".original.xml")
    original_path.write_bytes(original)
    with sftp.open(catalog_path, "rb") as stream:
        if stream.read() != original:
            raise RuntimeError("Concurrent catalog change; staged package retained")
    with sftp.open(catalog_path, "wb") as stream:
        stream.write(replacement)
    with sftp.open(catalog_path, "rb") as stream:
        if stream.read() != replacement:
            raise RuntimeError("Catalog readback mismatch; restore from saved original")
    receipt.write_text(json.dumps({
        "server": receipt.stem.split("-")[0], "pluginId": PLUGIN, "version": version,
        "packageSha256": hashlib.sha256(payload).hexdigest(),
        "catalogBeforeSha256": hashlib.sha256(original).hexdigest(),
        "catalogAfterSha256": hashlib.sha256(replacement).hexdigest(),
        "installation": "PENDING_STOCK_PLUGIN_MANAGER",
    }, indent=2) + "\n", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("server", choices=("vibe", "windows_fixed"))
    parser.add_argument("version")
    args = parser.parse_args()
    if not args.version.startswith("0.1.31.") or not all(x.isdigit() for x in args.version.split(".")):
        raise RuntimeError("Expected exact 0.1.31 development version")
    package = WORK / "output/packages/OpenSageTVVibeCoreMCPPlugin-jar-0.1.31.zip"
    payload = package.read_bytes()
    receipt = WORK / "output/results/MCP-PLUGIN-REMOVE-001" / f"{args.server}-{args.version}.json"
    web = ROOT.parent / "opensagetv-vibe-WebClient-Plugin"
    commission = load(web / "scripts/commission-mobile.py", "commission")
    cfg = commission.configuration(args.server)
    activity = commission.activity(cfg)
    if not activity.get("safeToRestart") or any(activity[k] != 0 for k in
            ("recordingCount", "uiContextCount", "connectedClientCount")):
        raise RuntimeError("Server is not independently idle")
    if args.server == "vibe":
        with commission.ssh(cfg) as ssh:
            with ssh.open_sftp() as sftp:
                base = "/mnt/user/appdata/sagetvopen-sagetv-server-java11-gpu/server"
                stage(sftp, base + "/SageTVPluginsDev.xml", base + "/SageTVPluginsDev.d",
                      "file:///opt/sagetv/server/SageTVPluginsDev.d/", args.version, payload, receipt)
    else:
        helper = load(web / "tests/windows_encoder_evidence.py", "windows_encoder_evidence")
        with helper.WindowsEncoderEvidence(web, "0" * 32, server="windows_fixed") as remote:
            with remote.client.open_sftp() as sftp:
                base = "C:/Program Files/SageTV/SageTV"
                stage(sftp, base + "/SageTVPluginsDev.xml", base + "/SageTVPluginsDev.d",
                      "file:///C:/Program%20Files/SageTV/SageTV/SageTVPluginsDev.d/",
                      args.version, payload, receipt)
    print(json.dumps({"server": args.server, "version": args.version,
                      "receipt": str(receipt), "installation": "PENDING_STOCK_PLUGIN_MANAGER"}))


if __name__ == "__main__":
    main()
