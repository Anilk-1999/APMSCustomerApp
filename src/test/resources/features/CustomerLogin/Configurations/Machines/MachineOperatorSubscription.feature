# Notes for this feature (app facts, defects, history): docs/feature-notes/MachineOperatorSubscription.md
@regression @subscription
Feature: Machine Operator Subscription via Action Menus

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature


  # ---------- Navigation - search, long press and Action Menus ----------

  @navigation @p1 @sanity
  Scenario: Search Machine and long press to open Action Menus bottom sheet
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Machine" section is displayed
    When User clicks on "Machines" feature
    Then verify user navigates to "Machines" list screen
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    And User verifies Machine appears in list
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    And Operator Subscription option should be visible in Action Menus
    When User dismisses Action Menus bottom sheet
    And User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @navigation @p1 @sanity
  Scenario: Open Operator Subscription popup and verify UI elements
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    And "+" add operator button should be visible
    And Submit button should be visible in Operator Subscription popup
    And Close "X" button should be visible in Operator Subscription popup
    When User clicks Close "X" button in Operator Subscription popup
    Then Operator Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Positive - add operators ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Add single operator subscription
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks "+" button in Operator Subscription popup
    Then "Select Operators" bottom sheet should be displayed
    When User selects one operator from bottom sheet
    And User clicks Submit button in Select Operators bottom sheet
    Then selected operator should be added to Operator Subscription list
    And each operator in list should have a delete icon
    When User clicks Submit button in Operator Subscription popup
    Then Operator Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Add multiple operator subscriptions
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks "+" button in Operator Subscription popup
    Then "Select Operators" bottom sheet should be displayed
    When User selects multiple operators from bottom sheet
    And User clicks Submit button in Select Operators bottom sheet
    Then selected operators should be added to Operator Subscription list
    And all selected operators should be displayed correctly
    When User clicks Submit button in Operator Subscription popup
    Then Operator Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify Operator Subscription list persists after save
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    And previously subscribed operators should be displayed in Operator Subscription list
    When User clicks Close "X" button in Operator Subscription popup
    Then Operator Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Positive - delete operators ----------

  @regression @positive @p1 @sanity
  Scenario: Delete single operator from Operator Subscription
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks delete icon on one operator in list
    Then that operator should be removed from Operator Subscription list
    And remaining operators should still be displayed
    When User clicks Submit button in Operator Subscription popup
    Then Operator Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Delete multiple operators from Operator Subscription
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User deletes multiple operators from Operator Subscription list
    Then all deleted operators should be removed from list
    When User clicks Submit button in Operator Subscription popup
    Then Operator Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  @regression @positive @p2
  Scenario: Delete operator and re-add in same session
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks delete icon on one operator in list
    Then that operator should be removed from Operator Subscription list
    When User clicks "+" button in Operator Subscription popup
    And User selects that operator from bottom sheet
    And User clicks Submit button in Select Operators bottom sheet
    Then operator should be re-added to Operator Subscription list
    When User clicks Submit button in Operator Subscription popup
    Then Operator Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify Operator Subscription list updated after deletion save
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks delete icon on one operator in list
    And User clicks Submit button in Operator Subscription popup
    Then Operator Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    And deleted operator should not be displayed in Operator Subscription list
    When User clicks Close "X" button in Operator Subscription popup
    Then Operator Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  @regression @emptysubmitblocked @positive @p2
  Scenario: Delete all operators from Operator Subscription and submit
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User deletes all operators from Operator Subscription list
    Then Operator Subscription list should be empty
    When User clicks Submit button in Operator Subscription popup
    Then Operator Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  # ---------- Negative ----------

  @regression @negative @p2
  Scenario: Submit Select Operators bottom sheet without selecting any operator
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks "+" button in Operator Subscription popup
    Then "Select Operators" bottom sheet should be displayed
    When User clicks Submit button in Select Operators bottom sheet without selecting
    Then bottom sheet should close with no operators added
    When User clicks Close "X" button in Operator Subscription popup
    Then Operator Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @negative @p2
  Scenario: Close Operator Subscription popup without saving discards changes
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks Close "X" button in Operator Subscription popup
    Then Operator Subscription popup should be closed without saving
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid "+" button clicks in Operator Subscription popup opens only one bottom sheet
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks "+" button in Operator Subscription popup multiple times quickly
    Then only one "Select Operators" bottom sheet should be displayed
    When User clicks Submit button in Select Operators bottom sheet without selecting
    When User clicks Close "X" button in Operator Subscription popup
    Then Operator Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @edge @p2
  Scenario: Rapid Submit clicks in Operator Subscription popup should prevent duplicate save
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks Submit button in Operator Subscription popup multiple times quickly
    Then system should prevent duplicate Operator Subscription save
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Operator Subscription popup UI elements
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    And all Operator Subscription popup elements should be aligned properly
    When User clicks Close "X" button in Operator Subscription popup
    Then Operator Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify Select Operators bottom sheet UI elements
    And User has already created a Machine with operator subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Operator Subscription option
    Then Operator Subscription popup should be displayed
    When User clicks "+" button in Operator Subscription popup
    Then "Select Operators" bottom sheet should be displayed
    And operators list should be displayed in bottom sheet
    And multi-selection should be enabled in Select Operators bottom sheet
    And Submit button should be visible in Select Operators bottom sheet
    When User clicks Submit button in Select Operators bottom sheet
    When User clicks Close "X" button in Operator Subscription popup
    Then Operator Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list
