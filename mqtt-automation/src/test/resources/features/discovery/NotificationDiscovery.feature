Feature: Notification discovery

  Not a test. For each row of the notification table it puts the machine in the state the row starts from, publishes the
  row's payload and lists every notification that arrives, to learn each event's exact name and message.

  @discovery
  Scenario: Row 1 - Operator login
    Given the client publishes the "logoff/logoff" payload
    And the live session status should be "logoff"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "idle/idle" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 2 - Product setup start
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/setup_without_approval" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 3 - Setup approved
    Given the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/setup_with_approval" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 5 - Scrap updated (setup)
    Given the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/setup_with_scrap" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 6 - Raw material updated (setup)
    Given the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/setup_with_raw_material" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 7 - Operator changeover (setup)
    Given the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "product_setup/setup_operator_changeover" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 8 - First Piece Approval Approved + Product setup end
    Given the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_with_first_approval" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 9 - Conversion value updated
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_with_conversion_value" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 10 - Scrap updated (waiting)
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_scrap" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 11 - Raw material updated (waiting)
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_raw_material" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 12 - Product changeover (waiting)
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_product_changeover" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 13 - Operator changeover (waiting)
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_operator_changeover" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 14 - Job sheet changeover
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_jobsheet_changeover" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 16 - Machine start
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 17 - Scrap updated (running)
    Given the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running_scrap" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 18 - Raw material updated (running)
    Given the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running_raw_material" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 19 - Product changeover (running)
    Given the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running_product_changeover" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 20 - Operator changeover (running)
    Given the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running_operator_changeover" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 21 - Quality Approval Reminder
    Given the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "running/running_production_approval_reminder" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 25 - Machine stopped
    Given the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "stopped/stopped" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 26 - Tentative reason
    Given the client publishes the "stopped/stopped" payload
    And the live session status should be "stopped"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "stopped/stop_tentative_reason" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 27 - Operator changeover (stopped)
    Given the client publishes the "stopped/stopped" payload
    And the live session status should be "stopped"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "stopped/stop_operator_changeover" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 28 - Machine stop ack
    Given the client publishes the "stopped/stopped" payload
    And the live session status should be "stopped"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "waiting/waiting_actual_reason" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 29 - Machine bypass
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "bypass/bypass" payload
    Then the notifications that arrive within 15 seconds are listed

  @discovery
  Scenario: Row 31 - Operator logout
    Given the client publishes the "idle/idle" payload
    And the live session status should be "idle"
    And the client waits until no new notification arrives for 5 seconds
    When the client notes the newest notification
    And the client publishes the "logoff/logoff" payload
    Then the notifications that arrive within 15 seconds are listed
