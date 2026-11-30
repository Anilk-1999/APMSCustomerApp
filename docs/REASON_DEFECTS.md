# Reasons — defects and missing ids

Found while automating the module on 2026-10-25, against APK APMS__07 on a 720x1600 Android emulator, unit
"Apms Test Unit 5.". Each item can be reproduced by hand, and names the diagnostic that captured it so the evidence
can be taken again.

## Status on the QA build 1.0.22-qa.40 (2026-10-30, com.apms.ai.qa, unit "Apms Stage Test.")

- **2 is fixed**: Submit on Add New Reason now shows "Success / Record created successfully".
- **1 is still there, in a new form**: after Review Deletion the banner reads "Success / Deletion queued for processing"
  and the Reason leaves the list at once (no "Delete Pending" row any more); its name is back in the Reason Name
  dropdown at once. Saved again under that name, the Reason gets the deleted Reason's #ID: two scenarios in a row both
  created "Area Cleanup" as #ALA0220, and a third save of the name was gone by the time it was searched.
- The delete-flow scenarios still expect "Delete Pending" and fail on that step; they are not updated yet (delete flows
  are deferred).

---

## 1. A queued delete also removes a new Reason saved under the same name

**Severity: high — a Reason the user just created disappears.**

Deleting a Reason is queued: the row reads "Delete Pending" for about 1–2 minutes before it leaves the list. The Reason
Name, though, comes back to the Reason Name dropdown as soon as the delete is queued. A Reason saved under that name in
those minutes gets the deleted Reason's #ID, and when the queue runs, the new Reason disappears along with the old one.

Seen twice in the device run of 2026-10-25:

- The list showed two rows with the same #ID at once:
  `#ALA0117 / alarm name ftc / Delete Pending / ...` and `#ALA0117 / alarm name ftc / Active / ...`.
  A few minutes later, neither was listed.
- A Reason created as "alarm name ftc" while the earlier "alarm name ftc" (#ALA0117) was still Delete Pending was gone
  by the time it was searched: "Reasons 0 — No results found". Its name was back in the dropdown.

The suite now avoids such names: the ledger remembers each queued delete until the queue has run. One scenario tagged
`@appdefect` in `ReasonCreation.feature` ("A deleted Reason's name stays out of the Reason Name dropdown until its delete
has run") passes once the app is fixed.

**Suggested fix:** keep the name out of the dropdown until the queued delete has run, or give a Reason saved under that
name a new #ID that the queued delete does not touch.

---

## 2. Creating a Reason shows no success message

**Severity: medium — the user gets no confirmation that the save worked.**

Fill Add New Reason (Name, Type, Group) and tap Submit. The popup closes and the list comes back with the new Reason,
and nothing else: no banner, no toast. Editing a Reason shows "Success / Record updated successfully", and every other
configuration module confirms a create with "Record created successfully".

Captured with `diagnostics/ProbeReasonCreateBanner`, which prints every label for 8 seconds after Submit:

```
[RB] submitting 'alarm name ftc'
[RB]    +1599ms "Apms Test Unit 5."
[RB]    +2298ms "Reasons / 19 / All Reasons In The Unit"
[RB]    +2518ms "#ALA0117 / alarm name ftc / Active / Mechanical / Reason Group / Downtime / Reason Type"
[RB]    +4486ms "Search"  "Add"  "Sort"  "Filter"
```

The suite keeps this as one scenario tagged `@appdefect` in `ReasonCreation.feature` ("Creating a Reason confirms the
save with a success banner"). It is left out of normal runs and passes once the app shows the banner.

**Suggested fix:** show "Success / Record created successfully" after a create, as the other modules do.

---

## 3. Machine Subscription popup reports its controls in the wrong place

**Severity: medium for assistive technology. Automation works around it.**

Inside the Machine Subscription popup, the accessibility tree reports Submit away from where it is drawn. The gap
changes with the popup's content:

| Popup content | Submit gap (painted minus reported centre) |
|---|---|
| empty | +21 px |
| two saved machines | -23 px |
| one unsaved machine just added | -287 px |

A tap on Submit's reported box did not save the subscription. The popup stayed open, and the next steps found it still
on screen. A tap where the navy bar is painted saved at once. This is the same fault as the subscription popups of
Machines, Product Setup Types and Users (see the earlier defect notes for those modules).

Captured with `diagnostics/ProbeReasonSubscription` (it prints "dialog Submit gap" each time it taps inside the popup).

**Suggested fix:** keep the popup's semantics bounds in step with its layout when its content changes.

---

## 4. After a removal, the remaining machine keeps the removed machine's ids

**Severity: low for users. It breaks any tool that finds a machine by its id.**

In Machine Subscription with "#MCA0082 / . dup prod." and "#MCA0084 / . monitor", remove the first one. The popup then
shows one row, "#MCA0084 / . monitor", but that row's remove button and image still report the ids of the machine that
was removed:

```
content-desc="#MCA0084&#10;. monitor"
resource-id="machinePopup_machineImage_MCA0082"
resource-id="machinePopup_removeBtn_MCA0082"
```

The ids are right again once the popup is closed and reopened. Captured in the device run of 2026-10-26 (the failure
dump of "Remove one of two machines and save"). It is held by one scenario tagged `@appdefect` in
`ReasonMachineSubscription.feature`.

**Suggested fix:** key each subscribed row by its machine, not by its position in the list.

---

## 5. Review Deletion says the same thing twice

**Severity: low — wording.**

Deleting a Reason that machines subscribe to shows the impact in two places. The note under the Reason reads:

```
alarm name ftc can be deleted — no replacement is required. 1 machine(s) subscribe to this reason and will be
unsubscribed when it is deleted.
```

Directly below it, under "Deletion impact / Deleting this reason will also apply the following changes.", the dialog
lists the same sentence again: "1 machine(s) subscribe to this reason and will be unsubscribed when it is deleted."
The "(s)" plural is also left in the text.

**Suggested fix:** keep the impact under "Deletion impact" only, and write "1 machine subscribes" and
"2 machines subscribe".

---

## 6. Turning Timeout on is not treated as an unsaved change

**Severity: low.**

On Add New Reason, turning Timeout on and then tapping the close X closes the popup without the Confirmation Alert.
Choosing a Reason Name or a Reason Type does raise "Are you sure you want to exit? Any unsaved changes will be lost.".
So the Timeout switch is the one change the popup discards without asking.

Captured with `diagnostics/ProbeReasonRules`.

**Suggested fix:** count the Timeout switch as a change, like the dropdowns.

---

## 7. Edit fills an empty Stop Trigger with "0s"

**Severity: low — Add and Edit disagree.**

On Add New Reason, turning Timeout on shows an empty Stop Trigger, and saving it so is refused with "Stop Trigger *,
This field is required". On Edit Reason, for a Reason saved with Timeout off, turning Timeout on shows the Stop Trigger
as "0s", and saving is refused with "Stop Trigger *, Time must be at least 1 minute". "0s" looks like a value the user
set, though nobody set one.

Seen in the 2026-10-25 device run ("Turn Timeout on with a Stop Trigger of five minutes, then turn it off again" and
"Saving with Timeout on and no Stop Trigger is refused" in `ReasonUpdate.feature`).

**Suggested fix:** show the Stop Trigger empty in Edit too, with the same "This field is required" message.

---

## 8. Controls without a resource-id

The suite reaches these through their text, which breaks as soon as the wording changes or the app is translated:

| Screen | Control | Read today by |
|---|---|---|
| Reasons list | row status, Reason Group and Reason Type | the row's content-desc, line by line |
| Add / Edit / View Reason | popup title ("Add New Reason", "Edit Reason", "View Reason") | its text |
| Add / Edit / View Reason | the #ALA id label | its text pattern |
| Add / Edit / View Reason | Timeout note | its text |
| Select Duration | title and the current value ("Select Duration / 00:01:30") | its text |
| Delete Pending row | the "Delete Pending / You'll be notified once this reason is deleted." message | its text |
| Review Deletion | title, note and the "Deletion impact" block | their text |
| Machine Subscription | title, the "Add Machines" label and its count | their text |
| Machine Subscription | each subscribed row ("#MCA0084 / . monitor") | its text |
| Select Machines | title and its "N selected" count | its text |
| Select Machines | Clear | its text |
| Action Menus | the sheet itself and its scrim | their text ("Action Menus", "Scrim") |

---

## Behaviour confirmed and covered (not defects)

- A Reason Name comes from a fixed pool. A saved Reason takes its name out of the Reason Name dropdown, and deleting it
  gives the name back (as soon as the delete is queued, see item 1).
- A delete asks twice (Delete Confirmation, then Review Deletion) and is queued. The row shows "Delete Pending" for
  about 1–2 minutes. During that time, tapping the row shows "Delete Pending / You'll be notified once this reason is
  deleted.", a swipe offers neither Edit nor Delete, and a long press opens nothing.
- Machine Subscription saves an empty list ("Record updated successfully"), so the last machine can be removed.
- The Select Machines sheet leaves out machines the Reason already holds. Its search matches part of a name and ignores
  case. After a search, Select All ticks only the machines found. Submit stays disabled until a machine is ticked.
- Select Duration refuses less than 1 minute ("Duration should be at least 1 minute") and goes up to 23h 59m 59s.
