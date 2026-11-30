# Notes for this feature (app facts, defects, history): docs/feature-notes/ReportSchedules.md
@regression @reports @reportmis
Feature: MIS PDF reports - e-mail switches of the signed-in user

  Background:
    Given the Reports screen is open
    When User opens the "MIS" tab of the Reports screen
    Then the MIS list should be displayed

  # ==================== Navigation ====================

  @mislist @navigation @p1 @sanity
  Scenario: The MIS tab lists every PDF report with its name, description and switch
    When User reads every MIS report of the MIS tab
    Then every MIS report should show its name, a description and a switch
    And the MIS tab's count should equal the number of MIS reports listed

  # ==================== Positive ====================

  @misswitch @positive @p1 @sanity @e2e
  Scenario: Every MIS switch asks to confirm, stays on Cancel, changes on Yes, keeps it across the tabs and is set back
    When User reads every MIS report of the MIS tab
    And User switches every MIS report and answers "Cancel" on the Confirmation Alert
    Then every MIS report should have asked "Are you sure you want to <enable or disable> <report name>?"
    And every MIS report's switch should still be as it was
    When User switches every MIS report and answers "Yes" on the Confirmation Alert
    Then every MIS report should have asked "Are you sure you want to <enable or disable> <report name>?"
    And every switch should have answered "Success" with "Subscription updated successfully" or "Subscribed successfully"
    And every MIS report's switch should be the other way round
    When User opens the "Categories" tab of the Reports screen
    And User opens the "MIS" tab of the Reports screen
    Then the MIS list should be displayed
    And every MIS report's switch should still be the other way round
    When User switches every MIS report and answers "Yes" on the Confirmation Alert
    Then every switch should have answered "Success" with "Subscription updated successfully" or "Subscribed successfully"
    And every MIS report's switch should be as it was at the start
