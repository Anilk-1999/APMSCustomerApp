# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductGroupView.md
@regression @view @productgroup
Feature: View Product Group via Configuration Module

  Each scenario opens the Product Group this run created and shares. View counts as correct only when it shows the
  row's ID and the saved Name, Code and Description, the same values Edit loads for the record, and offers no way
  to change them.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Product Groups" feature
    And User has already created a Product Group

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Search and open View Product Group popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And Product Group ID in the popup should match the Product Group row
    And the Product Group popup should show the saved Name, Code and Description
    And Product Group popup should offer no Status control
    And Close "X" button should be visible in Product Group popup
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  # ---------- Positive ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: View shows the same values as Edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User notes the values in the Product Group popup
    And User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the noted values
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: The View Product Group popup offers no way to change the record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And Product Group Name field should be read-only
    And Product Group Code field should be read-only
    And Description field should be read-only
    And no Save or Submit button should be in the Product Group popup
    When User taps on Product Group Name field in View popup
    Then keyboard should NOT be displayed for Product Group
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid taps on a Product Group record open only one View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User clicks Product Group record multiple times quickly
    Then only one View Product Group popup should open
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  # ---------- Boundary values (BVA) ----------

  # View takes no input: its BVA values are read back in View by ProductGroupCreation and ProductGroupUpdate.
