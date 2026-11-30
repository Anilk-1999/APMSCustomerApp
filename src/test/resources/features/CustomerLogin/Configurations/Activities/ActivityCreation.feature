@regression @create
Feature: Create Activity via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Activities" feature

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Activities list screen
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Maintenance" section is displayed
    When User clicks on "Activities" feature
    Then verify user navigates to "Activities" list screen
    Then Activities list should be displayed
    And Add "+" button should be visible

  # ---------- Open the Add Activity popup ----------

  @navigation @p1 @sanity
  Scenario: Open Add New Activity popup
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    And Activity Name field should be visible
    And Description field should be visible
    And "Is Function Applicable" label with toggle button should be visible
    And Submit button should be visible
    And Close "X" button should be visible in popup header
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  # ---------- Positive ----------

  @regression @positive @p1 @smoke @sanity @e2e
  Scenario: Create Activity with all fields
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters valid Activity Name
    And User enters Description
    And User enables "Is Function Applicable" toggle
    When User clicks Submit button
    Then Activity should be created successfully
    And newly created Activity should be visible in Activities list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @positive @p1 @sanity
  Scenario: Create Activity with mandatory fields only
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters valid Activity Name
    And User leaves Description empty
    And User keeps "Is Function Applicable" toggle as default
    When User clicks Submit button
    Then Activity should be created successfully
    And newly created Activity should be visible in Activities list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @positive @p2
  Scenario: Create Activity with toggle OFF
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters valid Activity Name
    And User disables "Is Function Applicable" toggle
    When User clicks Submit button
    Then Activity should be created successfully
    And newly created Activity should be visible in Activities list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @positive @p2
  Scenario: Create Activity with trimmed Activity Name
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters Activity Name with leading and trailing spaces
    When User clicks Submit button
    Then system should trim spaces and create Activity successfully
    And User should return to Activities list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Create Activity without Activity Name
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User leaves Activity Name empty
    When User clicks Submit button
    Then "This field is required" should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  @regression @negative @p1
  Scenario: Create Activity with only spaces
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters only spaces in Activity Name
    When User clicks Submit button
    Then "This field is required" should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  @regression @negative @p2
  Scenario: Invalid Activity Name input
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters only special characters in Activity Name
    When User clicks Submit button
    Then Activity should be created successfully
    And newly created Activity should be visible in Activities list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid multiple Submit clicks
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters valid Activity Name
    And User clicks Submit button multiple times quickly
    Then Activity should be created successfully
    And newly created Activity should be visible in Activities list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @edge @p3
  Scenario: Rapid toggle switching
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User clicks toggle multiple times quickly
    Then system should maintain correct final toggle state
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  @edge @p3
  Scenario: Large input handling
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters very long Activity Name or Description
    Then system should restrict or validate input length
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  @regression @edge @p2
  Scenario: Close popup without saving
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters Activity details
    And User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  @edge @p3
  Scenario: Reopen popup after close
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    And all fields should be reset
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Add Activity popup UI
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    And all fields should be properly aligned
    And labels should be clearly visible
    And toggle button should be visible and functional
    And Submit button should be enabled only when Activity Name is entered
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  @regression @positive @p2
  Scenario: Verify toggle behavior
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User clicks on "Is Function Applicable" toggle
    Then toggle state should switch between ON and OFF
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  @regression @positive @p2
  Scenario: Verify Close button functionality
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    And Close "X" button should be visible in popup header
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  @negative @p2
  Scenario: Verify validation message UI
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User triggers validation errors
    Then validation messages should be displayed below Activity Name field
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

  # ---------- Field validation ----------

  @regression @negative @p1
  Scenario Outline: Validate Activity Name field
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User clicks Submit button
    Then "<error>" should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen

    Examples:
      | input | error                  |
      |       | This field is required |

  @regression @positive @p3
  Scenario: Validate Description field
    When User clicks on "+ Add" button in Activities list screen
    Then "Add New Activity" popup should be displayed
    When User enters long Description
    Then system should allow optional input without error
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And User should return to Activities list screen
