Feature: Operator login and logout notifications

  Each scenario puts the machine in the state its row starts from, starting from waiting, which the backend accepts
  from every state (it refuses product setup -> running and running -> product setup). For each state it publishes the
  status's own payload, checks the live session shows it, and waits until no new notification arrives for 5 seconds.
  Then it notes the newest notification, publishes the row's payload and checks, one line each: the live session
  status; that the event's notification for Quick QA APMS Production Machine is in the notifications API within 60 seconds; that no second
  one arrives within 5 seconds; and its whole message. In a message, {time} is the minute of the publish, {previous
  publish time} the minute of the publish before it, and {duration} a duration such as 0h:0m:7s; every other word must
  match exactly. Each payload is the full payload the device sends: payloads/<status>/<event>.json.

  @mqtt @notification @session
  Scenario: 1. idle sends Operator Login
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "logoff/logoff" payload
    And the live session status should be "logoff"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "idle/idle" payload
    Then the live session status should be "idle"
    And a new "Operator Login" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Operator Login" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine was accessed by Anil kumar m at {time}."

  @mqtt @notification @session
  Scenario: 31. logoff sends Operator Logout
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "logoff/logoff" payload
    And the live session status should be "logoff"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "idle/idle" payload
    And the live session status should be "idle"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "logoff/logoff" payload
    Then the live session status should be "logoff"
    And a new "Operator Logout" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Operator Logout" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine was logged out by Anil kumar m at {time}. The session duration was {duration}.Reason: Time Out."

  # APP DEFECT, seen 2026-10-26: the logout message runs "...was 0h:0m:8s.Reason: Time Out." with no space.
  @mqtt @notification @session @appdefect
  Scenario: 31. The Operator Logout message has a space before its reason
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "logoff/logoff" payload
    And the live session status should be "logoff"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "idle/idle" payload
    And the live session status should be "idle"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "logoff/logoff" payload
    Then a new "Operator Logout" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Operator Logout" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine was logged out by Anil kumar m at {time}. The session duration was {duration}. Reason: Time Out."
