@regression @list
Feature: Search, Sort and Filter the Holidays list

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Holidays" feature
    And User has already created a Holiday

  # ---------- Sort ----------

  @regression @sort @positive @p2
  Scenario: Sort popup offers Holiday Id, Name, Date, Is National and Status
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Holidays" feature
    Then verify user navigates to "Holidays" list screen
    When User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    And Holiday Sort popup should offer "Holiday Id"
    And Holiday Sort popup should offer "Name"
    And Holiday Sort popup should offer "Date"
    And Holiday Sort popup should offer "Is National"
    And Holiday Sort popup should offer "Status"
    When User clicks Close "X" button in Holiday popup
    Then Holiday Sort popup should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @sort @appdefect @p2
  Scenario: Sort Holidays by Name ascending
    When User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Name" "Asc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be ordered by name "asc"
    And User should return to Holidays list screen

  @regression @sort @positive @p2
  Scenario: Sort Holidays by Name descending
    When User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Name" "Desc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be ordered by name "desc"
    And User should return to Holidays list screen

  @regression @sort @positive @p2
  Scenario: Sort Holidays by Date ascending
    When User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Date" "Asc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be ordered by date "asc"
    And User should return to Holidays list screen

  @regression @sort @positive @p2
  Scenario: Sort Holidays by Date descending
    When User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Date" "Desc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be ordered by date "desc"
    And User should return to Holidays list screen

  @regression @sort @positive @p2
  Scenario: Sort Holidays by Holiday Id ascending
    When User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Holiday Id" "Asc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be ordered by id "asc"
    And User should return to Holidays list screen

  @regression @sort @positive @p2
  Scenario: Sort Holidays by Holiday Id descending
    When User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Holiday Id" "Desc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be ordered by id "desc"
    And User should return to Holidays list screen

  @regression @sort @positive @p2
  Scenario: Sort by Is National ascending and descending group the list oppositely
    When User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Is National" "Asc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be grouped by Holiday Type
    When User notes the first Holiday row
    And User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Is National" "Desc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be grouped by Holiday Type
    And the first Holiday row should have a different Holiday Type from the noted one
    And User should return to Holidays list screen

  @regression @sort @positive @p2
  Scenario: Sort by Status ascending and descending group the list oppositely
    When User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Status" "Asc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be grouped by Status
    When User notes the first Holiday row
    And User clicks the Sort button on the Holidays list
    Then Holiday Sort popup should be displayed
    When User chooses "Status" "Desc" in the Holiday Sort popup
    And User applies the Holiday Sort
    Then Holiday Sort popup should be closed
    And Holidays should be grouped by Status
    And the first Holiday row should have a different Status from the noted one
    And User should return to Holidays list screen

  # ---------- Filter ----------

  @regression @filter @positive @p2
  Scenario: Filter popup offers Holiday Type and Status chips
    When User clicks the Filter button on the Holidays list
    Then Holiday Filter popup should be displayed
    And Holiday Filter popup should offer "State" under "Holiday Type"
    And Holiday Filter popup should offer "National" under "Holiday Type"
    And Holiday Filter popup should offer "Active" under "Status"
    And Holiday Filter popup should offer "Inactive" under "Status"
    When User clicks Close "X" button in Holiday popup
    Then Holiday Filter popup should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @filter @positive @p2
  Scenario: Filtering by National and by State together accounts for every Holiday
    When User notes the Holidays count
    And User clicks the Filter button on the Holidays list
    Then Holiday Filter popup should be displayed
    When User selects the "National" filter chip
    And User applies the Holiday Filter
    Then Holiday Filter popup should be closed
    And every rendered Holiday should have Holiday Type "National"
    And User notes the filtered Holidays count as "national"
    When User clicks the Filter button on the Holidays list
    Then Holiday Filter popup should be displayed
    When User selects the "National" filter chip
    And User applies the Holiday Filter
    Then Holiday Filter popup should be closed
    And Holidays count should be unchanged
    When User clicks the Filter button on the Holidays list
    Then Holiday Filter popup should be displayed
    When User selects the "State" filter chip
    And User applies the Holiday Filter
    Then Holiday Filter popup should be closed
    And every rendered Holiday should have Holiday Type "State"
    And User notes the filtered Holidays count as "state"
    When User clicks the Filter button on the Holidays list
    Then Holiday Filter popup should be displayed
    When User selects the "State" filter chip
    And User applies the Holiday Filter
    Then Holiday Filter popup should be closed
    And Holidays count should be unchanged
    And the "national" and "state" counts should add up to the noted Holidays count
    And User should return to Holidays list screen

  @regression @filter @positive @p2
  Scenario: Filtering by Active and by Inactive together accounts for every Holiday
    When User notes the Holidays count
    And User clicks the Filter button on the Holidays list
    Then Holiday Filter popup should be displayed
    When User selects the "Active" filter chip
    And User applies the Holiday Filter
    Then Holiday Filter popup should be closed
    And every rendered Holiday should have Status "Active"
    And User notes the filtered Holidays count as "active"
    When User clicks the Filter button on the Holidays list
    Then Holiday Filter popup should be displayed
    When User selects the "Active" filter chip
    And User applies the Holiday Filter
    Then Holiday Filter popup should be closed
    And Holidays count should be unchanged
    When User clicks the Filter button on the Holidays list
    Then Holiday Filter popup should be displayed
    When User selects the "Inactive" filter chip
    And User applies the Holiday Filter
    Then Holiday Filter popup should be closed
    And every rendered Holiday should have Status "Inactive"
    And User notes the filtered Holidays count as "inactive"
    When User clicks the Filter button on the Holidays list
    Then Holiday Filter popup should be displayed
    When User selects the "Inactive" filter chip
    And User applies the Holiday Filter
    Then Holiday Filter popup should be closed
    And Holidays count should be unchanged
    And the "active" and "inactive" counts should add up to the noted Holidays count
    And User should return to Holidays list screen

  # ---------- Search ----------

  @regression @search @navigation @p3
  Scenario Outline: Search Holidays by <term>
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Holiday search term "<term>"
    And User waits for search results to load
    Then Holiday search results should be "<result>"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

    Examples:
      | term                       | result                   |
      | the exact name             | the Holiday listed       |
      | a partial name             | the Holiday listed       |
      | the name in upper case     | the Holiday listed       |
      | a name that does not exist | no Holidays listed       |
