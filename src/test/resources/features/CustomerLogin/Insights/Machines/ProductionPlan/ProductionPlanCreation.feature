# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductionPlanCreation.md
@regression @productionplan @ppcreate
Feature: Create a Production Plan from a machine's information screen (M2) - Insights > Machines

  A production plan (job sheet) is added from the machine's information screen (the "+" menu or the "+" of the
  Production Plan section) or from the dashboard's Plan tab, and read back on the machine view, in the list and
  in its view. At most 10 plans can be open on a machine: when it is full, the oldest New plan that automation
  created is cancelled first.
  Lines marked "# confirm on the first run" hold texts or rules the app has not shown yet.

  Background:
    Given the machine view of "Quick QA APMS Production Machine" is open
    When User scrolls to the machine's Production Plan section
    Then the machine's Production Plan section should read "All production plan on the machine"

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: The Production Plan section shows its six cells and its "+" button
    Then the "New" Production Plan cell should be visible with its count
    And the "In Progress" Production Plan cell should be visible with its count
    And the "On Hold" Production Plan cell should be visible with its count
    And the "Template" Production Plan cell should be visible
    And the "Completed" Production Plan cell should be visible
    And the "Cancelled" Production Plan cell should be visible
    And the Production Plan section "+" button should be visible
    And the machine view "+" button should be visible

  @navigation @p1 @sanity
  Scenario: The machine view "+" lists five options and Production Plan opens the Add Production Plan form
    Given the machine can take a new production plan
    When User clicks the machine view "+" button
    Then the machine view add menu should list in this order:
      | Product         |
      | PPP             |
      | Production Plan |
      | Manual Health   |
      | QR Scan         |
    When User chooses "Production Plan" from the machine view add menu
    Then the "Add Production Plan" form should be displayed
    And the form breadcrumb should read "Machine > Info > Production Plan > Add"
    And the Machine Name should read "Quick QA APMS Production Machine"
    And the Machine Name should not be changeable
    And the "Schedule Start Date *" field should be empty
    And the "Schedule End Date *" field should be empty
    And the "Instruction" field should be empty
    And the form should read "Do you want to save this plan as template?"
    And the template switch should be off
    And the "Template Name *" field should not be visible
    And the "Description *" field should not be visible
    And the Add Products count should read "0"
    And the form should read "Note: Leave the quantity field blank for no target."
    And the production plan Submit button should be visible
    When User clicks the production plan form back arrow
    Then no Confirmation Alert should appear
    And the machine view of "Quick QA APMS Production Machine" should be displayed

  @navigation @p1
  Scenario: The Production Plan section "+" opens the same Add Production Plan form
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    Then the "Add Production Plan" form should be displayed
    And the form breadcrumb should read "Machine > Info > Production Plan > Add"
    And the Machine Name should read "Quick QA APMS Production Machine"
    And the Machine Name should not be changeable
    And the "Schedule Start Date *" field should be empty
    And the "Schedule End Date *" field should be empty
    And the "Instruction" field should be empty
    And the template switch should be off
    And the Add Products count should read "0"
    And the production plan Submit button should be visible
    When User clicks the production plan form back arrow
    Then no Confirmation Alert should appear
    And the machine view of "Quick QA APMS Production Machine" should be displayed

  @navigation @p1
  Scenario: The dashboard Plan tab "+" opens the Add Production Plan form with the machine to choose
    When User clicks the machine view back arrow
    And User clicks on the "Plan" dashboard tab
    Then the Plan dashboard should read "Production Plan"
    When User clicks the Plan dashboard "+" button
    Then the "Add Production Plan" form should be displayed
    And the form breadcrumb should read "Production Plan > Add"
    And the Machine Name should be empty
    When User opens the Machine Name dropdown
    Then the Machine Name dropdown should show a "Search..." field
    And the Machine Name dropdown should list "Quick QA APMS Production Machine"
    When User closes the Machine Name dropdown
    And User clicks the production plan form back arrow
    Then no Confirmation Alert should appear
    And the Plan dashboard should read "Production Plan"

  @navigation @p1
  Scenario: Leaving a form with an Instruction typed closes it without asking - nothing is saved
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User enters "Leave without saving" as the plan Instruction
    And User clicks the production plan form back arrow
    Then no Confirmation Alert should appear
    And the machine view of "Quick QA APMS Production Machine" should be displayed
    And the machine's "New" plan count should equal the noted count

  @navigation @p1
  Scenario: The New cell opens the machine's Production Plan list
    Given the machine's "New" plan count is noted
    And the machine's "In Progress" plan count is noted
    And the machine's "On Hold" plan count is noted
    When User clicks the "New" Production Plan cell
    Then the Production Plan list should be displayed
    And the list breadcrumb should read "Machine > Info > Production Plan"
    And the list should read "All production plan on the machine"
    And the list header count should equal the New, In Progress and On Hold cell counts
    And the list should read "Note: Drag and reorder to prioritize the HMI production plan with the highest priority at the top."
    And every plan card should show a plan number, a status, a Job Schedule and a Job Duartion
    And the number of "New" cards should equal the noted "New" cell count
    And the list should end with "End Of List"

  @navigation @p1
  Scenario: The On Hold cell opens the list with the On Hold plans
    Given the machine's "On Hold" plan count is noted
    When User clicks the "On Hold" Production Plan cell
    Then the Production Plan list should be displayed
    And the number of "On Hold" cards should equal the noted "On Hold" cell count

  @navigation @p1
  Scenario: A New plan opens read-only in View Production Plan
    Given a New production plan created by automation is listed on the machine
    When User clicks the "New" Production Plan cell
    And User opens that plan
    Then the "View Production Plan" screen should be displayed
    And the view breadcrumb should read "Machine > Info > Production Plan > New > View"
    And the view should show that plan's number
    And the view's Machine Name should read "Quick QA APMS Production Machine"
    And the view's Schedule Start Date should not be changeable
    And the view's Schedule End Date should not be changeable
    And the view should show the download and share buttons
    When User clicks the view back arrow
    Then the Production Plan list should be displayed

  # ---------- Positive - every plan is saved and read back on the machine view, in the list and in its view ----------

  @positive @p1
  Scenario: Create a plan with one subscribed product from the Production Plan section "+"
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    Then the Schedule Start Date should read "tomorrow" at "10:00"
    When User picks "tomorrow" at "11:00" as the Schedule End Date
    Then the Schedule End Date should read "tomorrow" at "11:00"
    When User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    Then the "Select Products" sheet should be displayed
    When User ticks the product "10*10 Products"
    Then the "Subscribed" products should read "1 selected"
    When User clicks Submit on the product sheet
    Then the Add Products count should read "1"
    And the product "10*10 Products" should be on the form
    When User enters "100" as the Target Quantity of "10*10 Products"
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    And the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    Then the new plan should be listed as "New" for "tomorrow" at "10:00" with the duration "1h 0s"
    When User opens the new plan
    Then the "View Production Plan" screen should be displayed
    And the view breadcrumb should read "Machine > Info > Production Plan > New > View"
    And the view should show the new plan's number
    And the view's Machine Name should read "Quick QA APMS Production Machine"
    And the view's Schedule Start Date should read "tomorrow" at "10:00"
    And the view's Schedule End Date should read "tomorrow" at "11:00"
    And the view should read "Allocated duration is 1h 0s."
    And the view's Products count should read "1"
    And the view should list the product "10*10 Products" with the Target Quantity "100"
    And the view should show the plan's automation Instruction

  @positive @p1
  Scenario: Create a plan from the machine view "+" menu
    Given the machine has room for a new production plan
    When User clicks the machine view "+" button
    And User chooses "Production Plan" from the machine view add menu
    Then the "Add Production Plan" form should be displayed
    When User picks "tomorrow" at "12:00" as the Schedule Start Date
    And User picks "tomorrow" at "14:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "250" as the Target Quantity of "10*10 Products"
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    And the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    Then the new plan should be listed as "New" for "tomorrow" at "12:00" with the duration "2h 0s"
    When User opens the new plan
    Then the view's Schedule Start Date should read "tomorrow" at "12:00"
    And the view's Schedule End Date should read "tomorrow" at "14:00"
    And the view should read "Allocated duration is 2h 0s."
    And the view should list the product "10*10 Products" with the Target Quantity "250"

  @positive @p1
  Scenario: Create a plan from the dashboard Plan tab after choosing the machine
    Given the machine has room for a new production plan
    When User clicks the machine view back arrow
    And User clicks on the "Plan" dashboard tab
    And User clicks the Plan dashboard "+" button
    Then the "Add Production Plan" form should be displayed
    When User opens the Machine Name dropdown
    And User searches the Machine Name dropdown for "Quick QA APMS"
    Then the Machine Name dropdown should list only "Quick QA APMS Production Machine"
    When User chooses "Quick QA APMS Production Machine" in the Machine Name dropdown
    Then the Machine Name should read "Quick QA APMS Production Machine"
    When User picks "tomorrow" at "15:00" as the Schedule Start Date
    And User picks "tomorrow" at "16:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "75" as the Target Quantity of "10*10 Products"
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    And the Plan dashboard should read "Production Plan"
    # confirm on the first run: the screen a save from the Plan tab returns to
    When User clicks on the "Machines" dashboard tab
    And User opens the machine card of "Quick QA APMS Production Machine"
    And User scrolls to the machine's Production Plan section
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    Then the new plan should be listed as "New" for "tomorrow" at "15:00" with the duration "1h 0s"
    When User opens the new plan
    Then the view's Machine Name should read "Quick QA APMS Production Machine"
    And the view should list the product "10*10 Products" with the Target Quantity "75"

  @positive @p1 @e2e
  Scenario: Create a plan that starts today at the current time and ends tomorrow
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks today at the current time as the Schedule Start Date
    Then the Schedule Start Date should read today at the time it was picked
    When User picks "tomorrow" at "23:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "100" as the Target Quantity of "10*10 Products"
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    Then the new plan should be listed as "New" with its start and the duration between its start and end
    When User opens the new plan
    Then the view's Schedule Start Date should read today at the time it was picked
    And the view's Schedule End Date should read "tomorrow" at "23:00"
    And the view's allocated duration should match its start and end

  @positive @p1
  Scenario: Create a plan a week ahead that runs over two days
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "in 7 days" at "09:00" as the Schedule Start Date
    And User picks "in 8 days" at "17:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "100" as the Target Quantity of "10*10 Products"
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    Then the new plan should be listed as "New" for "in 7 days" at "09:00" with the duration "1d 8h"
    When User opens the new plan
    Then the view's Schedule Start Date should read "in 7 days" at "09:00"
    And the view's Schedule End Date should read "in 8 days" at "17:00"
    And the view should read "Allocated duration is 1d 8h."

  @positive @p1
  Scenario: Create a plan whose Schedule End is one minute after its Schedule Start
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "08:00" as the Schedule Start Date
    And User picks "tomorrow" at "08:01" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    Then the new plan should be listed as "New" for "tomorrow" at "08:00" with the duration "1m 0s"
    When User opens the new plan
    Then the view's Schedule End Date should read "tomorrow" at "08:01"

  @positive @p1
  Scenario: Create a plan with a 250-character Instruction
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a 250-character automation plan Instruction
    Then the plan Instruction should hold 250 characters
    When User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should show the plan's automation Instruction

  @positive @p1
  Scenario: Create a plan with letters, digits and symbols in its Instruction
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters an automation plan Instruction ending in "Run #2 @ 50% - check (A&B), 10/11"
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should show the plan's automation Instruction

  @positive @p1
  Scenario: Save a plan as a template - the plan is New and the template is listed under Template
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User switches the template on
    Then the template switch should be on
    And the "Template Name *" field should be visible
    And the "Description *" field should be visible
    When User enters a new automation Template Name
    And User enters "Template saved by automation" as the template Description
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "100" as the Target Quantity of "10*10 Products"
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    Then the new plan should be listed as "New" for "tomorrow" at "10:00" with the duration "1h 0s"
    When User clicks the list back arrow
    And User clicks the "Template" Production Plan cell
    Then the template list should be displayed
    And the template list should show the new Template Name

  @positive @p1
  Scenario: Save a template with a 50-character name and a 250-character description
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User switches the template on
    And User enters a 50-character automation Template Name
    And User enters a 250-character template Description
    Then the Template Name should hold 50 characters
    And the template Description should hold 250 characters
    When User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    When User clicks the list back arrow
    And User clicks the "Template" Production Plan cell
    Then the template list should show the new Template Name

  @positive @p1
  Scenario: Switching the template off before Submit saves the plan without a template
    Given the machine has room for a new production plan
    And the template list count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User switches the template on
    And User enters a new automation Template Name
    And User switches the template off
    Then the "Template Name *" field should not be visible
    When User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    When User clicks the list back arrow
    And User clicks the "Template" Production Plan cell
    Then the template list count should equal the noted count
    And the template list should not show the typed Template Name

  @positive @p1
  Scenario: Create a plan with no Target Quantity - the product has no target
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    Then the Target Quantity of "10*10 Products" should be empty
    When User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should list the product "10*10 Products" with the Target Quantity "0"

  @positive @p1
  Scenario: Create a plan with an eight-digit Target Quantity
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "99999999" as the Target Quantity of "10*10 Products"
    Then the Target Quantity of "10*10 Products" should read "99999999"
    When User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should list the product "10*10 Products" with the Target Quantity "99999999"

  @positive @p1
  Scenario: Create a plan with a decimal Target Quantity - the Nos product keeps the whole number
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "12345.67" as the Target Quantity of "10*10 Products"
    Then the Target Quantity of "10*10 Products" should read "12345.67"
    When User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should list the product "10*10 Products" with the Target Quantity "12345"

  @positive @p1
  Scenario: Create a plan with a 250-character product Instruction
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters a 250-character Instruction for "10*10 Products"
    Then the Instruction of "10*10 Products" should hold 250 characters
    When User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should show the Instruction typed for "10*10 Products"

  @positive @p1
  Scenario: Create a plan with two subscribed products, each with its own target
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "12:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User ticks the product "20*20 Products"
    Then the "Subscribed" products should read "2 selected"
    When User clicks Submit on the product sheet
    Then the Add Products count should read "2"
    And the product "10*10 Products" should be on the form
    And the product "20*20 Products" should be on the form
    When User enters "100" as the Target Quantity of "10*10 Products"
    And User enters "200" as the Target Quantity of "20*20 Products"
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view's Products count should read "2"
    And the view should list the product "10*10 Products" with the Target Quantity "100"
    And the view should list the product "20*20 Products" with the Target Quantity "200"

  @positive @p1
  Scenario: Create a plan for a product the machine is not subscribed to
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the first "Unsubscribed" product
    Then the "Unsubscribed" products should read "1 selected"
    When User clicks Submit on the product sheet
    Then the Add Products count should read "1"
    And the ticked product should be on the form
    When User enters "100" as the Target Quantity of the ticked product
    And User opens the Control Plan of the ticked product
    Then the check "Rejection Entry" should read "0" "Reasons", "10 pcs" "Remind At" and "20 pcs" "Stops At"
    And the check "Scrap Entry" should read "0" "Scraps", "10 pcs" "Remind At" and "20 pcs" "Stops At"
    When User expands the check "Rejection Entry"
    And User opens the reasons of "Rejection Entry"
    And User clicks the reasons popup "+" button
    And User ticks the first reason not yet listed
    And User clicks Submit on the reasons sheet
    And User clicks Submit on the reasons popup
    And User expands the check "Scrap Entry"
    And User opens the reasons of "Scrap Entry"
    And User clicks the reasons popup "+" button
    And User ticks the first reason not yet listed
    And User clicks Submit on the reasons sheet
    And User clicks Submit on the reasons popup
    And User clicks Done on the Control Plan
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should list the ticked product with the Target Quantity "100"

  @positive @p1
  Scenario: Create a product from the product sheet's "+" - it comes back ticked and the plan is saved with it
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User clicks the product sheet "+" button
    Then the "Add New Product" popup should be displayed
    And the "Product Name *" field of the new product should be visible
    And the "Product UOM *" field of the new product should be visible
    And the "Conversion Value *" field of the new product should be visible
    And the "Conversion UOM *" field of the new product should be visible
    When User enters a new automation Product Name
    And User chooses "Nos" as the new product's Product UOM
    And User enters "1" as the new product's Conversion Value
    And User chooses "Nos" as the new product's Conversion UOM
    And User clicks Submit on the Add New Product popup
    Then the "Select Products" sheet should be displayed
    And the new product should be ticked in the product sheet
    When User clicks Submit on the product sheet
    Then the new product should be on the form
    When User enters "50" as the Target Quantity of the new product
    And User opens the Control Plan of the new product
    And User expands the check "Rejection Entry"
    And User opens the reasons of "Rejection Entry"
    And User clicks the reasons popup "+" button
    And User ticks the first reason not yet listed
    And User clicks Submit on the reasons sheet
    And User clicks Submit on the reasons popup
    And User expands the check "Scrap Entry"
    And User opens the reasons of "Scrap Entry"
    And User clicks the reasons popup "+" button
    And User ticks the first reason not yet listed
    And User clicks Submit on the reasons sheet
    And User clicks Submit on the reasons popup
    And User clicks Done on the Control Plan
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should list the new product with the Target Quantity "50"

  @positive @p1
  Scenario: Create a plan with one raw material, its Serial No and Quantity
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "100" as the Target Quantity of "10*10 Products"
    And User clicks the Raw Materials "+" of "10*10 Products"
    Then the "Raw Material List" sheet should be displayed
    When User ticks the first raw material
    Then the raw material sheet should read "1 selected"
    And the ticked raw material's quantity should read "1"
    When User clicks Submit on the raw material sheet
    Then the Raw Materials count of "10*10 Products" should read "1"
    And the ticked raw material should show 1 Serial No and Quantity row
    And Quantity 1 of the ticked raw material should read "0.0"
    When User enters "AUTO-SN-1" as Serial No 1 of the ticked raw material
    And User enters "1000" as Quantity 1 of the ticked raw material
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view's Raw Materials count of "10*10 Products" should read "1"
    And the view should list the ticked raw material with Serial No "AUTO-SN-1" and Quantity "1000.0"

  @positive @p1
  Scenario: A raw material quantity of 2 gives two Serial No rows and both are saved
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User raises the ticked raw material's quantity to 2
    Then the ticked raw material's quantity should read "2"
    When User clicks Submit on the raw material sheet
    Then the ticked raw material should show 2 Serial No and Quantity rows
    When User enters "AUTO-SN-1" as Serial No 1 of the ticked raw material
    And User enters "10" as Quantity 1 of the ticked raw material
    And User enters "AUTO-SN-2" as Serial No 2 of the ticked raw material
    And User enters "20" as Quantity 2 of the ticked raw material
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should list the ticked raw material with Serial No "AUTO-SN-1" and Quantity "10.0"
    And the view should list the ticked raw material with Serial No "AUTO-SN-2" and Quantity "20.0"

  @positive @p1
  Scenario: Create a plan with every raw material of the product chosen by Select All
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User notes the raw materials in the sheet
    And User clicks "Select All" on the raw material sheet
    Then the raw material sheet should read every noted raw material as selected
    And the raw material sheet button should read "Deselect All"
    When User clicks Submit on the raw material sheet
    Then the Raw Materials count of "10*10 Products" should equal the noted raw material count
    When User enters "AUTO-SN" serial numbers and "5" quantities for every raw material of "10*10 Products"
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view's Raw Materials count of "10*10 Products" should equal the noted raw material count

  @positive @p1
  Scenario: Create a plan with an eight-digit raw material Quantity
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "AUTO-SN-8D" as Serial No 1 of the ticked raw material
    And User enters "99999999" as Quantity 1 of the ticked raw material
    Then Quantity 1 of the ticked raw material should read "99999999"
    When User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should list the ticked raw material with Serial No "AUTO-SN-8D" and Quantity "99999999.0"

  @positive @p1
  Scenario: Create a plan with a decimal raw material Quantity of five digits before the point
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "AUTO-SN-DEC" as Serial No 1 of the ticked raw material
    And User enters "12345.67" as Quantity 1 of the ticked raw material
    Then Quantity 1 of the ticked raw material should read "12345.67"
    When User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should list the ticked raw material with Serial No "AUTO-SN-DEC" and Quantity "12345.67"

  @positive @p1
  Scenario: Create a plan with a raw material whose Serial No mixes letters, digits and symbols
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "SN/2026-11#A&B_01" as Serial No 1 of the ticked raw material
    And User enters "5" as Quantity 1 of the ticked raw material
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should list the ticked raw material with Serial No "SN/2026-11#A&B_01" and Quantity "5.0"

  @needsdata @positive @p1
  Scenario: Create a plan with a raw material PDF attached
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "AUTO-SN-PDF" as Serial No 1 of the ticked raw material
    And User enters "10" as Quantity 1 of the ticked raw material
    And User uploads "pp-rm-1mb.pdf" for the ticked raw material
    Then the ticked raw material should show its PDF attached
    When User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should show a PDF for the ticked raw material

  @needsdata @positive @p1
  Scenario: Create a plan with a raw material PDF of exactly 25 MB
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "AUTO-SN-25MB" as Serial No 1 of the ticked raw material
    And User enters "10" as Quantity 1 of the ticked raw material
    And User uploads "pp-rm-25mb.pdf" for the ticked raw material
    Then the ticked raw material should show its PDF attached
    When User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view should show a PDF for the ticked raw material

  @positive @p1
  Scenario: Closing the raw material sheet without a choice still saves the plan without raw materials
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    Then the "Raw Material List" sheet should be displayed
    When User closes the raw material sheet
    Then the Raw Materials count of "10*10 Products" should read "0"
    When User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And User opens the new plan
    Then the view's Raw Materials count of "10*10 Products" should read "0"

  @positive @p1
  Scenario: Create a plan with every field filled - two products, raw materials and instructions
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "09:00" as the Schedule Start Date
    And User picks "tomorrow" at "17:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User ticks the product "20*20 Products"
    And User clicks Submit on the product sheet
    And User enters "500" as the Target Quantity of "10*10 Products"
    And User enters "First product instruction" as the Instruction of "10*10 Products"
    And User enters "750" as the Target Quantity of "20*20 Products"
    And User enters "Second product instruction" as the Instruction of "20*20 Products"
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "AUTO-SN-ALL" as Serial No 1 of the ticked raw material
    And User enters "250" as Quantity 1 of the ticked raw material
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    Then the new plan should be listed as "New" for "tomorrow" at "09:00" with the duration "8h 0s"
    When User opens the new plan
    Then the view's Schedule Start Date should read "tomorrow" at "09:00"
    And the view's Schedule End Date should read "tomorrow" at "17:00"
    And the view should read "Allocated duration is 8h 0s."
    And the view's Products count should read "2"
    And the view should list the product "10*10 Products" with the Target Quantity "500"
    And the view should list the product "20*20 Products" with the Target Quantity "750"
    And the view should list the ticked raw material with Serial No "AUTO-SN-ALL" and Quantity "250.0"
    And the view should show the plan's automation Instruction

  @positive @p1
  Scenario: Create a template plan with every template field filled - two products, targets and instructions
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "09:00" as the Schedule Start Date
    And User picks "tomorrow" at "17:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User switches the template on
    And User enters a new automation Template Name
    And User enters "Every field filled by automation" as the template Description
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User ticks the product "20*20 Products"
    And User clicks Submit on the product sheet
    And User enters "500" as the Target Quantity of "10*10 Products"
    And User enters "First product instruction" as the Instruction of "10*10 Products"
    And User enters "750" as the Target Quantity of "20*20 Products"
    And User enters "Second product instruction" as the Instruction of "20*20 Products"
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    Then the new plan should be listed as "New" for "tomorrow" at "09:00" with the duration "8h 0s"
    When User opens the new plan
    Then the view's Schedule Start Date should read "tomorrow" at "09:00"
    And the view's Schedule End Date should read "tomorrow" at "17:00"
    And the view should read "Allocated duration is 8h 0s."
    And the view's Products count should read "2"
    And the view should list the product "10*10 Products" with the Target Quantity "500"
    And the view should list the product "20*20 Products" with the Target Quantity "750"
    And the view should show the plan's automation Instruction
    When User clicks the view back arrow
    And User clicks the list back arrow
    And User clicks the "Template" Production Plan cell
    Then the template list should show the new Template Name

  @positive @p1
  Scenario: A plan saved at the 10-plan limit after a New automation plan is cancelled
    Given the machine has exactly 10 production plans, one of them a New plan created by automation
    When User clicks the "New" Production Plan cell
    And User swipes the oldest New automation plan left
    And User clicks the plan's "Cancel" action
    Then the "Cancel Record" popup should be displayed
    And the cancel popup should show the plan's number
    And the cancel popup should read "Are you sure you want to cancel this record?"
    And the cancel popup should read "Please provide a reason for cancellation and confirm your action"
    When User enters "Cancelled by automation to free a slot" as the cancel reason
    And User clicks "Yes, Cancel" on the cancel popup
    Then the cancelled plan should no longer be listed
    And the list header count should read "9"
    When User clicks the list back arrow
    And User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then the list header count should read "10"
    And the new plan should be listed as "New" for "tomorrow" at "10:00" with the duration "1h 0s"

  # ---------- Negative - nothing is saved ----------

  @negative @p1
  Scenario: Submit an empty form from the machine view - both dates are required and nothing is saved
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User clicks Submit on the production plan form
    Then the "Schedule Start Date *" field should show "Date is required"
    And the "Schedule End Date *" field should show "Date is required"
    And the Add Products count should read "0"
    And the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @negative @p1
  Scenario: Submit an empty form from the Plan tab - the Machine Name is required too
    When User clicks the machine view back arrow
    And User clicks on the "Plan" dashboard tab
    And User clicks the Plan dashboard "+" button
    And User clicks Submit on the production plan form
    Then the Machine Name should show "This field is required"
    And the "Schedule Start Date *" field should show "Date is required"
    And the "Schedule End Date *" field should show "Date is required"
    And the "Add Production Plan" form should be displayed

  @negative @p1
  Scenario: A plan without a product is not saved
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks Submit on the production plan form
    Then the message "Please add a product." should be shown
    And the "Add Production Plan" form should be displayed
    And the Add Products count should read "0"
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @negative @p1
  Scenario: A plan without a Schedule Start Date is not saved
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the "Schedule Start Date *" field should show "Date is required"
    And the "Schedule End Date *" field should not show an error
    And the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @negative @p1
  Scenario: A plan without a Schedule End Date is not saved
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the "Schedule End Date *" field should show "Date is required"
    And the "Schedule Start Date *" field should not show an error
    And the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @negative @p1
  Scenario: A Schedule End earlier than the Schedule Start is refused
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "11:00" as the Schedule Start Date
    And User picks "tomorrow" at "10:00" as the Schedule End Date
    Then the "Schedule End Date *" field should be empty
    When User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the "Schedule End Date *" field should show "Date is required"
    And the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @negative @p1
  Scenario: A Schedule Start earlier today than the current time is refused
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User opens the Schedule Start Date calendar
    And User picks today in the calendar
    And User sets the clock to one hour before the current time
    Then the Schedule Start Date should not be set to a time before now

  @negative @p1
  Scenario: Template switched on with an empty Template Name and Description is not saved
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User switches the template on
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the "Template Name *" field should show "This field is required"
    And the "Description *" field should show "This field is required"
    And the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @negative @p1
  Scenario: Template with a name but no Description is not saved
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User switches the template on
    And User enters a new automation Template Name
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the "Description *" field should show "This field is required"
    And the "Template Name *" field should not show an error
    And the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @negative @p1
  Scenario: A raw material without its Serial No is not saved
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "10" as Quantity 1 of the ticked raw material
    And User clicks Submit on the production plan form
    Then Serial No 1 of the ticked raw material should show "This field is required"
    And the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @negative @p1
  Scenario: The second Serial No row left empty stops the plan
    Given the machine can take a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User raises the ticked raw material's quantity to 2
    And User clicks Submit on the raw material sheet
    And User enters "AUTO-SN-1" as Serial No 1 of the ticked raw material
    And User enters "10" as Quantity 1 of the ticked raw material
    And User enters "10" as Quantity 2 of the ticked raw material
    And User clicks Submit on the production plan form
    Then Serial No 2 of the ticked raw material should show "This field is required"
    And Serial No 1 of the ticked raw material should not show an error
    And the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    Then the machine's "New" plan count should equal the noted count

  @needsdata @negative @p1
  Scenario: A raw material file that is not a PDF is refused
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User opens the PDF picker for the ticked raw material
    Then the file picker should not offer "pp-rm-sheet.xlsx"
    When User picks "pp-rm-1mb.pdf" in the file picker
    Then the ticked raw material should show its PDF attached

  @needsdata @negative @p1
  Scenario: A raw material PDF over 25 MB is refused
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User uploads "pp-rm-26mb.pdf" for the ticked raw material
    Then the message "File size should not exceed 25 MB" should be shown
    # confirm on the first run: the size message
    And the ticked raw material should show no PDF attached

  @negative @p1
  Scenario: A new plan is refused while 10 plans are open on the machine
    Given the machine has exactly 10 production plans
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button while 10 plans are open
    Then the plan limit message "Quick QA APMS Production Machine reached 10 records. Complete the on-hold record to add more." should be shown
    And the Add Production Plan form should not open
    When User clicks the machine view "+" button
    And User chooses "Production Plan" from the machine view add menu while 10 plans are open
    Then the plan limit message "Quick QA APMS Production Machine reached 10 records. Complete the on-hold record to add more." should be shown
    And the Add Production Plan form should not open
    And the machine's "New" plan count should equal the noted count
    When User clicks the "New" Production Plan cell
    Then the list header count should read "10"

  # ---------- Edge cases ----------

  @edge @p1
  Scenario: Select All puts every subscribed product on the form
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User notes the "Subscribed" product count
    And User clicks "Select All" for the "Subscribed" products
    Then the "Subscribed" products should read every noted product as selected
    When User clicks Submit on the product sheet
    Then the Add Products count should equal the noted "Subscribed" product count
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear

  @edge @p1
  Scenario: Days before today cannot be picked for the Schedule Start Date
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User opens the Schedule Start Date calendar
    Then the calendar should show today selected
    And every day before today in the calendar should be disabled
    And today and every later day of this month should be enabled
    And the calendar's "Previous month" button should be disabled
    When User cancels the calendar
    Then the "Schedule Start Date *" field should be empty

  @edge @p1
  Scenario: Days before today cannot be picked for the Schedule End Date
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User opens the Schedule End Date calendar
    Then the calendar should show today selected
    And every day before today in the calendar should be disabled
    And today and every later day of this month should be enabled
    And the calendar's "Previous month" button should be disabled
    When User cancels the calendar
    Then the "Schedule End Date *" field should be empty

  @edge @p1
  Scenario: Days before the Schedule Start cannot be picked for the Schedule End Date
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "in 2 days" at "10:00" as the Schedule Start Date
    And User opens the Schedule End Date calendar
    Then every day before "in 2 days" in the calendar should be disabled
    When User cancels the calendar
    Then the "Schedule End Date *" field should be empty

  @edge @p1
  Scenario: A Schedule End equal to the Schedule Start is saved with a 0s duration
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "10:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And the new plan should be listed as "New" for "tomorrow" at "10:00" with the duration "0s"

  @edge @p1
  Scenario: The Machine Name cannot be changed on a form opened from the machine view
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User taps the Machine Name
    Then no Machine Name dropdown should open
    And the Machine Name should read "Quick QA APMS Production Machine"

  @edge @p1
  Scenario: Switching the template on takes Raw Materials off the product cards
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    Then the product "10*10 Products" should offer Raw Materials
    When User switches the template on
    Then the product "10*10 Products" should not offer Raw Materials
    When User switches the template off
    Then the product "10*10 Products" should offer Raw Materials

  @edge @p1
  Scenario: Switching the template off and on again brings back the name typed earlier
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User switches the template on
    And User enters "Short lived template" as the Template Name
    And User switches the template off
    Then the "Template Name *" field should not be visible
    When User switches the template on
    Then the "Template Name *" field should be visible
    And the Template Name should read "Short lived template"

  @edge @p1
  Scenario: The product sheet lists subscribed and unsubscribed products and Submit waits for a choice
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    Then the "Select Products" sheet should be displayed
    And the product sheet should show a "Search" field
    And the product sheet should show the "Subscribed" group with its count
    And the product sheet should show the "Unsubscribed" group with its count
    And the "Subscribed" products should read "0 selected"
    And the product sheet Submit button should be disabled
    When User ticks the product "10*10 Products"
    Then the product sheet Submit button should be enabled

  @edge @p1
  Scenario: Unticking the only ticked product disables the product sheet Submit again
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User unticks the product "10*10 Products"
    Then the "Subscribed" products should read "0 selected"
    And the product sheet Submit button should be disabled

  @edge @p1
  Scenario: Searching the product sheet shows only the matching products
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User searches the product sheet for "10*10"
    Then the product sheet should list only "10*10 Products"
    When User clears the product sheet search
    Then the product sheet should list "20*20 Products"

  @edge @p1
  Scenario: A product already on the form is left out when the sheet is opened again
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Add Products "+" button
    Then the product sheet should not list "10*10 Products"
    And the "Subscribed" products should read "0 selected"

  @edge @p1
  Scenario: Closing the Add New Product popup with its X adds no product
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User notes the "Subscribed" product count
    And User clicks the product sheet "+" button
    Then the "Add New Product" popup should be displayed
    When User enters "Never saved product" as the new product's Product Name
    And User closes the Add New Product popup with its X
    Then the "Select Products" sheet should be displayed
    And the "Subscribed" product count should equal the noted count
    And the product sheet should not list "Never saved product"

  @edge @p1
  Scenario: The Add New Product popup keeps the Product Creation rules - an empty Submit is refused
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User clicks the product sheet "+" button
    And User clears the new product's Conversion Value
    And User clicks Submit on the Add New Product popup
    Then the new product's "Product Name *" field should show "This field is required"
    And the new product's "Conversion Value *" field should show "This field is required"
    And the "Add New Product" popup should be displayed

  @edge @p1
  Scenario: Removing a product with its X takes it off the form
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User ticks the product "20*20 Products"
    And User clicks Submit on the product sheet
    Then the Add Products count should read "2"
    When User removes the product "20*20 Products" from the form
    Then the Add Products count should read "1"
    And the product "20*20 Products" should not be on the form
    And the product "10*10 Products" should be on the form

  @edge @p1
  Scenario: Removing a raw material row takes it off the product
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User raises the ticked raw material's quantity to 2
    And User clicks Submit on the raw material sheet
    Then the ticked raw material should show 2 Serial No and Quantity rows
    When User removes Serial No row 2 of the ticked raw material
    Then the ticked raw material should show 1 Serial No and Quantity row

  @edge @p1
  Scenario: The raw material sheet's Select All, Deselect All and Clear
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User notes the raw materials in the sheet
    And User clicks "Select All" on the raw material sheet
    Then the raw material sheet should read every noted raw material as selected
    And the raw material sheet button should read "Deselect All"
    When User clicks "Deselect All" on the raw material sheet
    Then no raw material should be ticked
    And the raw material sheet button should read "Select All"
    When User ticks the first raw material
    And User clicks "Clear" on the raw material sheet
    Then no raw material should be ticked

  @edge @p1
  Scenario: Lowering a raw material quantity below 1 unticks it
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    Then the ticked raw material's quantity should read "1"
    When User lowers the ticked raw material's quantity once
    Then no raw material should be ticked

  @edge @p1
  Scenario: Searching the raw material sheet shows only the matching raw material
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User notes the raw materials in the sheet
    And User searches the raw material sheet for the first noted raw material
    Then the raw material sheet should list only the first noted raw material

  @edge @p1
  Scenario: Letters cannot be typed into the Target Quantity
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "12ab3" as the Target Quantity of "10*10 Products"
    Then the Target Quantity of "10*10 Products" should read "123"

  @edge @p1
  Scenario: Letters cannot be typed into a raw material Quantity
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "4x5y" as Quantity 1 of the ticked raw material
    Then Quantity 1 of the ticked raw material should read "45"

  @edge @p1
  Scenario: A Target Quantity with two decimal points is not saved
    Given the machine has room for a new production plan
    And the machine's "New" plan count is noted
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "12.3.4" as the Target Quantity of "10*10 Products"
    Then the Target Quantity of "10*10 Products" should read "12.3.4"
    When User clicks Submit on the production plan form
    Then the "Add Production Plan" form should be displayed
    When User clicks the production plan form back arrow
    And no Confirmation Alert should appear
    And User clicks the "New" Production Plan cell
    Then the list should show as many "New" plans as the noted "New" cell count

  @edge @p1
  Scenario: Submitting twice quickly saves one plan
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form twice quickly
    Then the message "Record created successfully" should be shown
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed

  @edge @p1
  Scenario: A new plan is counted under the New cell once the New list has been opened
    Given the machine has room for a new production plan
    When User clicks the Production Plan section "+" button
    And User picks "tomorrow" at "10:00" as the Schedule Start Date
    And User picks "tomorrow" at "11:00" as the Schedule End Date
    And User enters a new automation plan Instruction
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks Submit on the production plan form
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User clicks the "New" Production Plan cell
    Then exactly one new plan should be listed
    And the "New" plans in the list are noted
    When User clicks the list back arrow
    Then the machine's "New" plan count should match the noted list within 10 seconds without a refresh

  # ---------- Boundary values (BVA) ----------

  @bva @p1
  Scenario: The plan Instruction stops at 250 characters
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User enters a 251-character automation plan Instruction
    Then the plan Instruction should hold 250 characters

  @bva @p1
  Scenario: The Template Name stops at 50 characters
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User switches the template on
    And User enters a 51-character automation Template Name
    Then the Template Name should hold 50 characters

  @bva @p1
  Scenario: The template Description stops at 250 characters
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User switches the template on
    And User enters a 251-character template Description
    Then the template Description should hold 250 characters

  @bva @p1
  Scenario: The product Instruction stops at 250 characters
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters a 251-character Instruction for "10*10 Products"
    Then the Instruction of "10*10 Products" should hold 250 characters

  @bva @p1
  Scenario: A ninth digit is not taken by the Target Quantity
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "123456789" as the Target Quantity of "10*10 Products"
    Then the Target Quantity of "10*10 Products" should read "12345678"

  @bva @p1
  Scenario: A sixth digit before the decimal point is taken by the Target Quantity
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User enters "123456.7" as the Target Quantity of "10*10 Products"
    Then the Target Quantity of "10*10 Products" should read "123456.7"

  @bva @p1
  Scenario: A ninth digit is not taken by a raw material Quantity
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "123456789" as Quantity 1 of the ticked raw material
    Then Quantity 1 of the ticked raw material should read "12345678"

  @bva @p1
  Scenario: A sixth digit before the decimal point is taken by a raw material Quantity
    Given the machine can take a new production plan
    When User clicks the Production Plan section "+" button
    And User clicks the Add Products "+" button
    And User ticks the product "10*10 Products"
    And User clicks Submit on the product sheet
    And User clicks the Raw Materials "+" of "10*10 Products"
    And User ticks the first raw material
    And User clicks Submit on the raw material sheet
    And User enters "123456.7" as Quantity 1 of the ticked raw material
    Then Quantity 1 of the ticked raw material should read "123456.7"

