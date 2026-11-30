@regression @hmi @hmiendtoend @hmiscenarios
Feature: HMI end to end production day for each Control Plan setting

  @hmijourney @positive @p1 @smoke @sanity @e2e
  Scenario: All Checks Enabled with Mandatory Scrap and Rejection, from HMI Registration to the Completed Job Sheet
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: Control Plan and the run's job sheet ----------
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check on in the machine's Control Plan
    And User switches every event of "Scrap Entry" on with Mandate Entry
    And User switches every event of "Rejection Entry" on with Mandate Entry
    And User switches the evidence of "Setup Verification" on in the machine's Control Plan
    And User switches the evidence of "First Piece Approval" on in the machine's Control Plan
    And User switches the evidence of "In-Process Quality Check" on in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be on in the machine's Control Plan
    And every event of "Scrap Entry" should be on and mandatory
    And every event of "Rejection Entry" should be on and mandatory
    And "Setup Verification" should ask for evidence in the machine's Control Plan
    And "First Piece Approval" should ask for evidence in the machine's Control Plan
    And "In-Process Quality Check" should ask for evidence in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it
    And a new job sheet with two products and every Control Plan reminder is created for "<machine>" in the customer app
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app

    # ---------- HMI registration ----------
    Given the HMI app is reset to its first launch
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    And User taps "Tap To Configure Machine" on the HMI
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
    And the HMI should show these texts:
      | MACHINE REGISTRATION                                                                  |
      | Set up this machine                                                                   |
      | The machine this device is registered to. Check it's the right one before continuing. |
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
    And the HMI should show these texts:
      | Connecting saves these settings and opens the health register mapping. |
      | Machine base holds run-enable @ +0, tower lamps (red/yellow/green) @ +1..+3, buzzer @ +4; +5..+10 reserved. Actuator base is reserved for a future feature. |
    And the HMI PLC setup should offer the machine's PLC address "<plc ip>", else an app defect is recorded
    When User sets the HMI PLC field "IP address" to "<plc ip>"
    Then the HMI PLC setup should show the machine's PLC settings
    When User connects the HMI to the PLC
    Then the HMI should show these texts:
      | PLC Register Mapping |
      | Healths map to read registers in sort order from <health start register>; a 32-bit health uses two consecutive registers. |
    And the HMI 32-bit word order should be "<word order>"
    And the HMI register mapping should show the machine's read and write registers
    And the HMI register mapping should map its healths in sort order from "<health start register>", each a noted health and 16-bit by default
    When User taps "Save mapping" on the HMI
    Then the HMI registration should be on step 5 "Verify PLC"
    And the HMI registration stepper should show 4 steps done
    And the HMI should show these texts:
      | Check the saved controller settings before going live. |
      | Connected · <plc protocol>                             |
      | <plc ip> : <plc port> · unit <plc unit>                |
    And the HMI Verify PLC should show the machine's PLC registers
    When User taps "Continue" on the HMI
    Then the HMI should show these texts:
      | STEP 6 OF 6                                                             |
      | Machine is ready                                                        |
      | Registration and PLC setup are complete. Where do you want to go next? |
    And the HMI "Stay in configuration" button should be enabled
    When User taps "Go to operator login" on the HMI
    Then the HMI should open the operator login of "<machine>"
    And the HMI machine chip should read "<machine>", else an app defect is recorded
    And the HMI should show the icon "PLC & MQTT connected"
    And the HMI TEAM LOGIN should list exactly the noted operator teams
    And the HMI "Sync data" button should be enabled

    # ---------- Operator login and the first product setup ----------
    Given the run's test data is found on the HMI and in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    When User taps "Machine Setup" on the HMI
    Then the HMI should list exactly the noted product setup types
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    And User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    Then the customer app Production Plan should show "<job sheet>" as "In-progress"
    When User opens the HMI "Setup Verification" approval panel
    And User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show these texts:
      | Machine Setup Completed                     |
      | Start the machine and take the first piece. |
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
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

    # ---------- First piece approval and WAITING ----------
    When User taps "First Piece Approval" on the HMI
    Then the HMI scrap entry should be open with nothing entered
    And the HMI scrap entry should have a close X
    When User enters a random scrap quantity on the HMI and taps "Next"
    Then the HMI rejection entry should be open for "<product>", asked because of "Setup to Production", marked "Mandatory", with nothing entered
    And the HMI rejection entry should have a close X
    When User enters a random rejection on the HMI and submits it
    Then the HMI conversion value should be open for "<product>" with its current value in the field
    When User taps "Approve" on the HMI
    Then the HMI "First Piece Approval" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show the allocated time "<full flow setup type time>" and the time used
    And the HMI Setup Completed should show "Setup Verification" approved by "<approver>"
    And the HMI Setup Completed should show "First Piece Approval" approved by "<approver>"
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
      | Scrap Updated                      | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                                                        |
      | Rejection Updated                  | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.                                      |
      | Conversion Value Updated           | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>.             |
      | First Piece Approval Approved      | At <unit>, <machine> for <product> was approved by <approver> on <time>.                                                                            |
      | Product Setup End                  | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
      | First Piece Approval Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.                                                              |
    And the customer app machine status should change to "Waiting"
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Setup to Production" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Setup to Production" for "<rejection reason>" of the team "<team>"

    # ---------- WAITING: manual scrap and rejection ----------
    When User taps "Scrap" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered
    And the HMI scrap entry should have a close X
    When User enters a random scrap quantity on the HMI and taps "Submit Scrap"
    Then the HMI status should change to "WAITING"
    And the customer app should receive these new notifications:
      | Scrap Updated | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Manual Button" for "<scrap>" of the team "<team>"
    When User taps "Rejection" at the top of the HMI WAITING
    Then the HMI rejection entry should be open for "<product>", asked because of "Manual Button", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI status should change to "WAITING"
    And the customer app should receive these new notifications:
      | Rejection Updated | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Manual Button" for "<rejection reason>" of the team "<team>"

    # ---------- STOP: tentative reason with its scrap, then the actual reason ----------
    When User taps STOP on the HMI WAITING
    Then the HMI should show these texts:
      | Stop the machine?                                           |
      | Production stops and you will be asked for the stop reason. |
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    And the customer app machine status should change to "Stopped"
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI scrap entry should be open with nothing entered
    And the HMI scrap entry should have no close X
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the HMI "Machine Setup" button should be disabled
    And the HMI "Switch Job" button should be disabled
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>.                |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.                        |
      | Scrap Updated    | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Tentative Reason" for "<scrap>" of the team "<team>"
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING auto-stop countdown should be running
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Switch Job to the job sheet's second product ----------
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Product Change"
    And the HMI scrap entry should have a close X
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Product Change", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI "In-Process Quality Check" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    And the run now works on the job sheet's second product
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI "In-Process Quality Check evidence" popup should ask for "Image" with its countdown running
    And the HMI "In-Process Quality Check evidence" popup should not offer "Later"
    When User uploads a new camera photo as the evidence of the new "In-Process Quality Check" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "In-Process Quality Check evidence" popup should close by itself
    And the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the HMI WAITING should show the raw material "<raw material>" on the coil "<serial>"
    And the customer app should receive these new notifications:
      | Scrap Updated                          | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                   |
      | Rejection Updated                      | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
      | In-Process Quality Check Approved      | At <unit>, <machine> for <product> was approved by <approver> on <time>.                                       |
      | Raw Material Updated                   | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                             |
      | In-Process Quality Check Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.                        |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <previous product> | <lead> | Product Change" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <previous product> | <lead> | Product Change" for "<rejection reason>" of the team "<team>"
    And the customer app Production Plan should show "<job sheet>" as "In-progress"

    # ---------- Machine Setup from WAITING: the second product's setup ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered
    And the HMI scrap entry should have a close X
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Production To Setup", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the customer app should receive these new notifications:
      | Scrap Updated       | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                   |
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
      | Product Setup Start | At <unit>, the <machine> operated by <lead> has started <full flow setup type> for <product> at <time>.        |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Production To Setup" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Production To Setup" for "<rejection reason>" of the team "<team>"
    When User notes the newest Control Plan Log in the customer app
    And User opens the HMI "Setup Verification" approval panel
    And User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    And the HMI "Setup verification evidence" popup should ask for "Image" with its countdown running
    When User uploads a new camera photo as the evidence of the new "Setup Verification" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "Setup verification evidence" popup should close by itself
    And the customer app should receive these new notifications:
      | Setup Verification Approved      | At <unit>, <machine> for <product>, operated by <lead>, setup was approved by <approver> on <time>. |
      | Raw Material Updated             | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                   |
      | Setup Verification Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.              |
    And the HMI "First Piece Approval" button should be enabled
    When User taps "First Piece Approval" on the HMI
    Then the HMI scrap entry should be open with nothing entered
    When User enters a random scrap quantity on the HMI and taps "Next"
    Then the HMI rejection entry should be open for "<product>", asked because of "Setup to Production", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI conversion value should be open for "<product>" with its current value in the field
    When User taps "Approve" on the HMI
    Then the HMI "First Piece Approval" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show "Setup Verification" approved by "<approver>"
    And the HMI Setup Completed should show "First Piece Approval" approved by "<approver>"
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI "First Piece Approval evidence" popup should ask for "Image and Documents" with its countdown running
    When User uploads a new camera photo and a new PDF document as the evidence of the new "First Piece Approval" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "First Piece Approval evidence" popup should close by itself
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Scrap Updated                      | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                                                        |
      | Rejection Updated                  | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.                                      |
      | Conversion Value Updated           | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>.             |
      | First Piece Approval Approved      | At <unit>, <machine> for <product> was approved by <approver> on <time>.                                                                            |
      | Product Setup End                  | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
      | First Piece Approval Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.                                                              |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Setup to Production" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Setup to Production" for "<rejection reason>" of the team "<team>"

    # ---------- STOP again ----------
    When User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI scrap entry should be open with nothing entered
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>.                |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.                        |
      | Scrap Updated    | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Tentative Reason" for "<scrap>" of the team "<team>"
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Operator change on WAITING: <other team> takes over ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI scrap entry should be open with nothing entered
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>" with nothing entered
    And User notes the HMI rejection entry's event as "operator change event"
    When User enters a random rejection on the HMI and submits it
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app should receive these new notifications:
      | Operator Changeover | At <unit>, the <machine> is waiting and <other lead> took over operational duties from <lead> on <date> at <clock>. |
      | Scrap Updated       | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                         |
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.       |
    And the customer app operator tile should show "<other lead>"
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | <operator change event>" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | <operator change event>" for "<rejection reason>" of the team "<team>"

    # ---------- Exit Production, then logout ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show these texts:
      | Exit production?                                                    |
      | The machine goes idle. You'll record the exit scrap before leaving. |
    When User confirms Exit Production on the HMI
    Then the HMI scrap entry should be open with nothing entered
    And the HMI scrap entry should have no close X
    When User enters a random scrap quantity on the HMI and taps "Submit Scrap"
    Then the HMI rejection entry should be open for "<product>", asked because of "Exit From Production", marked "Mandatory", with nothing entered
    And the HMI rejection entry should have no close X
    When User enters a random rejection on the HMI and submits it
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive these new notifications:
      | Scrap Updated     | At <unit>, <machine>, operated by <other lead>, scrap details were updated during Scrap at <time>.                   |
      | Rejection Updated | At <unit>, <machine>, operated by <other lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <other lead> | Exit From Production" for "<scrap>" of the team "<other team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <other lead> | Exit From Production" for "<rejection reason>" of the team "<other team>"
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the HMI should show "TEAM LOGIN"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <other lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"
    And the customer app should show no operator tile and no team chip

    # ---------- Customer app: complete the job sheet ----------
    When User opens the Complete Record of the job sheet "<job sheet>" from its On Hold card in the customer app
    Then the customer app Complete Record should show "#<job sheet>", "Are you sure you want to complete this record?" and "Please provide a reason for completion and confirm your action"
    And the Complete Record should list the products "<previous product>" and "<product>", each with its Produced Count as its Approved Count
    When User enters a completion reason in the Complete Record
    And User taps "Yes, Proceed" in the Complete Record
    Then the customer app Production Plan should no longer list "<job sheet>" as an open plan
    And the customer app Completed list should show "<job sheet>" for "<machine>" with the approved share of its target, its Job Start, Job End and Job Duration

  @cpoptionalentries @positive @p1 @sanity
  Scenario: All Checks Enabled with Non-Mandatory Scrap and Rejection
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: the machine's Control Plan ----------
    Given the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check on in the machine's Control Plan
    And User switches every event of "Scrap Entry" on without Mandate Entry
    And User switches every event of "Rejection Entry" on without Mandate Entry
    And User switches the evidence of "Setup Verification" on in the machine's Control Plan
    And User switches the evidence of "First Piece Approval" on in the machine's Control Plan
    And User switches the evidence of "In-Process Quality Check" on in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be on in the machine's Control Plan
    And every event of "Scrap Entry" should be on with none mandatory
    And every event of "Rejection Entry" should be on with none mandatory
    And "Setup Verification" should ask for evidence in the machine's Control Plan
    And "First Piece Approval" should ask for evidence in the machine's Control Plan
    And "In-Process Quality Check" should ask for evidence in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it

    # ---------- The job sheet and the HMI's data ----------
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app

    # ---------- Operator login, then Idle to Production ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI "In-Process Quality Check" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI "In-Process Quality Check evidence" popup should ask for "Image" with its countdown running
    When User uploads a new camera photo as the evidence of the new "In-Process Quality Check" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "In-Process Quality Check evidence" popup should close by itself
    And the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app Production Plan should show "<job sheet>" as "In-progress"
    And the customer app should receive these new notifications:
      | In-Process Quality Check Approved      | At <unit>, <machine> for <product> was approved by <approver> on <time>.          |
      | Raw Material Updated                   | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
      | In-Process Quality Check Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>. |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification

    # ---------- WAITING: manual scrap entered, manual rejection skipped ----------
    When User taps "Scrap" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered, asked because of "Manual Button"
    And the HMI scrap entry should have a close X
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI status should change to "WAITING"
    And the customer app should receive these new notifications:
      | Scrap Updated | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Manual Button" for "<scrap>" of the team "<team>"
    When User taps "Rejection" at the top of the HMI WAITING
    Then the HMI rejection entry should be open for "<product>", asked because of "Manual Button", marked "Optional", with nothing entered
    And the HMI rejection entry should offer Skip
    When User skips the HMI rejection entry
    Then the HMI status should change to "WAITING"
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show no new "Rejection" card from "Manual Button"

    # ---------- STOP: tentative reason with its scrap skipped, then the actual reason ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Tentative Reason"
    And the HMI scrap entry should offer Skip
    When User skips the HMI scrap entry
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>. |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.         |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should show no new "Scrap" card from "Tentative Reason"
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Switch Job to the second product: Product Change scrap entered, rejection skipped ----------
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Product Change"
    And the HMI scrap entry should offer Skip
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Product Change", marked "Optional", with nothing entered
    And the HMI rejection entry should offer Skip
    When User skips the HMI rejection entry
    Then the HMI "In-Process Quality Check" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    And the run now works on the job sheet's second product
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI "In-Process Quality Check evidence" popup should ask for "Image" with its countdown running
    When User uploads a new camera photo as the evidence of the new "In-Process Quality Check" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "In-Process Quality Check evidence" popup should close by itself
    And the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app should receive these new notifications:
      | Scrap Updated                          | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
      | In-Process Quality Check Approved      | At <unit>, <machine> for <product> was approved by <approver> on <time>.                     |
      | Raw Material Updated                   | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.           |
      | In-Process Quality Check Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.      |
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <previous product> | <lead> | Product Change" for "<scrap>" of the team "<team>"
    And the customer app should show no new "Rejection" card from "Product Change"

    # ---------- Machine Setup from WAITING: Production To Setup scrap skipped, rejection entered ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered, asked because of "Production To Setup"
    And the HMI scrap entry should offer Skip
    When User skips the HMI scrap entry
    Then the HMI rejection entry should be open for "<product>", asked because of "Production To Setup", marked "Optional", with nothing entered
    And the HMI rejection entry should offer Skip
    When User enters a random rejection on the HMI and submits it
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the customer app should receive these new notifications:
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
      | Product Setup Start | At <unit>, the <machine> operated by <lead> has started <full flow setup type> for <product> at <time>.        |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Production To Setup" for "<rejection reason>" of the team "<team>"
    And the customer app should show no new "Scrap" card from "Production To Setup"
    When User notes the newest Control Plan Log in the customer app
    And User opens the HMI "Setup Verification" approval panel
    And User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    And the HMI "Setup verification evidence" popup should ask for "Image" with its countdown running
    When User uploads a new camera photo as the evidence of the new "Setup Verification" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "Setup verification evidence" popup should close by itself
    And the customer app should receive these new notifications:
      | Setup Verification Approved      | At <unit>, <machine> for <product>, operated by <lead>, setup was approved by <approver> on <time>. |
      | Raw Material Updated             | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                   |
      | Setup Verification Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.              |
    And the HMI "First Piece Approval" button should be enabled

    # ---------- First piece approval: Setup to Production scrap entered, rejection skipped ----------
    When User taps "First Piece Approval" on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Setup to Production"
    And the HMI scrap entry should offer Skip
    When User enters a random scrap quantity on the HMI and taps "Next"
    Then the HMI rejection entry should be open for "<product>", asked because of "Setup to Production", marked "Optional", with nothing entered
    And the HMI rejection entry should offer Skip
    When User skips the HMI rejection entry
    Then the HMI conversion value should be open for "<product>" with its current value in the field
    When User taps "Approve" on the HMI
    Then the HMI "First Piece Approval" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show "Setup Verification" approved by "<approver>"
    And the HMI Setup Completed should show "First Piece Approval" approved by "<approver>"
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI "First Piece Approval evidence" popup should ask for "Image and Documents" with its countdown running
    When User uploads a new camera photo and a new PDF document as the evidence of the new "First Piece Approval" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "First Piece Approval evidence" popup should close by itself
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Scrap Updated                      | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                                                        |
      | Conversion Value Updated           | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>.             |
      | First Piece Approval Approved      | At <unit>, <machine> for <product> was approved by <approver> on <time>.                                                                            |
      | Product Setup End                  | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
      | First Piece Approval Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.                                                              |
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Setup to Production" for "<scrap>" of the team "<team>"
    And the customer app should show no new "Rejection" card from "Setup to Production"

    # ---------- Operator change: Operator Change scrap skipped, rejection entered ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Operator Change"
    And the HMI scrap entry should offer Skip
    When User skips the HMI scrap entry
    Then the HMI rejection entry should be open for "<product>", asked because of "Operator Change", marked "Optional", with nothing entered
    And the HMI rejection entry should offer Skip
    When User enters a random rejection on the HMI and submits it
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app should receive these new notifications:
      | Operator Changeover | At <unit>, the <machine> is waiting and <other lead> took over operational duties from <lead> on <date> at <clock>. |
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.       |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app operator tile should show "<other lead>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Operator Change" for "<rejection reason>" of the team "<team>"
    And the customer app should show no new "Scrap" card from "Operator Change"

    # ---------- Exit Production: Exit From Production scrap entered, rejection skipped; then logout ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show "Exit production?"
    When User confirms Exit Production on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Exit From Production"
    And the HMI scrap entry should offer Skip
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Exit From Production", marked "Optional", with nothing entered
    And the HMI rejection entry should offer Skip
    When User skips the HMI rejection entry
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive these new notifications:
      | Scrap Updated | At <unit>, <machine>, operated by <other lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <other lead> | Exit From Production" for "<scrap>" of the team "<other team>"
    And the customer app should show no new "Rejection" card from "Exit From Production"
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <other lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"

  @cpnoevidence @positive @p1
  Scenario: All Checks Enabled without Evidence
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: the machine's Control Plan ----------
    Given the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check on in the machine's Control Plan
    And User switches every event of "Scrap Entry" on with Mandate Entry
    And User switches every event of "Rejection Entry" on with Mandate Entry
    And User switches the evidence of "Setup Verification" off in the machine's Control Plan
    And User switches the evidence of "First Piece Approval" off in the machine's Control Plan
    And User switches the evidence of "In-Process Quality Check" off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be on in the machine's Control Plan
    And every event of "Scrap Entry" should be on and mandatory
    And every event of "Rejection Entry" should be on and mandatory
    And "Setup Verification" should ask for no evidence in the machine's Control Plan
    And "First Piece Approval" should ask for no evidence in the machine's Control Plan
    And "In-Process Quality Check" should ask for no evidence in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it

    # ---------- The job sheet and the HMI's data ----------
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app

    # ---------- Operator login, then Idle to Production ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI "In-Process Quality Check" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI should not ask for the "In-Process Quality Check evidence"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app Production Plan should show "<job sheet>" as "In-progress"
    And the customer app should receive these new notifications:
      | In-Process Quality Check Approved | At <unit>, <machine> for <product> was approved by <approver> on <time>.          |
      | Raw Material Updated              | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "In-Process Quality Check Image Updated" notification

    # ---------- WAITING: manual scrap and rejection, both mandatory ----------
    When User taps "Scrap" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered, asked because of "Manual Button"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI status should change to "WAITING"
    And the customer app should receive these new notifications:
      | Scrap Updated | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Manual Button" for "<scrap>" of the team "<team>"
    When User taps "Rejection" at the top of the HMI WAITING
    Then the HMI rejection entry should be open for "<product>", asked because of "Manual Button", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI status should change to "WAITING"
    And the customer app should receive these new notifications:
      | Rejection Updated | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Manual Button" for "<rejection reason>" of the team "<team>"

    # ---------- STOP: tentative reason with its scrap, then the actual reason ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Tentative Reason"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>.                |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.                        |
      | Scrap Updated    | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Tentative Reason" for "<scrap>" of the team "<team>"
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Switch Job to the second product ----------
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Product Change"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Product Change", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI "In-Process Quality Check" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    And the run now works on the job sheet's second product
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI should not ask for the "In-Process Quality Check evidence"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app should receive these new notifications:
      | Scrap Updated                     | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                   |
      | Rejection Updated                 | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
      | In-Process Quality Check Approved | At <unit>, <machine> for <product> was approved by <approver> on <time>.                                       |
      | Raw Material Updated              | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                             |
    And the customer app should receive no new "In-Process Quality Check Image Updated" notification
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <previous product> | <lead> | Product Change" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <previous product> | <lead> | Product Change" for "<rejection reason>" of the team "<team>"

    # ---------- Machine Setup from WAITING: the second product's setup ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered, asked because of "Production To Setup"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Production To Setup", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the customer app should receive these new notifications:
      | Scrap Updated       | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                   |
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
      | Product Setup Start | At <unit>, the <machine> operated by <lead> has started <full flow setup type> for <product> at <time>.        |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Production To Setup" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Production To Setup" for "<rejection reason>" of the team "<team>"
    When User opens the HMI "Setup Verification" approval panel
    And User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    And the HMI should not ask for the "Setup verification evidence"
    And the customer app should receive these new notifications:
      | Setup Verification Approved | At <unit>, <machine> for <product>, operated by <lead>, setup was approved by <approver> on <time>. |
      | Raw Material Updated        | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                   |
    And the customer app should receive no new "Setup Verification Image Updated" notification
    And the HMI "First Piece Approval" button should be enabled

    # ---------- First piece approval ----------
    When User taps "First Piece Approval" on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Setup to Production"
    When User enters a random scrap quantity on the HMI and taps "Next"
    Then the HMI rejection entry should be open for "<product>", asked because of "Setup to Production", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI conversion value should be open for "<product>" with its current value in the field
    When User taps "Approve" on the HMI
    Then the HMI "First Piece Approval" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show "Setup Verification" approved by "<approver>"
    And the HMI Setup Completed should show "First Piece Approval" approved by "<approver>"
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI should not ask for the "First Piece Approval evidence"
    And the HMI "Exit Production" button should be enabled
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Scrap Updated                 | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                                                        |
      | Rejection Updated             | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.                                      |
      | Conversion Value Updated      | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>.             |
      | First Piece Approval Approved | At <unit>, <machine> for <product> was approved by <approver> on <time>.                                                                            |
      | Product Setup End             | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
    And the customer app should receive no new "First Piece Approval Image Updated" notification
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Setup to Production" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Setup to Production" for "<rejection reason>" of the team "<team>"

    # ---------- Operator change ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Operator Change"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Operator Change", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app should receive these new notifications:
      | Operator Changeover | At <unit>, the <machine> is waiting and <other lead> took over operational duties from <lead> on <date> at <clock>. |
      | Scrap Updated       | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                         |
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.       |
    And the customer app operator tile should show "<other lead>"
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Operator Change" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Operator Change" for "<rejection reason>" of the team "<team>"

    # ---------- Exit Production, then logout ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show "Exit production?"
    When User confirms Exit Production on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Exit From Production"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Exit From Production", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive these new notifications:
      | Scrap Updated     | At <unit>, <machine>, operated by <other lead>, scrap details were updated during Scrap at <time>.                   |
      | Rejection Updated | At <unit>, <machine>, operated by <other lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <other lead> | Exit From Production" for "<scrap>" of the team "<other team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <other lead> | Exit From Production" for "<rejection reason>" of the team "<other team>"
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <other lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"

  @cpnoapprovals @positive @p1
  Scenario: Approvals Disabled with Mandatory Scrap and Rejection
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: the machine's Control Plan ----------
    Given the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User leaves only "Rejection Entry, Scrap Entry" on in the machine's Control Plan
    And User switches every event of "Scrap Entry" on with Mandate Entry
    And User switches every event of "Rejection Entry" on with Mandate Entry
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then only "Rejection Entry, Scrap Entry" should be on in the machine's Control Plan
    And every event of "Scrap Entry" should be on and mandatory
    And every event of "Rejection Entry" should be on and mandatory
    And User notes the machine's Control Plan settings and closes it

    # ---------- The job sheet and the HMI's data ----------
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app

    # ---------- Operator login, then Idle to Production without the In-Process Quality Check ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app Production Plan should show "<job sheet>" as "In-progress"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log

    # ---------- WAITING: manual scrap and rejection, both mandatory ----------
    When User taps "Scrap" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI status should change to "WAITING"
    And the customer app should receive these new notifications:
      | Scrap Updated | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Manual Button" for "<scrap>" of the team "<team>"
    When User taps "Rejection" at the top of the HMI WAITING
    Then the HMI rejection entry should be open for "<product>", asked because of "Manual Button", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI status should change to "WAITING"
    And the customer app should receive these new notifications:
      | Rejection Updated | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Manual Button" for "<rejection reason>" of the team "<team>"

    # ---------- STOP: tentative reason with its scrap, then the actual reason ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Tentative Reason"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>.                |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.                        |
      | Scrap Updated    | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Tentative Reason" for "<scrap>" of the team "<team>"
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Switch Job to the second product, without the In-Process Quality Check ----------
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Product Change"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Product Change", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When the run now works on the job sheet's second product
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app should receive these new notifications:
      | Scrap Updated        | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                   |
      | Rejection Updated    | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                             |
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <previous product> | <lead> | Product Change" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <previous product> | <lead> | Product Change" for "<rejection reason>" of the team "<team>"

    # ---------- Machine Setup from WAITING, without Setup Verification and First Piece Approval ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered, asked because of "Production To Setup"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Production To Setup", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the customer app should receive these new notifications:
      | Scrap Updated       | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                   |
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
      | Product Setup Start | At <unit>, the <machine> operated by <lead> has started <full flow setup type> for <product> at <time>.        |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Production To Setup" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Production To Setup" for "<rejection reason>" of the team "<team>"
    And the HMI should not ask for the "Setup Verification" approval
    And the HMI should show "Finish the setup to start production."
    And the HMI "Run First Piece" button should be enabled
    When User taps "Run First Piece" on the HMI
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "Setup Verification Approved" notification
    And the customer app should show no new "Setup Verification" Control Plan Log
    And the HMI should not show "First Piece Approval"
    When User taps "Start Production" on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Setup to Production"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Setup to Production", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI conversion value should be open for "<product>" with its current value in the field and "Complete" to finish the setup
    When User taps "Complete" on the HMI
    Then the HMI should not ask for the "First Piece Approval" approval
    And the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show "Setup Verification" as not required
    And the HMI Setup Completed should show "First Piece Approval" as not required
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Scrap Updated     | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                                                        |
      | Rejection Updated | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.                                      |
      | Conversion Value Updated | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>. |
      | Product Setup End | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
    And the customer app should receive no new "First Piece Approval Approved" notification
    And the customer app should show no new "First Piece Approval" Control Plan Log
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Setup to Production" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Setup to Production" for "<rejection reason>" of the team "<team>"

    # ---------- Operator change ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Operator Change"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Operator Change", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app should receive these new notifications:
      | Operator Changeover | At <unit>, the <machine> is waiting and <other lead> took over operational duties from <lead> on <date> at <clock>. |
      | Scrap Updated       | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                         |
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.       |
    And the customer app operator tile should show "<other lead>"
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Operator Change" for "<scrap>" of the team "<team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Operator Change" for "<rejection reason>" of the team "<team>"

    # ---------- Exit Production, then logout ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show "Exit production?"
    When User confirms Exit Production on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Exit From Production"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI rejection entry should be open for "<product>", asked because of "Exit From Production", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive these new notifications:
      | Scrap Updated     | At <unit>, <machine>, operated by <other lead>, scrap details were updated during Scrap at <time>.                   |
      | Rejection Updated | At <unit>, <machine>, operated by <other lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <other lead> | Exit From Production" for "<scrap>" of the team "<other team>"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <other lead> | Exit From Production" for "<rejection reason>" of the team "<other team>"
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <other lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"

  @cponlyscrap @positive @p1
  Scenario: Only Scrap Entry Enabled
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: the machine's Control Plan ----------
    Given the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User leaves only "Scrap Entry" on in the machine's Control Plan
    And User switches every event of "Scrap Entry" on with Mandate Entry
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then only "Scrap Entry" should be on in the machine's Control Plan
    And every event of "Scrap Entry" should be on and mandatory
    And User notes the machine's Control Plan settings and closes it

    # ---------- The job sheet and the HMI's data ----------
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app

    # ---------- Operator login, then Idle to Production without the In-Process Quality Check ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app Production Plan should show "<job sheet>" as "In-progress"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log

    # ---------- WAITING: manual scrap (the rejection button is not offered) ----------
    When User taps "Scrap" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI status should change to "WAITING"
    And the customer app should receive these new notifications:
      | Scrap Updated | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Manual Button" for "<scrap>" of the team "<team>"
    Then the HMI WAITING should not offer "Rejection"

    # ---------- STOP: tentative reason with its scrap, then the actual reason ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Tentative Reason"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>.                |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.                        |
      | Scrap Updated    | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>. |
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Tentative Reason" for "<scrap>" of the team "<team>"
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Switch Job to the second product, without the In-Process Quality Check ----------
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Product Change"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When the run now works on the job sheet's second product
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app should receive these new notifications:
      | Scrap Updated        | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                   |
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                             |
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <previous product> | <lead> | Product Change" for "<scrap>" of the team "<team>"
    And the customer app should show no new "Rejection" card from "Product Change"

    # ---------- Machine Setup from WAITING, without Setup Verification and First Piece Approval ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI scrap entry should be open with nothing entered, asked because of "Production To Setup"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the customer app should receive these new notifications:
      | Scrap Updated       | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                   |
      | Product Setup Start | At <unit>, the <machine> operated by <lead> has started <full flow setup type> for <product> at <time>.        |
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Production To Setup" for "<scrap>" of the team "<team>"
    And the customer app should show no new "Rejection" card from "Production To Setup"
    And the HMI should not ask for the "Setup Verification" approval
    And the HMI should show "Finish the setup to start production."
    And the HMI "Run First Piece" button should be enabled
    When User taps "Run First Piece" on the HMI
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "Setup Verification Approved" notification
    And the customer app should show no new "Setup Verification" Control Plan Log
    And the HMI should not show "First Piece Approval"
    When User taps "Start Production" on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Setup to Production"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI conversion value should be open for "<product>" with its current value in the field and "Complete" to finish the setup
    When User taps "Complete" on the HMI
    Then the HMI should not ask for the "First Piece Approval" approval
    And the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show "Setup Verification" as not required
    And the HMI Setup Completed should show "First Piece Approval" as not required
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Scrap Updated     | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                                                        |
      | Conversion Value Updated | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>. |
      | Product Setup End | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should receive no new "First Piece Approval Approved" notification
    And the customer app should show no new "First Piece Approval" Control Plan Log
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Setup to Production" for "<scrap>" of the team "<team>"
    And the customer app should show no new "Rejection" card from "Setup to Production"

    # ---------- Operator change ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Operator Change"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app should receive these new notifications:
      | Operator Changeover | At <unit>, the <machine> is waiting and <other lead> took over operational duties from <lead> on <date> at <clock>. |
      | Scrap Updated       | At <unit>, <machine>, operated by <lead>, scrap details were updated during Scrap at <time>.                         |
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app operator tile should show "<other lead>"
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <lead> | Operator Change" for "<scrap>" of the team "<team>"
    And the customer app should show no new "Rejection" card from "Operator Change"

    # ---------- Exit Production, then logout ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show "Exit production?"
    When User confirms Exit Production on the HMI
    Then the HMI scrap entry should be open with nothing entered, asked because of "Exit From Production"
    When User enters a random scrap quantity on the HMI and submits it
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive these new notifications:
      | Scrap Updated     | At <unit>, <machine>, operated by <other lead>, scrap details were updated during Scrap at <time>.                   |
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show a new "Scrap" card "#<job sheet> | <scrap qty> <scrap unit> | <product> | <other lead> | Exit From Production" for "<scrap>" of the team "<other team>"
    And the customer app should show no new "Rejection" card from "Exit From Production"
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <other lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"


  @cponlyrejection @positive @p1
  Scenario: Only Rejection Entry Enabled
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: the machine's Control Plan ----------
    Given the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User leaves only "Rejection Entry" on in the machine's Control Plan
    And User switches every event of "Rejection Entry" on with Mandate Entry
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then only "Rejection Entry" should be on in the machine's Control Plan
    And every event of "Rejection Entry" should be on and mandatory
    And User notes the machine's Control Plan settings and closes it

    # ---------- The job sheet and the HMI's data ----------
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app

    # ---------- Operator login, then Idle to Production without the In-Process Quality Check ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app Production Plan should show "<job sheet>" as "In-progress"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log

    # ---------- WAITING: manual rejection (the scrap button is not offered) ----------
    Then the HMI WAITING should not offer "Scrap"
    When User taps "Rejection" at the top of the HMI WAITING
    Then the HMI rejection entry should be open for "<product>", asked because of "Manual Button", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI status should change to "WAITING"
    And the customer app should receive these new notifications:
      | Rejection Updated | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Manual Button" for "<rejection reason>" of the team "<team>"

    # ---------- STOP: tentative reason (no scrap entry), then the actual reason ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>.                |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.                        |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should show no new "Scrap" card from "Tentative Reason"
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Switch Job to the second product, without the In-Process Quality Check ----------
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI rejection entry should be open for "<product>", asked because of "Product Change", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When the run now works on the job sheet's second product
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app should receive these new notifications:
      | Rejection Updated    | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                             |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log
    And the customer app should show no new "Scrap" card from "Product Change"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <previous product> | <lead> | Product Change" for "<rejection reason>" of the team "<team>"

    # ---------- Machine Setup from WAITING, without Setup Verification and First Piece Approval ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI rejection entry should be open for "<product>", asked because of "Production To Setup", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the customer app should receive these new notifications:
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
      | Product Setup Start | At <unit>, the <machine> operated by <lead> has started <full flow setup type> for <product> at <time>.        |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should show no new "Scrap" card from "Production To Setup"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Production To Setup" for "<rejection reason>" of the team "<team>"
    And the HMI should not ask for the "Setup Verification" approval
    And the HMI should show "Finish the setup to start production."
    And the HMI "Run First Piece" button should be enabled
    When User taps "Run First Piece" on the HMI
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "Setup Verification Approved" notification
    And the customer app should show no new "Setup Verification" Control Plan Log
    And the HMI should not show "First Piece Approval"
    When User taps "Start Production" on the HMI
    Then the HMI rejection entry should be open for "<product>", asked because of "Setup to Production", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI conversion value should be open for "<product>" with its current value in the field and "Complete" to finish the setup
    When User taps "Complete" on the HMI
    Then the HMI should not ask for the "First Piece Approval" approval
    And the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show "Setup Verification" as not required
    And the HMI Setup Completed should show "First Piece Approval" as not required
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Rejection Updated | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.                                      |
      | Conversion Value Updated | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>. |
      | Product Setup End | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "First Piece Approval Approved" notification
    And the customer app should show no new "First Piece Approval" Control Plan Log
    And the customer app should show no new "Scrap" card from "Setup to Production"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Setup to Production" for "<rejection reason>" of the team "<team>"

    # ---------- Operator change ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI rejection entry should be open for "<product>", asked because of "Operator Change", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app should receive these new notifications:
      | Operator Changeover | At <unit>, the <machine> is waiting and <other lead> took over operational duties from <lead> on <date> at <clock>. |
      | Rejection Updated   | At <unit>, <machine>, operated by <lead>, the total rejected quantity of <rejected pcs> was updated at <time>.       |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app operator tile should show "<other lead>"
    And the customer app should show no new "Scrap" card from "Operator Change"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <lead> | Operator Change" for "<rejection reason>" of the team "<team>"

    # ---------- Exit Production, then logout ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show "Exit production?"
    When User confirms Exit Production on the HMI
    Then the HMI rejection entry should be open for "<product>", asked because of "Exit From Production", marked "Mandatory", with nothing entered
    When User enters a random rejection on the HMI and submits it
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive these new notifications:
      | Rejection Updated | At <unit>, <machine>, operated by <other lead>, the total rejected quantity of <rejected pcs> was updated at <time>. |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should show no new "Scrap" card from "Exit From Production"
    And the customer app should show a new "Rejection" card "#<job sheet> | <rejected pcs> pcs | <product> | <other lead> | Exit From Production" for "<rejection reason>" of the team "<other team>"
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <other lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"


  @cponlysetupverification @positive @p1
  Scenario: Only Setup Verification Enabled
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: the machine's Control Plan ----------
    Given the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User leaves only "Setup Verification" on in the machine's Control Plan
    And User switches the evidence of "Setup Verification" on in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then only "Setup Verification" should be on in the machine's Control Plan
    And "Setup Verification" should ask for evidence in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it

    # ---------- The job sheet and the HMI's data ----------
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app

    # ---------- Operator login, then Idle to Production ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app Production Plan should show "<job sheet>" as "In-progress"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log

    # ---------- WAITING offers no scrap or rejection entry ----------
    Then the HMI WAITING should not offer "Scrap"
    And the HMI WAITING should not offer "Rejection"

    # ---------- STOP: tentative reason without a scrap entry, then the actual reason ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>. |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.         |
    And the customer app should receive no new "Scrap Updated" notification
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Switch Job to the second product: no entry and no In-Process Quality Check ----------
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When the run now works on the job sheet's second product
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show no new "Scrap" card from "Product Change"
    And the customer app should show no new "Rejection" card from "Product Change"

    # ---------- Machine Setup from WAITING: Setup Verification with its evidence, no entry, no First Piece Approval ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the customer app should receive these new notifications:
      | Product Setup Start | At <unit>, the <machine> operated by <lead> has started <full flow setup type> for <product> at <time>. |
    When User notes the newest Control Plan Log in the customer app
    And User opens the HMI "Setup Verification" approval panel
    And User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    And the HMI "Setup verification evidence" popup should ask for "Image" with its countdown running
    When User uploads a new camera photo as the evidence of the new "Setup Verification" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "Setup verification evidence" popup should close by itself
    And the customer app should receive these new notifications:
      | Setup Verification Approved      | At <unit>, <machine> for <product>, operated by <lead>, setup was approved by <approver> on <time>. |
      | Raw Material Updated             | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                   |
      | Setup Verification Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.              |
    And the HMI should not show "First Piece Approval"
    When User taps "Start Production" on the HMI
    Then the HMI conversion value should be open for "<product>" with its current value in the field and "Complete" to finish the setup
    When User taps "Complete" on the HMI
    Then the HMI should not ask for the "First Piece Approval" approval
    And the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show "Setup Verification" approved by "<approver>"
    And the HMI Setup Completed should show "First Piece Approval" as not required
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Conversion Value Updated | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>.             |
      | Product Setup End        | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
    And the customer app should receive no new "First Piece Approval Approved" notification
    And the customer app should show no new "First Piece Approval" Control Plan Log
    And the customer app should show no new "Scrap" card from "Setup to Production"
    And the customer app should show no new "Rejection" card from "Setup to Production"

    # ---------- Operator change: no entry ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app should receive these new notifications:
      | Operator Changeover | At <unit>, the <machine> is waiting and <other lead> took over operational duties from <lead> on <date> at <clock>. |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app operator tile should show "<other lead>"

    # ---------- Exit Production without entries, then logout ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show "Exit production?"
    When User confirms Exit Production on the HMI
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show no new "Scrap" card from "Exit From Production"
    And the customer app should show no new "Rejection" card from "Exit From Production"
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <other lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"


  @cponlyfirstpiece @positive @p1
  Scenario: Only First Piece Approval Enabled
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: the machine's Control Plan ----------
    Given the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User leaves only "First Piece Approval" on in the machine's Control Plan
    And User switches the evidence of "First Piece Approval" on in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then only "First Piece Approval" should be on in the machine's Control Plan
    And "First Piece Approval" should ask for evidence in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it

    # ---------- The job sheet and the HMI's data ----------
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app

    # ---------- Operator login, then Idle to Production ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app Production Plan should show "<job sheet>" as "In-progress"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log

    # ---------- WAITING offers no scrap or rejection entry ----------
    Then the HMI WAITING should not offer "Scrap"
    And the HMI WAITING should not offer "Rejection"

    # ---------- STOP: tentative reason without a scrap entry, then the actual reason ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>. |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.         |
    And the customer app should receive no new "Scrap Updated" notification
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Switch Job to the second product: no entry and no In-Process Quality Check ----------
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When the run now works on the job sheet's second product
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show no new "Scrap" card from "Product Change"
    And the customer app should show no new "Rejection" card from "Product Change"

    # ---------- Machine Setup from WAITING: First Piece Approval with its evidence, no entry, no Setup Verification ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the customer app should receive these new notifications:
      | Product Setup Start | At <unit>, the <machine> operated by <lead> has started <full flow setup type> for <product> at <time>. |
    And the HMI should not ask for the "Setup Verification" approval
    And the HMI should show "Finish the setup to start production."
    And the HMI "Run First Piece" button should be enabled
    When User taps "Run First Piece" on the HMI
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    And the HMI "First Piece Approval" button should be enabled
    When User taps "First Piece Approval" on the HMI
    Then the HMI conversion value should be open for "<product>" with its current value in the field
    When User taps "Approve" on the HMI
    Then the HMI "First Piece Approval" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show "First Piece Approval" approved by "<approver>"
    And the HMI Setup Completed should show "Setup Verification" as not required
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI "First Piece Approval evidence" popup should ask for "Image and Documents" with its countdown running
    When User uploads a new camera photo and a new PDF document as the evidence of the new "First Piece Approval" Control Plan Log in the customer app
    Then the customer app Check Approval should have shown the job sheet "<job sheet>", the product "<product>" and the approver "<approver> (<setup approval type>)"
    And the HMI "First Piece Approval evidence" popup should close by itself
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Raw Material Updated               | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                                                                  |
      | Conversion Value Updated           | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>.             |
      | First Piece Approval Approved      | At <unit>, <machine> for <product> was approved by <approver> on <time>.                                                                            |
      | Product Setup End                  | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
      | First Piece Approval Image Updated | At <unit>,<machine> for <product>, approval Image has updated by <approver> at <time>.                                                              |
    And the customer app should receive no new "Setup Verification Approved" notification
    And the customer app should show no new "Setup Verification" Control Plan Log
    And the customer app should show no new "Scrap" card from "Setup to Production"
    And the customer app should show no new "Rejection" card from "Setup to Production"

    # ---------- Operator change: no entry ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app should receive these new notifications:
      | Operator Changeover | At <unit>, the <machine> is waiting and <other lead> took over operational duties from <lead> on <date> at <clock>. |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app operator tile should show "<other lead>"

    # ---------- Exit Production without entries, then logout ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show "Exit production?"
    When User confirms Exit Production on the HMI
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show no new "Scrap" card from "Exit From Production"
    And the customer app should show no new "Rejection" card from "Exit From Production"
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <other lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"


  @cpallchecksoff @positive @p1
  Scenario: All Checks Disabled
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: the machine's Control Plan ----------
    Given the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be off in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it

    # ---------- The job sheet and the HMI's data ----------
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app

    # ---------- Operator login, then Idle to Production ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User notes the newest notification of the machine in the customer app
    And User notes the newest Control Plan Log in the customer app
    And User notes the Scrap and Rejection cards of the machine in the customer app
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app Production Plan should show "<job sheet>" as "In-progress"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log

    # ---------- WAITING offers no scrap or rejection entry ----------
    Then the HMI WAITING should not offer "Scrap"
    And the HMI WAITING should not offer "Rejection"

    # ---------- STOP: tentative reason without a scrap entry, then the actual reason ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI STOPPED bar should show the tentative reason "<stop reason>"
    And the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    And the customer app should receive these new notifications:
      | Machine Stopped  | At <unit>, the <machine> operated by <lead> experienced a stoppage on <time>. |
      | Tentative Reason | At <unit>, the <machine> stoppage was due to <stop reason> on <time>.         |
    And the customer app should receive no new "Scrap Updated" notification
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Machine Stop Ack | At <unit>, the <machine> operated by <lead> experienced a stoppage due to <stop reason> on <time>. The stoppage lasted for <duration>. |

    # ---------- Switch Job to the second product: no entry and no In-Process Quality Check ----------
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI should not ask for the "In-Process Quality Check" approval
    When the run now works on the job sheet's second product
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    Then the HMI Switch Job raw materials should show "<raw material>" selected and "1 material loaded"
    When User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app should receive these new notifications:
      | Raw Material Updated | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>. |
    And the customer app should receive no new "In-Process Quality Check Approved" notification
    And the customer app should show no new "In-Process Quality Check" Control Plan Log
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show no new "Scrap" card from "Product Change"
    And the customer app should show no new "Rejection" card from "Product Change"

    # ---------- Machine Setup from WAITING: no entry, no Setup Verification, no First Piece Approval ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the customer app should receive these new notifications:
      | Product Setup Start | At <unit>, the <machine> operated by <lead> has started <full flow setup type> for <product> at <time>. |
    And the HMI should not ask for the "Setup Verification" approval
    And the HMI should show "Finish the setup to start production."
    And the HMI "Run First Piece" button should be enabled
    When User taps "Run First Piece" on the HMI
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI SETUP raw materials should show "<raw material>" on the serial "<serial>"
    And the HMI should not show "First Piece Approval"
    When User taps "Start Production" on the HMI
    Then the HMI conversion value should be open for "<product>" with its current value in the field and "Complete" to finish the setup
    When User taps "Complete" on the HMI
    Then the HMI should not ask for the "First Piece Approval" approval
    And the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    And the HMI Setup Completed should show "Setup Verification" as not required
    And the HMI Setup Completed should show "First Piece Approval" as not required
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<job sheet>" and the product "<product>"
    And the customer app machine status should change to "Waiting"
    And the customer app should receive these new notifications:
      | Raw Material Updated     | At <unit>, <machine>, operated by <lead>, has updated new raw materials at <time>.                                                                  |
      | Conversion Value Updated | At <unit>, the conversion value for the production setup on <machine> was updated to <conversion> for this product <product> at <time>.             |
      | Product Setup End        | At <unit>, the <machine> operated by <lead> has completed <full flow setup type> for <product> at <time>. The product setup duration is <duration>. |
    And the customer app should receive no new "Setup Verification Approved" notification
    And the customer app should show no new "Setup Verification" Control Plan Log
    And the customer app should receive no new "First Piece Approval Approved" notification
    And the customer app should show no new "First Piece Approval" Control Plan Log
    And the customer app should show no new "Scrap" card from "Setup to Production"
    And the customer app should show no new "Rejection" card from "Setup to Production"

    # ---------- Operator change: no entry ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app should receive these new notifications:
      | Operator Changeover | At <unit>, the <machine> is waiting and <other lead> took over operational duties from <lead> on <date> at <clock>. |
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app operator tile should show "<other lead>"

    # ---------- Exit Production without entries, then logout ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show "Exit production?"
    When User confirms Exit Production on the HMI
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app machine status should change to "Idle"
    And the customer app should receive no new "Scrap Updated" notification
    And the customer app should receive no new "Rejection Updated" notification
    And the customer app should show no new "Scrap" card from "Exit From Production"
    And the customer app should show no new "Rejection" card from "Exit From Production"
    And the customer app Production Plan should show "<job sheet>" as "On Hold"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app should receive these new notifications:
      | Operator Logout | At <unit>, the <machine> was logged out by <other lead> at <time>. The session duration was <duration>.Reason: <logout reason>. |
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"
