# Notes: src/test/resources/features/CustomerLogin/Configurations/Scraps/ScrapUpdate.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Read off the live screens on 2026-10-09 (build 1.0.20/35) by diagnostics/ProbeScrapEditable.

  Swiping a row right to left reveals Edit (scrapCard_editBtn_null) and Delete
  (scrapCard_deleteBtn_null); app v1.0.21 and APMS__07 renamed them scrapWidget_editBtn_ and
  scrapWidget_deleteBtn_. Edit opens a popup titled "Edit Scrap Item" carrying the record
  id, the same field ids as Add, an image tile, and a SAVE button.

  THE POPUP PUBLISHES ITS TITLE BEFORE ITS BODY. While it fetches the record the title is on
  screen but the record id and all three dropdowns are absent, and any tap taken then lands
  on the spinner. The form counts as open only once SAVE is present.

  What a change is accepted for, measured by tapping each control on a loaded form:
    Scrap Name     EditText, enabled   — editable
    Description    EditText, enabled   — editable
    Scrap Type     options open, offering Process, Damage, Rejected — editable
    Matrics        tapped, NOTHING opens — fixed once the record exists
    UOM            tapped, NOTHING opens — fixed once the record exists

  Matrics and UOM are drawn exactly like the editable Scrap Type, chevron and all, and are
  raised as a defect in docs/SCRAP_DEFECTS.md: they look editable and are not.

  Closing an UNTOUCHED Edit form returns to the list with no Confirmation Alert. Closing one
  with a change raises "Are you sure you want to exit? Any unsaved changes will be lost."

  Neither popup carries a Status. Since APMS__07 the list row shows one ("Active") after the name.

  ONE record is created at the start and reused by every scenario. A scenario that renames it
  publishes the new name so the rest of the run still finds it; the duplicate-name scenario
  uses a throwaway of its own so the shared record is never left with a twin.
```

## Section "Positive" - Scenario: A Scrap may be renamed to a name that already exists

Sat above the scenario.

```text
Duplicate names are allowed, so this renames a THROWAWAY onto a name that already exists
rather than leaving the shared record with a twin that later searches cannot tell apart.
```
