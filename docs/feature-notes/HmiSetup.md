# Notes: src/test/resources/features/CustomerLogin/Insights/Machines/HmiSetup/HmiSetup.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Feature description (the full original; the feature now carries a shorter one)

```text
The HMI operator console (the apms-hmi-operator-console .deb on the machine's Linux HMI) is driven over USB: adb as
root, taps with xdotool, the screen read from the app's own accessibility tree. An engineer registers the device:
mobile number, a 4-digit OTP that arrives in the customer app (machine view > menu > Notifications, card "OTP - HMI
Admin Login", valid 60 s, 3 attempts, "Resend code" when it expires), then six steps: Machine info, Sync data (17
APIs), Verify data (Alarms, Approvers, Product, Health), PLC setup (Modbus TCP connection, write and read registers,
health register mapping with 16 / 32 / 32F widths and the 32-bit word order), Verify PLC, Finish. "Go to operator
login" opens the LOGOFF screen with the machine's teams and "PLC & MQTT connected".
The first-launch scenarios clear the app's data (~/.apms and Redis apms:*) first; the others enter the registration
of the already registered machine through its name ("Open registration"), so the machine stays registered. The
registered state is saved before the first reset and put back after the run if a scenario left the HMI unregistered.
The PLC is real: only the known-good settings below are ever connected; wrong values are tried on the IP and the port
only, the test refuses to Connect any IP whose Modbus port answers unless it is 192.168.1.5, and the write
registers are never changed. "Detach license" is never tapped; Local settings are only read (they change the OS clock
and the PLC LAN). Texts and behaviour are the HMI's own (v2.0.8.1 stage, seen on the device 2026-11-10); app defects
are tagged @appdefect (docs/HMI_SETUP_DEFECTS.md). Known-good PLC settings: Modbus TCP, 192.168.1.5 : 502, machine write base
4999, actuator write base 5010, machine state 4099, production count 4100, reject count 4101, health start 4102,
every health 16-bit, word order CDAB.
```

## Section "Negative - nothing is registered or saved" - Scenario: After a first launch PLC setup offers the machine's PLC address

Sat above the line `Given the HMI app is reset to its first launch`.

```text
app defect (user, 2026-11-10): the address comes from the server and reads 192.168.1.6, where no PLC answers;
the machine's PLC is 192.168.1.5 - docs/HMI_SETUP_DEFECTS.md item 1
```

## Section "Negative - nothing is registered or saved" - Scenario: Verify data shows the approvers that Sync data downloaded

Sat above the line `Given the HMI is on its LOGOFF screen`.

```text
the Approvers tab reads "This dataset was not downloaded. Go back to Sync data and sync again." although Sync
reported cp-approvers among "17 of 17 succeeded." - docs/HMI_SETUP_DEFECTS.md item 2, the user to confirm
```

## Section "Negative - nothing is registered or saved" - Scenario: Go to operator login shows the machine's name in the top bar straight away

Sat above the line `Given the HMI is on its LOGOFF screen`.

```text
app defect (user, 2026-11-10): after Go to operator login the top-left chip still reads "Tap To Configure Machine"
until any action is done on the HMI - docs/HMI_SETUP_DEFECTS.md item 6
```

## Section "Boundary values (BVA)" - Scenario: Send OTP stays disabled until the 10th digit of the mobile number

Sat above the line `Given the HMI is on its LOGOFF screen`.

```text
app defect (2026-11-10): Send OTP is enabled from the 6th digit (1-5 disabled, 6-9 enabled), so a 6- to 9-digit
number can be sent - docs/HMI_SETUP_DEFECTS.md item 7
```
