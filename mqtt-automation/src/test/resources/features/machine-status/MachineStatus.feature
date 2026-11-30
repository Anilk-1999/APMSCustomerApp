Feature: Publish machine status over MQTT and verify via API

  Simulates the HMI device: publish a real machine-status JSON payload to the broker for each
  of the 7 known statuses, then confirm the backend's live session reflects that status.

  @mqtt @smoke
  Scenario: Publish waiting status and verify
    When the client publishes the "waiting" status payload
    Then the live session status should be "waiting"

  @mqtt @smoke
  Scenario: Publish running status and verify
    When the client publishes the "running" status payload
    Then the live session status should be "running"

  @mqtt @smoke
  Scenario: Publish stopped status and verify
    When the client publishes the "stopped" status payload
    Then the live session status should be "stopped"

  @mqtt @smoke
  Scenario: Publish logoff status and verify
    When the client publishes the "logoff" status payload
    Then the live session status should be "logoff"

  @mqtt @smoke
  Scenario: Publish maintenance status and verify
    When the client publishes the "maintenance" status payload
    Then the live session status should be "maintenance"

  @mqtt @smoke
  Scenario: Publish idle status and verify
    When the client publishes the "idle" status payload
    Then the live session status should be "idle"

  @mqtt @smoke
  Scenario: Publish product setup status and verify
    When the client publishes the "product setup" status payload
    Then the live session status should be "product setup"
