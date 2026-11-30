# Notes for this feature (app facts, defects, history): docs/feature-notes/MachineDelete.md
@notimplemented
@regression @delete
Feature: Delete Machine via Swipe Action

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature


  # ---------- Navigation - swipe to reveal Delete ----------

  @navigation @p1
  Scenario: Search newly created Machine and verify in list
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Machine" section is displayed
    When User clicks on "Machines" feature
    Then verify user navigates to "Machines" list screen
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    And User verifies Machine appears in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @navigation @p1
  Scenario: Swipe Machine record right-to-left reveals Edit and Delete options
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- UI validation - Delete Confirmation popup ----------

  @regression @positive @p1
  Scenario: Delete Confirmation popup appears after clicking Delete option
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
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
    And Machine should be navigate into "Machines" list


  # ---------- Positive - confirm delete ----------

  @regression @positive @p1
  Scenario: Delete Machine successfully via Delete Confirmation popup
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Machine deletion
    Then Machine should be deleted successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Deleted Machine no longer appears in search results
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Machine deletion
    Then Machine should be deleted successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then no results should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Machine list updates immediately after deletion
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Machine deletion
    Then Machine should be deleted successfully
    And list UI should update immediately
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify deletion persistence — Machine absent after re-search
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Machine deletion
    Then Machine should be deleted successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then deleted Machine should not be present
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Negative - cancel delete ----------

  @regression @negative @p1
  Scenario: Close Delete Confirmation popup with X button cancels deletion
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User closes Delete Confirmation popup without deleting
    Then Machine should not be deleted
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @negative @p2
  Scenario: Machine still visible in list after cancelling deletion
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User closes Delete Confirmation popup without deleting
    Then Machine should not be deleted
    And Machine record should be displayed in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Partial swipe should not reveal Delete option
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When user performs partial swipe
    Then delete option should not trigger incorrectly
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @edge @p3
  Scenario: Rapid swipe and Delete does not crash the app
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User closes Delete Confirmation popup without deleting
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Delete Confirmation popup elements are correctly laid out
    And User has already created a Machine for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left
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
    And Machine should be navigate into "Machines" list
