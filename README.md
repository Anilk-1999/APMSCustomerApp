# APMS Customer App automation

Appium (UiAutomator2) + Cucumber tests for the APMS Customer mobile app (Flutter, Android), and in `mqtt-automation/`
the MQTT + API tests that play the HMI device.

## One-time setup on a new laptop

1. **JDK 17 or newer** (e.g. [Temurin](https://adoptium.net)). It is found from `JAVA_HOME`, `PATH` or the usual install
   folders, including Android Studio's own `jbr`.
2. **Android Studio**, for the Android SDK and an emulator: Device Manager > create a device with a **Google APIs or
   Google Play** system image (they include Gboard, which the keypad checks need), e.g. Android 15 (API 35), x86_64.
3. **Node.js LTS** ([nodejs.org](https://nodejs.org)). Appium 2.17.1 and its UiAutomator2 driver 4.2.3 are installed
   on the first run if this laptop has none.
4. **The APK** at `%USERPROFILE%\ApkFiles\ApmsCustomer.apk` (any `.apk` in that folder works; the newest is used).
   Without one, the APMS app already installed on the emulator is tested.

Maven is optional: the IDE brings its own, and `run-tests.ps1` downloads one into `tools\` when the laptop has none.

## Running

**From the IDE:** open a runner in `src/test/java/testRunner/` (one per flow, e.g. `MachineCreationRunner`,
`BdmCreationTestRunner`, `HolidaysTestRunner`) and run it.

**From a terminal:**

```
mvn test -Dtest=MachineCreationRunner          one runner
.\run-tests.ps1 -Module Machines                a whole module, failed scenarios retried once, Allure + APMS reports
.\run-tests.ps1 -Features "Machines/MachineCreation.feature:123"
.\run-tests.ps1 -Rerun -SkipAppiumRestart       only what failed last time
```

Before the first session, `testBase.LocalSetup` gets the laptop and the device ready, so nothing has to be edited
or started by hand:

- the Android SDK from `ANDROID_HOME`, `ANDROID_SDK_ROOT` or Android Studio's default folder;
- the device: the attached emulator (or phone). With none attached, it starts one (`APMS_AVD`, else an AVD with
  "APMS" in its name, else the first) and waits for it to boot;
- Appium on port 4723, started (and installed) when nothing is listening there;
- the APK installed when the device does not have that exact build, as arm64 (the QA build's Flutter is ARM-only);
- Gboard as the keyboard, heads-up notifications off, a working network on the emulator;
- the files the upload scenarios pick (`device-files/`, plus three padded PDFs it makes) copied to the device.

`run-tests.ps1` does the same itself (TestPilot runs it). Its options: `Get-Help .\run-tests.ps1 -Detailed`.

Optional settings, each an environment variable or a `-D` property:

| Setting | Default | When to set it |
|---|---|---|
| `-Dudid=...` | the attached emulator | several devices attached |
| `APMS_AVD` | an AVD with "APMS" in its name | a different emulator should be started |
| `-Dapp=...` / `APMS_APK` | `%USERPROFILE%\ApkFiles\ApmsCustomer.apk` | the APK is elsewhere |
| `APMS_DEVICE_PIN` | none (`run-tests.ps1`: 1234) | the device has a screen-lock PIN (the app asks for it on reopen) |
| `-DappEnv=...` | Test | log in to another environment from the login footer |

## HMI device tests (Insights > Machines > HmiSetup)

`HmiSetupRunner` (every HMI setup scenario) and `HmiSetupJourneyRunner` (the two full registration journeys) drive
the machine's real Linux HMI together with the customer app on the emulator. Besides the setup above they need:

- the HMI's USB cable in this laptop: `adb devices` lists it as `device` next to the emulator (it is found by itself;
  `-Dhmi.udid=...` picks one when several are attached). No password is needed: adb on the HMI is root.
- the registered engineer's mobile number, never in git: `APMS_HMI_ENGINEER_MOBILE`, `-Dhmi.engineerMobile`, or
  `engineer.mobile=...` in `hmi-setup.local.properties` at the project root (git-ignored). The OTP is read from the
  customer app's machine Notifications.
- for the fresh-install scenario, the HMI package `apms-hmi-operator-console_<version>_arm64.deb` in
  `%USERPROFILE%\ApkFiles` (or `APMS_HMI_DEB`).

The tests read the HMI screen through a small agent they load into the running HMI app, tap with `xdotool` (installed
on the HMI), and connect only the known-good PLC settings. A run leaves the HMI registered on its operator login. App
defects found so far: `docs/HMI_SETUP_DEFECTS.md`.

## Reports

Everything goes under `reports/` (not in git, rebuilt by every run):

- `reports/ExtentReport.html`, `reports/APMSExtentReport.pdf`: every run, including a runner run from the IDE;
- `reports/allure-report/index.html` and `reports/apms-report/index.html`: built by `run-tests.ps1`.

Every failure says where it happened, what was expected and what the app showed, with a screenshot.

## Layout

```
src/test/java/
  testRunner/       one runner per flow (the only classes to run)
  StepDefinitions/  steps: one call or one assertion each
  pageObject/       screens, by module
  hooks/            login before each scenario, recovery, screenshots
  testBase/         BaseClass (the Appium session), LocalSetup (laptop + device setup)
  hmi/              HmiDevice (the HMI over USB: adb, taps, its screen, app start/reset/install), the screen agent
  utilities/, reporting/, diagnostics/ (probes used while building flows, not tests)
src/test/resources/features/CustomerLogin/   the feature files: Configurations/<Module>, Insights/...
device-files/       files the upload scenarios pick on the device
scripts/            run-setup.ps1: finds Java and Maven for both run-tests.ps1 scripts
mqtt-automation/    the MQTT suite: see its README (it needs three secrets that are never in git)
```

## When a run fails at the start

- "Failed to create access token" at login, or every search empty: the backend's auth service is down, not the tests.
- The app never gets past its first screen on a cold-booted emulator: a "System UI isn't responding" dialog. It is closed
  automatically at the start; if it comes back mid-run, close it and rerun.
- An emulator that has been up for a day slows every step: cold-boot it (`adb emu kill`, then start it again).
