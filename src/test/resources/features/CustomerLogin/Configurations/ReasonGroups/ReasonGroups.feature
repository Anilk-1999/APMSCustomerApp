@regression @reasongroups
Feature: Reason Groups list and View via Configuration Module

  Reason Groups cannot be added or edited in the app: the module is a list with Search and Sort, and a View popup that
  opens when a row is tapped. Each row reads "#AGA0001 / Electrical / Used / Electrical / Description" (ID, name, status,
  description). The Filter button is on the list but filtering is not implemented yet, so it is not tested here.

  The scenarios work on the groups already in the unit: the group a scenario uses is the first one the list shows whose
  name is plain letters and digits, read from the list at run time.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Reason Groups" feature

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Reason Groups and verify the list
    Then Reason Groups list should be displayed
    And Reason Groups header should read "Reason Groups", a count and "All Reason Groups In The Unit"
    And the Reason Groups header count should not be below the number of rendered rows
    And every rendered Reason Group row should show an id and the status "Used" or "Unused"
    And Search button should be visible in Reason Groups list
    And Sort button should be visible in Reason Groups list

  @regression @navigation @p2
  Scenario: The back arrow returns to Account Preferences
    Then Reason Groups list should be displayed
    When User goes back to Account Preferences from the Reason Groups list
    Then verify that the "Account Preferences" screen is displayed

  # ---------- Positive ----------

  @positive @p1 @sanity
  Scenario: Open a Reason Group and verify its View popup
    When User notes the first listed Reason Group
    And User clicks on the noted Reason Group
    Then "View Reason Group" popup should be displayed
    And Reason Group ID in the popup should match the noted row
    And Reason Group name in the popup should match the noted row
    And Reason Group description in the popup should match the noted row
    And Reason Group name field should show the hint "Reason Group *"
    And Reason Group description field should show the hint "Description"
    And the View Reason Group popup should show "Created By"
    And the View Reason Group popup should show "Date & Time"
    And the View Reason Group popup should show a creation date and time
    When User closes the View Reason Group popup
    Then View Reason Group popup should be closed
    And Reason Groups list should be displayed

  @regression @positive @p1 @sanity
  Scenario: Search a Reason Group by its full name
    When User notes the first listed Reason Group
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the noted Reason Group name in the search field
    And User waits for search results to load
    Then every listed Reason Group name should contain the search term
    And the noted Reason Group should be listed
    And Reason Groups header should count the listed rows
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario Outline: Sort Reason Groups by <option> <direction>
    When User clicks the Sort button on the Reason Groups list
    Then Reason Group Sort popup should be displayed
    And Reason Group Sort popup should offer "Reason Group Id"
    And Reason Group Sort popup should offer "Name"
    When User chooses "<option>" "<direction>" in the Reason Group Sort popup
    And User applies the Reason Group Sort
    Then Reason Groups should be ordered by <key> "<direction>"

    Examples:
      | option          | direction | key  |
      | Name            | Asc       | name |
      | Reason Group Id | Desc      | id   |

  # ---------- Negative ----------

  @regression @negative @p2
  Scenario: Searching for a Reason Group that does not exist lists nothing
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters "zzzz" in search field
    And User waits for search results to load
    Then no Reason Group should be listed
    And Reason Groups header should count 0
    And "No results found" should be shown in the Reason Groups list
    When User clicks search close X button
    Then search field should be closed

  @regression @negative @p1
  Scenario: The View Reason Group popup offers no way to change the group
    When User notes the first listed Reason Group
    And User clicks on the noted Reason Group
    Then "View Reason Group" popup should be displayed
    And Reason Group name field should be read-only
    And Reason Group description field should be read-only
    And no Save or Submit button should be in the View Reason Group popup
    When User taps on the Reason Group name field
    Then keyboard should NOT be displayed for Reason Group
    And Reason Group name in the popup should match the noted row
    When User closes the View Reason Group popup
    Then View Reason Group popup should be closed

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid taps on a Reason Group open only one View popup
    When User notes the first listed Reason Group
    And User clicks the noted Reason Group multiple times quickly
    Then only one View Reason Group popup should open
    When User closes the View Reason Group popup
    Then View Reason Group popup should be closed

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario: Searching by the first three letters of a name lists only groups that contain them
    When User notes the first listed Reason Group
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the first three letters of the noted Reason Group name in the search field
    And User waits for search results to load
    Then every listed Reason Group name should contain the search term
    And the noted Reason Group should be listed
    When User clicks search close X button
    Then search field should be closed
