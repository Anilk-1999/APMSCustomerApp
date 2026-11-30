Feature: Product setup notifications

  Each scenario puts the machine in the state its row starts from, starting from waiting, which the backend accepts
  from every state (it refuses product setup -> running and running -> product setup). For each state it publishes the
  status's own payload, checks the live session shows it, and waits until no new notification arrives for 5 seconds.
  Then it notes the newest notification, publishes the row's payload and checks, one line each: the live session
  status; that the event's notification for Quick QA APMS Production Machine is in the notifications API within 60 seconds; that no second
  one arrives within 5 seconds; and its whole message. In a message, {time} is the minute of the publish, {previous
  publish time} the minute of the publish before it, and {duration} a duration such as 0h:0m:7s; every other word must
  match exactly. Each payload is the full payload the device sends: payloads/<status>/<event>.json.

  @mqtt @notification @setup
  Scenario: 2. setup_without_approval sends Product Setup Start
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/setup_without_approval" payload
    Then the live session status should be "product setup"
    And a new "Product Setup Start" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Product Setup Start" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, the Quick QA APMS Production Machine operated by Anil kumar m has started Half Setup for 10*10 Products at {time}."

  @mqtt @notification @setup
  Scenario: 3. setup_with_approval sends Setup Verification Approved
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/setup_with_approval" payload
    Then the live session status should be "product setup"
    And a new "Setup Verification Approved" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Setup Verification Approved" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine for 10*10 Products, operated by Anil kumar m, setup was approved by Anil Kumar on {time}."

  @mqtt @notification @setup
  Scenario: 5. setup_with_scrap sends Scrap Updated
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/setup_with_scrap" payload
    Then the live session status should be "product setup"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  @mqtt @notification @setup
  Scenario: 6. setup_with_raw_material sends Raw Material Updated
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/setup_with_raw_material" payload
    Then the live session status should be "product setup"
    And a new "Raw Material Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Raw Material Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, has updated new raw materials at {time}."

  # Waiting for a real capture:
  #   4. setup_aprl_imgupld -> Setup Image Updated: which payload value reports the uploaded image is not known.
  #   7. setup_Operator_changeover -> Operator Changeover: product_setup/setup_operator_changeover (operator 714) sends
  #      nothing, not even with a new op_device_ses_id (probed 2026-10-26).
