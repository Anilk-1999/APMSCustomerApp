@regression @downtime @downtimedetails
Feature: Downtime Details

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Navigation ====================

  @detailsscreen @navigation @p1 @smoke @sanity
  Scenario: The Details tab opens on the Summary's range with the status dropdown, the event count and the live-session note
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    And User opens the Details tab of the Downtime Summary
    Then the Downtime Details path should read "Machine", "Info", "Downtime" and "Details"
    And the Downtime Details range should be the range the Downtime Summary showed
    And the Downtime Details status dropdown should show "Setup"
    And the Downtime Details status dropdown should offer "Setup", "Running", "Waiting", "Stopped", "Maintenance" and "Bypass"
    And the Downtime Details should show the note "Note: Live session data is not considered."

  # ==================== Positive ====================

  @detailstoday @positive @p1 @sanity @e2e
  Scenario: Today, every status in the Details lists exactly the Summary's finished sessions of that status, the live one left out
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    And User opens the Details tab of the Downtime Summary
    Then every status of the Details dropdown should list exactly the Summary's finished sessions of that status

  # ==================== Negative ====================

  @detailsnodata @negative @p2
  Scenario: A range without sessions shows "No Events Occurred" with an Event List of 0
    When User opens the machine's Downtime Summary in the customer app
    And User opens the Details tab of the Downtime Summary
    And User picks the same day a year ago as a custom range in the Downtime Details filters
    Then the Downtime Details should show "No Events Occurred" with an Event List of 0

  # ==================== Boundary values ====================

  @detailsfuturedate @bva @p2
  Scenario: The custom range calendar offers today but not tomorrow
    When User opens the machine's Downtime Summary in the customer app
    And User opens the Details tab of the Downtime Summary
    Then the Downtime Details custom calendar should not offer tomorrow

  # ==================== Stop authorization ====================

  @authorization @detailsauthorize @positive @p1
  Scenario: Authorizing a stop's reason with a comment closes it, and the Details and the Summary both show it
    When User opens the machine's Downtime Summary in the customer app
    And User opens the Details tab of the Downtime Summary
    And User picks the "This week" range in the Downtime Details filters
    And User picks "Stopped" in the Downtime Details status dropdown
    And User opens the sheet of the newest Unauthorized Stopped session that offers "+ Authorize Reason"
    Then the picked session's sheet should read "Unauthorized"
    And the picked session's sheet should offer "Edit"
    When User taps "+ Authorize Reason" on the picked session's sheet
    And User picks the first authorized reason the popup offers
    And User types a comment for the picked session
    And User submits the stop popup
    Then the app should confirm "Updated Successfully."
    And the picked session should read "Closed" with the authorized reason in the Downtime Details list
    When User opens the picked session's sheet in the Downtime Details
    Then the picked session's sheet should read "Closed"
    And the picked session's sheet should show the authorized reason, who authorized it and the comment
    And the picked session's sheet should offer no "Edit" and no "+ Authorize Reason"
    When User closes the picked session's sheet
    Then the picked session's Summary card should read the authorized reason, show the "Comment" icon and no Unauthorized mark

  @authorization @detailsauthorizenoreason @negative @p2
  Scenario: Submitting a stop's authorization without an authorized reason saves nothing, so it stays Unauthorized
    When User opens the machine's Downtime Summary in the customer app
    And User opens the Details tab of the Downtime Summary
    And User picks the "This week" range in the Downtime Details filters
    And User picks "Stopped" in the Downtime Details status dropdown
    And User opens the sheet of the newest Unauthorized Stopped session that offers "+ Authorize Reason"
    And User taps "+ Authorize Reason" on the picked session's sheet
    And User submits the stop popup
    Then the picked session should still read "Unauthorized" in the Downtime Details list
