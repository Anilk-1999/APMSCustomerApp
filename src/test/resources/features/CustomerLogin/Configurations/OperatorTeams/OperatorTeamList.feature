@regression @list
Feature: Search the Operator Team list

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Operator Team" feature
    And User has already created an Operator Team

  @regression @search @positive @p2
  Scenario: The Operator Team list offers Search and Add only
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Operator Team" feature
    Then verify user navigates to "Operator Team" list screen
    And Search button should be visible in Operator Team list
    And Add button should be visible in Operator Team list
    And Operator Team list should offer no Sort or Filter button

  @regression @search @positive @p2
  Scenario: Search finds an Operator Team by its Team Code
    Given another Operator Team exists with a known Team Code
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Team Code of the other Operator Team in the search field
    And User waits for search results to load
    Then the Operator Team with that Team Code should be listed
    And every listed Operator Team should match the search by name or Team Code
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @navigation @p3
  Scenario: The back arrow returns to Account Preferences
    When User goes back to Account Preferences from the list
    Then Account Preferences should be displayed
    When User clicks on "Operator Team" feature
    Then Operator Team list should be displayed
    And User should return to Operator Team list screen

  @regression @positive @p3
  Scenario: Scrolling to the end lists every Operator Team the header counts
    When User notes the Operator Team count
    And User scrolls the Operator Team list to the end
    Then "End Of List" should be shown at the bottom of the Operator Team list
    And the distinct Operator Teams seen while scrolling should equal the noted count
    When User scrolls the Operator Team list back to the top
    Then User should return to Operator Team list screen

  @regression @search @positive @p3
  Scenario Outline: Search Operator Teams by <term>
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Operator Team search term "<term>"
    And User waits for search results to load
    Then Operator Team search results should be "<result>"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

    Examples:
      | term                       | result                   |
      | the exact name             | the Operator Team listed |
      | a partial name             | the Operator Team listed |
      | the name in upper case     | the Operator Team listed |
      | a name that does not exist | no Operator Teams listed |
