# Notes for this feature (app facts, defects, history): docs/feature-notes/ReasonView.md
@regression @view @reason
Feature: View Reason via Configuration Module

  Each scenario opens the Reason this run created and shares. View counts as correct only when it shows the row's ID
  and the saved Name, Types, Group, Timeout and Stop Trigger, the same values Edit loads for the Reason, and offers no
  way to change them: no + beside Reason Types and no remove button on a type.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Reasons" feature
    And the Reasons an earlier scenario left behind are deleted
    And User has already created a Reason

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Search and open View Reason popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason ID in the popup should match the Reason row
    And Reason Name field should show the saved Reason Name
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    And the Timeout note should read "If timeout is disabled, there's no set time to provide an actual reason."
    And Reason popup should offer no Status control
    And Close "X" button should be visible in Reason popup
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  # ---------- Positive ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: View shows the same values as Edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User notes the values in the Reason popup
    And User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason Name field should show the noted Reason Name
    And Reason Types field should show the noted Reason Types
    And Reason Group field should show the noted Reason Group
    And Timeout should be the noted Timeout
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @positive @p1 @sanity
  Scenario: View shows a saved Stop Trigger
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User turns Timeout on
    And User taps the Stop Trigger field
    And User sets the duration wheels to "01:30:00"
    And User saves the duration
    Then Select Duration should be closed
    And Stop Trigger field should show the duration "01:30:00" as "1h 30m"
    When User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Timeout should be on
    And Stop Trigger field should show the saved Stop Trigger
    And Stop Trigger field should be read-only in View
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User turns Timeout off
    And User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: The View Reason popup offers no way to change the Reason
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason Name field should be read-only in View
    And Reason Types should offer no way to add or remove a type in View
    And Reason Group dropdown should be read-only in View
    And no Save or Submit button should be in the Reason popup
    When User taps on the Reason Name field
    Then keyboard should NOT be displayed for Reason
    When User taps a Reason Type in View
    Then no Select Reason Types sheet should open in View
    When User taps the Reason Group dropdown in View
    Then no dropdown should open in View
    When User taps the Timeout switch in View
    Then Timeout should be the saved Timeout
    And Reason Name field should show the saved Reason Name
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid taps on a Reason record open only one View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User clicks Reason record multiple times quickly
    Then only one View Reason popup should open
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  # ---------- Boundary values (BVA) ----------

  # View takes no input: its BVA Stop Triggers are read back in View by ReasonCreation and ReasonUpdate.
