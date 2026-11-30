# Notes for this feature (app facts, defects, history): docs/feature-notes/MachineGroupView.md
@regression @view @machinegroup
Feature: View Machine Group via Configuration Module

  Each scenario opens the Machine Group this run created and shares. View counts as correct only when it shows
  the row's ID and name and exactly the machines Edit lists for the same record, and offers no way to change them.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machine Groups" feature
    And User has already created a Machine Group

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Search and open View Machine Group popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group ID in the popup should match the Machine Group row
    And Machine Group Name in the popup should match the Machine Group row
    And the Machine Group popup should show "Machines List"
    And Machine Group machine count should match the Machine Group row
    And the number of machines listed should match the Machine Group row
    And Machine Group popup should offer no Description field and no Status control
    And Close "X" button should be visible in Machine Group popup
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  # ---------- Positive ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: View lists the same machines as Edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User notes the machines listed in the Machine Group popup
    And User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name in the popup should match the Machine Group row
    And the Machine Group popup should list exactly the noted machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: The View Machine Group popup offers no way to change the record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name field should be non-editable
    And no Add Machines button should be in the Machine Group popup
    And no machine should offer a remove button
    And no Save or Submit button should be in the Machine Group popup
    When User taps on Machine Group Name field in View popup
    Then keyboard should NOT be displayed for Machine Group
    And Machine Group Name in the popup should match the Machine Group row
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid taps on a Machine Group record open only one View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User clicks Machine Group record multiple times quickly
    Then only one View Machine Group popup should open
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  # ---------- Boundary values (BVA) ----------

  # View takes no input: its BVA values are read back in View by MachineGroupCreation and MachineGroupUpdate.
