# Notes: src/test/resources/features/CustomerLogin/Configurations/Scraps/ScrapView.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Read off the live screens on 2026-10-09 (build 1.0.20/35), dump target/ids/scraps-03-view-popup.xml.

  Tapping a row opens a popup titled "View Scrap Item". It renders the SAME field ids as Add
  and Edit, but Scrap Name and Description come through as android.view.View with
  enabled=false, and their value sits in the node's TEXT rather than its content-desc.

  The record id IS shown here, a node reading "#SCA0008".
  The three dropdowns keep their usual labels and carry the stored value:
  "Scrap Type *\nProcess", "Matrics\nLength", "UOM *\nMeters". None of them opens.

  The popup carries NO action button at all — no Save, no Submit, and no image tile. The only
  control is popupTitle_close.

  Read-only is proved by the node's class and its enabled flag, never by typing and reading
  the value back: sendKeys mutates the accessibility node of a disabled View even though the
  app ignores it.

  ONE record is created at the start, with every field filled, and reused by every scenario.
  Search behaviour is covered in ScrapCreation's list-screen section and is not repeated here.
```
