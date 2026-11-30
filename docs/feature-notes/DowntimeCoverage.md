# Downtime: requirement to scenario traceability

The Downtime module of the customer app (Insights > Machines > a machine > Information > Downtime) has three tabs:
Summary, Analysis and Details. The features live in `src/test/resources/features/CustomerLogin/Insights/Machines/HmiDowntime/`:

| Folder | Feature | Runs without the HMI |
|---|---|---|
| `downtimeSummary/` | DowntimeSummary.feature | yes |
| `downtimeSummary/` | DowntimeDailyCheck.feature | yes: reads only, for the daily check on the production app |
| `downtimeSummary/` | HmiSessionSequences.feature | no: drives the HMI, then reads the sessions back |
| `downtimeDetails/` | DowntimeDetails.feature | yes |
| `downtimeAnalysis/` | DowntimeAnalysis.feature | yes |

Runner: `HmiDowntimeRunner` (tag `@downtime`, leaves out `@notimplemented`, `@appdefect`, `@manual`): every folder.

Daily check (user, 2026-11-22: "daily in production apk need to check those scenarios"): `DowntimeDailyRunner` runs
only `downtimeSummary/DowntimeDailyCheck.feature` (tag `@downtimedaily`), the yesterday scenarios moved there from the
three tab features: @summaryyesterday, @summarystatusfilteryesterday, @detailsyesterday, @detailsrangeyesterday,
@detailsfilters, @analysisyesterday, @analysisrange and @summaryallmachines. Nothing in it saves or changes data. On the
production app: `-Dapp=<the production APK>` (or `-DappPackage=` when installed), `-DappEnv=<its login footer word>`,
the production login and the production machine in the settings the Background loads. Not yet run on the production
app.

Tags: feature `@downtimesummary` / `@downtimedetails` / `@downtimeanalysis` / `@hmisessions`; test type `@navigation`,
`@positive`, `@negative`, `@edge`, `@bva`, `@sanity`; priority `@p1` / `@p2`; `@smoke` for the core checks; one tag
per scenario (`@summaryyesterday`, `@detailstoday`, ...). Daily morning sanity: `@sanity or @smoke`.

## How the lists are read

The Summary's session list and the Details' event list are read page by page. On a long or finished day the app's
accessibility tree goes stale within one Appium session (cards keep their places but are cut by the list's old edges,
then vanish); a new UiAutomation connection reads it right. So every read is checked against the screenshot (card
edges on the white card blocks, every white block inside the list's grey frame is a card in the tree), and when the
Appium tree does not match within 5 s the list is read over adb (`uiautomator dump`, a fresh connection each time)
with the Appium session released and attached again afterwards (without starting the app's activity, which would
close an open sheet). The Summary list is flung to its foot first and read upwards (oldest first), as the user asked.

## Requirements and the scenarios that cover them

### Summary

| Requirement | Scenario(s) |
|---|---|
| Navigation, title, path, tabs, status cards, shift chips, hour chart, legend | @summaryscreen |
| Default Running and Stopped cards selected; unselecting lists every status | @summaryscreen |
| Today's range (first shift start to one minute before it next day) | @summaryscreen, @summaryrefresh |
| Yesterday's range | @summaryyesterday, @summarystatusfilteryesterday |
| A day after today cannot be picked | @summaryfuturedate |
| A day without data: "No Sessions Occurred", nothing else | @summarynodata |
| Going back to today refreshes range, default cards, live session | @summaryrefresh |
| Session order bottom to top, start and end, consecutive (no gap or overlap) | @summarytoday, @summaryyesterday |
| Each session's duration = start to end (minute precision, 0-second sessions across a minute allowed) | @summarytoday, @summaryyesterday |
| A finished day adds up to 24 hours; the session holding midnight lasts across it | @summaryyesterday |
| Every card shows number, start, end, status, duration; Stopped shows its (actual or authorized) reason | @summarytoday, @summaryyesterday |
| Each status card = the sum of its sessions; all cards = all sessions; percentages | @summarytoday, @summaryyesterday |
| Each status card selected alone lists only its sessions, adding up to its card | @summarystatusfilter (today), @summarystatusfilteryesterday |
| Live session at the top, only one | @summarytoday, @summaryrefresh |
| Zero-second sessions | @summaryzerosecond |
| Duration formats (s, m s, h m s; cards m s, h m) | @summarydurationformat |
| A sheet repeats its card (status, number, start, end, duration, reason) | @summarysheet |
| Log Off and Idle cards open no sheet | @summarysheet |
| Session order rules (the user's table, Bypass to Log Off, Power Cut, changeovers) | @summarytoday, @summaryyesterday, HMI scenarios |
| Every machine of the machine dropdown: yesterday complete and adding up, machine by machine; switching refreshes; no session of the machine before | @summaryallmachines |

### Details

| Requirement | Scenario(s) |
|---|---|
| Navigation, path, same range as the Summary, default status, dropdown options, live-session note | @detailsscreen |
| Each status lists exactly the Summary's finished sessions of that status (count, number, times, duration), live left out | @detailstoday, @detailsyesterday |
| "Yesterday" range | @detailsrangeyesterday |
| Operator, Operator Team, Shift, Product filters list only their own events, as many as they count; Clear All | @detailsfilters |
| Empty range: "No Events Occurred", Event List 0 | @detailsnodata |
| Custom calendar offers today, not tomorrow | @detailsfuturedate |

### Analysis

| Requirement | Scenario(s) |
|---|---|
| Navigation, path, same range as the Summary, Total Hrs = range length, no error alert | @analysisscreen |
| Every figure reads as the Summary's status card | @analysisyesterday |
| Every figure adds up the finished sessions (live not considered) | @analysisyesterday, @analysistoday |
| MTTR = Stopped time per stop, MTBF = Running time per stop | @analysisyesterday, @analysistoday |
| Highlights (Reason, Product, Product Setup Type: top value, its time, shares) for every card with time | @analysisyesterday |
| "Yesterday" range | @analysisrange |

### Stopped sessions: authorization, comment, voice and photos (tag `@stopupdates` / `@authorization`)

These scenarios change real data: each positive one adds to (or authorizes) one Unauthorized stop of the last week,
picked by the run from the app's own list (user's go-ahead, 2026-11-22). Any such stop will do (user, 2026-11-22):
the Summary looks only at the first two pages of each day's Stopped list, from today back, and takes the first card
whose only icon is the red Unauthorized mark (nothing added, so the counts checked start from zero); a day whose first
pages hold none is passed over for the rest of the run, and whole days are read only when no day's first pages hold
one. The Details picks the newest Unauthorized stop whose sheet offers "+ Authorize Reason".

The icon legend (at the list's foot) is saved per app build and screen size under `target/downtime-legend/` and read
from there in later runs, so the list is not flung to its foot for it again. Finished days found with no stop, or with
their first pages used up, are kept in `target/downtime-days.properties` (per machine) and not opened again.

| Requirement | Scenario(s) |
|---|---|
| Authorize a stop's reason with a comment: snackbar, Details card Closed + reason, sheet shows reason, who and comment, no Edit/Authorize left, Summary card authorized with the Comment icon | @detailsauthorize |
| Submit without an authorized reason saves nothing, the stop stays Unauthorized | @detailsauthorizenoreason |
| Summary Edit: the Authorized Reason only for a stop whose sheet offers "+ Authorize Reason"; empty counts 0 / 2 and (0/10 Uploaded) | @summarystopcomment |
| Comment added: snackbar, card keeps Unauthorized and gets Comment, same comment on the Summary and the Details sheets, "Session Updated" notification naming the session and the user | @summarystopcomment |
| Comment changed: the popup opens with the saved one, the new one replaces it on both sheets, notified | @summarystopcommentupdate |
| Voice message: 1 / 2, Auth Audio icon, listed on both sheets, notified | @summarystopvoice |
| Photo (camera): (1/10 Uploaded), Auth Image icon, on both sheets, "Session Updated" and "Stop Reason Image Updated" notifications | @summarystopphoto |
| Comment + photo + voice in one save: all three icons, all three on both sheets, one notification naming all three | @summarystopcombined |
| Close with nothing changed: no question; with changes: "Confirmation Alert", its X keeps the popup and what was typed, "Yes, Exit" saves and notifies nothing | @summarystopexit |
| Submit with nothing added saves and notifies nothing | @summarystopemptysubmit (`@appdefect`: on qa.76 nothing is saved, but the app shows "Success \| Updated Successfully." and sends "Session Updated ... the Session for session ID 472 ... was updated") |
| Comment at most 250 characters | @summarystopcommentlimit |
| At most 2 voice messages ("Maximum recordings reached"), deleting one offers recording again | @summarystopvoicelimit |
| A camera photo of the last 3 hours is added from the gallery | @summarystopgallery (the newest picture must be a camera photo of the last 2 hours: an earlier run's is used again, else the device's camera app takes one) |

The gallery takes only camera photos of the last 3 hours; screenshots, WhatsApp and downloaded images are refused
(the app's rule, user 2026-11-22), silently - the count stays as it was, no message.

Not automated, and why:

- Screenshot refused: left out on the user's word (2026-11-22). The customer app also blocks screenshots of itself.
- A camera photo older than 3 hours refused: needs a known old camera photo on the device, found through a long
  scroll of the photo picker (the first try did not find it); a manual check.
- At most 10 images: 10 photos per run; a manual check.

App findings from these flows (2026-11-22, qa.76):

- "+ Authorize Reason" is offered only for some reasons: every "Band feed" stop had it (also #473 after a photo was
  added); "No Raw Material", "No Scrap Entry", "RLA Material Break Down" and "In Progress Quality Check" stops are
  Unauthorized too but offer only Edit. Confirm this is configured (reason master), not a defect.
- Submit with no authorized reason shows "Success | Updated Successfully." and saves nothing: a misleading message,
  no validation.
- An authorization's notification says only "the Comment for session ID ... was updated" - nothing about the
  authorized reason.
- "Stop Reason Image Updated" is stamped with the time the photo was taken, before Submit; a photo discarded with
  "Yes, Exit" sends none (@summarystopexit, green 2026-11-22).
- Analysis today counts the live session although its note says "Live session data is not considered." (@analysistoday,
  `@appdefect`, 2026-11-22 21:06: Log Off 13h 16m on the Analysis; the finished Log Off sessions 11h 59m 59s, with the
  live one 13h 15m 23s).
- Picking "Control plan Machine" in the Downtime Summary's machine dropdown once opened that machine's view
  (Information) instead of its Downtime Summary (2026-11-22 23:13; the same pick an hour earlier opened the Summary).
  The run logs it as "[App finding]" and opens the Downtime from the machine view.
- The same gallery photo chosen twice is added twice: "(2/10 Uploaded)" (run-gal7, #471, nothing saved). Asked the
  user whether a duplicate must be refused; until then no scenario asserts either way.

## Results

2026-11-22, emulator APMS_Automation_35, qa.76 (each scenario run on the device; stop numbers are the ones the run
picked):

| Scenario | Result | Data |
|---|---|---|
| @detailsauthorize | passed | #475 authorized (Air Compressor) |
| @detailsauthorizenoreason | passed | #480, nothing saved |
| @summarystopcomment | passed | #477 |
| @summarystopcommentupdate | passed | #476 |
| @summarystopvoice | passed | #474 |
| @summarystopphoto | passed | #473 |
| @summarystopcombined | passed | #472 |
| @summarystopexit | passed | #471, nothing saved |
| @summarystopcommentlimit | passed | nothing saved |
| @summarystopvoicelimit | passed | nothing saved |
| @summarystopemptysubmit | failed: app defect (`@appdefect`) | #472 |
| @summarystopgallery | passed (120 s, was 385 s) | #470, nothing saved |

**Full green, 2026-11-22 22:38 to 2026-11-23 00:20** (every scenario that needs no HMI: `@downtime and not
@hmisessions and not @appdefect`, 34 scenarios): 30 passed in one run (4615 s); the 4 that failed were run again after
an emulator restart and passed (695 s): @analysisscreen (the app left mid-scenario by a stopped run before),
@summaryallmachines (the machine dropdown once opened a machine view, now handled and logged), @summarystopcombined (a
recording's stop tap the busy app let go by, now tapped again), @summarystopgallery (the emulator, up 8 h, load 6-8,
had lost Wi-Fi). Not run: HmiSessionSequences.feature (needs the HMI device). Skipped steps: none.

Second run, 2026-11-22 20:27, after the pick changed to "any stop with nothing added" (`@stopupdates and not
@appdefect`, 9 scenarios, 1238 s):

| Scenario | Result | Data |
|---|---|---|
| @summarystopcomment | failed: #470's Edit offered "Select Authorized Reason" (the step assumed it never does; it depends on the stop's reason). Step changed to: the popup offers it exactly when the sheet offered "+ Authorize Reason" | #470, nothing saved |
| @summarystopcommentupdate | failed: 19 Nov took over 15 s to load after the date was picked (the wait is 30 s now) | none |
| @summarystopvoice | passed, 250 s (88 s of it reading the icon legend once; it is saved now) | #470 (19 Nov) |
| @summarystopphoto | passed, 190 s | #469 (19 Nov) |
| @summarystopcombined | passed, 243 s (42 s the Details list loading) | #437 (18 Nov) |
| @summarystopexit | passed, 143 s | #395 (17 Nov), nothing saved |
| @summarystopcommentlimit | passed, 66 s | #395, nothing saved |
| @summarystopvoicelimit | passed, 73 s | #395, nothing saved |
| @summarystopgallery | passed, 68 s | #395, nothing saved |

Still to do: the Details' own Edit flow (Edit there also offers the Authorized Reason), at most 10 images, and the
HMI end-to-end scenario (needs the HMI).
