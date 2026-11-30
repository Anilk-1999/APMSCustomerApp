@regression @downtime @downtimeanalysis
Feature: Downtime Analysis

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Navigation ====================

  @analysisscreen @navigation @p1 @smoke @sanity
  Scenario: The Analysis tab opens on the Summary's range with Total Hrs for the whole range and no error alert
    When User opens the machine's Downtime Summary in the customer app
    And User notes the Downtime Summary's range
    And User opens the Analysis tab of the Downtime Summary
    Then the Downtime Analysis path should read "Machine", "Info", "Downtime" and "Analysis"
    And the Downtime Analysis range should be the range the Downtime Summary showed
    And the Downtime Analysis Total Hrs should be the length of its range
    And the Downtime Analysis should put up no error alert

  # ==================== Positive ====================

  @appdefect @analysistoday @positive @p1 @sanity
  Scenario: Today's Analysis adds up the Summary's finished sessions, the live one left out as its note says
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    And User opens the Analysis tab of the Downtime Summary
    Then the Downtime Analysis range should be the range the Downtime Summary showed
    And every status figure of the Downtime Analysis should add up the Summary's finished sessions of that status
    And the Downtime Analysis MTTR should be the Stopped time per stop and MTBF the Running time per stop
