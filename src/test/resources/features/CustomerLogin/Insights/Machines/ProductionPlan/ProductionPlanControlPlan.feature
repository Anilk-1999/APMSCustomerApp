# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductionPlanControlPlan.md
@regression @productionplan @ppcontrolplan
Feature: A production plan's Control Plan (Reminder) - what it inherits and what can be changed for the plan

  Each product of a production plan carries a Control Plan (Reminder): the reminders the HMI asks for that product
  in that plan. A new plan takes its reminders from Product & PPP and its checks and events from the machine's
  Control Plan; changes made inside a plan apply to that plan only.
  Any scenario tagged @configchange or @reasonchange changes the machine or Product & PPP configuration and puts
  it back before it ends.
  Lines marked "# confirm on the first run" hold texts or rules the app has not shown yet.

  Background:
    Given the machine view of "Quick QA APMS Production Machine" is open
    When User scrolls to the machine's Production Plan section
    Then the machine's Production Plan section should read "All production plan on the machine"

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: The product's Control Plan (Reminder) row opens the plan's Control Plan screen
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    Then the Control Plan row of "10*10 Products" should read "Control Plan (Reminder)" with the count "3"
    When User opens the Control Plan of "10*10 Products"
    Then the Control Plan screen should be titled "10*10 Products"
    And the Control Plan breadcrumb should read "Production Plan > Control Plan"
    And the Control Plan header should read "Control Plan (Reminder)" with the count "3"
    And the Control Plan should read "The reminders the HMI asks for this product in this production plan. Checks are still asked at their events, as the machine's Control Plan sets them."
    And the Control Plan machine should read "Quick QA APMS Production Machine"
    And the Control Plan should read "Note: Changes apply to this production plan only. A new plan starts from the product's Control Plan in PPP."
    And the "Approvals" section should read "Approvers sign them off on the HMI before work goes on." with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "2"
    And the check "In-Process Quality Check" should read "Patrol Inspection"
    And the check "Rejection Entry" should read "Non-Conforming Product (NCP) Reporting"
    And the check "Scrap Entry" should read "Scrap Reporting"
    And the Control Plan Done button should be visible
    When User clicks the Control Plan back arrow
    Then the "Add Production Plan" form should be displayed

  @navigation @p1 @sanity
  Scenario: Expanding In-Process Quality Check shows its reminder, limit and evidence settings
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    Then the check "In-Process Quality Check" should offer the reminders "Pieces" and "Running Time"
    And the check "In-Process Quality Check" should show the "Remind At (Pcs)" field
    And the check "In-Process Quality Check" should read "Stop Machine at Limit"
    And the check "In-Process Quality Check" should show the "Limit (Pcs)" field
    And the check "In-Process Quality Check" should read "Evidence Required"
    And the check "In-Process Quality Check" should read "Time Limit (Min)"
    And the check "In-Process Quality Check" should read "Image"
    And the check "In-Process Quality Check" should read "Up to 30 MB a file"

  @navigation @p1
  Scenario: Rejection Entry's reasons open the Rejection Subscription popup and its Select Reasons sheet
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "Rejection Entry"
    Then the check "Rejection Entry" should read "The HMI lists these. Tap to change."
    When the "Rejection Reasons" count of "Rejection Entry" is noted
    And User opens the reasons of "Rejection Entry"
    Then the "Rejection Subscription" popup should be displayed
    And the reasons popup should read "Note: The HMI lists these reasons for this product."
    And the reasons popup should list the noted count of "Rejection Entry"
    When User clicks the reasons popup "+" button
    Then the "Select Reasons" sheet should be displayed
    And the reasons sheet should show a "Search Reason" field
    And the reasons sheet Submit button should be disabled
    When User closes the reasons sheet
    And User closes the reasons popup with its X
    Then the Control Plan screen should be titled "10*10 Products"

  @navigation @p1
  Scenario: Scrap Entry's scraps open the Scrap Subscription popup and its Select Scraps sheet
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "Scrap Entry"
    And the "Scraps" count of "Scrap Entry" is noted
    When User opens the reasons of "Scrap Entry"
    Then the "Scrap Subscription" popup should be displayed
    And the reasons popup should read "Note: If enabled, scrap entry is mandatory on the HMI."
    And the reasons popup should list the noted count of "Scrap Entry"
    When User clicks the reasons popup "+" button
    Then the "Select Scraps" sheet should be displayed
    When User closes the reasons sheet
    And User closes the reasons popup with its X
    Then the Control Plan screen should be titled "10*10 Products"

  # ---------- Positive - inheritance, saved and read back ----------

  @positive @p1 @e2e
  Scenario: A new plan takes the Product & PPP reminders and keeps them after saving
    Given the machine has room for a new production plan
    And the Product & PPP reminders of "10*10 Products" are noted
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then each check of the plan's Control Plan should read the noted Product & PPP reminders
    When the plan's Control Plan is noted
    And User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the saved plan's Control Plan should read the noted Control Plan

  @reasonchange @positive @p1
  Scenario: A change to the product's rejection reasons reaches saved plans and new plans alike
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And the "Rejection Reasons" count of "Rejection Entry" is noted
    And User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the "Rejection Reasons" count of "Rejection Entry" should read the noted count
    When User returns to the machine view
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "Rejection Entry"
    And User opens the reasons of "Rejection Entry"
    And User clicks the reasons popup "+" button
    And User ticks the first reason not yet listed
    And User clicks Submit on the reasons sheet
    And User clicks Submit on the reasons popup
    Then the "Rejection Reasons" count of "Rejection Entry" should read one more than the noted count
    When User returns to the machine view
    And User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the "Rejection Reasons" count of "Rejection Entry" should read one more than the noted count
    When User returns to the machine view
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the "Rejection Reasons" count of "Rejection Entry" should read one more than the noted count

  @positive @p1
  Scenario: Changing the In-Process Quality Check reminder in a plan changes that plan only
    Given the machine has room for a new production plan
    And the Product & PPP reminders of "10*10 Products" are noted
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User enters "35" as the "Remind At (Pcs)" of "In-Process Quality Check"
    And User enters "70" as the "Limit (Pcs)" of "In-Process Quality Check"
    And User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "In-Process Quality Check" should read "35 pcs" "Remind At", "70 pcs" "Stops At" and "Required" "Evidence"
    When User returns to the machine view
    And User opens the Product & PPP Control Plan of "10*10 Products"
    Then the Product & PPP Control Plan should read the noted Product & PPP reminders

  @positive @p1
  Scenario: A plan with a Running Time reminder for In-Process Quality Check
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User chooses the "Running Time" reminder of "In-Process Quality Check"
    And User sets the duration to 0 hour 4 min 0 sec and saves it
    Then the "Running Time" reminder of "In-Process Quality Check" should read "4m"
    When User switches "Stop Machine at Limit" off for "In-Process Quality Check"
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    And User expands the check "In-Process Quality Check"
    Then the "Running Time" reminder of "In-Process Quality Check" should read "4m"

  @positive @p1
  Scenario: A plan with Stop Machine at Limit switched off for In-Process Quality Check
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User switches "Stop Machine at Limit" off for "In-Process Quality Check"
    Then the check "In-Process Quality Check" should not show the "Limit (Pcs)" field
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "In-Process Quality Check" summary should not read "Stops At"

  @positive @p1
  Scenario: A plan with Evidence Required switched off for In-Process Quality Check
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User switches "Evidence Required" off for "In-Process Quality Check"
    Then the check "In-Process Quality Check" should not read "Time Limit (Min)"
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "In-Process Quality Check" should read "Off" for "Evidence"

  @positive @p1
  Scenario Outline: A plan with the evidence Time Limit set to <minutes> minutes
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User sets the evidence Time Limit of "In-Process Quality Check" to "<minutes>"
    Then the evidence Time Limit of "In-Process Quality Check" should read "<minutes>"
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    And User expands the check "In-Process Quality Check"
    Then the evidence Time Limit of "In-Process Quality Check" should read "<minutes>"

    Examples:
      | minutes |
      | 5       |
      | 30      |

  @positive @p1
  Scenario: A plan with an eight-digit In-Process Quality Check reminder and limit
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User enters "99999998" as the "Remind At (Pcs)" of "In-Process Quality Check"
    And User enters "99999999" as the "Limit (Pcs)" of "In-Process Quality Check"
    And User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "In-Process Quality Check" should read "99999998 pcs" "Remind At", "99999999 pcs" "Stops At" and "Required" "Evidence"

  @positive @p1
  Scenario: Changing the Rejection Entry reminder and limit in a plan
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "Rejection Entry"
    And User enters "45" as the "Remind At (Pcs)" of "Rejection Entry"
    And User enters "55" as the "Limit (Pcs)" of "Rejection Entry"
    And User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "Rejection Entry" should read "45 pcs" for "Remind At" and "55 pcs" for "Stops At"

  @reasonchange @positive @p1
  Scenario: Adding one more rejection reason in a plan
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "Rejection Entry"
    And the "Rejection Reasons" count of "Rejection Entry" is noted
    And User opens the reasons of "Rejection Entry"
    And User clicks the reasons popup "+" button
    And User ticks the first reason not yet listed
    And User clicks Submit on the reasons sheet
    Then the reasons popup should list one more than the noted count of "Rejection Entry"
    When User clicks Submit on the reasons popup
    Then the "Rejection Reasons" count of "Rejection Entry" should read one more than the noted count
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the "Rejection Reasons" count of "Rejection Entry" should read one more than the noted count

  @positive @p1
  Scenario: A plan with Rejection Entry switched off
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User switches the check "Rejection Entry" off
    Then the check "Rejection Entry" should be off
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "Rejection Entry" should be off
    And the check "Scrap Entry" should be on

  @positive @p1
  Scenario: Changing the Scrap Entry reminder and limit in a plan
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "Scrap Entry"
    And User enters "95" as the "Remind At (Pcs)" of "Scrap Entry"
    And User enters "120" as the "Limit (Pcs)" of "Scrap Entry"
    And User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "Scrap Entry" should read "95 pcs" for "Remind At" and "120 pcs" for "Stops At"

  @positive @p1
  Scenario: A plan with Scrap Entry switched off
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User switches the check "Scrap Entry" off
    Then the check "Scrap Entry" should be off
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "Scrap Entry" should be off
    And the check "Rejection Entry" should be on

  @positive @p1
  Scenario: A plan with In-Process Quality Check switched off
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User switches the check "In-Process Quality Check" off
    Then the check "In-Process Quality Check" should be off
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "In-Process Quality Check" should be off

  @configchange @positive @p1
  Scenario: A check switched off in the machine's Control Plan is not in a new plan's Control Plan
    Given the machine has room for a new production plan
    And the machine's Control Plan check "Scrap Entry" is switched off
    When User returns to the machine view
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the "Entries" section should read "The operator records them on the HMI." with the count "1"
    And the plan's Control Plan should not list "Scrap Entry"
    And the Control Plan header should read "Control Plan (Reminder)" with the count "2"
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the plan's Control Plan should not list "Scrap Entry"
    And the Control Plan header should read "Control Plan (Reminder)" with the count "2"
    And the machine's Control Plan check "Scrap Entry" is switched back on

  @configchange @machinecp @positive @p1
  Scenario: Create a plan with every check on in the machine's Control Plan
    Given the machine has room for a new production plan
    When User opens the machine's Control Plan
    And User switches every check on in the machine's Control Plan
    Then every check should be on in the machine's Control Plan
    When User saves the machine's Control Plan
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "3"
    And the "Approvals" section should read "Approvers sign them off on the HMI before work goes on." with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "2"
    And the check "In-Process Quality Check" should be on
    And the check "Rejection Entry" should be on
    And the check "Scrap Entry" should be on
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "3"
    And the "Approvals" section should read "Approvers sign them off on the HMI before work goes on." with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "2"
    And the check "In-Process Quality Check" should be on
    And the check "Rejection Entry" should be on
    And the check "Scrap Entry" should be on

  @configchange @machinecp @positive @p1
  Scenario: Create a plan with only the reminder checks on - In-Process Quality Check, Rejection Entry and Scrap Entry
    # the Reminder section (Pieces / Running Time) of each of the three checks is set in the plan and read back
    Given the machine has room for a new production plan
    When User opens the machine's Control Plan
    And User leaves only "In-Process Quality Check, Rejection Entry, Scrap Entry" on in the machine's Control Plan
    Then only "In-Process Quality Check, Rejection Entry, Scrap Entry" should be on in the machine's Control Plan
    When User saves the machine's Control Plan
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "3"
    And the "Approvals" section should read "Approvers sign them off on the HMI before work goes on." with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "2"
    And the check "In-Process Quality Check" should be on
    And the check "Rejection Entry" should be on
    And the check "Scrap Entry" should be on
    When User expands the check "In-Process Quality Check"
    And User enters "35" as the "Remind At (Pcs)" of "In-Process Quality Check"
    And User enters "70" as the "Limit (Pcs)" of "In-Process Quality Check"
    And User expands the check "Rejection Entry"
    And User enters "45" as the "Remind At (Pcs)" of "Rejection Entry"
    And User enters "55" as the "Limit (Pcs)" of "Rejection Entry"
    And User expands the check "Scrap Entry"
    And User enters "95" as the "Remind At (Pcs)" of "Scrap Entry"
    And User enters "105" as the "Limit (Pcs)" of "Scrap Entry"
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the check "In-Process Quality Check" should read "35 pcs" "Remind At", "70 pcs" "Stops At" and "Required" "Evidence"
    And the check "Rejection Entry" should read "45 pcs" for "Remind At" and "55 pcs" for "Stops At"
    And the check "Scrap Entry" should read "95 pcs" for "Remind At" and "105 pcs" for "Stops At"

  @configchange @machinecp @positive @p1
  Scenario: Create a plan with every event on as optional - no Mandate Entry
    Given the machine has room for a new production plan
    When User opens the machine's Control Plan
    And User switches every check on in the machine's Control Plan
    And User switches every event of "In-Process Quality Check" on without Mandate Entry
    And User switches every event of "Rejection Entry" on without Mandate Entry
    And User switches every event of "Scrap Entry" on without Mandate Entry
    Then every event of "In-Process Quality Check" should be on with none mandatory
    And every event of "Rejection Entry" should be on with none mandatory
    And every event of "Scrap Entry" should be on with none mandatory
    When User saves the machine's Control Plan
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "3"
    And the "Approvals" section should read "Approvers sign them off on the HMI before work goes on." with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "2"
    And the check "In-Process Quality Check" should be on
    And the check "Rejection Entry" should be on
    And the check "Scrap Entry" should be on
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "3"
    And the "Approvals" section should read "Approvers sign them off on the HMI before work goes on." with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "2"
    And the check "In-Process Quality Check" should be on
    And the check "Rejection Entry" should be on
    And the check "Scrap Entry" should be on

  @configchange @machinecp @positive @p1
  Scenario: Create a plan with every event on with both the optional and the Mandate Entry switches
    Given the machine has room for a new production plan
    When User opens the machine's Control Plan
    And User switches every check on in the machine's Control Plan
    And User switches every event of "Rejection Entry" on with Mandate Entry
    And User switches every event of "Scrap Entry" on with Mandate Entry
    Then every event of "Rejection Entry" should be on and mandatory
    And every event of "Scrap Entry" should be on and mandatory
    When User saves the machine's Control Plan
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "3"
    And the "Approvals" section should read "Approvers sign them off on the HMI before work goes on." with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "2"
    And the check "In-Process Quality Check" should be on
    And the check "Rejection Entry" should be on
    And the check "Scrap Entry" should be on
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "3"
    And the "Approvals" section should read "Approvers sign them off on the HMI before work goes on." with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "2"
    And the check "In-Process Quality Check" should be on
    And the check "Rejection Entry" should be on
    And the check "Scrap Entry" should be on

  @configchange @machinecp @positive @p1
  Scenario: Create a plan without a Control Plan - every check off in the machine's Control Plan
    Given the machine has room for a new production plan
    When User opens the machine's Control Plan
    And User switches every check off in the machine's Control Plan
    Then every check should be off in the machine's Control Plan
    When User saves the machine's Control Plan
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "0"
    And the Control Plan should read "No Checks"
    And the Control Plan should read "No check asked by a reminder is on for this machine. Turn one on in Configuration › Machines › Control Plan to set it here."
    And the plan's Control Plan should not list "In-Process Quality Check"
    And the plan's Control Plan should not list "Rejection Entry"
    And the plan's Control Plan should not list "Scrap Entry"
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "0"
    And the Control Plan should read "No Checks"
    And the Control Plan should read "No check asked by a reminder is on for this machine. Turn one on in Configuration › Machines › Control Plan to set it here."
    And the plan's Control Plan should not list "In-Process Quality Check"
    And the plan's Control Plan should not list "Rejection Entry"
    And the plan's Control Plan should not list "Scrap Entry"

  @configchange @machinecp @positive @p1
  Scenario: Create a plan with only Scrap Entry on in the machine's Control Plan
    Given the machine has room for a new production plan
    When User opens the machine's Control Plan
    And User leaves only "Scrap Entry" on in the machine's Control Plan
    Then only "Scrap Entry" should be on in the machine's Control Plan
    When User saves the machine's Control Plan
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "1"
    And the check "Scrap Entry" should be on
    And the plan's Control Plan should not list "In-Process Quality Check"
    And the plan's Control Plan should not list "Rejection Entry"
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "1"
    And the check "Scrap Entry" should be on
    And the plan's Control Plan should not list "In-Process Quality Check"
    And the plan's Control Plan should not list "Rejection Entry"

  @configchange @machinecp @positive @p1
  Scenario: Create a plan with only Scrap Entry on and every Scrap event on
    Given the machine has room for a new production plan
    When User opens the machine's Control Plan
    And User leaves only "Scrap Entry" on in the machine's Control Plan
    And User switches every event of "Scrap Entry" on without Mandate Entry
    Then only "Scrap Entry" should be on in the machine's Control Plan
    And every event of "Scrap Entry" should be on with none mandatory
    When User saves the machine's Control Plan
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "1"
    And the check "Scrap Entry" should be on
    And the plan's Control Plan should not list "In-Process Quality Check"
    And the plan's Control Plan should not list "Rejection Entry"
    When User clicks Done on the Control Plan
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    And User opens the new plan
    And User opens the Control Plan of "10*10 Products" on the view
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "1"
    And the "Entries" section should read "The operator records them on the HMI." with the count "1"
    And the check "Scrap Entry" should be on
    And the plan's Control Plan should not list "In-Process Quality Check"
    And the plan's Control Plan should not list "Rejection Entry"

  # ---------- Negative ----------

  @negative @p1
  Scenario: A Limit equal to the reminder is refused
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User enters "50" as the "Remind At (Pcs)" of "In-Process Quality Check"
    And User enters "50" as the "Limit (Pcs)" of "In-Process Quality Check"
    And User clicks Done on the Control Plan with an invalid value
    Then the "Limit (Pcs)" of "In-Process Quality Check" should show "Above Remind At"
    And the Control Plan screen should be titled "10*10 Products"

  @negative @p1
  Scenario: A Limit below the reminder is refused
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User enters "50" as the "Remind At (Pcs)" of "In-Process Quality Check"
    And User enters "40" as the "Limit (Pcs)" of "In-Process Quality Check"
    And User clicks Done on the Control Plan with an invalid value
    Then the "Limit (Pcs)" of "In-Process Quality Check" should show "Above Remind At"
    And the Control Plan screen should be titled "10*10 Products"

  @negative @p1
  Scenario: Stop Machine at Limit on with an empty Limit is refused
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User clears the "Limit (Pcs)" of "In-Process Quality Check"
    And User clicks Done on the Control Plan with an invalid value
    Then the "Limit (Pcs)" of "In-Process Quality Check" should show "This field is required"
    And the Control Plan screen should be titled "10*10 Products"

  @negative @p1
  Scenario: Rejection Entry with every reason removed cannot be kept
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "Rejection Entry"
    And User opens the reasons of "Rejection Entry"
    And User removes every reason from the reasons popup
    Then the reasons popup should list 0 reasons
    And the reasons popup Submit button should be disabled

  @negative @p1
  Scenario: Scrap Entry with every scrap removed cannot be kept
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "Scrap Entry"
    And User opens the reasons of "Scrap Entry"
    And User removes every reason from the reasons popup
    Then the reasons popup should list 0 reasons
    And the reasons popup Submit button should be disabled

  @negative @p1
  Scenario: A product without rejection reasons cannot be planned
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User removes the product "10*10 Products" from the form
    And User clicks the Add Products "+" button
    And User ticks the product "new 14*34"
    And User clicks Submit on the product sheet
    Then the Control Plan row of "new 14*34" should read "No rejection reasons for this product"
    When User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User clicks Submit on the production plan form
    Then the message "new 14*34 › Rejection Entry: add at least one rejection reason." should be shown
    And the Control Plan screen should be titled "new 14*34"
    When User clicks the Control Plan back arrow
    Then the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @negative @p1
  Scenario: A product without rejection reasons is refused even with Rejection and Scrap Entry off
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User clicks the Add Products "+" button
    And User ticks the product "new 14*34"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "new 14*34"
    Then the check "Rejection Entry" should be off
    And the check "Scrap Entry" should be off
    When User clicks Done on the Control Plan
    And User clicks Submit on the production plan form
    Then the message "new 14*34 › Rejection Entry: add at least one rejection reason." should be shown
    And the Control Plan screen should be titled "new 14*34"

  # ---------- Edge cases ----------

  @configchange @machinecp @edge @p1
  Scenario: A check with every event off still brings its reminder into a new plan
    Given the machine can take a new production plan
    And the Product & PPP reminders of "10*10 Products" are noted
    When User opens the machine's Control Plan
    And User leaves only "Rejection Entry" on in the machine's Control Plan
    And User switches every event of "Rejection Entry" off
    Then every event of "Rejection Entry" should be off
    When User saves the machine's Control Plan
    And User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    Then the Control Plan header should read "Control Plan (Reminder)" with the count "1"
    And the check "Rejection Entry" should show the noted Product & PPP reminders in its fields

  @edge @p1
  Scenario: A product the machine is not subscribed to takes the machine's Control Plan reminders
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User removes the product "10*10 Products" from the form
    And User clicks the Add Products "+" button
    And User ticks the first "Unsubscribed" product
    And User clicks Submit on the product sheet
    And User opens the Control Plan of the ticked product
    Then the check "Rejection Entry" should read "10 pcs" for "Remind At" and "20 pcs" for "Stops At"
    And the check "Scrap Entry" should read "10 pcs" for "Remind At" and "20 pcs" for "Stops At"

  @edge @p1
  Scenario: Done takes an empty Pieces reminder
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User clears the "Remind At (Pcs)" of "In-Process Quality Check"
    And User clicks Done on the Control Plan
    Then the "Add Production Plan" form should be displayed
    When User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    Then the "Remind At (Pcs)" of "In-Process Quality Check" should read ""

  @edge @p1
  Scenario: Image evidence stays on - it cannot be switched off
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    Then the "Image" evidence of "In-Process Quality Check" should be on
    When User taps the "Image" evidence of "In-Process Quality Check"
    Then the "Image" evidence of "In-Process Quality Check" should be on

  @edge @p1
  Scenario: Switching Evidence Required back on offers the Time Limit again
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User switches "Evidence Required" off for "In-Process Quality Check"
    And User switches "Evidence Required" on for "In-Process Quality Check"
    Then the check "In-Process Quality Check" should read "Time Limit (Min)"
    And the evidence Time Limit of "In-Process Quality Check" should read "25"

  @edge @p1
  Scenario: Leaving the Control Plan without Done keeps the inherited values
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And the plan's Control Plan is noted
    And User expands the check "In-Process Quality Check"
    And User enters "45" as the "Remind At (Pcs)" of "In-Process Quality Check"
    And User clicks the Control Plan back arrow
    Then the Confirmation Alert should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User confirms the Confirmation Alert with "Yes, Exit"
    Then the "Add Production Plan" form should be displayed
    When User opens the Control Plan of "10*10 Products"
    Then the plan's Control Plan should read the noted Control Plan

  @edge @p1
  Scenario: The evidence Time Limit wheel stops at 5 and at 30
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User turns the evidence Time Limit of "In-Process Quality Check" past its lowest value
    Then the evidence Time Limit of "In-Process Quality Check" should read "5"
    When User turns the evidence Time Limit of "In-Process Quality Check" past its highest value
    Then the evidence Time Limit of "In-Process Quality Check" should read "30"

  # ---------- Boundary values (BVA) ----------

  @bva @p1
  Scenario: A ninth digit is not taken by the Pieces reminder
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User enters "123456789" as the "Remind At (Pcs)" of "In-Process Quality Check"
    Then the "Remind At (Pcs)" of "In-Process Quality Check" should read "12345678"

  @bva @p1
  Scenario: A decimal point is not taken by the Pieces reminder
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User enters "12.5" as the "Remind At (Pcs)" of "In-Process Quality Check"
    Then the "Remind At (Pcs)" of "In-Process Quality Check" should read "125"

  @bva @p1
  Scenario: A ninth digit is not taken by the Limit
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User opens the Control Plan of "10*10 Products"
    And User expands the check "In-Process Quality Check"
    And User enters "123456789" as the "Limit (Pcs)" of "In-Process Quality Check"
    Then the "Limit (Pcs)" of "In-Process Quality Check" should read "12345678"
