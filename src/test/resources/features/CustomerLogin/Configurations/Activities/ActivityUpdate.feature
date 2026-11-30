@regression @update
Feature: Update Activity via Swipe Action from Activities List

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Activities" feature

  # ---------- Navigation - search, swipe and Edit ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Activity popup and verify all fields
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Maintenance" section is displayed
    When User clicks on "Activities" feature
    Then verify user navigates to "Activities" list screen
    And User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And User verifies Activity appears in list
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    And Activity ID should be visible and non-editable
    And Activity popup should offer no Status control
    And Activity Name field should be pre-filled and editable
    And Description field should be pre-filled and editable
    And "Is Function Applicable" toggle should be visible and editable
    And Save button should be visible
    And Close "X" button should be visible
    When User clicks Close "X" button
    Then popup should be closed successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Toggle behaviour (Is Function Applicable) ----------

  @regression @navigation @p2
  Scenario: Enable Is Function Applicable toggle
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User turns ON the toggle
    Then toggle state should be ON
    When User clicks Close "X" button
    Then popup should be closed successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @navigation @p2
  Scenario: Disable Is Function Applicable toggle
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User turns OFF the toggle
    Then toggle state should be OFF
    When User clicks Close "X" button
    Then popup should be closed successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @edge @p3
  Scenario: Rapid toggle switching
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User toggles multiple times quickly
    Then final toggle state should be maintained correctly
    When User clicks Close "X" button
    Then popup should be closed successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Positive ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Update Activity with all editable fields
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    And User verifies Activity appears in list
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User updates Activity Name
    And User updates Description
    And User updates toggle state
    And User clicks Save button
    Then Activity should be updated successfully
    And updated Activity should be reflected in Activities list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @positive @p2
  Scenario: Update only Description
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User updates Description
    And User clicks Save button
    Then Activity should be updated successfully
    And updated Activity should be reflected in Activities list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @positive @p2
  Scenario: Update only toggle state
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User changes "Is Function Applicable" toggle
    And User clicks Save button
    Then Activity should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @positive @p3
  Scenario: Update Activity Name with trimmed value
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User enters Activity Name with leading and trailing spaces
    And User clicks Save button
    Then system should trim spaces and update Activity successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Update without Activity Name
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User clears Activity Name field
    And User clicks Save button
    Then "This field is required" should be displayed
    When User clicks Close "X" button
    Then popup should be closed successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @negative @p2
  Scenario: Invalid Activity Name input
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User enters invalid Activity Name
    And User clicks Save button
    Then Activity should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @negative @p2
  Scenario: Duplicate Activity Name
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User enters existing Activity Name
    And User clicks Save button
    Then Activity should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @negative @p3
  Scenario: Save without changes
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User clicks Save button without modification
    Then Activity should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid swipe action
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record multiple times quickly
    Then only one Edit option should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @edge @p3
  Scenario: Rapid Save clicks
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User clicks Save button multiple times quickly
    Then Activity should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @edge @p2
  Scenario: Close popup without saving changes
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User modifies Activity details
    And User clicks Close "X" button
    Then popup should be closed without saving changes
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Edit Activity popup UI
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    And Activity ID should be visible
    And Activity popup should offer no Status control
    And Activity Name and Description should be editable
    And toggle should be visible and functional
    And Save button should be visible
    And Close "X" button should be visible
    When User clicks Close "X" button
    Then popup should be closed successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen

  @regression @positive @p2
  Scenario: Verify Close (X) button functionality
    When User has already created an Activity
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Activity Name
    And User waits for search results to load
    Then system should display matching Activity results
    When User swipes Activity record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Activity" popup should be displayed
    When User clicks on "X" button
    Then popup should be closed successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Activities list screen
