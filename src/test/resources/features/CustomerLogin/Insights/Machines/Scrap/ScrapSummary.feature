# Notes for this feature (app facts, defects, history): docs/feature-notes/ScrapCoverage.md
@regression @scrap @scrapsummary
Feature: Scrap Summary of the machine

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Navigation ====================

  @scrapopen @navigation @p1 @sanity
  Scenario: The Scrap arrow opens the Scrap Summary of the machine
    When User scrolls to the "Scrap" section of the machine view
    Then the "Scrap" section should show the note "Summary of today's scrap"
    And the "Scrap" section should show a count
    When User clicks the arrow of the "Scrap" section
    Then the "Scrap" Summary should be displayed
    And the "Scrap" screen should show the machine name "<machine>" at the top
    And the "Scrap" screen path should read "Machine > Info > Scrap > Summary"
    And the "Scrap" screen should have the tabs "Summary", "Analysis" and "Details"

  @scrapsummaryback @navigation @p2
  Scenario: The back arrow of the Scrap Summary goes back to the machine view
    When User clicks the arrow of the "Scrap" section
    Then the "Scrap" Summary should be displayed
    When User clicks the back arrow of the "Scrap" screen
    Then the machine view of "<machine>" should be displayed

  # ==================== Positive: today's records on the machine view ====================

  @scraplive @positive @p1 @sanity @e2e
  Scenario: The Scrap section shows up to 5 of today's latest records with all their details
    # the machine view does not update while it stays open: it is opened again for today's newest records
    When User opens the machine view of "<machine>" again from the Machines list
    And User scrolls to the "Scrap" section of the machine view
    And User notes the count and the records of the "Scrap" section
    Then the "Scrap" section should show at most 5 records
    And every record of the "Scrap" section should be from today
    And the records of the "Scrap" section should be newest first
    And every record of the "Scrap" section should show its job sheet, quantity with unit, product, operator, event and time

  @scraplivecount @positive @p1
  Scenario: The count on the Scrap section equals today's scrap events in the Scrap Summary
    # the machine view does not update while it stays open: it is opened again for today's newest records
    When User opens the machine view of "<machine>" again from the Machines list
    And User scrolls to the "Scrap" section of the machine view
    And User notes the count and the records of the "Scrap" section
    And User clicks the arrow of the "Scrap" section
    And User clicks the Filter button of the "Scrap" Summary
    And User clicks Date Range in the "Scrap" filter
    And User selects "Today" in the "Scrap" Date Range
    And User clicks Apply in the "Scrap" Date Range
    And User clicks Apply in the "Scrap" filter
    Then the "Scrap" Summary should show the dates of "Today"
    And the count in the "Scrap" section should equal the scrap events in the "Scrap" Summary

  # ==================== Positive: the date range ====================

  @scrapsummarypresets @positive @p1
  Scenario: Each Date Range option of the Scrap Summary shows its own dates
    When User clicks the arrow of the "Scrap" section
    And User selects each Date Range option of the "Scrap" Summary one by one
    Then each Date Range option of the "Scrap" Summary should show its own dates, each day from 08:00 to 07:59 next morning

  @scrapsummarycustom @positive @p2
  Scenario: A Custom date range shows the days picked and offers no future day
    When User clicks the arrow of the "Scrap" section
    And User clicks the Filter button of the "Scrap" Summary
    And User clicks Date Range in the "Scrap" filter
    And User selects "Custom" in the "Scrap" Date Range
    Then the Custom calendar should offer today
    And the Custom calendar should offer no day after today
    When User picks from 3 days ago to yesterday on the Custom calendar
    Then the Custom calendar should show the days picked
    When User clicks Apply in the "Scrap" Date Range
    And User clicks Apply in the "Scrap" filter
    Then the "Scrap" Summary should show the dates from 08:00 on the first day picked to 07:59 after the last day picked

  @scrapsummarycancel @positive @p2
  Scenario: Cancel on the Date Range keeps the dates of the Scrap Summary as they were
    When User clicks the arrow of the "Scrap" section
    And User notes the dates of the "Scrap" Summary
    And User clicks the Filter button of the "Scrap" Summary
    And User clicks Date Range in the "Scrap" filter
    And User selects "Yesterday" in the "Scrap" Date Range
    And User clicks Cancel in the "Scrap" Date Range
    Then the dates in the "Scrap" filter should still be the dates noted
    When User clicks Apply in the "Scrap" filter
    Then the "Scrap" Summary should still show the dates noted

  # 24 Nov: a pull to refresh puts the dates back to the default (23 Nov 08:00 to 24 Nov 07:59) and lists nothing
  @appdefect @scrapsummaryrefresh @positive @p2
  Scenario: Pulling the Scrap Summary down to refresh keeps the dates picked
    # past days, not the dates the Summary opens with, so that a reset shows
    When User clicks the arrow of the "Scrap" section
    And User clicks the Filter button of the "Scrap" Summary
    And User clicks Date Range in the "Scrap" filter
    And User selects "Custom" in the "Scrap" Date Range
    And User picks from 3 days ago to yesterday on the Custom calendar
    And User clicks Apply in the "Scrap" Date Range
    And User clicks Apply in the "Scrap" filter
    And User notes the dates of the "Scrap" Summary
    And User pulls the "Scrap" Summary list down to refresh
    Then the "Scrap" Summary should still show the dates noted

  # ==================== Positive: the scrap cards ====================

  @scrapsummarycards @positive @p1
  Scenario: Every scrap card shows all its details and the count matches the cards
    When User clicks the arrow of the "Scrap" section
    And User selects the nearest Date Range option that has scrap in the "Scrap" Summary
    And User reads all cards of the "Scrap" Summary
    Then every card of the "Scrap" Summary should show its number, scrap name, quantity with unit, number of events and last update
    And the count on the "Scrap" Summary should equal the number of cards

  @scrapsummarymatchesdetails @positive @p1
  Scenario: Every scrap card shows the same events, quantity and last update as the Scrap Details for the same day
    When User clicks the arrow of the "Scrap" section
    And User clicks the "Details" tab of the "Scrap" screen
    And User selects the latest past day that has scrap in the "Scrap" Details
    And User reads all logs of the "Scrap" Details
    And User clicks the "Summary" tab of the "Scrap" screen
    And User selects the same day in the "Scrap" Summary as in the Details
    And User reads all cards of the "Scrap" Summary
    Then every card of the "Scrap" Summary should match the scrap events, quantity and last update of its scrap in the Details

  # ==================== Positive: filter ====================

  @scrapsummaryfilterscrap @positive @p1
  Scenario: Each Scrap Name filter option shows only the card of that scrap
    When User clicks the arrow of the "Scrap" section
    And User selects the nearest Date Range option that has scrap in the "Scrap" Summary
    And User applies each "Scrap Name" filter option of the "Scrap" Summary one by one
    Then each "Scrap Name" filter option should show only its own card
    And each "Scrap Name" filter option should show as many scrap events as its count in the filter

  @scrapsummaryfilterproduct @positive @p1
  Scenario: Each Product filter option shows as many scrap events as its count
    When User clicks the arrow of the "Scrap" section
    And User selects the nearest Date Range option that has scrap in the "Scrap" Summary
    And User applies each "Product" filter option of the "Scrap" Summary one by one
    Then each "Product" filter option should show as many scrap events as its count in the filter

  @scrapsummaryfilteroperator @positive @p1
  Scenario: Each Operator filter option shows as many scrap events as its count
    When User clicks the arrow of the "Scrap" section
    And User selects the nearest Date Range option that has scrap in the "Scrap" Summary
    And User applies each "Operator" filter option of the "Scrap" Summary one by one
    Then each "Operator" filter option should show as many scrap events as its count in the filter

  @scrapsummaryfiltershift @positive @p1
  Scenario: Each Shift filter option shows as many scrap events as its count
    When User clicks the arrow of the "Scrap" section
    And User selects the nearest Date Range option that has scrap in the "Scrap" Summary
    And User applies each "Shift" filter option of the "Scrap" Summary one by one
    Then each "Shift" filter option should show as many scrap events as its count in the filter

  @scrapsummaryclearall @positive @p2
  Scenario: Clear All removes the filter and puts the Summary back on the dates it opens with
    When User clicks the arrow of the "Scrap" section
    And User notes the dates of the "Scrap" Summary
    And User selects the nearest Date Range option that has scrap in the "Scrap" Summary
    And User reads all cards of the "Scrap" Summary
    And User clicks the Filter button of the "Scrap" Summary
    And User selects the first option of the first filter type in the "Scrap" filter
    And User clicks Apply in the "Scrap" filter
    Then the "Scrap" Summary should show only the scrap events of the option selected
    When User clicks the Filter button of the "Scrap" Summary
    And User clicks Clear All in the "Scrap" filter
    Then the "Scrap" Summary should be back on the dates noted
    When User selects the nearest Date Range option that has scrap in the "Scrap" Summary
    Then the "Scrap" Summary should show the same cards as before

  # ==================== Positive: sort ====================

  @scrapsummarysort @positive @p2
  Scenario: Each sort option puts the scrap cards in the right order
    When User clicks the arrow of the "Scrap" section
    And User selects the nearest Date Range option that has scrap in the "Scrap" Summary
    And User sorts the "Scrap" Summary by each sort option, Ascending and then Descending
    Then each sort option should put the cards of the "Scrap" Summary in the right order, Ascending and Descending

  # ==================== Negative ====================

  @scrapsummaryempty @negative @p2
  Scenario: A day with no scrap shows "No results found" in the Scrap Summary
    When User clicks the arrow of the "Scrap" section
    And User clicks the Filter button of the "Scrap" Summary
    And User clicks Date Range in the "Scrap" filter
    And User selects "Custom" in the "Scrap" Date Range
    And User picks the same day 1 year ago on the Custom calendar
    And User clicks Apply in the "Scrap" Date Range
    And User clicks Apply in the "Scrap" filter
    Then the "Scrap" Summary should show "No results found"
    And the count on the "Scrap" Summary should be "0"
