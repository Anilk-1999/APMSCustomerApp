Feature: Bypass notifications

  Each scenario puts the machine in the state its row starts from, starting from waiting, which the backend accepts
  from every state (it refuses product setup -> running and running -> product setup). For each state it publishes the
  status's own payload, checks the live session shows it, and waits until no new notification arrives for 5 seconds.
  Then it notes the newest notification, publishes the row's payload and checks, one line each: the live session
  status; that the event's notification for Quick QA APMS Production Machine is in the notifications API within 60 seconds; that no second
  one arrives within 5 seconds; and its whole message. In a message, {time} is the minute of the publish, {previous
  publish time} the minute of the publish before it, and {duration} a duration such as 0h:0m:7s; every other word must
  match exactly. Each payload is the full payload the device sends: payloads/<status>/<event>.json.

  @mqtt @notification @bypass
  Scenario: 29. machine_bypass sends Machine Bypass
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "bypass/bypass" payload
    Then the live session status should be "bypass"
    And a new "Machine Bypass" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Machine Bypass" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine was switched to bypass mode on {time}."

  # APP DEFECT, seen 2026-10-26: the notification's event_name is "Machine Bypass " with a trailing space.
  @mqtt @notification @bypass @appdefect
  Scenario: 29. The Machine Bypass notification's event name has no trailing space
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "bypass/bypass" payload
    Then a new "Machine Bypass" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Machine Bypass" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification event name should be exactly "Machine Bypass"

  # Waiting for a real capture:
  #  30. machine_bypass_with_reason -> Bypass Reason Updated: bypass/bypass_with_reason (bypass_reason 87, Time Out).
  #      APP DEFECTS (probed 2026-10-26): it is sent twice, and the message reads "updated to Time Out by at"
  #      with no name. Its scenario comes with the flow.
