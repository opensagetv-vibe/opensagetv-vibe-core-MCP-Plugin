#!/usr/bin/env python3
"""Install/uninstall a harmless file-only fixture through stock SageTV MCP.

The fixture is never published. A saved job is polled, not resubmitted. The
script leaves evidence and the staged catalog intact if any gate fails.
"""
import argparse
import hashlib
import importlib.util
import io
import json
from pathlib import Path
import stat
import time
import zipfile
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT.parent.parent / "workspace" / ROOT.name
ID = "VibeMcpRemovalFixture"
VERSION = "0.0.1.20261224.2"
CONTENT = b"OpenSageTV Vibe MCP plugin-manager removal fixture\n"


def module(path, name):
    spec = importlib.util.spec_from_file_location(name, path)
    result = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(result)
    return result


def package():
    output = io.BytesIO()
    with zipfile.ZipFile(output, "w", zipfile.ZIP_DEFLATED) as archive:
        info = zipfile.ZipInfo("plugins/VibeMcpRemovalFixture/fixture.txt", (1980, 1, 1, 0, 0, 0))
        info.compress_type = zipfile.ZIP_DEFLATED
        info.create_system = 3
        info.external_attr = (stat.S_IFREG | 0o644) << 16
        archive.writestr(info, CONTENT)
    return output.getvalue()


def entry(location, md5):
    root = ET.Element("SageTVPlugin")
    for key, value in (
        ("Name", "Vibe MCP Removal Test Fixture"), ("Identifier", ID),
        ("Author", "OpenSageTV Vibe development"), ("CreationDate", "2026.12.24"),
        ("ModificationDate", "2026.12.24"), ("Version", VERSION),
        ("OS", "Win"), ("OS", "Linux"), ("Desktop", "false"),
        ("ServerOnly", "true"),
        ("Description", "Temporary file-only stock plugin-manager lifecycle fixture."),
        ("PluginType", "Library"),
    ):
        ET.SubElement(root, key).text = value
    payload = ET.SubElement(root, "Package")
    ET.SubElement(payload, "PackageType").text = "System"
    ET.SubElement(payload, "Location").text = location
    ET.SubElement(payload, "MD5").text = md5
    dependency = ET.SubElement(root, "Dependency")
    ET.SubElement(dependency, "core")
    ET.SubElement(dependency, "MinVersion").text = "9.2.2"
    return root


def save(report_path, report):
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("server", choices=("vibe", "windows_fixed"))
    args = parser.parse_args()
    web = ROOT.parent / "opensagetv-vibe-WebClient-Plugin"
    commission = module(web / "scripts/commission-mobile.py", "commission")
    cfg = commission.configuration(args.server)
    result = WORK / "output/results/MCP-PLUGIN-REMOVE-001" / f"{args.server}-fixture-{VERSION}.json"
    if result.exists():
        raise RuntimeError("Fixture receipt exists; inspect it before retry")
    report = {"server": args.server, "pluginId": ID, "version": VERSION,
              "passed": False, "phase": "preflight"}
    blob = package()
    report["packageSha256"] = hashlib.sha256(blob).hexdigest()
    if args.server == "vibe":
        base = "/mnt/user/appdata/sagetvopen-sagetv-server-java11-gpu/server"
        uri = "file:///opt/sagetv/server/SageTVPluginsDev.d/"
        ssh = commission.ssh(cfg)
    else:
        base = "C:/Program Files/SageTV/SageTV"
        uri = "file:///C:/Program%20Files/SageTV/SageTV/SageTVPluginsDev.d/"
        helper = module(web / "tests/windows_encoder_evidence.py", "windows_encoder_evidence")
        ssh = helper.WindowsEncoderEvidence(web, "0" * 32, server="windows_fixed").client
    try:
        activity = commission.activity(cfg)
        if not activity.get("safeToRestart") or any(activity[k] != 0 for k in
                ("recordingCount", "uiContextCount", "connectedClientCount")):
            raise RuntimeError("Activity changed; fixture refused")
        report["beforeActivity"] = {k: activity[k] for k in
                                    ("recordingCount", "uiContextCount", "connectedClientCount")}
        catalog_path = base + "/SageTVPluginsDev.xml"
        package_path = base + "/SageTVPluginsDev.d/" + ID + "-" + VERSION + ".zip"
        with ssh.open_sftp() as sftp:
            with sftp.open(catalog_path, "rb") as stream:
                original = stream.read()
            root = ET.fromstring(original, parser=ET.XMLParser(target=ET.TreeBuilder(insert_comments=True)))
            if any(x.findtext("Identifier") == ID for x in root.findall("SageTVPlugin")):
                raise RuntimeError("Fixture already in catalog; inspect previous attempt")
            try:
                sftp.lstat(package_path)
            except FileNotFoundError:
                pass
            else:
                raise RuntimeError("Fixture package already staged")
            root.append(entry(uri + Path(package_path).name, hashlib.md5(blob).hexdigest()))
            amended = ET.tostring(root, encoding="utf-8", xml_declaration=True)
            report["catalogBeforeSha256"] = hashlib.sha256(original).hexdigest()
            report["catalogWithFixtureSha256"] = hashlib.sha256(amended).hexdigest()
            with sftp.open(package_path, "wb") as stream:
                stream.set_pipelined(True)
                stream.write(blob)
            with sftp.open(package_path, "rb") as stream:
                if hashlib.sha256(stream.read()).hexdigest() != report["packageSha256"]:
                    raise RuntimeError("Fixture package differs")
            with sftp.open(catalog_path, "rb") as stream:
                if stream.read() != original:
                    raise RuntimeError("Catalog changed before fixture stage")
            with sftp.open(catalog_path, "wb") as stream:
                stream.write(amended)
        report["phase"] = "staged"
        save(result, report)
        inspect = commission.request(cfg, "/v1/control", dict(action="plugin.inspect", plugin_id=ID,
                                                          refresh="true"), mcp=True)
        if inspect.get("version") != VERSION or inspect.get("installed") or not inspect.get("compatible"):
            raise RuntimeError("Fixture catalog readback differs")
        report["phase"] = "installing"
        report["install"] = commission.request(cfg, "/v1/control", dict(action="plugin.install",
            plugin_id=ID, expected_version=VERSION, catalog_checkpoint=inspect["catalogCheckpoint"],
            confirm="true"), mcp=True)
        save(result, report)
        deadline = time.monotonic() + 120
        while not report["install"]["terminal"]:
            if time.monotonic() > deadline:
                raise RuntimeError("Install still active; poll saved job, never resubmit")
            time.sleep(1)
            report["install"] = commission.request(cfg, "/v1/control", dict(action="plugin.install_status",
                job_id=report["install"]["jobId"]), mcp=True)
            save(result, report)
        if report["install"]["phase"] != "complete":
            raise RuntimeError("Fixture install did not complete without restart")
        installed = commission.request(cfg, "/v1/control", dict(action="plugin.inspect", plugin_id=ID), mcp=True)
        if installed.get("installedVersion") != VERSION:
            raise RuntimeError("Fixture installed-version readback differs")
        report["phase"] = "uninstalling"
        report["uninstall"] = commission.request(cfg, "/v1/control", dict(action="plugin.uninstall",
            plugin_id=ID, expected_installed_version=VERSION, confirm="true"), mcp=True)
        save(result, report)
        while not report["uninstall"]["terminal"]:
            if time.monotonic() > deadline + 120:
                raise RuntimeError("Uninstall still active; poll saved job, never resubmit")
            time.sleep(1)
            report["uninstall"] = commission.request(cfg, "/v1/control", dict(action="plugin.uninstall_status",
                job_id=report["uninstall"]["jobId"]), mcp=True)
            save(result, report)
        if report["uninstall"]["phase"] != "complete":
            raise RuntimeError("Fixture uninstall needs separate restart/inspection")
        current = commission.request(cfg, "/v1/control", dict(action="plugin.inspect", plugin_id=ID), mcp=True)
        if current.get("installed"):
            raise RuntimeError("Fixture still installed")
        with ssh.open_sftp() as sftp:
            with sftp.open(catalog_path, "rb") as stream:
                live = stream.read()
            if live != amended:
                raise RuntimeError("Concurrent catalog update; leave fixture entry for review")
            with sftp.open(catalog_path, "wb") as stream:
                stream.write(original)
            with sftp.open(catalog_path, "rb") as stream:
                if stream.read() != original:
                    raise RuntimeError("Catalog restoration readback differs")
            with sftp.open(package_path, "rb") as stream:
                if hashlib.sha256(stream.read()).hexdigest() != report["packageSha256"]:
                    raise RuntimeError("Fixture package changed; refuse cleanup")
            sftp.remove(package_path)
        report["phase"] = "complete"
        report["passed"] = True
        save(result, report)
        print(json.dumps({"server": args.server, "passed": True, "receipt": str(result)}))
    except Exception as failure:
        report["error"] = str(failure)[:1000]
        save(result, report)
        raise
    finally:
        ssh.close()


if __name__ == "__main__":
    main()
