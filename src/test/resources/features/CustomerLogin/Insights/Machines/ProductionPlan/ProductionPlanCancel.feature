# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductionPlanCancel.md
@regression @productionplan @ppcancel
Feature: Cancel a New Production Plan - Insights > Machines > machine view > Production Plan list

  A New production plan is cancelled from the machine's Production Plan list (swipe, Cancel, a reason, "Yes,
  Cancel") and read back under Cancelled with the date, the user and the reason. Only a New plan can be cancelled.
  Only plans created by automation (Instruction "AUTO PLAN ...") are ever cancelled.
  Lines marked "# confirm on the first run" hold texts or rules the app has not shown yet.

  Background:
    Given the machine view of "Quick QA APMS Production Machine" is open
    When User scrolls to the machine's Production Plan section
    Then the machine's Production Plan section should read "All production plan on the machine"

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Swiping a New plan left shows Edit, Reschedule and Cancel
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    Then the plan's "Edit" action should be visible
    And the plan's "Reschedule" action should be visible
    And the plan's "Cancel" action should be visible

  @navigation @p1 @sanity
  Scenario: Cancel opens the Cancel Record popup for that plan
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    Then the "Cancel Record" popup should be displayed
    And the cancel popup should show the plan's number
    And the cancel popup should read "Are you sure you want to cancel this record?"
    And the cancel popup should read "Please provide a reason for cancellation and confirm your action"
    And the cancel popup should show the "Reason to Cancel *" field
    And the cancel reason should read ""
    And the cancel popup's "Yes, Cancel" button should be visible

  @navigation @p1
  Scenario: Closing the Cancel Record popup with its X keeps the plan New
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User closes the cancel popup with its X
    Then the cancel popup should be closed
    And that plan should be listed as "New"

  @navigation @p1
  Scenario: Closing the popup after typing a reason asks first - "Yes, Exit" keeps the plan New
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User types "Typed and then left" into the cancel reason
    And User closes the cancel popup with its X
    Then the Confirmation Alert should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit ? Any unsaved changes will be lost."
    When User confirms the Confirmation Alert with "Yes, Exit"
    Then the cancel popup should be closed
    And that plan should be listed as "New"

  # ---------- Positive - every cancel is read back in the list, the Cancelled list and its details ----------

  @positive @p1
  Scenario: Cancel a New plan - it leaves the list and is listed under Cancelled with the user and the reason
    Given a New production plan created by automation is listed on the machine
    And the machine's "New" plan count is noted
    When User clicks the "New" Production Plan cell
    And that plan's Job Schedule is noted
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User enters a new automation cancel reason
    And User clicks "Yes, Cancel" on the cancel popup
    Then the cancel popup should be closed
    And the cancelled plan should no longer be listed
    When User clicks the list back arrow
    Then the machine's "New" plan count should be one less than noted
    When User clicks the "Cancelled" Production Plan cell
    Then the Cancelled list should show the cancelled plan
    And the cancelled card should read "Quick QA APMS Production Machine"
    And the cancelled card should read "Cancelled"
    And the cancelled card should read "Anil Kumar M"
    And the cancelled card should show the cancel reason
    When User opens the cancelled plan
    Then the "Cancelled Plan Details" popup should be displayed
    And the cancelled plan details should show the plan's number
    And the cancelled plan details should read "Quick QA APMS Production Machine"
    And the cancelled plan details should show the plan's Job Schedule as its start
    And the cancelled plan details should show the plan's Instruction
    And the cancelled plan details should read "Anil Kumar M"
    And the cancelled plan details should show the cancel reason

  @positive @p1 @e2e
  Scenario: Cancel a plan with a 250-character reason - the whole reason is kept
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User enters a 250-character automation cancel reason
    Then the cancel reason should hold 250 characters
    When User clicks "Yes, Cancel" on the cancel popup
    Then the cancelled plan should no longer be listed
    When User clicks the list back arrow
    And User clicks the "Cancelled" Production Plan cell
    Then the cancelled card should show the cancel reason
    When User opens the cancelled plan
    Then the cancelled plan details should show the cancel reason

  @positive @p1
  Scenario: Cancel a plan with letters, digits and symbols in the reason
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User enters "Shift-2 change: line #4 down (50%) & re-plan @ 10:30" as the cancel reason and keeps it
    And User clicks "Yes, Cancel" on the cancel popup
    Then the cancelled plan should no longer be listed
    When User clicks the list back arrow
    And User clicks the "Cancelled" Production Plan cell
    Then the cancelled card should show the cancel reason
    When User opens the cancelled plan
    Then the cancelled plan details should show the cancel reason

  # ---------- Negative - nothing is cancelled ----------

  @negative @p1
  Scenario: "Yes, Cancel" with no reason is refused and the plan stays New
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User clicks "Yes, Cancel" on the cancel popup expecting a refusal
    Then the Cancel Record popup should still be open
    And the cancel reason should show "This field is required"
    When User closes the cancel popup with its X
    Then the cancel popup should be closed
    And that plan should be listed as "New"

  @negative @p1
  Scenario: A reason of only spaces is refused and the plan stays New
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User types "   " into the cancel reason
    And User clicks "Yes, Cancel" on the cancel popup expecting a refusal
    Then the Cancel Record popup should still be open
    And the cancel reason should show "This field is required"
    When User closes the cancel popup with its X
    Then no Confirmation Alert should appear
    And the cancel popup should be closed
    And that plan should be listed as "New"

  @needsdata @negative @p1
  Scenario: An In Progress plan offers no actions - it cannot be cancelled
    When User clicks the "New" Production Plan cell
    And the list has a plan in "In Progress" status
    And User swipes that plan left to see its actions
    Then the plan should show no actions

  @negative @p1
  Scenario: An On Hold plan offers only Completed - it cannot be cancelled
    When User clicks the "New" Production Plan cell
    And the list has a plan in "On Hold" status
    And User swipes that plan left to see its actions
    Then the plan should show only the "Completed" action

  # ---------- Edge cases ----------

  @edge @p1
  Scenario: Closing the Confirmation Alert keeps the Cancel Record popup and the typed reason
    # confirm on the first run: that the alert's X goes back to the popup with the reason kept
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User types "Typed and kept" into the cancel reason
    And User closes the cancel popup with its X
    Then the Confirmation Alert should be displayed
    When User closes the Confirmation Alert
    Then the Cancel Record popup should still be open
    And the cancel reason should read "Typed and kept"
    When User closes the cancel popup with its X
    And User confirms the Confirmation Alert with "Yes, Exit"
    Then the cancel popup should be closed

  @edge @p1
  Scenario: A reason typed and left is gone when Cancel is opened again
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User types "Typed and then left" into the cancel reason
    And User closes the cancel popup with its X
    And User confirms the Confirmation Alert with "Yes, Exit"
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    Then the cancel reason should read ""
    When User closes the cancel popup with its X
    Then the cancel popup should be closed

  # ---------- Boundary values (BVA) ----------

  @bva @p1
  Scenario: The cancel reason stops at 250 characters
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User types 251 characters into the cancel reason
    Then the cancel reason should hold 250 characters
    And the cancel reason label should read "Reason to Cancel (250/250) *"
    When User closes the cancel popup with its X
    And User confirms the Confirmation Alert with "Yes, Exit"
    Then the cancel popup should be closed

  @bva @p1
  Scenario: A one-character reason cancels the plan
    Given the New list is open with a New plan created by automation
    And User swipes that plan left
    And User clicks the plan's "Cancel" action
    And User enters "X" as the cancel reason and keeps it
    And User clicks "Yes, Cancel" on the cancel popup
    Then the cancelled plan should no longer be listed
    When User clicks the list back arrow
    And User clicks the "Cancelled" Production Plan cell
    Then the cancelled card should show the cancel reason
