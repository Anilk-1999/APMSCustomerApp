@regression @view
Feature: View Activity Group Details from Activity Groups List

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Activity Groups" feature
    And User has already created an Activity Group

  # ---------- Navigation - open the View Activity Group popup ----------

  @navigation @p1 @sanity
  Scenario: Search and open View Activity Group popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    And Activity Group ID should be visible
    And Activity Group popup should offer no Status control
    And Form Name should be visible
    And Form Description should be visible if available
    And Activity Checklist should be visible with activities list
    And Close "X" button should be visible in Activity Group popup
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Read-only ----------

  @regression @navigation @p1 @sanity
  Scenario: Verify all View Activity Group fields are read-only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    Then Activity Group ID field should be read-only
    And Form Name field should be non-editable
    And Form Description field should be non-editable
    And Activity Checklist should not allow modification
    And delete option should not be available for activities
    And no input cursor should be displayed in any Activity Group field
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @devicekeyboard @negative @p1
  Scenario: Verify Form Name field cannot be edited in View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    When User taps on Form Name field in View popup
    Then keyboard should NOT be displayed for Activity Group
    And Form Name value should remain unchanged
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @devicekeyboard @negative @p1
  Scenario: Verify Form Description field cannot be edited in View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    When User taps on Form Description field in View popup
    Then keyboard should NOT be displayed for Activity Group
    And Form Description value should remain unchanged
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @negative @p2
  Scenario: Verify checklist activities cannot be deleted in View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    Then all selected activities should be listed
    And no delete icon should be displayed on checklist activities
    And no "+" button should be displayed in Activity Checklist
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @navigation @p1 @sanity
  Scenario: Verify no Save or Edit controls in View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    Then Save button should NOT be visible
    And Submit button should NOT be visible in Activity Group popup
    And Edit option should NOT be available
    And "Duplicate" button should be visible in View popup
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Data accuracy ----------

  @regression @navigation @p1 @sanity @e2e
  Scenario: Verify Activity Group data accuracy
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    Then Form Name should match created data
    And Form Description should match saved data
    And Activity Checklist should match selected activities
    And Activity count in popup should match Activity Count badge in list
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Close behaviour ----------

  @regression @navigation @p2
  Scenario: Verify View popup close functionality
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    And Close "X" button should be visible in Activity Group popup
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    And searched Activity Group should remain visible in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify View Activity Group popup UI alignment
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    Then labels should be clearly visible
    And Activity Group values should be readable
    And Close "X" button should be correctly positioned in Activity Group popup
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Verify checklist UI display in View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks on the Activity Group record
    Then "View Activity Group" popup should be displayed
    Then all selected activities should be listed
    And each checklist activity should show its activity name
    And no edit or delete controls should be visible
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Verify rapid click on Activity Group record opens only one popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User clicks Activity Group multiple times quickly
    Then only one View popup should open
    When User clicks Close "X" button in Activity Group popup
    Then View Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Search before View ----------

  @regression @navigation @p3
  Scenario Outline: Validate Activity Group search behavior before view
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters "<input>" in search field
    And User waits for search results to load
    Then system should return "<result>"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

    Examples:
      | input              | result           |
      | exact name         | record found     |
      | partial name       | relevant results |
      | uppercase          | record found     |
      | invalid input      | no results       |
      | special characters | safe handling    |
