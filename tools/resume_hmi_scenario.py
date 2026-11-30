"""Build a feature that resumes an HMI end-to-end scenario at the step it failed on.

The failed run leaves the HMI and the customer app where they stopped (run it with -Dhmi.keepScreen=true) and its run
data in target/hmi-run-data.properties (hooks.HmiHooks). This writes target/resume/Resume.feature: the run data read
back, the HMI connected, the machine's Control Plan, newest notification, Control Plan Log and Scrap/Rejection cards
noted again (they are what "new" is measured from), then every step of the scenario from the failed line to its end.

    python -I tools/resume_hmi_scenario.py <feature file> <line of the failed step>

Then run it (user, 2026-11-19: continue from there, not from the start):

    mvn test -o -Dtest=HmiEndToEndScenariosRunner -Dhmi.keepScreen=true
        "-Dcucumber.features=target/resume/Resume.feature" "-Dcucumber.filter.tags=@hmiresume"
"""
import os
import re
import sys

feature, line_no = sys.argv[1], int(sys.argv[2])
lines = open(feature, encoding="utf-8").read().splitlines()
step = re.compile(r"^\s*(Given|When|Then|And|But)\s")

# the scenario that holds the line: its title, and where it ends
start = max(i for i in range(line_no) if re.match(r"^\s*Scenario( Outline)?:", lines[i]))
title = lines[start].split(":", 1)[1].strip()
end = next((i for i in range(line_no, len(lines)) if re.match(r"^\s*(@|Scenario)", lines[i])), len(lines))
if not step.match(lines[line_no - 1]):
    sys.exit("line %d is not a step: %s" % (line_no, lines[line_no - 1]))
rest = [l for l in lines[line_no - 1:end] if l.strip() and not l.strip().startswith("#")]

data = os.path.abspath(os.path.join("target", "hmi-run-data.properties")).replace("\\", "/")
saved = open(data, encoding="utf-8").read() if os.path.exists(data) else ""
os.makedirs(os.path.join("target", "resume"), exist_ok=True)

# A resume from before the Switch Job must start on the job sheet's first product: a stopped run that went past it had
# already made <product> the second one (2026-11-19: <product> and <second product> both read 20*20, the Switch Job
# then looked for 20*20 while the HMI ran it). The data is read from a corrected copy.
SWAP = "the run now works on the job sheet's second product"
FIRST = {"product": "scenarios job sheet product", "second product": "scenarios job sheet second product",
         "serial": "scenarios job sheet serial", "second serial": "scenarios job sheet second serial",
         "job sheet": "scenarios job sheet", "second job sheet": "scenarios job sheet"}
values = dict(l.split("=", 1) for l in saved.splitlines() if "=" in l and not l.startswith("#"))
if any(SWAP in l for l in lines[line_no - 1:end]) and all(v in values for v in FIRST.values()):
    fixed = [("%s=%s" % (k, values[FIRST[k]]) if k in FIRST else l)
             for l in saved.splitlines() for k in [l.split("=", 1)[0] if "=" in l else None]]
    fixed += ["%s=%s" % (k, values[v]) for k, v in FIRST.items() if k not in values]
    data = os.path.abspath(os.path.join("target", "resume", "run-data.properties")).replace("\\", "/")
    open(data, "w", encoding="utf-8").write("\n".join(fixed) + "\n")
    print("the resume starts before the Switch Job: <product> is %s again (%s)" % (values[FIRST["product"]], data))
# what the stopped run had noted, when it saved it; otherwise noted again now
NOTIFICATIONS = ("    And User continues from the notifications the stopped run had noted" if "noted notification=" in saved
                 else "    And User notes the newest notification of the machine in the customer app")
CARDS = ("    And User continues from the Scrap and Rejection cards the stopped run had noted" if "noted scrap cards=" in saved
         else "    And User notes the Scrap and Rejection cards of the machine in the customer app")
LOG = ("    And User continues from the Control Plan Log the stopped run had noted" if "noted control plan log=" in saved
       else "    And User notes the newest Control Plan Log in the customer app")
head = [
    "@hmiresume @hmi",
    "Feature: Resume an HMI end-to-end scenario at the step it stopped at (generated)",
    "",
    "  Scenario: Resume \"%s\" at line %d" % (title, line_no),
    "    Given the run's test data is read from \"%s\"" % data,
    "    And the HMI is connected over USB",
    "    And the customer app shows the Information of \"<machine>\"",
    "    And User opens the machine's Control Plan",
    "    And User notes the machine's Control Plan settings and closes it",
    NOTIFICATIONS,
    LOG,
    CARDS,
]
out = os.path.join("target", "resume", "Resume.feature")
open(out, "w", encoding="utf-8").write("\n".join(head + rest) + "\n")
print("%s: %d steps from line %d of %s" % (out, sum(1 for l in rest if step.match(l)), line_no, os.path.basename(feature)))
