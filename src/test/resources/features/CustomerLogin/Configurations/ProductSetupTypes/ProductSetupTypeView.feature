# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductSetupTypeView.md
@regression @view
Feature: View Product Setup Type Details

  Background:
    Given User is on the "Product Setup Types" list screen


  @navigation @p1 @sanity @e2e
  Scenario: Search and open the View popup and verify every field
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Product Setup Types" feature
    Then verify user navigates to "Product Setup Types" list screen
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User clicks on the Product Setup Type record
    Then "View Product Setup Type" popup should be displayed
    And Product Setup Type ID should be visible in View popup
    And Product Setup Type image should be visible in View popup
    And Product Setup Name field should be visible in View popup
    And Description field should be visible in View popup
    And Machine Output Timer section with its caption should be visible
    And Machine Output Timer field should be visible in View popup
    And Product Setup Timer section with its caption should be visible
    And Product Setup Timer field should be visible in View popup
    When User clicks Close "X" button on Product Setup Type popup
    Then "View Product Setup Type" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @positive @p1 @sanity
  Scenario: Nothing in the View popup can be changed
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User clicks on the Product Setup Type record
    Then "View Product Setup Type" popup should be displayed
    And Product Setup Name field should be non-editable in View popup
    And Description field should be non-editable in View popup
    And Machine Output Timer field should be non-editable in View popup
    And Product Setup Timer field should be non-editable in View popup
    And Submit button should not be visible in View popup
    And Save button should not be visible in View popup
    And Product Setup Type image edit pencil should not be visible in View popup
    When User clicks Close "X" button on Product Setup Type popup
    Then no Confirmation Alert should be displayed
    And "View Product Setup Type" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1 @sanity
  Scenario: Tapping a timer in the View popup opens no duration picker
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User clicks on the Product Setup Type record
    Then "View Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    Then "Select Duration" popup should not be displayed
    And "View Product Setup Type" popup should be displayed
    When User taps Product Setup Timer field
    Then "Select Duration" popup should not be displayed
    And "View Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then "View Product Setup Type" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @positive @p1 @sanity
  Scenario: Displayed values match the Product Setup Type that was created
    And User has already created a Product Setup Type with all fields filled
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User clicks on the Product Setup Type record
    Then "View Product Setup Type" popup should be displayed
    And Product Setup Name shown should match the created name
    And Description shown should match the created description
    And Machine Output Timer shown should match the duration that was set
    And Product Setup Timer shown should match the duration that was set
    And Product Setup Type ID shown should start with hash STA
    When User clicks Close "X" button on Product Setup Type popup
    Then "View Product Setup Type" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list
