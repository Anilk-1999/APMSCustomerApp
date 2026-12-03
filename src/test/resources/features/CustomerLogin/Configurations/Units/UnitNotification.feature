@units @unitnotification
Feature: Notification settings of a unit

  Background:
    Given User opens Account Preferences
    And User clicks on "Configurations" section
    And User clicks on "Units" feature

  # ==================== Navigation ====================

  @navigation @smoke @sanity
  Scenario: Open the Notification settings of a unit
    When User notes the first listed unit
    And User opens "Notification" from the noted unit's Action Menus
    Then Notification Setting should be displayed
    And the first Notification tab should be "All"
    And every event on the "All" tab should show a switch
    And Notification Setting should not offer Submit
    When User taps the back arrow of Notification Setting
    Then Notification Setting should close without a Confirmation Alert
    And the Units list should be displayed

  # ==================== Positive ====================

  @positive @sanity
  Scenario: An event switched off is saved and read back, then switched on again
    When User notes the first listed unit
    And User opens "Notification" from the noted unit's Action Menus
    And User notes the first event that is switched on
    And User switches the noted event off
    Then the noted event should be switched off
    And Notification Setting should offer Submit
    When User submits the Notification settings
    Then the Notification settings should be saved with the message "Record updated successfully"
    When User reopens the Notification settings of the noted unit
    Then the noted event should be switched off
    When User switches the noted event on
    And User submits the Notification settings
    Then the Notification settings should be saved with the message "Record updated successfully"
    When User reopens the Notification settings of the noted unit
    Then the noted event should be switched on

  # ==================== Negative ====================

  @negative
  Scenario: Leaving after switching an event asks first, and Yes, Exit keeps the saved setting
    When User notes the first listed unit
    And User opens "Notification" from the noted unit's Action Menus
    And User notes the first event that is switched on
    And User switches the noted event off
    And User taps the back arrow of Notification Setting
    Then the Confirmation Alert should be shown for Notification Setting
    When User answers "Yes, Exit" on the Confirmation Alert of Notification Setting
    Then the Units list should be displayed
    When User reopens the Notification settings of the noted unit
    Then the noted event should be switched on
