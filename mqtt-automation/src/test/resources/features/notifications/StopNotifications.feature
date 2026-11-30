Feature: Stop notifications

  Each scenario puts the machine in the state its row starts from, starting from waiting, which the backend accepts
  from every state (it refuses product setup -> running and running -> product setup). For each state it publishes the
  status's own payload, checks the live session shows it, and waits until no new notification arrives for 5 seconds.
  Then it notes the newest notification, publishes the row's payload and checks, one line each: the live session
  status; that the event's notification for Quick QA APMS Production Machine is in the notifications API within 60 seconds; that no second
  one arrives within 5 seconds; and its whole message. In a message, {time} is the minute of the publish, {previous
  publish time} the minute of the publish before it, and {duration} a duration such as 0h:0m:7s; every other word must
  match exactly. Each payload is the full payload the device sends: payloads/<status>/<event>.json.

  @mqtt @notification @stop
  Scenario: 25. stop_without_reason sends Machine Stopped
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "stopped/stopped" payload
    Then the live session status should be "stopped"
    And a new "Machine Stopped" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Machine Stopped" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine operated by Anil kumar m experienced a stoppage on {time}."

  @mqtt @notification @stop
  Scenario: 26. stop_Tentative_reason sends Tentative Reason
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "stopped/stopped" payload
    And the live session status should be "stopped"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "stopped/stop_tentative_reason" payload
    Then the live session status should be "stopped"
    And a new "Tentative Reason" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Tentative Reason" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine stoppage was due to Band feed on {previous publish time}."

  # Waiting for a real capture:
  #  27. stop_Operator_changeover -> Operator Changeover: stopped/stop_operator_changeover (operator 714) sends
  #      nothing, not even with a new op_device_ses_id (probed 2026-10-26).
