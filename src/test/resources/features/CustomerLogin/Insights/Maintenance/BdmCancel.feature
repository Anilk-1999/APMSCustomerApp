# Notes for this feature (app facts, defects, history): docs/feature-notes/BdmCancel.md
@regression @maintenance @bdm @bdmcancel
Feature: Cancel a Breakdown (BDM) maintenance request - Upcoming > Breakdown (BDM) > swipe > Cancel

  A Schedule BDM in Upcoming > Breakdown (BDM) is cancelled from its card (swipe, Cancel, a reason, "Yes, Cancel")
  and read back in Cancelled Maintenance, whose view shows when, by whom and why it was cancelled.
  Only the two machines set aside for Maintenance automation are used; every BDM on them is test data.
  Lines marked "# confirm on the first run" hold texts or rules the app has not shown yet.

  Background:
    When User clicks on profile icon
    And User clicks on the "Maintenance" Insights tile
    Then the Maintenance Tracker should be displayed

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: A right-to-left swipe on a Breakdown (BDM) card shows Edit, Reschedule and Cancel
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User swipes that BDM card from right to left
    Then that BDM card should show the "Edit" action
    And that BDM card should show the "Reschedule" action
    And that BDM card should show the "Cancel" action

  @navigation @p2
  Scenario: A left-to-right swipe closes the card's actions without changing the record
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User notes the request number of that BDM card
    And User swipes that BDM card from right to left
    Then that BDM card should show the "Cancel" action
    When User swipes that BDM card from left to right
    Then that BDM card should not show the "Edit" action
    And that BDM card should not show the "Reschedule" action
    And that BDM card should not show the "Cancel" action
    And a BDM card with the noted Cause should be listed
    And that BDM card should show the noted request number

  @navigation @p1 @sanity
  Scenario: Cancel opens the Cancel Record popup for that record
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User notes the request number of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    Then the "Cancel Record" popup should be displayed
    And the Cancel Record popup should show the noted request number as "#:<request number>"
    And the Cancel Record popup should read "Are you sure you want to cancel this record?"
    And the Cancel Record popup should read "Please provide a reason for cancellation and confirm your action"
    And the "Reason to cancel *" field should be visible in the popup
    And the "Reason to cancel *" field should be empty
    And the "Yes, Cancel" button should be visible in the popup
    And the Cancel Record popup's close X should be visible

  @navigation @p1
  Scenario: The Cancel Record popup's X closes it and the record stays in Upcoming > Breakdown (BDM)
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User notes the request number of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    Then the "Cancel Record" popup should be displayed
    When User closes the Cancel Record popup with its X
    Then the Cancel Record popup should be closed
    And the "Upcoming" maintenance list should be displayed
    And the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show the noted request number

  @navigation @p1
  Scenario: The tracker's Cancelled tile opens Cancelled Maintenance with its range, filter, tabs and search
    Then the "Cancelled" tracker tile should be visible with its count
    When User clicks the "Cancelled" tracker tile
    Then the "Cancelled Maintenance" maintenance list should be displayed
    And the BDM breadcrumb should read "Maintenance" > "Cancelled"
    And the list should read "List of all cancelled maintenances"
    And the list should show the "Selected Range" label
    And the list's Selected Range should read the first of this month 08:00 to tomorrow 07:59
    And the list's filter button should be visible
    And the "Preventive (PM)" tab should be visible with its count
    And the "Breakdown (BDM)" tab should be visible with its count
    And the list's search field should show "Search..."

  @navigation @p1
  Scenario: The Cancelled Maintenance back arrow returns to the Maintenance Tracker
    When User clicks the "Cancelled" tracker tile
    Then the "Cancelled Maintenance" maintenance list should be displayed
    When User clicks the maintenance list back arrow
    Then the Maintenance Tracker should be displayed
    And the "Cancelled" tracker tile should be visible with its count

  @navigation @p1
  Scenario: Cancelled Maintenance switches between its Preventive (PM) and Breakdown (BDM) tabs
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    Then the "Cancelled Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And every listed card should be a "BDM" card
    And the "Breakdown (BDM)" tab count should equal the cards listed
    When User opens the "Preventive (PM)" tab
    Then the "Preventive (PM)" tab should be selected
    And every listed card should be a "PM" card
    And the "Preventive (PM)" tab count should equal the cards listed

  @navigation @p1
  Scenario: A cancelled BDM opens the Breakdown Maintenance view at Maintenance > Cancelled > View
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    And the view's breadcrumb should read "Maintenance" > "Cancelled" > "View"
    And the view should show the "Cancelled" section

  @navigation @p2
  Scenario: The cancelled view's back arrow returns to Cancelled Maintenance on the Breakdown (BDM) tab
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    When User clicks the view's back arrow
    Then the "Cancelled Maintenance" maintenance list should be displayed
    And the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed

  @needsdata @navigation @p2
  Scenario: Cancel from the machine's own list - Active Machines > machine > Maintenance Tracker > Upcoming
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the maintenance list back arrow if one is shown
    And User clicks on the "Machines" dashboard tab
    And User opens the machine card of "Quick QA APMS Production Machine"
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the machine's "Upcoming" maintenance card
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    # confirm on the first run: the machine's list offers the same swipe actions
    When User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    Then the "Cancel Record" popup should be displayed
    When User enters the Reason to cancel "Cancelled from the machine view"
    And User clicks "Yes, Cancel" on the Cancel Record popup
    Then the Cancel Record popup should be closed
    And no BDM card with the noted Cause should be listed

  # ---------- Positive ----------

  @positive @p1 @e2e
  Scenario: Cancel a new Schedule BDM with a reason - success message, gone from Upcoming, read back in Cancelled > Breakdown (BDM)
    Given a new Schedule BDM is created on "Quick QA APMS Production Machine" with the member "Anil Kumar M" and the activity group "act grp 123"
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User notes the request number of that BDM card
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    Then the "Cancel Record" popup should be displayed
    And the Cancel Record popup should show the noted request number as "#:<request number>"
    When User enters the Reason to cancel "Breakdown cancelled by automation"
    Then the "Reason to cancel *" field should hold "Breakdown cancelled by automation"
    When User clicks "Yes, Cancel" on the Cancel Record popup
    Then the Cancel Record popup should be closed
    And the BDM banner should read "Success" and "Record cancelled successfully"
    And the "Upcoming" maintenance list should be displayed
    And the "Breakdown (BDM)" tab should be selected
    And no BDM card with the noted Cause should be listed
    When User clicks the maintenance list back arrow
    Then the Maintenance Tracker should be displayed
    When User clicks the "Cancelled" tracker tile
    Then the "Cancelled Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show the noted request number
    And that BDM card should show "Quick QA APMS Production Machine"
    And that BDM card should show "BDM"
    And that BDM card should show "Cancelled"
    And that BDM card should show "Anil Kumar M"
    And that BDM card should show "Breakdown cancelled by automation"
    When User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    And the view's breadcrumb should read "Maintenance" > "Cancelled" > "View"
    And the view should show the noted request number
    And the view should show the noted Schedule Date&Time
    And the view should show "BDM"
    And the view should show "Quick QA APMS Production Machine"
    And the view should show "1 day early"
    And the view's "Created By" should read "Anil Kumar M"
    And the view's "Date & Time" should show today's date
    And the view's "Cause" should read the noted Cause
    And the view should show the "Cancelled" section
    And the Cancelled section should show today's date
    And the Cancelled section should show the user "Anil Kumar M"
    And the Cancelled section should show the reason "Breakdown cancelled by automation"
    And the view's "Activity Groups" should list "act grp 123"
    And the view's "Activity Groups" count should read "1"
    And the view's "Additional Activities" count should read "0"

  @positive @p1
  Scenario: Cancel a Schedule BDM on the second machine, Control plan Machine - read back in Cancelled > Breakdown (BDM)
    Given a Schedule BDM on "Control plan Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show "Control plan Machine"
    When User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    Then the "Cancel Record" popup should be displayed
    When User enters the Reason to cancel "Second machine breakdown not needed"
    And User clicks "Yes, Cancel" on the Cancel Record popup
    Then the Cancel Record popup should be closed
    And no BDM card with the noted Cause should be listed
    When User clicks the maintenance list back arrow
    And User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show "Control plan Machine"
    When User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    And the view should show "Control plan Machine"
    And the view's "Cause" should read the noted Cause
    And the Cancelled section should show the reason "Second machine breakdown not needed"

  @positive @p1
  Scenario: A reason with digits and special characters is saved exactly as typed
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User enters the Reason to cancel "Spare #12 / not available (vendor) - 50% done"
    Then the "Reason to cancel *" field should hold "Spare #12 / not available (vendor) - 50% done"
    When User clicks "Yes, Cancel" on the Cancel Record popup
    Then the Cancel Record popup should be closed
    When User clicks the maintenance list back arrow
    And User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "Breakdown Maintenance" view should be displayed
    And the Cancelled section should show the reason "Spare #12 / not available (vendor) - 50% done"

  # ---------- Filters and search - Cancelled Maintenance ----------

  @filter @navigation @p1
  Scenario: The date range picker offers its ranges with This month selected
    When User clicks the "Cancelled" tracker tile
    Then the "Cancelled Maintenance" maintenance list should be displayed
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
    When User clicks the "Cancelled" tracker tile
    Then the "Cancelled Maintenance" maintenance list should be displayed
    When User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User notes the list's Selected Range
    And User clicks the list's filter button
    Then the "Filters" sheet should be displayed
    And the Filters sheet should show the "Selected Range" label
    And the Filters sheet's Selected Range should read the noted Selected Range
    And the Filters sheet's calendar button should be visible
    And the Filters sheet should show the "Machine" category with "0 selected"
    And the Filters sheet should show the "Completion Time Type" category with "0 selected"
    And the "Machine" category should be open
    And the Filters sheet should list "Quick QA APMS Production Machine" with its record count
    And the "Clear All" button should be visible in the Filters sheet
    And the "Apply" button should be visible in the Filters sheet
    And the Filters sheet should read "* If filter items is not selected by default all data is listed"
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: Filter by "Quick QA APMS Production Machine" - only that machine's cancelled BDMs are listed
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User clicks the list's filter button
    Then the "Filters" sheet should be displayed
    When User ticks "Quick QA APMS Production Machine" in the Filters sheet
    Then "Quick QA APMS Production Machine" should be ticked in the Filters sheet
    And the Filters sheet should show the "Machine" category with "1 selected"
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed
    And the "Breakdown (BDM)" tab should be selected
    And every listed card should show "Quick QA APMS Production Machine"
    And the "Breakdown (BDM)" tab count should equal the cards listed
    And a BDM card with the noted Cause should be listed
    When User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: Filter by "Control plan Machine" - the production machine's cancelled BDM is not listed
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User clicks the list's filter button
    And User ticks "Control plan Machine" in the Filters sheet
    Then the Filters sheet should show the "Machine" category with "1 selected"
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed
    And every listed card should show "Control plan Machine"
    And no BDM card with the noted Cause should be listed
    When User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p2
  Scenario: Filter by both machines - "2 selected" and the cards of both are listed
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User clicks the list's filter button
    And User ticks "Quick QA APMS Production Machine" in the Filters sheet
    And User ticks "Control plan Machine" in the Filters sheet
    Then the Filters sheet should show the "Machine" category with "2 selected"
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed
    And every listed card should show one of "Quick QA APMS Production Machine" and "Control plan Machine"
    And a BDM card with the noted Cause should be listed
    When User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p2
  Scenario: A machine's count in Filters is its number of cancelled records in the range
    When User clicks the "Cancelled" tracker tile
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
  Scenario: Completion Time Type lists "Early" with its count for a BDM cancelled before its schedule
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User clicks the list's filter button
    And User opens the "Completion Time Type" category in the Filters sheet
    Then the "Completion Time Type" category should be open
    And the Filters sheet should list "Early" with its record count
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p2
  Scenario: Filter by Completion Time Type "Early" - every listed card was cancelled early
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User clicks the list's filter button
    And User opens the "Completion Time Type" category in the Filters sheet
    And User ticks "Early" in the Filters sheet
    Then the Filters sheet should show the "Completion Time Type" category with "1 selected"
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the view should show "1 day early"
    When User clicks the view's back arrow
    When User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p1
  Scenario: Clear All resets every category to "0 selected" and lists every record again
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User notes the "Breakdown (BDM)" tab count
    And User clicks the list's filter button
    And User ticks "Control plan Machine" in the Filters sheet
    And User clicks "Apply" in the Filters sheet
    And User clicks the list's filter button
    Then "Control plan Machine" should be ticked in the Filters sheet
    When User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed
    And the "Breakdown (BDM)" tab count should be as noted
    When User clicks the list's filter button
    Then the Filters sheet should show the "Machine" category with "0 selected"
    And the Filters sheet should show the "Completion Time Type" category with "0 selected"
    And "Control plan Machine" should not be ticked in the Filters sheet
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p2
  Scenario: Tapping outside the Filters sheet closes it without applying the tick
    When User clicks the "Cancelled" tracker tile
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
    When User clicks the "Cancelled" tracker tile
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
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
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

  @filter @navigation @p2
  Scenario: A "Today" range lists a BDM handled today
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User clicks the list's filter button
    And User opens the Filters sheet's date range
    And User picks the "Today" range
    And User applies the date range
    # confirm on the first run: the "Today" range's text
    Then the Filters sheet's Selected Range should read today 08:00 to tomorrow 07:59
    When User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed
    And a BDM card with the noted Cause should be listed
    When User clicks the list's filter button
    And User opens the Filters sheet's date range
    And User picks the "This month" range
    And User applies the date range
    And User clicks "Apply" in the Filters sheet
    Then the Filters sheet should be closed

  @filter @navigation @p2
  Scenario: The machine filter applied on Breakdown (BDM) leaves the Preventive (PM) tab as it was
    When User clicks the "Cancelled" tracker tile
    And User opens the "Preventive (PM)" tab
    And User notes the "Preventive (PM)" tab count
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    When User clicks the list's filter button
    And User ticks "Quick QA APMS Production Machine" in the Filters sheet
    And User clicks "Apply" in the Filters sheet
    Then every listed card should show "Quick QA APMS Production Machine"
    When User opens the "Preventive (PM)" tab
    Then the "Preventive (PM)" tab should be selected
    And the "Preventive (PM)" tab count should be as noted
    When User opens the "Breakdown (BDM)" tab
    And User clicks the list's filter button
    And User clicks "Clear All" in the Filters sheet
    Then the Filters sheet should be closed

  @search @navigation @p1
  Scenario: Search Cancelled Maintenance > Breakdown (BDM) by the Cause, the request number and an unknown text
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User searches the maintenance list for the noted Cause
    Then exactly one BDM card with the noted Cause should be listed
    When User notes the request number of that BDM card
    And User searches the maintenance list for the noted request number
    Then a BDM card with the noted Cause should be listed
    And that BDM card should show the noted request number
    When User searches the maintenance list for "zz-no-such-record-zz"
    Then no cards should be listed
    And the list should show "No results found"
    When User clears the maintenance list search
    Then a BDM card with the noted Cause should be listed

  # ---------- Negative ----------

  @negative @p1
  Scenario: Yes, Cancel with an empty reason is refused - the record stays in Upcoming
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    Then the "Cancel Record" popup should be displayed
    When User clicks "Yes, Cancel" on the Cancel Record popup
    Then the "Reason to cancel *" field should show the error "This field is required"
    And the "Cancel Record" popup should be displayed
    When User closes the Cancel Record popup with its X
    Then the Cancel Record popup should be closed
    And a BDM card with the noted Cause should be listed

  @negative @p1
  Scenario: A reason of only spaces is refused - the record stays in Upcoming
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User enters the Reason to cancel "     "
    And User clicks "Yes, Cancel" on the Cancel Record popup
    # confirm on the first run: spaces count as empty
    Then the "Reason to cancel *" field should show the error "This field is required"
    And the "Cancel Record" popup should be displayed
    When User closes the Cancel Record popup with its X
    Then a BDM card with the noted Cause should be listed

  @negative @p1
  Scenario: Closing the popup after typing a reason does not cancel the record
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User enters the Reason to cancel "Typed but not confirmed"
    And User closes the Cancel Record popup with its X
    # confirm on the first run: like BDM Reschedule, entered data makes the X ask first
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Cancel Record popup should be closed
    And a BDM card with the noted Cause should be listed
    When User clicks the maintenance list back arrow
    And User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then no BDM card with the noted Cause should be listed

  @negative @p2
  Scenario: Tapping outside the Cancel Record popup does not cancel the record
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User enters the Reason to cancel "Outside tap"
    And User taps outside the Cancel Record popup
    # confirm on the first run: whether the popup closes or stays
    Then the "Cancel Record" popup should be displayed
    When User closes the Cancel Record popup with its X
    # confirm on the first run: like BDM Reschedule, entered data makes the X ask first
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then a BDM card with the noted Cause should be listed

  @negative @p2
  Scenario: A cancelled BDM has no Cancel action in Cancelled Maintenance
    Given a BDM on "Quick QA APMS Production Machine" cancelled today is listed in Cancelled > Breakdown (BDM)
    When User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then a BDM card with the noted Cause should be listed
    When User swipes that BDM card from right to left
    Then that BDM card should not show the "Cancel" action
    And that BDM card should not show the "Edit" action
    And that BDM card should not show the "Reschedule" action

  # ---------- Edge cases ----------

  @edge @p1
  Scenario: Double-tapping Yes, Cancel cancels the record once
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User enters the Reason to cancel "Double tap"
    And User double-taps "Yes, Cancel" on the Cancel Record popup
    Then the Cancel Record popup should be closed
    And no BDM card with the noted Cause should be listed
    When User clicks the maintenance list back arrow
    And User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then exactly one BDM card with the noted Cause should be listed

  @edge @p2
  Scenario: A reason with leading and trailing spaces is read back without them
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User enters the Reason to cancel "   Trimmed reason   "
    And User clicks "Yes, Cancel" on the Cancel Record popup
    And User clicks the maintenance list back arrow
    And User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    # confirm on the first run: the app trims the reason
    Then the Cancelled section should show the reason "Trimmed reason"

  @edge @p2
  Scenario: A reason on two lines is read back as typed
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User enters the Reason to cancel on two lines "Line one" and "Line two"
    And User clicks "Yes, Cancel" on the Cancel Record popup
    And User clicks the maintenance list back arrow
    And User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the Cancelled section should show the reason "Line one" and "Line two" on two lines

  @edge @p2
  Scenario: Reopening the popup after an empty-reason error starts clean
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User clicks "Yes, Cancel" on the Cancel Record popup
    Then the "Reason to cancel *" field should show an error
    When User closes the Cancel Record popup with its X
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    Then the "Cancel Record" popup should be displayed
    And the "Reason to cancel *" field should be empty
    And the "Reason to cancel *" field should show no error

  @edge @p2
  Scenario: The success message goes away by itself
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User enters the Reason to cancel "Banner timeout"
    And User clicks "Yes, Cancel" on the Cancel Record popup
    Then the BDM banner should read "Success" and "Record cancelled successfully"
    And the BDM banner should be gone within 10 seconds

  # ---------- Boundary values (BVA) - Reason to cancel ----------

  @bva @p1
  Scenario: A one-character reason is accepted and read back
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    And User enters the Reason to cancel "S"
    And User clicks "Yes, Cancel" on the Cancel Record popup
    Then the Cancel Record popup should be closed
    When User clicks the maintenance list back arrow
    And User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the Cancelled section should show the reason "S"

  @bva @p1
  Scenario: A 250-character reason is accepted and read back in full
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    # confirm on the first run: the reason's limit (Cause and Instructions stop at 250)
    And User enters a Reason to cancel of 250 characters
    Then the "Reason to cancel *" field should hold all 250 characters
    When User clicks "Yes, Cancel" on the Cancel Record popup
    Then the Cancel Record popup should be closed
    When User clicks the maintenance list back arrow
    And User clicks the "Cancelled" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the Cancelled section should show the 250-character reason

  @bva @p2
  Scenario: A 251st character is not taken
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User swipes that BDM card from right to left
    And User taps the "Cancel" action on that BDM card
    # confirm on the first run: the reason's limit
    And User enters a Reason to cancel of 251 characters
    Then the "Reason to cancel *" field should hold the first 250 characters
    When User closes the Cancel Record popup with its X
    # confirm on the first run: like BDM Reschedule, entered data makes the X ask first
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then a BDM card with the noted Cause should be listed
