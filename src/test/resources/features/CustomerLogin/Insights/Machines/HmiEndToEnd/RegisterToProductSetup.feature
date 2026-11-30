@regression @hmi @hmiproductionflow @hmiendtoend
Feature: The HMI from its first launch to a finished product setup, checked in the customer app

  @hmidemo @positive @p1 @sanity @e2e
  Scenario: An engineer registers the HMI from its first launch, then a full product setup with every check on reaches WAITING, leaves production and logs out
    # ---------- registration of the HMI, from its first launch ----------
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And every check of the machine's Control Plan is switched on
    And User notes the operator teams subscribed to the machine in the customer app
    Given the HMI app is reset to its first launch
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps "Tap To Configure Machine" on the HMI
    And User enters the engineer's mobile number on the HMI keypad
    Then the HMI mobile number counter should read "10 / 10"
    And the HMI "Send OTP" button should be enabled
    When User taps "Send OTP" on the HMI
    Then the HMI should show "Enter the code"
    And the HMI code step should say it was sent to the engineer's mobile number
    And a new OTP notification for "<machine>" should arrive in the customer app
    And the OTP notification should read "At <unit>, <machine>,the OTP is: <otp> and valid before <time>."
    When User enters the OTP from the customer app on the HMI keypad
    Then the HMI "Verify & continue" button should be enabled
    When User taps "Verify & continue" on the HMI
    Then the HMI registration should be on step 1 "Machine info"
    And the HMI should show "MACHINE REGISTRATION"
    And the HMI should show "Set up this machine"
    And the HMI should show "The machine this device is registered to. Check it's the right one before continuing."
    And the HMI Machine info should show the machine "<machine>"
    And the HMI Machine info GID should be the machine's GID in the customer app
    And the HMI Machine info "UNIT" should be "<unit>"
    And the HMI Machine info "CLIENT" should be "<client>"
    And the HMI Machine info should show a license plan and an expiry later than today
    And the HMI "Detach license" button should be enabled
    When User taps "Continue" on the HMI
    Then the HMI registration should be on step 2 "Sync data"
    And the HMI registration stepper should show 1 step done
    And the HMI should show "Download everything this machine needs. Nothing is fetched until you tap Sync."
    And the HMI should be ready to sync its APIs
    And the HMI "Continue" button should be disabled
    When User taps "Sync" on the HMI
    Then the HMI sync should finish with every API synced
    And the HMI should show "All set — continue to check the data."
    And the HMI "Sync again" button should be enabled
    And the HMI "Continue" button should be enabled
    When User taps "Continue" on the HMI
    Then the HMI registration should be on step 3 "Verify data"
    And the HMI registration stepper should show 2 steps done
    When User checks every dataset of the HMI Verify data
    And User taps "Continue to PLC setup" on the HMI
    Then the HMI registration should be on step 4 "PLC setup"
    And the HMI registration stepper should show 3 steps done
    And the HMI should show "Connecting saves these settings and opens the health register mapping."
    And the HMI should show "Machine base holds run-enable @ +0, tower lamps (red/yellow/green) @ +1..+3, buzzer @ +4; +5..+10 reserved. Actuator base is reserved for a future feature."
    And the HMI PLC setup should offer the machine's PLC address "<plc ip>", else an app defect is recorded
    When User sets the HMI PLC field "IP address" to "<plc ip>"
    Then the HMI PLC setup should show the machine's PLC settings
    When User connects the HMI to the PLC
    Then the HMI should show "PLC Register Mapping"
    And the HMI should show "Healths map to read registers in sort order from <health start register>; a 32-bit health uses two consecutive registers."
    And the HMI 32-bit word order should be "<word order>"
    And the HMI register mapping should show the machine's read and write registers
    And the HMI register mapping should map its healths in sort order from "<health start register>", each a noted health and 16-bit by default
    When User taps "Save mapping" on the HMI
    Then the HMI registration should be on step 5 "Verify PLC"
    And the HMI registration stepper should show 4 steps done
    And the HMI should show "Check the saved controller settings before going live."
    And the HMI should show "Connected · <plc protocol>"
    And the HMI should show "<plc ip> : <plc port> · unit <plc unit>"
    And the HMI Verify PLC should show the machine's PLC registers
    When User taps "Continue" on the HMI
    Then the HMI should show "STEP 6 OF 6"
    And the HMI should show "Machine is ready"
    And the HMI should show "Registration and PLC setup are complete. Where do you want to go next?"
    And the HMI "Stay in configuration" button should be enabled
    When User taps "Go to operator login" on the HMI
    Then the HMI should open the operator login of "<machine>"
    And the HMI machine chip should read "<machine>", else an app defect is recorded
    And the HMI should show the icon "PLC & MQTT connected"
    And the HMI TEAM LOGIN should list exactly the noted operator teams
    And the HMI "Sync data" button should be enabled
    # ---------- the run's test data, then one full product setup ----------
    Given the run's test data is found on the HMI and in the customer app
    And the customer app shows the Information of "<machine>"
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
