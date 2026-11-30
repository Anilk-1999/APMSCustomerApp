# Users — defects found while automating Add New User

Found on 2026-10-10 against APK `APMS__03` (versionCode 35) on a 720x1600 Android emulator
(`APMS_Automation`). Both are reproducible by hand; each names the evidence that captured it.

Missing accessibility ids on the User screens are tracked separately in `USER_MISSING_IDS.md`.

---

## 1. "Phone Number Already Exits" — spelling

**Severity: low, but it is on a screen every administrator sees.**

Submit the Add New User form with a phone number that already belongs to another user. The alert
banner reads:

```
Alert | Phone Number Already Exits
```

"Exits" should be "Exists". The equivalent email message is spelled correctly:

```
Alert | Email Already Exists
```

Captured by diffing the screen across the Submit tap (`BasePage.reportSubmitAnswer`), logged as
`[Users] Submit answered: …` on every run.

**Suggested fix:** correct the string. Worth grepping the API's message catalogue for the same
typo elsewhere — the message is server-authored, not in the app binary, so it is not in the Flutter
source.

---

## 2. The back arrow discards a selected Role without asking

**Severity: medium — unsaved work is lost with no warning.**

Add New User guards against losing unsaved input: tap the back arrow after typing into any text
field and a Confirmation Alert appears ("Yes, Exit" / cancel). That guard does not cover dropdown
selections.

Measured over a full 72-scenario run:

| form state when back is tapped | Confirmation Alert |
|---|---|
| any text field typed into, even 5 characters | yes |
| nothing entered at all | no (correct) |
| a Role chosen from the dropdown, nothing typed | **no — the choice is discarded silently** |

The selection is genuinely committed before the back arrow is tapped: the automation reads the
Roles control back and it returns `Admin`. So this is not a case of the dropdown failing to apply
the choice — the form holds it, then drops it without asking.

A user who picks a Role, then taps back intending to confirm they meant to leave, is not asked and
loses the selection.

**Suggested fix:** include dropdown and picker selections (Role, Blood Group, Teams, DOB, DOJ) in
whatever dirty-check currently drives the Confirmation Alert, so it reflects any unsaved change
rather than typed text only.

The automation covers this scenario and asserts the Confirmation Alert appears. It is tagged
`@appdefect` so it does not fail the suite while the behaviour stands; removing that tag is the
check that it has been fixed.
