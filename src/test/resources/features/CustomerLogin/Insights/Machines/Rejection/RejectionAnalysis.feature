# Notes for this feature (app facts, defects, history): docs/feature-notes/RejectionCoverage.md
@regression @rejection @rejectionanalysis
Feature: Rejection Analysis of the machine

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Navigation ====================

  # Without rejections in its dates the Rejection Analysis shows "No results found" and no heading (25 Nov)
  @rejectionanalysisopen @navigation @p1 @smoke @sanity
  Scenario: Open the Rejection Analysis and see its seven highlights
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User clicks the "Analysis" tab of the "Rejection" screen
    And User selects the same day in the "Rejection" Analysis as in the Details
    Then the "Rejection" Analysis should be displayed
    And the "Rejection" screen path should read "Machine > Info > Rejection > Analysis"
    And the "Rejection" Analysis should show "Highlights for Rejection" with the note "Monitor key rejection insights."
    And the "Rejection" Analysis should show the highlights "Reason", "Category", "Product", "Operator", "Shift", "Event" and "Phase"

  @rejectionanalysisback @navigation @p2
  Scenario: The back arrow of the Rejection Analysis goes back to the machine view
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Analysis" tab of the "Rejection" screen
    Then the "Rejection" Analysis should be displayed
    When User clicks the back arrow of the "Rejection" screen
    Then the machine view of "<machine>" should be displayed

  # ==================== Positive: Analysis and Details show the same numbers ====================

  @rejectionanalysishighlights @positive @p1 @sanity @e2e
  Scenario: Rejection Analysis shows the same rejected pieces as Rejection Details for the same day
    # Details: the numbers to compare with
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    And User notes the rejection quantity of each category in the "Rejection" Details
    And User notes the rejection quantity of each shift in the "Rejection" Details
    # the phase shows only in the downloaded file
    And User clicks Download on the "Rejection" Details
    # Analysis: the same day (the date filter resets when the tab changes)
    And User clicks the "Analysis" tab of the "Rejection" screen
    And User selects the same day in the "Rejection" Analysis as in the Details
    # Reason
    And User clicks the "Reason" highlight of the "Rejection" Analysis to see its full list
    Then the "Reason" list total should equal the total rejection in the "Rejection" Details
    And the rejection quantity of each reason in the "Reason" list should be the same as in the "Rejection" Details
    And each percentage in the "Reason" list should be its quantity out of the total
    And the "Reason" highlight card of the "Rejection" Analysis should show the top name of its list, with its quantity and percentage
    # Category
    When User clicks the "Category" highlight of the "Rejection" Analysis to see its full list
    Then the "Category" list total should equal the total rejection in the "Rejection" Details
    And the rejection quantity of each category in the "Category" list should be the same as in the "Rejection" Details
    And each percentage in the "Category" list should be its quantity out of the total
    And the "Category" highlight card of the "Rejection" Analysis should show the top name of its list, with its quantity and percentage
    # Product
    When User clicks the "Product" highlight of the "Rejection" Analysis to see its full list
    Then the "Product" list total should equal the total rejection in the "Rejection" Details
    And the rejection quantity of each product in the "Product" list should be the same as in the "Rejection" Details
    And each percentage in the "Product" list should be its quantity out of the total
    And the "Product" highlight card of the "Rejection" Analysis should show the top name of its list, with its quantity and percentage
    # Operator
    When User clicks the "Operator" highlight of the "Rejection" Analysis to see its full list
    Then the "Operator" list total should equal the total rejection in the "Rejection" Details
    And the rejection quantity of each operator in the "Operator" list should be the same as in the "Rejection" Details
    And each percentage in the "Operator" list should be its quantity out of the total
    And the "Operator" highlight card of the "Rejection" Analysis should show the top name of its list, with its quantity and percentage
    # Shift
    When User clicks the "Shift" highlight of the "Rejection" Analysis to see its full list
    Then the "Shift" list total should equal the total rejection in the "Rejection" Details
    And the rejection quantity of each shift in the "Shift" list should be the same as in the "Rejection" Details
    And each percentage in the "Shift" list should be its quantity out of the total
    And the "Shift" highlight card of the "Rejection" Analysis should show the top name of its list, with its quantity and percentage
    # Phase
    When User clicks the "Phase" highlight of the "Rejection" Analysis to see its full list
    Then the rejection quantity of each phase in the "Phase" list should be the same as in the downloaded file
    And each percentage in the "Phase" list should be its quantity out of the total
    And the "Phase" highlight card of the "Rejection" Analysis should show the top name of its list, with its quantity and percentage
    And the "Rejection" Analysis should be displayed

  @rejectionanalysisevents @positive @p1
  Scenario: Rejection events are the Rejection Entry events of the machine's Control Plan
    When User opens the machine's Control Plan
    And User notes the event names of "Rejection Entry" in the machine's Control Plan and goes back
    And User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    Then the event of every log in the "Rejection" Details should be a "Rejection Entry" event of the Control Plan
    When User clicks the "Analysis" tab of the "Rejection" screen
    And User selects the same day in the "Rejection" Analysis as in the Details
    And User clicks the "Event" highlight of the "Rejection" Analysis to see its full list
    Then every event in the "Event" list should be a "Rejection Entry" event of the Control Plan

  # ==================== Positive: a name of a highlight list opens the Details ====================

  @rejectionanalysisdrilldownreason @positive @p1
  Scenario: A click on a name in the Reason list opens the Rejection Details of that reason for the same day
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User clicks the "Analysis" tab of the "Rejection" screen
    And User selects the same day in the "Rejection" Analysis as in the Details
    And User clicks the top name of the "Reason" highlight list of the "Rejection" Analysis
    Then the "Rejection" Details should be displayed
    And the "Rejection" Details should show the same day as before
    And the "Reason" filter of the "Rejection" Details should have only the name clicked selected
    When User reads all logs of the "Rejection" Details
    Then every log of the "Rejection" Details should be of the name clicked
    And the rejection quantity of the name clicked should be the same in the "Rejection" Details

  @rejectionanalysisdrilldownproduct @positive @p1
  Scenario: A click on a name in the Product list opens the Rejection Details of that product for the same day
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User clicks the "Analysis" tab of the "Rejection" screen
    And User selects the same day in the "Rejection" Analysis as in the Details
    And User clicks the top name of the "Product" highlight list of the "Rejection" Analysis
    Then the "Rejection" Details should be displayed
    And the "Rejection" Details should show the same day as before
    And the "Product" filter of the "Rejection" Details should have only the name clicked selected
    When User reads all logs of the "Rejection" Details
    Then every log of the "Rejection" Details should be of the name clicked
    And the rejection quantity of the name clicked should be the same in the "Rejection" Details

  # ==================== Negative ====================

  @rejectionanalysisempty @negative @p2
  Scenario: A day with no rejections shows "No results found" and no highlight in the Rejection Analysis
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Analysis" tab of the "Rejection" screen
    And User clicks the Date Range button of the "Rejection" Analysis
    And User selects "Custom" in the "Rejection" Date Range
    And User picks the same day 1 year ago on the Custom calendar
    And User clicks Apply in the "Rejection" Date Range
    Then the "Rejection" Analysis should show "No results found" and no highlight

  # ==================== App defects ====================

  # 24 Nov: the Event list leaves out the "Reminder" entries - its total is short by them while its shares are of the
  # full total (20 Nov: All 242 pcs, Exit From Production 229 shown as 94.24%, i.e. of 243)
  @appdefect @rejectionanalysisevent @p1 @sanity
  Scenario: The Event highlight list of the Rejection Analysis matches the Rejection Details for the same day, Reminder included
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    And User clicks the "Analysis" tab of the "Rejection" screen
    And User selects the same day in the "Rejection" Analysis as in the Details
    And User clicks the "Event" highlight of the "Rejection" Analysis to see its full list
    Then the "Event" list total should equal the total rejection in the "Rejection" Details
    And the rejection quantity of each event in the "Event" list should be the same as in the "Rejection" Details
    And each percentage in the "Event" list should be its quantity out of the total
    And the "Event" highlight card of the "Rejection" Analysis should show the top name of its list, with its quantity and percentage


  @appdefect @rejectionanalysisrange @p2
  Scenario: Rejection Analysis shows the dates that were picked
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Analysis" tab of the "Rejection" screen
    And User clicks the Date Range button of the "Rejection" Analysis
    And User selects "Custom" in the "Rejection" Date Range
    And User picks from 3 days ago to yesterday on the Custom calendar
    And User clicks Apply in the "Rejection" Date Range
    Then the "Rejection" Analysis should show the dates from 08:00 on the first day picked to 07:59 after the last day picked

  @appdefect @rejectionanalysispresets @p2
  Scenario: Each Date Range option of the Rejection Analysis shows its own dates
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Analysis" tab of the "Rejection" screen
    And User selects each Date Range option of the "Rejection" Analysis one by one
    Then each Date Range option of the "Rejection" Analysis should show its own dates, each day from 08:00 to 07:59 next morning
