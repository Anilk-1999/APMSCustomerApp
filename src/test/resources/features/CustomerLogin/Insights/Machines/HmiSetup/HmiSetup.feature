# Notes for this feature (app facts, defects, history): docs/feature-notes/HmiSetup.md
@regression @hmi @hmisetup
Feature: Register the machine's HMI device and connect it to the PLC

  Background:
    Given the settings of the HMI, its machine and its PLC are loaded
    And the HMI is connected over USB
    And the customer app shows the Notifications of "<machine>"

  # ---------- Navigation ----------

  @hmifirstlaunch @navigation @p1 @smoke @sanity
  Scenario: The first launch shows Machine Configuration Required
    Given the HMI app is reset to its first launch
    Then the HMI should show "Tap To Configure Machine"
    And the HMI status should read "LOGOFF"
    And the HMI should show the icon "PLC or MQTT disconnected"
    And the HMI should show the icon "Machine run locked"
    And the HMI should show "Machine Configuration"
    And the HMI should show "Required"
    And the HMI should show "This device isn't configured to the machine yet. Please complete machine configuration to activate."
    And the HMI "Start Configuration" button should be enabled
    And the HMI should show "Secure device provisioning"
    And the HMI footer should show the installed HMI app version

  @hmifirstlaunch @navigation @p1 @sanity
  Scenario: Tap To Configure Machine opens the locked registration with the mobile number step
    Given the HMI app is reset to its first launch
    When User taps "Tap To Configure Machine" on the HMI
    Then the HMI should show "Machine registration is locked"
    And the HMI should show "Only registered engineers can set up this device. Verify your mobile number to continue."
    And the HMI should show "Mobile number"
    And the HMI should show "Enter the OTP"
    And the HMI should show "Register the machine"
    And the HMI should show "Your mobile number"
    And the HMI should show "We'll text a one-time code to this number."
    And the HMI should show "98765 43210"
    And the HMI should show "Tap inside the number to move the cursor."
    And the HMI mobile number counter should read "0 / 10"
    And the HMI keypad should show the keys "1 2 3 4 5 6 7 8 9 Clear 0" and the "Delete" key
    And the HMI "Send OTP" button should be disabled
    And the HMI "Back to login" button should be enabled

  @hmifirstlaunch @navigation @p1
  Scenario: Start Configuration opens the same mobile number step
    Given the HMI app is reset to its first launch
    When User taps "Start Configuration" on the HMI
    Then the HMI should show "Machine registration is locked"
    And the HMI should show "Your mobile number"
    And the HMI mobile number counter should read "0 / 10"

  @hmifirstlaunch @navigation @p1
  Scenario: Back to login on the mobile number step returns to Machine Configuration Required
    Given the HMI app is reset to its first launch
    When User taps "Tap To Configure Machine" on the HMI
    Then the HMI should show "Your mobile number"
    When User taps "Back to login" on the HMI
    Then the HMI should show "Machine Configuration"
    And the HMI should show "Required"
    And the HMI "Start Configuration" button should be enabled

  @hmilogin @navigation @p1
  Scenario: The code step shows where the OTP went, and Change number and Back return to the mobile number step
    Given the HMI is on its LOGOFF screen
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps the "Open registration" icon on the HMI
    And User enters the engineer's mobile number on the HMI keypad
    And User taps "Send OTP" on the HMI
    Then the HMI should show "Enter the code"
    And the HMI should show "Check your messages"
    And the HMI should show "We've sent a 4-digit code to your mobile. It's valid for 60 seconds."
    And the HMI code step should say it was sent to the engineer's mobile number
    And the HMI should show "Didn't get it?"
    And the HMI resend countdown should be running
    And the HMI "Verify & continue" button should be disabled
    And the HMI "Change number" button should be enabled
    And a new OTP notification for "<machine>" should arrive in the customer app
    When User taps "Change number" on the HMI
    Then the HMI should show "Your mobile number"
    And the HMI mobile number counter should read "10 / 10"
    When User taps "Send OTP" on the HMI
    Then the HMI should show "Enter the code"
    When User taps "Back" on the HMI
    Then the HMI should show "Your mobile number"

  @hmilogin @navigation @p1
  Scenario: The name of a registered machine opens its locked registration
    Given the HMI is registered to its machine
    Then the HMI status should read "LOGOFF"
    And the HMI should show the icon "PLC & MQTT connected"
    When User taps the "Open registration" icon on the HMI
    Then the HMI should show "Machine registration is locked"
    And the HMI mobile number counter should read "0 / 10"
    And the HMI "Send OTP" button should be disabled

  # ---------- Positive - every saved value is read back ----------

  @hmifirstlaunch @hmiregistration @hmijourney @positive @p1 @e2e
  Scenario: An engineer registers the HMI from its first launch and the machine goes live with PLC & MQTT connected
    Given User notes the operator teams subscribed to the machine in the customer app
    And the HMI app is reset to its first launch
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
    And the HMI Machine info "UNIT" should be "<unit>."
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
    And the HMI should show the icon "PLC & MQTT connected"
    And the HMI TEAM LOGIN should list exactly the noted operator teams
    And the HMI "Sync data" button should be enabled
    When User restarts the HMI app
    Then the HMI should open the operator login of "<machine>"
    And the HMI should show the icon "PLC & MQTT connected"

  @hmiregistration @hmijourney @positive @p1
  Scenario: An engineer re-registers a registered machine from its LOGOFF screen and it goes live again
    Given the HMI is registered to its machine
    Then the HMI status should read "LOGOFF"
    And the HMI should show the icon "PLC & MQTT connected"
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps the "Open registration" icon on the HMI
    Then the HMI should show "Machine registration is locked"
    When User enters the engineer's mobile number on the HMI keypad
    And User taps "Send OTP" on the HMI
    Then the HMI code step should say it was sent to the engineer's mobile number
    And a new OTP notification for "<machine>" should arrive in the customer app
    When User enters the OTP from the customer app on the HMI keypad
    And User taps "Verify & continue" on the HMI
    Then the HMI registration should be on step 1 "Machine info"
    And the HMI Machine info should show the machine "<machine>"
    And the HMI Machine info GID should be the machine's GID in the customer app
    When User taps "Continue" on the HMI
    Then the HMI registration should be on step 2 "Sync data"
    And the HMI should be ready to sync its APIs
    When User taps "Sync" on the HMI
    Then the HMI sync should finish with every API synced
    When User taps "Continue" on the HMI
    Then the HMI registration should be on step 3 "Verify data"
    When User checks every dataset of the HMI Verify data
    And User taps "Continue to PLC setup" on the HMI
    Then the HMI registration should be on step 4 "PLC setup"
    And the HMI PLC setup should show the machine's PLC settings
    When User connects the HMI to the PLC
    Then the HMI 32-bit word order should be "<word order>"
    And the HMI register mapping should map its healths in sort order from "<health start register>", each a noted health and 16-bit by default
    When User taps "Save mapping" on the HMI
    Then the HMI registration should be on step 5 "Verify PLC"
    And the HMI should show "Connected · <plc protocol>"
    And the HMI should show "<plc ip> : <plc port> · unit <plc unit>"
    When User taps "Continue" on the HMI
    Then the HMI should show "Machine is ready"
    When User taps "Go to operator login" on the HMI
    Then the HMI should open the operator login of "<machine>"
    And the HMI should show the icon "PLC & MQTT connected"
    When User restarts the HMI app
    Then the HMI should open the operator login of "<machine>"
    And the HMI should show the icon "PLC & MQTT connected"

  @hmilogin @positive @p1
  Scenario: Resend code after the code expired sends a new OTP that registers
    Given the HMI is on its LOGOFF screen
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps the "Open registration" icon on the HMI
    And User enters the engineer's mobile number on the HMI keypad
    And User taps "Send OTP" on the HMI
    Then a new OTP notification for "<machine>" should arrive in the customer app
    When User waits until the HMI code expires
    Then the HMI should show "Code expired — resend to get a new one."
    And the HMI "Resend code" button should be enabled
    When User notes the newest OTP notification in the customer app
    And User taps "Resend code" on the HMI
    Then the HMI resend countdown should be running
    And a new OTP notification for "<machine>" should arrive in the customer app
    And the new OTP should differ from the expired one
    When User enters the OTP from the customer app on the HMI keypad
    And User taps "Verify & continue" on the HMI
    Then the HMI registration should be on step 1 "Machine info"

  @hmiregistration @positive @p1
  Scenario: The Verify data tabs open their own dataset, and Previous and Next walk every dataset
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 3 "Verify data"
    When User checks every dataset of the HMI Verify data
    Then the HMI "Continue to PLC setup" button should be enabled
    And Previous on the last HMI Verify data dataset should open the one before it
    When User opens every HMI Verify data tab from the last to the first
    Then the HMI "Previous" button should be disabled
    And every HMI Verify data dataset should list its rows, else an app defect is recorded

  @hmiregistration @positive @p1
  Scenario: Edit PLC settings reopens PLC setup with the saved values, and reconnecting keeps them
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 5 "Verify PLC"
    When User taps "Edit PLC settings" on the HMI
    Then the HMI registration should be on step 4 "PLC setup"
    And the HMI PLC setup should show the machine's PLC settings
    When User connects the HMI to the PLC
    And User taps "Save mapping" on the HMI
    Then the HMI registration should be on step 5 "Verify PLC"
    And the HMI should show "Connected · <plc protocol>"
    And the HMI should show "<plc ip> : <plc port> · unit <plc unit>"

  @hmiregistration @healthwidths @positive @p1
  Scenario: 32 and 32F health widths and the word order are saved, read back and put back to 16-bit and the machine's word order
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 4 "PLC setup"
    When User connects the HMI to the PLC
    And User selects width "32" for the health with sort 1 in the HMI register mapping
    Then the HMI register mapping should place every health's registers by its width from "<health start register>"
    When User selects width "32F" for the health with sort 2 in the HMI register mapping
    And User selects width "32" for the last health in the HMI register mapping
    And User selects the HMI 32-bit word order "ABCD"
    Then the HMI register mapping should place every health's registers by its width from "<health start register>"
    And the HMI 32-bit word order should be "ABCD"
    When User taps "Save mapping" on the HMI
    Then the HMI registration should be on step 5 "Verify PLC"
    When User taps "Edit PLC settings" on the HMI
    And User connects the HMI to the PLC
    Then the HMI register mapping should keep the widths it had before the save
    And the HMI register mapping should place every health's registers by its width from "<health start register>"
    And the HMI 32-bit word order should be "ABCD"
    When User selects width "16" for every health in the HMI register mapping
    And User selects the HMI 32-bit word order "<word order>"
    And User taps "Save mapping" on the HMI
    And User taps "Edit PLC settings" on the HMI
    And User connects the HMI to the PLC
    Then the HMI register mapping should map every health 16-bit in sort order from "<health start register>"
    And the HMI 32-bit word order should be "<word order>"
    When User taps "Save mapping" on the HMI
    Then the HMI registration should be on step 5 "Verify PLC"

  @hmiregistration @positive @p1
  Scenario: Stay in configuration on Machine is ready returns to PLC setup
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 6 "Finish"
    When User taps "Stay in configuration" on the HMI
    Then the HMI registration should be on step 4 "PLC setup"
    And the HMI PLC setup should show the machine's PLC settings

  @hmiregistration @positive @p1
  Scenario: Local settings open each page read-only and Back to registration returns to the step
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 1 "Machine info"
    When User taps "Local settings" on the HMI
    Then the HMI should show "LOCAL SETTINGS"
    And the HMI should show "Device & machine"
    And the HMI should show "Settings for this panel. Changes apply immediately."
    And the HMI should show "Software update"
    And the HMI should show "Software is up to date"
    And the HMI should show "New releases download automatically and appear here."
    And the HMI Local settings should show the installed HMI app version
    When User taps "Local database" on the HMI
    Then the HMI should show "The on-device store that keeps the machine's data while offline."
    And the HMI should show "Responding to PING"
    When User taps "Machine configuration" on the HMI
    Then the HMI should show "How this machine behaves during a shift."
    And the HMI should show "Actual reason"
    And the HMI should show "Stop machine latency"
    When User taps "Setting" on the HMI
    Then the HMI should show "The device's own clock and its wired connection to the PLC."
    And the HMI should show "Timezone"
    And the HMI should show "PLC LAN — static IP"
    When User taps "Back to registration" on the HMI
    Then the HMI registration should be on step 1 "Machine info"

  @hmifirstlaunch @hmiinstall @positive @p1
  Scenario: A fresh install of the HMI .deb opens on Machine Configuration Required with its own version
    Given the HMI app is freshly installed from the HMI .deb
    Then the HMI should show "Tap To Configure Machine"
    And the HMI should show "Machine Configuration"
    And the HMI should show "Required"
    And the HMI should show the icon "PLC or MQTT disconnected"
    And the HMI footer should show the installed HMI app version
    And the installed HMI app version should be the version of the HMI .deb

  # ---------- Negative - nothing is registered or saved ----------

  @hmilogin @negative @p1
  Scenario: A mobile number that is not a registered engineer gets no OTP
    Given the HMI is on its LOGOFF screen
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps the "Open registration" icon on the HMI
    And User enters a random unregistered mobile number on the HMI keypad
    And User taps "Send OTP" on the HMI
    Then the HMI should show "User Not Found or User Not Subscribed to this Unit"
    And the HMI should show "Your mobile number"
    And the HMI should not show "Enter the code"
    And no new OTP notification should be in the customer app

  @hmilogin @negative @p1
  Scenario: A wrong OTP is refused and the attempts left are counted
    Given the HMI is on its LOGOFF screen
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps the "Open registration" icon on the HMI
    And User enters the engineer's mobile number on the HMI keypad
    And User taps "Send OTP" on the HMI
    Then a new OTP notification for "<machine>" should arrive in the customer app
    When User enters a wrong OTP on the HMI keypad
    And User taps "Verify & continue" on the HMI
    Then the HMI should show "The OTP you entered is incorrect. You have 2 attempt(s) left."
    And the HMI should show "Enter the code"
    When User taps "Clear" on the HMI
    And User enters the OTP from the customer app on the HMI keypad
    And User taps "Verify & continue" on the HMI
    Then the HMI registration should be on step 1 "Machine info"

  @hmilogin @negative @p1
  Scenario: An expired OTP cannot be verified
    Given the HMI is on its LOGOFF screen
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps the "Open registration" icon on the HMI
    And User enters the engineer's mobile number on the HMI keypad
    And User taps "Send OTP" on the HMI
    Then a new OTP notification for "<machine>" should arrive in the customer app
    When User waits until the HMI code expires
    And User enters the OTP from the customer app on the HMI keypad
    Then the HMI should show "Code expired — resend to get a new one."
    And the HMI "Verify & continue" button should be disabled
    And the HMI should show "Enter the code"

  @hmilogin @negative @p1
  Scenario: The code sent before Resend code is refused once a new code is sent
    Given the HMI is on its LOGOFF screen
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps the "Open registration" icon on the HMI
    And User enters the engineer's mobile number on the HMI keypad
    And User taps "Send OTP" on the HMI
    Then a new OTP notification for "<machine>" should arrive in the customer app
    When User waits until the HMI code expires
    And User notes the newest OTP notification in the customer app
    And User taps "Resend code" on the HMI
    Then a new OTP notification for "<machine>" should arrive in the customer app
    When User enters the previous OTP on the HMI keypad
    And User taps "Verify & continue" on the HMI
    Then the HMI should show "The OTP you entered is incorrect. You have 2 attempt(s) left."
    When User taps "Clear" on the HMI
    And User enters the OTP from the customer app on the HMI keypad
    And User taps "Verify & continue" on the HMI
    Then the HMI registration should be on step 1 "Machine info"

  @hmiregistration @negative @p1
  Scenario: Connect stays disabled while the IP address or the Port is empty
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 4 "PLC setup"
    When User sets the HMI PLC field "Port" to "<plc port>"
    And User sets the HMI PLC field "IP address" to ""
    Then the HMI "Connect" button should be disabled
    When User sets the HMI PLC field "IP address" to "<plc ip>"
    Then the HMI "Connect" button should be enabled
    When User sets the HMI PLC field "Port" to ""
    Then the HMI "Connect" button should be disabled
    When User sets the HMI PLC field "Port" to "<plc port>"
    Then the HMI "Connect" button should be enabled

  @hmiregistration @negative @p1
  Scenario Outline: An IP address that is not an IPv4 address is refused at Connect: <case>
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 4 "PLC setup"
    When User sets the HMI PLC field "Port" to "<plc port>"
    And User sets the HMI PLC field "IP address" to "<ip>"
    And User connects the HMI to the PLC
    Then the HMI should show "<message>"
    And the HMI registration should be on step 4 "PLC setup"
    When User sets the HMI PLC field "IP address" to "<plc ip>"
    And User connects the HMI to the PLC
    And User taps "Save mapping" on the HMI
    Then the HMI should show "<plc ip> : <plc port> · unit <plc unit>"

    Examples:
      | case                | ip        | message                                                               |
      | octet above 255     | 300.1.1.1 | Could not connect to PLC: Failed to contruct ModbusTCPMaster instance. |
      | three parts only    | 192.168.1 | Could not connect to PLC: Connect timed out                           |

  @hmiregistration @negative @p1
  Scenario: A PLC address with no PLC times out and the right address then connects
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 4 "PLC setup"
    And no Modbus device should answer at "<ip with no plc>" on the machine's PLC port
    When User sets the HMI PLC field "Port" to "<plc port>"
    And User sets the HMI PLC field "IP address" to "<ip with no plc>"
    And User connects the HMI to the PLC
    Then the HMI should show "Could not connect to PLC: Connect timed out"
    And the HMI registration should be on step 4 "PLC setup"
    When User sets the HMI PLC field "IP address" to "<plc ip>"
    And User connects the HMI to the PLC
    Then the HMI should show "PLC Register Mapping"
    When User taps "Save mapping" on the HMI
    Then the HMI should show "Connected · <plc protocol>"
    And the HMI should show "<plc ip> : <plc port> · unit <plc unit>"

  @hmiregistration @negative @p1
  Scenario Outline: A port the PLC does not listen on is refused at Connect: <case>
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 4 "PLC setup"
    When User sets the HMI PLC field "IP address" to "<plc ip>"
    And User sets the HMI PLC field "Port" to "<port>"
    And User connects the HMI to the PLC
    Then the HMI should show "<message>"
    And the HMI registration should be on step 4 "PLC setup"
    When User sets the HMI PLC field "Port" to "<plc port>"
    And User connects the HMI to the PLC
    And User taps "Save mapping" on the HMI
    Then the HMI should show "<plc ip> : <plc port> · unit <plc unit>"

    Examples:
      | case  | port | message                                       |
      | zero  | 0    | Could not connect to PLC: Connection refused |

  @hmifirstlaunch @hmiregistration @appdefect @negative @p1 @sanity
  Scenario: After a first launch PLC setup offers the machine's PLC address
    Given the HMI app is reset to its first launch
    And the HMI registration is open on step 4 "PLC setup"
    Then the HMI PLC setup should show:
      | IP address | <plc ip> |

  @hmiregistration @appdefect @negative @p1 @sanity
  Scenario: Verify data shows the approvers that Sync data downloaded
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 3 "Verify data"
    When User taps the HMI Verify data tab "Approvers"
    Then the HMI Verify data should show the "Approvers" dataset
    And the HMI should not show "This dataset was not downloaded. Go back to Sync data and sync again."

  @hmiregistration @appdefect @negative @p1 @sanity
  Scenario: Go to operator login shows the machine's name in the top bar straight away
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 6 "Finish"
    When User taps "Go to operator login" on the HMI
    Then the HMI should open the operator login of "<machine>"
    And the HMI machine chip should read "<machine>"

  # ---------- Edge cases ----------

  @hmiregistration @edge @p1
  Scenario: Skip verification goes straight to PLC setup
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 3 "Verify data"
    When User taps "Skip verification" on the HMI
    Then the HMI registration should be on step 4 "PLC setup"

  @hmiregistration @edge @p1
  Scenario: Skip on the register mapping keeps the saved mapping and goes to Verify PLC
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 4 "PLC setup"
    When User connects the HMI to the PLC
    And User taps "Skip" on the HMI
    Then the HMI registration should be on step 5 "Verify PLC"
    And the HMI should show "<plc ip> : <plc port> · unit <plc unit>"
    When User taps "Edit PLC settings" on the HMI
    And User connects the HMI to the PLC
    Then the HMI register mapping should map every health 16-bit in sort order from "<health start register>"
    When User taps "Save mapping" on the HMI
    Then the HMI registration should be on step 5 "Verify PLC"

  @hmilogin @edge @p1
  Scenario: Send OTP tapped three times quickly sends one OTP
    Given the HMI is on its LOGOFF screen
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps the "Open registration" icon on the HMI
    And User enters the engineer's mobile number on the HMI keypad
    And User taps "Send OTP" on the HMI 3 times quickly
    Then the HMI should show "Enter the code"
    And exactly one new OTP notification should be in the customer app

  @hmiregistration @edge @p1
  Scenario: Sync tapped three times quickly runs one sync
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 2 "Sync data"
    And the HMI should be ready to sync its APIs
    When User taps "Sync" on the HMI 3 times quickly
    Then the HMI sync should finish with every API synced

  @hmiregistration @edge @p1
  Scenario: Restarting the HMI app during registration returns to the machine's operator login
    Given the HMI is registered to its machine
    And the HMI registration is open on step 3 "Verify data"
    When User restarts the HMI app
    Then the HMI should open the operator login of "<machine>"

  @hmiregistration @edge @p1
  Scenario: Back to login inside the registration asks for the OTP again
    Given the HMI is registered to its machine
    And the HMI registration is open on step 2 "Sync data"
    When User taps "Back to login" on the HMI
    Then the HMI should open the operator login of "<machine>"
    When User taps the "Open registration" icon on the HMI
    Then the HMI should show "Machine registration is locked"

  @hmilogin @edge @p1
  Scenario: Tapping inside the number moves the cursor so a middle digit can be deleted
    Given the HMI is on its LOGOFF screen
    When User taps the "Open registration" icon on the HMI
    And User enters "9876501234" on the HMI keypad
    Then the HMI mobile number counter should read "10 / 10"
    When User taps the HMI mobile number after its 5th digit
    And User taps the "Delete" icon on the HMI
    Then the HMI mobile number counter should read "9 / 10"
    When User taps the "Clear number" icon on the HMI
    Then the HMI mobile number counter should read "0 / 10"
    And the HMI "Send OTP" button should be disabled

  # ---------- Boundary values (BVA) ----------

  @hmilogin @bva @p1
  Scenario: The mobile number takes at most 10 digits, and Delete and Clear take them off
    Given the HMI is on its LOGOFF screen
    When User taps the "Open registration" icon on the HMI
    And User enters "98765" on the HMI keypad
    Then the HMI mobile number counter should read "5 / 10"
    And the HMI "Send OTP" button should be disabled
    When User enters "01234" on the HMI keypad
    Then the HMI mobile number counter should read "10 / 10"
    And the HMI "Send OTP" button should be enabled
    When User enters "5" on the HMI keypad
    Then the HMI mobile number counter should read "10 / 10"
    When User taps the "Delete" icon on the HMI
    Then the HMI mobile number counter should read "9 / 10"
    When User taps "Clear" on the HMI
    Then the HMI mobile number counter should read "0 / 10"
    And the HMI "Send OTP" button should be disabled

  @hmilogin @appdefect @bva @p1 @sanity
  Scenario: Send OTP stays disabled until the 10th digit of the mobile number
    Given the HMI is on its LOGOFF screen
    When User taps the "Open registration" icon on the HMI
    And User enters "987650" on the HMI keypad
    Then the HMI mobile number counter should read "6 / 10"
    And the HMI "Send OTP" button should be disabled
    When User enters "123" on the HMI keypad
    Then the HMI mobile number counter should read "9 / 10"
    And the HMI "Send OTP" button should be disabled
    When User enters "4" on the HMI keypad
    Then the HMI mobile number counter should read "10 / 10"
    And the HMI "Send OTP" button should be enabled
    When User taps the "Delete" icon on the HMI
    Then the HMI mobile number counter should read "9 / 10"
    And the HMI "Send OTP" button should be disabled

  @hmilogin @bva @p1
  Scenario: The OTP takes exactly 4 digits before Verify & continue is enabled
    Given the HMI is on its LOGOFF screen
    When User opens the machine's Notifications in the customer app
    And User notes the newest OTP notification in the customer app
    When User taps the "Open registration" icon on the HMI
    And User enters the engineer's mobile number on the HMI keypad
    And User taps "Send OTP" on the HMI
    Then a new OTP notification for "<machine>" should arrive in the customer app
    When User enters "123" on the HMI keypad
    Then the HMI code boxes should show "1 2 3"
    And the HMI "Verify & continue" button should be disabled
    When User enters "4" on the HMI keypad
    Then the HMI code boxes should show "1 2 3 4"
    And the HMI "Verify & continue" button should be enabled
    When User enters "5" on the HMI keypad
    Then the HMI code boxes should show "1 2 3 4"
    When User taps "Clear" on the HMI
    Then the HMI code boxes should show ""
    And the HMI "Verify & continue" button should be disabled

  @hmiregistration @bva @p1
  Scenario Outline: Port <port> at the edge of the port range: <case>
    Given the HMI is on its LOGOFF screen
    And the HMI registration is open on step 4 "PLC setup"
    When User sets the HMI PLC field "IP address" to "<plc ip>"
    And User sets the HMI PLC field "Port" to "<port>"
    And User connects the HMI to the PLC
    Then the HMI should show "<message>"
    When User sets the HMI PLC field "Port" to "<plc port>"
    And User connects the HMI to the PLC
    And User taps "Save mapping" on the HMI
    Then the HMI should show "<plc ip> : <plc port> · unit <plc unit>"

    Examples:
      | case                          | port  | message                                           |
      | lowest port, nothing listens  | 1     | Could not connect to PLC: Connection refused     |
      | highest port, nothing listens | 65535 | Could not connect to PLC: Connection refused     |
      | one above the highest         | 65536 | Could not connect to PLC: port out of range:65536 |
