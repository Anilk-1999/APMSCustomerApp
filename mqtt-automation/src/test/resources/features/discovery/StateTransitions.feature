Feature: State transitions the backend accepts

  Not a test: learns which status changes the backend accepts from the base payloads, so that every notification
  scenario can start from "waiting" whatever state the previous scenario left. Each step publishes a base and fails
  when the live session does not show its status. Run with -Dcucumber.filter.tags=@transitions.

  @mqtt @discovery @transitions
  Scenario: product setup -> waiting
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "product_setup/product_setup" payload
    And the live session status should be "product setup"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds

  @mqtt @discovery @transitions
  Scenario: running -> waiting
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds

  @mqtt @discovery @transitions
  Scenario: stopped -> waiting
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "running/running" payload
    And the live session status should be "running"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "stopped/stopped" payload
    And the live session status should be "stopped"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds

  @mqtt @discovery @transitions
  Scenario: logoff -> waiting
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "logoff/logoff" payload
    And the live session status should be "logoff"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds

  @mqtt @discovery @transitions
  Scenario: idle -> waiting
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "logoff/logoff" payload
    And the live session status should be "logoff"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "idle/idle" payload
    And the live session status should be "idle"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds

  @mqtt @discovery @transitions
  Scenario: bypass -> waiting
    Given the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "bypass/bypass" payload
    And the live session status should be "bypass"
    And the client waits until no new notification arrives for 5 seconds
    And the client publishes the "waiting/waiting" payload
    And the live session status should be "waiting"
    And the client waits until no new notification arrives for 5 seconds
