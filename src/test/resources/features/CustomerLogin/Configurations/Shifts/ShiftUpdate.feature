@regression @update
Feature: Update Shift via Swipe Action and Status Management


  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Shifts" feature


  # ---------- Navigation - search, swipe and Edit ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Shift popup and verify all fields
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Shifts" feature
    Then verify user navigates to "Shifts" list screen
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    And Shift ID should be visible and non-editable
    And Shift Name field should be pre-filled and editable
    And Shift Start field should be pre-filled and editable
    And Shift End field should be pre-filled and editable
    And Shift Duration field should be pre-filled and non-editable
    And Work Hours field should be pre-filled and non-editable
    And Save button should be visible
    And Close "X" button should be visible
    When User clicks Close "X" button
    Then popup should be closed without saving changes
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Positive ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Update Shift Name
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    And Shift Name field should be pre-filled and editable
    When User updates Shift Name
    Then Shift Name should match updated data
    When User clicks Save button
    Then Shift should be updated successfully
    And updated Shift should be reflected in Shifts list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Update Shift Start and End times
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User updates Shift Start time
    Then Shift Start should show the selected time
    When User updates Shift End time
    Then Shift End should show the selected time
    And Shift Duration should be auto-calculated
    And Work Hours should be auto-calculated
    When User clicks Save button
    Then Shift should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Update Shift Name with leading and trailing spaces
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User enters Shift Name with leading and trailing spaces
    And User clicks Save button
    Then system should trim spaces and update Shift successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Save Edit Shift without making any changes
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User clicks Save button without modification
    Then Shift should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Update Shift Name, Start and End together
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User updates Shift Name
    Then Shift Name should match updated data
    When User updates Shift Start time
    Then Shift Start should show the selected time
    When User updates Shift End time
    Then Shift End should show the selected time
    And Shift Duration should be auto-calculated
    When User clicks Save button
    Then Shift should be updated successfully
    And updated Shift should be reflected in Shifts list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p3
  Scenario: Shift Duration recalculates after changing times
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User updates Shift Start time
    Then Shift Start should show the selected time
    When User updates Shift End time
    Then Shift End should show the selected time
    And Shift Duration should be auto-calculated
    And Work Hours should be auto-calculated
    When User clicks Close "X" button
    Then popup should be closed without saving changes
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Shift breaks - edit ----------

  @regression @positive @p2
  Scenario: Add a break to an existing Shift
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    And Shift Breaks section should be visible
    When User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break Start time
    And User sets Break End time
    And User clicks Add button in Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And break should be added to the shift
    And shift should show 1 break
    When User clicks Save button
    Then Shift should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p3
  Scenario: Remove a break from an existing Shift
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User notes how many breaks the shift already has
    And User clicks Shift Breaks "+" button
    Then Add Break bottom sheet should be displayed
    When User enters valid Break Name
    And User sets Break Start time
    And User sets Break End time
    And User clicks Add button in Add Break bottom sheet
    Then Add Break bottom sheet should be closed
    And shift should show one more break than before
    When User removes a break from the shift
    Then break should be removed from the shift
    And shift should show as many breaks as it started with
    When User clicks Close "X" button
    Then popup should be closed without saving changes
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Negative - validation and the read-only ID ----------

  @regression @negative @p1
  Scenario: Update Shift with empty Shift Name
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User clears Shift Name field
    And User clicks Save button
    Then "This field is required" error should be displayed for Shift Name
    When User clicks Close "X" button
    Then popup should be closed without saving changes
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @negative @p2
  Scenario: Update Shift with only spaces in Shift Name
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User enters only spaces in Shift Name field
    And User clicks Save button
    Then "This field is required" error should be displayed for Shift Name
    When User clicks Close "X" button
    Then popup should be closed without saving changes
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @negative @p3
  Scenario: Update Shift Name with special characters
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User enters special characters in Shift Name field
    And User clicks Save button
    Then Shift should be updated successfully
    And updated Shift should be reflected in Shifts list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @negative @p3
  Scenario: Update Shift Name with maximum length value
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User enters maximum length Shift Name
    And User clicks Save button
    Then Shift should be updated successfully
    And updated Shift should be reflected in Shifts list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @negative @p2
  Scenario: Verify Shift ID is non-editable in Edit Shift popup
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    And Shift ID should be visible and non-editable
    And Shift ID should start with hash SHA prefix
    Then Shift ID should not be editable
    When User clicks Close "X" button
    Then popup should be closed without saving changes
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Close Edit Shift popup with unsaved changes
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User updates Shift Name
    And User clicks Close "X" button
    Then popup should be closed without saving changes
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @edge @p3
  Scenario: Rapid Save clicks should prevent duplicate Shift update
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User updates Shift Name
    And User clicks Save button multiple times quickly
    Then system should prevent duplicate updates
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @edge @p3
  Scenario: Rapid swipe right-to-left on Shift record
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record multiple times quickly
    Then only one Edit option should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Edit Shift popup UI elements and editability
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    And Shift ID should be visible
    And Shift Name field should be pre-filled and editable
    And Shift Start field should be pre-filled and editable
    And Shift End field should be pre-filled and editable
    And Shift Duration field should be pre-filled and non-editable
    And Work Hours field should be pre-filled and non-editable
    And Shift Breaks section should be visible
    And Save button should be visible
    And Close "X" button should be visible
    When User clicks Close "X" button
    Then popup should be closed without saving changes
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list
