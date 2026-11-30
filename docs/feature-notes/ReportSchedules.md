# Report schedules and MIS switches (Insights > Report > Schedules, MIS)

Features: `src/test/resources/features/CustomerLogin/Insights/Reports/ReportSchedules.feature`, `ReportMis.feature`
Runner: `mvn test -Dtest=ReportsRunner` (one feature: `-Dcucumber.filter.tags="@reportschedules"` or `"@reportmis"`)

## Test data and clean-up

- A schedule the run creates is named `AutoSchedule_<yyyyMMddHHmmss>` and subscribes ONLY the signed-in user (found in
  the user picker by the e-mail Account Preferences shows). The scenario deletes it; an After hook deletes it when a
  step failed before the Delete.
- The MIS switches are the signed-in user's own e-mail subscriptions. Every switch is set back to how the run found
  it; an After hook switches back any a failed step left changed.

## App facts (qa.76, 2026-11-24)

- List rows `reportSchedule_item_<id>`: "#RSA0009 | name | report category | e-mail note"; the newest is on top. The
  numbers are not reused (#RSA0008 was gone when #RSA0009 came).
- "+" `reportsPage_addScheduleBtn` opens "Add Schedule Report": Name (keeps 50 characters, a 51st is not taken),
  Category (6 categories), Sub Category, the Machine / Product / Operator field once its list loaded, Email Frequency
  (Daily, Weekly, Biweekly, Monthly, Quarterly) with a note under it, Filter (optional - a schedule saves without
  opening it), User Subscription (required).
- Notes: "An email will be sent every day / week / two weeks / month / quarter with the previous day's / week's /
  two weeks's / month's / quarter's data".
- Messages: "Success / Report Scheduled Successfully", "Success / Report Schedule Updated Successfully",
  "Success / Report Deleted Successfully".
- A tap on a row opens "View Schedule Report" (read only, no Filter shown). The row's swipe shows Edit and Delete.
  "Edit Schedule Report" keeps Category, Sub Category and the machine fixed; Name and Email Frequency change.
- "Delete Confirmation" - "Are you sure you want to delete this record?": its X keeps the schedule, Delete removes it.
- Empty Submit: "This field is required" under Name, Category, Email Frequency and User Subscription.
- A form with changes asks "Confirmation Alert" ("Are you sure you want to exit? ...") on its X; "Yes, Exit" closes it.
- MIS: three switches on 2026-11-24 - Daily MIS Report (off), Weekly MIS Report (on), Daily Machine Status Report
  (off). A tap asks "Confirmation Alert" with Cancel / Yes.

## Known defects (@appdefect)

- The Schedules list shows "An email will be sent every day with the previous day's data" for every schedule, also
  for a Weekly or Monthly one whose View shows its own note (#RSA0007 Monthly, a new Weekly schedule).
