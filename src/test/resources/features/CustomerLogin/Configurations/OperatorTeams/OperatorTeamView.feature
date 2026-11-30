@regression @view
Feature: View Operator Team Details from Operator Team List

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Operator Team" feature
    And User has already created an Operator Team

  # ---------- Navigation - open the View Operator Team popup ----------

  @navigation @p1 @sanity @e2e
  Scenario: Search and open View Operator Team popup and verify all fields
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Operator Team" feature
    Then verify user navigates to "Operator Team" list screen
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And Operator Team ID in the popup should match the Operator Team row
    And Team Name in the popup should match the Operator Team row
    And Team Code in the popup should match the Operator Team row
    And Team Members count should match the Operator Team row
    And exactly one team member should be the Team lead
    And Close "X" button should be visible in Operator Team popup
    And no Save or Submit button should be in the Operator Team popup
    And no Add Team Member button should be in the Operator Team popup
    And no team member should offer a Remove button
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Read-only ----------

  @regression @navigation @p1 @sanity
  Scenario: Verify all View Operator Team fields are read-only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And Team Code field should be non-editable
    And Team Name field should be non-editable
    And Description field should be non-editable in Operator Team popup
    And no input cursor should be displayed in any Operator Team field
    When User taps on Team Name field in View popup
    Then keyboard should NOT be displayed for Operator Team
    And Team Name in the popup should match the Operator Team row
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: Verify the Team lead cannot be changed from the View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And every team member's Lead button should be disabled
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @navigation @p2
  Scenario: Expanding a team member in View shows its operator and level read-only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    When User expands team member 1
    Then team member 1 Operator and Level should match its header
    And team member 1 Operator and Level should be read-only
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Close behaviour and edge cases ----------

  @edge @p3
  Scenario: Reopen View Operator Team popup multiple times
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And Team Name in the popup should match the Operator Team row
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And Team Name in the popup should match the Operator Team row
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @edge @p3
  Scenario: Rapid click on an Operator Team record opens only one popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks Operator Team record multiple times quickly
    Then only one View Operator Team popup should open
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen
