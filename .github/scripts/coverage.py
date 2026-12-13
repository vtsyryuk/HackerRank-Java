"""Render JaCoCo counters for the GitHub Actions summary."""
import os
from pathlib import Path
from xml.etree import ElementTree

totals = {}
complete = True
print("## Test coverage\n")
print("| Module | Metric | Covered | Missed | Coverage |")
print("| --- | --- | ---: | ---: | ---: |")
for module in (Path("."), Path("interview-prep")):
    report = module / "build/reports/jacoco/test/jacocoTestReport.xml"
    name = module.name or "HackerRank"
    if not report.is_file():
        print(f"| {name} | Unavailable | — | — | — |")
        complete = False
        continue
    root = ElementTree.parse(report).getroot()
    for metric in ("LINE", "BRANCH", "INSTRUCTION"):
        counter = root.find(f"counter[@type='{metric}']")
        covered = int(counter.attrib["covered"])
        missed = int(counter.attrib["missed"])
        hits, count = totals.get(metric, (0, 0))
        totals[metric] = hits + covered, count + covered + missed
        percentage = f"{covered / (covered + missed):.2%}" if covered + missed else "—"
        print(f"| {name} | {metric.title()} | {covered} | {missed} | {percentage} |")

# Weight modules by counter totals, and never publish partial coverage.
if complete and os.getenv("GITHUB_OUTPUT"):
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        for metric, (hits, count) in totals.items():
            if count:
                print(f"{metric}={hits / count:.2%}", file=output)
