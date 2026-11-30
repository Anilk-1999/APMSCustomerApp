# Notes for this feature (app facts, defects, history): docs/feature-notes/RawMaterialView.md
@regression @view
Feature: View Raw Material via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Raw Materials" feature
    And User has a Raw Material with every field filled


  # ---------- UI validation ----------

  @positive @p1 @sanity @e2e
  Scenario: Search and open the View popup and verify every field
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Raw Material Name being viewed
    And User waits for search results to load
    Then system should display matching Raw Material results
    When User clicks on the Raw Material record
    Then "View Raw Material" popup should be displayed
    And Raw Material ID should be visible in View popup
    And Raw Material ID shown should start with hash RMA
    And Raw Material Name field should be visible in View popup
    And UOM dropdown should be visible in View popup
    And Description field should be visible in View popup
    And Close "X" button should be visible in Raw Material popup
    When User clicks Close "X" button in Raw Material popup
    Then "View Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Positive ----------

  @regression @positive @p1 @sanity
  Scenario: The displayed values match the Raw Material that was created
    When User opens the View popup for the Raw Material being viewed
    Then "View Raw Material" popup should be displayed
    And Raw Material Name shown should be the name that was created
    And UOM shown should be the unit of measure that was created
    And Description shown should be the description that was created
    When User clicks Close "X" button in Raw Material popup
    Then "View Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Reopening the View popup shows the same values
    When User opens the View popup for the Raw Material being viewed
    Then "View Raw Material" popup should be displayed
    And User notes the values shown in the View popup
    When User clicks Close "X" button in Raw Material popup
    Then "View Raw Material" popup should be closed
    When User clicks on the Raw Material record
    Then "View Raw Material" popup should be displayed
    And the View popup should show the values that were noted
    When User clicks Close "X" button in Raw Material popup
    Then "View Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p3
  Scenario: A Raw Material saved without a Description shows an empty Description
    When User has a Raw Material with the mandatory fields only
    And User opens the View popup for the mandatory-only Raw Material
    Then "View Raw Material" popup should be displayed
    And Raw Material Name shown should be the name that was created
    And UOM shown should be the unit of measure that was created
    And Description shown should be empty
    When User clicks Close "X" button in Raw Material popup
    Then "View Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  # ---------- Read-only ----------

  @regression @positive @p1 @sanity
  Scenario: Nothing in the View popup can be changed
    When User opens the View popup for the Raw Material being viewed
    Then "View Raw Material" popup should be displayed
    And Raw Material Name field should be non-editable in View popup
    And Description field should be non-editable in View popup
    And Save button should not be visible in View popup
    And Submit button should not be visible in View popup
    And Add Image tile should not be visible in View popup
    When User clicks Close "X" button in Raw Material popup
    Then "View Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1 @sanity
  Scenario: Tapping the UOM control in the View popup opens no options sheet
    When User opens the View popup for the Raw Material being viewed
    Then "View Raw Material" popup should be displayed
    When User clicks on UOM dropdown
    Then UOM options sheet should not be displayed
    And "View Raw Material" popup should remain open
    And UOM shown should be the unit of measure that was created
    When User clicks Close "X" button in Raw Material popup
    Then "View Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: The record is unchanged after being viewed
    When User opens the View popup for the Raw Material being viewed
    Then "View Raw Material" popup should be displayed
    When User clicks Close "X" button in Raw Material popup
    Then "View Raw Material" popup should be closed
    When User opens the Edit form for the Raw Material being viewed
    Then "Edit Raw Material" popup should be displayed
    And Raw Material Name field should be pre-filled with the record's name
    And UOM dropdown should show the record's unit of measure
    When User clicks Close "X" button in Raw Material popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Edge cases ----------

  @regression @edge @p2
  Scenario: Closing the View popup asks nothing, since nothing can be changed
    When User opens the View popup for the Raw Material being viewed
    Then "View Raw Material" popup should be displayed
    When User clicks Close "X" button in Raw Material popup
    Then no Confirmation Alert should be displayed for Raw Material
    And "View Raw Material" popup should be closed
    And verify user navigates to "Raw Materials" list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
