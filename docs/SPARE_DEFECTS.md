# Spares — app behaviour and open questions

Read off build APMS__07 on 2026-10-24 with `diagnostics/ProbeSpareRules`
(`mvn -o test -Dtest=ProbeSpareRules -Dudid=emulator-5554 -DdevicePin=1234 [-Dsections=...]`, screen dumps in
`target/ids/spares-*.xml`). The suite in `features/CustomerLogin/Configurations/Spares` asserts this behaviour.

## Defects

| # | Defect | Scenario |
|---|--------|----------|
| D1 | The **Spare Code field takes 50 characters, but Submit and Save refuse more than 20** with the banner `Alert / Spare code must not exceed 20 characters`. The 20-character limit is the rule (confirmed by QA, 2026-10-24); the field should stop at 20, as Name stops at its limit, instead of letting a user type a code the app will not save. | `SpareCreation.feature` "The Spare Code field stops at 20 characters, the limit the save enforces" (`@appdefect`, excluded from runs until fixed). The BVA scenarios save a 20-character code and expect a 21-character one to be refused with that banner. |

| D2 | The **Remarks field in Spare Stock Update counts `(n/250)` and takes 250 characters, but Save refuses more than 50** with `Remarks (n/250) *, Maximum 50 characters allowed`. The counter promises a limit the save does not honour. | `SpareStockUpdate.feature` "The Remarks field stops at 50 characters, the limit the save enforces" (`@appdefect`). The BVA scenarios save 50 characters and expect 51 to be refused with that message. |

## For product to confirm

| # | Behaviour | Question |
|---|-----------|----------|
| 1 | The **Spare Code is saved in lower case**: `SPP87036` typed in Add is listed and shown in View and Edit as `spp87036`; the same on Edit (`SPQ47882` -> `spq47882`). | Is lower-casing the code intended? The suite currently expects the lower-case form. |
| 2 | Duplicate Names and duplicate Codes are both accepted: a second spare with an existing name, or with an existing code, is created with its own ID. | Are duplicates allowed by design, as for Product Groups? The suite currently expects both to succeed. |

## What the screens do

- Spare Name, Spare Code, UOM and Current Stock are required; an empty or spaces-only value shows
  `<label> *, This field is required` in the field hint (`UOM *, This field is required` in the dropdown's label).
  Description is optional.
- Name and Code keep 50 characters, Description and Remarks 250 (their hints count `(n/250)`); the save then
  refuses a Code over 20 characters (defect D1) and Remarks over 50 (defect D2). Name, Code and Description are
  saved trimmed.
- Current Stock and New Update Stock open the **number keypad**, so a user cannot type letters; the suite never types
  them. The keypad does have the decimal point and the minus key:
  - `-5`, `1.2.3` -> `Enter a valid number`;
  - more than 6 digits before the point or more than 2 after it -> `Max 6 digits before and 2 decimals allowed`;
  - `.5`, `5.`, `0`, `00`, `999999.99` are accepted. A stock is shown as a decimal number (`10` -> `10.0`).
- The UOM dropdown has its own `Search...` field. UOM can be changed in Edit; it is read-only in View and Stock Update.
- Current Stock is read-only in Edit: the stock changes only through **Stock Update** (long press -> Action Menus ->
  Stock Update), and a saved New Update Stock **replaces** the Current Stock (10 -> 5 -> 2.25). The row then shows
  the remark of the latest update. New Update Stock and Remarks are both required.
- No popup has a Status control; every spare is listed `Active`, and the Filter offers only `Active` under Status.
- The list search matches the Name (any letter case) **and** the Spare Code.
- The exit Confirmation Alert appears after any typed value or a chosen UOM, and not when the form is untouched or the
  saved name was retyped.
- A 250-character Description grows the popup to full height, which puts its Close X under the status bar; a tap at
  the X's centre then never reaches the app. `SpareCreatePage.tapCloseX` taps the X below the status bar.
