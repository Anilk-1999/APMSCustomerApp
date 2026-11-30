# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductSetup.md
@regression @hmi @hmiproductionflow @productsetup
Feature: Product setup on the machine's HMI, checked in the customer app - Insights > Machines > HMI production flow

  From IDLE the operator sets the machine up on the HMI (setup type, job sheet, product), holds, extends or exits
  the setup and gets it approved with the customer app's QR Scan; every HMI step is checked again in the customer app.
  Test data - nothing is fixed here; the run finds it first and prints it in the report:
    <machine>                     the machine the HMI is registered to
    <unit>                        the machine's unit
    <team>                        the operator team that signs in
    <lead>                        the team lead of <team>
    <setup type>                  the machine's setup type with the shortest Product Setup time
    <setup type time>             the Product Setup time of <setup type>
    <long setup type>             the shortest setup type of at least 3 minutes (time for the QR scan)
    <full flow setup type>        the shortest setup type of at least 6 minutes (a whole setup fits in it)
    <full flow setup type time>   the Product Setup time of <full flow setup type>
    <custom time>                 the extend time set on the HMI's CUSTOM TIME drums
    <job sheet>                   a job sheet the run creates in the customer app for this machine
    <product>                     the product of <job sheet>
    <serial>                      the raw material serial <job sheet> was created with
    <approver>                    the user the customer app is logged in as
    <setup approval type>         who may approve the setup verification: Self, Team or Role
    <hold reason>                 the first reason the HMI lists when the setup is held
    <exit reason>                 the first reason the HMI lists when the setup is exited
    <logout reason>               the first logout reason the HMI lists
    <raw material>                the first raw material the HMI offers for the job sheet
    <scrap>                       the first scrap the HMI scrap entry lists
    <scrap unit>                  the unit of <scrap>
    <rejection reason>            the first reason the HMI rejection entry lists
    <scrap qty>                   a random quantity (2 to 9) typed on the HMI for the scrap
    <rejected pcs>                a random quantity (2 to 9) typed on the HMI for the rejection
    <conversion>                  the product's conversion value as the HMI shows it before the approval
    <conversion unit>             the unit of <conversion>
    <time>                        any time the app writes in a notification or card (only its form is checked)
    <duration>                    any setup or session duration the app writes (only its form is checked)

  Background:
    Given the HMI is connected over USB
    And the HMI is registered to its machine
    And the run's test data is found on the HMI and in the customer app
    And the customer app shows the Information of "<machine>"

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Machine Setup on IDLE offers exactly the setup types subscribed to the machine
    Given the team "<team>" is signed in on the HMI with only its lead
    When User notes the product setup types subscribed to the machine in the customer app
    And User taps "Machine Setup" on the HMI
    Then the HMI should list exactly the noted product setup types
    And the HMI setup types title should count the setup types listed
    And the HMI "Continue" button should be disabled
    And the HMI "Cancel" button should be enabled

  @navigation @p1 @sanity
  Scenario: Cancel on the setup types returns to IDLE
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Machine Setup" on the HMI
    And User taps "Cancel" on the HMI
    Then the HMI status should read "IDLE"
    And the HMI IDLE should show the team "<team>"

  @navigation @p1
  Scenario: Continue opens the job sheets with the first one selected, and Back returns to the setup types
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Machine Setup" on the HMI
    And User picks the setup type "<setup type>" on the HMI
    Then the HMI "Continue" button should be enabled
    When User taps "Continue" on the HMI
    Then the HMI job sheets should be open with the first job sheet selected
    And the HMI should show "Product View"
    And the HMI should show "Job Sheet View"
    And the HMI should show the icon "Refresh Job Sheet"
    And the HMI "Continue" button should be disabled
    When User taps "Back" on the HMI
    Then the HMI should list exactly the setup types again with "<setup type>" offered

  @navigation @p1
  Scenario: The run's job sheet lists its product, marked as needing setup verification
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Machine Setup" on the HMI
    And User picks the setup type "<setup type>" on the HMI
    And User taps "Continue" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    Then the HMI job sheet "<job sheet>" should list the product "<product>" marked "Setup verification required"
    When User picks the product "<product>" on the HMI
    Then the HMI "Continue" button should be enabled

  @navigation @p1
  Scenario: Product View lists the products first, then the job sheets of the product picked
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Machine Setup" on the HMI
    And User picks the setup type "<setup type>" on the HMI
    And User taps "Continue" on the HMI
    And User switches the HMI selection to Product View
    Then the HMI Product View should list the product "<product>" marked "Setup verification required"
    When User picks the product "<product>" in the HMI Product View
    Then the HMI Product View should list the job sheet "<job sheet>" for it
    When User switches the HMI selection to Job Sheet View
    Then the HMI job sheets should be open with the first job sheet selected

  @navigation @p1
  Scenario: The start popup counts down, and going back keeps the job sheet and the product
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Machine Setup" on the HMI
    And User picks the setup type "<setup type>" on the HMI
    And User taps "Continue" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI should show "Start machine setup?"
    And the HMI should show "Confirm to start the setup now, or go back and change the job sheet / product selection. The setup starts on its own when the timer ends."
    And the HMI start popup should be counting down
    When User goes back from the HMI start popup
    Then the HMI job sheet "<job sheet>" should list the product "<product>" marked "Setup verification required"
    And the HMI status should read "IDLE"

  # ---------- Positive - every saved value is read back ----------

  @positive @p1
  Scenario: Confirm starts the setup - the HMI shows the setup type's timer and the job sheet, and the customer app records the start
    Given the team "<team>" is signed in on the HMI with only its lead
    When User notes the product setup types subscribed to the machine in the customer app
    And User notes the newest notification of the machine in the customer app
    And User taps "Machine Setup" on the HMI
    And User picks the setup type "<setup type>" on the HMI
    And User taps "Continue" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    And User taps "Confirm" on the HMI
    Then the HMI status should change to "SETUP"
    And the HMI setup timer should start from the product setup time the customer app shows for "<setup type>"
    And the HMI setup timer should show "<setup type>" counting down from at most "<setup type time>"
    And the HMI JOB SHEET block should show "Job sheet" "<job sheet>"
    And the HMI JOB SHEET block should show "Product" "<product>"
    And the HMI JOB SHEET block "Product GID" should match "PSA\d{4}"
    And the HMI should show "Finish the setup to start production."
    And the HMI should show "The machine does not run during the setup process."
    And the HMI "Hold Setup" button should be enabled
    And the HMI "Exit Setup" button should be enabled
    And the HMI "Setup Verification" button should be enabled
    And a new "Product Setup Start" notification should arrive in the customer app reading "At <unit>, the <machine> operated by <lead> has started <setup type> for <product> at <time>."
    And exactly one new "Product Setup Start" notification should be in the customer app
    And the customer app machine status should change to "Setup"
    And the customer app product tile should show "<product>"
    And the customer app operator tile should show "<lead>"

  @positive @p1
  Scenario: The start popup's countdown ends without Confirm and the setup starts by itself
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Machine Setup" on the HMI
    And User picks the setup type "<setup type>" on the HMI
    And User taps "Continue" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI should show "Start machine setup?"
    And the HMI status should change to "SETUP"
    And the HMI setup timer should show "<setup type>" counting down from at most "<setup type time>"
    And the customer app machine status should change to "Setup"

  @positive @p1
  Scenario: Hold with a reason pauses the setup and locks the screen until RESUME SETUP
    Given a "<setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User holds the HMI setup with the first reason listed
    Then the HMI should show the setup on hold for "<hold reason>"
    And the HMI setup timer should stay paused
    When User taps "RESUME SETUP" on the HMI
    Then the HMI should not show "SETUP ON HOLD"
    And the HMI setup timer should show "<setup type>" counting down from at most "<setup type time>"
    And the HMI status should read "SETUP"

  @positive @p1
  Scenario: Exit with a reason returns to IDLE, and the customer app shows Idle and the Product Setup End
    Given a "<setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User notes the newest notification of the machine in the customer app
    And User taps "Exit Setup" on the HMI
    Then the HMI should show "Exit Machine setup?"
    And the HMI should show "You'll be asked for an exit reason before leaving."
    When User taps "Exit" on the HMI
    Then the HMI should show "Exit reason"
    And the HMI should show "Select a reason for exiting setup."
    When User picks the first exit reason listed on the HMI
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<team>"
    And a new "Product Setup End" notification should arrive in the customer app reading "At <unit>, the <machine> operated by <lead> has completed <setup type> for <product> at <time>. The product setup duration is <duration>."
    And the customer app machine status should change to "Idle"

  @positive @p1
  Scenario: When the setup time runs out it is extended by the setup type's time
    Given a "<setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User waits until the HMI setup timer runs out
    Then the HMI Time completed popup should offer "Extend Product Setup +<setup type time>" and "Custom time"
    And the HMI setup button "Setup Verification" should be disabled
    When User taps "Extend Product Setup +<setup type time>" on the HMI
    Then the HMI should not show "Time completed"
    And the HMI setup timer should show "<setup type>" counting down from at most "<setup type time>"
    And the HMI "Setup Verification" button should be enabled

  @positive @p1
  Scenario: When the setup time runs out it is extended by a custom time
    Given a "<setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User waits until the HMI setup timer runs out
    And User taps "Custom time" on the HMI
    Then the HMI should show "CUSTOM TIME"
    And the HMI custom time button should read "Extend +<setup type time>"
    When User turns the HMI custom time "MIN" drum by 1
    And User turns the HMI custom time "SEC" drum by 30
    Then the HMI custom time button should read the setup type's time plus 1 minute and 30 seconds
    When User taps "Extend +<custom time>" on the HMI
    Then the HMI should not show "CUSTOM TIME"
    And the HMI setup timer should show "<setup type>" counting down from at most "<custom time>"

  @positive @p1
  Scenario: Setup verification is approved with the code the customer app reads off the HMI's QR
    Given a "<long setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User opens the HMI "Setup Verification" approval panel
    Then the HMI approval panel should have its first approver selected
    And the HMI approval panel should list the approver "<approver>"
    When User selects the approver "<approver>" on the HMI
    Then the HMI approval panel should show a QR with a running countdown and four empty code boxes
    And the HMI "Approve" button should be disabled
    When User scans the HMI approval QR with the customer app
    And User types the approval code from the customer app on the HMI
    Then the HMI "Approve" button should be enabled
    When User taps "Approve" on the HMI
    Then the HMI approval panel should be closed
    And the HMI should show "Raw Materials (RM)"
    And the HMI should show "Add raw materials, or pick existing serials — used ones are locked."
    And a new "Setup Verification Approved" notification should arrive in the customer app reading "At <unit>, <machine> for <product>, operated by <lead>, setup was approved by <approver> on <time>."
    And a new Control Plan Log should show "Setup Verification" on "<job sheet>" for "<product>" approved by "<approver> (<setup approval type>)"

  # ---------- Negative ----------

  @negative @p1
  Scenario: Continue stays disabled until a setup type is picked
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Machine Setup" on the HMI
    Then the HMI "Continue" button should be disabled
    When User taps "Continue" on the HMI
    Then the HMI setup types title should count the setup types listed

  @negative @p1
  Scenario: Continue stays disabled on the job sheets until a product is picked
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Machine Setup" on the HMI
    And User picks the setup type "<setup type>" on the HMI
    And User taps "Continue" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    Then the HMI "Continue" button should be disabled
    When User taps "Continue" on the HMI
    Then the HMI should not show "Start machine setup?"

  @negative @p1
  Scenario: Cancel on "Exit Machine setup?" keeps the setup running
    Given a "<setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User taps "Exit Setup" on the HMI
    And User taps "Cancel" on the HMI
    Then the HMI should not show "Exit Machine setup?"
    And the HMI status should read "SETUP"
    And the HMI setup timer should show "<setup type>" counting down from at most "<setup type time>"

  @negative @p1
  Scenario: Closing the approval panel leaves the setup unapproved
    Given a "<setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User opens the HMI "Setup Verification" approval panel
    And User closes the HMI approval panel
    Then the HMI approval panel should be closed
    And the HMI status should read "SETUP"
    And the HMI "Setup Verification" button should be enabled
    And the HMI should not show "Raw Materials (RM)"

  @negative @p1
  Scenario: A wrong approval code is refused with "Invalid code. Try again."
    Given a "<long setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User opens the HMI "Setup Verification" approval panel
    And User selects the approver "<approver>" on the HMI
    And User scans the HMI approval QR with the customer app
    And User types a wrong approval code on the HMI
    And User taps "Approve" on the HMI
    Then the HMI should refuse the approval code

  # ---------- Boundary values (BVA) ----------

  @bva @p1
  Scenario: Approve needs all four digits of the approval code
    Given a "<setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User opens the HMI "Setup Verification" approval panel
    And User types "123" as the approval code on the HMI
    Then the HMI "Approve" button should be disabled
    When User closes the HMI approval panel
    Then the HMI approval panel should be closed

  # ---------- Full flow - from the team login to WAITING and back ----------

  # Every Control Plan check of the machine on: setup verification with an image, raw material, first piece approval
  # with scrap, rejection and conversion value, then its image and document. Exit Production asks scrap and rejection.
  @fullflow @positive @p1 @e2e
  Scenario: Full setup with every check on - setup verification, raw material and first piece approval lead to WAITING, and Exit Production returns to IDLE
    Given the machine's Control Plan has "Setup Verification" switched on
    And the machine's Control Plan has "First Piece Approval" switched on
    And the machine's Control Plan has "Scrap Entry" switched on
    And the machine's Control Plan has "Rejection Entry" switched on
    And a "<full flow setup type>" setup of "<product>" on the job sheet "<job sheet>" has started on the HMI
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    # the job sheet the HMI is using is In Progress in the customer app
    Then the customer app Production Plan should show "<job sheet>" as "In-progress"
    # setup verification, approved with the code the customer app reads off the HMI's QR
    And User opens the HMI "Setup Verification" approval panel
    And User selects the approver "<approver>" on the HMI
    And User scans the HMI approval QR with the customer app
    And User types the approval code from the customer app on the HMI
    And User taps "Approve" on the HMI
    Then the HMI approval panel should be closed
    # raw material
    And the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI should show "Start the machine and take the first piece."
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    # setup verification evidence, sent from the customer app
    And the HMI "Setup verification evidence" popup should ask for "Image" with its countdown running
    And the HMI "Setup verification evidence" popup should offer "Later"
    When User uploads a new camera photo as the evidence of the new "Setup Verification" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "Setup verification evidence" popup should close by itself
    And the customer app should receive these new notifications:
      | Setup Verification Approved      | At <unit>, <machine> for <product>, operated by <lead>, setup was approved by <approver> on <time>. |
      | Raw Material Updated             | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                   |
      | Setup Verification Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.              |
    And the HMI "First Piece Approval" button should be enabled
    # first piece approval: scrap entry
    When User taps "First Piece Approval" on the HMI
    Then the HMI scrap entry should be open with nothing entered
    And the HMI scrap entry should have a close X
    When User enters a random quantity for the first scrap on the HMI
    Then the HMI scrap entry should show "<scrap qty>" for "<scrap>" with 1 entered
    And the HMI scrap entry button should read "Next"
    # rejection entry
    When User taps "Next" on the HMI
    Then the HMI rejection entry should be open for "<product>", asked because of "Setup to Production", marked "Mandatory", with nothing entered
    And the HMI rejection entry should have a close X
    When User enters a random number of pieces for the first rejection reason on the HMI
    Then the HMI rejection entry should show "<rejected pcs>" for "<rejection reason>" and total "<rejected pcs> pcs rejected" with 1 reason entered
    # conversion value, kept as it is
    When User taps "Submit Rejection" on the HMI
    Then the HMI conversion value should be open for "<product>" with its current value in the field
    # first piece approval, approved with the code the customer app reads off the HMI's QR
    When User taps "Approve" on the HMI
    Then the HMI "First Piece Approval" approval panel should open
    When User selects the approver "<approver>" on the HMI
    And User scans the HMI approval QR with the customer app
    And User types the approval code from the customer app on the HMI
    And User taps "Approve" on the HMI
    Then the HMI approval panel should be closed
    # Setup Completed!
    And the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show the allocated time "<full flow setup type time>" and the time used
    And the HMI Setup Completed should show "Setup Verification" approved by "<approver>"
    And the HMI Setup Completed should show "First Piece Approval" approved by "<approver>"
    # WAITING, and the first piece approval evidence sent from the customer app
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI "First Piece Approval evidence" popup should ask for "Image and Documents" with its countdown running
    And the HMI "First Piece Approval evidence" popup should not offer "Later"
    And the HMI "Exit Production" button should be disabled
    When User uploads a new camera photo and a new PDF document as the evidence of the new "First Piece Approval" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "First Piece Approval evidence" popup should close by itself
    And the HMI "Exit Production" button should be enabled
    And the HMI WAITING auto-stop countdown should be running
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the HMI WAITING conversion value should read "1 Pcs = <conversion> <conversion unit>"
    And the HMI WAITING should show the raw material "<raw material>" on the coil "<serial>"
    And the HMI WAITING should show the first piece approved by "<approver>"
    And the customer app should receive these new notifications:
      | Scrap Updated                      | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                                                |
      | Rejection Updated                  | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.                             |
      | Conversion Value Updated           | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>.    |
      | First Piece Approval Approved      | At <unit>, <machine> for <product> was approved by <approver> on <time>.                                                                   |
      | Product Setup End                  | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
      | First Piece Approval Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.                                                     |
    And the customer app machine status should change to "Waiting"
    And a new "Scrap" card of the machine should read "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Setup to Production | <time>" in the customer app
    And the new "Scrap" card's details should show "<scrap qty> <scrap unit>" of "<scrap>" from the event "Setup to Production", entered by "<lead>" of "<team>" on "<job sheet>" for "<product>"
    And a new "Rejection" card of the machine should read "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Setup to Production | <time>" in the customer app
    And the new "Rejection" card's details should show "<rejected pcs> pcs" of "<rejection reason>" from the event "Setup to Production", entered by "<lead>" of "<team>" on "<job sheet>" for "<product>"
    # Exit Production: its own scrap and rejection entries, which cannot be skipped
    When User taps "Exit Production" on the HMI
    Then the HMI should show "Exit production?"
    And the HMI should show "The machine goes idle. You'll record the exit scrap before leaving."
    When User confirms Exit Production on the HMI
    Then the HMI scrap entry should be open with nothing entered
    And the HMI scrap entry should have no close X
    When User enters a random quantity for the first scrap on the HMI
    Then the HMI scrap entry should show "<scrap qty>" for "<scrap>" with 1 entered
    And the HMI scrap entry button should read "Submit Scrap"
    When User taps "Submit Scrap" on the HMI
    Then the HMI rejection entry should be open for "<product>", asked because of "Exit From Production", marked "Mandatory", with nothing entered
    And the HMI rejection entry should have no close X
    When User enters a random number of pieces for the first rejection reason on the HMI
    Then the HMI rejection entry should show "<rejected pcs>" for "<rejection reason>" and total "<rejected pcs> pcs rejected" with 1 reason entered
    When User taps "Submit Rejection" on the HMI
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive these new notifications:
      | Scrap Updated     | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.       |
      | Rejection Updated | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
    And a new "Scrap" card of the machine should read "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Exit From Production | <time>" in the customer app
    And the new "Scrap" card's details should show "<scrap qty> <scrap unit>" of "<scrap>" from the event "Exit From Production", entered by "<lead>" of "<team>" on "<job sheet>" for "<product>"
    And a new "Rejection" card of the machine should read "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Exit From Production | <time>" in the customer app
    And the new "Rejection" card's details should show "<rejected pcs> pcs" of "<rejection reason>" from the event "Exit From Production", entered by "<lead>" of "<team>" on "<job sheet>" for "<product>"
    # left by the HMI, the job sheet is On Hold in the customer app
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    # the operator logs out: the customer app shows Log Off with the reason, and the logout notification
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the HMI should show "TEAM LOGIN"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"
    And the customer app should show no operator tile and no team chip
