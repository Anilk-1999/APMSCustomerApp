@regression @downtime @downtimedaily
Feature: Downtime daily check of yesterday

  Background:
    Given the machine's statuses may follow each other only in this order:
      | From        | To                                   |
      | Log Off     | Idle                                 |
      | Idle        | Log Off, Setup, Waiting, Maintenance |
      | Setup       | Idle, Waiting                        |
      | Waiting     | Running, Stopped, Idle, Setup        |
      | Running     | Stopped                              |
      | Stopped     | Waiting, Setup                       |
      | Maintenance | Idle                                 |
      | HMI Off     | Log Off                              |
      | Bypass      | Log Off                              |
      | Any status  | Bypass, HMI Off                      |
    And any status may be followed by "Log Off" with the reason "Power Cut", as after an HMI app crash
    And a status may follow itself only after a changeover, marked with its icon on the earlier session
    And the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Positive: Summary ====================

  @summaryyesterday @positive @p1 @smoke @sanity @e2e
  Scenario: Yesterday's finished day reads in order from the bottom up, misses no time and adds up to 24 hours and to every status card
    When User opens the machine's Downtime Summary in the customer app
    And User picks yesterday in the Downtime Summary's date picker
    Then the Downtime Summary range should run over yesterday's shift day
    When User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    Then the sessions of the day should run from the oldest at the bottom to the newest at the top
    And the oldest session of the day should start at the start of the Downtime Summary range
    And the newest session of the day should end at the end of the Downtime Summary range
    And every session of the day should start at the minute the session below it ended
    And exactly one session of the day should hold midnight, lasting across it
    And the sessions of the day should add up to 24 hours
    And each session of the day should last from its start to its end
    And every session card of the day should show its number, start, end, status and duration
    And every Stopped session of the day should show its actual reason
    And every two sessions of the day next to each other should follow the allowed order
    And no session of the day should read "Data Lost"
    And every status card should show the total duration of the day's sessions of that status
    And the status cards together should show the total duration of every session of the day
    And each status card's percentage should be its share of the day's total

  @summarystatusfilteryesterday @positive @p1 @sanity
  Scenario: Each status card selected alone lists only its own sessions, adding up to its duration, for yesterday
    When User opens the machine's Downtime Summary in the customer app
    And User picks yesterday in the Downtime Summary's date picker
    Then the Downtime Summary range should run over yesterday's shift day
    When User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should have no status card selected
    And each status card selected alone should list only the sessions of its status, adding up to its duration

  # ==================== Positive: Details ====================

  @detailsyesterday @positive @p1
  Scenario: Yesterday, every status in the Details lists exactly the Summary's sessions of that status
    When User opens the machine's Downtime Summary in the customer app
    And User picks yesterday in the Downtime Summary's date picker
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    And User opens the Details tab of the Downtime Summary
    And User picks the "Yesterday" range in the Downtime Details filters
    Then the Downtime Details range should be the range the Downtime Summary showed
    And every status of the Details dropdown should list exactly the Summary's finished sessions of that status

  @detailsrangeyesterday @positive @p2
  Scenario: The "Yesterday" range of the Details filters runs over yesterday's shift day
    When User opens the machine's Downtime Summary in the customer app
    And User opens the Details tab of the Downtime Summary
    And User picks the "Yesterday" range in the Downtime Details filters
    Then the Downtime Details range should run over yesterday's shift day

  @detailsfilters @positive @p2
  Scenario: Each option of every filter of yesterday's events, or of the nearest range with events, picked alone, lists only its own events, as many as it counts
    When User opens the machine's Downtime Summary in the customer app
    And User opens the Details tab of the Downtime Summary
    And User picks the "Yesterday" range in the Downtime Details filters
    And User picks a range and a status of the Downtime Details that list events, the range on screen first
    Then each option of every filter of the Downtime Details should list only its own events, as many as it counts

  # ==================== Positive: Analysis ====================

  @analysisyesterday @positive @p1
  Scenario: Yesterday's Analysis reads as the Summary's cards, adds up its sessions, and its MTTR and MTBF follow them
    When User opens the machine's Downtime Summary in the customer app
    And User picks yesterday in the Downtime Summary's date picker
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    And User opens the Analysis tab of the Downtime Summary
    And User picks the "Yesterday" range in the Downtime Analysis
    Then the Downtime Analysis range should be the range the Downtime Summary showed
    And the Downtime Analysis Total Hrs should be the length of its range
    And every status figure of the Downtime Analysis should read as the Summary's status card
    And every status figure of the Downtime Analysis should add up the Summary's finished sessions of that status
    And the Downtime Analysis MTTR should be the Stopped time per stop and MTBF the Running time per stop
    And the Downtime Analysis should put up no error alert

  @analysishighlights @positive @p1
  Scenario: The highlights of every Analysis card follow the Summary's sessions, on yesterday or the newest day before it with such time
    When User opens the machine's Downtime Summary in the customer app
    And User picks yesterday, or the newest day before it with time in "Setup, Running, Stopped or Bypass", in the Downtime Summary's date picker
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    And User opens the Analysis tab of the Downtime Summary
    And User picks the Downtime Summary's day as a custom range in the Downtime Analysis
    Then the Downtime Analysis range should be the range the Downtime Summary showed
    And every status figure of the Downtime Analysis should read as the Summary's status card
    And the highlights of every card of the Downtime Analysis should follow the Summary's sessions of its status
    And the Downtime Analysis should put up no error alert

  @analysisrange @positive @p2
  Scenario: The "Yesterday" range of the Analysis runs over yesterday's shift day
    When User opens the machine's Downtime Summary in the customer app
    And User opens the Analysis tab of the Downtime Summary
    And User picks the "Yesterday" range in the Downtime Analysis
    Then the Downtime Analysis range should run over yesterday's shift day
    And the Downtime Analysis Total Hrs should be the length of its range

  # ==================== Sanity: every machine ====================

  @summaryallmachines @edge @p1
  Scenario: Yesterday reads complete and adds up for every machine the machine dropdown offers, machine by machine
    When User opens the machine's Downtime Summary in the customer app
    And User checks yesterday's Downtime Summary of every machine the machine dropdown offers
    Then every machine's yesterday should be complete and add up, machine by machine
