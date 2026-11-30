@regression @update
Feature: Update Activity Group via Swipe Action with Checklist and Status Management

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Activity Groups" feature
    And User has already created an Activity Group

  # ---------- Navigation - search, swipe and Edit ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Activity Group popup and verify all fields
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Maintenance" section is displayed
    When User clicks on "Activity Groups" feature
    Then verify user navigates to "Activity Groups" list screen
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    And Activity Group ID should be visible and non-editable
    And Activity Group popup should offer no Status control
    And Form Name field should be pre-filled and editable
    And Form Description field should be pre-filled and editable
    And Activity Checklist should display previously selected activities
    And each activity in checklist should have a delete icon
    And Activity Checklist section with "+" button should be visible
    And Save button should be visible
    And Close "X" button should be visible in Activity Group popup
    When User clicks Close "X" button in Activity Group popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Positive - field updates ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Update Activity Group with all editable fields
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User updates Form Name with valid value
    And User updates Form Description
    And User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects additional activities from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then new activities should be appended to checklist
    When User clicks Save button
    Then Activity Group should be updated successfully
    And updated Activity Group should be reflected in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Update only Form Name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User updates Form Name with valid value
    And User clicks Save button
    Then Activity Group should be updated successfully
    And updated Activity Group should be reflected in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Update only Form Description
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User updates Form Description
    And User clicks Save button
    Then Activity Group should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Update Form Name with trimmed value
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User enters Form Name with leading and trailing spaces for Activity Group
    And User clicks Save button
    Then system should trim spaces and update successfully
    And updated Activity Group should be reflected in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Update Activity Group to a duplicate Form Name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User enters existing Form Name for Activity Group
    And User clicks Save button
    Then Activity Group should be updated successfully
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Update Form Name with special characters
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User enters only special characters in Form Name for Activity Group
    And User clicks Save button
    Then Activity Group should be updated successfully
    And updated Activity Group should be reflected in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Positive - checklist management ----------

  @regression @positive @p2
  Scenario: Add activities to an existing Activity Group
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    And Activity Checklist should display previously selected activities
    When User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects additional activities from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then new activities should be appended to checklist
    When User clicks Save button
    Then Activity Group should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Add activities through bottom sheet search in Edit popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User searches an existing activity in Activities bottom sheet
    Then bottom sheet should display only matching activities
    When User selects additional activities from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then new activities should be appended to checklist
    When User clicks Save button
    Then Activity Group should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @negative @p2
  Scenario: Open bottom sheet in Edit popup and submit without selecting
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User clicks Submit button in Activities bottom sheet without selecting
    Then bottom sheet should stay open with no activities added
    When User dismisses the Activities bottom sheet
    Then bottom sheet should close with no activities added
    And checklist should remain unchanged
    When User clicks Close "X" button in Activity Group popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Delete a single activity from checklist
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    And Activity Checklist should display previously selected activities
    When User clicks delete icon on one activity in checklist
    Then that activity should be removed from checklist
    And remaining activities should still be displayed in checklist
    When User clicks Save button
    Then Activity Group should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Delete and re-add activities in Edit popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User clicks delete icon on one activity in checklist
    Then that activity should be removed from checklist
    When User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User selects additional activities from bottom sheet
    And User clicks Submit button in Activities bottom sheet
    Then new activities should be appended to checklist
    When User clicks Save button
    Then Activity Group should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @negative @p2
  Scenario: Delete all activities from checklist then save
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User deletes all activities from checklist
    Then checklist should be empty
    When User clicks Save button
    Then "Invalid - Please add activity." toast should be displayed
    And "Edit Activity Group" popup should be displayed
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Update without Form Name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User clears Form Name
    And User clicks Save button
    Then "This field is required" error should be displayed for Form Name
    And "Edit Activity Group" popup should be displayed
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @negative @p2
  Scenario: Update Form Name with only spaces
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User enters only spaces in Form Name for Activity Group
    And User clicks Save button
    Then "This field is required" error should be displayed for Form Name
    And "Edit Activity Group" popup should be displayed
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @negative @p3
  Scenario: Save without making any changes
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User clicks Save button
    Then Activity Group should be updated successfully
    And Activity Group data should remain unchanged
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid Save clicks
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User updates Form Name with valid value
    And User clicks Save button multiple times quickly
    Then Activity Group should be updated successfully
    And exactly one Activity Group should exist with that Form Name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @edge @p3
  Scenario: Rapid delete clicks in Activity Checklist
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User clicks delete icon multiple times quickly in Activity Checklist
    Then only one activity should be removed per click
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @edge @p3
  Scenario: Rapid "+" clicks in Activity Checklist
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User clicks "+" button in Activity Checklist multiple times quickly
    Then only one "Select Activities" bottom sheet should be displayed
    When User clicks Submit button in Activities bottom sheet without selecting
    Then bottom sheet should stay open with no activities added
    When User dismisses the Activities bottom sheet
    Then bottom sheet should close with no activities added
    When User clicks Close "X" button in Activity Group popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @edge @p3
  Scenario: Large checklist handling in Edit popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    When User clicks "Select All" button in Activities bottom sheet
    Then all activities in bottom sheet should be selected
    When User clicks Submit button in Activities bottom sheet
    Then selected activities should be added to Activity Checklist
    When User scrolls the Activity Checklist in Edit popup
    Then user should be able to scroll list properly
    When User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- Close behaviour ----------

  @regression @edge @p2
  Scenario: Close Edit popup without saving changes
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User updates Form Name with valid value
    And User clicks Close "X" button in Activity Group popup
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Edit Activity Group popup should be closed
    And changes should not be saved
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Edit Activity Group popup UI
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    Then Form Name field should be visible in popup
    And Form Description field should be visible in popup
    And labels should be clearly visible
    And Save button should be visible
    And Close "X" button should be correctly positioned in Activity Group popup
    When User clicks Close "X" button in Activity Group popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen

  @regression @positive @p2
  Scenario: Verify Select Activities bottom sheet UI in Edit popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Group Name
    And User waits for search results to load
    Then system should display matching Activity Groups
    And User verifies Activity Group appears in list
    When User swipes Activity Group record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity Group" popup should be displayed
    When User clicks on "+" button in Activity Checklist
    Then "Select Activities" bottom sheet should be displayed
    And search field should be visible in Activities bottom sheet
    And "Select All" button should be visible in Activities bottom sheet
    And activity tiles should be listed in Activities bottom sheet
    And already selected activities should be pre-checked in bottom sheet
    And Submit button should be visible in Activities bottom sheet
    When User clicks Submit button in Activities bottom sheet without selecting
    Then bottom sheet should stay open with no activities added
    When User dismisses the Activities bottom sheet
    Then bottom sheet should close with no activities added
    When User clicks Close "X" button in Activity Group popup
    Then Edit Activity Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activity Groups list screen
