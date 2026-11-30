# Notes for this feature (app facts, defects, history): docs/feature-notes/MachineCreation.md
@regression @create
Feature: Create Machine via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature


  # ---------- Navigation - open Add New Machine ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Machines list screen
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Machine" section is displayed
    When User clicks on "Machines" feature
    Then verify user navigates to "Machines" list screen

  @navigation @p1 @sanity
  Scenario: Open Add New Machine screen and verify common fields
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    And Machine Name field should be visible
    And Location field should be visible
    And Machine Code field should be visible
    And Machine Brand dropdown should be visible
    And Machine Type dropdown should be visible
    And Machine License Type dropdown should be visible
    And IoT Device Type dropdown should be visible
    And Submit button should be visible in Add New Machine screen
    When User clicks back arrow in Add New Machine screen
    Then Machine should be navigate into "Machines" list


  # ---------- Positive - successful creation per license type ----------

  @regression @positive @p1 @smoke @sanity
  Scenario: Create Machine successfully with Maintenance license type
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Maintenance" license type
    Then shift count in form should be 2
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p1 @sanity
  Scenario: Create Machine successfully with Production license type using defaults
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    Then shift count in form should be 2
    And "Timeout Duration" should be visible on the form
    And "Idle Timeout Duration" should be visible on the form
    And "Login Type" should be visible on the form
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p1
  Scenario: Create Machine successfully with Monitor license type
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Monitor" license type
    Then shift count in form should be 2
    And "Default Operator" should be visible on the form
    When User selects default Operator
    Then default Operator should be selected
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p1
  Scenario: Create Machine with optional Location and Code (Production)
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User enters Location
    And User enters Machine Code
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p1
  Scenario: Create Machine with all optional fields (Brand, Type, IoT) and Production
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User enters Location
    And User enters Machine Code
    And User selects Machine Brand
    Then Machine Brand should be selected
    When User selects Machine Type
    Then Machine Type should be selected
    When User selects "Production" license type
    And User selects IoT Device Type
    Then IoT Device Type should be selected
    And User adds 2 non-overlapping shifts
    And User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p1
  Scenario: Create Production machine fully configuring every section
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User enters Location
    And User enters Machine Code
    And User selects Machine Brand
    Then Machine Brand should be selected
    When User selects Machine Type
    Then Machine Type should be selected
    When User selects "Production" license type
    Then "Production" license type should be selected
    When User selects IoT Device Type
    Then IoT Device Type should be selected
    When User adds 2 non-overlapping shifts
    Then shift count in form should be 2
    When User enables "Enable Authorization Feature"
    Then "Downtime (Days)" should be visible on the form
    When User enters 25 in Downtime Days field
    And User selects "Password" HMI Login Type
    Then HMI Login Type should show "Password"
    When User enables "Machine Operated By Team"
    And User sets "Manual Health Reminder (Hrs)" to 12
    Then "Manual Health Reminder (Hrs)" value should be 12
    When User enables "Enable Maintenance"
    And User enables "Maintenance Login"
    And User enables "Enable Production Plan"
    And User enables "Stop Machine on Target Quantity"
    Then "Target Stop Threshold (%)" should be visible on the form
    And "Target Quantity Tolerance (%)" should be visible on the form
    When User sets "Target Stop Threshold (%)" to 50
    Then "Target Stop Threshold (%)" value should be 50
    When User sets "Target Quantity Tolerance (%)" to 5
    Then "Target Quantity Tolerance (%)" value should be 5
    When User enables "Raw Material Entry"
    And User enables "HMI Raw Material Entry"
    And User enables "Raw Material Load Interlock"
    Then "Raw Material Load Alert" should be visible on the form
    When User sets "Raw Material Load Alert" to 70
    Then "Raw Material Load Alert" value should be 70
    When User enables "Image Require for Stop Reason"
    Then "Reason Image Upload Timer (Min)" should be visible on the form
    When User sets "Reason Image Upload Timer (Min)" to 30
    Then "Reason Image Upload Timer (Min)" value should be 30
    When User sets "Idle Timeout Duration" duration to 0 hour 5 minute 0 second
    And User sets "Timeout Duration" duration to 0 hour 1 minute 0 second
    And User sets "Machine Offline Timeout (Days)" to 7
    Then "Machine Offline Timeout (Days)" value should be 7
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Create Monitor machine with default machine status and reason
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Monitor" license type
    And User selects default Operator
    And User toggles "Default Machine Status"
    Then "Default Reason" should be visible on the form
    When User selects default Reason
    Then default Reason should be selected
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Machine License Type dropdown ----------

  @regression @positive @p1
  Scenario: Machine License Type dropdown shows all three options
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User opens Machine License Type dropdown
    Then License Type options should be displayed
    When User dismisses the dropdown menu
    Then Machine should remain on Add New Machine screen
    When User clicks back arrow in Add New Machine screen
    Then Machine should be navigate into "Machines" list

  @regression @positive @p2
  Scenario Outline: Select <license> license type updates the field
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User selects "<license>" license type
    Then "<license>" license type should be selected
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

    Examples:
      | license     |
      | Production  |
      | Monitor     |
      | Maintenance |

  @regression @positive @p2
  Scenario: Switching license type swaps the license-specific fields
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    Then "Timeout Duration" should be visible on the form
    When User selects "Monitor" license type
    Then "Default Operator" should be visible on the form
    And "Timeout Duration" should not be visible on the form
    When User selects "Maintenance" license type
    Then "Default Operator" should not be visible on the form
    And "Timeout Duration" should not be visible on the form
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Production license - field visibility ----------

  @regression @positive @p2
  Scenario: Production license reveals all its license-specific fields
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    Then "Enable Authorization Feature" should be visible on the form
    When User enables "Enable Authorization Feature"
    And User enables "Stop Machine on Target Quantity"
    And User enables "Raw Material Entry"
    And User enables "Raw Material Load Interlock"
    And User enables "Image Require for Stop Reason"
    Then "Downtime (Days)" should be visible on the form
    And "Login Type" should be visible on the form
    And "Machine Operated By Team" should be visible on the form
    And "Manual Health Reminder (Hrs)" should be visible on the form
    And "Enable Maintenance" should be visible on the form
    And "Maintenance Login" should be visible on the form
    And "Enable Production Plan" should be visible on the form
    And "Stop Machine on Target Quantity" should be visible on the form
    And "Target Stop Threshold (%)" should be visible on the form
    And "Target Quantity Tolerance (%)" should be visible on the form
    And "Control Plan" should be visible on the form
    And "Raw Material Entry" should be visible on the form
    And "HMI Raw Material Entry" should be visible on the form
    And "Raw Material Load Interlock" should be visible on the form
    And "Raw Material Load Alert" should be visible on the form
    And "Image Require for Stop Reason" should be visible on the form
    And "Reason Image Upload Timer (Min)" should be visible on the form
    And "Idle Timeout Duration" should be visible on the form
    And "Timeout Duration" should be visible on the form
    And "Machine Offline Timeout (Days)" should be visible on the form
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Production - section layout ----------

  @regression @positive @p2
  Scenario: Production form groups its settings into labelled sections
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    Then "Access & General" section should be visible on the form
    And "Health" section should be visible on the form
    And "Maintenance" section should be visible on the form
    And "Production" section should be visible on the form
    And "Control Plan" section should be visible on the form
    And "Raw Material" section should be visible on the form
    And "Stoppage & Reasons" section should be visible on the form
    And "Timeout" section should be visible on the form
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @negative @p2
  Scenario: Production form no longer offers the Quality and Setup settings
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User selects "Production" license type
    Then no caption on the whole form should be one of:
      | Quality                          |
      | Setup                            |
      | Quality Approval (QA)            |
      | Stop Machine Without QA Image    |
      | Stoppage Timer (Min)             |
      | Setup Approval                   |
      | Image Require for Setup Approval |
      | Setup Image Upload Timer (Min)   |
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  # ---------- Production - Access & General: Machine Operated By Team ----------

  @regression @positive @p2
  Scenario: Create Production machine operated by a team
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Machine Operated By Team"
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Production - Stop Machine on Target Quantity and its target % fields ----------

  @regression @positive @p2
  Scenario: Stop Machine on Target Quantity reveals and hides the target percentage fields
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Stop Machine on Target Quantity"
    Then "Stop Machine on Target Quantity" should be enabled
    And "Target Stop Threshold (%)" should be visible on the form
    And "Target Quantity Tolerance (%)" should be visible on the form
    When User sets "Target Stop Threshold (%)" to 80
    And User sets "Target Quantity Tolerance (%)" to 20
    And User disables "Stop Machine on Target Quantity"
    Then "Stop Machine on Target Quantity" should be disabled
    And "Target Stop Threshold (%)" should not be visible on the form
    And "Target Quantity Tolerance (%)" should not be visible on the form
    When User enables "Stop Machine on Target Quantity"
    Then "Target Stop Threshold (%)" should be visible on the form
    And "Target Quantity Tolerance (%)" should be visible on the form
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Target Stop Threshold (%) accepts its full 50 to 100 range
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Stop Machine on Target Quantity"
    Then "Target Stop Threshold (%)" should be visible on the form
    When User sets "Target Stop Threshold (%)" to 50
    Then "Target Stop Threshold (%)" value should be 50
    When User sets "Target Stop Threshold (%)" to 100
    Then "Target Stop Threshold (%)" value should be 100
    When User sets "Target Stop Threshold (%)" to 75
    Then "Target Stop Threshold (%)" value should be 75
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Target Quantity Tolerance (%) accepts its full 0 to 30 range
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Stop Machine on Target Quantity"
    Then "Target Quantity Tolerance (%)" should be visible on the form
    When User sets "Target Quantity Tolerance (%)" to 0
    Then "Target Quantity Tolerance (%)" value should be 0
    When User sets "Target Quantity Tolerance (%)" to 30
    Then "Target Quantity Tolerance (%)" value should be 30
    When User sets "Target Quantity Tolerance (%)" to 15
    Then "Target Quantity Tolerance (%)" value should be 15
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Changing the target percentages keeps the last selected value
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Stop Machine on Target Quantity"
    When User sets "Target Stop Threshold (%)" to 60
    Then "Target Stop Threshold (%)" value should be 60
    When User sets "Target Quantity Tolerance (%)" to 10
    Then "Target Quantity Tolerance (%)" value should be 10
    When User sets "Target Stop Threshold (%)" to 90
    Then "Target Stop Threshold (%)" value should be 90
    And "Target Quantity Tolerance (%)" value should be 10
    When User sets "Target Quantity Tolerance (%)" to 25
    Then "Target Quantity Tolerance (%)" value should be 25
    And "Target Stop Threshold (%)" value should be 90
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Create Production machine with target stop threshold and tolerance
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Stop Machine on Target Quantity"
    Then "Target Stop Threshold (%)" should be visible on the form
    When User sets "Target Stop Threshold (%)" to 50
    Then "Target Stop Threshold (%)" value should be 50
    When User sets "Target Quantity Tolerance (%)" to 5
    Then "Target Quantity Tolerance (%)" value should be 5
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Production - Raw Material Load Interlock and Load Alert ----------

  @regression @positive @p2
  Scenario: Raw Material Load Interlock enables and disables Raw Material Load Alert
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Raw Material Entry"
    And User enables "Raw Material Load Interlock"
    Then "Raw Material Load Interlock" should be enabled
    And "Raw Material Load Alert" should be visible on the form
    When User disables "Raw Material Load Interlock"
    Then "Raw Material Load Interlock" should be disabled
    And "Raw Material Load Alert" should be disabled
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Raw Material Load Alert accepts its full 70 to 90 range
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Raw Material Entry"
    And User enables "Raw Material Load Interlock"
    Then "Raw Material Load Alert" should be visible on the form
    When User sets "Raw Material Load Alert" to 70
    Then "Raw Material Load Alert" value should be 70
    When User sets "Raw Material Load Alert" to 90
    Then "Raw Material Load Alert" value should be 90
    When User sets "Raw Material Load Alert" to 80
    Then "Raw Material Load Alert" value should be 80
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Raw Material Load Alert accepts a valid consumption percentage
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Raw Material Entry"
    And User enables "Raw Material Load Interlock"
    Then "Raw Material Load Alert" should be visible on the form
    When User sets "Raw Material Load Alert" to 70
    Then "Raw Material Load Alert" value should be 70
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p3
  Scenario: Create Production machine with raw material entry switched on
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Raw Material Entry"
    Then "HMI Raw Material Entry" should be visible on the form
    When User enables "HMI Raw Material Entry"
    And User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Production - Enable Authorization Feature and Downtime (Days) 1-30 ----------

  @regression @positive @p2
  Scenario: Toggling Enable Authorization Feature hides and shows Downtime (Days)
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User enables "Enable Authorization Feature"
    Then "Downtime (Days)" should be visible on the form
    When User disables "Enable Authorization Feature"
    Then "Downtime (Days)" should not be visible on the form
    When User enables "Enable Authorization Feature"
    Then "Downtime (Days)" should be visible on the form
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Downtime (Days) accepts a valid value within 1-30
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Enable Authorization Feature"
    And User enters 30 in Downtime Days field
    And User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @negative @p2
  Scenario: Downtime (Days) accepts at most three digits
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Enable Authorization Feature"
    Then "Downtime (Days)" should be visible on the form
    When User enters more digits than Downtime Days allows
    Then Downtime Days field should keep only the digits it allows
    When User enters 30 in Downtime Days field
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @positive @p1
  Scenario: Downtime (Days) greater than 30 is rejected with a range alert
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Enable Authorization Feature"
    And User enters 45 in Downtime Days field
    And User clicks Submit button in Add New Machine screen
    Then Downtime range alert should be displayed
    And Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  # ---------- Production - Control Plan ----------

  @regression @navigation @p1
  Scenario: Control Plan opens from the Production form with its approvals and entries
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User selects "Production" license type
    And User opens the Control Plan
    Then the Control Plan screen should be displayed
    And the Control Plan section "Approvals" should read "Approvers sign them off on the HMI before work goes on."
    And Control Plan card "First Piece Approval" should be described as "First-Off Approval"
    And Control Plan card "Setup Verification" should be described as "Setup Approval / Process Parameter Verification"
    And Control Plan card "In-Process Quality Check" should be described as "Patrol Inspection"
    And the Control Plan section "Entries" should read "The operator records them on the HMI at their events."
    And Control Plan card "Rejection Entry" should be described as "Non-Conforming Product (NCP) Reporting"
    And Control Plan card "Scrap Entry" should be described as "Scrap Reporting"
    And the Control Plan Done button should not be visible
    When User clicks back arrow on the Control Plan
    Then the Control Plan screen should be closed
    And "Add New Machine" screen should be displayed
    And Machine Name field should retain the entered value
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @edge @p2
  Scenario: Every Control Plan card's editor stays locked while the card is off
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User selects "Production" license type
    And User opens the Control Plan
    Then every Control Plan card's editor should stay locked while the card is off
    When User clicks back arrow on the Control Plan
    And User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Create a Production machine with Rejection Entry at two events
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User opens the Control Plan
    Then Control Plan card "Rejection Entry" summary should read "0 of 7 events · 0 mandatory"
    When User opens Control Plan card "Rejection Entry"
    And User turns on "Rejection Entry" in its editor
    And User switches event "Operator Change" in the "Rejection Entry" editor
    And User switches event "Manual Button" in the "Rejection Entry" editor
    And User clicks Done in the card editor
    Then the "Rejection Entry" editor should be closed
    And Control Plan card "Rejection Entry" summary should read "2 of 7 events · 0 mandatory"
    And the Control Plan Done button should be visible
    When User notes every Control Plan card summary
    And User clicks Done on the Control Plan
    Then the Control Plan screen should be closed
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen
    When User opens the saved Control Plan of the created machine
    Then Control Plan check "Rejection Entry" should be on in the saved plan
    And every Control Plan card summary in the saved plan should read as noted
    And the saved "Rejection Entry" events should be "Operator Change, Manual Button"
    When User clicks back arrow on the Control Plan
    Then the Control Plan screen should be closed

  @regression @positive @p1
  Scenario: Create a Production machine with First Piece Approval by Self
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User opens the Control Plan
    And User opens Control Plan card "First Piece Approval"
    And User turns on "First Piece Approval" in its editor
    Then the editor should show "Setup to Production"
    When User chooses "Self" as the approver
    And User clicks Done in the card editor
    Then the "First Piece Approval" editor should be closed
    And Control Plan card "First Piece Approval" summary should read "At Setup to Production · By Self · With evidence"
    And the Control Plan Done button should be visible
    When User notes every Control Plan card summary
    And User clicks Done on the Control Plan
    Then the Control Plan screen should be closed
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen
    When User opens the saved Control Plan of the created machine
    Then Control Plan check "First Piece Approval" should be on in the saved plan
    And every Control Plan card summary in the saved plan should read as noted
    When User clicks back arrow on the Control Plan
    Then the Control Plan screen should be closed

  @regression @positive @p1 @e2e
  Scenario: Create a Production machine with every Control Plan check on - read back in Action Menus > Control Plan
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User opens the Control Plan
    And User opens Control Plan card "First Piece Approval"
    And User turns on "First Piece Approval" in its editor
    And User chooses "Self" as the approver
    And User clicks Done in the card editor
    Then the "First Piece Approval" editor should be closed
    And Control Plan card "First Piece Approval" summary should read "At Setup to Production · By Self · With evidence"
    When User opens Control Plan card "Setup Verification"
    And User turns on "Setup Verification" in its editor
    And User chooses "Self" as the approver
    And User clicks Done in the card editor
    Then the "Setup Verification" editor should be closed
    And Control Plan card "Setup Verification" summary should read "At Setup Verification · By Self · With evidence"
    When User opens Control Plan card "In-Process Quality Check"
    And User turns on "In-Process Quality Check" in its editor
    And User switches event "Idle to Production" in the "In-Process Quality Check" editor
    And User switches event "Product Change" in the "In-Process Quality Check" editor
    And User chooses "Self" as the approver
    And User clicks Done in the card editor
    Then the "In-Process Quality Check" editor should be closed
    And Control Plan card "In-Process Quality Check" summary should read "2 of 2 events · By Self · With evidence"
    When User opens Control Plan card "Rejection Entry"
    And User turns on "Rejection Entry" in its editor
    And User switches event "Operator Change" in the "Rejection Entry" editor
    And User switches event "Manual Button" in the "Rejection Entry" editor
    And User makes event "Manual Button" mandatory in the "Rejection Entry" editor
    And User clicks Done in the card editor
    Then the "Rejection Entry" editor should be closed
    And Control Plan card "Rejection Entry" summary should read "2 of 7 events · 1 mandatory"
    When User opens Control Plan card "Scrap Entry"
    And User turns on "Scrap Entry" in its editor
    And User switches event "Tentative Reason" in the "Scrap Entry" editor
    And User switches event "Actual Reason" in the "Scrap Entry" editor
    And User clicks Done in the card editor
    Then the "Scrap Entry" editor should be closed
    And Control Plan card "Scrap Entry" summary should read "2 of 9 events · 0 mandatory"
    When User notes every Control Plan card summary
    And User clicks Done on the Control Plan
    Then the Control Plan screen should be closed
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen
    When User opens the saved Control Plan of the created machine
    Then Control Plan check "First Piece Approval" should be on in the saved plan
    And Control Plan check "Setup Verification" should be on in the saved plan
    And Control Plan check "In-Process Quality Check" should be on in the saved plan
    And Control Plan check "Rejection Entry" should be on in the saved plan
    And Control Plan check "Scrap Entry" should be on in the saved plan
    And every Control Plan card summary in the saved plan should read as noted
    And the saved "In-Process Quality Check" events should be "Idle to Production, Product Change"
    And the saved "Rejection Entry" events should be "Operator Change, Manual Button"
    And the saved "Rejection Entry" mandatory events should be "Manual Button"
    And the saved "Scrap Entry" events should be "Tentative Reason, Actual Reason"
    And the saved "Scrap Entry" mandatory events should be "none"
    When User clicks back arrow on the Control Plan
    Then the Control Plan screen should be closed

  @regression @negative @p2
  Scenario: Monitor license offers no Control Plan
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User selects "Monitor" license type
    Then no caption on the whole form should be one of:
      | Control Plan |
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  # ---------- Production - Image Require for Stop Reason and Reason Image Upload Timer (10-30) ----------

  @regression @positive @p2
  Scenario: Toggling Image Require for Stop Reason disables and enables Reason Image Upload Timer
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User enables "Image Require for Stop Reason"
    Then "Reason Image Upload Timer (Min)" should be enabled
    When User disables "Image Require for Stop Reason"
    Then "Reason Image Upload Timer (Min)" should be disabled
    When User enables "Image Require for Stop Reason"
    Then "Reason Image Upload Timer (Min)" should be enabled
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p3
  Scenario: Reason Image Upload Timer accepts boundary values 10 and 30
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User enables "Image Require for Stop Reason"
    And User sets "Reason Image Upload Timer (Min)" to 10
    Then "Reason Image Upload Timer (Min)" value should be 10
    When User sets "Reason Image Upload Timer (Min)" to 30
    Then "Reason Image Upload Timer (Min)" value should be 30
    When User sets "Reason Image Upload Timer (Min)" to 20
    Then "Reason Image Upload Timer (Min)" value should be 20
    And Machine should remain on Add New Machine screen
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Production - optional toggles (no dependents) ----------

  @regression @positive @p2
  Scenario: Toggle the optional Production switches without dependents
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enables "Enable Production Plan"
    And User enables "Enable Maintenance"
    And User enables "Raw Material Entry"
    And User enables "Maintenance Login"
    And User disables "Enable Production Plan"
    And User disables "Enable Maintenance"
    And User disables "Raw Material Entry"
    And User disables "Maintenance Login"
    Then Machine should remain on Add New Machine screen
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Production - duration pickers (Select Duration: scroll, Save or X) ----------

  @regression @positive @p2
  Scenario: Set Timeout Duration via Select Duration picker and Save
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User opens "Timeout Duration" duration picker
    Then Select Duration popup should be displayed
    When User saves the Select Duration popup
    Then Select Duration popup should be closed
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Close Select Duration picker via X discards the change
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User opens "Timeout Duration" duration picker
    Then Select Duration popup should be displayed
    When User closes the Select Duration popup
    Then Select Duration popup should be closed
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Timeout Duration accepts its minimum of 30 seconds and maximum of 24 hours
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User sets "Timeout Duration" duration to 0 hour 0 minute 30 second
    Then "Timeout Duration" duration should be 0 hour 0 minute 30 second
    When User sets "Timeout Duration" duration to 23 hour 59 minute 59 second
    Then "Timeout Duration" duration should be 23 hour 59 minute 59 second
    When User sets "Timeout Duration" duration to 1 hour 30 minute 0 second
    Then "Timeout Duration" duration should be 1 hour 30 minute 0 second
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Idle Timeout Duration accepts its minimum of 30 seconds and maximum of 24 hours
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User sets "Idle Timeout Duration" duration to 0 hour 0 minute 30 second
    Then "Idle Timeout Duration" duration should be 0 hour 0 minute 30 second
    When User sets "Idle Timeout Duration" duration to 23 hour 59 minute 59 second
    Then "Idle Timeout Duration" duration should be 23 hour 59 minute 59 second
    When User sets "Idle Timeout Duration" duration to 0 hour 5 minute 0 second
    Then "Idle Timeout Duration" duration should be 0 hour 5 minute 0 second
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Set Idle Timeout Duration via Select Duration picker
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User opens "Idle Timeout Duration" duration picker
    Then Select Duration popup should be displayed
    When User saves the Select Duration popup
    Then Select Duration popup should be closed
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Production - HMI Login Type (No Login / Password / QR Code) ----------

  @regression @positive @p2
  Scenario: HMI Login Type dropdown shows all options
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User opens HMI Login Type dropdown
    Then HMI Login Type options should be displayed
    When User dismisses the dropdown menu
    Then Machine should remain on Add New Machine screen
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario Outline: Select <option> HMI Login Type
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User selects "<option>" HMI Login Type
    Then HMI Login Type should show "<option>"
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

    Examples:
      | option   |
      | No Login |
      | Password |
      | QR Code  |


  # ---------- Production - number fields (scroll to value, range bounded) ----------

  @regression @positive @p3
  Scenario: Machine Offline Timeout (Days) accepts boundary values 1 and 7
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User sets "Machine Offline Timeout (Days)" to 1
    Then "Machine Offline Timeout (Days)" value should be 1
    When User sets "Machine Offline Timeout (Days)" to 7
    Then "Machine Offline Timeout (Days)" value should be 7
    And Machine should remain on Add New Machine screen
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p3
  Scenario: Manual Health Reminder (Hrs) accepts boundary values 1 and 12
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    When User sets "Manual Health Reminder (Hrs)" to 1
    Then "Manual Health Reminder (Hrs)" value should be 1
    When User sets "Manual Health Reminder (Hrs)" to 12
    Then "Manual Health Reminder (Hrs)" value should be 12
    And Machine should remain on Add New Machine screen
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Monitor license - Operator and Default Machine Status ----------

  @regression @positive @p2
  Scenario: Monitor license reveals Operator and offline/health fields
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Monitor" license type
    Then "Default Operator" should be visible on the form
    And "Default Machine Status" should be visible on the form
    And "Machine Offline Timeout (Days)" should be visible on the form
    And "Manual Health Reminder (Hrs)" should be visible on the form
    And User selects default Operator
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Select a default Operator from the Select Operator bottom sheet
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Monitor" license type
    When User opens the Operator dropdown
    Then Select Operator bottom sheet should be displayed
    When User selects the first Operator from the sheet
    Then default Operator should be selected
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Enabling Default Machine Status reveals the mandatory Default Reason field
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Monitor" license type
    Then "Default Reason" should not be visible on the form
    When User toggles "Default Machine Status"
    Then "Default Reason" should be visible on the form
    When User selects default Reason
    Then default Reason should be selected
    And User selects default Operator
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @negative @p2
  Scenario: Monitor machine cannot be created without selecting an Operator
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Monitor" license type
    And User clicks Submit button in Add New Machine screen
    Then Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @negative @p2
  Scenario: Monitor machine with Default Machine Status on cannot be created without a Reason
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Monitor" license type
    And User selects default Operator
    And User toggles "Default Machine Status"
    Then "Default Reason" should be visible on the form
    When User clicks Submit button in Add New Machine screen
    Then Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  # ---------- Maintenance license - no extra fields ----------

  @regression @positive @p2
  Scenario: Maintenance license shows no extra configuration fields
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Maintenance" license type
    Then "Timeout Duration" should not be visible on the form
    And "Default Operator" should not be visible on the form
    And "Enable Authorization Feature" should not be visible on the form
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen


  # ---------- Add Shift - Select Shifts bottom sheet (mandatory, 2-4, non-overlapping) ----------

  @regression @positive @p1
  Scenario: Select Shifts bottom sheet opens with shift options
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User selects "Production" license type
    Then "Production" license type should be selected
    When User clicks Add Shift button
    Then Select Shifts bottom sheet should be displayed
    And Select Shifts sheet should show shift options
    When User dismisses the Select Shifts sheet
    Then Machine should remain on Add New Machine screen
    When User clicks back arrow in Add New Machine screen
    Then Machine should be navigate into "Machines" list

  @regression @positive @p1
  Scenario: Add two non-overlapping shifts to the machine form
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Maintenance" license type
    Then shift count in form should be 2
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @positive @p2
  Scenario: Delete a shift from the machine creation form
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Maintenance" license type
    Then shift count in form should be 2
    When User deletes one shift from the form
    Then shift count in form should be 1
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @negative @p1
  Scenario: Overlapping shifts are rejected with an error toast on machine submit
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User selects "Maintenance" license type
    And User clicks Add Shift button
    Then Select Shifts bottom sheet should be displayed
    When User tries to select 4 shifts in the sheet
    And User submits the Select Shifts sheet
    And User clicks Submit button in Add New Machine screen
    Then shift overlap alert should be displayed
    And Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  @regression @negative @p2
  Scenario: Selecting only 1 shift shows the 2-to-4 validation toast on machine submit
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User selects "Maintenance" license type
    And User clicks Add Shift button
    Then Select Shifts bottom sheet should be displayed
    When User tries to select 1 shifts in the sheet
    And User submits the Select Shifts sheet
    And User clicks Submit button in Add New Machine screen
    Then invalid shift selection alert should be displayed
    And Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @positive @p3
  Scenario: Search within Select Shifts sheet filters options
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User selects "Production" license type
    Then "Production" license type should be selected
    When User clicks Add Shift button
    Then Select Shifts bottom sheet should be displayed
    When User searches "Shift" in shift sheet
    Then shift options should be filtered
    When User dismisses the Select Shifts sheet
    When User clicks back arrow in Add New Machine screen
    Then Machine should be navigate into "Machines" list


  # ---------- Negative - mandatory fields ----------

  @regression @negative @p1
  Scenario: Submit Add New Machine without any data
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User clicks Submit button in Add New Machine screen
    Then Machine Name required error should be displayed
    And Machine License Type required error should be displayed
    And Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then Machine should be navigate into "Machines" list

  @regression @negative @p1
  Scenario: Create Machine without Machine Name
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User selects "Maintenance" license type
    And User clicks Submit button in Add New Machine screen
    Then Machine Name required error should be displayed
    And Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @negative @p1
  Scenario: Create Machine without License Type
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User clicks Submit button in Add New Machine screen
    Then Machine License Type required error should be displayed
    And Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @negative @p1
  Scenario: Create Machine without any shift
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User selects "Maintenance" license type
    And User clicks Submit button in Add New Machine screen
    Then Add Shift required error should be displayed
    And Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @negative @p2
  Scenario: Create Machine with only spaces in Machine Name
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters only spaces in Machine Name field
    And User selects "Maintenance" license type
    And User clicks Submit button in Add New Machine screen
    Then Machine Name required error should be displayed
    And Machine should not be created
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  # ---------- Positive - field input (strict value retention) ----------

  @regression @positive @p2
  Scenario: Machine Name, Location and Machine Code retain entered values
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters Machine Name
    Then Machine Name field should retain the entered value
    When User enters Location
    Then Location field should retain the entered value
    When User enters Machine Code
    Then Machine Code field should retain the entered value
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  # ---------- Boundary / edge - Machine Name (strict retention) ----------

  @regression @edge @p3
  Scenario: Enter maximum length Machine Name
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters maximum length Machine Name
    Then Machine Name field should retain the entered value
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @edge @p3
  Scenario: Machine Code accepts its maximum length
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User enters maximum length Machine Code
    Then Machine Code field should retain the entered value
    When User clicks Submit button in Add New Machine screen
    Then Machine should be created successfully
    And newly created Machine should be visible in Machines list screen

  @regression @edge @p3
  Scenario: Enter special characters in Machine Name
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters special characters in Machine Name field
    Then Machine Name field should retain the entered value
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @edge @p3
  Scenario: Enter numeric Machine Name
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters numeric Machine Name
    Then Machine Name field should retain the entered value
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list

  @regression @edge @p3
  Scenario: Enter single character Machine Name
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters single character Machine Name
    Then Machine Name field should retain the entered value
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine should be navigate into "Machines" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid multiple Submit clicks should prevent duplicate Machine creation
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User adds 2 non-overlapping shifts
    And User selects "Production" license type
    And User clicks Submit button multiple times quickly in Add New Machine screen
    Then system should handle the input safely

  @edge @p2
  Scenario: Close Add New Machine screen with data shows Confirmation Alert
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User enters valid Machine Name
    And User selects "Production" license type
    When User clicks back arrow in Add New Machine screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then screen should be closed without saving Machine data
    And Machine should be navigate into "Machines" list

  @edge @p3
  Scenario: Close Add New Machine screen without any data leaves without a Confirmation Alert
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    When User clicks back arrow in Add New Machine screen
    Then no Confirmation Alert should be raised by the machine form
    And Machine should be navigate into "Machines" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Add New Machine screen UI elements are aligned properly
    When User clicks on "+ Add" button in Machines list screen
    Then "Add New Machine" screen should be displayed
    And all fields should be properly aligned
    And Machine Name field should be visible
    And Location field should be visible
    And Machine Code field should be visible
    And Machine Brand dropdown should be visible
    And Machine Type dropdown should be visible
    And Machine License Type dropdown should be visible
    And IoT Device Type dropdown should be visible
    And Submit button should be visible in Add New Machine screen
    When User clicks back arrow in Add New Machine screen
    Then Machine should be navigate into "Machines" list
