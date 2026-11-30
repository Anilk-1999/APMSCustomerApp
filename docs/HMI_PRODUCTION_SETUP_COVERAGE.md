# HMI production flow, part 1: operator login, IDLE and product setup - scenario plan

Status: **draft for approval** (2026-11-11). Nothing is coded yet.
Source: the requirement text and the 57 screenshots (HMI operator console v2.0.8.1 stage, customer app) sent on
2026-11-11. Waiting, Running, Stopped, product changeover, operator change during production and production to setup
come in later parts, when their requirement arrives.

## How the scenarios work

- **Machine:** Quick QA APMS Production Machine (HMI DRA0001, unit Apms Stage Test). The HMI is driven over USB as in
  `HmiSetup.feature`. The customer app runs on the emulator.
- **Every HMI action is read back in the customer app:** the notification (title and full text), the Machine
  Information card (status, operator, team, shift, setup line), the Scrap and Rejection cards and their details
  popups, Control Plan Logs with Check Approval, and Team Attendance.
- **Every status change is also read back in Machine > Info > Downtime > Summary.**
  - The Running and Stopped cards are selected by default. The test taps both to unselect them, and the full session
    list then shows in order, newest first ("# Live ... In Progress", then "#598 Waiting", "#243 Setup", ...).
  - Each session is checked for status, start-end, product, duration and reason, and its details sheet for Start /
    End, team, operator, shift, product, job sheet, approver and tentative reason.
- **Records are matched by their ids** (job sheet, Control Plan Log #, notification title + product + operator), never
  by comparing a time with the test PC's clock. One check uses no clock at all: notifications raised by the same
  action must show the same time.
- **Lists that come from configuration are noted in the customer app first**, and the HMI is checked against that note.
  This covers setup types, job sheets, approvers, hold and exit reasons, scraps, rejection reasons and raw-material
  serials. No count is fixed in the feature.
- **Test data:**
  - The run creates its own production plan (job sheet) with two products; its Instruction marks it as automation's.
  - It uses **Half Setup** (1m:00s setup, 1m:00s machine out), so a timer scenario waits about a minute.
  - The machine's Control Plan baseline is "all five checks on". Variant scenarios change it in the customer app,
    sync the HMI, and put it back afterwards.
- **Approval codes:** the customer app's **+ > QR Scan** reads the HMI's QR and shows the 4-digit code.
  - Problem: the emulator camera cannot see the HMI, and QR Scan has no gallery option (user, 2026-11-11).
  - **Proven on 2026-11-11 at 14:10.** The emulator scanned a QR placed in its virtual scene, and the app showed
    "User Login OTP" with the code 4 9 1 2. That is the code of the QR in the user's photo. How it works:
    1. Start the emulator with `-camera-back virtualscene` (emulator 35.4.9).
    2. Once per boot, walk the virtual camera into the image room: `adb emu automation play
       <sdk>/emulator/resources/macros/Walk_to_image_room`. It takes about 20 s, and the wall poster then fills the
       scan frame.
    3. For each approval: cut the QR out of an HMI screenshot (with a white border), run `adb emu virtualscene-image
       wall <png>`, then open + > QR Scan. The code appears within about 6 s and is read from the popup's four
       digit boxes (content-desc "4", "9", "1", "2").
  - **Live check passed at 15:03 the same day.** HMI Setup Verification with approver Anil Kumar M showed a QR. The
    QR was cut from the HMI screenshot and put on the virtual wall, and the app showed 2565. Typed on the HMI, Approve
    opened Raw Materials (RM). From opening the scanner to the code took about 12 s.
  - The approver must be the user logged in to the customer app. The panel selects the first approver by itself, so
    the test always picks its approver explicitly.
  - The run's emulator start (LocalSetup / run-tests.ps1) must add the camera flag.
- **One session:** the HMI and the app stay open. After each scenario a hook walks the HMI back to IDLE or LOGOFF with
  its own buttons (Exit setup with a reason, Log out).
- **Feature layout:**
  - Each feature has the sections Navigation, Positive, Negative, Edge and BVA, in that order.
  - Tags: `@appdefect` marks a known app defect. `@needsanswer` marks a scenario whose expected result waits for one of
    the answers below; runners skip these until it arrives.
  - "(capture)" means the screen or text has not been seen yet. The first run records what the app does, and the user
    confirms it before the scenario asserts it.

## Feature files

Names are plain words, so anyone can tell what a file holds from its name (user, 2026-11-11).

Folder `src/test/resources/features/CustomerLogin/Insights/Machines/HmiProductionFlow/`:

| File | Covers | Scenarios |
|---|---|---|
| `OperatorLoginAndLogout.feature` | LOGOFF, Team Attendance, IDLE, log out, auto-logout, operator change at IDLE | 20 |
| `ProductSetup.feature` | the full setup with every Control Plan check on, from IDLE to WAITING | 68 |

User, 2026-11-11: everything about the setup stays in `ProductSetup.feature`: the full flows from login to WAITING with the
Control Plan checks switched on or off (setup approval, first piece approval, scrap, rejection, mandatory, evidence),
and the single-setting variants of section 3 below.

There are two runners in `testRunner`:
- `HmiProductionFlowRunner` runs all three features.
- `HmiProductionFlowJourneyRunner` runs one full journey from login to WAITING.

Java classes follow the same rule:
- Pages: `HmiTeamAttendancePage`, `HmiIdlePage`, `HmiProductSetupPage`, `HmiApprovalPage`, `MachineDowntimeSummaryPage`,
  `MachineControlPlanLogsPage`.
- Steps: `OperatorLoginSteps`, `ProductSetupSteps`.

## 1. HmiOperatorLogin.feature

### Navigation
| ID | Scenario | Checked |
|---|---|---|
| OL-N1 | LOGOFF shows the machine's operator teams | team cards (team, lead) = the teams the customer app lists for the machine |
| OL-N2 | Tapping a team opens Team Attendance | title + team name; lead row "TEAM LEAD", "YOU", "Present · signed in at ...", "Marked out automatically at logout"; "1 / n present"; "Team members · n-1", "Mark all present"; "Present · 0", "No one else marked yet"; "No changes."; Cancel / Done; members = the team's members in the app |
| OL-N3 | Cancel on Team Attendance returns to LOGOFF | nobody logged in: no new Operator Login notification, status unchanged |
| OL-N4 | IDLE shows the signed-in operator | "IDLE \| auto-logout ...", greeting, Log out, TEAMS SIGNED IN chip, operator name, OPA code, rating = the operator in the app; "Choose where you'd like to go."; four tiles with their subtitles |
| OL-N5 | IDLE tiles open their screens and come back | Machine Setup, Production, Maintenance, Sync Data; "n upcoming scheduled" and "Machine · n min ago" = the app's upcoming maintenance and HMI sync (capture) |
| OL-N6 | The UPCOMING MAINTENANCE banner names the machine's next PM | PM code, scheduled and due dates = the app's upcoming maintenance |

### Positive
| ID | Scenario | Checked |
|---|---|---|
| OL-P1 | The team lead logs in alone | HMI IDLE. App: "Operator Login" notification "At <unit>, the <machine> was accessed by <operator> at <date time>."; Information card status Idle with its start time, operator, team chip, shift line, GID; Team Attendance card for the shift with the lead IN and "Last Out Active"; Attendance Details: the lead's session, others "No sessions recorded" |
| OL-P2 | The lead marks one member present | "2 / n present", "Will mark present — not yet saved", "Save (1)"; Save, Done; app Attendance Details shows that member's session |
| OL-P3 | Mark all present | "n / n present", "Save (n-1)"; app shows every member present |
| OL-P4 | Log out from IDLE with a reason | Log out opens "Select logout reason" ("Choose why you're logging off — this is recorded with your session.", Search reason..., refresh, reason cards = the app's logout reasons); a reason is picked; HMI LOGOFF. App: "Operator Logout" notification "At <unit>, the <machine> was logged out by <operator> at <date time>. The session duration was <h>h:<m>m:<s>s.Reason: <reason>."; status leaves Idle; Last Out set for the lead and the present members |
| OL-P8 | Logout reason search | typing part of a reason narrows the cards to it; refresh reloads the list |
| OL-P5 | Auto-logout when the IDLE timer reaches zero | note the machine's Timeout section (Machine > Information > kebab > Action Menus > Settings > Machine), set the idle timeout to 1 minute, sync the HMI; IDLE shows the new auto-logout; at zero: LOGOFF, Operator Logout notification, Last Out; the timeout is put back. The first run confirms which of Timeout Duration / Idle Timeout Duration drives it |
| OL-P6 | Operator change at IDLE | team 2 logs out, APMS Team 001 logs in; app card shows the new operator and team; Logout for the first, Login for the second; both attendance cards |
| OL-P7 | The same team logs in twice in one shift | Attendance Details shows two sessions for the lead |

### Negative
| ID | Scenario | Checked |
|---|---|---|
| OL-Ng1 | Members marked, then Cancel | nothing saved; app attendance unchanged for them |
| OL-Ng2 | A marked member taken back with the exit icon | "No changes.", counter back to 1 / n, nothing saved |
| OL-Ng3 | The team lead cannot be marked absent | lead row has no exit icon |
| OL-Ng4 | Save is not offered without changes | footer "No changes." |

### Edge
| ID | Scenario | Checked |
|---|---|---|
| OL-E1 | A login after the shift start shows how late it was | "First In <n>m <n>s late" = sign-in time shown by the app minus the shift start shown by the app |
| OL-E2 | HMI app restarted at IDLE | back on IDLE with the same team, no second Operator Login notification |

### BVA
| ID | Scenario | Checked |
|---|---|---|
| OL-B1 | Members marked: none, one, all but one, all | counter 1 / n ... n / n and "Save (k)" follow; app shows exactly those members |

## 2. HmiProductSetup.feature (every Control Plan check on)

### Navigation
| ID | Scenario | Checked |
|---|---|---|
| PS-N1 | Machine Setup opens SELECT PRODUCT SETUP TYPE | one card per setup type subscribed on the machine in the app, with its Product Setup and Machine Out times; Continue disabled until one is picked |
| PS-N2 | Cancel on the setup types returns to IDLE | IDLE unchanged |
| PS-N3 | Continue opens SELECT A JOB SHEET | the machine's open job sheets as the app lists them (code, products, achieved / target); Product View / Job Sheet View; refresh |
| PS-N4 | The product card shows the plan's values | name, PSA code, "n raw material · n scrap", TARGET, ACHIEVED, due date = the plan and product in the app; both approval icons, because Setup Verification is on (setup icon) and First Piece Approval / In-Process Quality Check are on (tick icon) |
| PS-N5 | Back from the job sheets | setup types with the type still selected (capture) |
| PS-N6 | "Start machine setup?" popup | countdown, text, Back to / Confirm; Back to returns to the job sheet with the product still selected |
| PS-N7 | SETUP screen | status SETUP, Product Setup Timer counting down from the type's time, type chip, JOB SHEET block (job sheet, product, GID, schedule, raw materials, scraps) = the plan, Hold Setup / Exit Setup / Setup Verification |
| PS-N8 | SETUP after the verification | Raw Materials / Scrap / Rejection, Machine Out Timer, RAW MATERIALS block, "Machine Setup Completed", On Hold / Exit / First Piece Approval |
| PS-N9 | Downtime Summary shows every session once the default filter is removed | Running and Stopped cards selected on open; tapping both unselects them; the list shows Setup, Waiting and Stopped sessions in order, newest first |

### Positive
| ID | Scenario | Checked |
|---|---|---|
| PS-P1 | Confirm starts the setup | HMI SETUP. App: status "Setup" with its start time; line "<type> (<left>) Machine Output (<time>)"; "Product Setup Start" notification "At <unit>, the <machine> operated by <operator> has started <type> for <product> at <date time>." |
| PS-P2 | The countdown ends without Confirm | the setup starts by itself; same checks |
| PS-P3 | Hold and resume | On Hold reason list = the app's reasons, search narrows it; SETUP ON HOLD with the reason, screen locked; RESUME SETUP; app shows the hold and its end (capture where) |
| PS-P4 | Exit the setup with a reason | "Exit Machine setup?" > Exit > Exit reason > IDLE; app status back to Idle, exit recorded (capture where) |
| PS-P5 | The timer runs out and is extended by the type's time | "Time completed" popup, "Extend Product Setup +1m:00s"; timer restarts; app shows the extension (capture) |
| PS-P6 | The timer runs out and is extended by a custom time | timer = the custom time |
| PS-P7 | Setup verification approved | approver list = whom the machine's Control Plan allows; the first approver is selected by default (by design), and the test selects the approver logged in to the app; QR, countdown, 4 boxes, Approve disabled; code from the app typed; Approve opens Raw Materials. App: "Setup Verification Approved" notification "At <unit>, <machine> for <product>, operated by <operator>, setup was approved by <approver> on <date time>."; new Control Plan Log (#id, job sheet, Setup Verification, product, "<approver> (Role)", Approved At); verified badge on the card |
| PS-P8 | An existing raw material serial is loaded | AVAILABLE card (name, serial, quantity + unit) picked; SETUP block "<name> <serial> · <qty> <unit>"; app "Raw Material Updated" notification; the serial shows USED (locked) in the next setup |
| PS-P9 | A new raw material serial is added | Add New Raw Material (serial, units); same checks with the typed values; where the app shows it (capture) |
| PS-P10 | Setup verification evidence uploaded | HMI popup ("Upload ALL ...", Image chip, countdown = the check's time limit, Refresh, Later). App: Control Plan Logs > swipe > Edit > Check Approval (#id, job sheet, product, machine, approver, Approved At, Due in, "(0/5 Added)", "Add 1 more", Submit disabled) > image > "(1/5 Added)" > Submit; HMI popup closes by itself; card camera icon + Updated At; "Setup Verification Image Updated" notification |
| PS-P11 | Evidence: Later, then upload; and Refresh | Later closes the popup and SETUP stays usable; Refresh picks up an upload at once |
| PS-P12 | Raw material changed during the setup | Raw Materials popup (SELECTED / AVAILABLE / USED, "n material loaded"); remove the selected one, load another, Submit; SETUP block shows the new one; app notification (capture title) |
| PS-P13 | Manual scrap entry | Scrap entry lists the product's scraps with units as in the app, "0 of n entered"; value on the keypad, "1 of n entered", tick; Submit Scrap. App: "Scrap Updated" notification; Scrap card (#job sheet, qty + unit, product, operator, "Manual Button"); Scrap Details (Manual Button, Setup, job sheet, product, Operator, Team, Date & Time, "Scraps 1", total, row) |
| PS-P14 | Manual scrap for every scrap | Next moves field to field, "n of n entered"; card total = sum; details list every row |
| PS-P15 | Manual rejection entry | app: "Rejection Updated" "the total rejected quantity of <n> ..."; Rejection card (pcs, Manual Button); Rejection Details (reason, category, pcs) |
| PS-P16 | First piece approval to WAITING (main journey) | FPA > Scrap entry > Next > Rejection Entry ("EVENT · Asked because of: Setup to Production", Mandatory) > Submit > Update Conversion Value (current = the product's conversion) > Approve > FPA approver + QR + code > Approve > Setup completed > Proceed to production > WAITING (job sheet, product, GID, "1 Pcs = <c> <unit>", raw material, FIRST PIECE APPROVED approver + id). App: status Waiting; notifications Rejection Updated, First Piece Approval Approved, Conversion Value Updated, Scrap Updated, Product Setup End (with duration); FPA Control Plan Log; Scrap and Rejection cards "Setup to Production" |
| PS-P17 | FPA with a new conversion value (2 -> 3) | WAITING "1 Pcs = 3 Kg", "<kg> left · ~<kg / 3> pcs"; "Conversion Value Updated ... updated to 3"; whether the product's conversion changes in the app (capture) |
| PS-P18 | FPA evidence uploaded on WAITING | Check Approval asks Image (0/5) and Document; both added, Submit; HMI popup closes; card camera + document icons, Updated At; "First Piece Approval Image Updated" notification |
| PS-P19 | FPA evidence not uploaded in time: the machine stops | HMI: STOPPED; "First Piece Approval evidence" popup at "0m:00s" with "Time exceeded — upload the evidence to continue.", evidence chips (Image, Documents), Refresh only; "No FPA Image" Tentative Reason with its time. App M2 card: status Stopped with its start time, "Tentative Reason : No FPA Image". App Downtime > Summary (Running and Stopped unselected): "# Live" session "<start> - In Progress", Stopped, product, "Tentative Reason: No FPA Image"; the session before it is Waiting. Stopped details sheet: "# Live", "Open", Start, "End : In Progress", team, operator, shift, product, job sheet, "<approver> First Piece Approver" with date time, "No FPA Image" Tentative Reason with time. Takes the evidence time limit (5 minutes) |
| PS-P20 | A setup type with other times (Full Setup 4m / 5m) | SETUP timer and the app's setup line show its times |
| PS-P21 | Setup for the job sheet's second product | product 2 = another product subscribed on the machine, chosen when the run creates the job sheet; SETUP block and Product Setup Start name product 2 with its values |
| PS-P23 | The HMI offers exactly the job sheet product's raw materials | the run creates the job sheet with a raw material and its serial; HMI Raw Materials (RM) AVAILABLE + USED cards (name, serial, quantity + unit) = the job sheet's raw material rows in the app's plan view; product card "n raw material" = that count |
| PS-P24 | The HMI scrap entry lists exactly the product's scraps | Scrap entry cards (name, unit) and "0 of n entered" = the scraps listed in the job sheet's Control Plan > Scrap Entry in the app (and the product card's "n scrap"); nothing extra, nothing missing; checked on the SETUP Scrap button, the FPA scrap entry and the Production To Setup scrap entry |
| PS-P25 | The HMI rejection entry lists exactly the product's rejection reasons | Rejection Entry cards and "0 of n reasons" = the reasons listed in the job sheet's Control Plan > Rejection Entry in the app; checked on the SETUP Rejection button and the FPA rejection entry |
| PS-P26 | A scrap or reason added to the product reaches the HMI | add one scrap and one rejection reason to the product in the app (Product & PPP), sync the HMI; both lists show it (reasons and scraps follow the product's current list, also for saved job sheets); removed again afterwards |
| PS-P22 | Setup verification evidence not uploaded in time: the machine stops | HMI STOPPED with a tentative reason (capture the text) and the evidence popup at 0m:00s; app M2 card Stopped + "Tentative Reason : ..."; Downtime Summary (Running and Stopped unselected) Live Stopped session with the reason, the Setup session before it; Stopped details sheet |

### Negative
| ID | Scenario | Checked |
|---|---|---|
| PS-Ng1 | No setup type picked | Continue disabled |
| PS-Ng2 | No product picked | Continue disabled |
| PS-Ng3 | Cancel on "Exit Machine setup?" | setup continues, timer runs, nothing recorded |
| PS-Ng4 | On Hold reason closed without a reason | no hold (capture how it closes) |
| PS-Ng5 | Exit reason closed without a reason | setup continues |
| PS-Ng6 | Reason search with no match | empty list (capture text) |
| PS-Ng7 | Wrong approval code | refused (capture message); no Control Plan Log, no notification |
| PS-Ng8 | Code scanned for one approver, typed under another | refused |
| PS-Ng9 | Code typed after the QR countdown renewed the QR | refused |
| PS-Ng10 | Close X on the verification panel | back to SETUP, not approved |
| PS-Ng11 | No raw material picked; a USED serial | Continue disabled; USED has no + |
| PS-Ng12 | Two raw material serials at once | refused (capture how) |
| PS-Ng13 | Check Approval without an image | Submit disabled, "Add 1 more" |
| PS-Ng14 | Mandatory FPA scrap left empty | "At least one scrap entry is required"; 0.0 does not count |
| PS-Ng15 | Mandatory FPA rejection left empty | "Enter at least one rejection", "0 pcs rejected" |
| PS-Ng16 | Close X on a mandatory FPA entry | the entry and the FPA close without saving; no Scrap / Rejection card (capture where it lands) |
| PS-Ng17 | Conversion value empty or 0 | Approve refused (capture) |
| PS-Ng18 | Back on Update Conversion Value | returns to the rejection entry with the value kept (capture) |
| PS-Ng19 | SETUP ON HOLD locks the screen | Exit, Setup Verification, Scrap cannot be used until RESUME |
| PS-Ng20 | Time completed locks the screen | nothing else usable until extended |

### Edge
| ID | Scenario | Checked |
|---|---|---|
| PS-E1 | The timer runs out during setup verification | popup over the verification panel; after extending, the same approver and code still approve |
| PS-E2 | The setup timer while on hold | value before hold vs after resume (capture whether it pauses) |
| PS-E3 | HMI app restarted during SETUP | back on SETUP with the same job sheet, product and timer; no second Product Setup Start |
| PS-E4 | Exit after the verification was approved | IDLE; the next setup asks for verification again (new Control Plan Log) |
| PS-E5 | Every serial used | "AVAILABLE 0", "All serials are in use — add a new one above." |
| PS-E6 | Machine Out Timer runs out | after the setup verification the Machine Out Timer counts down too; at 0 the timer popup locks the screen until it is extended, as for the Product Setup Timer (user, 2026-11-11). Extend by the setup type's machine-out time and by a custom time |
| PS-E7 | Notifications of one Proceed share one time | Conversion Value Updated time = Product Setup End time (`@appdefect` F1) |
| PS-E8 | Scrap / Rejection section counts after an entry | count goes up by one (`@needsanswer` F6) |
| PS-E9 | Job sheet card ACHIEVED / TARGET | = the plan's achieved / target in the app |
| PS-E11 | The Waiting session before the "No FPA Image" stop lasts exactly the FPA evidence time limit | Downtime Summary: Waiting "<start> - <end>" duration (5m 0s) = the time limit in the machine's Control Plan; the Stopped session starts when the Waiting one ends |

### BVA
| ID | Scenario | Checked |
|---|---|---|
| PS-B1 | Approval code length | 3 digits Approve disabled, 4 enabled, a 5th digit not taken |
| PS-B2 | Scrap quantity | 0.0 not counted, smallest decimal, largest accepted, one past (capture limits) |
| PS-B3 | Rejection quantity | 0 not counted, 1, largest accepted, one past; decimals refused |
| PS-B4 | Conversion value | 0, smallest, a decimal, largest |
| PS-B5 | Evidence images | 0 Submit disabled, 1 enabled, 5 no more can be added |
| PS-B6 | Custom extension time | shortest and longest accepted, one past each (capture limits) |
| PS-B7 | New raw material serial and units | length and number limits (capture) |

## 3. Settings on or off (in ProductSetup.feature)

Control Plan events belong to the machine, so a change reaches the existing job sheet after an HMI sync. Reminders
belong to the job sheet and the product, so they stay as they were when the job sheet was created (user, 2026-11-11).
The variants below change only machine settings, so they reuse the run's job sheet. Approver and evidence settings are
treated as machine settings too, and the first variant run confirms that. Reminder variants need a new job sheet and
belong to the Running part.

Each variant follows the same steps:
1. Set the variant in the customer app (Action Menus > Control Plan).
2. Sync the HMI.
3. Run the setup to WAITING, and check what the HMI asks and what the app records.
4. Restore exactly what changed.

| ID | Variant | Checked |
|---|---|---|
| CV-1 | No Control Plan (all five checks off) | setup without verification, FPA, scrap or rejection (capture what the HMI offers); no Control Plan Logs, no entries |
| CV-2 | Setup Verification off | no verification step; FPA still asked |
| CV-3 | Setup Verification without evidence | no evidence popup; log without camera icon |
| CV-4 | Approved by Self / Team / Role | approver list = the operator / the team's members / users with the role |
| CV-5 | First Piece Approval off | setup completes without FPA; no FPA log or notification |
| CV-6 | First Piece Approval without evidence | WAITING without the evidence popup; never "No FPA Image" |
| CV-7 | FPA evidence Image only vs Image + Document | Check Approval asks only those |
| CV-8 | Scrap Entry off | no Scrap button, no scrap in FPA |
| CV-9 | Scrap Manual Button event off | no Scrap button on SETUP; FPA scrap still asked |
| CV-10 | Scrap Setup to Production event off | FPA skips the scrap entry |
| CV-11 | Scrap Setup to Production not mandatory | FPA scrap can be skipped (no card) or filled (card) |
| CV-12 | Rejection Entry off (the user's "without rejection reason") | no Rejection button, no rejection in FPA |
| CV-13 | Rejection Manual Button event off | no Rejection button on SETUP |
| CV-14 | Rejection Setup to Production event off | FPA skips the rejection entry |
| CV-15 | Rejection Setup to Production not mandatory | skip or fill |
| CV-17 | The product card's approval icons follow the machine Control Plan | Setup Verification on = setup icon; First Piece Approval or In-Process Quality Check on = tick icon. Rows: both on (two icons), Setup Verification off (tick only), FPA and IPQC off (setup icon only), all off (none) |
| CV-18 | Evidence time limit 5 and 30 | HMI countdown and the app's "Due in" follow it |
| CV-19 | Reminders on vs off | a new job sheet carries the product's reminders to the HMI; checked in the Running part |

## Findings so far (to confirm before any is filed)

| # | Where | What the screenshots show |
|---|---|---|
| F1 | Notification Conversion Value Updated | says **17:32** for a change made at 12:02, with the rest of the same Proceed at 12:02. That is 5h 30m off, so the time zone looks applied twice. |
| F2 | Setup Verification / First Piece Approval Image Updated | "At Apms Stage Test,Quick QA ..." has no space after the comma; "approval Image has updated by" should be "has been updated by"; the FPA evidence was an image and a document, but the text says Image |
| F3 | Scrap Updated | "scrap details were updated during Scrap"; the rest name the state or event |
| F4 | Customer app QR Scan | the setup and FPA approval code popup is titled "User Login OTP", "Log in using the OTP for ..." |
| F5 | Customer app setup line | "Machine Output (1m 0s)"; the HMI says "Machine Out Timer" |
| F6 | Machine Information Scrap / Rejection | header count stayed 5 after a new card at 12:02 |
| F7 | Mandatory Rejection Entry for "Production To Setup" | **App defect (user, 2026-11-11):** it has no close X. The FPA Rejection Entry and the Production To Setup Scrap entry both have one. Belongs to the production-to-setup part. |
| F8 | FPA Scrap entry | no "EVENT · Asked because of: Setup to Production" line or Mandatory chip, which the Rejection Entry has |
| F9 | Proceed to production notifications | order seen: Rejection, FPA Approved, Conversion, Scrap, Setup End. The requirement order is Rejection, FPA Approved, Scrap, Conversion, Setup End. |
| F10 | Product Setup End | "duration is 0h:4m:25s" for a setup that started at 11:54 and ended at 12:02. What does the duration leave out (hold, extension)? |
| F12 | HMI Select logout reason | its Cancel has zero height (60,744 1160x0), so it does not show. After Log out there is no way back to IDLE. |
| F13 | Operator Logout notification | "...0h:1m:18s.Reason: Bearing Change." has no space before "Reason". The duration counted only the IDLE time since 15:13; the operator had been signed in since 11:51. |
| F14 | Exit Setup | sends "Product Setup End ... has completed Full Setup ...". **Answered (user, 2026-11-11): correct, not a defect.** |
| F19 | Customer app Control Plan Logs | Approved By reads "Anil Kumar M (Role)". **Answered (user, 2026-11-11): "(Role)" is the Control Plan approver type (approval by role, e.g. Super Admin and Admin), not a defect.** |
| F15 | HMI accessibility | IDLE tile subtitles ("Configure equipment", "10 upcoming scheduled", "Manual Analog · 14 min ago") and a member's "Not marked present" are not in the screen's accessibility. The tests cannot read them (only the screenshot shows them). |
| F16 | Customer app machine view team chip | read "team 2 3/3" while the HMI Team Attendance and the app's own Attendance Details both had 2 of 3 present (sumitra 1 OUT). Does the chip count everyone who signed in during the shift? |
| F17 | Customer app, after login | a "Check Approval" popup for an overdue setup-verification evidence ("Overdue by 33:06") opens by itself on the dashboard and covers it. The tests close it and log it. |
| F18 | Operator change at IDLE (team 2 logs out, APMS Team 001 signs in) | the app sends one "Operator Changeover" ("...is idle and Aru took over operational duties from Anil kumar m on 2026-11-11 at 16:15.") and no Operator Logout or Operator Login. Its date is written "2026-11-11 at 16:15"; every other notification uses "11-Nov-2026 16:15". |
| F20 | Customer app profile vs HMI approvers | the profile drawer names the logged-in user "Anil kumar m"; the HMI's approver list, the notifications and Control Plan Logs write "Anil Kumar M". The tests match the two without case. |
| F21 | Operator change at IDLE | At 16:15, team 2 logged out with "Band feed" and APMS Team 001 signed in. The app sent one "Operator Changeover", as the user said it should. At 20:19 the same steps with "Bearing Change" sent "Operator Logout" (#11509) and "Operator Login" (#11512) and no Changeover. Is the Changeover tied to the logout reason, or is this inconsistent? |
| F11 | Customer app QR Scan | at 14:10 it still gave the code for the approval QR from 11:56 (that QR's countdown was 60 s). Whether the HMI refuses an old code is PS-Ng9. |
| F1 again | Conversion Value Updated, live run 2026-11-11 | reproduced: #11797 reads "...was updated to 2 for this product 10*10 Products at **12-Nov-2026 02:41**" for the first piece approval at 21:11 (FPA Approved #11794 says 21:11). Same 5h 30m. The full-flow scenario checks only the time's format here, so the defect does not block it; a dedicated `@appdefect` check can follow once confirmed. |
| F2, F3 again | Image Updated and Scrap Updated, live run | "At Apms Stage Test,Quick QA APMS Production Machine for 10*10 Products, approval Image has updated by Anil Kumar M at ..." for both Setup Verification and First Piece Approval; Exit Production's "Scrap Updated" also says "during Scrap". The full-flow scenario expects the wording the app sends today. |
| F22 | Setup verification evidence not sent in time | On 2026-11-11 ~21:0x the Setup verification evidence went **5+ minutes overdue** (Check Approval "Overdue by 5:05") and the machine did not stop, while Q6 says it should stop with a tentative reason. Was the setup still running the reason, or is this a defect? |
| F23 | HMI Exit Production | "Exit production?" says "The machine goes idle. You'll record the exit scrap before leaving." Exit Production then asks the Scrap entry (no close X, "Submit Scrap") and a Mandatory Rejection Entry ("Asked because of: Exit From Production", no close X), and goes to IDLE. **It asks no reason.** The overnight plan expected "Exit Production + reason"; the HMI has none. The app shows the two entries as "Exit From Production" cards and no notification about leaving production. |
| F25 | HMI job sheet product card | **User, 2026-11-12:** a job sheet + product whose setup verification is approved is not asked again while it is still in setup (SETUP shows "Run First Piece" instead of "Setup Verification"); it is asked again after the machine went to WAITING, after a product change, or when a different setup type is picked. Finding: in that state the product card on SELECT A JOB SHEET still reads "Setup verification required". |
| F24 | Customer app machine view, Scrap and Rejection cards | the new cards (and the status Idle) show only after the view is pulled down to refresh; the header counts ("Scrap 5", "Rejection 5") did not change with them (F6). |

## Questions

Answered (user, 2026-11-11):

| # | Question | Answer |
|---|---|---|
| Q1 | Can QR Scan pick an image from the gallery? | No: the camera route above |
| Q2 | Where do production counts come from? | From the PLC, only while the machine runs; not during the setup |
| Q4 | What sets the IDLE auto-logout time? | Machine > Information > kebab > Action Menus > Settings > Machine > Timeout section |
| Q5 | Does an existing job sheet follow a machine Control Plan change? | Events yes (they belong to the machine); reminders no (they belong to the job sheet and product) |
| Q3 | Which second product goes on the job sheet? | Any; product changeover is tested later, and a changeover raises scrap and rejection events |
| Q6 | Setup verification evidence not uploaded in time? | The machine stops with a tentative reason (PS-P22) |
| Q7 | "Without rejection reason"? | Rejection Entry off (CV-12). A product with no rejection reasons cannot be put on a plan while the entry is on, so it has no scenario. |
| Q8 | What puts the approval icons on the product card? | First Piece Approval or In-Process Quality Check on = tick icon; Setup Verification on = the other icon (CV-17) |
| Q9 | How does the automation make the machine run? | Running uses the existing MQTT automation, because running needs the physical button |

Open, from the first runs of OperatorLoginAndLogout.feature (2026-11-11):

| # | Question | Affects |
|---|---|---|
| Q10 | After the HMI app restarts while a team is signed in, should the team stay signed in? | **Answered:** no. After a crash or restart, in any status, the HMI starts on LOGOFF. The scenario checks that, and the customer app showing "Log Off". |
| Q11 | What should the machine view team chip count? | **Answered:** the members present, lead included (2/3). F16 is a defect. |
| Q12 | Is one "Operator Changeover" (no Logout or Login) right for an operator change at IDLE? | **Answered:** yes. Its date format "2026-11-11 at 16:15" differs from the other notifications ("11-Nov-2026 16:15"); that difference is still only a finding. |

Confirmed defects: [HMI_PRODUCTION_FLOW_DEFECTS.md](HMI_PRODUCTION_FLOW_DEFECTS.md) (F7, F12, F16).

**Note for the Running part:** the MQTT suite publishes as the same device (DRA0001) as the real HMI.
- While the HMI is on, its own payloads and the suite's fight over the live status. This was seen on 2026-11-03,
  when MQTT runs needed the HMI off.
- The HMI screen follows the PLC, not the broker, so an MQTT "running" changes the customer app but never moves the
  HMI to RUNNING.
- So the Running part needs a decision when it comes: either the HMI off with MQTT checking the app side only, or
  the physical button for the HMI side.
