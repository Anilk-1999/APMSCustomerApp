# Notes for this feature (app facts, defects, history): docs/feature-notes/RejectionCoverage.md
@regression @rejection @rejectionsummary
Feature: Rejection Summary of the machine

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Navigation ====================

  @rejectionopen @navigation @p1 @sanity
  Scenario: The Rejection arrow opens the Rejection Summary of the machine
    When User scrolls to the "Rejection" section of the machine view
    Then the "Rejection" section should show the note "Summary of today's rejections"
    And the "Rejection" section should show a count
    When User clicks the arrow of the "Rejection" section
    Then the "Rejection" Summary should be displayed
    And the "Rejection" screen should show the machine name "<machine>" at the top
    And the "Rejection" screen path should read "Machine > Info > Rejection > Summary"
    And the "Rejection" screen should have the tabs "Summary", "Analysis" and "Details"

  @rejectionsummaryback @navigation @p2
  Scenario: The back arrow of the Rejection Summary goes back to the machine view
    When User clicks the arrow of the "Rejection" section
    Then the "Rejection" Summary should be displayed
    When User clicks the back arrow of the "Rejection" screen
    Then the machine view of "<machine>" should be displayed

  # ==================== Positive: today's records on the machine view ====================

  @rejectionlive @positive @p1 @sanity @e2e
  Scenario: The Rejection section shows up to 5 of today's latest records with all their details
    # the machine view does not update while it stays open: it is opened again for today's newest records
    When User opens the machine view of "<machine>" again from the Machines list
    And User scrolls to the "Rejection" section of the machine view
    And User notes the count and the records of the "Rejection" section
    Then the "Rejection" section should show at most 5 records
    And every record of the "Rejection" section should be from today
    And the records of the "Rejection" section should be newest first
    And every record of the "Rejection" section should show its job sheet, quantity with unit, product, operator, event and time

  @rejectionlivecount @positive @p1
  Scenario: The count on the Rejection section equals today's rejection entries in the Rejection Summary
    # the machine view does not update while it stays open: it is opened again for today's newest records
    When User opens the machine view of "<machine>" again from the Machines list
    And User scrolls to the "Rejection" section of the machine view
    And User notes the count and the records of the "Rejection" section
    And User clicks the arrow of the "Rejection" section
    And User clicks the Filter button of the "Rejection" Summary
    And User clicks Date Range in the "Rejection" filter
    And User selects "Today" in the "Rejection" Date Range
    And User clicks Apply in the "Rejection" Date Range
    And User clicks Apply in the "Rejection" filter
    Then the "Rejection" Summary should show the dates of "Today"
    And the count in the "Rejection" section should equal the rejection entries in the "Rejection" Summary

  # ==================== Positive: the date range ====================

  @rejectionsummarypresets @positive @p1
  Scenario: Each Date Range option of the Rejection Summary shows its own dates
    When User clicks the arrow of the "Rejection" section
    And User selects each Date Range option of the "Rejection" Summary one by one
    Then each Date Range option of the "Rejection" Summary should show its own dates, each day from 08:00 to 07:59 next morning

  @rejectionsummarycustom @positive @p2
  Scenario: A Custom date range shows the days picked and offers no future day
    When User clicks the arrow of the "Rejection" section
    And User clicks the Filter button of the "Rejection" Summary
    And User clicks Date Range in the "Rejection" filter
    And User selects "Custom" in the "Rejection" Date Range
    Then the Custom calendar should offer today
    And the Custom calendar should offer no day after today
    When User picks from 3 days ago to yesterday on the Custom calendar
    Then the Custom calendar should show the days picked
    When User clicks Apply in the "Rejection" Date Range
    And User clicks Apply in the "Rejection" filter
    Then the "Rejection" Summary should show the dates from 08:00 on the first day picked to 07:59 after the last day picked

  @rejectionsummarycancel @positive @p2
  Scenario: Cancel on the Date Range keeps the dates of the Rejection Summary as they were
    When User clicks the arrow of the "Rejection" section
    And User notes the dates of the "Rejection" Summary
    And User clicks the Filter button of the "Rejection" Summary
    And User clicks Date Range in the "Rejection" filter
    And User selects "Yesterday" in the "Rejection" Date Range
    And User clicks Cancel in the "Rejection" Date Range
    Then the dates in the "Rejection" filter should still be the dates noted
    When User clicks Apply in the "Rejection" filter
    Then the "Rejection" Summary should still show the dates noted

  # 24 Nov: a pull to refresh puts the dates back to the default (23 Nov 08:00 to 24 Nov 07:59) and lists nothing
  @appdefect @rejectionsummaryrefresh @positive @p2
  Scenario: Pulling the Rejection Summary down to refresh keeps the dates picked
    # past days, not the dates the Summary opens with, so that a reset shows
    When User clicks the arrow of the "Rejection" section
    And User clicks the Filter button of the "Rejection" Summary
    And User clicks Date Range in the "Rejection" filter
    And User selects "Custom" in the "Rejection" Date Range
    And User picks from 3 days ago to yesterday on the Custom calendar
    And User clicks Apply in the "Rejection" Date Range
    And User clicks Apply in the "Rejection" filter
    And User notes the dates of the "Rejection" Summary
    And User pulls the "Rejection" Summary list down to refresh
    Then the "Rejection" Summary should still show the dates noted

  # ==================== Positive: the rejection cards ====================

  @rejectionsummarycards @positive @p1
  Scenario: Every rejection card shows all its details and the count matches the cards
    When User clicks the arrow of the "Rejection" section
    And User selects the nearest Date Range option that has rejections in the "Rejection" Summary
    And User reads all cards of the "Rejection" Summary
    Then every card of the "Rejection" Summary should show its number, rejection reason, quantity with unit, number of entries and last update
    And the count on the "Rejection" Summary should equal the number of cards

  @rejectionsummarymatchesdetails @positive @p1
  Scenario: Every rejection card shows the same entries, quantity and last update as the Rejection Details for the same day
    When User clicks the arrow of the "Rejection" section
    And User clicks the "Details" tab of the "Rejection" screen
    And User selects the latest past day that has rejections in the "Rejection" Details
    And User reads all logs of the "Rejection" Details
    And User clicks the "Summary" tab of the "Rejection" screen
    And User selects the same day in the "Rejection" Summary as in the Details
    And User reads all cards of the "Rejection" Summary
    Then every card of the "Rejection" Summary should match the rejection entries, quantity and last update of its reason in the Details

  # ==================== Positive: filter ====================
  # The Rejection filter shows its options without a count, and has no Operator type (24 Nov)

  @rejectionsummaryfilterreason @positive @p1
  Scenario: Each Rejection Reason filter option shows only the card of that reason
    When User clicks the arrow of the "Rejection" section
    And User selects the nearest Date Range option that has rejections in the "Rejection" Summary
    And User reads all cards of the "Rejection" Summary
    And User applies each "Rejection Reason" filter option of the "Rejection" Summary one by one
    Then each "Rejection Reason" filter option should show only its own card
    And the "Rejection Reason" filter options together should show all the rejection entries of the "Rejection" Summary

  @rejectionsummaryfilterproduct @positive @p1
  Scenario: The Product filter options between them show all the rejection entries
    When User clicks the arrow of the "Rejection" section
    And User selects the nearest Date Range option that has rejections in the "Rejection" Summary
    And User reads all cards of the "Rejection" Summary
    And User applies each "Product" filter option of the "Rejection" Summary one by one
    Then each "Product" filter option should show at least one card
    And the "Product" filter options together should show all the rejection entries of the "Rejection" Summary

  @rejectionsummaryfiltershift @positive @p1
  Scenario: The Shift filter options between them show all the rejection entries
    When User clicks the arrow of the "Rejection" section
    And User selects the nearest Date Range option that has rejections in the "Rejection" Summary
    And User reads all cards of the "Rejection" Summary
    And User applies each "Shift" filter option of the "Rejection" Summary one by one
    Then each "Shift" filter option should show at least one card
    And the "Shift" filter options together should show all the rejection entries of the "Rejection" Summary

  @rejectionsummaryfiltercategory @positive @p1
  Scenario: The Category filter options between them show all the rejection entries
    When User clicks the arrow of the "Rejection" section
    And User selects the nearest Date Range option that has rejections in the "Rejection" Summary
    And User reads all cards of the "Rejection" Summary
    And User applies each "Category" filter option of the "Rejection" Summary one by one
    Then each "Category" filter option should show at least one card
    And the "Category" filter options together should show all the rejection entries of the "Rejection" Summary

  @rejectionsummaryclearall @positive @p2
  Scenario: Clear All removes the filter and puts the Summary back on the dates it opens with
    When User clicks the arrow of the "Rejection" section
    And User notes the dates of the "Rejection" Summary
    And User selects the nearest Date Range option that has rejections in the "Rejection" Summary
    And User reads all cards of the "Rejection" Summary
    And User clicks the Filter button of the "Rejection" Summary
    And User selects the first option of the first filter type in the "Rejection" filter
    And User clicks Apply in the "Rejection" filter
    Then the "Rejection" Summary should show only the rejection entries of the option selected
    When User clicks the Filter button of the "Rejection" Summary
    And User clicks Clear All in the "Rejection" filter
    Then the "Rejection" Summary should be back on the dates noted
    When User selects the nearest Date Range option that has rejections in the "Rejection" Summary
    Then the "Rejection" Summary should show the same cards as before

  # ==================== Positive: sort ====================

  @rejectionsummarysort @positive @p2
  Scenario: Each sort option puts the rejection cards in the right order
    When User clicks the arrow of the "Rejection" section
    And User selects the nearest Date Range option that has rejections in the "Rejection" Summary
    And User sorts the "Rejection" Summary by each sort option, Ascending and then Descending
    Then each sort option should put the cards of the "Rejection" Summary in the right order, Ascending and Descending

  # ==================== Negative ====================

  @rejectionsummaryempty @negative @p2
  Scenario: A day with no rejections shows "No results found" in the Rejection Summary
    When User clicks the arrow of the "Rejection" section
    And User clicks the Filter button of the "Rejection" Summary
    And User clicks Date Range in the "Rejection" filter
    And User selects "Custom" in the "Rejection" Date Range
    And User picks the same day 1 year ago on the Custom calendar
    And User clicks Apply in the "Rejection" Date Range
    And User clicks Apply in the "Rejection" filter
    Then the "Rejection" Summary should show "No results found"
    And the count on the "Rejection" Summary should be "0"
