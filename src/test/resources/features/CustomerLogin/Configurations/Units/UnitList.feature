@units @list
Feature: Units list and View Unit

  Background:
    Given User clicks on profile icon
    And User clicks on "Configurations" section
    And User clicks on "Units" feature

  # ==================== Navigation ====================

  @navigation @smoke @sanity
  Scenario: Open the Units list
    Then the Units list should be displayed
    And the Units header should read "Units", a count and "List of available units"
    And the Units header count should equal the number of listed units
    And the Search button should be visible on the Units list
    And the Sort button should be visible on the Units list
    And the Units list should have no Add button

  @navigation @sanity
  Scenario: Every unit card shows its details
    Then every listed unit should show an id and a name
    And every listed unit should show "Client"
    And every listed unit should show "Alias Name"
    And every listed unit should show "Timezone"
    And every listed unit should show "Start of Week"
    And every listed unit should show "Unit Start"
    And every listed unit should show "Unit End"

  @navigation
  Scenario: The back arrow of the Units list returns to Account Preferences
    Then the Units list should be displayed
    When User goes back to Account Preferences from the Units list
    Then the Account Preferences screen should be displayed

  @navigation @sanity
  Scenario: A long press on a unit opens its Action Menus
    When User notes the first listed unit
    And User long presses the noted unit
    Then Action Menus should be displayed for the unit
    And Action Menus should offer "Cloud Health Parameter"
    And Action Menus should offer "Machine Sort"
    And Action Menus should offer "Notification"
    And Action Menus should offer "Process Email"
    And Action Menus should offer "Unit"
    When User closes the unit Action Menus
    Then the Units list should be displayed

  # ==================== Positive ====================

  @positive @sanity
  Scenario: View Unit shows the unit's details on its Unit Info page
    When User notes the first listed unit
    And User clicks on the noted unit
    Then View Unit should be displayed
    And View Unit should show the tab "Unit Info"
    And View Unit should show the tab "Contact Info"
    And View Unit should show the tab "Address"
    And View Unit should show the noted unit's id
    And View Unit should show the "Unit Info" page
    And the View Unit field "Unit Name" should show the noted unit's name
    And the View Unit field "Alias Name" should show the noted unit's "Alias Name"
    And the View Unit field "Email ID" should show a value
    And the View Unit field "Phone No" should show a value
    And View Unit should show the Next button
    And View Unit should show no Back button
    When User closes View Unit
    Then View Unit should be closed
    And the Units list should be displayed

  @positive
  Scenario: Next and Back move View Unit through Contact Info and Address
    When User notes the first listed unit
    And User clicks on the noted unit
    Then View Unit should show the "Unit Info" page
    When User taps Next in View Unit
    Then View Unit should show the "Contact Info" page
    And the View Unit field "Contact Name" should show a value
    And the View Unit field "Contact Email" should show a value
    And the View Unit field "Contact No" should show a value
    When User taps Next in View Unit
    Then View Unit should show the "Address" page
    And the View Unit field "Address Line 1" should show a value
    And the View Unit field "Pin Code" should show a value
    And the View Unit field "City" should show a value
    And the View Unit field "State" should show a value
    And the View Unit field "Country" should show a value
    And the View Unit field "Pin Code" should have the label "Pin Code *"
    And View Unit should show no Next button
    When User taps Back in View Unit
    Then View Unit should show the "Contact Info" page
    When User taps Back in View Unit
    Then View Unit should show the "Unit Info" page
    When User closes View Unit
    Then View Unit should be closed

  @positive @sanity
  Scenario: Search a unit by its full name
    When User notes the first listed unit
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the noted unit name in the search field
    And User waits for search results to load
    Then every listed unit name should contain the search term
    And the noted unit should be listed
    And the Units header count should equal the number of listed units
    When User clicks search close X button
    Then search field should be closed
    And the Units list should be displayed

  @positive
  Scenario Outline: Sort the units by <option> <direction>
    When User clicks the Sort button on the Units list
    Then the Unit Sort popup should be displayed
    And the Unit Sort popup should offer "Unit Id"
    And the Unit Sort popup should offer "Name"
    And the Unit Sort popup should offer "Alias Name"
    When User chooses "<option>" "<direction>" in the Unit Sort popup
    And User applies the Unit Sort
    Then the units should be ordered by <key> "<direction>"

    Examples:
      | option     | direction | key        |
      | Unit Id    | Asc       | id         |
      | Unit Id    | Desc      | id         |
      | Name       | Asc       | name       |
      | Name       | Desc      | name       |
      | Alias Name | Asc       | alias name |
      | Alias Name | Desc      | alias name |

  # ==================== Negative ====================

  @negative
  Scenario: Searching for a unit that does not exist lists nothing
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters "zzzz" in search field
    And User waits for search results to load
    Then no unit should be listed
    And the Units header should count 0
    And "No results found" should be shown in the Units list
    When User clicks search close X button
    Then search field should be closed

  @negative
  Scenario: View Unit offers no way to change the unit
    When User notes the first listed unit
    And User clicks on the noted unit
    Then View Unit should be displayed
    And the View Unit field "Unit Name" should be read-only
    And the View Unit field "Alias Name" should be read-only
    And the View Unit field "Email ID" should be read-only
    And the View Unit field "Phone No" should be read-only
    And View Unit should offer no Save or Submit button
    When User closes View Unit
    Then View Unit should be closed

  @negative
  Scenario: Closing the Sort popup without Apply asks first and keeps the order of the units
    When User notes the order of the listed units
    And User clicks the Sort button on the Units list
    And User chooses "Unit Id" "Desc" in the Unit Sort popup
    And User closes the Unit Sort popup
    Then the Confirmation Alert should be shown for the Unit Sort popup
    When User answers "Yes, Exit" on the Confirmation Alert of the Unit Sort popup
    Then the Unit Sort popup should be closed
    And the units should keep the noted order

  @negative
  Scenario: Closing the Sort popup with no choice made asks nothing
    When User clicks the Sort button on the Units list
    And User closes the Unit Sort popup
    Then the Unit Sort popup should close without a Confirmation Alert
    And the Units list should be displayed

  @negative @appdefect
  Scenario: The Address page of View Unit labels its own fields
    When User notes the first listed unit
    And User clicks on the noted unit
    And User taps Next in View Unit
    And User taps Next in View Unit
    Then View Unit should show the "Address" page
    And the View Unit field "Address Line 1" should not have the label "Contact Name *"
    And the View Unit field "Address Line 2" should not have the label "Contact Email *"

  # ==================== Edge ====================

  @edge
  Scenario: Search ignores letter case
    When User notes the first listed unit
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the noted unit name in capital letters in the search field
    And User waits for search results to load
    Then every listed unit name should contain the search term
    And the noted unit should be listed
    When User clicks search close X button
    Then search field should be closed

  @edge
  Scenario: Two quick taps on a unit open only one View Unit
    When User notes the first listed unit
    And User clicks the noted unit twice quickly
    Then only one View Unit popup should open
    When User closes View Unit
    Then View Unit should be closed

  # ==================== BVA ====================

  @bva
  Scenario: Searching by the first three letters of a unit name lists the units that contain them
    When User notes the first listed unit
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the first three letters of the noted unit name in the search field
    And User waits for search results to load
    Then every listed unit name should contain the search term
    And the noted unit should be listed
    When User clicks search close X button
    Then search field should be closed
