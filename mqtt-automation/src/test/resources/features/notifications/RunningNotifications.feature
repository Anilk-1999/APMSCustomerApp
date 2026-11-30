Feature: Running notifications

  Each scenario puts the machine in the state its row starts from, starting from waiting, which the backend accepts
  from every state (it refuses product setup -> running and running -> product setup). For each state it publishes the
  status's own payload, checks the live session shows it, and waits until no new notification arrives for 5 seconds.
  Then it notes the newest notification, publishes the row's payload and checks, one line each: the live session
  status; that the event's notification for Quick QA APMS Production Machine is in the notifications API within 60 seconds; that no second
  one arrives within 5 seconds; and its whole message. In a message, {time} is the minute of the publish, {previous
  publish time} the minute of the publish before it, and {duration} a duration such as 0h:0m:7s; every other word must
  match exactly. Each payload is the full payload the device sends: payloads/<status>/<event>.json.

  @mqtt @notification @running
  Scenario: 16. running sends Machine Start
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running" payload
    Then the live session status should be "running"
    And a new "Machine Start" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Machine Start" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine was started by Anil kumar m on {time}."

  @mqtt @notification @running
  Scenario: 17. running_scrap sends Scrap Updated
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running_scrap" payload
    Then the live session status should be "running"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  @mqtt @notification @running
  Scenario: 18. running_raw_material sends Raw Material Updated
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running_raw_material" payload
    Then the live session status should be "running"
    And a new "Raw Material Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Raw Material Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, has updated new raw materials at {time}."

  # Stage names row 21 "Quality Approval Reminder" (it was "Production Approval Reminder"). Stage sent it at 12:02 on
  # 2026-11-03, and the Linux HMI's next payload carried pa_remainder 1: the running payload with only that value.
  @mqtt @notification @running
  Scenario: 21. running_production_approval_reminder sends Quality Approval Reminder
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running_production_approval_reminder" payload
    Then the live session status should be "running"
    And a new "Quality Approval Reminder" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Quality Approval Reminder" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine for 10*10 Products is reaching its limit and requires production approval immediately to avoid machine stoppage."

  # Waiting for a real capture:
  #  19. running_Prod_changeover -> Product Changeover: running/running_product_changeover (part 234) sends nothing,
  #      not even with its job sheet 1534 (probed 2026-10-26).
  #  20. running_Operator_changeover -> Operator Changeover: changing operator_id alone sends no notification.
  #  22-24. reserve / critical health alert, health return safe: the health ids and the values of each range are needed.
