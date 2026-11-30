# Notes for this feature (app facts, defects, history): docs/feature-notes/MachineView.md
@regression @view
Feature: View Machine Details via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature


  # ---------- Navigation - open the View Machine screen ----------

  @navigation @p1 @sanity
  Scenario: Open View Machine screen by clicking on Machine record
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
    When User clicks on the Machine record
    Then "View Machine" screen should be displayed
    When User clicks back arrow in View Machine screen
    Then no Confirmation Alert should appear
    And Machine should be navigate into "Machines" list


  # ---------- Search - open, filter and close with the X button ----------

  @regression @navigation @p1 @sanity
  Scenario: Search a Machine and close the search field via the X button
    And User has already created a Machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User clicks search close X button
    Then search field should be closed
    And Machine should be navigate into "Machines" list

  @regression @navigation @p2
  Scenario: Clearing the search via X restores the full Machine list
    And User has already created a Machine
    When User clicks on search icon
    And User taps on search input field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User clicks search close X button
    Then search bar should be closed and list should be normal


  # ---------- Field visibility ----------

  @regression @navigation @p1 @sanity @e2e
  Scenario: Verify all fields are visible in View Machine screen
    And User has already created a Machine
    When User opens View Machine screen
    Then "View Machine" screen should be displayed
    And Machine ID should be visible in View Machine screen
    And Machine Name field should be visible
    And Location field should be visible
    And Machine Code field should be visible
    And Machine Brand dropdown should be visible
    And Machine Type dropdown should be visible
    And Machine License Type dropdown should be visible
    And IoT Device Type dropdown should be visible
    And Duplicate button should be visible in View Machine screen
    When User clicks back arrow in View Machine screen
    Then Machine should be navigate into "Machines" list


  # ---------- Read-only ----------

  @regression @devicekeyboard @navigation @p1 @sanity
  Scenario: Verify all fields are non-editable in View Machine screen
    And User has already created a Machine
    When User opens View Machine screen
    Then "View Machine" screen should be displayed
    When User tries to edit Machine Name field
    Then Machine Name field should not be editable
    Then all fields should appear disabled in View Machine screen
    When User clicks back arrow in View Machine screen
    Then Machine should be navigate into "Machines" list

  @regression @navigation @p2
  Scenario: Verify no Save button and Duplicate is available in View Machine screen
    And User has already created a Machine
    When User opens View Machine screen
    Then "View Machine" screen should be displayed
    Then Save button should NOT be visible
    And Duplicate button should be visible in View Machine screen
    When User clicks back arrow in View Machine screen
    Then Machine should be navigate into "Machines" list


  # ---------- Data accuracy ----------

  @regression @navigation @p1
  Scenario: Verify displayed data matches created Machine
    And User has already created a Machine
    When User opens View Machine screen
    Then "View Machine" screen should be displayed
    And all displayed Machine values should match created data
    And Machine ID should start with hash MCA prefix
    When User clicks back arrow in View Machine screen
    Then Machine should be navigate into "Machines" list

  @regression @navigation @p2
  Scenario: Verify View Machine screen shows updated data after an update
    And User has already created a Machine
    When User opens Edit Machine screen
    Then "Edit Machine" screen should be displayed
    When User updates Machine Name
    And User clicks Save button in Edit Machine screen
    Then Machine should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User clicks on the Machine record
    Then "View Machine" screen should be displayed
    And Machine Name should match updated data
    When User clicks back arrow in View Machine screen
    Then Machine should be navigate into "Machines" list


  # ---------- Duplicate ----------

  @regression @navigation @p2
  Scenario: Duplicate button opens the Add New Machine screen prefilled
    And User has already created a Machine
    When User opens View Machine screen
    Then "View Machine" screen should be displayed
    When User clicks Duplicate button
    Then "Add New Machine" screen should be displayed
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid multiple clicks on Machine record should open only one View screen
    And User has already created a Machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User clicks Machine record multiple times quickly
    Then only one View Machine screen should open
    When User clicks back arrow in View Machine screen
    Then Machine should be navigate into "Machines" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify View Machine screen UI elements and layout
    And User has already created a Machine
    When User opens View Machine screen
    Then "View Machine" screen should be displayed
    And all fields should be properly aligned
    And all fields should appear disabled in View Machine screen
    When User clicks back arrow in View Machine screen
    Then Machine should be navigate into "Machines" list
