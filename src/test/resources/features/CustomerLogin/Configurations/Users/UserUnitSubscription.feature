# Notes for this feature (app facts, defects, history): docs/feature-notes/UserUnitSubscription.md
@regression @unit-subscription
Feature: User Unit Subscription via Action Menu

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Users" feature


  # ---------- Opening it, and what it shows ----------

  @regression @navigation @p1 @sanity
  Scenario: Unit Subscription opens from the Action Menu and lists the assigned units
    And User has already created a User with unit subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created User Name
    And User waits for search results to load
    Then system should display matching User results
    And User verifies User appears in list
    When User long presses on User record
    Then Action Menus bottom sheet should be displayed
    And Unit Subscription option should be visible in Action Menus
    And Machine Subscription option should be visible in Action Menus
    When User clicks on Unit Subscription option
    Then Unit Subscription popup should be displayed
    And Unit Subscription popup should carry the User code
    And Close "X" button should be visible in Unit Subscription popup
    And unit names should be visible in Unit Subscription popup
    And all assigned units should be displayed correctly
    When User clicks Close "X" button in Unit Subscription popup
    Then Unit Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should be navigate into "Users" list


  @regression @navigation @p2 @e2e
  Scenario: A newly created User is already subscribed to the unit it was created in
    And User has already created a User
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created User Name
    And User waits for search results to load
    Then system should display matching User results
    And User verifies User appears in list
    When User long presses on User record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Unit Subscription option
    Then Unit Subscription popup should be displayed
    And Unit Subscription popup should carry the User code
    And Unit Subscription popup should list at least one unit
    And unit names should be visible in Unit Subscription popup
    When User clicks Close "X" button in Unit Subscription popup
    Then Unit Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should be navigate into "Users" list


  # ---------- Read-only - the defining property of this popup ----------

  @regression @navigation @p1 @sanity
  Scenario: Verify Unit Subscription popup is read-only
    And User has already created a User with unit subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created User Name
    And User waits for search results to load
    Then system should display matching User results
    And User verifies User appears in list
    When User long presses on User record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Unit Subscription option
    Then Unit Subscription popup should be displayed
    And Unit Subscription popup should be read-only
    And no editable fields should be present in Unit Subscription popup
    And no Submit button should be present in Unit Subscription popup
    When User clicks Close "X" button in Unit Subscription popup
    Then Unit Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should be navigate into "Users" list


  # ---------- Closing it changes nothing ----------

  @regression @navigation @p2
  Scenario: Unit Subscription popup should close without affecting user data
    And User has already created a User with unit subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created User Name
    And User waits for search results to load
    Then system should display matching User results
    And User verifies User appears in list
    When User long presses on User record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Unit Subscription option
    Then Unit Subscription popup should be displayed
    When User clicks Close "X" button in Unit Subscription popup
    Then Unit Subscription popup should be closed without saving
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should be navigate into "Users" list
