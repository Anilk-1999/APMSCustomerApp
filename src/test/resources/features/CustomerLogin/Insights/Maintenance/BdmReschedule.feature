# Notes for this feature (app facts, defects, history): docs/feature-notes/BdmReschedule.md
@regression @maintenance @bdm @bdmreschedule
Feature: Reschedule a Breakdown (BDM) maintenance request - Upcoming > Breakdown (BDM) > swipe > Reschedule

  A Schedule BDM in Upcoming > Breakdown (BDM) is rescheduled from its card (swipe, Reschedule, the "BDM
  Reschedule" popup, Update) and read back in Upcoming and in Rescheduled Maintenance.
  Only the two machines set aside for Maintenance automation are used; every BDM on them is test data.
  Lines marked "# confirm on the first run" hold texts or rules the app has not shown yet.

  Background:
    When User clicks on profile icon
    And User clicks on the "Maintenance" Insights tile
    Then the Maintenance Tracker should be displayed

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Reschedule opens the BDM Reschedule popup with the record's details and three empty fields
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User notes the request number of that BDM card
    And User notes the schedule date of that BDM card
    And User swipes that BDM card from right to left
    Then that BDM card should show the "Reschedule" action
    When User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    And the BDM Reschedule popup should show the noted request number as "#<request number>"
    And the BDM Reschedule popup should show "Quick QA APMS Production Machine" as its "Machine Name"
    And the BDM Reschedule popup should show "Anil Kumar M" as its "Team Members"
    And the BDM Reschedule popup should show the noted Cause as its "Cause"
    And the BDM Reschedule popup should show the noted schedule date as its "Schedule Date & Time"
    And the "Reschedule Date *" field should be visible in the popup
    And the "Reschedule Date *" field should be empty
    And the "Maintenance Stop Date & Time *" field should be visible in the popup
    And the "Maintenance Stop Date & Time *" field should be empty
    And the "Remarks *" field should be visible in the popup
    And the "Remarks *" field should be empty
    And the "Update" button should be visible in the popup
    And the BDM Reschedule popup's close X should be visible

  @navigation @p1 @sanity
  Scenario: The BDM Reschedule popup's X closes it and the record keeps its schedule
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the schedule date of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    When User closes the BDM Reschedule popup with its X
    Then the BDM Reschedule popup should be closed
    And the "Upcoming" maintenance list should be displayed
    And a BDM card with the noted Cause should be listed
    And that BDM card should show the noted schedule date

  @navigation @p1
  Scenario: The Reschedule Date calendar opens on today and offers no earlier day
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User opens the "Reschedule Date *" calendar in the popup
    Then the calendar should read "Select date"
    And the calendar should show today selected
    And today should be enabled in the calendar
    And yesterday should be disabled in the calendar
    And tomorrow should be enabled in the calendar
    When User cancels the calendar
    Then the "Reschedule Date *" field should be empty

  @navigation @p2
  Scenario: The Maintenance Stop Date & Time calendar opens and Cancel leaves the field empty
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User opens the "Maintenance Stop Date & Time *" calendar in the popup
    Then the calendar should read "Select date"
    And yesterday should be disabled in the calendar
    When User cancels the calendar
    Then the "Maintenance Stop Date & Time *" field should be empty

  @navigation @p1
  Scenario: The tracker's Rescheduled tile opens Rescheduled Maintenance with its range, filter, tabs and search
    Then the "Rescheduled" tracker tile should be visible with its count
    When User clicks the "Rescheduled" tracker tile
    Then the "Rescheduled Maintenance" maintenance list should be displayed
    And the BDM breadcrumb should read "Maintenance" > "Rescheduled"
    And the list should read "List of all Rescheduled maintenances"
    And the list should show the "Selected Range" label
    And the list's Selected Range should read the first of this month 08:00 to the first of next month 07:59
    And the list's filter button should be visible
    And the "Preventive (PM)" tab should be visible with its count
    And the "Breakdown (BDM)" tab should be visible with its count
    And the list's search field should show "Search..."

  @navigation @p1
  Scenario: The Rescheduled Maintenance back arrow returns to the Maintenance Tracker
    When User clicks the "Rescheduled" tracker tile
    Then the "Rescheduled Maintenance" maintenance list should be displayed
    When User clicks the maintenance list back arrow
    Then the Maintenance Tracker should be displayed
    And the "Rescheduled" tracker tile should be visible with its count

  @navigation @p1
  Scenario: Rescheduled Maintenance switches between its Preventive (PM) and Breakdown (BDM) tabs
    Given a BDM on "Quick QA APMS Production Machine" rescheduled today is listed in Rescheduled > Breakdown (BDM)
    When User clicks the "Rescheduled" tracker tile
    Then the "Rescheduled Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And every listed card should be a "BDM" card
    And the "Breakdown (BDM)" tab count should equal the cards listed
    When User opens the "Preventive (PM)" tab
    Then the "Preventive (PM)" tab should be selected
    And every listed card should be a "PM" card
    And the "Preventive (PM)" tab count should equal the cards listed

  @navigation @p1
  Scenario: A rescheduled BDM opens its view at Maintenance > Rescheduled > View
    Given a BDM on "Quick QA APMS Production Machine" rescheduled today is listed in Rescheduled > Breakdown (BDM)
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the "Rescheduled" view should be displayed
    And the view's breadcrumb should read "Maintenance" > "Rescheduled" > "BDM"

  @navigation @p2
  Scenario: The rescheduled view's back arrow returns to Rescheduled Maintenance on the Breakdown (BDM) tab
    Given a BDM on "Quick QA APMS Production Machine" rescheduled today is listed in Rescheduled > Breakdown (BDM)
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    When User clicks the view's back arrow
    Then the "Rescheduled Maintenance" maintenance list should be displayed
    And the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed

  @needsdata @navigation @p2
  Scenario: Reschedule from the machine's own list - Active Machines > machine > Maintenance Tracker > Upcoming
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks on the "Machines" dashboard tab
    And User opens the machine card of "Quick QA APMS Production Machine"
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the machine's "Upcoming" maintenance card
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    # confirm on the first run: the machine's list offers the same swipe actions
    When User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    When User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "Rescheduled from the machine view"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And a BDM card with the noted Cause should be listed
    And that BDM card should show the noted Reschedule Date at 00:00

  # ---------- Positive ----------

  @positive @p1 @e2e
  Scenario: Reschedule a new Schedule BDM - success message, new date in Upcoming, read back in Rescheduled > Breakdown (BDM)
    Given a new Schedule BDM is created on "Quick QA APMS Production Machine" with the member "Anil Kumar M" and the activity group "act grp 123"
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User notes the request number of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    When User sets the Reschedule Date to the day after tomorrow
    Then the "Reschedule Date *" field should show the day after tomorrow's date
    When User sets the reschedule Maintenance Stop Date & Time to in 3 days
    Then the "Maintenance Stop Date & Time *" field should show the date in 3 days
    When User enters the reschedule Remarks "Spare part delayed - moved by automation"
    Then the "Remarks *" field should hold "Spare part delayed - moved by automation"
    When User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And the BDM banner should read "Success" and "Record updated successfully"
    And the "Upcoming" maintenance list should be displayed
    And the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show the noted request number
    And that BDM card should show the noted Reschedule Date at 00:00
    And that BDM card should show "(1/5)"
    # confirm on the first run: the stop time keeps the picked time or becomes 00:00
    And that BDM card should read "Machine will stop on" the noted reschedule Maintenance Stop Date & Time
    When User clicks the maintenance list back arrow
    Then the Maintenance Tracker should be displayed
    When User clicks the "Rescheduled" tracker tile
    Then the "Rescheduled Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show the noted request number
    And that BDM card should show "Quick QA APMS Production Machine"
    And that BDM card should show "BDM"
    And that BDM card should show the noted Reschedule Date at 00:00
    And that BDM card should show "(1/5)"
    When User opens that BDM card
    Then the "Rescheduled" view should be displayed
    And the view's breadcrumb should read "Maintenance" > "Rescheduled" > "BDM"
    And the view should show the noted request number
    And the view should show "Quick QA APMS Production Machine"
    And the view's "Cause:" should read the noted Cause
    And the view's "Schedule Date:" should read the noted Reschedule Date at 00:00
    And the view's "Reschedule History" count should read "1"
    And the latest reschedule entry should show the noted schedule date as "Scheduled"
    And the latest reschedule entry should show the noted Reschedule Date at 00:00 as "Rescheduled To"
    And the latest reschedule entry should be by "Anil Kumar M"
    And the latest reschedule entry should be dated today
    And the latest reschedule entry should show the remarks "Spare part delayed - moved by automation"
    And the view's "Start" button should be visible

  @positive @p1
  Scenario: Rescheduling twice counts "(2/5)" and Rescheduled lists the record once
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the reschedule count of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "First move"
    And User clicks "Update" on the BDM Reschedule popup
    Then that BDM card should show a reschedule count one more than noted
    When User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to in 3 days
    And User sets the reschedule Maintenance Stop Date & Time to in 4 days
    And User enters the reschedule Remarks "Second move"
    And User clicks "Update" on the BDM Reschedule popup
    Then that BDM card should show a reschedule count two more than noted
    And that BDM card should show the noted Reschedule Date at 00:00
    When User clicks the maintenance list back arrow
    And User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then exactly one BDM card with the noted Cause should be listed
    And that BDM card should show a reschedule count two more than noted

  @positive @p1
  Scenario: Reschedule a BDM on the second machine, Control plan Machine - read back in Rescheduled > Breakdown (BDM)
    Given a Schedule BDM on "Control plan Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    And that BDM card should show "Control plan Machine"
    When User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "Second machine moved"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And that BDM card should show the noted Reschedule Date at 00:00
    When User clicks the maintenance list back arrow
    And User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    And that BDM card should show "Control plan Machine"
    When User opens that BDM card
    Then the "Rescheduled" view should be displayed
    And the view should show "Control plan Machine"
    And the latest reschedule entry should show the remarks "Second machine moved"

  @positive @p1
  Scenario: Remarks with digits and special characters are saved exactly as typed
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "Vendor #12 / ETA (Fri) - 50% parts"
    Then the "Remarks *" field should hold "Vendor #12 / ETA (Fri) - 50% parts"
    When User clicks "Update" on the BDM Reschedule popup
    And User clicks the maintenance list back arrow
    And User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "Rescheduled" view should be displayed
    And the latest reschedule entry should show the remarks "Vendor #12 / ETA (Fri) - 50% parts"

  # ---------- Filters and search - Rescheduled Maintenance ----------

  @filter @navigation @p1
  Scenario: The date range picker offers its ranges with This month selected
    When User clicks the "Rescheduled" tracker tile
    Then the "Rescheduled Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User clicks the list's filter button
    And User opens the Filters sheet's date range
    Then the "Select Date Range" picker should be displayed
    And the date range picker should offer "This month"
    And the date range picker should offer "Last 30 days"
    And the date range picker should offer "Today"
    And the date range picker should offer "Yesterday"
    And the date range picker should offer "This week"
    And the date range picker should offer "Last week"
    And the date range picker should offer "Last month"
    And the date range picker should offer "This year"
    And the date range picker should offer "Custom"
    And the "This month" range should be selected
    When User cancels the date range picker
    Then the "Select Date Range" picker should be closed
    And the Filters sheet's Selected Range should read the first of this month 08:00 to the first of next month 07:59
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: The filter button opens Filters with the Selected Range and Machine
    When User clicks the "Rescheduled" tracker tile
    Then the "Rescheduled Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User notes the list's Selected Range
    And User clicks the list's filter button
    Then the "Filter" sheet should be displayed
    And the Filters sheet should show the "Selected Range" label
    And the Filters sheet's Selected Range should read the noted Selected Range
    And the Filters sheet's calendar button should be visible
    And the Filters sheet should show the "Machine" category with "0 selected"
    And the "Machine" category should be open
    And the Filters sheet should not show the "Completion Time Type" category
    And the "Clear All" button should be visible in the Filters sheet
    And the "Apply" button should be visible in the Filters sheet
    And the Filters sheet should read "* If filter items is not selected by default all data is listed"
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: Filter by "Quick QA APMS Production Machine" - only that machine's rescheduled BDMs are listed
    Given a BDM on "Quick QA APMS Production Machine" rescheduled today is listed in Rescheduled > Breakdown (BDM)
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User clicks the list's filter button
    And User ticks "Quick QA APMS Production Machine" in the Filters sheet
    Then "Quick QA APMS Production Machine" should be ticked in the Filters sheet
    And the Filters sheet should show the "Machine" category with "1 selected"
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed
    And every listed card should show "Quick QA APMS Production Machine"
    And the "Breakdown (BDM)" tab count should equal the cards listed
    And a BDM card with the noted Cause should be listed
    When User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: Filter by "Control plan Machine" - the production machine's rescheduled BDM is not listed
    Given a BDM on "Quick QA APMS Production Machine" rescheduled today is listed in Rescheduled > Breakdown (BDM)
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User clicks the list's filter button
    And User ticks "Control plan Machine" in the Filters sheet
    And User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed
    And every listed card should show "Control plan Machine"
    And no BDM card with the noted Cause should be listed
    When User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p2
  Scenario: A machine's count in Filters is its number of rescheduled records in the range
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User clicks the list's filter button
    And User notes the record count of "Quick QA APMS Production Machine" in the Filters sheet
    And User ticks "Quick QA APMS Production Machine" in the Filters sheet
    And User clicks "Apply" in the Filters sheet
    Then the "Breakdown (BDM)" tab count should equal the noted machine count
    When User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: Clear All resets Machine to "0 selected" and lists every record again
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the "Breakdown (BDM)" tab count
    And User clicks the list's filter button
    And User ticks "Control plan Machine" in the Filters sheet
    And User clicks "Apply" in the Filters sheet
    And User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed
    And the "Breakdown (BDM)" tab count should be as noted
    When User clicks the list's filter button
    Then the Filters sheet should show the "Machine" category with "0 selected"
    And "Control plan Machine" should not be ticked in the Filters sheet
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p2
  Scenario: Tapping outside the Filters sheet closes it without applying the tick
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User notes the "Breakdown (BDM)" tab count
    And User clicks the list's filter button
    And User ticks "Quick QA APMS Production Machine" in the Filters sheet
    And User taps outside the Filters sheet
    Then the Filters sheet should be closed
    And the "Breakdown (BDM)" tab count should be as noted

  @filter @navigation @p2
  Scenario: An applied filter is still ticked when Filters is opened again
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User clicks the list's filter button
    And User ticks "Quick QA APMS Production Machine" in the Filters sheet
    And User clicks "Apply" in the Filters sheet
    And User clicks the list's filter button
    Then the Filters sheet should show the "Machine" category with "1 selected"
    And "Quick QA APMS Production Machine" should be ticked in the Filters sheet
    When User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: A "Last month" range leaves out a BDM handled today
    Given a BDM on "Quick QA APMS Production Machine" rescheduled today is listed in Rescheduled > Breakdown (BDM)
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User clicks the list's filter button
    And User opens the Filters sheet's date range
    And User picks the "Last month" range
    And User applies the date range
    Then the "Select Date Range" picker should be closed
    # confirm on the first run: the "Last month" range's text
    And the Filters sheet's Selected Range should read the first of last month 08:00 to the first of this month 07:59
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed
    And the list's Selected Range should read the first of last month 08:00 to the first of this month 07:59
    And no BDM card with the noted Cause should be listed
    When User clicks the list's filter button
    And User opens the Filters sheet's date range
    And User picks the "This month" range
    And User applies the date range
    And User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @search @navigation @p1
  Scenario: Search Rescheduled Maintenance > Breakdown (BDM) by the Cause, the request number and an unknown text
    Given a BDM on "Quick QA APMS Production Machine" rescheduled today is listed in Rescheduled > Breakdown (BDM)
    When User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User searches the maintenance list for the noted Cause
    Then exactly one BDM card with the noted Cause should be listed
    When User notes the request number of that BDM card
    And User searches the maintenance list for the noted request number
    Then a BDM card with the noted Cause should be listed
    When User searches the maintenance list for "zz-no-such-record-zz"
    Then no cards should be listed
    And the list should show "No results found"
    When User clears the maintenance list search
    Then a BDM card with the noted Cause should be listed

  # ---------- Negative ----------

  @negative @p1
  Scenario: Update with every field empty shows "This field is required" under all three - nothing changes
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the schedule date of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User clicks "Update" on the BDM Reschedule popup
    Then the "Reschedule Date *" field should show the error "This field is required"
    And the "Maintenance Stop Date & Time *" field should show the error "This field is required"
    And the "Remarks *" field should show the error "This field is required"
    And the "BDM Reschedule" popup should be displayed
    When User closes the BDM Reschedule popup with its X
    # confirm on the first run: after an empty Update the X closes without asking (the BDM form asked)
    Then a BDM card with the noted Cause should be listed
    And that BDM card should show the noted schedule date

  @negative @p1
  Scenario: A Reschedule Date of today is refused - "Reschedule Date should be after current date"
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the schedule date of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to today
    Then the "Reschedule Date *" field should show today's date
    And the "Reschedule Date *" field should show the error "Reschedule Date should be after current date"
    When User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "Today is not allowed"
    And User clicks "Update" on the BDM Reschedule popup
    Then the "BDM Reschedule" popup should be displayed
    And the "Reschedule Date *" field should show the error "Reschedule Date should be after current date"
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then that BDM card should show the noted schedule date

  @negative @p1
  Scenario: A Maintenance Stop Date before the Reschedule Date is refused - "Stop Date must be after Reschedule Date"
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the schedule date of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to in 3 days
    And User sets the reschedule Maintenance Stop Date & Time to the day after tomorrow
    Then the "Maintenance Stop Date & Time *" field should show the error "Stop Date must be after Reschedule Date"
    When User enters the reschedule Remarks "Stop before reschedule"
    And User clicks "Update" on the BDM Reschedule popup
    Then the "BDM Reschedule" popup should be displayed
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then that BDM card should show the noted schedule date

  @negative @p1
  Scenario: Without Remarks the reschedule is refused
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the schedule date of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User clicks "Update" on the BDM Reschedule popup
    Then the "Remarks *" field should show the error "This field is required"
    And the "Reschedule Date *" field should show no error
    And the "Maintenance Stop Date & Time *" field should show no error
    And the "BDM Reschedule" popup should be displayed
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then that BDM card should show the noted schedule date

  @negative @p1
  Scenario: Without a Reschedule Date the reschedule is refused
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "No reschedule date"
    And User clicks "Update" on the BDM Reschedule popup
    Then the "Reschedule Date *" field should show the error "This field is required"
    And the "BDM Reschedule" popup should be displayed
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the BDM Reschedule popup should be closed

  @negative @p1
  Scenario: Without a Maintenance Stop Date & Time the reschedule is refused
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User enters the reschedule Remarks "No stop date"
    And User clicks "Update" on the BDM Reschedule popup
    Then the "Maintenance Stop Date & Time *" field should show the error "This field is required"
    And the "BDM Reschedule" popup should be displayed
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the BDM Reschedule popup should be closed

  @negative @p2
  Scenario: Remarks of only spaces are refused
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "     "
    And User clicks "Update" on the BDM Reschedule popup
    # confirm on the first run: spaces count as empty
    Then the "Remarks *" field should show the error "This field is required"
    And the "BDM Reschedule" popup should be displayed
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the BDM Reschedule popup should be closed

  @negative @p1
  Scenario: Closing the popup after filling every field does not reschedule the record
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the schedule date of that BDM card
    And User notes the reschedule count of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "Filled but closed"
    And User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the BDM Reschedule popup should be closed
    And that BDM card should show the noted schedule date
    And that BDM card should show the noted reschedule count

  @negative @p2
  Scenario: Tapping outside the BDM Reschedule popup does not reschedule the record
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the schedule date of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User taps outside the BDM Reschedule popup
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then that BDM card should show the noted schedule date

  # ---------- Edge cases ----------

  @edge @p1
  Scenario: Double-tapping Update reschedules the record once
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the reschedule count of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "Double tap"
    And User double-taps "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And that BDM card should show a reschedule count one more than noted

  @edge @p2
  Scenario: Fixing the Reschedule Date clears its error
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to today
    Then the "Reschedule Date *" field should show the error "Reschedule Date should be after current date"
    When User sets the Reschedule Date to the day after tomorrow
    Then the "Reschedule Date *" field should show no error
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the BDM Reschedule popup should be closed

  @edge @p2
  Scenario: Moving the Reschedule Date past the Stop Date raises the Stop Date error
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    Then the "Maintenance Stop Date & Time *" field should show no error
    When User sets the Reschedule Date to in 4 days
    # confirm on the first run: the error appears as soon as the Reschedule Date moves, or only on Update
    Then the "Maintenance Stop Date & Time *" field should show the error "Stop Date must be after Reschedule Date"
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the BDM Reschedule popup should be closed

  @edge @p2
  Scenario: Reopening the popup after closing it starts with empty fields
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User enters the reschedule Remarks "Left unsaved"
    And User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the BDM Reschedule popup should be closed
    When User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    And the "Reschedule Date *" field should be empty
    And the "Maintenance Stop Date & Time *" field should be empty
    And the "Remarks *" field should be empty

  @edge @p2
  Scenario: Remarks with leading and trailing spaces are read back without them
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "   Trimmed remarks   "
    And User clicks "Update" on the BDM Reschedule popup
    And User clicks the maintenance list back arrow
    And User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "Rescheduled" view should be displayed
    # confirm on the first run: the app trims the remarks
    And the latest reschedule entry should show the remarks "Trimmed remarks"

  @edge @p2
  Scenario: The success message goes away by itself
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "Banner timeout"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM banner should read "Success" and "Record updated successfully"
    And the BDM banner should be gone within 10 seconds

  # ---------- Boundary values (BVA) ----------

  @bva @p1
  Scenario: Tomorrow - the earliest Reschedule Date - is accepted
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to tomorrow
    Then the "Reschedule Date *" field should show no error
    When User sets the reschedule Maintenance Stop Date & Time to the day after tomorrow
    And User enters the reschedule Remarks "Earliest date"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And that BDM card should show the noted Reschedule Date at 00:00

  @bva @p1
  Scenario: A Stop Date one day after the Reschedule Date is accepted
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    Then the "Maintenance Stop Date & Time *" field should show no error
    When User enters the reschedule Remarks "Stop one day later"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed

  @bva @p1
  Scenario: A Stop Date on the Reschedule Date itself is refused
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to the day after tomorrow
    # confirm on the first run: the same day counts as "not after" (the Reschedule Date is 00:00)
    Then the "Maintenance Stop Date & Time *" field should show the error "Stop Date must be after Reschedule Date"
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the BDM Reschedule popup should be closed

  @bva @p1
  Scenario: One-character Remarks are accepted
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    And User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "R"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    When User clicks the maintenance list back arrow
    And User clicks the "Rescheduled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "Rescheduled" view should be displayed
    And the latest reschedule entry should show the remarks "R"

  @bva @p2
  Scenario: 250-character Remarks are accepted and a 251st character is not taken
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    # confirm on the first run: the Remarks limit (Cause and Instructions stop at 250)
    And User enters reschedule Remarks of 251 characters
    Then the "Remarks *" field should hold the first 250 characters
    When User closes the BDM Reschedule popup with its X
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the BDM Reschedule popup should be closed

  @bva @p2
  Scenario: The fifth reschedule is accepted as "Rescheduled limit reached." and a sixth is not offered
    Given a new Schedule BDM is created on "Quick QA APMS Production Machine" with the member "Anil Kumar M" and the activity group "act grp 123"
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    When User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    When User sets the Reschedule Date to the day after tomorrow
    And User sets the reschedule Maintenance Stop Date & Time to in 3 days
    And User enters the reschedule Remarks "Move 1 of 5"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And that BDM card should show "(1/5)"
    When User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    When User sets the Reschedule Date to in 3 days
    And User sets the reschedule Maintenance Stop Date & Time to in 4 days
    And User enters the reschedule Remarks "Move 2 of 5"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And that BDM card should show "(2/5)"
    When User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    When User sets the Reschedule Date to in 4 days
    And User sets the reschedule Maintenance Stop Date & Time to in 5 days
    And User enters the reschedule Remarks "Move 3 of 5"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And that BDM card should show "(3/5)"
    When User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    When User sets the Reschedule Date to in 5 days
    And User sets the reschedule Maintenance Stop Date & Time to in 6 days
    And User enters the reschedule Remarks "Move 4 of 5"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And that BDM card should show "(4/5)"
    When User swipes that BDM card from right to left
    And User taps the "Reschedule" action on that BDM card
    Then the "BDM Reschedule" popup should be displayed
    When User sets the Reschedule Date to in 6 days
    And User sets the reschedule Maintenance Stop Date & Time to in 7 days
    And User enters the reschedule Remarks "Move 5 of 5"
    And User clicks "Update" on the BDM Reschedule popup
    Then the BDM Reschedule popup should be closed
    And that BDM card should show "Rescheduled limit reached."
    When User swipes that BDM card from right to left
    # confirm on the first run: at 5/5 the Reschedule action is gone or refuses with a message
    Then that BDM card should not show the "Reschedule" action
