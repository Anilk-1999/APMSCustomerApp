# Notes for this feature (app facts, defects, history): docs/feature-notes/ScrapCoverage.md
@regression @scrap @scrapdetails
Feature: Scrap Details of the machine

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Navigation ====================

  @scrapdetailsopen @navigation @p1 @sanity
  Scenario: Open the Scrap Details and see the Scrap Logs with Download and Share
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    Then the "Scrap" Details should be displayed
    And the "Scrap" screen path should read "Machine > Info > Scrap > Details"
    And the "Scrap" screen should show the machine name "<machine>" at the top
    And the "Scrap" Details should show "Scrap Logs" with a count
    When User selects the latest past day that has scrap in the "Scrap" Details
    Then the "Scrap" Details should show the Download and Share buttons

  @scrapdetailsback @navigation @p2
  Scenario: The back arrow of the Scrap Details goes back to the machine view
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    Then the "Scrap" Details should be displayed
    When User clicks the back arrow of the "Scrap" screen
    Then the machine view of "<machine>" should be displayed

  # User, 25 Nov: the dates picked on the Analysis or the Details stay between these two tabs; moving to the Summary
  # puts them back
  @scrapdetailstabkeep @navigation @p2
  Scenario: The dates picked on the Scrap Details stay when moving to the Analysis and back
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User notes the dates of the "Scrap" Details
    And User clicks the "Analysis" tab of the "Scrap" screen
    Then the "Scrap" Analysis should still show the dates noted
    When User clicks the "Details" tab of the "Scrap" screen
    Then the "Scrap" Details should still show the dates noted

  @scrapdetailstabfromanalysis @navigation @p2
  Scenario: The dates picked on the Scrap Analysis are the dates of the Details too
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Analysis" tab of the "Scrap" screen
    And User clicks the Date Range button of the "Scrap" Analysis
    And User selects "Custom" in the "Scrap" Date Range
    And User picks from 3 days ago to yesterday on the Custom calendar
    And User clicks Apply in the "Scrap" Date Range
    And User clicks the "Details" tab of the "Scrap" screen
    Then the "Scrap" Details should show the dates from 08:00 on the first day picked to 07:59 after the last day picked

  @scrapdetailstabsummary @navigation @p2
  Scenario: Moving to the Summary puts the Scrap Details back on the dates they open with
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User notes the dates of the "Scrap" Details
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User clicks the "Summary" tab of the "Scrap" screen
    And User clicks the "Details" tab of the "Scrap" screen
    Then the "Scrap" Details should be back on the dates noted

  # ==================== Positive: the date range ====================

  @scrapdetailspresets @positive @p1 @sanity
  Scenario: Each Date Range option of the Scrap Details shows its own dates
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects each Date Range option of the "Scrap" Details one by one
    Then each Date Range option of the "Scrap" Details should show its own dates, each day from 08:00 to 07:59 next morning

  @scrapdetailscustom @positive @p2 @e2e
  Scenario: A Custom date range of the Scrap Details shows the days picked
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User clicks the Filter button of the "Scrap" Details
    And User clicks Date Range in the "Scrap" filter
    And User selects "Custom" in the "Scrap" Date Range
    And User picks from 3 days ago to yesterday on the Custom calendar
    And User clicks Apply in the "Scrap" Date Range
    And User clicks Apply in the "Scrap" filter
    Then the "Scrap" Details should show the dates from 08:00 on the first day picked to 07:59 after the last day picked

  @scrapdetailscancel @positive @p2
  Scenario: Cancel on the Date Range keeps the dates of the Scrap Details as they were
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User notes the dates of the "Scrap" Details
    And User clicks the Filter button of the "Scrap" Details
    And User clicks Date Range in the "Scrap" filter
    And User selects "Yesterday" in the "Scrap" Date Range
    And User clicks Cancel in the "Scrap" Date Range
    Then the dates in the "Scrap" filter should still be the dates noted
    When User clicks Apply in the "Scrap" filter
    Then the "Scrap" Details should still show the dates noted

  # 24 Nov: a pull to refresh puts the dates back to the default (23 Nov 08:00 to 24 Nov 07:59) and lists nothing
  @appdefect @scrapdetailsrefresh @positive @p2
  Scenario: Pulling the Scrap Details down to refresh keeps the dates picked
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User notes the dates of the "Scrap" Details
    And User pulls the "Scrap" Details list down to refresh
    Then the "Scrap" Details should still show the dates noted

  # ==================== Positive: the logs ====================

  @scrapdetailscards @positive @p1
  Scenario: Every scrap log shows all its details and the Scrap Logs count is right
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User reads all logs of the "Scrap" Details
    Then every log of the "Scrap" Details should show its event, operator, product, job sheet, date and time, scrap name and quantity with unit
    And every log of the "Scrap" Details should be inside the selected dates
    And the "Scrap Logs" count should equal the number of logs shown

  # ==================== Positive: filter ====================

  @scrapdetailsfilterscrap @positive @p1
  Scenario: Each Scrap Name filter option shows only the logs of that scrap
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User applies each "Scrap Name" filter option of the "Scrap" Details one by one
    Then each "Scrap Name" filter option should show only logs of that scrap
    And each "Scrap Name" filter option should show as many logs as its count in the filter

  @scrapdetailsfilterproduct @positive @p1
  Scenario: Each Product filter option shows only the logs of that product
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User applies each "Product" filter option of the "Scrap" Details one by one
    Then each "Product" filter option should show only logs of that product
    And each "Product" filter option should show as many logs as its count in the filter

  @scrapdetailsfilteroperator @positive @p1
  Scenario: Each Operator filter option shows only the logs of that operator
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User applies each "Operator" filter option of the "Scrap" Details one by one
    Then each "Operator" filter option should show only logs of that operator
    And each "Operator" filter option should show as many logs as its count in the filter

  @scrapdetailsfiltershift @positive @p1
  Scenario: Each Shift filter option shows as many logs as its count
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User applies each "Shift" filter option of the "Scrap" Details one by one
    Then each "Shift" filter option should show as many logs as its count in the filter

  @scrapdetailsfiltercounts @positive @p2
  Scenario: The Operator, Product and Shift filter counts each add up to the Scrap Logs count
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User notes the counts of the "Operator" filter options of the "Scrap" Details
    Then the "Operator" filter counts should add up to the "Scrap Logs" count
    When User notes the counts of the "Product" filter options of the "Scrap" Details
    Then the "Product" filter counts should add up to the "Scrap Logs" count
    When User notes the counts of the "Shift" filter options of the "Scrap" Details
    Then the "Shift" filter counts should add up to the "Scrap Logs" count

  @scrapdetailscombined @positive @p1
  Scenario: Two filters together show only the scrap logs that match both
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User clicks the Filter button of the "Scrap" Details
    And User selects the first "Product" option in the "Scrap" filter
    And User selects the first "Scrap Name" option in the "Scrap" filter
    And User clicks Apply in the "Scrap" filter
    And User reads all logs of the "Scrap" Details
    Then every log of the "Scrap" Details should be of the selected product and scrap
    And the "Scrap Logs" count should equal the number of logs shown

  @scrapdetailsclearall @positive @p2
  Scenario: Clear All removes the filter and puts the Details back on the dates they open with
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User notes the dates of the "Scrap" Details
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User notes the "Scrap Logs" count
    And User clicks the Filter button of the "Scrap" Details
    And User selects the first "Scrap Name" option in the "Scrap" filter
    And User clicks Apply in the "Scrap" filter
    Then the "Scrap Logs" count should be the count of the option selected
    When User clicks the Filter button of the "Scrap" Details
    And User clicks Clear All in the "Scrap" filter
    Then the "Scrap" Details should be back on the dates noted
    When User selects the same past day again in the "Scrap" Details
    Then the "Scrap Logs" count should be the same as noted

  # ==================== Positive: sort ====================

  # 25 Nov: every sort option (Last Updated Date, Scrap Name, Count; Asc and Desc) leaves the logs newest first
  @appdefect @scrapdetailssort @positive @p2
  Scenario: Each sort option puts the scrap logs in the right order
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User sorts the "Scrap" Details by each sort option, Ascending and then Descending
    Then each sort option should put the logs of the "Scrap" Details in the right order, Ascending and Descending

  # ==================== Positive: Download and Share ====================

  @scrapdetailsdownload @positive @p1
  Scenario: Download saves the same scrap logs the app shows
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User reads all logs of the "Scrap" Details
    And User clicks Download on the "Scrap" Details
    Then the "Scrap" download should show "Success" and "File saved successfully."
    And the downloaded file name should have the dates of the "Scrap" Details
    And every scrap entry of the "Scrap" Details should be a row of the downloaded file, and the file should have no other rows

  @scrapdetailsdownloadfiltered @positive @p2
  Scenario: Download with a filter saves only the scrap logs the filter shows
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User clicks the Filter button of the "Scrap" Details
    And User selects the first "Product" option in the "Scrap" filter
    And User clicks Apply in the "Scrap" filter
    And User reads all logs of the "Scrap" Details
    And User clicks Download on the "Scrap" Details
    Then the "Scrap" download should show "Success" and "File saved successfully."
    And every scrap entry of the "Scrap" Details should be a row of the downloaded file, and the file should have no other rows

  @scrapdetailsshare @positive @p1
  Scenario: Share offers the scrap logs file
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User clicks Download on the "Scrap" Details
    Then the "Scrap" download should show "Success" and "File saved successfully."
    When User clicks Share on the "Scrap" Details
    Then the phone's share screen should show "Sharing 1 file" with the same file

  # 25 Nov: the file writes "---" as the event of a Reminder entry, where the app shows "Reminder" (20 Nov 17:07)
  @appdefect @scrapdetailsdownloadreminder @positive @p2
  Scenario: The downloaded file names the event of a Reminder entry as the app does
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User reads all logs of the "Scrap" Details
    And User clicks Download on the "Scrap" Details
    Then the "Scrap" download should show "Success" and "File saved successfully."
    And every scrap entry of the "Scrap" Details should be a row of the downloaded file, and the file should have no other rows
    And the downloaded file should name the event of every entry as the app does, Reminder included

  # ==================== Negative ====================

  @scrapdetailsempty @negative @p2
  Scenario: A day with no scrap shows "No results found" and no Download or Share in the Scrap Details
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User clicks the Filter button of the "Scrap" Details
    And User clicks Date Range in the "Scrap" filter
    And User selects "Custom" in the "Scrap" Date Range
    And User picks the same day 1 year ago on the Custom calendar
    And User clicks Apply in the "Scrap" Date Range
    And User clicks Apply in the "Scrap" filter
    Then the "Scrap" Details should show "No results found"
    And the "Scrap Logs" count should be "0"
    And the "Scrap" Details should show neither Download nor Share
