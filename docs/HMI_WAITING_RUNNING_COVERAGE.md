# HMI WAITING and RUNNING - scenario plan (draft for approval)

From the user's requirement of 2026-11-12 (text; the screenshots will refine the exact texts). Same rules as the
setup plan: every HMI action is read back in the customer app (notifications in batches, status card, Control Plan
Logs, Scrap / Rejection cards with their details, downtime sessions, Production Plan status, Team Attendance), strict
assertions, test data found at run time, one login per run, known app defects recorded as red steps without stopping
an end-to-end journey. **No code until this plan is approved.**

Feature files (plain names): `HmiProductionFlow/Waiting.feature`, `HmiProductionFlow/Running.feature`; the journey grows
in `HmiEndToEnd/RegisterToProductSetup.feature` (later: registration to job sheet completion).

## 0. What the screenshots show

### Batch 1 (2026-11-12, 17:45-17:49, "Control plan Machine" DRA0002 / #MCA0025, job sheet JS26A0288, 10*10 Products)
The flow in the batch: WAITING > Scrap (manual) > Rejection (manual) > STOP > STOPPED tentative reason > its scrap entry.

**HMI WAITING**
- Top bar: machine name, "DRA0002 • Apms Stage Test.", "WAITING" with "auto-stop 04:17" counting down (04:17, 03:20,
  01:32 on later shots), lock icon open, the operator "Anil kumar m" and the clock.
- Banner "UPCOMING MAINTENANCE": "(PM RQ26A0093 v) is scheduled for 05 Nov 26. Kindly Complete it by 17 Nov 26 to avoid
  a shutdown." with a refresh button.
- Buttons: Scrap, Rejection, Machine Setup, Switch Job, Exit Production, STOP, "Raw Material (1)"; "Next Actions" with
  "In 30 pcs · 3".
- JOB SHEET: JS26A0288, "10*10 Products", Product GID PSA0001, Conversion Value "1 Pcs = 2 Kg", RAW MATERIAL (EST.) 0%,
  RM Glass, "coil serial", "1000 Kg left · ~500 pcs" (1000 Kg / 2 Kg per piece = 500), FIRST PIECE APPROVED: Approver,
  Approver ID USA0001, Approved at "12 Nov, 17:45".
- LIVE PRODUCTION: PRODUCTION 0, TARGET 1000, CURRENT SESSION 0, "0 OF 1000 APPROVED", APPROVED 0, REJECT 5,
  COMPLETION "0 / 1000" 0%.
- MACHINE HEALTH VITALS (1) (below, scrolled): "health", ANALOG, "0 ppm", "Safe : ≤ 10", with a Filter.

**Manual scrap (Scrap button on WAITING)**: "Scrap entry", "Record scrap quantities for this product · 1 of 2 entered",
"Search scrap", a close X (this entry can be left), Damage Scrap / Rejected Scrap (Unit: KG), keypad with Next and Done,
"Submit Scrap".
- App M2: a new Scrap card "#JS26A0288 | 22 Kg | 10*10 Products | Anil kumar m | Manual Button | 12 Nov 26 17:47".
- App notification #13341 "Scrap Updated": "At Apms Stage Test, Control plan Machine, operated by Anil kumar m, scrap
  details were updated during Scrap at 12-Nov-2026 17:47." (the card says "Manual Button", the notification "Scrap").

**Manual rejection (Rejection button)**: 10 pcs of "dimensional". App Rejection Details: chip "Manual Button" (no status
chip), #JS26A0288, 10*10 Products, Operator, Team "team 2", Date & Time "12 Nov 26 17:47", "Rejections 1" "10 pcs", row
"dimensional" / "Dimensional" / "10 pcs". HMI REJECT went from 5 to 15: manual rejections add to it.

**STOP**: "Stop the machine?" - "Production stops and you will be asked for the stop reason." Cancel / STOP.
- HMI STOPPED (lock icon closed, no auto-stop): "Machine stopped — tentative reason", "Select the likely reason now.
  You'll confirm the actual reason next.", "Search reason...", a refresh button, reason cards (Air Compressor, Band feed,
  Air leakage, Auto Stop) and "GO TO MACHINE SETUP".
- App M2 at once: status "Stopped" since 12 Nov 26 17:48, "Tentative Reason : N/A" (no reason picked yet); a
  "Production: 0.0 Kg" line under the product; the operator tile's time moved from 17:45 to 17:48.
- After a tentative reason: "Scrap entry" "· 0 of 2 entered" with NO close X and "At least one scrap entry is required"
  (disabled) - the stop's scrap is mandatory here.

### Batch 2 (17:49-17:53, same machine and job sheet)
The flow: STOPPED with the tentative reason > Update Actual Reason > WAITING > Next Actions > Switch Job to the job
sheet's other product > Product Change scrap and rejection > IPQC approval > IPQC evidence > app checks.

**HMI STOPPED, after the tentative reason and its scrap**
- A stop timer "0:40" left of the buttons; Scrap and Rejection enabled; Machine Setup, Switch Job and Exit Production
  disabled; LIVE PRODUCTION as before (REJECT 15).
- A bar at the bottom: the reason "Air Compressor", "12 Nov, 17:49", "Tentative Reason", a "Change" button and
  "Update Actual Reason".
- App: status card "Tentative Reason : Air Compressor"; a new Scrap card 18 Kg with the event "Tentative Reason".
- App notifications, in order: #13347 "Machine Stopped" ("At Apms Stage Test, the Control plan Machine operated by Anil
  kumar m experienced a stoppage on 12-Nov-2026 17:48."), #13350 "Tentative Reason" ("At Apms Stage Test, the Control
  plan Machine stoppage was due to Air Compressor on 12-Nov-2026 17:48."), #13353 "Scrap Updated" ("... during Scrap at
  12-Nov-2026 17:49."). The batch 1 manual rejection had sent #13345 "Rejection Updated" ("... the total rejected
  quantity of 10 was updated at 12-Nov-2026 17:47.").

**Update Actual Reason**: "Confirm the actual stop reason", "Tentative: Air Compressor. Apply the actual reason to
resume.", "Search reason...", a refresh button, a close X, the same reason cards.
- App: #13356 "Machine Stop Ack": "At Apms Stage Test, the Control plan Machine operated by Anil kumar m experienced a
  stoppage due to Air Compressor on 12-Nov-2026 17:50. The stoppage lasted for 0h:1m:16s."
- HMI back on WAITING with a fresh auto-stop countdown (04:25).

**Next Actions (the "In 30 pcs · 3" chip)**: "Reminders" - "Quality checks, rejection and scrap entries for the running
product — most urgent first": In-Process Quality Check "in 30 pcs" / "Every 30 pcs · stops 10 pcs after due",
Rejection Entry "in 50 pcs" / "Every 50 pcs · stops 10 pcs after due", Scrap Entry "in 70 pcs" / "Every 70 pcs · stops
10 pcs after due"; Close. The chip = the nearest reminder and the number of reminders.

**Switch Job**: "SELECT A JOB SHEET (3)", Product View / Job Sheet View, a refresh button.
- Job sheet cards: JS26A0288 "SELECTED", "2 products", "0 / 1,000"; JS26A0284 "1 product", "0 / 0"; JS26A0282
  "1 product", "0 / 100".
- Under the selected one: "JS26A0288" with an info icon and "due 12 Nov 2026, 18:08"; product cards: 10*10 Products
  PSA0001 "1 raw material · ..." with a "RUNNING" badge (the current one), TARGET 1,000, ACHIEVED 0; 20*20 Products PSA0002
  "SELECTED", "0 raw materials · 7 scrap", TARGET 0, ACHIEVED 0; Cancel / Switch Job.
- Then "Scrap entry" "0 of 2 entered" WITH a close X and "At least one scrap entry is required"; after an entry the
  button reads "Continue" (a rejection entry follows), not "Submit Scrap".
- Then "Rejection Entry": "EVENT · Asked because of: Product Change", chips "10*10 Products" (the product being left)
  and "Mandatory", a close X, "66 pcs rejected" / "1 of 1 reasons", Submit Rejection.
- Then the "In-Process Quality Check" approver panel ("Select an approver.", Ajith USA0020 selected first, Anil Kumar
  USA0001, Anil Kumar M USA0002, Sumithra USA0003; QR with countdown 58, "Approval code", Approve disabled, a close X).
- Then WAITING (20*20 Products, an IN-PROCESS QUALITY CHECK block with its approver) under the "In-Process Quality Check
  evidence" popup: "Upload ALL of the following in the APMS app...", "Image", "4m:40s", Refresh, "Hold to see screen",
  no Later.
- App: Scrap card 55 Kg and Rejection card 66 pcs, both "10*10 Products" (the old product) with the event "Product
  Change"; notifications #13359 Scrap Updated, #13363 Rejection Updated ("... of 66 ..."), #13365 "Product Changeover"
  ("At Apms Stage Test, the Control plan Machine had a product changeover by Anil kumar m from 10*10 Products to 20*20
  Products on 2026-11-12 at 17:51."), #13368 "In-Process Quality Check Approved" ("At Apms Stage Test, Control plan
  Machine for 20*20 Products was approved by Anil Kumar on 12-Nov-2026 17:51."), and after the image #13371
  "In-Process Quality Check Image Updated" ("At Apms Stage Test,Control plan Machine for 20*20 Products, approval Image
  has updated by Anil Kumar at 12-Nov-2026 17:52."). No "Job Sheet Changeover": the job sheet stayed the same.
- App Control Plan Logs ("Control Plan Logs 5", "Selected Range 12 Nov 26 08:00 to 13 Nov 26 07:59"): #365 In-Process
  Quality Check, JS26A0288, 20*20 Products, "Anil Kumar (Role)", Approved At 17:51, no Updated At and no evidence icon
  yet; older logs carry a camera icon (image sent) and a document icon (document sent).
- App Check Approval #365: "Due in 4:01", Attachments Image "Add Image" "(0/5 Added)" with "Add 1 more" in red, Submit
  disabled; Add Image offers "Take a Photo" / "Choose from Gallery".
- App Machine > Info > Production Plan ("Production Plan 3", "All production plan on the machine"): #JS26A0288
  "In-progress" (Job Schedule 12 Nov 26 17:08, "1h 0s" "Job Duartion"), a note "Drag and reorder to prioritize the HMI
  production plan with the highest priority at the top.", then #JS26A0282 and #JS26A0284 "On Hold" with drag handles,
  "End Of List".

### Batch 3 (17:53-17:55): Downtime in the app, WAITING > Machine Setup, Exit Production after the product change
**App Downtime (Machine > Downtime)**: "Selected Range 12 Nov 26 08:00 to 13 Nov 26 07:59" with a calendar button, a
timeline (10:00 ... 17:00), tiles "0.26% / 1m 34s / Setup", "83.57% / 8h 15m / Stopped", "5.28% / 31m 18s / Waiting"
(more to the right), then the sessions, newest first:
- "# Live" (approved badge) "17:51 - In Progress", 20*20 Products, Waiting, "1m 46s";
- "#657" (product changeover icon, approved badge) "17:50 - 17:51", 10*10 Products, Waiting, "1m 28s";
- "#357" (red "!") "17:48 - 17:50", 10*10 Products, Stopped, "1m 15s", "Actual Reason: Air Compressor" (the Machine Stop
  Ack said 0h:1m:16s);
- older: "#639" 15:29 - 15:29 30*30 Products Waiting 6s; "#348" (red "!") 08:00 - 15:29 30*30 Products Stopped
  7h 29m 26s "Actual Reason: No QA Image";
- a legend: Shift / Operator / Product / Production Plan / Raw Material Changeover, Product Approved, Setup Approved,
  Comment, Auth Image, Auth Audio; tabs Summary, Analysis, Details.

**WAITING > Machine Setup**: "Scrap entry" "Record scrap quantities for this product · 0 of 7 entered" - the current
product's (20*20) seven scraps (Damage Scrap KG, Process Scrap KG, reject grams G, Rejected Scrap KG, Scrap_1616 M,
Scrap_3980 M, Scrap_7262), a close X, "At least one scrap entry is required"; ten seconds later "SELECT PRODUCT SETUP TYPE
(4)" (PSType_3585 5m:00s / 2m:00s, hz 5h:00m / 1h:03m, Full Setup 4m:00s / 5m:00s, Half Setup 1m:00s / 1m:00s;
Continue disabled until one is picked), still WAITING (no auto-stop shown); then back on WAITING. No notification.

**Exit Production after the product change** (WAITING on 20*20 Products PSA0002, REJECT 66, "Add Raw Material" instead
of "Raw Material (n)" - the product has no raw material): "Exit production?" > "Scrap entry" "2 of 7 entered" (Process
Scrap and reject grams 77), no X, "Submit Scrap" > "Rejection Entry" "EVENT · Asked because of: Exit From Production",
"20*20 Products", "Mandatory", no X, two reasons (dimensional "Tap to enter", material 66), "66 pcs rejected" / "1 of 2
reasons" > IDLE.
- HMI IDLE: "IDLE | auto-logout 04:59", lock closed, the maintenance banner, "Welcome Back, Good Evening!",
  "Consistency beats speed when quality matters.", Log out, TEAMS SIGNED IN "team 2" with an edit pencil, Anil kumar m,
  OPA0003, 9620788888, 0.0 stars; "Choose where you'd like to go.": Machine Setup ("Setting,Tooling & parameters",
  "Configure equipment"), Production ("Run jobs, monitor cycles", "Ready to start"), Maintenance ("Service, diagnostics &
  alarms", "10 upcoming scheduled"), Sync Data ("View synced data or refresh it", "Approval Image Update · 1 min...").
- App: status Idle since 17:54 (no product line); Scrap card "#JS26A0288 | 77 Kg · 77 g | 20*20 Products | Anil kumar m |
  Exit From Production | 12 Nov 26 17:54" (two entries joined with " · ", each with its unit); Rejection card 66 pcs
  20*20 Products Exit From Production; notifications #13374 Scrap Updated and #13378 Rejection Updated ("... of 66 ...").

## 1. Waiting.feature

### Navigation
| # | Scenario |
|---|---|
| W-N1 | IDLE > Production opens SELECT A JOB SHEET: the run's job sheet with its products, each with GID, target, achieved and the approval icon |
| W-N2 | Continue on a product opens the In-Progress Quality Check (IPQC) approver panel: the first approver selected, a QR with its countdown |
| W-N3 | WAITING shows every button (Scrap, Rejection, Machine Setup, Switch Job, Exit Production, STOP, "Raw Material (n)", Next Actions) and every section: JOB SHEET (job sheet, product, GID, conversion "1 Pcs = 2 Kg", raw material with "<kg> Kg left · ~<kg / conversion> pcs", FIRST PIECE APPROVED approver, ID and time), LIVE PRODUCTION (production, target, current session, "n OF target APPROVED", approved, reject, completion "n / target" %), the auto-stop countdown running |
| W-N3b | The UPCOMING MAINTENANCE banner names the machine's next preventive maintenance (id, scheduled date, "complete by" date) as the customer app's Maintenance lists it |
| W-N4 | MACHINE HEALTH VITALS lists exactly the machine's healths (customer app), PPP exactly the product's Product & PPP healths |
| W-N5 | Next Actions opens "Reminders": each of the running product's reminders with "in <n> pcs" and "Every <n> pcs · stops <n> pcs after due", most urgent first, read against the job sheet's reminders in the customer app; the chip reads "In <nearest> pcs · <count>"; Close keeps WAITING |
| W-N6 | Raw Material opens the raw material list with Add New Raw Material; closing it keeps WAITING |
| W-N7 | The operator icon opens the operator's profile with Change Team; closing it keeps WAITING |
| W-N8 | Cancel on "Exit production?" and on "Stop the machine?" keeps WAITING (nothing sent to the customer app) |
| W-N9 | STOPPED main screen: the stop timer runs; Scrap and Rejection enabled; Machine Setup, Switch Job and Exit Production disabled; the bottom bar shows the tentative reason, its time, Change and Update Actual Reason |
| W-N10 | The close X on "Confirm the actual stop reason" keeps STOPPED with the tentative reason (no Machine Stop Ack) |
| W-N11 | Switch Job lists the machine's open job sheets ("SELECT A JOB SHEET (n)", each with its products count and achieved / target), the selected one's due time, and its products (GID, raw materials and scrap counts, target, achieved) with "RUNNING" on the current product; Product View lists the same; Cancel keeps WAITING |

### Positive
| # | Scenario |
|---|---|
| W-P1 | IDLE > Production > IPQC approved with the customer app's QR code > WAITING with the IPQC evidence popup and its timer; the image sent from Control Plan Logs closes it. App: IPQC notifications, Control Plan Log, status Waiting, job sheet In-progress |
| W-P2 | Scrap (manual button) with one entry: the entry has a close X and a search, "1 of n entered"; app Scrap card and details with the event "Manual Button", the Scrap Updated notification ("... during Scrap at <time>.") |
| W-P3 | Scrap with two or more entries: every entry in the card details |
| W-P4 | Rejection (manual button), one and several reasons: card, details (chip "Manual Button", reason and its group, pieces), Rejection Updated; HMI REJECT goes up by the pieces entered |
| W-P5 | Machine Setup from WAITING: the current product's scrap entry (every scrap of the product, "0 of n entered"; Q-W12 for its X and the rejection), then "SELECT PRODUCT SETUP TYPE (n)" listing exactly the machine's setup types with their Product Setup and Machine Out times, then the setup flow (already automated); app: the scrap card with its event |
| W-P5b | Machine Setup from WAITING, then back on the setup types: WAITING again with the same job sheet and product, no notification |
| W-P6 | Switch Job to the job sheet's other product: Product Change scrap ("Continue") and rejection ("EVENT · Asked because of: Product Change", the old product, Mandatory), IPQC QR approval, WAITING with the new product, its IN-PROCESS QUALITY CHECK block and the IPQC evidence popup (Image, timer, Refresh, no Later); the image sent from the app's Check Approval closes it. App: Scrap and Rejection cards on the OLD product with the event "Product Change" and their details; notifications Scrap Updated, Rejection Updated, Product Changeover ("from <old> to <new> ..."), In-Process Quality Check Approved, then In-Process Quality Check Image Updated; Control Plan Log IPQC on the new product; no Job Sheet Changeover |
| W-P6b | Switch Job to another job sheet: as W-P6, plus Job Sheet Changeover; the old job sheet On Hold, the new one In-progress in the app's Production Plan list |
| W-P7 | STOP: "Stop the machine?" (its message) > STOPPED with "Machine stopped — tentative reason" and the machine's stop reasons; app at once: status Stopped with "Tentative Reason : N/A" and "Machine Stopped". A tentative reason > its scrap entry (mandatory: no X, "At least one scrap entry is required" until an entry) > STOPPED main screen (W-N9); app: "Tentative Reason : <reason>", notifications Tentative Reason and Scrap Updated, Scrap card with the event "Tentative Reason". Update Actual Reason > "Confirm the actual stop reason" ("Tentative: <reason>. Apply the actual reason to resume.") > a reason > WAITING with a fresh auto-stop; app: "Machine Stop Ack" ("... due to <reason> on <time>. The stoppage lasted for <h:m:s>.") and status Waiting |
| W-P7b | "Change" on the tentative reason bar picks another tentative reason: the bar and the app's "Tentative Reason : <new>" follow |
| W-P7c | Scrap and Rejection entered while STOPPED: cards and notifications as on WAITING |
| W-P8 | An actual reason that asks for evidence: scrap entry and the reason image popup on WAITING; the image uploaded on that reason's downtime session in the app closes it |
| W-P9 | From the tentative reason, "Go to Machine Setup" opens the product setup |
| W-P10 | Raw Material > Add New Raw Material (raw material, serial, units) > the new serial AVAILABLE > submitted: WAITING shows its coil; app: Raw Material Updated |
| W-P11 | Operator change: operator icon > Change Team > the other team > scrap and rejection > mark attendance > Done; app: Team Attendance of the new team, changeover notifications, operator tile |
| W-P12 | The manual health warning closes when the value is sent from the customer app (Upcoming Manual Health) |
| W-P13 | Exit Production with its events on (already in the full flow) and with them off (no entries, straight to IDLE) |
| W-P13b | Exit Production after a product change: the scrap entry and the rejection entry are the NEW product's (all its scraps and reasons, "Exit From Production", Mandatory, no X); several entries at once; IDLE with its tiles and auto-logout; app: Idle, a Scrap card joining the entries ("77 Kg · 77 g") and its details listing each, the Rejection card on the new product, Scrap / Rejection Updated, the job sheet On Hold |
| W-P14 | App Downtime after a stop: a session "#<id>" "<start> - <end>", the product, "Stopped", its duration (the Machine Stop Ack's, within a second) and "Actual Reason: <reason>"; the WAITING sessions before and after it; at a product change the waiting session ends with the product changeover icon and a new one starts on the new product; the live session "# Live" "<start> - In Progress"; the Stopped / Waiting tiles grow by those durations |

### Negative
| # | Scenario |
|---|---|
| W-Ng1 | Mandatory scrap / rejection (Control Plan "Mandate Entry" on): no Skip, Submit disabled until an entry |
| W-Ng2 | Not mandatory: Skip goes on, and the customer app gets no Scrap / Rejection Updated |
| W-Ng3 | A wrong IPQC code is refused ("Invalid code. Try again.") |
| W-Ng4 | The IPQC evidence not sent in time: STOPPED with its tentative reason (like "No FPA Image") |

### Edge
| # | Scenario |
|---|---|
| W-E1 | Switch Job to the same job sheet's other product; to a job sheet with no product needing approval |
| W-E2 | A manual health deadline passing on WAITING stops the machine (time-bound: runs only when a deadline is near) |
| W-E3 | The WAITING auto-stop countdown reaching 0 stops the machine (expected tentative reason "Auto Stop" - Q-W6) |

### BVA
| # | Scenario |
|---|---|
| W-B1 | Rejection keypad: 8 digits accepted, the 9th ignored (user: 8-digit limit) |
| W-B2 | Scrap keypad: decimals and the largest value it takes |

## 2. Running.feature (machine run by the MQTT automation)

| # | Scenario |
|---|---|
| R-1 | From WAITING the machine runs: status RUNNING (HMI and app), Machine Setup disabled |
| R-2 | Production counts arrive: PRODUCTION / CURRENT SESSION / COMPLETION go up; one rejection per 5 products: REJECT goes up by one each time |
| R-3 | Reminders only while RUNNING: scrap, rejection and IPQC popups at the job sheet's "remind at" pieces (or running time) |
| R-4 | "Stop at limit": the machine stops when the limit is reached without the entry |
| R-5 | Scrap / rejection entries and Switch Job while RUNNING |
| R-6 | Operator change while RUNNING |
| R-7 | STOP from RUNNING (as W-P7) |

## 3. Questions before coding

| # | Question |
|---|---|
| Q-W1 | **RUNNING:** the HMI takes its status from the PLC (machine state register 4099), not from MQTT. If the MQTT automation sends "running" as the device, the customer app shows Running, but does the HMI screen go to RUNNING (and show the reminder popups)? If not: may the automation write the PLC's machine state / production count registers (4099-4101 on 192.168.1.5), or should RUNNING be checked in the customer app only? |
| Q-W2 | Reminder scenarios need a job sheet whose reminders are known: may the run create one with small "remind at" / "stop at" values (e.g. 5 / 10 pieces)? |
| Q-W3 | STOP reasons: which actual reason asks for the image (W-P8)? Is it set per reason in the customer app? |
| Q-W4 | Switch Job needs a second open job sheet (or product) for this machine: may the run create it? |
| Q-W5 | (batch 1) The app's Scrap badge read 5 before the new 22 Kg "Manual Button" card and still 5 after it (Rejection 5 too). Is the badge today's card count (then it did not update - a finding), or something else? |
| Q-W6 | (batch 1) Does the WAITING auto-stop countdown at 0 stop the machine with the tentative reason "Auto Stop"? |
| Q-W7 | (batch 1) After the tentative reason the scrap entry was mandatory (no X). Always, or set per reason (the HMI's "STOP-REASON SCRAP" column in Verify data > Alarms)? |
| Q-W8 | (batch 1) When the machine stopped, the app's operator tile time changed 17:45 > 17:48 and "Production: 0.0 Kg" appeared under the product. Both intended? |
| Q-W9 | (batch 1) The screenshots are of "Control plan Machine"; the automation takes the machine from the HMI's top bar, so it runs on whichever machine the HMI is registered to. Which machine will the WAITING scenarios use? |
| Q-W5 (batch 2) | The Scrap and Rejection badges stayed 5 while three more Scrap cards (22, 18, 55 Kg) and two Rejection cards (10, 66 pcs) came. Is the badge the number of cards the section shows (at most 5), or should it count today's entries? |
| Q-W10 | (batch 2) The Product Change scrap and rejection entries have a close X although marked Mandatory (Exit From Production's have none). What does the X do: cancel the switch, or skip the entry? |
| Q-W11 | (batch 2) The Product Change rejection entry shows "EVENT · Asked because of: Product Change"; its scrap entry shows no event line. Expected? |
| Q-W2 (batch 2) | The job sheet's reminders show on the HMI (IPQC every 30 pcs, Rejection every 50, Scrap every 70, each "stops 10 pcs after due"). Plan: read them there and compare with the job sheet in the app, no new job sheet - unless RUNNING needs smaller values to reach them quickly |
| Q-W12 | (batch 3) Machine Setup from WAITING showed the scrap entry ("0 of 7", with a close X, no event line) and ten seconds later the setup types, with no rejection entry seen. Was the X tapped (skipping the "Production To Setup" scrap)? Is a rejection entry asked here when the event is on? |
| Q-W13 | (batch 3) After the switch to 20*20 Products the HMI REJECT read 66 - the Product Change rejection, which the app records on 10*10 Products (REJECT was 15 on 10*10). Should that rejection count for the new product? |
| Q-W14 | (batch 3) Downtime: the stop sessions #357 and #348 carry a red "!" that the legend does not explain. What does it mean - a reason that needs an image (Auth Image) still missing? |

## 4. Findings from the screenshots (to confirm)

| # | Where | What |
|---|---|---|
| F-W1 | App M2 Scrap / Rejection badge | Stayed 5 after new cards (Q-W5) |
| F-W2 | App Machine > Info > Production Plan | "Job Duartion" - spelling, should be "Job Duration" (also seen on the Production Plan screens, PRODUCTION_PLAN_FINDINGS.md) |
| F-W3 | App notification "Product Changeover" | Its time reads "on 2026-11-12 at 17:51"; every other notification writes "12-Nov-2026 17:51" |
| F-W4 | HMI REJECT after a product change | 66 on the new product = the Product Change rejection the app files under the old product (Q-W13) |
| F-W5 (WITHDRAWN 2026-11-13) | HMI, Switch Job on Quick QA | Not an app defect. After the Switch Job's In-Process Quality Check approval the HMI asks for the new job sheet's raw material ("Raw Materials - Load serials for this product", serial card, "Select a raw material" until one is picked, then "Submit"); the switch completes only with that Submit, and then the "In-Process Quality Check evidence" popup opens (Image, about 5 min, Refresh, no Later) and the app gets its Control Plan Log (#390 on 2026-11-13). Runs 14-21 waited for the popup before the raw material step. The journey now loads the raw material first. |
| F-W6 (server, over) | stage backend, `GET https://stage-hmi.apmsai.com/api/v1/machine-sync/?version=2.0.8.1` for Quick QA | 200 until 21:01:15 on 2026-11-12, then 500 `{"detail":"Unhandled exception occurred."}` on every call from 21:10:50 until at least 07:05 on 2026-11-13; 200 again at 08:23. The overdue-evidence idea does not hold: on 2026-11-13 the clean-up sent a Setup Verification evidence 23 minutes overdue (log #382) and machine-sync kept answering 200. Cause unknown; the backend team has the server log for 2026-11-12 21:10:50, machine 5 / device DRA0001. |
| F-W7 (finding) | customer app machine view, Scrap list (journey run 19, 2026-11-13 08:53) | The manual scrap's "Scrap Updated" notification arrived on time, but its card ("9 Kg ... Manual Button ... 08:51") was missing from the machine view's Scrap list through eight pull-to-refreshes over 60 s; it showed between 95 s and 200 s after the HMI entry. Again in run 22 (manual rejection, 102 s) and run 23 (manual rejection, 180-240 s), each time with the notification on time and the HMI's MQTT outbox empty (the HMI had sent it). In runs 10-14 these cards showed in 13-16 s. The journey now waits up to 300 s and prints a FINDING when a card takes longer than 60 s. |
| F-W8 (security) | HMI app 2.0.8.1, system journal (`journalctl -u apms-hmi-under-test`) | The HMI app writes its QR-signing secret ("[QrCrypto] Secret = ...") and each approval QR's one-time code ("QR payload generated: ... otp=...") into the system journal in plain text, next to the MQTT login token. Anyone with a shell on the HMI can read them. They should not be logged. (The values are not repeated here.) |
| F-W9 (testability) | HMI WAITING > operator name (top bar) > Operator Profile > Change Team | Each team card is one accessibility node whose text is the team CODE ("OT002") and description the team lead ("Aru"); the team NAME drawn on the card ("APMS Team 001") is not in the tree, unlike TEAM LOGIN's cards (name + lead). The journey finds the card by the lead read for that team on TEAM LOGIN. Please expose the name (or an id) on the card. |
| F2, F3 again | App notifications | "Test,Control plan Machine" (no space) and "has updated by" in In-Process Quality Check Image Updated; "during Scrap" for every event (Manual Button, Tentative Reason, Product Change) - already recorded in HMI_PRODUCTION_SETUP_COVERAGE.md |

## 5. Notes for the code (what the screenshots change in the existing checks)

- The app's Scrap card joins several entries with " · " ("77 Kg · 77 g", each with its own unit): the card check must
  compare every entry; today's check takes one quantity.
- The scrap entry's button is read, not assumed: "Continue" when a rejection entry follows (Product Change), "Submit
  Scrap" at Exit From Production.
- Close X per entry: Manual Button and Product Change entries have one; the stop's scrap and Exit From Production's
  have none.
- WAITING shows "Raw Material (n)" for a product with raw materials and "Add Raw Material" for one without.
- The app's Production Plan list (Machine > Info > Production Plan) shows every plan of the machine with its status on
  one screen: the In-progress / On Hold check can read it there.
- Notification times: "12-Nov-2026 17:51" everywhere except Product Changeover ("on 2026-11-12 at 17:51", F-W3) and the
  Machine Stop Ack duration "0h:1m:16s".

## 6. Answers (user, 2026-11-12 evening) and today's end-to-end journey

| # | Answer |
|---|---|
| Q-W12 | Scrap / rejection per event follow the machine-level event configuration (mandatory or optional); with the mandatory toggle off the entry offers Skip. The journey works with every event mandatory first. |
| Q-W13 | At a product change the scrap and rejection are entered for the OLD product. |
| Q-W14 | The red "!" on a downtime session = its authorized (actual) reason was not updated in the session. |
| Running | Skipped in today's journey (the MQTT automation replays another session's captured payloads as the device; settled later). |
| Operator change | Operator (top bar) > profile > Change Team > the other team > scrap and rejection > that team's Team Attendance > WAITING with the new team. |
| Switch Job | To a different job sheet the run creates once (`target/hmi-job-sheet-2.properties`), same product as the first. |
| Machine | Quick QA APMS Production Machine; IPQC is asked only at Switch Job / production start, not after the setup's Proceed To Production. |

The journey: `HmiEndToEnd/RegisterToProductionAndLogout.feature` (@hmijourney), runner `HmiFullJourneyRunner`
(`mvn test -Dtest=HmiFullJourneyRunner -DdevicePin=1234`); the demo journey (RegisterToProductSetup.feature,
HmiEndToEndRunner) is unchanged. What its first run confirms (no screenshot showed it):
- the manual Rejection entry's event line and mark (read and printed, not asserted);
- the Switch Job to a job sheet with the same product: its entries' event (read from the HMI and checked in the app),
  that IPQC is asked, and which notifications come besides Scrap / Rejection Updated and the IPQC ones;
- the Machine Setup event name "Production To Setup" (from the requirement text);
- the operator change screens (profile from the top-bar name, the team list) and who "operated" its scrap / rejection;
- timing: WAITING stops itself when its auto-stop countdown (about 5 minutes) runs out, and the tentative reason has a
  time limit ("Tentative reason time completed") - the journey's customer app checks must fit in those windows.
