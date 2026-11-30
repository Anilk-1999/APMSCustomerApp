# Notes for this feature (app facts, defects, history): docs/feature-notes/SpareView.md
@regression @view @spare
Feature: View Spare via Configuration Module

  Each scenario opens the Spare this run created and shares. View counts as correct only when it shows the row's ID
  and the saved Name, Code, UOM, Current Stock and Description, the same values Edit loads for the record, and
  offers no way to change them.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Spares" feature
    And User has already created a Spare

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Search and open View Spare popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare ID in the popup should match the Spare row
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    And Spare popup should offer no Status control
    And Close "X" button should be visible in Spare popup
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Positive ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: View shows the same values as Edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User notes the values in the Spare popup
    And User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare Name field should show the noted Spare Name
    And Spare Code field should show the noted Spare Code
    And UOM field should show the noted UOM
    And Current Stock field should show the noted Current Stock
    And Description field should show the noted Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: The View Spare popup offers no way to change the record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare Name field should be read-only in View
    And Spare Code field should be read-only in View
    And UOM field should be read-only in View
    And Current Stock field should be read-only in View
    And Description field should be read-only in View
    And no Save or Submit button should be in the Spare popup
    When User taps on Spare Name field in View popup
    Then keyboard should NOT be displayed for Spare
    When User taps on UOM in View popup
    Then the UOM dropdown should NOT open in View
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid taps on a Spare record open only one View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User clicks Spare record multiple times quickly
    Then only one View Spare popup should open
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Boundary values (BVA) ----------

  # View takes no input: its BVA values are read back in View by SpareCreation, SpareUpdate and
  # SpareStockUpdate.
