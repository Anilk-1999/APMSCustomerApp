@regression @create
Feature: Create Activity Group via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Activity Groups" feature

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Activity Groups list screen
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Maintenance" section is displayed
    When User clicks on "Activity Groups" feature
    Then verify user navigates to "Activity Groups" list screen
    Then Activity Groups list should be displayed
    And Add "+" button should be visible in Activity Groups list

  # ---------- Open the Add Activity Group popup ----------

  @navigation @p1 @sanity
  Scenario: Open Add Activity Group popup
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    And Form Name field should be visible in popup
    And Form Description field should be visible in popup
    And Activity Checklist section with "+" button should be visible
    And Submit button should be visible in Activity Group popup
    And Close "X" button should be visible in Activity Group popup
    When User clicks Close "X" button in Activity Group popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @navigation @p1 @sanity
  Scenario: Open Select Activities bottom sheet and verify its fields
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    And search field should be visible in Activities bottom sheet
    And "Select All" button should be visible in Activities bottom sheet
    And activity tiles should be listed in Activities bottom sheet
    And Submit button should be visible in Activities bottom sheet
    When User clicks Submit button in Activities bottom sheet without selecting
    Then bottom sheet should stay open with no activities added
    When User dismisses the Activities bottom sheet
    Then bottom sheet should close with no activities added
    When User clicks Close "X" button in Activity Group popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  # ---------- Positive ----------

  @regression @positive @p1 @smoke @sanity @e2e
  Scenario: Create Activity Group with all fields
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User enters Form Description for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects multiple activities from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then selected activities should be added to Activity Checklist
    And each activity in checklist should have a delete icon
    When User clicks Submit button in Activity Group popup
    Then Activity Group should be created successfully
    And newly created Activity Group should be visible in Activity Groups list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p1
  Scenario: Create Activity Group with mandatory fields only
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User leaves Form Description empty
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then selected activity should be added to Activity Checklist
    When User clicks Submit button in Activity Group popup
    Then Activity Group should be created successfully
    And newly created Activity Group should be visible in Activity Groups list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Select all activities and verify the 40-activity limit
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User clicks "Select All" button in Activities bottom sheet
    Then all activities in bottom sheet should be selected
    When User clicks Submit button in Activities bottom sheet
    Then selected activities should be added to Activity Checklist
    When User clicks Submit button in Activity Group popup
    Then system should enforce the maximum of 40 activities per Activity Group
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Create Activity Group with activity picked through bottom sheet search
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User searches an existing activity in Activities bottom sheet
    Then bottom sheet should display only matching activities
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then selected activity should be added to Activity Checklist
    When User clicks Submit button in Activity Group popup
    Then Activity Group should be created successfully
    And newly created Activity Group should be visible in Activity Groups list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Create Activity Group with add, delete and re-add flow
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects multiple activities from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then selected activities should be added to Activity Checklist
    When User clicks delete icon on one activity in checklist
    Then that activity should be removed from checklist
    And remaining activities should still be displayed in checklist
    When User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects additional activities from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then new activities should be appended to checklist
    When User clicks Submit button in Activity Group popup
    Then Activity Group should be created successfully
    And newly created Activity Group should be visible in Activity Groups list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Create Activity Group with trimmed Form Name
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters Form Name with leading and trailing spaces for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then selected activity should be added to Activity Checklist
    When User clicks Submit button in Activity Group popup
    Then system should trim spaces and create Activity Group successfully
    And newly created Activity Group should be visible in Activity Groups list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Create Activity Group with duplicate Form Name
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters existing Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then selected activity should be added to Activity Checklist
    When User clicks Submit button in Activity Group popup
    Then Activity Group should be created successfully
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Create Activity Group with special characters in Form Name
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters only special characters in Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then selected activity should be added to Activity Checklist
    When User clicks Submit button in Activity Group popup
    Then Activity Group should be created successfully
    And newly created Activity Group should be visible in Activity Groups list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Create Activity Group without Form Name
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User leaves Form Name empty
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    And User clicks Submit button in Activity Group popup
    Then "This field is required" error should be displayed for Form Name
    And Activity Group popup should still be displayed
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @regression @negative @p2
  Scenario: Create Activity Group with only spaces in Form Name
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters only spaces in Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    And User clicks Submit button in Activity Group popup
    Then "This field is required" error should be displayed for Form Name
    And Activity Group popup should still be displayed
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @regression @negative @p1
  Scenario: Create Activity Group without selecting any activities
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User clicks Submit button in Activity Group popup
    Then "Invalid - Please add activity." toast should be displayed
    And Activity Group popup should still be displayed
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @regression @negative @p2
  Scenario: Submit bottom sheet without selecting any activity
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User clicks Submit button in Activities bottom sheet without selecting
    Then bottom sheet should stay open with no activities added
    When User dismisses the Activities bottom sheet
    Then bottom sheet should close with no activities added
    And checklist should be empty
    When User clicks Submit button in Activity Group popup
    Then "Invalid - Please add activity." toast should be displayed
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @regression @negative @p2
  Scenario: Delete all activities from checklist then submit
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects multiple activities from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then selected activities should be added to Activity Checklist
    When User deletes all activities from checklist
    Then checklist should be empty
    When User clicks Submit button in Activity Group popup
    Then "Invalid - Please add activity." toast should be displayed
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid multiple Submit clicks
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    And User clicks Submit button in Activity Group popup multiple times quickly
    Then Activity Group should be created successfully
    And exactly one Activity Group should exist with that Form Name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @edge @p3
  Scenario: Rapid "+" button clicks in Activity Checklist
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User clicks "+" button in Activity Checklist multiple times quickly
    Then only one "Select Activities" bottom sheet should be displayed
    When User clicks Submit button in Activities bottom sheet without selecting
    Then bottom sheet should stay open with no activities added
    When User dismisses the Activities bottom sheet
    Then bottom sheet should close with no activities added
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @edge @p3
  Scenario: Large input handling
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters very long Form Name and Form Description
    Then system should restrict or validate input length for Activity Group
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @regression @edge @p2
  Scenario: Close popup without saving
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User enters Form Description for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    And User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And entered Activity Group should NOT be present in the list
    And User should return to Activity Groups list screen

  @edge @p3
  Scenario: Reopen popup after close
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User clicks Close "X" button in Activity Group popup
    Then popup should be closed without saving Activity Group data
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    And all Activity Group fields should be reset
    And checklist should be empty
    When User clicks Close "X" button in Activity Group popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Add Activity Group popup UI
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    And all fields should be properly aligned
    And labels should be clearly visible
    And Submit button should be visible in Activity Group popup
    When User clicks Close "X" button in Activity Group popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Verify Activity Checklist item UI
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects multiple activities from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then selected activities should be added to Activity Checklist
    And each activity in checklist should have a delete icon
    And each activity in checklist should show its activity name
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Verify Activity Groups list screen UI
    Then Activity Groups list should be displayed
    And each Activity Group record should show Activity Group ID
    And each Activity Group record should show Form Name
    And each Activity Group record should show Activity Count badge
    And each Activity Group record should show Status

  @regression @positive @p2
  Scenario: Verify Close "X" button functionality
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    And Close "X" button should be visible in Activity Group popup
    When User enters valid Form Name for Activity Group
    And User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

  # ---------- Field validation ----------

  @regression @negative @p1
  Scenario Outline: Validate Form Name field
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters "<input>" in Form Name field
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    And User clicks Submit button in Activity Group popup
    Then "<error>" error should be displayed for Form Name
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving Activity Group data
    And User should return to Activity Groups list screen

    Examples:
      | input | error                  |
      |       | This field is required |

  @regression @positive @p3
  Scenario: Validate Form Description field accepts long optional input
    When User clicks on "+ Add" button in Activity Groups list screen
    Then "Add Activity Group" popup should be displayed
    When User enters valid Form Name for Activity Group
    And User enters long Form Description
    Then system should allow optional Form Description without error
    When User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects one activity from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    And User clicks Submit button in Activity Group popup
    Then Activity Group should be created successfully
    And User should return to Activity Groups list screen
