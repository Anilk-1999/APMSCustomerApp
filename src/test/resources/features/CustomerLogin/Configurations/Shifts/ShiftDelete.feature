@regression @delete
Feature: Delete Shift via Swipe Action


  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Shifts" feature


  # ---------- Navigation - swipe to reveal Delete ----------

  @navigation @p1
  Scenario: Search newly created Shift and verify in list
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Shifts" feature
    Then verify user navigates to "Shifts" list screen
    And User has already created a Shift for delete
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

  @navigation @p1
  Scenario: Swipe Shift record right-to-left reveals Edit and Delete options
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- UI validation - Delete Confirmation popup ----------

  @regression @positive @p1
  Scenario: Delete Confirmation popup appears after clicking Delete option
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    And delete confirmation message should be displayed
    And "Delete" button should be visible in Delete Confirmation popup
    And X close button should be visible in Delete Confirmation popup
    When User closes Delete Confirmation popup without deleting
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Positive - confirm delete ----------

  @regression @positive @p1
  Scenario: Delete Shift successfully via Delete Confirmation popup
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Shift deletion
    Then Shift should be deleted successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p1
  Scenario: Deleted Shift no longer appears in search results
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Shift deletion
    Then Shift should be deleted successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then no results should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Shift list updates immediately after deletion
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Shift deletion
    Then Shift should be deleted successfully
    And list UI should update immediately
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @positive @p2
  Scenario: Verify deletion persistence — Shift absent after re-search
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Shift deletion
    Then Shift should be deleted successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then deleted Shift should not be present
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Negative - cancel delete ----------

  @regression @negative @p1
  Scenario: Close Delete Confirmation popup with X button cancels deletion
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User closes Delete Confirmation popup without deleting
    Then Shift should not be deleted
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @negative @p2
  Scenario: Shift still visible in list after cancelling deletion
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User closes Delete Confirmation popup without deleting
    Then Shift should not be deleted
    And Shift record should be displayed in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Partial swipe should not reveal Delete option
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When user performs partial swipe
    Then delete option should not trigger incorrectly
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @edge @p3
  Scenario: Rapid swipe and Delete does not crash the app
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User closes Delete Confirmation popup without deleting
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Delete Confirmation popup elements are correctly laid out
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    And delete confirmation message should be displayed
    And "Delete" button should be visible in Delete Confirmation popup
    And X close button should be visible in Delete Confirmation popup
    When User closes Delete Confirmation popup without deleting
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Success message ----------

  @regression @positive @p2
  Scenario: Verify success message after Shift deletion
    And User has already created a Shift for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User swipes Shift record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Shift deletion
    Then Shift should be deleted successfully
    And delete success message should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list
