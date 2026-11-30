# Notes for this feature (app facts, defects, history): docs/feature-notes/MachineProductSetupTypeSubscription.md
@regression @subscription
Feature: Machine Product Setup Type Subscription via Action Menus

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature


  # ---------- Navigation - search, long press and Action Menus ----------

  @navigation @p1 @sanity
  Scenario: Search Machine and long press to show Product Setup Type Subscription option
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Machine" section is displayed
    When User clicks on "Machines" feature
    Then verify user navigates to "Machines" list screen
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    And User verifies Machine appears in list
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    And Product Setup Type Subscription option should be visible in Action Menus
    When User dismisses Action Menus bottom sheet
    And User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @navigation @p1 @sanity
  Scenario: Open Add Product Setup Type screen and verify UI elements
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    And "+" add product setup type button should be visible
    And Submit button should be visible in Add Product Setup Type screen
    When User clicks Back from Add Product Setup Type screen
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Positive - add product setup types ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Add single product setup type subscription
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks "+" button in Add Product Setup Type screen
    Then "Select Product Setup Type" bottom sheet should be displayed
    When User selects one product setup type from bottom sheet
    And User clicks Submit button in Select Product Setup Type bottom sheet
    Then selected product setup type should be added to the list
    And each product setup type in list should have a delete icon
    When User clicks Submit button in Add Product Setup Type screen
    Then Product Setup Type Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Add multiple product setup type subscriptions
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks "+" button in Add Product Setup Type screen
    Then "Select Product Setup Type" bottom sheet should be displayed
    When User selects multiple product setup types from bottom sheet
    And User clicks Submit button in Select Product Setup Type bottom sheet
    Then selected product setup types should be added to the list
    When User clicks Submit button in Add Product Setup Type screen
    Then Product Setup Type Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  @regression @positive @p2
  Scenario: Verify Product Setup Type Subscription list persists after save
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    And previously subscribed product setup types should be displayed in the list
    When User clicks Back from Add Product Setup Type screen
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Edit Product Setup Timer ----------

  @regression @positive @p1 @sanity
  Scenario: Open Edit Product Setup Timer popup from a subscribed record
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User taps a subscribed product setup type record
    Then Edit Product Setup Timer popup should be displayed
    And Machine Output Timer field should be visible in Edit Product Setup Timer popup
    And Product Setup Timer field should be visible in Edit Product Setup Timer popup
    When User closes the Edit Product Setup Timer popup
    Then Edit Product Setup Timer popup should be closed
    When User clicks Back from Add Product Setup Type screen
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Open Select Duration picker from Machine Output Timer field
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User taps a subscribed product setup type record
    Then Edit Product Setup Timer popup should be displayed
    When User taps Machine Output Timer field
    Then Select Duration popup should be displayed
    When User saves the Select Duration popup
    Then Select Duration popup should be closed
    And Edit Product Setup Timer popup should be displayed
    When User closes the Edit Product Setup Timer popup
    And User confirms exit on the Edit Product Setup Timer alert
    Then Edit Product Setup Timer popup should be closed
    When User clicks Back from Add Product Setup Type screen
    And User confirms exit on the Product Setup Type confirmation alert
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Open Select Duration picker from Product Setup Timer field
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User taps a subscribed product setup type record
    Then Edit Product Setup Timer popup should be displayed
    When User taps Product Setup Timer field
    Then Select Duration popup should be displayed
    When User saves the Select Duration popup
    Then Select Duration popup should be closed
    And Edit Product Setup Timer popup should be displayed
    When User closes the Edit Product Setup Timer popup
    And User confirms exit on the Edit Product Setup Timer alert
    Then Edit Product Setup Timer popup should be closed
    When User clicks Back from Add Product Setup Type screen
    And User confirms exit on the Product Setup Type confirmation alert
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Edit both timers on a subscribed product setup type and save
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User taps a subscribed product setup type record
    Then Edit Product Setup Timer popup should be displayed
    When User sets Machine Output Timer to 0 hour 2 minute 0 second
    And User sets Product Setup Timer to 0 hour 1 minute 0 second
    And User saves the Edit Product Setup Timer popup
    Then Edit Product Setup Timer popup should be closed
    And updated timers should be reflected on the Add Product Setup Type screen
    When User clicks Submit button in Add Product Setup Type screen
    Then Product Setup Type Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Cancel timer edit via Close discards the Edit Product Setup Timer popup
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User taps a subscribed product setup type record
    Then Edit Product Setup Timer popup should be displayed
    When User taps Machine Output Timer field
    Then Select Duration popup should be displayed
    When User saves the Select Duration popup
    Then Select Duration popup should be closed
    When User closes the Edit Product Setup Timer popup
    And User confirms exit on the Edit Product Setup Timer alert
    Then Edit Product Setup Timer popup should be closed
    And Add Product Setup Type screen should be displayed
    When User clicks Back from Add Product Setup Type screen
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Positive - delete product setup types ----------

  @regression @positive @p1
  Scenario: Delete single product setup type from subscription
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks delete icon on one product setup type in list
    Then that product setup type should be removed from the list
    And remaining product setup types should still be displayed
    When User clicks Submit button in Add Product Setup Type screen
    Then Product Setup Type Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Delete multiple product setup types from subscription
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User deletes multiple product setup types from the list
    Then all deleted product setup types should be removed from list
    When User clicks Submit button in Add Product Setup Type screen
    Then Product Setup Type Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Delete all product setup types from subscription and submit
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User deletes all product setup types from the list
    Then Product Setup Type Subscription list should be empty
    When User clicks Submit button in Add Product Setup Type screen
    Then Product Setup Type Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify Product Setup Type Subscription list updated after deletion save
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks delete icon on one product setup type in list
    And User clicks Submit button in Add Product Setup Type screen
    Then Product Setup Type Subscription should be saved successfully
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
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    And deleted product setup type should not be displayed in the list
    When User clicks Back from Add Product Setup Type screen
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Negative ----------

  @regression @negative @p2
  Scenario: Submit Select Product Setup Type bottom sheet without selecting any
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks "+" button in Add Product Setup Type screen
    Then "Select Product Setup Type" bottom sheet should be displayed
    When User clicks Submit button in Select Product Setup Type bottom sheet without selecting
    Then bottom sheet should close with no product setup types added
    When User clicks Back from Add Product Setup Type screen
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @negative @p2
  Scenario: Exit Add Product Setup Type screen via Back without saving
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks Back from Add Product Setup Type screen
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid "+" button clicks opens only one Select Product Setup Type bottom sheet
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks "+" button in Add Product Setup Type screen multiple times quickly
    Then only one "Select Product Setup Type" bottom sheet should be displayed
    When User clicks Submit button in Select Product Setup Type bottom sheet without selecting
    When User clicks Back from Add Product Setup Type screen
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @edge @p2
  Scenario: Rapid Submit clicks should prevent duplicate Product Setup Type Subscription save
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks Submit button in Add Product Setup Type screen multiple times quickly
    Then system should prevent duplicate Product Setup Type Subscription save
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Add Product Setup Type screen UI elements
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    And all Add Product Setup Type screen elements should be aligned properly
    When User clicks Back from Add Product Setup Type screen
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify Select Product Setup Type bottom sheet UI elements
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks "+" button in Add Product Setup Type screen
    Then "Select Product Setup Type" bottom sheet should be displayed
    And product setup types list should be displayed in bottom sheet
    And multi-selection should be enabled in Select Product Setup Type bottom sheet
    And Submit button should be visible in Select Product Setup Type bottom sheet
    When User clicks Submit button in Select Product Setup Type bottom sheet
    When User clicks Back from Add Product Setup Type screen
    And User confirms exit on the Product Setup Type confirmation alert
    Then Add Product Setup Type screen should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  @regression @positive @p2
  Scenario: Select all product setup types in bottom sheet and subscribe
    And User has already created a Machine with product setup type subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Setup Type Subscription option
    Then Add Product Setup Type screen should be displayed
    When User clicks "+" button in Add Product Setup Type screen
    Then "Select Product Setup Type" bottom sheet should be displayed
    When User selects all product setup types from bottom sheet
    And User clicks Submit button in Select Product Setup Type bottom sheet
    Then selected product setup types should be added to the list
    When User clicks Submit button in Add Product Setup Type screen
    Then Product Setup Type Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list