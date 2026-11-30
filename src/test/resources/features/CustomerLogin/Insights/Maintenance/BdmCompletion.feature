# Notes for this feature (app facts, defects, history): docs/feature-notes/BdmCompletion.md
@regression @maintenance @bdm @bdmcompletion
Feature: Complete a Breakdown (BDM) maintenance request - Upcoming > Breakdown (BDM) > BDM View Form > Start > Submit

  A Schedule BDM in Upcoming > Breakdown (BDM) is completed from its card (BDM View Form, Start, Submit) and read
  back in Completed Maintenance and its "Breakdown Maintenance" view.
  Only the two machines set aside for Maintenance automation are used; every BDM on them is test data.
  Lines marked "# confirm on the first run" hold texts or rules the app has not shown yet.

  Background:
    When User clicks on profile icon
    And User clicks on the "Maintenance" Insights tile
    Then the Maintenance Tracker should be displayed

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: An Upcoming BDM card opens the BDM View Form with the record's values
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User notes the request number of that BDM card
    And User notes the schedule date of that BDM card
    And User notes the stop date of that BDM card
    And User opens that BDM card
    Then the "BDM View Form" view should be displayed
    And the view's breadcrumb should read "Maintenance" > "Upcoming" > "View"
    And the view should show the noted request number
    And the view should show "Quick QA APMS Production Machine"
    And the view's "Created By" should read "Anil Kumar M"
    And the View Form's "Scheduled Date & Time" should read the noted schedule date
    And the View Form's "Estimated Duration" should read "2d 2h 2m"
    And the View Form's "Cause *" should read the noted Cause
    And the View Form's "Maintenance Stop Date & Time *" should read the noted stop date
    And the view's "Assign Members" should list "Anil Kumar M"
    And the view's "Activity Groups" should list "act grp 123"
    And the View Form's "Start" button should be visible

  @navigation @p2
  Scenario: The BDM View Form's Cause cannot be changed
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "BDM View Form" view should be displayed
    When User taps the View Form's "Cause *"
    Then no keyboard should be shown
    And the View Form's "Cause *" should read the noted Cause

  @navigation @p1 @sanity
  Scenario: The BDM View Form's back arrow returns to Upcoming > Breakdown (BDM)
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "BDM View Form" view should be displayed
    When User clicks the view's back arrow
    Then the "Upcoming" maintenance list should be displayed
    And the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed

  @navigation @p1
  Scenario: Start opens the Start screen with empty dates, the record's Cause, its member and its activities
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the request number of that BDM card
    And User opens that BDM card
    And User clicks the View Form's Start button
    Then the "Breakdown Maintenance(BDM)" screen should be displayed
    And the view's breadcrumb should read "Maintenance" > "Upcoming" > "Start"
    And the view should show the noted request number
    And the view should show "Quick QA APMS Production Machine"
    And the view's "Created By" should read "Anil Kumar M"
    And the "Start Date&Time *" field should be empty
    And the "End Date&Time *" field should be empty
    And the Start screen's "Cause *" should read the noted Cause
    And the "Instructions" field should be visible on the Start screen
    And the Start screen should list the member "Anil Kumar M" with its delete icon
    And the Start screen's Assign Members "+" should be visible
    And the Start screen should list the activity group "act grp 123"
    And the activity "Cleaning" should be ticked
    And the activity "measuring" should be ticked
    And the Start screen's Additional Activities "+" should be visible
    And the Start screen's Custom Activities "+" should be visible
    And the "Remarks" field should be visible on the Start screen
    And the "Corrective Measure" field should be visible on the Start screen
    And the Start screen's image counter should read "(0/10 Uploaded)"
    And the Start screen's "Submit" button should be visible

  @navigation @p1
  Scenario: The Start screen's back arrow with nothing entered returns to Upcoming without asking
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    Then the "Breakdown Maintenance(BDM)" screen should be displayed
    When User clicks the Start screen's back arrow
    Then no Confirmation Alert should appear
    # confirm on the first run: the back arrow skips the View Form
    And the "Upcoming" maintenance list should be displayed
    And a BDM card with the noted Cause should be listed

  @navigation @p1
  Scenario: The Start Date&Time calendar offers today and earlier days, and no later day
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User opens the "Start Date&Time *" calendar on the Start screen
    Then the calendar should read "Select date"
    And the calendar should show today selected
    And today should be enabled in the calendar
    And yesterday should be enabled in the calendar
    And tomorrow should be disabled in the calendar
    And the calendar's "Next month" should be disabled
    When User cancels the calendar
    Then the "Start Date&Time *" field should be empty

  @navigation @p2
  Scenario: After the date, the clock opens on the current time with AM and PM
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User opens the "End Date&Time *" calendar on the Start screen
    And User picks today in the calendar
    Then the clock should read "Select time"
    And the clock should show the current hour and minute
    And the clock should offer "AM" and "PM"
    When User cancels the clock
    # confirm on the first run: cancelling the clock leaves the field empty
    Then the "End Date&Time *" field should be empty

  @navigation @p1
  Scenario: The tracker's Completed tile opens Completed Maintenance with its range, filter, tabs and search
    Then the "Completed" tracker tile should be visible with its count
    When User clicks the "Completed" tracker tile
    Then the "Completed Maintenance" maintenance list should be displayed
    And the BDM breadcrumb should read "Maintenance" > "Completed"
    And the list should read "List of all completed maintenances"
    And the list should show the "Selected Range" label
    And the list's Selected Range should read the first of this month 08:00 to tomorrow 07:59
    And the list's filter button should be visible
    And the "Preventive (PM)" tab should be visible with its count
    And the "Breakdown (BDM)" tab should be visible with its count
    And the list's search field should show "Search..."

  @navigation @p1
  Scenario: The Completed Maintenance back arrow returns to the Maintenance Tracker
    When User clicks the "Completed" tracker tile
    Then the "Completed Maintenance" maintenance list should be displayed
    When User clicks the maintenance list back arrow
    Then the Maintenance Tracker should be displayed
    And the "Completed" tracker tile should be visible with its count

  @navigation @p1
  Scenario: Completed Maintenance switches between its Preventive (PM) and Breakdown (BDM) tabs
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
    Then the "Completed Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And every listed card should be a "BDM" card
    And the "Breakdown (BDM)" tab count should equal the cards listed
    When User opens the "Preventive (PM)" tab
    Then the "Preventive (PM)" tab should be selected
    And every listed card should be a "PM" card
    And the "Preventive (PM)" tab count should equal the cards listed

  @navigation @p1
  Scenario: A completed BDM opens its view at Maintenance > Completed > View with Download and Share
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    And the view's breadcrumb should read "Maintenance" > "Completed" > "View"
    And the completed view's Download button should be visible
    And the completed view's Share button should be visible
    And the view should show "Submitted Date"
    And the view should show "Service Team Info"

  @navigation @p2
  Scenario: The completed view's back arrow returns to Completed Maintenance on the Breakdown (BDM) tab
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    When User clicks the view's back arrow
    Then the "Completed Maintenance" maintenance list should be displayed
    And the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed

  @needsdata @navigation @p2
  Scenario: The machine's own Upcoming list opens the same BDM View Form
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks on the "Machines" dashboard tab
    And User opens the machine card of "Quick QA APMS Production Machine"
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the machine's "Upcoming" maintenance card
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the "BDM View Form" view should be displayed
    And the View Form's "Cause *" should read the noted Cause
    And the View Form's "Start" button should be visible

  # ---------- Positive ----------

  @positive @p1 @e2e
  Scenario: Complete a new Schedule BDM - success message, gone from Upcoming, read back in Completed > Breakdown (BDM)
    Given a new Schedule BDM is created on "Quick QA APMS Production Machine" with the member "Anil Kumar M" and the activity group "act grp 123"
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User notes the request number of that BDM card
    And User opens that BDM card
    Then the "BDM View Form" view should be displayed
    When User clicks the View Form's Start button
    Then the "Breakdown Maintenance(BDM)" screen should be displayed
    When User sets the Start Date&Time to earlier today
    Then the "Start Date&Time *" field should show today's date
    When User sets the End Date&Time to today one hour after the Start time
    Then the "End Date&Time *" field should read one hour after the Start Date&Time
    And the "Start Date&Time *" field should show no error
    And the "End Date&Time *" field should show no error
    When User enters the completion Instructions "Run idle 10 minutes before production"
    Then the "Instructions" field on the Start screen should hold "Run idle 10 minutes before production"
    When User enters the completion Remarks "Belt replaced by automation"
    Then the "Remarks" field on the Start screen should hold "Belt replaced by automation"
    When User enters the completion Corrective Measure "Belt tension checked every week"
    Then the "Corrective Measure" field on the Start screen should hold "Belt tension checked every week"
    And the activity "Cleaning" should be ticked
    And the activity "measuring" should be ticked
    When User notes the Start and End Date&Time on the Start screen
    And User clicks the Start screen's Submit button
    Then the Start screen should close
    And the BDM banner should read "Success" and "Record created successfully"
    And the "Upcoming" maintenance list should be displayed
    And the "Breakdown (BDM)" tab should be selected
    And no BDM card with the noted Cause should be listed
    When User clicks the maintenance list back arrow
    Then the Maintenance Tracker should be displayed
    When User clicks the "Completed" tracker tile
    Then the "Completed Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show the noted request number
    And that BDM card should show the noted End Date&Time
    And that BDM card should show "1 day early"
    And that BDM card should show "BDM"
    And that BDM card should show "Quick QA APMS Production Machine"
    And that BDM card should show "1h"
    And that BDM card should show "Actual Duration"
    And that BDM card should list the member "Anil Kumar M"
    When User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    And the view's breadcrumb should read "Maintenance" > "Completed" > "View"
    And the completed view's Download button should be visible
    And the completed view's Share button should be visible
    And the view should show the noted request number
    And the view should show "Quick QA APMS Production Machine"
    And the view's "Submitted Date" should show today's date
    And the view's "Created By" should read "Anil Kumar M"
    And the view's "Date & Time" should show today's date
    And the view's "Cause" should read the noted Cause
    And the view's "Activity Groups" count should read "1"
    And the view's "Additional Activities" count should read "0"
    And the view's "Custom Activities" count should read "0"
    When User expands the completed view's "Activity Groups" section
    Then the view should show "act grp 123"
    And the completed view should show the activity "Cleaning" ticked
    And the completed view should show the activity "measuring" ticked
    When User expands the completed view's "Service Team Info" section
    Then the Service Team Info should show "1 day early"
    And the Service Team Info's "Start Date" should read the noted Start Date&Time
    And the Service Team Info's "End Date" should read the noted End Date&Time
    And the Service Team Info's "Due Date" should read the noted Schedule Date&Time
    And the Service Team Info's "Estimated" should read "2d 2h 2m"
    And the Service Team Info's "Actual" should read "1h"
    And the Service Team Info should read "Estimated duration: 2d 2h 2m , actual duration: 1h , a difference of 2d 1h 2m"
    And the Service Team Info's member names should list "Anil Kumar M"
    And the Service Team Info's "Submitted By" should read "Anil Kumar M"

  @positive @p1
  Scenario: Complete a Schedule BDM on the second machine, Control plan Machine - read back in Completed > Breakdown (BDM)
    Given a Schedule BDM on "Control plan Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    And that BDM card should show "Control plan Machine"
    When User opens that BDM card
    And User clicks the View Form's Start button
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour after the Start time
    And User notes the Start and End Date&Time on the Start screen
    And User clicks the Start screen's Submit button
    Then the Start screen should close
    And no BDM card with the noted Cause should be listed
    When User clicks the maintenance list back arrow
    And User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    And that BDM card should show "Control plan Machine"
    When User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    And the view should show "Control plan Machine"
    And the view's "Cause" should read the noted Cause

  @positive @p1
  Scenario: An activity unticked on the Start screen is read back unticked
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour after the Start time
    And User unticks the activity "measuring"
    Then the activity "measuring" should not be ticked
    And the activity "Cleaning" should be ticked
    When User clicks the Start screen's Submit button
    Then the Start screen should close
    When User clicks the maintenance list back arrow
    And User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User expands the completed view's "Activity Groups" section
    Then the completed view should show the activity "Cleaning" ticked
    # confirm on the first run: an unticked activity is shown unticked rather than left out
    And the completed view should show the activity "measuring" not ticked

  @positive @p2
  Scenario: A member added on the Start screen is listed in the completed record's service team
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User clicks the Start screen's Assign Members "+"
    Then the "Select Members" sheet should be displayed
    When User ticks the first member in the sheet that is not "Anil Kumar M"
    And User submits the sheet
    Then the Start screen should list the noted member with its delete icon
    And the Start screen should list the member "Anil Kumar M" with its delete icon
    When User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour after the Start time
    And User clicks the Start screen's Submit button
    Then the Start screen should close
    When User clicks the maintenance list back arrow
    And User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then that BDM card should list the noted member
    When User opens that BDM card
    And User expands the completed view's "Service Team Info" section
    Then the Service Team Info's member names should list the noted member
    And the Service Team Info's member names should list "Anil Kumar M"

  @positive @p2
  Scenario: An image added on the Start screen is counted and the record completes
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User adds photo 1 from the gallery on the Start screen
    Then the Start screen's image counter should read "(1/10 Uploaded)"
    When User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour after the Start time
    And User clicks the Start screen's Submit button
    Then the Start screen should close
    When User clicks the maintenance list back arrow
    And User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed

  @positive @p2
  Scenario: The completed view's Download and Share act on the report
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    When User taps the completed view's Download button
    Then the Android save screen should suggest a file name starting with "maintenance_report_" and ending with ".pdf"
    When User taps SAVE on the Android save screen
    Then the "Breakdown Maintenance" view should be displayed
    When User taps the completed view's Share button
    Then the Android share sheet should be displayed
    When User closes the Android share sheet by tapping outside it
    Then the "Breakdown Maintenance" view should be displayed

  # ---------- Filters and search - Completed Maintenance ----------

  @filter @navigation @p1
  Scenario: The date range picker offers its ranges with This month selected
    When User clicks the "Completed" tracker tile
    Then the "Completed Maintenance" maintenance list should be displayed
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
    And the Filters sheet's Selected Range should read the first of this month 08:00 to tomorrow 07:59
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: The filter button opens Filters with the Selected Range, Machine and Completion Time Type
    When User clicks the "Completed" tracker tile
    Then the "Completed Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User notes the list's Selected Range
    And User clicks the list's filter button
    Then the "Filters" sheet should be displayed
    And the Filters sheet should show the "Selected Range" label
    And the Filters sheet's Selected Range should read the noted Selected Range
    And the Filters sheet's calendar button should be visible
    And the Filters sheet should show the "Machine" category with "0 selected"
    # confirm on the first run: Completed has Completion Time Type, as Cancelled does
    And the Filters sheet should show the "Completion Time Type" category with "0 selected"
    And the "Machine" category should be open
    And the Filters sheet should list "Quick QA APMS Production Machine" with its record count
    And the "Clear All" button should be visible in the Filters sheet
    And the "Apply" button should be visible in the Filters sheet
    And the Filters sheet should read "* If filter items is not selected by default all data is listed"
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: Filter by "Quick QA APMS Production Machine" - only that machine's completed BDMs are listed
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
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
  Scenario: Filter by "Control plan Machine" - the production machine's completed BDM is not listed
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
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

  @filter @navigation @p1
  Scenario: Filter by Completion Time Type "Early" - a BDM completed before its due date is listed
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User clicks the list's filter button
    And User opens the "Completion Time Type" category in the Filters sheet
    Then the "Completion Time Type" category should be open
    And the Filters sheet should list "Early" with its record count
    When User ticks "Early" in the Filters sheet
    Then the Filters sheet should show the "Completion Time Type" category with "1 selected"
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed
    And every listed card should show "early"
    And a BDM card with the noted Cause should be listed
    When User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: Clear All resets every category to "0 selected" and lists every record again
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the "Breakdown (BDM)" tab count
    And User clicks the list's filter button
    And User ticks "Quick QA APMS Production Machine" in the Filters sheet
    And User clicks "Apply" in the Filters sheet
    And User clicks the list's filter button
    Then "Quick QA APMS Production Machine" should be ticked in the Filters sheet
    When User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed
    And the "Breakdown (BDM)" tab count should be as noted
    When User clicks the list's filter button
    Then the Filters sheet should show the "Machine" category with "0 selected"
    And "Quick QA APMS Production Machine" should not be ticked in the Filters sheet
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p2
  Scenario: Tapping outside the Filters sheet closes it without applying the tick
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User notes the "Breakdown (BDM)" tab count
    And User clicks the list's filter button
    And User ticks "Quick QA APMS Production Machine" in the Filters sheet
    And User taps outside the Filters sheet
    Then the Filters sheet should be closed
    And the "Breakdown (BDM)" tab count should be as noted

  @filter @navigation @p1
  Scenario: A "Last month" range leaves out a BDM handled today
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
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
  Scenario: Search Completed Maintenance > Breakdown (BDM) by the Cause, the request number and an unknown text
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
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
  Scenario: Submit with no Start or End Date&Time is refused - the record stays in Upcoming
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User clicks the Start screen's Submit button
    Then the "Start Date&Time *" field should show the error "This Field Is Required"
    And the "End Date&Time *" field should show the error "This Field Is Required"
    And the "Breakdown Maintenance(BDM)" screen should be displayed
    When User clicks the Start screen's back arrow
    Then the "Upcoming" maintenance list should be displayed
    And a BDM card with the noted Cause should be listed

  @negative @p1
  Scenario: An End Date&Time equal to the Start is refused - "Start Date < End Date" and "End Date > Start Date"
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to the Start Date&Time
    Then the "Start Date&Time *" field should show the error "Start Date < End Date"
    And the "End Date&Time *" field should show the error "End Date > Start Date"
    When User clicks the Start screen's Submit button
    Then the "Breakdown Maintenance(BDM)" screen should be displayed
    When User clicks the Start screen's back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then a BDM card with the noted Cause should be listed

  @negative @p1
  Scenario: An End Date&Time before the Start is refused
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour before the Start time
    Then the "Start Date&Time *" field should show the error "Start Date < End Date"
    And the "End Date&Time *" field should show the error "End Date > Start Date"
    When User clicks the Start screen's Submit button
    Then the "Breakdown Maintenance(BDM)" screen should be displayed
    When User clicks the Start screen's back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then a BDM card with the noted Cause should be listed

  @negative @p1
  Scenario: The End Date&Time calendar offers no later day than today
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User opens the "End Date&Time *" calendar on the Start screen
    Then tomorrow should be disabled in the calendar
    And the calendar's "Next month" should be disabled
    When User cancels the calendar
    Then the "End Date&Time *" field should be empty

  @negative @p1
  Scenario: Submit without any member is refused
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour after the Start time
    And User removes the member "Anil Kumar M" on the Start screen
    Then the Start screen should list no member
    When User clicks the Start screen's Submit button
    Then the BDM banner should read "Alert" and "Atleast One Member Should Be Selected"
    And the "Breakdown Maintenance(BDM)" screen should be displayed
    When User clicks the Start screen's back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then a BDM card with the noted Cause should be listed

  @negative @p1
  Scenario: Leaving the Start screen with entered data asks first - Yes, Exit leaves the record in Upcoming
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User enters the completion Remarks "Typed but not submitted"
    And User clicks the Start screen's back arrow
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the "Upcoming" maintenance list should be displayed
    And a BDM card with the noted Cause should be listed
    When User clicks the maintenance list back arrow
    And User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then no BDM card with the noted Cause should be listed

  @negative @p2
  Scenario: The Confirmation Alert's X keeps the Start screen and what was entered
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User enters the completion Remarks "Kept after the alert"
    And User clicks the Start screen's back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User closes the Confirmation Alert with its X
    Then the "Breakdown Maintenance(BDM)" screen should be displayed
    And the "Remarks" field on the Start screen should hold "Kept after the alert"
    When User clicks the Start screen's back arrow
    And User clicks "Yes, Exit" on the Confirmation Alert
    Then the "Upcoming" maintenance list should be displayed

  @negative @p2
  Scenario: The completed view's Cause cannot be changed
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    When User taps the completed view's Cause
    Then no keyboard should be shown
    And the view's "Cause" should read the noted Cause

  @negative @p2
  Scenario: A completed BDM offers only Edit when swiped in Completed Maintenance
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    When User swipes that BDM card from right to left
    Then that BDM card should show the "Edit" action
    And that BDM card should not show the "Reschedule" action
    And that BDM card should not show the "Cancel" action

  # ---------- Edge cases ----------

  @edge @p1
  Scenario: Double-tapping Submit completes the record once
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour after the Start time
    And User double-taps the Start screen's Submit button
    Then the Start screen should close
    When User clicks the maintenance list back arrow
    And User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then exactly one BDM card with the noted Cause should be listed

  @edge @p2
  Scenario: The success message goes away by itself
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour after the Start time
    And User clicks the Start screen's Submit button
    Then the BDM banner should read "Success" and "Record created successfully"
    And the BDM banner should be gone within 10 seconds

  @edge @p2
  Scenario: The completed view's sections open and close
    Given a BDM on "Quick QA APMS Production Machine" completed today is listed in Completed > Breakdown (BDM)
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    When User expands the completed view's "Activity Groups" section
    Then the view should show "act grp 123"
    When User collapses the completed view's "Activity Groups" section
    Then the view should not show "act grp 123"
    When User expands the completed view's "Service Team Info" section
    Then the view should show "Submitted By"
    When User collapses the completed view's "Service Team Info" section
    Then the view should not show "Submitted By"

  # ---------- Boundary values (BVA) ----------

  @bva @p1
  Scenario: An End Date&Time one minute after the Start is accepted - Actual Duration "1m"
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one minute after the Start time
    Then the "End Date&Time *" field should show no error
    When User clicks the Start screen's Submit button
    Then the Start screen should close
    When User clicks the maintenance list back arrow
    And User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    And that BDM card should show "1m"

  @bva @p2
  Scenario: 250-character Remarks are taken in full and a 251st character is not
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    # confirm on the first run: the Remarks limit (the BDM form's texts stop at 250)
    And User enters completion Remarks of 251 characters
    Then the "Remarks" field on the Start screen should hold the first 250 characters
    When User clicks the Start screen's back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the "Upcoming" maintenance list should be displayed

  @bva @p2
  Scenario: 250-character Corrective Measure is taken in full and a 251st character is not
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    And User clicks the View Form's Start button
    # confirm on the first run: the Corrective Measure limit
    And User enters completion Corrective Measure of 251 characters
    Then the "Corrective Measure" field on the Start screen should hold the first 250 characters
    When User clicks the Start screen's back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the "Upcoming" maintenance list should be displayed
