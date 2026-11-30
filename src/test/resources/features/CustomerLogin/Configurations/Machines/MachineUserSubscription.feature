# Notes for this feature (app facts, defects, history): docs/feature-notes/MachineUserSubscription.md
@regression @subscription
Feature: Machine User Subscription via Action Menus

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature


  # ---------- Navigation - search, long press and Action Menus ----------

  @navigation @p1 @sanity
  Scenario: Search Machine and long press to show User Subscription option
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Machine" section is displayed
    When User clicks on "Machines" feature
    Then verify user navigates to "Machines" list screen
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    And User verifies Machine appears in list
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    And User Subscription option should be visible in Action Menus
    When User dismisses Action Menus bottom sheet
    And User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @navigation @p1 @sanity
  Scenario: Open User Subscription popup and verify UI elements
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    And "+" add user button should be visible
    And Submit button should be visible in User Subscription popup
    And Close "X" button should be visible in User Subscription popup
    When User clicks Close "X" button in User Subscription popup
    Then User Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Positive - add users ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Add single user subscription
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks "+" button in User Subscription popup
    Then "Select Users" bottom sheet should be displayed
    When User selects one user from bottom sheet
    And User clicks Submit button in Select Users bottom sheet
    Then selected user should be added to User Subscription list
    And each user in list should have a delete icon
    When User clicks Submit button in User Subscription popup
    Then User Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Add multiple user subscriptions
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks "+" button in User Subscription popup
    Then "Select Users" bottom sheet should be displayed
    When User selects multiple users from bottom sheet
    And User clicks Submit button in Select Users bottom sheet
    Then selected users should be added to User Subscription list
    And all selected users should be displayed correctly
    When User clicks Submit button in User Subscription popup
    Then User Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify User Subscription list persists after save
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    And previously subscribed users should be displayed in User Subscription list
    When User clicks Close "X" button in User Subscription popup
    Then User Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Positive - delete users ----------

  @regression @positive @p1 @sanity
  Scenario: Delete single user from User Subscription
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks delete icon on one user in list
    Then that user should be removed from User Subscription list
    And remaining users should still be displayed
    When User clicks Submit button in User Subscription popup
    Then User Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Delete multiple users from User Subscription
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User deletes multiple users from User Subscription list
    Then all deleted users should be removed from list
    When User clicks Submit button in User Subscription popup
    Then User Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

 
  @regression @positive @p2
  Scenario: Delete user and re-add in same session
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks delete icon on one user in list
    Then that user should be removed from User Subscription list
    When User clicks "+" button in User Subscription popup
    And User selects that user from bottom sheet
    And User clicks Submit button in Select Users bottom sheet
    Then user should be re-added to User Subscription list
    When User clicks Submit button in User Subscription popup
    Then User Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify User Subscription list updated after deletion save
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks delete icon on one user in list
    And User clicks Submit button in User Subscription popup
    Then User Subscription should be saved successfully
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
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    And deleted user should not be displayed in User Subscription list
    When User clicks Close "X" button in User Subscription popup
    Then User Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  @regression @emptysubmitblocked @positive @p2
  Scenario: Delete all users from User Subscription and submit
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User deletes all users from User Subscription list
    Then User Subscription list should be empty
    When User clicks Submit button in User Subscription popup
    Then User Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Negative ----------

  @regression @negative @p2
  Scenario: Submit Select Users bottom sheet without selecting any user
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks "+" button in User Subscription popup
    Then "Select Users" bottom sheet should be displayed
    When User clicks Submit button in Select Users bottom sheet without selecting
    Then bottom sheet should close with no users added
    When User clicks Close "X" button in User Subscription popup
    Then User Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @negative @p2
  Scenario: Close User Subscription popup without saving discards changes
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks Close "X" button in User Subscription popup
    Then User Subscription popup should be closed without saving
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid "+" button clicks in User Subscription popup opens only one bottom sheet
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks "+" button in User Subscription popup multiple times quickly
    Then only one "Select Users" bottom sheet should be displayed
    When User clicks Submit button in Select Users bottom sheet without selecting
    When User clicks Close "X" button in User Subscription popup
    Then User Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @edge @p2
  Scenario: Rapid Submit clicks in User Subscription popup should prevent duplicate save
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks Submit button in User Subscription popup multiple times quickly
    Then system should prevent duplicate User Subscription save
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify User Subscription popup UI elements
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    And all User Subscription popup elements should be aligned properly
    When User clicks Close "X" button in User Subscription popup
    Then User Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario: Verify Select Users bottom sheet UI elements
    And User has already created a Machine with user subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Name
    And User waits for search results to load
    Then system should display matching Machine results
    When User long presses on Machine record
    Then Action Menus bottom sheet should be displayed
    When User clicks on User Subscription option
    Then User Subscription popup should be displayed
    When User clicks "+" button in User Subscription popup
    Then "Select Users" bottom sheet should be displayed
    And users list should be displayed in bottom sheet
    And multi-selection should be enabled in Select Users bottom sheet
    And Submit button should be visible in Select Users bottom sheet
    When User clicks Submit button in Select Users bottom sheet
    When User clicks Close "X" button in User Subscription popup
    Then User Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Machine should be navigate into "Machines" list
