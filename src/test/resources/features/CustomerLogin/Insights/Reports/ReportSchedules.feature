# Notes for this feature (app facts, defects, history): docs/feature-notes/ReportSchedules.md
@regression @reports @reportschedules
Feature: Report schedules - create, read back, edit and delete

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the Reports screen is open
    When User opens the "Schedules" tab of the Reports screen
    Then the Schedules list should be displayed

  # ==================== Navigation ====================

  @schedulelist @navigation @p1 @sanity
  Scenario: The Schedules tab lists each schedule with its number, name, report category and email note
    When User reads every schedule of the Schedules list
    Then every schedule should show its number, name, report category and email note
    And the Schedules tab's count should equal the number of schedules listed

  # ==================== Positive ====================

  @schedulelifecycle @positive @p1 @sanity @e2e
  Scenario: A weekly machine schedule for the signed-in user is created, read back, edited and deleted
    When User reads every schedule of the Schedules list
    And User clicks the add schedule button
    Then the schedule form "Add Schedule Report" should be displayed
    When User enters a new schedule name starting with "AutoSchedule_"
    And User picks the first report category whose sub categories include "Machine"
    And User picks "Machine" as the schedule's sub category
    And User picks "<machine>" as the schedule's machine
    And User picks "Weekly" as the email frequency
    Then the email frequency note should read "An email will be sent every week with the previous week's data"
    When User applies the schedule's filter as it is
    Then the schedule's filter sheet should have been "Sort, Filter & Column"
    When User adds the signed-in user to the schedule
    Then the schedule should list only the signed-in user with the count "1"
    When User submits the schedule form
    Then the app should say "Success" with "Report Scheduled Successfully"
    And the Schedules list should be displayed
    And the Schedules list should hold one schedule more than before
    And the new schedule should be listed with its name and report category
    When User opens the new schedule
    Then the schedule form "View Schedule Report" should be displayed
    And the schedule form should show the new schedule's number
    And the schedule form should show the name, report category, sub category, machine and email frequency it was saved with
    And the email frequency note should read "An email will be sent every week with the previous week's data"
    And the schedule should list only the signed-in user with the count "1"
    When User closes the schedule form with its X
    Then the Schedules list should be displayed
    When User swipes the new schedule's row from right to left
    And User clicks Edit on the new schedule's row
    Then the schedule form "Edit Schedule Report" should be displayed
    And the schedule form should show the new schedule's number
    And the schedule form's "Category" field should not take a tap
    And the schedule form's "Sub Category" field should not take a tap
    And the schedule form's "Machine" field should not take a tap
    And the schedule form's "Name" field should take a tap
    And the schedule form's "Email Frequency" field should take a tap
    When User adds "_Edited" to the end of the schedule name
    And User picks "Monthly" as the email frequency
    Then the email frequency note should read "An email will be sent every month with the previous month's data"
    When User submits the schedule form
    Then the app should say "Success" with "Report Schedule Updated Successfully"
    And the Schedules list should be displayed
    And the new schedule should be listed with its name and report category
    When User opens the new schedule
    Then the schedule form "View Schedule Report" should be displayed
    And the schedule form should show the name, report category, sub category, machine and email frequency it was saved with
    And the email frequency note should read "An email will be sent every month with the previous month's data"
    And the schedule should list only the signed-in user with the count "1"
    When User closes the schedule form with its X
    Then the Schedules list should be displayed
    When User swipes the new schedule's row from right to left
    And User clicks Delete on the new schedule's row
    Then the Delete Confirmation dialog should ask "Are you sure you want to delete this record?"
    When User closes the Delete Confirmation dialog with its X
    Then the new schedule should still be listed
    When User swipes the new schedule's row from right to left
    And User clicks Delete on the new schedule's row
    And User confirms Delete on the Delete Confirmation dialog
    Then the app should say "Success" with "Report Deleted Successfully"
    And the new schedule should no longer be listed
    And the Schedules list should hold as many schedules as before

  @schedulefrequencynotes @positive @p2
  Scenario: Each email frequency shows its own note
    When User clicks the add schedule button
    Then the schedule form "Add Schedule Report" should be displayed
    When User picks each email frequency in turn
    Then each email frequency should show "An email will be sent every <period> with the previous <period>'s data" for its own period
    When User closes the schedule form with its X
    Then the Confirmation Alert should ask "Are you sure you want to exit?"
    When User answers "Yes, Exit" on the Confirmation Alert
    Then the Schedules list should be displayed

  # ==================== Negative ====================

  @scheduleemptysubmit @negative @p1
  Scenario: Submit on an empty schedule form asks for every required field
    When User reads every schedule of the Schedules list
    And User clicks the add schedule button
    Then the schedule form "Add Schedule Report" should be displayed
    When User submits the schedule form expecting it to be refused
    Then the schedule form's "Name" field should say "This field is required"
    And the schedule form's "Category" field should say "This field is required"
    And the schedule form's "Email Frequency" field should say "This field is required"
    And the schedule form's "User Subscription" field should say "This field is required"
    And the schedule form "Add Schedule Report" should still be displayed
    When User closes the schedule form with its X
    Then the Schedules list should be displayed
    And the Schedules list should hold as many schedules as before

  @schedulenouser @negative @p1
  Scenario: A schedule without a user is refused with a message under User Subscription only
    When User reads every schedule of the Schedules list
    And User clicks the add schedule button
    Then the schedule form "Add Schedule Report" should be displayed
    When User enters a new schedule name starting with "AutoSchedule_"
    And User picks the first report category whose sub categories include "Unit"
    And User picks "Unit" as the schedule's sub category
    And User picks "Daily" as the email frequency
    And User submits the schedule form expecting it to be refused
    Then the schedule form's "User Subscription" field should say "This field is required"
    And no other field of the schedule form should show a message
    And the schedule form "Add Schedule Report" should still be displayed
    When User closes the schedule form with its X
    Then the Confirmation Alert should ask "Are you sure you want to exit?"
    When User answers "Yes, Exit" on the Confirmation Alert
    Then the Schedules list should be displayed
    And the Schedules list should hold as many schedules as before

  # ==================== BVA ====================

  @schedulenamelength @bva @p2
  Scenario: The schedule name takes 50 characters and no more
    When User clicks the add schedule button
    Then the schedule form "Add Schedule Report" should be displayed
    When User enters a schedule name of 50 characters
    Then the schedule name should keep all 50 characters
    When User enters a schedule name of 51 characters
    Then the schedule name should keep only its first 50 characters
    When User closes the schedule form with its X
    Then the Confirmation Alert should ask "Are you sure you want to exit?"
    When User answers "Yes, Exit" on the Confirmation Alert
    Then the Schedules list should be displayed

  # ==================== Known defects ====================

  @appdefect @schedulelistnote @bva @p3
  Scenario: The Schedules list shows each schedule's own email frequency
    When User reads every schedule of the Schedules list
    And User opens every schedule and notes the email frequency note it shows
    Then every schedule's row should show the email frequency note of its own schedule
