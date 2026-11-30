@regression @view
Feature: View Activity Details from Activities List

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Activities" feature
    And User has already created an Activity

  # ---------- Navigation - open the View Activity popup ----------

  @navigation @p1 @sanity
  Scenario: Search and open View Activity popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks on newly created Activity record
    Then "View Activity" popup should be displayed
    And Activity ID should be visible
    And Activity popup should offer no Status control
    And Activity Name should be visible
    And Description should be visible if available
    And "Is Function Applicable" toggle should be visible
    And Close "X" button should be visible
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Read-only ----------

  @regression @devicekeyboard @navigation @p1 @sanity
  Scenario: Verify all View Activity fields are read-only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks on newly created Activity record
    Then "View Activity" popup should be displayed
    Then Activity ID field should be read-only
    And Activity popup should offer no Status control
    And Activity Name field should be read-only
    And Description field should be read-only
    And "Is Function Applicable" toggle should be read-only
    And no input cursor should be displayed in any field
    And user should not be able to modify any value
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @devicekeyboard @negative @p1
  Scenario: Verify Activity Name field cannot be edited
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks on newly created Activity record
    Then "View Activity" popup should be displayed
    And User taps on Activity Name field
    Then keyboard should NOT be displayed
    And cursor should NOT be visible
    And Activity Name value should remain unchanged
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @devicekeyboard @negative @p1
  Scenario: Verify Description field cannot be edited
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks on newly created Activity record
    Then "View Activity" popup should be displayed
    And User taps on Description field
    Then keyboard should NOT be displayed
    And cursor should NOT be visible
    And Description value should remain unchanged
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @negative @p1
  Scenario: Verify toggle cannot be changed from View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks on newly created Activity record
    Then "View Activity" popup should be displayed
    Then current toggle state should be captured
    When User taps on "Is Function Applicable" toggle
    Then toggle state should remain unchanged
    And no update action should be triggered
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Data accuracy ----------

  @regression @navigation @p1 @sanity @e2e
  Scenario: Verify Activity view data accuracy
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks on newly created Activity record
    Then "View Activity" popup should be displayed
    Then displayed Activity ID should match created Activity data
    And Activity popup should offer no Status control
    And displayed Activity Name should match created Activity data
    And displayed Description should match created Activity data if available
    And displayed toggle state should match created Activity data
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- No Edit or Save actions in View mode ----------

  @negative @p1
  Scenario: Verify no Save or Edit option is available in View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks on newly created Activity record
    Then "View Activity" popup should be displayed
    Then Save button should NOT be visible
    And Submit button should NOT be visible
    And Update button should NOT be visible
    And Edit option should NOT be visible
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Close behaviour ----------

  @regression @navigation @p2
  Scenario: Verify popup close functionality
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks on newly created Activity record
    Then "View Activity" popup should be displayed
    And Close "X" button should be visible
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    And searched Activity should remain visible in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify View Activity popup UI alignment
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks on newly created Activity record
    Then "View Activity" popup should be displayed
    Then popup title should be clearly visible
    And all labels should be properly aligned
    And all values should be readable
    And Close "X" button should be correctly positioned
    And popup should not overlap with screen edges
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Verify rapid click on Activity record opens only one popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And newly created Activity should be visible in list
    When User clicks newly created Activity record multiple times quickly
    Then only one "View Activity" popup should be displayed
    When User clicks on Close "X" button
    Then View Activity popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Search before View ----------

  @regression @navigation @p3
  Scenario Outline: Validate Activity search behavior before view
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters "<input>" in search field
    And User waits for search results to load
    Then system should return "<result>"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

    Examples:
      | input              | result           |
      | exact name         | record found     |
      | partial name       | relevant results |
      | uppercase          | record found     |
      | invalid input      | no results       |
      | special characters | safe handling    |
