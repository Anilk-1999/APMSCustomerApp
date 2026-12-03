@units @processemail
Feature: Process Email settings of a unit

  Background:
    Given User opens Account Preferences
    And User notes the signed-in user's email
    And User clicks on "Configurations" section
    And User clicks on "Units" feature

  # ==================== Navigation ====================

  @navigation @smoke @sanity
  Scenario: Open the Process Email settings of a unit
    When User notes the first listed unit
    And User opens "Process Email" from the noted unit's Action Menus
    Then Process Email Settings should be displayed
    And the Process Email header count should equal the number of reports listed
    And every report should show a switch and a recipient search box
    When User taps the back arrow of Process Email Settings
    Then Process Email Settings should close without a Confirmation Alert
    And the Units list should be displayed

  # ==================== Positive ====================

  @positive @sanity
  Scenario: The signed-in user's email is added to a report, saved and read back, then removed
    When User notes the first listed unit
    And User opens "Process Email" from the noted unit's Action Menus
    And User notes the first switched-on report that does not list the signed-in user's email
    And User adds the signed-in user's email to the noted report
    And User saves the Process Email settings
    Then the Process Email settings should be saved with the message "Record updated successfully"
    When User reopens the Process Email settings of the noted unit
    Then the noted report should list the signed-in user's email
    When User removes the signed-in user's email from the noted report
    And User saves the Process Email settings
    Then the Process Email settings should be saved with the message "Record updated successfully"
    When User reopens the Process Email settings of the noted unit
    Then the noted report should not list the signed-in user's email

  @positive
  Scenario: A report switched off is saved and read back, then switched on again
    When User notes the first listed unit
    And User opens "Process Email" from the noted unit's Action Menus
    And User notes the first report that is switched on
    And User switches the noted report off
    And User saves the Process Email settings
    Then the Process Email settings should be saved with the message "Record updated successfully"
    When User reopens the Process Email settings of the noted unit
    Then the noted report should be switched off
    When User switches the noted report on
    And User saves the Process Email settings
    Then the Process Email settings should be saved with the message "Record updated successfully"
    When User reopens the Process Email settings of the noted unit
    Then the noted report should be switched on

  # ==================== Negative ====================

  @negative
  Scenario: Text that is not an email address does not become a recipient
    When User notes the first listed unit
    And User opens "Process Email" from the noted unit's Action Menus
    And User notes the first report that is switched on
    And User types "abc" in the recipient search of the noted report
    And User presses Enter in the recipient search
    Then the noted report should not list "abc"
    When User taps the back arrow of Process Email Settings
    Then Process Email Settings should close without a Confirmation Alert
    And the Units list should be displayed

  # ==================== Edge ====================

  @edge
  Scenario: Leaving after a change asks first, and Yes, Exit keeps the saved settings
    When User notes the first listed unit
    And User opens "Process Email" from the noted unit's Action Menus
    And User notes the first report that is switched on
    And User switches the noted report off
    And User taps the back arrow of Process Email Settings
    Then the Confirmation Alert should be shown for Process Email Settings
    When User answers "Yes, Exit" on the Confirmation Alert of Process Email Settings
    Then the Units list should be displayed
    When User reopens the Process Email settings of the noted unit
    Then the noted report should be switched on
