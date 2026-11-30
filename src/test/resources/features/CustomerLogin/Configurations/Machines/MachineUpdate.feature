# Notes for this feature (app facts, defects, history): docs/feature-notes/MachineUpdate.md
@regression @update
Feature: Update Machine via Swipe Action

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature


  # ---------- Navigation - search, swipe and Edit ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Machine screen and verify all fields
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Machine" section is displayed
    When User clicks on "Machines" feature
    Then verify user navigates to "Machines" list screen
    And User has already created a Machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    And User verifies Machine appears in list
    When User swipes Machine record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Machine" screen should be displayed
    And Machine ID should be visible and non-editable in Edit Machine screen
    And Machine Name field should be pre-filled and editable
    And Location field should be pre-filled and editable
    And Machine Code field should be editable
    And Machine Brand should be pre-filled and editable
    And Machine Type should be pre-filled and editable
    And Machine License Type should be pre-filled and editable
    And IoT Device Type should be pre-filled and editable
    And Save button should be visible in Edit Machine screen
    When User clicks back arrow in Edit Machine screen
    Then Machine should be navigate into "Machines" list


  # ---------- Positive ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Update Machine Name
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates Machine Name
    And User clicks Save button in Edit Machine screen
    Then Machine should be updated successfully
    And updated Machine should be reflected in list
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Update Location
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates Location
    And User clicks Save button in Edit Machine screen
    Then Machine should be updated successfully
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Update Machine Code
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates Machine Code
    And User clicks Save button in Edit Machine screen
    Then Machine should be updated successfully
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Update Machine Brand
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates Machine Brand
    Then Machine Brand should be selected
    When User clicks Save button in Edit Machine screen
    Then Machine should be updated successfully
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Update Machine Type
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates Machine Type
    Then Machine Type should be selected
    When User clicks Save button in Edit Machine screen
    Then Machine should be updated successfully
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Update Machine License Type
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates License Type to "Monitor"
    Then "Monitor" license type should be selected
    When User clicks Save button in Edit Machine screen
    Then Machine should be updated successfully
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Update IoT Device Type
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates IoT Device Type
    Then IoT Device Type should be selected
    When User clicks Save button in Edit Machine screen
    Then Machine should be updated successfully
    And Machine should be navigate into "Machines" list

  @regression @positive @p1 @sanity
  Scenario: Update multiple fields together
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates Machine Name
    And User updates Location
    And User updates Machine Code
    And User clicks Save button in Edit Machine screen
    Then Machine should be updated successfully
    And updated Machine should be reflected in list
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Save Edit Machine without making any changes
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User clicks Save button in Edit Machine screen without making changes
    Then Machine should be updated successfully
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Update Machine Name with leading and trailing spaces
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User enters Machine Name with leading and trailing spaces
    And User clicks Save button in Edit Machine screen
    Then system should trim spaces and update Machine successfully
    And Machine should be navigate into "Machines" list


  # ---------- Negative - mandatory fields ----------

  @regression @negative @p1
  Scenario: Update with empty Machine Name shows required error
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User clears Machine Name field
    And User clicks Save button in Edit Machine screen
    Then Machine Name required error should be displayed
    And Machine should remain on Edit Machine screen
    When User clicks back arrow in Edit Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Close Edit Machine screen with unsaved changes shows Confirmation Alert
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates Machine Name
    And User clicks back arrow in Edit Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @edge @p2
  Scenario: Rapid Save clicks should prevent duplicate Machine update
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates Machine Name
    And User clicks Save button multiple times quickly in Edit Machine screen
    Then system should prevent duplicate Machine update
    And Machine should be navigate into "Machines" list

  @edge @p3
  Scenario: Rapid swipe right-to-left on Machine record
    And User has already created a Machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User swipes Machine record from right to left multiple times quickly
    Then only one Edit option should be visible in Machine list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Edit Machine screen UI elements and editability
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    And all fields should be properly aligned
    And editable Machine fields should be enabled
    And Save button should be visible in Edit Machine screen
    When User clicks back arrow in Edit Machine screen
    Then Machine should be navigate into "Machines" list
