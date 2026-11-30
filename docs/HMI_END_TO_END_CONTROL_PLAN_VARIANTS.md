# HMI end to end - Control Plan variants

User, 2026-11-18: cover the HMI production day under every Control Plan set-up, for 100% end-to-end coverage. Each
variant runs the **full production day** (registration is done once by scenario 1; the variants start from the
operator login). Each variant is its **own explicit scenario**, written like RegisterToProductionAndLogout.feature (also copied in as the first scenario, @hmijourney):
every HMI action and every customer-app check is a step, and so is every check that something must **not** appear (no
approval panel, no entry, no card, no notification) (user, 2026-11-18 17:50). The rows below are the scenarios.

## Control Plan rules (user, 2026-11-18 17:00)

- Approval checks: Setup Verification and First Piece Approval are event-based, with **no reminder**. In-Process
  Quality Check is triggered by two events, **Idle to Production** and **Product Change**, and has a Default Reminder.
- Scrap Entry has 9 events, Rejection Entry 7; both have a Default Reminder.
- **Event** changes (on/off, Mandate Entry, evidence) reach existing job sheets too, so the rows **reuse one job
  sheet**. **Reminder** changes reach only new job sheets, so a reminder change needs a new job sheet. No row changes
  reminders.

## Decisions (user, 2026-11-18 17:10)

- One job sheet for all rows: the first row uses an open automation job sheet (creates one only if none is open).
  Each row ends with Exit Production + Logout, leaving it On Hold; the next row continues with it. Only the last row
  does Complete Record.
- Every row also covers **Idle to Production**: after the team signs in (IDLE), production starts straight away (IPQC
  approval when on, the Idle to Production scrap/rejection entries when on), then the row goes on with the setup flow.
- Single-event rows (each of Scrap's 9 and Rejection's 7 events off / optional) come after the 8 rows are green.
- Reminders stay as the job sheet was created.

## Open question for the user (probe 2026-11-18 18:05)

IDLE > Production on the HMI (team 2 signed in, right after a TEAM LOGIN sync 19/19) offered only **JS26A0206 with 0
products**; Product View read "SELECT A PRODUCT (0) · No products in the job sheets. Sync data first." The automation's
On Hold job sheets (JS26A0333, 0334, 0338, 0340, 0343), which Machine Setup lists, were not offered. So Idle to
Production seems to offer only job sheets in a certain state (New? In-progress?), not On Hold ones - but the rows share
one job sheet that each row leaves On Hold. To confirm: which job sheets IDLE > Production offers, and how a row should
reach Idle to Production with the shared job sheet.

**User's answer (2026-11-19):** JS26A0206 is an app issue - a job sheet created from a template is created without
products. The user deletes it; IDLE > Production is then checked again for the automation's job sheets.

## Variants (Examples rows)

| # | Row | Setup Verification | First Piece Approval | In-Process Quality Check | Scrap Entry | Rejection Entry |
|---|---|---|---|---|---|---|
| 1 | every check on (RegisterToProductionAndLogout.feature, also @hmijourney in HmiEndToEndScenarios.feature, done) | on, evidence | on, evidence | on, evidence | on, every event mandatory | on, every event mandatory |
| 2 | every check on, every entry optional | on, evidence | on, evidence | on, evidence | on, no event mandatory | on, no event mandatory |
| 3 | only Scrap Entry on | off | off | off | on, mandatory | off |
| 4 | only Rejection Entry on | off | off | off | off | on, mandatory |
| 5 | no approvals | off | off | off | on, mandatory | on, mandatory |
| 6 | only Setup Verification on | on, evidence | off | off | off | off |
| 7 | only First Piece Approval on | off | on, evidence | off | off | off |
| 8 | every check off | off | off | off | off | off |
| 9 | every check on, no evidence required | on, no evidence | on, no evidence | on, no evidence | on, mandatory | on, mandatory |

Rows name the variant (the test's intent); the checks themselves are read off the machine's Control Plan screen, so a
check the app adds is set too ("every check on" switches it on, "only X on" switches it off). Each row sets **every**
switch it depends on at its start - master switches, every entry event and its Mandate Entry, every approval's evidence
- because nothing is put back afterwards (user, 2026-11-12) and the row before may have changed any of them.

## What each stage must show (from HMI_PRODUCTION_SETUP_COVERAGE.md CV-1..CV-19)

| Stage | Depends on | Check on | Check off |
|---|---|---|---|
| Setup start | Setup Verification | approval panel, QR code from the customer app, Control Plan Log, "Setup Verification Approved" | no approval panel; raw materials straight away; no log, no notification |
| Setup evidence | its evidence | evidence popup, upload from the customer app, "Image Updated" | no popup; log without camera icon |
| First piece | First Piece Approval | scrap and rejection entries (if those checks are on), conversion value, FPA approval, "FPA Approved" | setup completes without FPA (screens to be captured on the first run) |
| FPA evidence | its evidence | popup on WAITING, upload, "Image Updated" | no popup; never "No FPA Image" |
| Every scrap / rejection event (Setup to Production, Manual Button, Tentative Reason, Product Change, Production To Setup, Operator Change, Exit From Production) | Scrap / Rejection Entry and the event's Mandate Entry | entry opens; mandatory: no skip; optional: skip offered (row 2 enters one, skips the other) | no entry, no Scrap / Rejection button on WAITING, no "Scrap/Rejection Updated", no card |
| Switch Job | In-Process Quality Check | IPQC approval and evidence | no IPQC panel |

The customer app check after each stage asserts the notifications and cards that **must** come and the ones that must
**not** (a notification or card a switched-off check produced is an app defect).

## Build order

1. Machine Control Plan set-up step for a whole variant, including each approval's evidence switch (ids to be read off
   the Edit popups on the device first).
2. Adaptive business-level steps that branch on the variant read at the start, reusing the scenario 1 page objects.
3. Run each row; capture the screens the requirement does not describe (FPA off, optional entries, evidence off),
   confirm them with the user where they are a requirement, and record app defects.
