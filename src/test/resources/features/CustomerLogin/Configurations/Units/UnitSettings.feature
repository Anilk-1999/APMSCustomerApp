@units @unitsettings
Feature: Unit settings are the defaults of every new machine of the unit

  Background:
    Given User opens Account Preferences
    And User clicks on "Configurations" section

  # ==================== Navigation ====================

  @navigation @smoke @sanity
  Scenario: Open the Unit settings from a unit's Action Menus
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    Then the Unit settings should be displayed
    And the Unit settings should show the section "Access & General"
    And the Unit settings should show the section "User Login"
    And the Unit settings should show the section "Health"
    And the Unit settings should show the section "Maintenance"
    And the Unit settings should show the section "Production"
    And the Unit settings should show the section "Raw Material"
    And the Unit settings should show the section "Stoppage & Reasons"
    When User taps the back arrow of the Unit settings
    Then the Unit settings should close without a Confirmation Alert
    And the Units list should be displayed

  @navigation @sanity
  Scenario: The unit's times and time zone are read-only and match the unit card
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    Then the Unit settings field "Start Time" should be read-only
    And the Unit settings field "Start Time" should match the noted unit's "Unit Start"
    And the Unit settings field "End Time" should be read-only
    And the Unit settings field "End Time" should match the noted unit's "Unit End"
    And the Unit settings field "Start Of Week" should be read-only
    And the Unit settings field "Start Of Week" should match the noted unit's "Start of Week"
    And the Unit settings field "Time Zone" should be read-only
    And the Unit settings field "Time Zone" should match the noted unit's "Timezone"
    When User leaves the Unit settings
    Then the Units list should be displayed

  # ==================== Positive ====================

  @positive @sanity
  Scenario: Downtime (Days) and Login Type saved in the unit are the defaults of a new machine only
    When User clicks on "Machines" feature
    And User opens the Machine settings of the test machine
    And User notes the test machine's "Downtime (Days)"
    And User notes the test machine's "Login Type"
    And User leaves the Machine settings without saving
    And User clicks search close X button
    And User goes back to Account Preferences
    And User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Enable Authorization Feature" is on
    And User changes the Unit setting "Downtime (Days)" to another value
    And User changes the Unit setting "Login Type" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Downtime (Days)" should show the new value
    And the Unit setting "Login Type" should show the new value
    When User leaves the Unit settings
    And User goes back to Account Preferences
    And User clicks on "Machines" feature
    And User opens Add New Machine with the "Production" license
    Then the new machine should start with the unit's new "Downtime (Days)"
    And the new machine should start with the unit's new "Login Type"
    When User leaves Add New Machine without saving
    And User opens the Machine settings of the test machine
    Then the test machine should still show its noted "Downtime (Days)"
    And the test machine should still show its noted "Login Type"
    When User leaves the Machine settings without saving

  @positive
  Scenario: Enable Authorization Feature saved in the unit is the default of a new machine only
    When User clicks on "Machines" feature
    And User opens the Machine settings of the test machine
    And User notes the test machine's "Enable Authorization Feature"
    And User leaves the Machine settings without saving
    And User clicks search close X button
    And User goes back to Account Preferences
    And User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User changes the Unit setting "Enable Authorization Feature" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Enable Authorization Feature" should show the new value
    When User leaves the Unit settings
    And User goes back to Account Preferences
    And User clicks on "Machines" feature
    And User opens Add New Machine with the "Production" license
    Then the new machine should start with the unit's new "Enable Authorization Feature"
    When User leaves Add New Machine without saving
    And User opens the Machine settings of the test machine
    Then the test machine should still show its noted "Enable Authorization Feature"
    When User leaves the Machine settings without saving

  @positive
  Scenario: Allowed Roles saved in the unit are the default of a new machine only
    When User clicks on "Machines" feature
    And User opens the Machine settings of the test machine
    And User notes the test machine's "Allowed Roles"
    And User leaves the Machine settings without saving
    And User clicks search close X button
    And User goes back to Account Preferences
    And User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "User Login On HMI" is on
    And User changes the Unit setting "Allowed Roles" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Allowed Roles" should show the new value
    When User leaves the Unit settings
    And User goes back to Account Preferences
    And User clicks on "Machines" feature
    And User opens Add New Machine with the "Production" license
    Then the new machine should start with the unit's new "User Login On HMI"
    And the new machine should start with the unit's new "Allowed Roles"
    When User leaves Add New Machine without saving
    And User opens the Machine settings of the test machine
    Then the test machine should still show its noted "Allowed Roles"
    When User leaves the Machine settings without saving

  @positive
  Scenario: User Login On HMI saved in the unit is the default of a new machine only
    When User clicks on "Machines" feature
    And User opens the Machine settings of the test machine
    And User notes the test machine's "User Login On HMI"
    And User leaves the Machine settings without saving
    And User clicks search close X button
    And User goes back to Account Preferences
    And User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User changes the Unit setting "User Login On HMI" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "User Login On HMI" should show the new value
    When User leaves the Unit settings
    And User goes back to Account Preferences
    And User clicks on "Machines" feature
    And User opens Add New Machine with the "Production" license
    Then the new machine should start with the unit's new "User Login On HMI"
    When User leaves Add New Machine without saving
    And User opens the Machine settings of the test machine
    Then the test machine should still show its noted "User Login On HMI"
    When User leaves the Machine settings without saving

  @positive
  Scenario: Manual Health Reminder saved in the unit is the default of a new machine only
    When User clicks on "Machines" feature
    And User opens the Machine settings of the test machine
    And User notes the test machine's "Manual Health Reminder (Hrs)"
    And User leaves the Machine settings without saving
    And User clicks search close X button
    And User goes back to Account Preferences
    And User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User changes the Unit setting "Manual Health Reminder (Hrs)" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Manual Health Reminder (Hrs)" should show the new value
    When User leaves the Unit settings
    And User goes back to Account Preferences
    And User clicks on "Machines" feature
    And User opens Add New Machine with the "Production" license
    Then the new machine should start with the unit's new "Manual Health Reminder (Hrs)"
    When User leaves Add New Machine without saving
    And User opens the Machine settings of the test machine
    Then the test machine should still show its noted "Manual Health Reminder (Hrs)"
    When User leaves the Machine settings without saving

  @positive
  Scenario: Enable Maintenance and Maintenance Login saved in the unit are the defaults of a new machine only
    When User clicks on "Machines" feature
    And User opens the Machine settings of the test machine
    And User notes the test machine's "Enable Maintenance"
    And User notes the test machine's "Maintenance Login"
    And User leaves the Machine settings without saving
    And User clicks search close X button
    And User goes back to Account Preferences
    And User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User changes the Unit setting "Enable Maintenance" to another value
    And User changes the Unit setting "Maintenance Login" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Enable Maintenance" should show the new value
    And the Unit setting "Maintenance Login" should show the new value
    When User leaves the Unit settings
    And User goes back to Account Preferences
    And User clicks on "Machines" feature
    And User opens Add New Machine with the "Production" license
    Then the new machine should start with the unit's new "Enable Maintenance"
    And the new machine should start with the unit's new "Maintenance Login"
    When User leaves Add New Machine without saving
    And User opens the Machine settings of the test machine
    Then the test machine should still show its noted "Enable Maintenance"
    And the test machine should still show its noted "Maintenance Login"
    When User leaves the Machine settings without saving

  @positive
  Scenario: Target quantity stop, threshold and tolerance saved in the unit are the defaults of a new machine only
    When User clicks on "Machines" feature
    And User opens the Machine settings of the test machine
    And User notes the test machine's "Target Stop Threshold (%)"
    And User notes the test machine's "Target Quantity Tolerance (%)"
    And User leaves the Machine settings without saving
    And User clicks search close X button
    And User goes back to Account Preferences
    And User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Stop Machine on Target Quantity" is on
    And User changes the Unit setting "Target Stop Threshold (%)" to another value
    And User changes the Unit setting "Target Quantity Tolerance (%)" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Stop Machine on Target Quantity" should show the new value
    And the Unit setting "Target Stop Threshold (%)" should show the new value
    And the Unit setting "Target Quantity Tolerance (%)" should show the new value
    When User leaves the Unit settings
    And User goes back to Account Preferences
    And User clicks on "Machines" feature
    And User opens Add New Machine with the "Production" license
    Then the new machine should start with the unit's new "Stop Machine on Target Quantity"
    And the new machine should start with the unit's new "Target Stop Threshold (%)"
    And the new machine should start with the unit's new "Target Quantity Tolerance (%)"
    When User leaves Add New Machine without saving
    And User opens the Machine settings of the test machine
    Then the test machine should still show its noted "Target Stop Threshold (%)"
    And the test machine should still show its noted "Target Quantity Tolerance (%)"
    When User leaves the Machine settings without saving

  @positive
  Scenario: Raw Material Entry and HMI Raw Material Entry saved in the unit are the defaults of a new machine only
    When User clicks on "Machines" feature
    And User opens the Machine settings of the test machine
    And User notes the test machine's "Raw Material Entry"
    And User notes the test machine's "HMI Raw Material Entry"
    And User leaves the Machine settings without saving
    And User clicks search close X button
    And User goes back to Account Preferences
    And User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Raw Material Entry" is on
    And User changes the Unit setting "HMI Raw Material Entry" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Raw Material Entry" should show the new value
    And the Unit setting "HMI Raw Material Entry" should show the new value
    When User leaves the Unit settings
    And User goes back to Account Preferences
    And User clicks on "Machines" feature
    And User opens Add New Machine with the "Production" license
    Then the new machine should start with the unit's new "Raw Material Entry"
    And the new machine should start with the unit's new "HMI Raw Material Entry"
    When User leaves Add New Machine without saving
    And User opens the Machine settings of the test machine
    Then the test machine should still show its noted "Raw Material Entry"
    And the test machine should still show its noted "HMI Raw Material Entry"
    When User leaves the Machine settings without saving

  @positive
  Scenario: Stop reason image and its upload timer saved in the unit are the defaults of a new machine only
    When User clicks on "Machines" feature
    And User opens the Machine settings of the test machine
    And User notes the test machine's "Image Require for Stop Reason"
    And User notes the test machine's "Reason Image Upload Timer (Min)"
    And User leaves the Machine settings without saving
    And User clicks search close X button
    And User goes back to Account Preferences
    And User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Image Require for Stop Reason" is on
    And User changes the Unit setting "Reason Image Upload Timer (Min)" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Image Require for Stop Reason" should show the new value
    And the Unit setting "Reason Image Upload Timer (Min)" should show the new value
    When User leaves the Unit settings
    And User goes back to Account Preferences
    And User clicks on "Machines" feature
    And User opens Add New Machine with the "Production" license
    Then the new machine should start with the unit's new "Image Require for Stop Reason"
    And the new machine should start with the unit's new "Reason Image Upload Timer (Min)"
    When User leaves Add New Machine without saving
    And User opens the Machine settings of the test machine
    Then the test machine should still show its noted "Image Require for Stop Reason"
    And the test machine should still show its noted "Reason Image Upload Timer (Min)"
    When User leaves the Machine settings without saving

  @positive
  Scenario: The maintenance limits of the unit are saved and read back
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Enable Maintenance" is on
    And User makes sure the Unit setting "Maintenance Stop Days" is on
    And User changes the Unit setting "No of Records Limit" to another value
    And User changes the Unit setting "No of Days Limit" to another value
    And User changes the Unit setting "Maintenance Stop Days (Max 30 Days)" to another value
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "No of Records Limit" should show the new value
    And the Unit setting "No of Days Limit" should show the new value
    And the Unit setting "Maintenance Stop Days (Max 30 Days)" should show the new value
    When User leaves the Unit settings
    Then the Units list should be displayed

  # ==================== Negative ====================

  @negative
  Scenario: An empty Downtime (Days) is refused
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Enable Authorization Feature" is on
    And User clears the Unit setting "Downtime (Days)"
    And User submits the Unit settings
    Then the Unit settings should not be saved and show "This field is required"
    When User taps the back arrow of the Unit settings
    Then the Confirmation Alert should be shown for the Unit settings
    When User answers "Yes, Exit" on the Confirmation Alert of the Unit settings
    Then the Units list should be displayed
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Downtime (Days)" should show its original value

  @negative
  Scenario: Leaving changed Unit settings asks first, and Yes, Exit keeps the saved values
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User changes the Unit setting "Enable Maintenance" to another value
    And User taps the back arrow of the Unit settings
    Then the Confirmation Alert should be shown for the Unit settings
    When User answers "Yes, Exit" on the Confirmation Alert of the Unit settings
    Then the Units list should be displayed
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Enable Maintenance" should show its original value

  @negative
  Scenario: Closing the Confirmation Alert keeps the Unit settings open with the change
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User changes the Unit setting "Enable Maintenance" to another value
    And User taps the back arrow of the Unit settings
    Then the Confirmation Alert should be shown for the Unit settings
    When User answers "Close" on the Confirmation Alert of the Unit settings
    Then the Unit settings should be displayed
    And the Unit setting "Enable Maintenance" should show the new value
    When User taps the back arrow of the Unit settings
    And User answers "Yes, Exit" on the Confirmation Alert of the Unit settings
    Then the Units list should be displayed

  # ==================== Edge ====================

  @edge
  Scenario: Switching off Enable Authorization Feature hides Downtime (Days)
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Enable Authorization Feature" is on
    Then the Unit setting "Downtime (Days)" should be shown
    When User changes the Unit setting "Enable Authorization Feature" to another value
    Then the Unit setting "Downtime (Days)" should be hidden
    When User taps the back arrow of the Unit settings
    And User answers "Yes, Exit" on the Confirmation Alert of the Unit settings
    Then the Units list should be displayed

  @edge
  Scenario: Switching off Stop Machine on Target Quantity disables its threshold and tolerance
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Stop Machine on Target Quantity" is on
    Then the Unit setting "Target Stop Threshold (%)" should be enabled
    And the Unit setting "Target Quantity Tolerance (%)" should be enabled
    When User changes the Unit setting "Stop Machine on Target Quantity" to another value
    Then the Unit setting "Target Stop Threshold (%)" should be disabled
    And the Unit setting "Target Quantity Tolerance (%)" should be disabled
    When User taps the back arrow of the Unit settings
    And User answers "Yes, Exit" on the Confirmation Alert of the Unit settings
    Then the Units list should be displayed

  # ==================== BVA ====================

  @bva
  Scenario Outline: Downtime (Days) of <days> is refused
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Enable Authorization Feature" is on
    And User enters "<days>" in the Unit setting "Downtime (Days)"
    And User submits the Unit settings
    Then the Unit settings should not be saved and show "<message>"
    When User taps the back arrow of the Unit settings
    Then the Confirmation Alert should be shown for the Unit settings
    When User answers "Yes, Exit" on the Confirmation Alert of the Unit settings
    Then the Units list should be displayed
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Downtime (Days)" should show its original value

    Examples:
      | days | message                  |
      | 0    | must be between 1 and 30 |
      | 31   | must be between 1 and 30 |

  @bva
  Scenario Outline: Downtime (Days) of <days> is saved
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Enable Authorization Feature" is on
    And User enters "<days>" in the Unit setting "Downtime (Days)"
    And User submits the Unit settings
    Then the Unit settings should be saved with the message "Record updated successfully"
    When User reopens the Unit settings of the noted unit
    Then the Unit setting "Downtime (Days)" should show "<days>"
    When User leaves the Unit settings
    Then the Units list should be displayed

    Examples:
      | days |
      | 1    |
      | 30   |

  @bva
  Scenario: Maintenance Stop Days of 31 is refused
    When User clicks on "Units" feature
    And User notes the first listed unit
    And User opens "Unit" from the noted unit's Action Menus
    And User makes sure the Unit setting "Enable Maintenance" is on
    And User makes sure the Unit setting "Maintenance Stop Days" is on
    And User enters "31" in the Unit setting "Maintenance Stop Days (Max 30 Days)"
    And User submits the Unit settings
    Then the Unit settings should not be saved and show "Value must be ≤ 30"
    When User taps the back arrow of the Unit settings
    And User answers "Yes, Exit" on the Confirmation Alert of the Unit settings
    Then the Units list should be displayed
