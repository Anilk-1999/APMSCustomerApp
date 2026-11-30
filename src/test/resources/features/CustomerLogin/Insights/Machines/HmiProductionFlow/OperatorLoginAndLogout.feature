# Notes for this feature (app facts, defects, history): docs/feature-notes/OperatorLoginAndLogout.md
@regression @hmi @hmiproductionflow @operatorlogin
Feature: Operator login and logout on the machine's HMI, checked in the customer app - Insights > Machines > HMI production flow

  The operator signs in and out on the machine's HMI; every step is checked again in the customer app.
  Test data - nothing is fixed here; the run finds it first and prints it in the report:
    <machine>                the machine the HMI is registered to
    <unit>                   the unit the customer app's notifications name
    <team>                   the machine's operator team with the most members
    <lead>                   the team lead of <team>
    <member 1>               a member of <team> other than the lead, as the HMI lists them
    <member 2>               another member of <team> other than the lead
    <members>                how many members <team> has besides the lead
    <other team>             another operator team of the machine
    <other lead>             the team lead of <other team>
    <logout reason>          the first logout reason the HMI lists
    <logout reason 2>        the second logout reason the HMI lists
    <logout search>          a word that only one logout reason has
    <logout search reason>   the logout reason that <logout search> finds
    <time>                   any time the app writes in a notification (only its form is checked)
    <date>                   any date the app writes in a notification (only its form is checked)
    <clock>                  any clock time the app writes in a notification (only its form is checked)
    <duration>               any session duration the app writes (only its form is checked)
  Numbers that come from the configuration (members, teams) are never written here: they are compared with what
  the HMI and the customer app show.

  Background:
    Given the HMI is connected over USB
    And the HMI is registered to its machine
    And the run's test data is found on the HMI and in the customer app
    And the customer app shows the Information of "<machine>"

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: The LOGOFF screen offers exactly the operator teams subscribed to the machine
    Given no team is signed in on the HMI
    When User notes the operator teams subscribed to the machine in the customer app
    Then the HMI status should read "LOGOFF"
    And the HMI should show "TEAM LOGIN"
    And the HMI TEAM LOGIN should list exactly the noted operator teams
    And the HMI TEAM LOGIN should show the team "<team>" led by "<lead>"
    And the HMI TEAM LOGIN should show the team "<other team>" led by "<member 1>"
    And the HMI should show "Sync data"

  @navigation @p1 @sanity
  Scenario: Tapping a team signs its lead in and opens Team Attendance with nobody else marked present
    Given no team is signed in on the HMI
    When User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    And the HMI Team Attendance lead should be "<lead>" tagged "TEAM LEAD, YOU"
    And the HMI Team Attendance lead should be present since a sign-in time
    And the HMI should show "Marked out automatically at logout"
    And the HMI should show "Mark all present"
    And the HMI should show "Tap a member to mark them present"
    And the HMI should show "Tap the exit icon to mark someone absent"
    And the HMI Team Attendance should list "<member 1>" as not marked present
    And the HMI Team Attendance should list "<member 2>" as not marked present
    And the HMI Team Attendance should show nobody else present
    And the HMI should show "No one else marked yet"
    And the HMI should show "Members you mark present appear here."
    And the HMI Team Attendance should count 1 present out of every member it lists
    And the HMI Team Attendance headings should count the members listed under them
    And the HMI Team Attendance footer should read "No changes."
    And the HMI Team Attendance button should read "Done"
    And the HMI "Cancel" button should be enabled
    And the HMI status should change to "IDLE"

  @navigation @p1
  Scenario: IDLE shows the signed-in operator, a running auto-logout countdown and the four places to go
    Given the team "<team>" is signed in on the HMI with only its lead
    Then the HMI status should read "IDLE"
    And the HMI IDLE auto-logout countdown should be running
    And the HMI IDLE greeting should read "Welcome Back, Good" and the part of the day
    And the HMI should show the icon "Log out"
    And the HMI should show "TEAMS SIGNED IN"
    And the HMI IDLE should show the team "<team>"
    And the HMI IDLE should show the operator "<lead>"
    And the HMI IDLE operator code should be the code the customer app shows for "<lead>" in the attendance of "<team>"
    And the HMI IDLE operator rating should be the rating on the customer app operator tile
    And the HMI IDLE should show a phone number for the operator
    And the HMI should show "Choose where you'd like to go."
    And the HMI IDLE should offer the tiles "Machine Setup, Production, Maintenance, Sync Data"

  @navigation @p1
  Scenario: The IDLE team chip opens the team's Team Attendance, and Cancel returns to IDLE
    Given the team "<team>" is signed in on the HMI with only its lead
    When User opens the HMI Team Attendance from the IDLE team chip
    Then the HMI Team Attendance should be open for the team "<team>"
    And the HMI Team Attendance lead should be "<lead>" tagged "TEAM LEAD, YOU"
    And the HMI Team Attendance lead should be present since a sign-in time
    And the HMI Team Attendance should count 1 present out of every member it lists
    And the HMI Team Attendance footer should read "No changes."
    When User cancels the HMI Team Attendance
    Then the HMI status should read "IDLE"
    And the HMI IDLE should show the team "<team>"

  @navigation @p1
  Scenario: Log out opens the logout reasons to choose from
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Log out" on the HMI
    Then the HMI logout reasons should be open
    And the HMI logout reasons subtitle should read "Choose why you're logging off — this is recorded with your session."
    And the HMI logout reasons should offer a search field and a refresh button
    And the HMI logout reasons should list "<logout reason>"
    And the HMI status should read "IDLE"

  # ---------- Positive - every saved value is read back ----------

  @hmiproductionjourney @positive @p1 @e2e
  Scenario: The team lead signs in alone and the customer app records the login, the Idle status and the attendance
    Given no team is signed in on the HMI
    When User notes the newest notification of the machine in the customer app
    And User taps the team "<team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<team>"
    When User notes the team members the HMI Team Attendance lists
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<team>"
    And the HMI IDLE should show the operator "<lead>"
    And a new "Operator Login" notification should arrive in the customer app reading "At <unit>, the <machine> was accessed by <lead> at <time>."
    And exactly one new "Operator Login" notification should be in the customer app
    And the customer app machine status should change to "Idle"
    And the customer app operator tile should show "<lead>"
    And the customer app team chip should show "<team>" out of every member the HMI listed
    And the customer app Team Attendance should show the card of "<team>" for the machine's shift
    And the customer app Attendance Details of "<team>" should list exactly the noted team members
    And the customer app Attendance Details should show "<lead>" as "IN" with Last Out "Active"
    And the customer app Attendance Details should show "<member 1>" as "OUT"
    And the customer app Attendance Details should show "<member 2>" as "OUT"

  @positive @p1
  Scenario: The lead marks one member present at sign-in and saves, and that member is IN in the customer app
    Given no team is signed in on the HMI
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User notes the team members the HMI Team Attendance lists
    And User marks "<member 1>" present on the HMI Team Attendance
    Then the HMI Team Attendance should list "<member 1>" as present with "Will mark present — not yet saved"
    And the HMI Team Attendance should list "<member 2>" as not marked present
    And the HMI Team Attendance should count 2 present out of every member it lists
    And the HMI Team Attendance headings should count the members listed under them
    And the HMI Team Attendance footer should read "1 change not yet saved — tap Save to keep them."
    And the HMI Team Attendance button should read "Save (1)"
    When User confirms the HMI Team Attendance with "Save (1)"
    Then the HMI status should change to "IDLE"
    When User opens the HMI Team Attendance from the IDLE team chip
    Then the HMI Team Attendance should list "<member 1>" as present with "Present · in at <time>"
    And the HMI Team Attendance should count 2 present out of every member it lists
    And the HMI Team Attendance footer should read "No changes."
    When User cancels the HMI Team Attendance
    Then the customer app machine status should change to "Idle"
    And the customer app team chip should show "<team>" out of every member the HMI listed
    And the customer app Team Attendance should show the card of "<team>" for the machine's shift
    And the customer app Attendance Details should show "<lead>" as "IN" with Last Out "Active"
    And the customer app Attendance Details should show "<member 1>" as "IN" with Last Out "Active"
    And the customer app Attendance Details should show "<member 2>" as "OUT"

  @positive @p1
  Scenario: Mark all present at sign-in puts every member of the team IN
    Given no team is signed in on the HMI
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User notes the team members the HMI Team Attendance lists
    And User marks all members present on the HMI Team Attendance
    Then the HMI should show "Everyone is present"
    And the HMI should not show "Mark all present"
    And the HMI Team Attendance should list "<member 1>" as present with "Will mark present — not yet saved"
    And the HMI Team Attendance should list "<member 2>" as present with "Will mark present — not yet saved"
    And the HMI Team Attendance should count every member it lists as present
    And the HMI Team Attendance headings should count the members listed under them
    And the HMI Team Attendance footer should read "<members> changes not yet saved — tap Save to keep them."
    And the HMI Team Attendance button should read "Save (<members>)"
    When User confirms the HMI Team Attendance with "Save (<members>)"
    Then the HMI status should change to "IDLE"
    And the customer app machine status should change to "Idle"
    And the customer app team chip should show "<team>" out of every member the HMI listed
    And the customer app Team Attendance should show the card of "<team>" for the machine's shift
    And the customer app Attendance Details should show "<lead>" as "IN" with Last Out "Active"
    And the customer app Attendance Details should show "<member 1>" as "IN" with Last Out "Active"
    And the customer app Attendance Details should show "<member 2>" as "IN" with Last Out "Active"

  @positive @p1
  Scenario: A member marked absent mid-session from the IDLE team chip is OUT in the customer app
    Given the team "<team>" is signed in on the HMI with only its lead
    When User opens the HMI Team Attendance from the IDLE team chip
    And User marks "<member 1>" present on the HMI Team Attendance
    And User confirms the HMI Team Attendance with "Save (1)"
    Then the customer app Team Attendance should show the card of "<team>" for the machine's shift
    And the customer app Attendance Details should show "<member 1>" as "IN" with Last Out "Active"
    When User opens the HMI Team Attendance from the IDLE team chip
    And User notes the team members the HMI Team Attendance lists
    And User marks "<member 1>" absent on the HMI Team Attendance
    Then the HMI Team Attendance should list "<member 1>" as not marked present
    And the HMI Team Attendance should count 1 present out of every member it lists
    And the HMI Team Attendance footer should read "1 change not yet saved — tap Save to keep them."
    And the HMI Team Attendance button should read "Save (1)"
    When User confirms the HMI Team Attendance with "Save (1)"
    Then the HMI status should change to "IDLE"
    And the customer app Team Attendance should show the card of "<team>" for the machine's shift
    And the customer app Attendance Details should show "<member 1>" as "OUT"
    And the customer app Attendance Details should show "<lead>" as "IN" with Last Out "Active"

  @hmiproductionjourney @positive @p1
  Scenario: Log out with a reason returns to LOGOFF and the customer app records the logout, its reason and everybody OUT
    Given the team "<team>" is signed in on the HMI with only its lead
    When User opens the HMI Team Attendance from the IDLE team chip
    And User marks "<member 1>" present on the HMI Team Attendance
    And User confirms the HMI Team Attendance with "Save (1)"
    And User notes the newest notification of the machine in the customer app
    And User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason>" on the HMI
    Then the HMI status should change to "LOGOFF"
    And the HMI should show "TEAM LOGIN"
    And a new "Operator Logout" notification should arrive in the customer app reading "At <unit>, the <machine> was logged out by <lead> at <time>. The session duration was <duration>.Reason: <logout reason>."
    And exactly one new "Operator Logout" notification should be in the customer app
    And the customer app machine status should change to "Log Off"
    And the customer app machine status reason should read "Log Off" "<logout reason>"
    And the customer app should show no operator tile and no team chip
    And the customer app Team Attendance should show the card of "<team>" for the machine's shift
    And the customer app Attendance Details should show "<lead>" as "OUT"
    And the customer app Attendance Details should show "<member 1>" as "OUT"
    And the customer app Attendance Details last session of "<lead>" should be closed with a duration

  @positive @p1
  Scenario: Operator change at IDLE - <team> logs out, <other team> signs in, and the customer app records one Operator Changeover
    Given the team "<team>" is signed in on the HMI with only its lead
    When User notes the newest notification of the machine in the customer app
    And User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason 2>" on the HMI
    Then the HMI status should change to "LOGOFF"
    When User taps the team "<other team>" on the HMI TEAM LOGIN
    Then the HMI Team Attendance should be open for the team "<other team>"
    And the HMI Team Attendance lead should be "<other lead>" tagged "TEAM LEAD, YOU"
    When User notes the team members the HMI Team Attendance lists
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<other team>"
    And the HMI IDLE should show the operator "<other lead>"
    And a new "Operator Changeover" notification should arrive in the customer app reading "At <unit>, the <machine> is idle and <other lead> took over operational duties from <lead> on <date> at <clock>."
    And exactly one new "Operator Changeover" notification should be in the customer app
    And the customer app machine status should change to "Idle"
    And the customer app operator tile should show "<other lead>"
    And the customer app team chip should show "<other team>" out of every member the HMI listed
    And the customer app Team Attendance should show the card of "<other team>" for the machine's shift
    And the customer app Attendance Details should show "<other lead>" as "IN" with Last Out "Active"

  @positive @p2
  Scenario: The same team signing in twice in one shift adds one session for its lead
    Given no team is signed in on the HMI
    And the team "<team>" is signed in on the HMI with only its lead
    And the customer app Team Attendance should show the card of "<team>" for the machine's shift
    When User notes the sessions of "<lead>" in the customer app Attendance Details
    And User taps "Log out" on the HMI
    And User picks the logout reason "<logout reason 2>" on the HMI
    Then the HMI status should change to "LOGOFF"
    When User taps the team "<team>" on the HMI TEAM LOGIN
    And User confirms the HMI Team Attendance with "Done"
    Then the HMI status should change to "IDLE"
    And the customer app Team Attendance should show the card of "<team>" for the machine's shift
    And the customer app Attendance Details should show one more session for "<lead>" than noted
    And the customer app Attendance Details should show "<lead>" as "IN" with Last Out "Active"

  @positive @p2
  Scenario: Searching the logout reasons narrows the cards to the matching reason
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Log out" on the HMI
    Then the HMI logout reasons should be open
    When User notes the HMI logout reasons
    And User searches the HMI logout reasons for "<logout search>"
    Then the HMI logout reasons should list only "<logout search reason>"
    When User taps the HMI logout reasons refresh button
    Then the HMI logout reasons should list "<logout search reason>"

  # ---------- Negative ----------

  @negative @p1
  Scenario: Cancel on the sign-in Team Attendance keeps the lead signed in and marks nobody else present
    Given no team is signed in on the HMI
    When User notes the newest notification of the machine in the customer app
    And User taps the team "<team>" on the HMI TEAM LOGIN
    And User notes the team members the HMI Team Attendance lists
    And User marks "<member 1>" present on the HMI Team Attendance
    And User cancels the HMI Team Attendance
    Then the HMI status should change to "IDLE"
    And the HMI IDLE should show the team "<team>"
    And a new "Operator Login" notification should arrive in the customer app reading "At <unit>, the <machine> was accessed by <lead> at <time>."
    When User opens the HMI Team Attendance from the IDLE team chip
    Then the HMI Team Attendance should list "<member 1>" as not marked present
    And the HMI Team Attendance should count 1 present out of every member it lists
    When User cancels the HMI Team Attendance
    Then the customer app Team Attendance should show the card of "<team>" for the machine's shift
    And the customer app Attendance Details should show "<lead>" as "IN" with Last Out "Active"
    And the customer app Attendance Details should show "<member 1>" as "OUT"

  @negative @p1
  Scenario: Members marked mid-session and then closed with the X are not saved
    Given the team "<team>" is signed in on the HMI with only its lead
    When User opens the HMI Team Attendance from the IDLE team chip
    And User marks all members present on the HMI Team Attendance
    And User closes the HMI Team Attendance with its X
    Then the HMI status should read "IDLE"
    When User opens the HMI Team Attendance from the IDLE team chip
    Then the HMI Team Attendance should show nobody else present
    And the HMI Team Attendance should count 1 present out of every member it lists
    And the HMI Team Attendance footer should read "No changes."
    When User cancels the HMI Team Attendance
    Then the customer app Team Attendance should show the card of "<team>" for the machine's shift
    And the customer app Attendance Details should show "<member 1>" as "OUT"
    And the customer app Attendance Details should show "<member 2>" as "OUT"

  @negative @p1
  Scenario: A member marked present and taken back with the exit icon leaves no change to save
    Given the team "<team>" is signed in on the HMI with only its lead
    When User opens the HMI Team Attendance from the IDLE team chip
    And User marks "<member 2>" present on the HMI Team Attendance
    Then the HMI Team Attendance button should read "Save (1)"
    When User marks "<member 2>" absent on the HMI Team Attendance
    Then the HMI Team Attendance should list "<member 2>" as not marked present
    And the HMI Team Attendance should show nobody else present
    And the HMI Team Attendance footer should read "No changes."
    And the HMI Team Attendance button should read "Done"
    When User cancels the HMI Team Attendance
    Then the HMI status should read "IDLE"

  @negative @p1
  Scenario: The team lead cannot be marked absent - only members present have the exit icon
    Given the team "<team>" is signed in on the HMI with only its lead
    When User opens the HMI Team Attendance from the IDLE team chip
    Then the HMI Team Attendance should offer the exit icon only to members present
    When User marks "<member 1>" present on the HMI Team Attendance
    Then the HMI Team Attendance should offer the exit icon only to members present
    When User cancels the HMI Team Attendance
    Then the HMI status should read "IDLE"

  @negative @p2
  Scenario: A logout reason search with no match lists no reason
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Log out" on the HMI
    And User searches the HMI logout reasons for "zzqx"
    Then the HMI logout reasons should list no reason
    And the HMI should show "No reasons match \"zzqx\"."

  @appdefect @negative @p2
  Scenario: The logout reasons offer a visible Cancel back to IDLE
    Given the team "<team>" is signed in on the HMI with only its lead
    When User taps "Log out" on the HMI
    Then the HMI logout reasons should be open
    And the HMI logout reasons should offer a visible Cancel

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: The First In shown for the lead is the first session's In time minus the shift start
    Given the team "<team>" is signed in on the HMI with only its lead
    And the customer app Team Attendance should show the card of "<team>" for the machine's shift
    Then the customer app First In of "<lead>" should be their first session's In time measured from the shift start

  @hmirestart @edge @p1
  Scenario: Restarting the HMI app at IDLE starts it again on LOGOFF with no team signed in
    Given the team "<team>" is signed in on the HMI with only its lead
    When User notes the newest notification of the machine in the customer app
    And User restarts the HMI app
    Then the HMI status should change to "LOGOFF"
    And the HMI should show "TEAM LOGIN"
    And the HMI should show the icon "PLC & MQTT connected"
    And the HMI TEAM LOGIN should show the team "<team>" led by "<lead>"
    And no new "Operator Login" notification should be in the customer app
    And the customer app machine status should change to "Log Off"

  @appdefect @edge @p1 @sanity
  Scenario: The machine view team chip counts the members present the same way the HMI does
    Given the team "<team>" is signed in on the HMI with only its lead
    When User opens the HMI Team Attendance from the IDLE team chip
    And User notes the team members the HMI Team Attendance lists
    And User marks "<member 1>" present on the HMI Team Attendance
    And User confirms the HMI Team Attendance with "Save (1)"
    Then the HMI status should change to "IDLE"
    And the customer app team chip should show "<team>" with the HMI's present count out of every member it listed

  # ---------- Boundary values (BVA) ----------

  @bva @p2
  Scenario: The present counter and Save follow each mark - none, one, all, and back to none
    Given the team "<team>" is signed in on the HMI with only its lead
    When User opens the HMI Team Attendance from the IDLE team chip
    Then the HMI Team Attendance should count 1 present out of every member it lists
    And the HMI Team Attendance button should read "Done"
    When User marks "<member 1>" present on the HMI Team Attendance
    Then the HMI Team Attendance should count 2 present out of every member it lists
    And the HMI Team Attendance button should read "Save (1)"
    And the HMI Team Attendance footer should read "1 change not yet saved — tap Save to keep them."
    When User marks "<member 2>" present on the HMI Team Attendance
    Then the HMI Team Attendance should count every member it lists as present
    And the HMI Team Attendance button should read "Save (2)"
    And the HMI Team Attendance footer should read "2 changes not yet saved — tap Save to keep them."
    And the HMI Team Attendance headings should count the members listed under them
    When User marks "<member 1>" absent on the HMI Team Attendance
    And User marks "<member 2>" absent on the HMI Team Attendance
    Then the HMI Team Attendance should count 1 present out of every member it lists
    And the HMI Team Attendance button should read "Done"
    And the HMI Team Attendance footer should read "No changes."
    When User cancels the HMI Team Attendance
    Then the HMI status should read "IDLE"
