@regression @view
Feature: View Holiday Details from Holidays List

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Holidays" feature
    And User has already created a Holiday

  # ---------- Navigation - open the View Holiday popup ----------

  @navigation @p1 @sanity @e2e
  Scenario: Search and open View Holiday popup and verify all fields
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Holidays" feature
    Then verify user navigates to "Holidays" list screen
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks on the Holiday record
    Then "View Holiday" popup should be displayed
    And Holiday ID in the popup should match the Holiday row
    And Holiday Name in the popup should match the Holiday row
    And Holiday Date in the popup should match the Holiday row
    And Holiday Name field should show the hint "Holiday Name *"
    And Holiday Date field should show the hint "Holiday Date *"
    And National Holiday switch should be labelled "Is National Holiday"
    And Close "X" button should be visible in Holiday popup
    And Save button should NOT be visible in Holiday popup
    And Submit button should NOT be visible in Holiday popup
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  # ---------- Read-only ----------

  @regression @navigation @p1 @sanity
  Scenario: Verify all View Holiday fields are read-only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks on the Holiday record
    Then "View Holiday" popup should be displayed
    And Holiday ID should be non-editable
    And Holiday Name field should be non-editable
    And Holiday Date field should be non-editable
    And no input cursor should be displayed in any Holiday field
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @negative @p1
  Scenario: Verify Holiday Name cannot be edited in View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks on the Holiday record
    Then "View Holiday" popup should be displayed
    When User taps on Holiday Name field in View popup
    Then keyboard should NOT be displayed for Holiday
    And Holiday Name in the popup should match the Holiday row
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @negative @p1
  Scenario: Verify National Holiday switch cannot be changed from the View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks on the Holiday record
    Then "View Holiday" popup should be displayed
    When User taps the National Holiday switch
    And User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should show the Holiday Type it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  # ---------- Close behaviour ----------

  @regression @navigation @p2
  Scenario: Verify View popup close keeps the searched Holiday listed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks on the Holiday record
    Then "View Holiday" popup should be displayed
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    And searched Holiday should remain visible in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @edge @p3
  Scenario: Reopen View popup multiple times
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks on the Holiday record
    Then "View Holiday" popup should be displayed
    And Holiday Name in the popup should match the Holiday row
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks on the Holiday record
    Then "View Holiday" popup should be displayed
    And Holiday Name in the popup should match the Holiday row
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Verify rapid click on Holiday record opens only one popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks Holiday record multiple times quickly
    Then only one Holiday View popup should open
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen
