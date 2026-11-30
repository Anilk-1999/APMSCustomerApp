Feature: Publish machine statuses in the order a real session goes through them

  Each step publishes the real captured payload of one status, then confirms the backend's live session moved to it.

  @mqtt @order @approval
  Scenario: Status order 1 with product setup WITHOUT approval — logoff, idle, setup(no approval), waiting, running, stopped, waiting, idle, maintenance, idle, logoff
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "product setup" status payload without approval
    Then the live session status should be "product setup"
    And the live session approval flag should be "false"
    And the session-details for "product setup" field "approver_name" should be null
    And the session-details for "product setup" field "mc_out_timer" should be "1m 0s"
    And the session-details for "product setup" field "interupt_reason" should be "Half Setup"
    And the session-details for "product setup" field "mc_out_name" should be "Machine Output"
    And the session-details for "product setup" field "js_req_gid" should be "JS26A0061"
    And the session-details for "product setup" field "ps_exit_reason" should be null
    And the session-details for "product setup" field "product_name" should be "10*10 Products"
    And the session-details for "product setup" field "operator_name" should be "Anil kumar m"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "running" status payload
    Then the live session status should be "running"
    When the client publishes the "stopped" status payload
    Then the live session status should be "stopped"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "maintenance" status payload
    Then the live session status should be "maintenance"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"

  @mqtt @order @approval
  Scenario: Status order 1 with product setup WITH approval — logoff, idle, setup(with approval), waiting, running, stopped, waiting, idle, maintenance, idle, logoff
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "product setup" status payload with approval
    Then the live session status should be "product setup"
    And the live session approval flag should be "true"
    And the session-details for "product setup" field "approver_name" should be "Anil Kumar"
    And the session-details for "product setup" field "mc_out_timer" should be "1m 0s"
    And the session-details for "product setup" field "interupt_reason" should be "Half Setup"
    And the session-details for "product setup" field "mc_out_name" should be "Machine Output"
    And the session-details for "product setup" field "js_req_gid" should be "JS26A0061"
    And the session-details for "product setup" field "ps_exit_reason" should be null
    And the session-details for "product setup" field "product_name" should be "10*10 Products"
    And the session-details for "product setup" field "operator_name" should be "Anil kumar m"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "running" status payload
    Then the live session status should be "running"
    When the client publishes the "stopped" status payload
    Then the live session status should be "stopped"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "maintenance" status payload
    Then the live session status should be "maintenance"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"

  @mqtt @order @approval
  Scenario: Status order 2 with waiting WITH approval — logoff, idle, waiting(with approval), running, stopped, product setup, idle
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "waiting" status payload with approval
    Then the live session status should be "waiting"
    And the live session approval flag should be "true"
    And the session-details for "waiting" field "approver_name" should be "Anil Kumar"
    And the session-details for "waiting" field "approver_type" should be "2"
    And the session-details for "waiting" field "operator_name" should be "Anil kumar m"
    And the session-details for "waiting" field "js_req_gid" should be "JS26A0061"
    When the client publishes the "running" status payload
    Then the live session status should be "running"
    When the client publishes the "stopped" status payload
    Then the live session status should be "stopped"
    When the client publishes the "product setup" status payload
    Then the live session status should be "product setup"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"

  @mqtt @order
  Scenario: Status order 1 — logoff, idle, setup, waiting, running, stopped, waiting, idle, maintenance, idle, logoff
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "product setup" status payload
    Then the live session status should be "product setup"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "running" status payload
    Then the live session status should be "running"
    When the client publishes the "stopped" status payload
    Then the live session status should be "stopped"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "maintenance" status payload
    Then the live session status should be "maintenance"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"

  @mqtt @order
  Scenario: Status order 2 — starting from logoff: idle, waiting, running, stopped, product setup, idle
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "running" status payload
    Then the live session status should be "running"
    When the client publishes the "stopped" status payload
    Then the live session status should be "stopped"
    When the client publishes the "product setup" status payload
    Then the live session status should be "product setup"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"

  @mqtt @order
  Scenario: Status order 3 — starting from idle: waiting, product setup, waiting, running, stopped, waiting, idle, logoff
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "product setup" status payload
    Then the live session status should be "product setup"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "running" status payload
    Then the live session status should be "running"
    When the client publishes the "stopped" status payload
    Then the live session status should be "stopped"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"

  @mqtt @order
  Scenario: Status order 4 — starting from logoff: idle, waiting, stopped, waiting, running, stopped, waiting, idle, logoff
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "stopped" status payload
    Then the live session status should be "stopped"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "running" status payload
    Then the live session status should be "running"
    When the client publishes the "stopped" status payload
    Then the live session status should be "stopped"
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"
