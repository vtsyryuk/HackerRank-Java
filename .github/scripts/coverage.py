"""Render JaCoCo counters for the GitHub Actions summary."""
from pathlib import Path
from xml.etree import ElementTree

print("## Test coverage\n")
print("| Module | Metric | Covered | Missed | Coverage |")
print("| --- | --- | ---: | ---: | ---: |")
for module in (Path("."), Path("interview-prep")):
    report = module / "build/reports/jacoco/test/jacocoTestReport.xml"
    name = module.name or "HackerRank"
    if not report.is_file():
        print(f"| {name} | Unavailable | — | — | — |")
        continue
    root = ElementTree.parse(report).getroot()
    for metric in ("LINE", "BRANCH", "INSTRUCTION"):
        counter = root.find(f"counter[@type='{metric}']")
        covered = int(counter.attrib["covered"])
        missed = int(counter.attrib["missed"])
        percentage = covered / (covered + missed)
        print(f"| {name} | {metric.title()} | {covered} | {missed} | {percentage:.2%} |")
