@units @machinesort
Feature: Machine Sort sets the order of the machines on the Machines screen

  Background:
    Given User opens Account Preferences
    And User clicks on "Configurations" section
    And User clicks on "Units" feature

  # ==================== Navigation ====================

  @navigation @smoke @sanity
  Scenario: Open the Machine Sort of a unit
    When User notes the first listed unit
    And User opens "Machine Sort" from the noted unit's Action Menus
    Then Machine Sort should be displayed
    And the Machine Sort header count should equal the number of machines listed
    When User taps the back arrow of Machine Sort
    Then Machine Sort should close without a Confirmation Alert
    And the Units list should be displayed

  # ==================== Positive ====================

  @positive @sanity
  Scenario: The All tab of the Machines screen lists the machines in the Machine Sort order
    When User notes the first listed unit
    And User opens "Machine Sort" from the noted unit's Action Menus
    And User notes the Machine Sort order
    And User taps the back arrow of Machine Sort
    And User goes back to Account Preferences
    And User opens the Machines screen from Insights
    Then the All tab of the Machines screen should list every machine in the noted Machine Sort order

  @positive @sanity
  Scenario: A new Machine Sort order is saved and the Machines screen follows it
    When User notes the first listed unit
    And User opens "Machine Sort" from the noted unit's Action Menus
    And User notes the Machine Sort order
    And User moves the second machine above the first in Machine Sort
    Then Machine Sort should show the first two machines swapped
    When User submits the Machine Sort
    Then the Machine Sort should be saved with the message "Record updated successfully"
    When User reopens the Machine Sort of the noted unit
    Then Machine Sort should show the new order
    When User taps the back arrow of Machine Sort
    And User goes back to Account Preferences
    And User opens the Machines screen from Insights
    Then the All tab of the Machines screen should list every machine in the new Machine Sort order

  # ==================== Negative ====================

  @negative
  Scenario: Leaving Machine Sort after a move asks first, and Yes, Exit keeps the saved order
    When User notes the first listed unit
    And User opens "Machine Sort" from the noted unit's Action Menus
    And User notes the Machine Sort order
    And User moves the second machine above the first in Machine Sort
    And User taps the back arrow of Machine Sort
    Then the Confirmation Alert should be shown for Machine Sort
    When User answers "Yes, Exit" on the Confirmation Alert of Machine Sort
    Then the Units list should be displayed
    When User reopens the Machine Sort of the noted unit
    Then Machine Sort should show the noted order

  # ==================== Edge ====================

  @edge
  Scenario: Machine Sort offers Submit only after a machine is moved
    When User notes the first listed unit
    And User opens "Machine Sort" from the noted unit's Action Menus
    And User notes the Machine Sort order
    Then Machine Sort should not offer Submit
    When User moves the second machine above the first in Machine Sort
    Then Machine Sort should offer Submit
    When User taps the back arrow of Machine Sort
    Then the Confirmation Alert should be shown for Machine Sort
    When User answers "Yes, Exit" on the Confirmation Alert of Machine Sort
    And User reopens the Machine Sort of the noted unit
    Then Machine Sort should show the noted order
