@regression @hmi @hmisessions @downtime
Feature: HMI status changes become downtime sessions, read back in the customer app's Downtime Summary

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

  # ==================== Positive ====================

  @fullsequence @positive @p1 @sanity @e2e
  Scenario: A full production day on the HMI, status by status, is read back session by session in the Downtime Summary
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB

    # ---------- Customer app: every check of the machine's Control Plan off ----------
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
    When User notes the newest Downtime session of the machine in the customer app

    # ---------- Log Off to Idle ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And the customer app machine status should change to "Idle"
    And User sends the manual health value the HMI asks for from the customer app

    # ---------- Idle to Waiting, loading a raw material ----------
    When User taps "Production" on the HMI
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
    And the customer app machine status should change to "Waiting"

    # ---------- Waiting to Stopped, and back to Waiting with the actual reason ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    When User taps "Update Actual Reason" on the HMI
    Then the HMI actual stop reasons should be open for the tentative reason "<stop reason>"
    When User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"

    # ---------- Product changeover in Waiting ----------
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

    # ---------- Waiting to Setup, and Setup to Waiting ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the HMI "Run First Piece" button should be enabled
    When User taps "Run First Piece" on the HMI
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    When User taps "Start Production" on the HMI
    Then the HMI conversion value should be open for "<product>" with its current value in the field and "Complete" to finish the setup
    When User taps "Complete" on the HMI
    Then the HMI Setup Completed should show the operator "<lead>" and the product "<product>"
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"

    # ---------- Operator changeover in Waiting ----------
    When User opens the operator profile of "<lead>" on the HMI WAITING
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the operator "<other lead>" in its top bar
    And the customer app operator tile should show "<other lead>"

    # ---------- Waiting to Stopped, Stopped to Setup, Setup to Idle ----------
    When User sends the manual health value the HMI asks for from the customer app
    And User taps STOP on the HMI WAITING
    Then the HMI should show "Stop the machine?"
    When User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    And the HMI tentative stop reasons should be open
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the customer app machine status should change to "Stopped" with the reason "Tentative" "<stop reason>"
    When User taps "Machine Setup" at the top of the HMI STOPPED
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    When User taps "Exit" on the HMI
    Then the HMI should show "Exit reason"
    When User picks the first exit reason listed on the HMI
    Then the HMI status should change to "IDLE"
    And the customer app machine status should change to "Idle"

    # ---------- Idle to Log Off ----------
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app machine status should change to "Log Off"

    # ---------- Downtime Summary: the sessions of this day, from the bottom up ----------
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product          | Reason          | Icons                   |
      | Idle    |                  |                 |                         |
      | Waiting | <first product>  |                 | Raw Material Changeover |
      | Waiting | <first product>  |                 |                         |
      | Stopped | <first product>  | <stop reason>   |                         |
      | Waiting | <first product>  |                 | Product Changeover      |
      | Waiting | <second product> |                 |                         |
      | Setup   | <second product> |                 | Raw Material Changeover |
      | Setup   | <second product> |                 |                         |
      | Waiting | <second product> |                 | Operator Changeover     |
      | Waiting | <second product> |                 |                         |
      | Stopped | <second product> | <stop reason>   |                         |
      | Setup   | <second product> |                 |                         |
      | Idle    |                  |                 |                         |
      | Log Off |                  | <logout reason> |                         |
    And the noted session should end at the minute the first new session started
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And no new session should read "Data Lost"
    And each new session should last from its start to its end

    # ---------- Downtime Summary: the details of a session ----------
    When User opens the details of new session 4 in the Downtime Summary
    Then the session details should show the status, start, end and duration of its card
    And the session details should show the team "<team>" and the operator "<lead>"
    And the session details should show the product "<first product>" and the job sheet "<job sheet>"
    And the session details should show the shift the customer app shows for the machine
    And the session details should show the tentative reason "<stop reason>" and the actual reason "<stop reason>"
    And the session details should mark the stop "Unauthorized"
    When User closes the session details
    And User opens the details of new session 7 in the Downtime Summary
    Then the session details should show the status, start, end and duration of its card
    And the session details should show the team "<team>" and the operator "<lead>"
    And the session details should show the product "<second product>" and the job sheet "<job sheet>"
    And the session details should show the setup type "<full flow setup type>"
    When User closes the session details
    And User opens the details of new session 10 in the Downtime Summary
    Then the session details should show the status, start, end and duration of its card
    And the session details should show the team "<other team>" and the operator "<other lead>"
    When User closes the session details

    # ---------- Downtime Summary: the day's status cards ----------
    Then every status card should show the total duration of the day's sessions of that status
    And the status cards together should show the total duration of every session of the day
    And each status card's percentage should be its share of the day's total

  @idlesetup @positive @p1 @sanity
  Scenario: Idle to Setup and back to Idle, then Setup to Waiting and Waiting to Idle, read back in the Downtime Summary
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be off in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app

    # ---------- Log Off to Idle, Idle to Setup, Setup to Idle ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User taps "Machine Setup" on the HMI
    Then the HMI should list exactly the noted product setup types
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    When User taps "Exit" on the HMI
    Then the HMI should show "Exit reason"
    When User picks the first exit reason listed on the HMI
    Then the HMI status should change to "IDLE"
    And the customer app machine status should change to "Idle"

    # ---------- Idle to Setup again, Setup to Waiting ----------
    When User taps "Machine Setup" on the HMI
    Then the HMI should list exactly the noted product setup types
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    And the HMI "Run First Piece" button should be enabled
    When User taps "Run First Piece" on the HMI
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    Then the HMI raw materials should show "<raw material>" selected
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    When User taps "Start Production" on the HMI
    Then the HMI conversion value should be open for "<product>" with its current value in the field and "Complete" to finish the setup
    When User taps "Complete" on the HMI
    And User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"
    And the customer app machine status should change to "Waiting"

    # ---------- Waiting to Idle, Idle to Log Off ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    Then the HMI should show "Exit production?"
    When User confirms Exit Production on the HMI
    Then the HMI status should change to "IDLE"
    And the customer app machine status should change to "Idle"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app machine status should change to "Log Off"

    # ---------- Downtime Summary ----------
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product         | Reason          | Icons                   |
      | Idle    |                 |                 |                         |
      | Setup   | <first product> |                 |                         |
      | Idle    |                 |                 |                         |
      | Setup   | <first product> |                 | Raw Material Changeover |
      | Setup   | <first product> |                 |                         |
      | Waiting | <first product> |                 |                         |
      | Idle    |                 |                 |                         |
      | Log Off |                 | <logout reason> |                         |
    And the noted session should end at the minute the first new session started
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And no new session should read "Data Lost"
    And each new session should last from its start to its end
    And every status card should show the total duration of the day's sessions of that status
    And the status cards together should show the total duration of every session of the day
    And each status card's percentage should be its share of the day's total

  @operatorchangeidle @positive @p1
  Scenario: An operator changeover in Idle splits the Idle session, the earlier one marked with the Operator Changeover icon
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And the HMI is registered to its machine
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    When User opens the operator profile of "<lead>" on the HMI top bar
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the customer app operator tile should show "<other lead>"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app machine status should change to "Log Off"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product | Reason          | Icons               |
      | Idle    |         |                 | Operator Changeover |
      | Idle    |         |                 |                     |
      | Log Off |         | <logout reason> |                     |
    And the noted session should end at the minute the first new session started
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And each new session should last from its start to its end
    When User opens the details of new session 1 in the Downtime Summary
    Then the session details should show the team "<team>" and the operator "<lead>"
    When User closes the session details
    And User opens the details of new session 2 in the Downtime Summary
    Then the session details should show the team "<other team>" and the operator "<other lead>"
    When User closes the session details

  @operatorchangesetup @positive @p1
  Scenario: An operator changeover in Setup splits the Setup session, the earlier one marked with the Operator Changeover icon
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be off in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User taps "Machine Setup" on the HMI
    Then the HMI should list exactly the noted product setup types
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    When User opens the operator profile of "<lead>" on the HMI top bar
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should read "SETUP"
    And the customer app operator tile should show "<other lead>"
    When User taps "Exit" on the HMI
    Then the HMI should show "Exit reason"
    When User picks the first exit reason listed on the HMI
    Then the HMI status should change to "IDLE"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app machine status should change to "Log Off"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product         | Reason          | Icons               |
      | Idle    |                 |                 |                     |
      | Setup   | <first product> |                 | Operator Changeover |
      | Setup   | <first product> |                 |                     |
      | Idle    |                 |                 |                     |
      | Log Off |                 | <logout reason> |                     |
    And the noted session should end at the minute the first new session started
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And each new session should last from its start to its end
    When User opens the details of new session 3 in the Downtime Summary
    Then the session details should show the team "<other team>" and the operator "<other lead>"
    And the session details should show the setup type "<full flow setup type>"
    When User closes the session details

  @operatorchangestopped @positive @p1
  Scenario: An operator changeover in Stopped splits the Stopped session, the earlier one marked with the Operator Changeover icon
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be off in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    When User taps STOP on the HMI WAITING
    And User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    When User picks the tentative stop reason "<stop reason>" on the HMI
    And User opens the operator profile of "<lead>" on the HMI top bar
    Then the HMI should show "Change Team"
    When User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    Then the HMI Team Attendance should be open for the team "<other team>"
    When User confirms the HMI Team Attendance
    Then the HMI status should read "STOPPED"
    And the customer app operator tile should show "<other lead>"
    When User taps "Update Actual Reason" on the HMI
    And User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    When User taps "Exit Production" at the top of the HMI WAITING
    And User confirms Exit Production on the HMI
    Then the HMI status should change to "IDLE"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app machine status should change to "Log Off"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product         | Reason          | Icons                   |
      | Idle    |                 |                 |                         |
      | Waiting | <first product> |                 | Raw Material Changeover |
      | Waiting | <first product> |                 |                         |
      | Stopped | <first product> | <stop reason>   | Operator Changeover     |
      | Stopped | <first product> | <stop reason>   |                         |
      | Waiting | <first product> |                 |                         |
      | Idle    |                 |                 |                         |
      | Log Off |                 | <logout reason> |                         |
    And the noted session should end at the minute the first new session started
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And each new session should last from its start to its end
    When User opens the details of new session 4 in the Downtime Summary
    Then the session details should show the team "<team>" and the operator "<lead>"
    When User closes the session details
    And User opens the details of new session 5 in the Downtime Summary
    Then the session details should show the team "<other team>" and the operator "<other lead>"
    And the session details should show the tentative reason "<stop reason>" and the actual reason "<stop reason>"
    When User closes the session details

  @jobsheetchange @positive @p1
  Scenario: A job sheet changeover in Waiting splits the Waiting session, the earlier one marked with the Production Plan Changeover icon
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be off in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And a second job sheet with one product is used, or created, for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    When User taps "Switch Job" at the top of the HMI WAITING
    And User picks the job sheet "<other job sheet>" on the HMI
    And User picks the product "<other product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    And the HMI WAITING should show the job sheet "<other job sheet>" and the product "<other product>"
    When User taps "Exit Production" at the top of the HMI WAITING
    And User confirms Exit Production on the HMI
    Then the HMI status should change to "IDLE"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app machine status should change to "Log Off"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product         | Reason          | Icons                      |
      | Idle    |                 |                 |                            |
      | Waiting | <first product> |                 | Raw Material Changeover    |
      | Waiting | <first product> |                 | Production Plan Changeover |
      | Waiting | <other product> |                 |                            |
      | Idle    |                 |                 |                            |
      | Log Off |                 | <logout reason> |                            |
    And the noted session should end at the minute the first new session started
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And each new session should last from its start to its end
    When User opens the details of new session 3 in the Downtime Summary
    Then the session details should show the product "<first product>" and the job sheet "<job sheet>"
    When User closes the session details
    And User opens the details of new session 4 in the Downtime Summary
    Then the session details should show the product "<other product>" and the job sheet "<other job sheet>"
    When User closes the session details

  @approvalicons @positive @p1
  Scenario: Approvals mark their sessions: In-Process Quality Check and First Piece Approval with Product Approved, Setup Verification with Setup Approved
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check on in the machine's Control Plan
    And User switches "Scrap Entry" off in the machine's Control Plan
    And User switches "Rejection Entry" off in the machine's Control Plan
    And User switches the evidence of "Setup Verification" off in the machine's Control Plan
    And User switches the evidence of "First Piece Approval" off in the machine's Control Plan
    And User switches the evidence of "In-Process Quality Check" off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then "Setup Verification" should be on in the machine's Control Plan
    And "In-Process Quality Check" should be on in the machine's Control Plan
    And "First Piece Approval" should be on in the machine's Control Plan
    And "Scrap Entry" should be off in the machine's Control Plan
    And "Rejection Entry" should be off in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the operator teams subscribed to the machine in the customer app
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app

    # ---------- Idle to Waiting with the In-Process Quality Check ----------
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    Then the HMI "In-Process Quality Check" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    When User removes any raw material an earlier run left loaded on the HMI
    Then the HMI Switch Job raw materials should be open with nothing loaded yet
    When User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"

    # ---------- Machine Setup with Setup Verification and First Piece Approval ----------
    When User taps "Machine Setup" at the top of the HMI WAITING
    Then the HMI should list exactly the setup types again with "<full flow setup type>" offered
    When User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the customer app machine status should change to "Setup"
    When User opens the HMI "Setup Verification" approval panel
    And User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI raw materials should be open with nothing selected yet
    When User selects the first available raw material on the HMI
    And User taps "Continue" on the HMI
    Then the HMI should show "Machine Setup Completed"
    And the HMI "First Piece Approval" button should be enabled
    When User taps "First Piece Approval" on the HMI
    Then the HMI conversion value should be open for "<product>" with its current value in the field
    When User taps "Approve" on the HMI
    Then the HMI "First Piece Approval" approval panel should open
    When User approves it as "<approver>" with the code the customer app reads off the HMI's QR
    Then the HMI Setup Completed should show "Setup Verification" approved by "<approver>"
    And the HMI Setup Completed should show "First Piece Approval" approved by "<approver>"
    When User taps "Proceed To Production" on the HMI
    Then the HMI status should change to "WAITING"

    # ---------- Waiting to Idle, Idle to Log Off ----------
    When User taps "Exit Production" at the top of the HMI WAITING
    And User confirms Exit Production on the HMI
    Then the HMI status should change to "IDLE"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the customer app machine status should change to "Log Off"

    # ---------- Downtime Summary ----------
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product         | Reason          | Icons                                     |
      | Idle    |                 |                 |                                           |
      | Waiting | <first product> |                 | Raw Material Changeover, Product Approved |
      | Waiting | <first product> |                 | Product Approved                          |
      | Setup   | <first product> |                 | Raw Material Changeover, Setup Approved   |
      | Setup   | <first product> |                 | Setup Approved                            |
      | Waiting | <first product> |                 | Product Approved                          |
      | Idle    |                 |                 |                                           |
      | Log Off |                 | <logout reason> |                                           |
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    When User opens the details of new session 2 in the Downtime Summary
    Then the session details should show "<approver>" as the "Quality Approver"
    When User closes the session details
    And User opens the details of new session 4 in the Downtime Summary
    Then the session details should show "<approver>" as the "Setup Approver"
    When User closes the session details
    And User opens the details of new session 6 in the Downtime Summary
    Then the session details should show "<approver>" as the "Quality Approver"
    When User closes the session details

  @maintenancesession @notimplemented @positive @p2
  Scenario: Idle to Maintenance and back to Idle, with an operator changeover in Maintenance, read back in the Downtime Summary
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    And the HMI is registered to its machine
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    When User taps "Maintenance" on the HMI
    Then the HMI status should change to "MAINTENANCE"
    And the customer app machine status should change to "Maintenance"
    When User opens the operator profile of "<lead>" on the HMI top bar
    And User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    And User confirms the HMI Team Attendance
    Then the HMI status should read "MAINTENANCE"
    When User finishes the maintenance on the HMI
    Then the HMI status should change to "IDLE"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status      | Product | Reason          | Icons               |
      | Idle        |         |                 |                     |
      | Maintenance |         |                 | Operator Changeover |
      | Maintenance |         |                 |                     |
      | Idle        |         |                 |                     |
      | Log Off     |         | <logout reason> |                     |
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And the "Maintenance" status card should show the total duration of the day's sessions of that status

  @runningsession @notimplemented @positive @p2
  Scenario: Waiting to Running, Running to Stopped, with product, job sheet and operator changeovers while Running
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And a second job sheet with one product is used, or created, for "<machine>"
    And the HMI is registered to its machine
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    When User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    And User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    When the machine starts running on its PLC
    Then the HMI status should change to "RUNNING"
    And the customer app machine status should change to "Running"
    When User opens the operator profile of "<lead>" on the HMI top bar
    And User taps "Change Team" on the HMI
    And User picks the team "<other team>" led by "<other lead>" to change to on the HMI
    And User confirms the HMI Team Attendance
    Then the HMI status should read "RUNNING"
    When User taps "Switch Job" at the top of the HMI RUNNING
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<second product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI status should read "RUNNING"
    When User taps "Switch Job" at the top of the HMI RUNNING
    And User picks the job sheet "<other job sheet>" on the HMI
    And User picks the product "<other product>" on the HMI
    And User confirms Switch Job on the HMI
    Then the HMI status should read "RUNNING"
    When the machine stops on its PLC
    Then the HMI status should change to "STOPPED"
    When User picks the tentative stop reason "<stop reason>" on the HMI
    And User taps "Update Actual Reason" on the HMI
    And User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    When User taps "Exit Production" at the top of the HMI WAITING
    And User confirms Exit Production on the HMI
    And User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product          | Reason          | Icons                      |
      | Idle    |                  |                 |                            |
      | Waiting | <first product>  |                 | Raw Material Changeover    |
      | Waiting | <first product>  |                 |                            |
      | Running | <first product>  |                 | Operator Changeover        |
      | Running | <first product>  |                 | Product Changeover         |
      | Running | <second product> |                 | Production Plan Changeover |
      | Running | <other product>  |                 |                            |
      | Stopped | <other product>  | <stop reason>   |                            |
      | Waiting | <other product>  |                 |                            |
      | Idle    |                  |                 |                            |
      | Log Off |                  | <logout reason> |                            |
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And the "Running" status card should show the total duration of the day's sessions of that status

  @bypasssession @notimplemented @positive @p2
  Scenario: The machine goes to Bypass from Waiting and from Idle, read back in the Downtime Summary
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    And the HMI is registered to its machine
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    When the machine is put in bypass
    Then the HMI status should change to "BYPASS"
    And the customer app machine status should change to "Bypass"
    When the machine is taken out of bypass
    Then the HMI status should change to "IDLE"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product | Reason          | Icons |
      | Idle    |         |                 |       |
      | Bypass  |         |                 |       |
      | Idle    |         |                 |       |
      | Log Off |         | <logout reason> |       |
    And every two sessions next to each other should follow the allowed order
    And the "Bypass" status card should show the total duration of the day's sessions of that status

  @rawmaterialwaiting @notimplemented @positive @p2
  Scenario: A raw material changeover in Waiting splits the Waiting session, the earlier one marked with the Raw Material Changeover icon
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And the HMI is registered to its machine
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    When User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    And User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    When User loads another raw material from the HMI WAITING
    Then the HMI status should read "WAITING"
    When User taps "Exit Production" at the top of the HMI WAITING
    And User confirms Exit Production on the HMI
    And User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product         | Reason          | Icons                   |
      | Idle    |                 |                 |                         |
      | Waiting | <first product> |                 | Raw Material Changeover |
      | Waiting | <first product> |                 | Raw Material Changeover |
      | Waiting | <first product> |                 |                         |
      | Idle    |                 |                 |                         |
      | Log Off |                 | <logout reason> |                         |
    And every new session should start at the minute the session below it ended

  @authorizestop @notimplemented @positive @p2
  Scenario: Authorizing a stop's reason with a comment, an image and an audio marks the Stopped session with their icons
    Given the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User opens the details of the newest "Stopped" session marked "Unauthorized" in the Downtime Summary
    And User authorizes its reason with a comment, an image and an audio in the customer app
    Then the session details should no longer mark the stop "Unauthorized"
    When User closes the session details
    Then that "Stopped" session should show the "Comment", "Auth Image" and "Auth Audio" icons

  # ==================== Negative ====================

  @noswitchjob @negative @p1
  Scenario: Idle, Setup and Stopped offer no Switch Job, so no product or job sheet changeover session is made there
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be off in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And User notes the product setup types subscribed to the machine in the customer app
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And the HMI should not offer "Switch Job"
    And User sends the manual health value the HMI asks for from the customer app
    When User taps "Machine Setup" on the HMI
    And User starts the "<full flow setup type>" setup of "<product>" from the job sheet "<job sheet>" on the HMI
    Then the HMI status should read "SETUP"
    And the HMI should not offer "Switch Job"
    When User taps "Exit" on the HMI
    And User picks the first exit reason listed on the HMI
    Then the HMI status should change to "IDLE"
    When User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    And User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    When User taps STOP on the HMI WAITING
    And User confirms STOP on the HMI
    Then the HMI status should change to "STOPPED"
    When User picks the tentative stop reason "<stop reason>" on the HMI
    Then the HMI should not offer "Switch Job"
    When User taps "Update Actual Reason" on the HMI
    And User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    When User taps "Exit Production" at the top of the HMI WAITING
    And User confirms Exit Production on the HMI
    And User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then no new session should show the "Product Changeover" icon
    And no new session should show the "Production Plan Changeover" icon
    And every two sessions next to each other should follow the allowed order

  @nooperatorchangelogoff @negative @p2
  Scenario: At Log Off there is no operator to change, so the Log Off session gets no Operator Changeover icon
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    Then the HMI is on its LOGOFF screen
    And the HMI LOGOFF screen should show no operator profile to open
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the newest session should be "Log Off" without the "Operator Changeover" icon

  # ==================== Edge ====================

  @powercut @edge @p1
  Scenario: An HMI app crash of under a minute while Waiting adds a Log Off session with the reason Power Cut
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be off in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    And User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    When the HMI app is killed and started again, as after a crash or a power cut
    Then the HMI is on its LOGOFF screen
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "Power Cut"
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product         | Reason          | Icons                   |
      | Idle    |                 |                 |                         |
      | Waiting | <first product> |                 |                         |
      | Log Off |                 | Power Cut       |                         |
      | Idle    |                 |                 |                         |
      | Log Off |                 | <logout reason> |                         |
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And no new session should read "Data Lost"

  @powercutlong @edge @p1
  Scenario: The HMI app down for over a minute while Waiting adds an HMI Off session, then Log Off with the reason Power Cut
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    When User opens the machine's Control Plan
    And User switches every check off in the machine's Control Plan
    And User saves the machine's Control Plan
    And User opens the machine's Control Plan
    Then every check should be off in the machine's Control Plan
    And User notes the machine's Control Plan settings and closes it
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And the HMI is registered to its machine
    When User syncs the HMI data from its TEAM LOGIN
    Then the HMI sync should complete with every API synced
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And User sends the manual health value the HMI asks for from the customer app
    When User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    And User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    When the HMI app is killed, as in a crash
    And the HMI app stays closed for 2 minutes
    When the HMI app is started again
    Then the HMI is on its LOGOFF screen
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "Power Cut"
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    When User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product         | Reason          | Icons                   |
      | Idle    |                 |                 |                         |
      | Waiting | <first product> |                 |                         |
      | HMI Off |                 |                 |                         |
      | Log Off |                 | Power Cut       |                         |
      | Idle    |                 |                 |                         |
      | Log Off |                 | <logout reason> |                         |
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
    And no new session should read "Data Lost"

  @shiftchange @notimplemented @edge @p2
  Scenario: The end of the shift while Waiting splits the Waiting session, the earlier one marked with the Shift Changeover icon
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And the HMI is registered to its machine
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    And User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    When the machine's current shift ends while the HMI is WAITING
    Then the HMI status should read "WAITING"
    When User taps "Exit Production" at the top of the HMI WAITING
    And User confirms Exit Production on the HMI
    And User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should list these new sessions after the noted one, from the bottom up:
      | Status  | Product         | Reason          | Icons                   |
      | Idle    |                 |                 |                         |
      | Waiting | <first product> |                 | Raw Material Changeover |
      | Waiting | <first product> |                 | Shift Changeover        |
      | Waiting | <first product> |                 |                         |
      | Idle    |                 |                 |                         |
      | Log Off |                 | <logout reason> |                         |
    And the Shift Changeover session should end at the end of the shift

  @networkdrop @notimplemented @edge @p2
  Scenario: The HMI losing its network for a while in Waiting leaves no Data Lost session and no gap
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Information of "<machine>"
    Given the job sheet a previous scenario left open is used, or a new one with two products is created for "<machine>"
    And the HMI is registered to its machine
    Given the run's test data is found on the HMI and in the customer app
    When User notes the newest Downtime session of the machine in the customer app
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    And User taps "Production" on the HMI
    And User picks the job sheet "<job sheet>" on the HMI
    And User picks the product "<product>" on the HMI
    And User taps "Continue" on the HMI
    And User selects the first available raw material on the HMI
    And User taps "Submit" on the HMI
    Then the HMI status should change to "WAITING"
    When the HMI loses its network for 3 minutes
    And User taps STOP on the HMI WAITING
    And User confirms STOP on the HMI
    And User picks the tentative stop reason "<stop reason>" on the HMI
    And the HMI gets its network back
    And User taps "Update Actual Reason" on the HMI
    And User picks the actual stop reason "<stop reason>" on the HMI
    Then the HMI status should change to "WAITING"
    When User taps "Exit Production" at the top of the HMI WAITING
    And User confirms Exit Production on the HMI
    And User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then no new session should read "Data Lost"
    And every new session should start at the minute the session below it ended
    And every two sessions next to each other should follow the allowed order
