# Notes for this feature (app facts, defects, history): docs/feature-notes/MachineReasonSubscription.md
@regression @subscription
Feature: Machine Reason Subscription via Action Menus

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature


  # ---------- Navigation - search, long press and Action Menus ----------

  @navigation @p1 @sanity
  Scenario: Search Machine and long press to show Reason Subscription option
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Machine" section is displayed
    When User clicks on "Machines" feature
    Then verify user navigates to "Machines" list screen
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    And User verifies Machine appears in list
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    And Reason Subscription option should be visible in Action Menus
    When User dismisses Action Menus bottom sheet
    And User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @navigation @p1 @sanity
  Scenario: Open Add Reason screen and verify UI elements
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    And "+" add reason button should be visible
    And Submit button should be visible in Add Reason screen
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Positive - add reasons ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Add single reason subscription
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks "+" button in Add Reason screen
    Then "Select Reason" bottom sheet should be displayed
    When User selects one reason from bottom sheet
    And User clicks Submit button in Select Reason bottom sheet
    Then selected reason should be added to the list
    And each reason in list should have a delete icon
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Add multiple reason subscriptions
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks "+" button in Add Reason screen
    Then "Select Reason" bottom sheet should be displayed
    When User selects multiple reasons from bottom sheet
    And User clicks Submit button in Select Reason bottom sheet
    Then selected reasons should be added to the list
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  @regression @positive @p2
  Scenario: Verify Reason Subscription list persists after save
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    And previously subscribed reasons should be displayed in the list
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list



  # ---------- Positive - delete reasons ----------

  @regression @positive @p1 @sanity
  Scenario: Delete single reason from subscription
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks delete icon on one reason in list
    Then that reason should be removed from the list
    And remaining reasons should still be displayed
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Delete all reasons from subscription and submit
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User deletes all reasons from the list
    Then Reason Subscription list should be empty
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  @regression @positive @p2
  Scenario: Delete multiple reasons from subscription
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User deletes multiple reasons from the list
    Then all deleted reasons should be removed from list
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify Reason Subscription list updated after deletion save
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks delete icon on one reason in list
    And User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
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
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    And deleted reason should not be displayed in the list
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Edit Reason Timeout (toggles, scrap timer and inline duration) ----------

  @regression @positive @p1
  Scenario: Open Edit Reason Timeout popup and verify all controls
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    And Enable Maintenance toggle should be visible in Edit Reason Timeout popup
    And Enable Authorization Feature toggle should be visible in Edit Reason Timeout popup
    And Image Require for Stop Reason toggle should be visible in Edit Reason Timeout popup
    And Scrap Entry Required toggle should be visible in Edit Reason Timeout popup
    And Timeout toggle should be visible in Edit Reason Timeout popup
    When User toggles Scrap Entry Required in Edit Reason Timeout popup
    Then Scrap Entry Timer field should be visible in Edit Reason Timeout popup
    When User closes the Edit Reason Timeout popup
    And User confirms exit on the Edit Reason Timeout alert
    Then Edit Reason Timeout popup should be closed
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Toggle Enable Maintenance in Edit Reason Timeout popup
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    When User toggles Enable Maintenance in Edit Reason Timeout popup
    Then Edit Reason Timeout popup should remain displayed
    When User closes the Edit Reason Timeout popup
    And User confirms exit on the Edit Reason Timeout alert
    Then Edit Reason Timeout popup should be closed
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Toggle Image Require for Stop Reason in Edit Reason Timeout popup
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    When User toggles Image Require for Stop Reason in Edit Reason Timeout popup
    Then Edit Reason Timeout popup should remain displayed
    When User toggles Scrap Entry Required in Edit Reason Timeout popup
    Then Edit Reason Timeout popup should remain displayed
    When User closes the Edit Reason Timeout popup
    And User confirms exit on the Edit Reason Timeout alert
    Then Edit Reason Timeout popup should be closed
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Set Reason Timeout duration and save
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    When User sets Reason Timeout to 0 hour 2 minute 0 second
    And User saves the Edit Reason Timeout popup
    Then Edit Reason Timeout popup should be closed
    And updated reason timeout should be reflected on the Add Reason screen
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Cancel Edit Reason Timeout via Close discards the popup
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    When User toggles Enable Authorization Feature in Edit Reason Timeout popup
    Then Edit Reason Timeout popup should remain displayed
    When User closes the Edit Reason Timeout popup
    And User confirms exit on the Edit Reason Timeout alert
    Then Edit Reason Timeout popup should be closed
    And Add Reason screen should be displayed
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Toggle Enable Maintenance and save the Edit Reason Timeout popup
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    When User toggles Enable Maintenance in Edit Reason Timeout popup
    Then Edit Reason Timeout popup should remain displayed
    When User saves the Edit Reason Timeout popup
    Then Edit Reason Timeout popup should be closed
    And Add Reason screen should be displayed
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Toggle Enable Authorization Feature and save the Edit Reason Timeout popup
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    When User toggles Enable Authorization Feature in Edit Reason Timeout popup
    Then Edit Reason Timeout popup should remain displayed
    When User saves the Edit Reason Timeout popup
    Then Edit Reason Timeout popup should be closed
    And Add Reason screen should be displayed
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Toggle Image Require for Stop Reason and save the Edit Reason Timeout popup
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    When User toggles Image Require for Stop Reason in Edit Reason Timeout popup
    Then Edit Reason Timeout popup should remain displayed
    When User saves the Edit Reason Timeout popup
    Then Edit Reason Timeout popup should be closed
    And Add Reason screen should be displayed
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Enable and disable Scrap Entry Required toggles the Scrap Entry Timer field
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    When User toggles Scrap Entry Required in Edit Reason Timeout popup
    Then Scrap Entry Timer field should be visible in Edit Reason Timeout popup
    When User toggles Scrap Entry Required in Edit Reason Timeout popup
    Then Scrap Entry Timer field should be hidden in Edit Reason Timeout popup
    When User closes the Edit Reason Timeout popup
    And User confirms exit on the Edit Reason Timeout alert
    Then Edit Reason Timeout popup should be closed
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Disable and re-enable Timeout toggles the duration picker
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User taps a subscribed reason record
    Then Edit Reason Timeout popup should be displayed
    And Reason Timeout duration picker should be visible
    When User toggles Timeout in Edit Reason Timeout popup
    Then Reason Timeout duration picker should be hidden
    When User toggles Timeout in Edit Reason Timeout popup
    Then Reason Timeout duration picker should be visible
    When User closes the Edit Reason Timeout popup
    And User confirms exit on the Edit Reason Timeout alert
    Then Edit Reason Timeout popup should be closed
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list



  # ---------- Negative ----------

  @regression @negative @p2
  Scenario: Submit Select Reason bottom sheet without selecting any
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks "+" button in Add Reason screen
    Then "Select Reason" bottom sheet should be displayed
    When User clicks Submit button in Select Reason bottom sheet without selecting
    Then bottom sheet should close with no reasons added
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @negative @p2
  Scenario: Exit Add Reason screen via Back without saving
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid "+" button clicks opens only one Select Reason bottom sheet
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks "+" button in Add Reason screen multiple times quickly
    Then only one "Select Reason" bottom sheet should be displayed
    When User clicks Submit button in Select Reason bottom sheet without selecting
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @edge @p2
  Scenario: Rapid Submit clicks should prevent duplicate Reason Subscription save
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks Submit button in Add Reason screen multiple times quickly
    Then system should prevent duplicate Reason Subscription save
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Add Reason screen UI elements
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    And all Add Reason screen elements should be aligned properly
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify Select Reason bottom sheet UI elements
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks "+" button in Add Reason screen
    Then "Select Reason" bottom sheet should be displayed
    And reasons list should be displayed in bottom sheet
    And multi-selection should be enabled in Select Reason bottom sheet
    And Submit button should be visible in Select Reason bottom sheet
    When User clicks Submit button in Select Reason bottom sheet
    When User clicks Back from Add Reason screen
    And User confirms exit on the Reason confirmation alert
    Then Add Reason screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  @regression @positive @p2
  Scenario: Select all reasons in bottom sheet and subscribe
    And User has already created a Machine with reason subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Reason Subscription option
    Then Add Reason screen should be displayed
    When User clicks "+" button in Add Reason screen
    Then "Select Reason" bottom sheet should be displayed
    When User selects all reasons from bottom sheet
    And User clicks Submit button in Select Reason bottom sheet
    Then selected reasons should be added to the list
    When User clicks Submit button in Add Reason screen
    Then Reason Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  
