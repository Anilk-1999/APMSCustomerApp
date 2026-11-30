# Notes for this feature (app facts, defects, history): docs/feature-notes/ReportCategories.md
@regression @reports @reportfiles
Feature: Report files against the app's own screens

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the Reports screen is open

  # ==================== End to end ====================

  @filesvsdowntimesummary @positive @p1 @sanity @e2e
  Scenario: Yesterday's Downtime Summary and Machine Status reports show the hours of the machine's Downtime Summary
    When User opens the "Downtime Summary" report category
    And User picks the "Unit" sub category
    And User opens the report popup's range sheet
    And User picks "Yesterday" on the range sheet
    And User applies the range
    And User downloads the report
    Then the download should be saved with "Success" and "File downloaded successfully"
    When User notes each status's hours the saved file shows for "<machine>"
    And User clicks the report popup's X
    Then the report popup should ask "Are you sure you want to exit?"
    When User answers "Yes, Exit" on the report's Confirmation Alert
    And User opens the "Machine Status Report" report category
    And User opens the report popup's range sheet
    And User picks "Yesterday" on the range sheet
    And User applies the range
    And User downloads the report
    Then the download should be saved with "Success" and "File downloaded successfully"
    When User notes the running and other hours the saved PDF shows for "<machine>"
    And User closes the report popup with its X
    And User clicks the Reports screen back arrow
    And the customer app shows the Information of "<machine>"
    And User opens the machine's Downtime Summary in the customer app
    And User picks the report's day in the Downtime Summary's date picker
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User notes the session still in progress on the report's day, if there is one
    Then every status card should show the hours the Downtime Summary report shows for that status, leaving out a session still in progress
    And the Running card should show the running hours the Machine Status report shows
    And the other status cards together should show the other hours the Machine Status report shows, leaving out a session still in progress

  @filesvsdowntimedetails @positive @p1 @sanity
  Scenario: Yesterday's Downtime Details report lists the Stopped events the machine's Downtime Details shows
    When User opens the "Downtime Details" report category
    And User picks the "Unit" sub category
    And User opens the report popup's range sheet
    And User picks "Yesterday" on the range sheet
    And User applies the range
    And User downloads the report
    Then the download should be saved with "Success" and "File downloaded successfully"
    When User notes the Stopped events the saved file lists for "<machine>"
    And User clicks the report popup's X
    Then the report popup should ask "Are you sure you want to exit?"
    When User answers "Yes, Exit" on the report's Confirmation Alert
    And User clicks the Reports screen back arrow
    And the customer app shows the Information of "<machine>"
    And User opens the machine's Downtime Summary in the customer app
    And User opens the Details tab of the Downtime Summary
    And User picks "Stopped" in the Downtime Details status dropdown
    And User picks the report's day as a custom range in the Downtime Details filters
    Then the Downtime Details should list the same Stopped events as the report, each with its shift, operator, product and duration

  @filesvsmaintenance @positive @p1
  Scenario: This month's Maintenance Details report lists the requests of the Maintenance Tracker's Completed list
    When User opens the "Maintenance Details" report category
    And User picks the "Unit" sub category
    And User opens the report popup's range sheet
    And User picks "This month" on the range sheet
    And User applies the range
    And User downloads the report
    Then the download should be saved with "Success" and "File downloaded successfully"
    When User notes the requests the saved file lists, by maintenance type
    And User clicks the report popup's X
    Then the report popup should ask "Are you sure you want to exit?"
    When User answers "Yes, Exit" on the report's Confirmation Alert
    And User clicks the Reports screen back arrow
    And User clicks on the "Maintenance" Insights tile
    Then the Maintenance Tracker's Completed tile should count the report's PM and BDM requests together
    When User opens the Completed list of the Maintenance Tracker
    Then the Completed list's range should be the report's range
    And the Completed list's "Preventive (PM)" tab should count the report's PM requests
    And the Completed list's "Breakdown (BDM)" tab should count the report's BDM requests

  @fileappusage @navigation @p2
  Scenario: Today's App Usage report lists the signed-in user with a duration and an open count
    When User opens the "App Usage Report" report category
    And User downloads the report
    Then the download should be saved with "Success" and "File saved successfully."
    And the saved file should list the signed-in user with a duration and an open count
    When User closes the report popup with its X
    Then the Reports screen should show the Categories list
