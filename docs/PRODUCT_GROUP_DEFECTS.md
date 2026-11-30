# Product Groups — app behaviour and open questions

Read off build APMS__07 on 2026-10-24 with `diagnostics/ProbeProductGroupRules`
(`mvn -o test -Dtest=ProbeProductGroupRules -Dudid=emulator-5554 -DdevicePin=1234`, screen dumps in
`target/ids/pgroups-*.xml`). The suite in `features/CustomerLogin/Configurations/ProductGroups` asserts this behaviour.

## For product to confirm

| # | Behaviour | Question |
|---|-----------|----------|
| 1 | The list search matches the **Name** only; searching an existing Code lists nothing. | Is search by Code expected? |

## Decided

- Duplicate Names and duplicate Codes (in any letter case) are allowed by design — product decision, 2026-10-24.
  The suite saves a group with another group's Name and with another group's Code and expects both to succeed.

## What the screens do

- Name and Code are required; an empty or spaces-only value shows `Product Group Name *, This field is required`
  (and the same for Code) in the field hint. Description is optional.
- Name and Code keep 50 characters, Description 250 (its hint counts `Description (n/250)`). All three are saved trimmed.
- No popup has a Status control; the list row shows the status (`Active`).
- The exit Confirmation Alert appears after any typed change, and not when the form is untouched, a typed value was
  cleared again, or the saved value was retyped.
- Save without a change still reports "Record updated successfully".
