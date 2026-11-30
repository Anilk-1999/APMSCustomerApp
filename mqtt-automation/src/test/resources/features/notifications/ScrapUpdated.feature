Feature: Scrap Updated notifications

  The Linux HMI sends scrap with the machine's status payload: scrap_device_uuid, a scrap list (scrapId, scrapQty,
  isManualScrap), and the control-plan event it was captured at: scrap_event_code with its scrap_gs_cp_event_id (the
  machine's control-plan events on stage). The backend answers with a "Scrap Updated" notification. Each scenario puts the machine in the status the Linux HMI is in at that event (the user's captures of
  2026-11-03: stopped with a tentative reason, waiting after the actual reason, idle after leaving production or
  setup, product setup after leaving production; waiting for the rest), each step published, checked on the live
  session and followed by a 5-second quiet wait. It then notes the newest notification and publishes
  payloads/<status>/scrap_<event>.json: that status's own payload with ONLY the event's scrap data added - a new
  scrap_device_uuid (a reused id is ignored), the scrap list and flags captured at that event, its code and its
  control-plan id. It checks, one line each: the live session is still in that status; the Scrap Updated
  notification for Quick QA APMS Production Machine is in the notifications API within 60 seconds; no second one
  arrives within 5 seconds; and its message with the publish time. On stage every scrap event gets the same message,
  "...scrap details were updated during Scrap at <time>." (the user, 2026-11-03: every scrap update is a plain
  "Scrap Updated"; dev named the event). The scrap is not checked in session details: their scrap_logs stay empty
  for these sessions.

  # scrap_event_code product_setup: Scrap captured before proceeding from the setup screen to the production screen.
  @mqtt @notification @scrap
  Scenario: Scrap captured at Product Setup sends a Scrap Updated notification
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/scrap_product_setup" payload
    Then the live session status should be "waiting"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  # scrap_event_code operator_change: Scrap captured during an operator change.
  @mqtt @notification @scrap
  Scenario: Scrap captured at Operator Change sends a Scrap Updated notification
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/scrap_operator_change" payload
    Then the live session status should be "waiting"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  # scrap_event_code product_change: Scrap captured during a product change.
  @mqtt @notification @scrap
  Scenario: Scrap captured at Product Change sends a Scrap Updated notification
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/scrap_product_change" payload
    Then the live session status should be "waiting"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  # scrap_event_code manual_button: Scrap captured manually by the user from the production screen.
  @mqtt @notification @scrap
  Scenario: Scrap captured at Manual Button sends a Scrap Updated notification
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/scrap_manual_button" payload
    Then the live session status should be "waiting"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  # scrap_event_code tentative_reason: Scrap captured after selecting a tentative reason - the HMI is stopped with the
  # reason set (capture 13:20).
  @mqtt @notification @scrap
  Scenario: Scrap captured at Tentative Reason sends a Scrap Updated notification
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "stopped/stop_tentative_reason" payload
    And the live session status should be "stopped"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "stopped/scrap_tentative_reason" payload
    Then the live session status should be "stopped"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  # scrap_event_code actual_reason: Scrap captured after selecting the actual stop reason - the HMI is back in waiting
  # with both reasons set, and flags the scrap as a stop reason scrap (capture 13:22).
  @mqtt @notification @scrap
  Scenario: Scrap captured at Actual Reason sends a Scrap Updated notification
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "stopped/stopped" payload
    And the live session status should be "stopped"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "waiting/waiting_actual_reason" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/scrap_actual_reason" payload
    Then the live session status should be "waiting"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  # scrap_event_code exit_from_production: Scrap captured when the user exits the production screen - the HMI is idle
  # (capture 13:24).
  @mqtt @notification @scrap
  Scenario: Scrap captured at Exit From Production sends a Scrap Updated notification
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "idle/idle" payload
    And the live session status should be "idle"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "idle/scrap_exit_from_production" payload
    Then the live session status should be "idle"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  # scrap_event_code exit_from_setup: Scrap captured when the user exits the setup screen - the HMI is idle with the
  # exit reason (exit_reason 44) and two scraps (capture 13:27).
  @mqtt @notification @scrap
  Scenario: Scrap captured at Exit From Setup sends a Scrap Updated notification
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "idle/idle" payload
    And the live session status should be "idle"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "idle/scrap_exit_from_setup" payload
    Then the live session status should be "idle"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."

  # scrap_event_code production_to_setup: Scrap captured during the transition from the production screen to the setup
  # screen - the HMI is in product setup (capture 13:25).
  @mqtt @notification @scrap
  Scenario: Scrap captured at Production To Setup sends a Scrap Updated notification
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/scrap_production_to_setup" payload
    Then the live session status should be "product setup"
    And a new "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 60 seconds
    And no second "Scrap Updated" notification for "Quick QA APMS Production Machine" should arrive within 5 seconds
    And the notification message should read "At Apms Stage Test, Quick QA APMS Production Machine, operated by Anil kumar m, scrap details were updated during Scrap at {time}."
