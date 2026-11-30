# Notes: src/test/resources/features/CustomerLogin/Configurations/Users/UserView.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Trimmed from 16 scenarios to 4 (2026-10-11). View User only DISPLAYS a record, so most of the
original set asserted the same property repeatedly: three separate scenarios all claimed the
fields are read-only, and four more re-opened the screen to check one group of fields each.
They are merged here, so every assertion still runs — on one screen opening instead of seven.

Dropped outright: rapid-click, scrolling and layout edge cases, which a display-only screen
exercises through the field checks below. Status is not asserted here: swept end to end on
2026-10-11 the screen carries no Status control at any scroll position — the record's status
is shown on its LIST row instead. The three Duplicate scenarios are gone from here
because Duplicates/DuplicateUser.feature already covers them in more depth — opening Duplicate
from this screen, its pre-filled data, and submitting an unchanged email or phone.
```
