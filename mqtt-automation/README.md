# mqtt-automation

Plays the part of the HMI device: publishes real machine payloads to the APMS MQTT broker, then checks through the APMS
APIs that the backend processed them. No HMI screen is involved anywhere — only the broker and the REST APIs.

## Layout

```
src/main/java/com/apms/mqtt/      the framework, with no Cucumber in it
  config/    Environment          settings for one environment (stage by default), secrets kept apart
  http/      HttpApiClient        one HTTP client: JSON in and out, ApiException with method, URL, status and body
  api/       AuthApi              dashboard login, the Bearer token for the verify APIs
             DeviceApi            MQTT token reissue and the broker's CA certificate (HTTP Basic Auth)
             SessionApi           today's sessions, the live session, session details
             NotificationApi      the dashboard's notifications, newest first
  mqtt/      MqttConnection       TLS connection to the broker, publish
             MqttCredentials      what a token reissue hands out
             TlsSocketFactories   trusts the APMS CA certificate
  payload/   MachinePayload       a captured payload template with values set (token, terminalTime, ...)
             MachineStatus        the statuses, their mc_status codes and live session codes
  verify/    LiveSessionVerifier  polls until the live session shows the expected status
             NotificationVerifier reads the notifications API: the first one of an event, no second one, quiet
             ExpectedMessage      a message as a feature writes it, with {time} and the other placeholders
  mqtt/      DevicePublisher      publishes payloads/{status}/{event}.json as the device does

src/test/java/com/apms/mqtt/      the Cucumber layer
  context/   ScenarioContext      per-scenario state, shared by hooks and steps (PicoContainer)
  hooks/     ConnectionHooks      login, token reissue and MQTT connect before each scenario, disconnect after
  steps/     one class per area, each step one call and, for a check, one assertion: NotificationSteps (the
             whole notification flow), MachineStatusSteps, LiveSessionSteps, SessionDetailsSteps, DiscoverySteps

src/test/java/testRunner/          MqttTestRunner       runs every feature (runners live in testRunner, as in the app suite)

src/test/resources/
  config/    stage.properties, dev.properties   committed settings, no secrets
             secrets.example.properties         copy to secrets-stage.properties (git-ignored) and fill in
  features/  one folder per flow:        machine-status/MachineStatus.feature, machine-status/StatusOrder.feature,
                                         notifications/<State>Notifications.feature, notifications/ScrapUpdated.feature,
                                         discovery/NotificationDiscovery.feature
  payloads/  one folder per status:      idle/, logoff/, product_setup/, waiting/, running/, stopped/, maintenance/,
                                         bypass/: the status's own payload ({status}/{status}.json) and the full
                                         payload of every event sent in it, e.g. waiting/waiting_scrap.json
```

## Running

On any laptop, from this folder:

```
.\run-tests.ps1 -Module notifications                      every notification scenario
.\run-tests.ps1 -Module notifications -Tags "@running"     one state's rows
.\run-tests.ps1 -Module machine-status                     the status scenarios
```

The script finds Java 17+ (JAVA_HOME, PATH, the usual install folders, Android Studio's jbr) and Maven (PATH, else it
fetches Maven into `..\tools\` once), runs Maven online the first time so it downloads the libraries, and offline after
that. The first run asks for the three secrets (below) if this computer has none and saves them, git-ignored. At the end
it prints each failed scenario with the reason.

Plain Maven works too, once the secrets are in place:

```
mvn test                                                         every feature (stage)
mvn test "-Dcucumber.filter.tags=@smoke"                         the seven single-status scenarios
mvn test "-Dcucumber.filter.tags=@order"                         the status-order scenarios
mvn test "-Dcucumber.filter.name=Publish running status and verify"
mvn test "-Dcucumber.features=@target/rerun.txt"                 only what failed last time
mvn test "-Dcucumber.execution.dry-run=true"                     checks every step is defined, connects to nothing
mvn test -Denv=dev                                               reads config/dev.properties instead of stage
```

Reports: `target/cucumber-reports/mqtt.html` and `mqtt.json`.

## Notifications

Some payloads make the backend send a dashboard notification. Every notification scenario reads the same way, one
action or check per line:

```
Given the client publishes the "waiting/waiting" payload                         the row's starting state
And the live session status should be "waiting"                                  the backend took it
And the client waits until no new notification arrives for 5 seconds            its own notifications are over
When the client notes the newest notification                                    the new ones are after this one
And the client publishes the "running/running" payload                           the event
Then the live session status should be "running"
And a new "Machine Start" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
And no second "Machine Start" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine was started by Anil kumar m on {time}."
```

- **The notifications API is checked like APMSRestAssured checks an API:** HTTP 200, `msg` "Notifications fetched",
  `data.count` equal to the list, every notification with its id, event name, message and time; any other answer
  fails at once. It is read page by page (`cursor`) back to the noted notification, so "not in the API" means it is
  really not there. A notification counts for a machine only when its message names it (other machines of the
  organization share the list).
- **Every scenario starts from waiting** and walks the device's path from there (waiting -> product setup,
  waiting -> running -> stopped, waiting -> logoff -> idle), so it passes whatever state the previous scenario left.
  The backend returns to waiting from every state, but refuses product setup -> running and running -> product setup:
  the live session keeps the old status. `features/discovery/StateTransitions.feature` (tag `@transitions`) checks
  the transitions the scenarios rely on.
- **Payloads:** one folder per status, and every file is the full payload the device sends, so anyone can read what
  an event publishes without putting files together. `{status}/{status}.json` is the status itself, as the Linux HMI
  captured it on stage on 2026-11-03 (Quick QA APMS Production Machine, operator 9 Anil kumar m, product 7 "10*10
  Products", job sheet 62); the other files are the events sent in that status, the same payload with ONLY the event's
  values changed (`product_setup/setup_with_scrap`,
  `waiting/waiting_with_first_approval`, `waiting/scrap_manual_button`, ...). Two values are filled in at publish:
  `"NEW_UID"` (an id the device makes new for every capture: scrap, raw material, approval) gets a fresh one, and the
  token placeholder gets `license.token`.
- **Exactly one** is two lines: the first notification of the event within 60 s, then no second one within 5 s. Each
  failure lists every notification that did arrive, those of other machines marked.
- **The message** must match completely. `{time}` is the publish minute (or the next one), `{previous publish time}` the
  same for the publish before it (the state the machine was put in), `{duration}` a duration like `0h:0m:7s`; every
  other character must be equal. A failure prints the expected text with the times filled in, and the actual one.
- **The event name** is matched with surrounding spaces ignored ("Machine Bypass " arrives with a trailing space); the
  exact name is checked in an `@appdefect` scenario, left out of normal runs.

| Feature | Rows of the notification table |
|---|---|
| `notifications/OperatorSessionNotifications.feature` | 1 Operator Login, 31 Operator Logout |
| `notifications/SetupNotifications.feature` | 2 Product Setup Start, 3 Setup Verification Approved, 5 Scrap Updated, 6 Raw Material Updated |
| `notifications/WaitingNotifications.feature` | 8 Product Setup End + First Piece Approval Approved, 10 Scrap Updated, 11 Raw Material Updated, 13 Operator Changeover, 28 Machine Stop Ack |
| `notifications/RunningNotifications.feature` | 16 Machine Start, 17 Scrap Updated, 18 Raw Material Updated, 21 Quality Approval Reminder |
| `notifications/StopNotifications.feature` | 25 Machine Stopped, 26 Tentative Reason |
| `notifications/BypassNotifications.feature` | 29 Machine Bypass |
| `notifications/ScrapUpdated.feature` | Scrap Updated for every control-plan scrap event (`scrap_event_code`) |

Stage (2026-11-03) renamed four events: Setup Approved -> Setup Verification Approved, First Piece Approved -> First
Piece Approval Approved, Production Approval Reminder -> Quality Approval Reminder, and Quality Approved ->
In-Process Quality Check Approved.

Rows 9 (Conversion Value Updated: with the first approval), 15 (In-Process Quality Check Approved: needs a capture) and
30 (Bypass Reason Updated: bypass_reason 87) have their payloads; their scenarios come with the flow. Rows 7, 12, 13,
14, 19, 20, 21 and 27 send nothing with the value changed (operator_id, part_id, js_req_id, pa_remainder), not even
with a new operator session or the product's job sheet; rows 4 and 22-24 need values not known yet. Each feature lists
its own.

`features/discovery/NotificationDiscovery.feature` (tag `@discovery`, left out of normal runs) is the tool used to learn
what each payload sends: it lists every notification that arrives instead of asserting.

A `-Dcucumber.filter.tags` replaces the runner's own tags, so leave the app defects out yourself:

```
mvn test "-Dcucumber.filter.tags=@notification and not @appdefect"   every notification scenario
mvn test "-Dcucumber.filter.tags=@running and not @appdefect"        one state's rows (@session @setup @waiting @running @stop @bypass @scrap)
mvn test "-Dcucumber.filter.tags=@appdefect"                         the known app defects only
mvn test "-Dcucumber.filter.tags=@discovery and not @transitions"    list what each payload sends
mvn test "-Dcucumber.filter.tags=@transitions"                       check the state transitions
```

## Settings and secrets

`config/{env}.properties` holds everything that is not secret. The login password, the processor password and the
machine's license token are never in git: they go in `config/secrets-{env}.properties` (e.g. `secrets-stage.properties`,
git-ignored; `secrets.example.properties` shows the keys), or come from `-Dlogin.password=...` or an environment
variable named after the key (`LOGIN_PASSWORD`, `PROCESSOR_PASSWORD`, `LICENSE_TOKEN`), which is the way to pass them
in CI. Get the values from the suite's owner directly, never through git or a shared chat. `run-tests.ps1` asks for
missing ones in a terminal and stops with their names when it cannot ask (TestPilot). A missing setting in a plain
Maven run stops the run with a message naming it.

Payload files do not carry the license token: `MachinePayload.withLicenseToken` sets it from `license.token` at
publish time, so a renewed license is changed in one place, and a payload still holding the placeholder is refused.

## Adding a flow (scrap, raw material, health, notifications, ...)

1. **Capture a real payload first.** The backend reads a fixed schema, so a payload must keep the keys exactly as the
   device sends them; only values change. Save it as `payloads/<status>/<event>.json`, the whole payload, with
   `"NEW_UID"` for an id the device makes new per capture. Never write one by hand.
2. **Values that change per test** get a method on `MachinePayload` (like `withTerminalTimeNow`) or a payload class of
   the flow's own in `payload/`, built the same way.
3. **A new API** (a notification list, for example) gets its own class in `api/`, built on `HttpApiClient`, returning
   the response's `data`. Keep URLs in `config/{env}.properties`.
4. **Waiting for the backend** goes in `verify/`, polling with Awaitility like `LiveSessionVerifier`, and returns what it
   last saw so a failure can say what the backend showed instead.
5. **Steps** go in a new class in `steps/` that takes `ScenarioContext` in its constructor. Anything the next step needs
   goes into `ScenarioContext`.
6. **Feature** in `features/<flow>/`, every action and check written out as its own step.

An event payload is the whole payload in its status's folder, e.g. `payloads/waiting/scrap_manual_button.json` (the
waiting payload with its scrap and `scrap_event_id` 4), loaded with `MachinePayload.fromTemplate("waiting/scrap_manual_button")`.

A capture id such as `scrap_device_uuid` must be new on every publish, so the file says `"NEW_UID"` there: the backend
ignores a scrap whose id it has already seen, and no notification follows.

A quoted value in a feature needs `{string}` in the step annotation, never `{word}`: `{word}` keeps the quotes, and
`Boolean.parseBoolean("\"true\"")` is `false`.

## When a status check fails

"No live session (ses_id=0) was listed at all, yesterday or today": the message adds the machine's newest session in the
last 7 days. The list files a session under the date its shift started, so the check reads yesterday and today (the
night shift's live session is under yesterday after midnight). If the newest session is days old, the backend stopped
recording sessions for the machine then, even the 08:00/20:00 shift changeovers it creates by itself: the publish
reached the broker, but the stage service that consumes `APMS/STAGE/MD/DATA` is not processing it. Seen 2026-11-10:
nothing since 2026-11-08 20:00 IST. That is for the backend team; no change here can fix it.

Otherwise the failure message carries the live session record the backend returned. If its `cdt` is the same as in an
earlier run, the same backend service has stalled.
