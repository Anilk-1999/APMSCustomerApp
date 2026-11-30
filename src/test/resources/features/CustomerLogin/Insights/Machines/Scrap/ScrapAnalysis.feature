# Notes for this feature (app facts, defects, history): docs/feature-notes/ScrapCoverage.md
@regression @scrap @scrapanalysis
Feature: Scrap Analysis of the machine

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Navigation ====================

  @scrapanalysisopen @navigation @p1 @smoke @sanity
  Scenario: Open the Scrap Analysis and see its five highlights
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Analysis" tab of the "Scrap" screen
    Then the "Scrap" Analysis should be displayed
    And the "Scrap" screen path should read "Machine > Info > Scrap > Analysis"
    And the "Scrap" Analysis should show "Highlights for Scrap" with the note "Monitor key scrap performance insights."
    And the "Scrap" Analysis should show the highlights "Operator", "Product", "Shift", "Event" and "Reason"

  @scrapanalysisback @navigation @p2
  Scenario: The back arrow of the Scrap Analysis goes back to the machine view
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Analysis" tab of the "Scrap" screen
    Then the "Scrap" Analysis should be displayed
    When User clicks the back arrow of the "Scrap" screen
    Then the machine view of "<machine>" should be displayed

  # ==================== Positive: Analysis and Details show the same numbers ====================

  @scrapanalysishighlights @positive @p1 @sanity @e2e
  Scenario: Scrap Analysis shows the same scrap numbers as Scrap Details for the same day
    # Details: the numbers to compare with
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User reads all logs of the "Scrap" Details
    And User notes the scrap count of each shift in the "Scrap" Details
    # the scrap reason shows only in the downloaded file
    And User clicks Download on the "Scrap" Details
    # Analysis: the same day (the date filter resets when the tab changes)
    And User clicks the "Analysis" tab of the "Scrap" screen
    And User selects the same day in the "Scrap" Analysis as in the Details
    # Operator
    And User clicks the "Operator" highlight of the "Scrap" Analysis to see its full list
    Then the "Operator" list total should equal the total scrap in the "Scrap" Details
    And the scrap count of each operator in the "Operator" list should be the same as in the "Scrap" Details
    And each percentage in the "Operator" list should be its count out of the total
    And the "Operator" highlight card of the "Scrap" Analysis should show the top name of its list, with its count and percentage
    # Product
    When User clicks the "Product" highlight of the "Scrap" Analysis to see its full list
    Then the "Product" list total should equal the total scrap in the "Scrap" Details
    And the scrap count of each product in the "Product" list should be the same as in the "Scrap" Details
    And each percentage in the "Product" list should be its count out of the total
    And the "Product" highlight card of the "Scrap" Analysis should show the top name of its list, with its count and percentage
    # Shift
    When User clicks the "Shift" highlight of the "Scrap" Analysis to see its full list
    Then the "Shift" list total should equal the total scrap in the "Scrap" Details
    And the scrap count of each shift in the "Shift" list should be the same as in the "Scrap" Details
    And each percentage in the "Shift" list should be its count out of the total
    And the "Shift" highlight card of the "Scrap" Analysis should show the top name of its list, with its count and percentage
    # Reason
    When User clicks the "Reason" highlight of the "Scrap" Analysis to see its full list
    Then the scrap count of each reason in the "Reason" list should be the same as in the downloaded file
    And each percentage in the "Reason" list should be its count out of the total
    And the "Reason" highlight card of the "Scrap" Analysis should show the top name of its list, with its count and percentage
    And the "Scrap" Analysis should be displayed

  @scrapanalysisevents @positive @p1
  Scenario: Scrap events are the Scrap Entry events of the machine's Control Plan
    When User opens the machine's Control Plan
    And User notes the event names of "Scrap Entry" in the machine's Control Plan and goes back
    And User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User reads all logs of the "Scrap" Details
    Then the event of every log in the "Scrap" Details should be a "Scrap Entry" event of the Control Plan
    When User clicks the "Analysis" tab of the "Scrap" screen
    And User selects the same day in the "Scrap" Analysis as in the Details
    And User clicks the "Event" highlight of the "Scrap" Analysis to see its full list
    Then every event in the "Event" list should be a "Scrap Entry" event of the Control Plan

  # ==================== Positive: a name of a highlight list opens the Details ====================

  @scrapanalysisdrilldownoperator @positive @p1
  Scenario: A click on a name in the Operator list opens the Scrap Details of that operator for the same day
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User clicks the "Analysis" tab of the "Scrap" screen
    And User selects the same day in the "Scrap" Analysis as in the Details
    And User clicks the top name of the "Operator" highlight list of the "Scrap" Analysis
    Then the "Scrap" Details should be displayed
    And the "Scrap" Details should show the same day as before
    And the "Operator" filter of the "Scrap" Details should have only the name clicked selected
    When User reads all logs of the "Scrap" Details
    Then every log of the "Scrap" Details should be of the name clicked
    And the scrap count of the name clicked should be the same in the "Scrap" Details

  @scrapanalysisdrilldownproduct @positive @p1
  Scenario: A click on a name in the Product list opens the Scrap Details of that product for the same day
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User clicks the "Analysis" tab of the "Scrap" screen
    And User selects the same day in the "Scrap" Analysis as in the Details
    And User clicks the top name of the "Product" highlight list of the "Scrap" Analysis
    Then the "Scrap" Details should be displayed
    And the "Scrap" Details should show the same day as before
    And the "Product" filter of the "Scrap" Details should have only the name clicked selected
    When User reads all logs of the "Scrap" Details
    Then every log of the "Scrap" Details should be of the name clicked
    And the scrap count of the name clicked should be the same in the "Scrap" Details

  # ==================== Negative ====================

  @scrapanalysisempty @negative @p2
  Scenario: A day with no scrap shows "---" in every highlight
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Analysis" tab of the "Scrap" screen
    And User clicks the Date Range button of the "Scrap" Analysis
    And User selects "Custom" in the "Scrap" Date Range
    And User picks the same day 1 year ago on the Custom calendar
    And User clicks Apply in the "Scrap" Date Range
    Then every highlight of the "Scrap" Analysis should show "---"

  # ==================== App defects ====================

  # 24 Nov: the Event list leaves out the "Reminder" entries - its total is short by them while its shares are of the
  # full total (20 Nov: All 14, Tentative Reason 4 shown as 26.67%, i.e. of 15)
  @appdefect @scrapanalysisevent @p1 @sanity
  Scenario: The Event highlight list of the Scrap Analysis matches the Scrap Details for the same day, Reminder included
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User reads all logs of the "Scrap" Details
    And User clicks the "Analysis" tab of the "Scrap" screen
    And User selects the same day in the "Scrap" Analysis as in the Details
    And User clicks the "Event" highlight of the "Scrap" Analysis to see its full list
    Then the "Event" list total should equal the total scrap in the "Scrap" Details
    And the scrap count of each event in the "Event" list should be the same as in the "Scrap" Details
    And each percentage in the "Event" list should be its count out of the total
    And the "Event" highlight card of the "Scrap" Analysis should show the top name of its list, with its count and percentage


  @appdefect @scrapanalysisrange @p2
  Scenario: Scrap Analysis shows the dates that were picked
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Analysis" tab of the "Scrap" screen
    And User clicks the Date Range button of the "Scrap" Analysis
    And User selects "Custom" in the "Scrap" Date Range
    And User picks from 3 days ago to yesterday on the Custom calendar
    And User clicks Apply in the "Scrap" Date Range
    Then the "Scrap" Analysis should show the dates from 08:00 on the first day picked to 07:59 after the last day picked

  @appdefect @scrapanalysispresets @p2
  Scenario: Each Date Range option of the Scrap Analysis shows its own dates
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Analysis" tab of the "Scrap" screen
    And User selects each Date Range option of the "Scrap" Analysis one by one
    Then each Date Range option of the "Scrap" Analysis should show its own dates, each day from 08:00 to 07:59 next morning
