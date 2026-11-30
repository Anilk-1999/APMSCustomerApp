@regression @create
Feature: Create Shift via Configuration Module


  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Shifts" feature


  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Shifts list screen
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Shifts" feature
    Then verify user navigates to "Shifts" list screen
    Then Shifts list should be displayed
    And Add "+" button should be visible in Shifts list
    And Sort control should be available
    And Filter control should be available


  # ---------- Open the Add New Shift popup ----------

  @navigation @p1 @sanity
  Scenario: Open Add New Shift popup and verify all fields
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    And Shift Name field should be visible
    And Shift Start field should be visible
    And Shift End field should be visible
    And Shift Duration field should be visible
    And Work Hours field should be visible
    And Shift Breaks section should be visible
    And Submit button should be visible
    And Close "X" button should be visible
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list


  # ---------- Positive ----------

  @regression @positive @p1 @smoke @sanity
  Scenario: Create Shift with mandatory fields only
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User clicks on Shift Start field
    Then Start Time picker should be displayed
    When User saves the time picker
    Then Shift Start should show the selected time
    When User clicks on Shift End field
    Then End Time picker should be displayed
    When User saves the time picker
    Then Shift End should show the selected time
    And Shift Duration should be auto-calculated
    And Work Hours should be auto-calculated
    When User clicks Submit button
    Then Shift should be created successfully
    And newly created Shift should be visible in Shifts list screen
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p1 @sanity @e2e
  Scenario: Create Shift with a break
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    And Shift Duration should be auto-calculated
    And Work Hours should be auto-calculated
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break Start time
    And User sets Break End time
    And User clicks Add button in Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And break should be added to the shift
    And shift should show 1 break
    When User clicks Submit button
    Then Shift should be created successfully
    And newly created Shift should be visible in Shifts list screen
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Create Shift with leading and trailing spaces in Shift Name
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters Shift Name with leading and trailing spaces
    And User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button
    Then system should trim spaces and create Shift successfully
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Time picker ----------

  @regression @positive @p2
  Scenario: Shift Start opens the Start Time picker
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User clicks on Shift Start field
    Then Start Time picker should be displayed
    When User saves the time picker
    Then Shift Start should show the selected time
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Shift End opens the End Time picker
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User clicks on Shift End field
    Then End Time picker should be displayed
    When User saves the time picker
    Then Shift End should show the selected time
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @wheel @positive @p1
  Scenario: Choose Shift Start and Shift End on the time wheel
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User picks a Shift Start time on the wheel
    Then Shift Start should show the selected time
    And Shift Start should differ from the time the picker opened on
    When User picks a Shift End time on the wheel
    Then Shift End should show the selected time
    And Shift Duration should be auto-calculated
    And Shift Duration should equal the difference between the chosen times
    When User clicks Submit button
    Then Shift should be created successfully
    And newly created Shift should be visible in Shifts list screen
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @wheel @positive @p2
  Scenario: Shift Duration recomputes when the chosen End time changes on the wheel
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    And User picks a Shift Start time on the wheel
    Then Shift Start should show the selected time
    When User picks a Shift End time on the wheel
    Then Shift End should show the selected time
    And Shift Duration should equal the difference between the chosen times
    When User picks a Shift End time on the wheel
    Then Shift End should show the selected time
    And Shift Duration should equal the difference between the chosen times
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Closing the time picker without saving leaves Shift Start unset
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User clicks on Shift Start field
    Then Start Time picker should be displayed
    When User closes the time picker without saving
    Then Shift Start should remain unset
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list


  # ---------- Negative - mandatory fields ----------

  @regression @negative @p1
  Scenario: Create Shift without Shift Name
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User leaves Shift Name empty
    And User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button
    Then "This field is required" error should be displayed for Shift Name
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @negative @p1
  Scenario: Create Shift without Shift Start
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User does not set Shift Start time
    And User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button
    Then "This field is required" error should be displayed for Shift Start
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @negative @p1
  Scenario: Create Shift without Shift End
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User sets Shift Start time
    Then Shift Start should show the selected time
    When User does not set Shift End time
    And User clicks Submit button
    Then "This field is required" error should be displayed for Shift End
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @negative @p1
  Scenario: Submit Add New Shift without entering any data
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User clicks Submit button
    Then "This field is required" error should be displayed for Shift Name
    And "This field is required" error should be displayed for Shift Start
    And "This field is required" error should be displayed for Shift End
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @negative @p2
  Scenario: Create Shift with only spaces in Shift Name
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters only spaces in Shift Name field
    And User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button
    Then "This field is required" error should be displayed for Shift Name
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @negative @p2
  Scenario: Adding a break before setting Start and End times shows invalid message
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User clicks Shift Breaks "+" button
    Then invalid breaks message should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  # ---------- Boundary and invalid-data validation ----------

  @regression @negative @p2
  Scenario: Create Shift with special characters in Shift Name
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters special characters in Shift Name field
    And User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button
    Then Shift should be created successfully
    And newly created Shift should be visible in Shifts list screen
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list
    And Shift should be navigate into "Shifts" list

  @regression @bva @p2
  Scenario: Create Shift with single character Shift Name
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters single character Shift Name
    And User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button
    Then Shift should be created successfully
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @bva @p2
  Scenario: Create Shift with maximum length Shift Name
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters maximum length Shift Name
    And User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button
    Then Shift should be created successfully
    And newly created Shift should be visible in Shifts list screen
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list
    And Shift should be navigate into "Shifts" list

  @regression @bva @p3
  Scenario: Create Shift with long Shift Name
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters long Shift Name
    And User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button
    Then Shift should be created successfully
    And newly created Shift should be visible in Shifts list screen
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list
    And Shift should be navigate into "Shifts" list

  @regression @bva @p3
  Scenario: Create Shift with numeric Shift Name
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters numeric Shift Name
    And User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button
    Then Shift should be created successfully
    And newly created Shift should be visible in Shifts list screen
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list
    And Shift should be navigate into "Shifts" list


  # ---------- Shift breaks - multiple and remove ----------

  @regression @bva @p2
  Scenario: Create Shift with multiple breaks
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break Start time
    And User sets Break End time
    And User clicks Add button in Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And shift should show 1 break
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break Start time
    And User sets Break End time
    And User clicks Add button in Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And shift should show 2 breaks
    When User clicks Submit button
    Then Shift should be created successfully
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  # ---------- Shift breaks - the rules the app enforces ----------

  @regression @breaks @negative @p2
  Scenario: Break End before Break Start is refused
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break Start well into the shift
    Then Break Start should show the selected time
    When User sets Break End earlier than Break Start
    Then "Break end must be after start time" message should be displayed
    And Break End field should be empty
    When User clicks Add button in Add Break bottom sheet
    Then Add Break bottom sheet should still be open
    When User closes the Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And shift should show 0 breaks
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @breaks @negative @p2
  Scenario: The shortest break the app offers is one minute
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break Start time
    Then Break Start should show the selected time
    When User tries to set Break End inside the same minute as Break Start
    Then Break End picker should offer no minute earlier than one minute after Break Start
    When User saves the break time picker
    And User closes the Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And shift should show 0 breaks
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @breaks @negative @p2
  Scenario: A second break overlapping the first is refused
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break Start time
    And User sets Break End time
    And User clicks Add button in Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And shift should show 1 break
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break times overlapping the existing break
    And User clicks Add button in Add Break bottom sheet
    Then Add Break bottom sheet should still be open
    When User closes the Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And shift should show 1 break
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @breaks @bva @p2
  Scenario: The break picker offers no whole hour on a shift shorter than an hour
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User sets a Shift shorter than an hour
    Then Shift Start should show the selected time
    And Shift End should show the selected time
    And Shift Duration should be under an hour
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User opens the Break Start picker
    Then break picker column "Second" should be adjustable
    And break picker column "Minute" should be adjustable
    And break picker column "Hour" should not be adjustable
    When User saves the break time picker
    Then Add Break bottom sheet should be displayed
    When User closes the Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @bva @p3
  Scenario: Add a break then remove it before submitting
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break Start time
    And User sets Break End time
    And User clicks Add button in Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And shift should show 1 break
    When User removes a break from the shift
    Then break should be removed from the shift
    And shift should show 0 breaks
    When User clicks Submit button
    Then Shift should be created successfully
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Close Add New Shift popup without saving
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @edge @p3
  Scenario: Reopen Add New Shift popup resets all fields
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User clicks Close "X" button
    Then popup should be closed without saving data
    When User reopens Add New Shift popup
    Then "Add New Shift" popup should be displayed
    And all fields should be reset
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @edge @p3
  Scenario: Rapid multiple Submit clicks should prevent duplicate Shift creation
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    When User enters valid Shift Name
    Then Shift Name field should contain the entered Shift Name
    When User sets Shift Start time
    Then Shift Start should show the selected time
    When User sets Shift End time
    Then Shift End should show the selected time
    When User clicks Submit button multiple times quickly
    Then system should prevent duplicate Shift creation
    And module list should be in normal state
    When User clicks on search icon
    And User taps on search input field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And exactly one Shift should exist with that name
    When User clicks search close X button
    Then search field should be closed
    And Shift should be navigate into "Shifts" list


  # ---------- Search ----------

  @regression @navigation @p2
  Scenario: Search for a newly created Shift
    When User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- UI validation and list controls ----------

  @regression @positive @p2
  Scenario: Verify Add New Shift popup UI elements and read-only fields
    When User clicks on "+ Add" button in Shifts list screen
    Then "Add New Shift" popup should be displayed
    And all fields should be properly aligned
    And labels should be clearly visible
    And Shift Name field should be visible
    And Shift Start field should be visible
    And Shift End field should be visible
    And Shift Duration field should be non-editable
    And Work Hours field should be non-editable
    And Submit button should be visible
    And Close "X" button should be visible
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Verify Sort and Filter controls are available on Shifts list
    Then Shifts list should be displayed
    And Sort control should be available
    And Filter control should be available

  @regression @sort @positive @p2
  Scenario: Sort popup offers Id, Name and Status
    Then Shifts list should be displayed
    When User opens the Shifts Sort popup
    Then Sort popup should offer the "Id" option
    And Sort popup should offer the "Name" option
    And Sort popup should offer the "Status" option
    When User closes the Shifts popup
    Then Shifts list should be displayed

  @regression @sort @appdefect @positive @p2
  Scenario: Sort Shifts by name ascending
    Then Shifts list should be displayed
    When User opens the Shifts Sort popup
    And User sorts Shifts by "Name" "asc"
    Then Shifts list should be displayed
    And Shifts list should be ordered by name "asc"

  @regression @sort @positive @p2
  Scenario: Sort Shifts by name descending
    Then Shifts list should be displayed
    When User opens the Shifts Sort popup
    And User sorts Shifts by "Name" "desc"
    Then Shifts list should be displayed
    And Shifts list should be ordered by name "desc"

  @regression @sort @appdefect @positive @p2
  Scenario: Sort Shifts by id ascending
    Then Shifts list should be displayed
    When User opens the Shifts Sort popup
    And User sorts Shifts by "Id" "asc"
    Then Shifts list should be displayed
    And Shifts list should be ordered by id "asc"

  @regression @sort @positive @p2
  Scenario: Sort Shifts by id descending
    Then Shifts list should be displayed
    When User opens the Shifts Sort popup
    And User sorts Shifts by "Id" "desc"
    Then Shifts list should be displayed
    And Shifts list should be ordered by id "desc"

