# Notes for this feature (app facts, defects, history): docs/feature-notes/UserView.md
@regression @view
Feature: View User Details via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Users" feature


  # ---------- What the screen shows ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: View User shows every field of the record and the values match what was created
    And User has already created a User with all fields
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created User Name
    And User waits for search results to load
    Then system should display matching User results
    When User clicks on the User record
    Then "View User" screen should be displayed
    And User ID should be visible in View User screen
    And User Name should be visible in View User screen
    And Email ID should be visible in View User screen
    And Phone No should be visible in View User screen
    And Blood Group should be visible in View User screen
    And Roles should be visible in View User screen
    And Duplicate button should be visible in View User screen
    And Emergency No should be visible in View User screen
    And Emp Code should be visible in View User screen
    And DOB should be visible in View User screen
    And DOJ should be visible in View User screen
    And Address Line I should be visible in View User screen
    And Address Line II should be visible in View User screen
    And Pin Code should be visible in View User screen
    And City should be visible in View User screen
    And State should be visible in View User screen
    And Country should be visible in View User screen
    And User Name should match created data
    And Email ID should match created data
    And Phone No should match created data
    And Blood Group should match created data
    And Roles should match created data
    When User clicks back arrow in View User screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: View User for a mandatory-fields-only User shows the mandatory fields
    And User has already created a User with mandatory fields only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created User Name
    And User waits for search results to load
    Then system should display matching User results
    When User clicks on the User record
    Then "View User" screen should be displayed
    And User Name should be visible in View User screen
    And Email ID should be visible in View User screen
    And Phone No should be visible in View User screen
    And Blood Group should be visible in View User screen
    And Roles should be visible in View User screen
    When User clicks back arrow in View User screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should be navigate into "Users" list


  # ---------- Read-only - the defining property of this screen ----------

  @regression @devicekeyboard @positive @p1 @sanity
  Scenario: Every field in View User is read-only and refuses modification
    And User has already created a User
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created User Name
    And User waits for search results to load
    Then system should display matching User results
    When User clicks on the User record
    Then "View User" screen should be displayed
    Then all User View fields should be non-editable
    And no input cursor should appear in any field in View User screen
    And all User fields should be read-only in View User screen
    When User tries to edit User Name in View screen
    Then system should not allow modification in View User screen
    When User clicks back arrow in View User screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should be navigate into "Users" list


  # ---------- Leaving the screen ----------

  @regression @navigation @p2
  Scenario: Back arrow on View User screen navigates back without Confirmation Alert
    And User has already created a User
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created User Name
    And User waits for search results to load
    Then system should display matching User results
    When User clicks on the User record
    Then "View User" screen should be displayed
    When User clicks back arrow in View User screen
    Then no Confirmation Alert should appear
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should be navigate into "Users" list
