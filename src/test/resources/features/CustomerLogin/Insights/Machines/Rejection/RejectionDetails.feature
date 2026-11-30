# Notes for this feature (app facts, defects, history): docs/feature-notes/RejectionCoverage.md
@regression @rejection @rejectiondetails
Feature: Rejection Details of the machine

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Navigation ====================

  @rejectiondetailsopen @navigation @p1 @sanity
  Scenario: Open the Rejection Details and see the Rejection Logs with Download and Share
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    Then the "Rejection" Details should be displayed
    And the "Rejection" screen path should read "Machine > Info > Rejection > Details"
    And the "Rejection" screen should show the machine name "<machine>" at the top
    And the "Rejection" Details should show "Rejection Logs" with a count
    When User selects the latest past day that has rejections in the "Rejection" Details
    Then the "Rejection" Details should show the Download and Share buttons

  @rejectiondetailsback @navigation @p2
  Scenario: The back arrow of the Rejection Details goes back to the machine view
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    Then the "Rejection" Details should be displayed
    When User clicks the back arrow of the "Rejection" screen
    Then the machine view of "<machine>" should be displayed

  # User, 25 Nov: the dates picked on the Analysis or the Details stay between these two tabs; moving to the Summary
  # puts them back
  @rejectiondetailstabkeep @navigation @p2
  Scenario: The dates picked on the Rejection Details stay when moving to the Analysis and back
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User notes the dates of the "Rejection" Details
    And User clicks the "Analysis" tab of the "Rejection" screen
    Then the "Rejection" Analysis should still show the dates noted
    When User clicks the "Details" tab of the "Rejection" screen
    Then the "Rejection" Details should still show the dates noted

  @rejectiondetailstabfromanalysis @navigation @p2
  Scenario: The dates picked on the Rejection Analysis are the dates of the Details too
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Analysis" tab of the "Rejection" screen
    And User clicks the Date Range button of the "Rejection" Analysis
    And User selects "Custom" in the "Rejection" Date Range
    And User picks from 3 days ago to yesterday on the Custom calendar
    And User clicks Apply in the "Rejection" Date Range
    And User clicks the "Details" tab of the "Rejection" screen
    Then the "Rejection" Details should show the dates from 08:00 on the first day picked to 07:59 after the last day picked

  @rejectiondetailstabsummary @navigation @p2
  Scenario: Moving to the Summary puts the Rejection Details back on the dates they open with
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User notes the dates of the "Rejection" Details
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User clicks the "Summary" tab of the "Rejection" screen
    And User clicks the "Details" tab of the "Rejection" screen
    Then the "Rejection" Details should be back on the dates noted

  # ==================== Positive: the date range ====================

  @rejectiondetailspresets @positive @p1 @sanity
  Scenario: Each Date Range option of the Rejection Details shows its own dates
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects each Date Range option of the "Rejection" Details one by one
    Then each Date Range option of the "Rejection" Details should show its own dates, each day from 08:00 to 07:59 next morning

  @rejectiondetailscustom @positive @p2
  Scenario: A Custom date range of the Rejection Details shows the days picked
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User clicks the Filter button of the "Rejection" Details
    And User clicks Date Range in the "Rejection" filter
    And User selects "Custom" in the "Rejection" Date Range
    And User picks from 3 days ago to yesterday on the Custom calendar
    And User clicks Apply in the "Rejection" Date Range
    And User clicks Apply in the "Rejection" filter
    Then the "Rejection" Details should show the dates from 08:00 on the first day picked to 07:59 after the last day picked

  @rejectiondetailscancel @positive @p2
  Scenario: Cancel on the Date Range keeps the dates of the Rejection Details as they were
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User notes the dates of the "Rejection" Details
    And User clicks the Filter button of the "Rejection" Details
    And User clicks Date Range in the "Rejection" filter
    And User selects "Yesterday" in the "Rejection" Date Range
    And User clicks Cancel in the "Rejection" Date Range
    Then the dates in the "Rejection" filter should still be the dates noted
    When User clicks Apply in the "Rejection" filter
    Then the "Rejection" Details should still show the dates noted

  # 24 Nov: a pull to refresh puts the dates back to the default (23 Nov 08:00 to 24 Nov 07:59) and lists nothing
  @appdefect @rejectiondetailsrefresh @positive @p2
  Scenario: Pulling the Rejection Details down to refresh keeps the dates picked
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User notes the dates of the "Rejection" Details
    And User pulls the "Rejection" Details list down to refresh
    Then the "Rejection" Details should still show the dates noted

  # ==================== Positive: the logs ====================

  @rejectiondetailscards @positive @p1
  Scenario: Every rejection log shows all its details and the Rejection Logs count is right
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    Then every log of the "Rejection" Details should show its event, operator, product, job sheet, date and time, rejection reason and quantity with unit
    And every log of the "Rejection" Details should be inside the selected dates
    And the "Rejection Logs" count should equal the number of logs shown

  # ==================== Positive: filter ====================
  # The Rejection filter shows its options without a count, and has no Operator type (24 Nov)

  @rejectiondetailsfilterreason @positive @p1
  Scenario: Each Rejection Reason filter option shows only the logs of that reason, and together they show every log
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    And User applies each "Rejection Reason" filter option of the "Rejection" Details one by one
    Then each "Rejection Reason" filter option should show only logs of that reason
    And the "Rejection Reason" filter options together should show every log of the "Rejection" Details

  @rejectiondetailsfilterproduct @positive @p1
  Scenario: Each Product filter option shows only the logs of that product, and together they show every log
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    And User applies each "Product" filter option of the "Rejection" Details one by one
    Then each "Product" filter option should show only logs of that product
    And the "Product" filter options together should show every log of the "Rejection" Details

  @rejectiondetailsfiltershift @positive @p1 @e2e
  Scenario: The Shift filter options between them show every rejection log of the day
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    And User applies each "Shift" filter option of the "Rejection" Details one by one
    Then each "Shift" filter option should show at least one log
    And the "Shift" filter options together should show every log of the "Rejection" Details

  @rejectiondetailsfiltercategory @positive @p1
  Scenario: The Category filter options between them show every rejection log of the day
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    And User applies each "Category" filter option of the "Rejection" Details one by one
    Then each "Category" filter option should show at least one log
    And the "Category" filter options together should show every log of the "Rejection" Details

  @rejectiondetailscombined @positive @p1
  Scenario: Two filters together show only the rejection logs that match both
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User clicks the Filter button of the "Rejection" Details
    And User selects the first "Product" option in the "Rejection" filter
    And User selects the first "Rejection Reason" option in the "Rejection" filter
    And User clicks Apply in the "Rejection" filter
    And User reads all logs of the "Rejection" Details
    Then every log of the "Rejection" Details should be of the selected product and reason
    And the "Rejection Logs" count should equal the number of logs shown

  @rejectiondetailsclearall @positive @p2
  Scenario: Clear All removes the filter and puts the Details back on the dates they open with
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User notes the dates of the "Rejection" Details
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User notes the "Rejection Logs" count
    And User clicks the Filter button of the "Rejection" Details
    And User selects the first "Rejection Reason" option in the "Rejection" filter
    And User clicks Apply in the "Rejection" filter
    Then the "Rejection Logs" count should be the count of the option selected
    When User clicks the Filter button of the "Rejection" Details
    And User clicks Clear All in the "Rejection" filter
    Then the "Rejection" Details should be back on the dates noted
    When User selects the same past day again in the "Rejection" Details
    Then the "Rejection Logs" count should be the same as noted

  # ==================== Positive: sort ====================

  # 25 Nov: Last Updated Date orders the logs both ways; Rejection Name and Count leave them in no order of the reason or
  # quantity a log shows (Count Asc: 6, 6, 0, 0, 1 ... 2, 222) - what these two sort by is to be confirmed by the dev team
  @appdefect @rejectiondetailssort @positive @p2
  Scenario: Each sort option puts the rejection logs in the right order
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User sorts the "Rejection" Details by each sort option, Ascending and then Descending
    Then each sort option should put the logs of the "Rejection" Details in the right order, Ascending and Descending

  # ==================== Positive: Download and Share ====================

  @rejectiondetailsdownload @positive @p1
  Scenario: Download saves the same rejection logs the app shows
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    And User clicks Download on the "Rejection" Details
    Then the "Rejection" download should show "Success" and "File saved successfully."
    And the downloaded file name should have the dates of the "Rejection" Details
    And every rejection entry of the "Rejection" Details should be a row of the downloaded file, and the file should have no other rows

  @rejectiondetailsdownloadfiltered @positive @p2
  Scenario: Download with a filter saves only the rejection logs the filter shows
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User clicks the Filter button of the "Rejection" Details
    And User selects the first "Product" option in the "Rejection" filter
    And User clicks Apply in the "Rejection" filter
    And User reads all logs of the "Rejection" Details
    And User clicks Download on the "Rejection" Details
    Then the "Rejection" download should show "Success" and "File saved successfully."
    And every rejection entry of the "Rejection" Details should be a row of the downloaded file, and the file should have no other rows

  @rejectiondetailsshare @positive @p1
  Scenario: Share offers the rejection logs file
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User clicks Download on the "Rejection" Details
    Then the "Rejection" download should show "Success" and "File saved successfully."
    When User clicks Share on the "Rejection" Details
    Then the phone's share screen should show "Sharing 1 file" with the same file

  # ==================== Negative ====================

  @rejectiondetailsempty @negative @p2
  Scenario: A day with no rejections shows "No results found" and no Download or Share in the Rejection Details
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User clicks the Filter button of the "Rejection" Details
    And User clicks Date Range in the "Rejection" filter
    And User selects "Custom" in the "Rejection" Date Range
    And User picks the same day 1 year ago on the Custom calendar
    And User clicks Apply in the "Rejection" Date Range
    And User clicks Apply in the "Rejection" filter
    Then the "Rejection" Details should show "No results found"
    And the "Rejection Logs" count should be "0"
    And the "Rejection" Details should show neither Download nor Share
