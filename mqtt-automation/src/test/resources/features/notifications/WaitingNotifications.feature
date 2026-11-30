Feature: Waiting notifications

  Each scenario puts the machine in the state its row starts from, starting from waiting, which the backend accepts
  from every state (it refuses product setup -> running and running -> product setup). For each state it publishes the
  status's own payload, checks the live session shows it, and waits until no new notification arrives for 5 seconds.
  Then it notes the newest notification, publishes the row's payload and checks, one line each: the live session
  status; that the event's notification for Quick QA APMS Production Machine is in the notifications API within 60 seconds; that no second
  one arrives within 5 seconds; and its whole message. In a message, {time} is the minute of the publish, {previous
  publish time} the minute of the publish before it, and {duration} a duration such as 0h:0m:7s; every other word must
  match exactly. Each payload is the full payload the device sends: payloads/<status>/<event>.json.

  @mqtt @notification @waiting
  Scenario: 8. waiting_with_first_approval sends First Piece Approval Approved and Product Setup End
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_with_first_approval" payload
    Then the live session status should be "waiting"
    And a new "Product Setup End" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Product Setup End" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine operated by Anil kumar m has completed Half Setup for 10*10 Products at {time}. The product setup duration is {duration}."
    And a new "First Piece Approval Approved" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "First Piece Approval Approved" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine for 10*10 Products was approved by Anil Kumar on {time}."

  @mqtt @notification @waiting
  Scenario: 10. waiting_scrap sends Scrap Updated
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_scrap" payload
    Then the live session status should be "waiting"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  @mqtt @notification @waiting
  Scenario: 11. waiting_raw_material sends Raw Material Updated
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_raw_material" payload
    Then the live session status should be "waiting"
    And a new "Raw Material Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Raw Material Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, has updated new raw materials at {time}."

  # The Linux HMI's capture pair of 2026-11-03: operator 9 (Anil kumar m) hands over to operator 4 (Arun) - a new
  # operator_id, team_id, team member with a fresh login session, attendance ids and op_device_ses_id.
  @mqtt @notification @waiting
  Scenario: 13. waiting_operator_changeover sends Operator Changeover
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_operator_changeover" payload
    Then the live session status should be "waiting"
    And a new "Operator Changeover" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Operator Changeover" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine is waiting and Arun took over operational duties from Anil kumar m on {date at time}."

  # Stage names row 15 "In-Process Quality Check Approved" (it was "Quality Approved"). Stage sent it for every waiting
  # payload with is_new_pa 1 on 2026-11-03: the plain waiting payload with only is_new_pa 1 and a new approval uid.
  @mqtt @notification @waiting
  Scenario: 15. waiting_qa_approval sends In-Process Quality Check Approved
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_qa_approval" payload
    Then the live session status should be "waiting"
    And a new "In-Process Quality Check Approved" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "In-Process Quality Check Approved" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine for 10*10 Products was approved by Anil Kumar on {time}."

  @mqtt @notification @waiting
  Scenario: 28. waiting_actual_reason sends Machine Stop Ack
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
    And the client publishes the "waiting/waiting_actual_reason" payload
    Then the live session status should be "waiting"
    And a new "Machine Stop Ack" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Machine Stop Ack" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine operated by Anil kumar m experienced a stoppage due to Auto Stop on {time}. The stoppage lasted for {duration}."

  # Waiting for a real capture:
  #   9. waiting_with_conrval -> Conversion Value Updated: waiting/waiting_with_conversion_value. It comes only with the
  #      first approval (product setup -> waiting with approval and ps_conv_value), and its time is 5 h 30 min
  #      ahead (APP DEFECT, probed 2026-10-26). Its scenario comes with the flow.
  #  12. waiting_Prod_changeover -> Product Changeover: waiting/waiting_product_changeover (part 234) sends nothing,
  #      not even with its job sheet 1534 or pa_changeover 1 (probed 2026-10-26).
  #  14. waiting_Jobsheet_changeover -> Job Sheet Changeover: changing production.js_req_id alone sends no notification.
