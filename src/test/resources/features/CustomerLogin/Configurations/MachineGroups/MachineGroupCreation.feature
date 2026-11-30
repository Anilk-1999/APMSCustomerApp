@regression @create @machinegroup
Feature: Create Machine Group via Configuration Module

  A Machine Group counts as created only when the app reports "Record created successfully", the list count rises
  by one, the row shows the group as Active with the number of machines picked, and View Machine Group shows the
  saved name and exactly the machines picked. A refused save counts as passed only when the app names the problem
  and the list count is unchanged.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machine Groups" feature

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Machine Groups list screen and verify the list
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Machine Groups" feature
    Then verify user navigates to "Machine Groups" list screen
    Then Machine Group list should be displayed
    And Machine Group header should show the number of groups
    And every rendered Machine Group row should show an id, a status and a machine count
    And Search button should be visible in Machine Group list
    And Add button should be visible in Machine Group list
    And Sort button should be visible in Machine Group list
    And Filter button should be visible in Machine Group list

  @navigation @p1 @sanity
  Scenario: Open Add New Machine Group popup and verify all fields
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    And Machine Group Name field should show the hint "Machine Group Name *"
    And Machine Group Name field should be empty
    And Add Machines section should be marked mandatory
    And Machine Group machine count should read 0
    And no machine should be listed in the Machine Group popup
    And Machine Group popup should offer no Description field and no Status control
    And Machine Group popup button should read "Submit"
    And Close "X" button should be visible in Machine Group popup
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @navigation @p1 @sanity
  Scenario: Open Select Machines sheet and verify its controls
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    And Select Machines search field should show the hint "Search machine name"
    And Select Machines should offer Select All
    And every machine tile should have an unticked check box
    And Select Machines Submit should be disabled
    When User dismisses Select Machines
    Then Select Machines sheet should be closed
    And Machine Group machine count should read 0
    And no machine should be listed in the Machine Group popup
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    And User should return to Machine Group list screen

  @regression @navigation @p2
  Scenario: Sort popup offers Id, Name and Status
    When User clicks the Sort button on the Machine Groups list
    Then Machine Group Sort popup should be displayed
    And Machine Group Sort popup should offer "Id"
    And Machine Group Sort popup should offer "Name"
    And Machine Group Sort popup should offer "Status"
    When User closes the Machine Group Sort popup with its X
    Then Machine Group Sort popup should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @navigation @p2
  Scenario: Filter popup offers Active and Inactive under Status
    When User clicks the Filter button on the Machine Groups list
    Then Machine Group Filter popup should be displayed
    And Machine Group Filter popup should offer "Active" under "Status"
    And Machine Group Filter popup should offer "Inactive" under "Status"
    And Machine Group Filter popup should offer exactly 2 chips
    When User closes the Machine Group Filter popup with its X
    Then Machine Group Filter popup should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @navigation @p3
  Scenario: The back arrow returns to Account Preferences
    When User goes back to Account Preferences from the Machine Groups list
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Machine Groups" feature
    Then verify user navigates to "Machine Groups" list screen
    And Machine Group list should be displayed

  @regression @navigation @p1 @sanity
  Scenario: Closing after typing a name asks for confirmation and discards the group
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    And User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User dismisses the Machine Group Confirmation Alert
    Then the Machine Group Confirmation Alert should be closed
    And Machine Group popup should still be displayed
    And Machine Group Name field should contain the entered name
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And Machine Group count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Machine Group Name
    And User waits for search results to load
    Then no Machine Group should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @navigation @p2
  Scenario: Closing after only adding a machine asks for confirmation
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    Then Machine Group machine count should read 1
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And Machine Group count should be unchanged
    And User should return to Machine Group list screen

  @regression @navigation @p2
  Scenario: Closing after adding and removing the same machine closes without confirmation
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    And User removes picked machine 1 from the Machine Group popup
    Then Machine Group machine count should read 0
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    And User should return to Machine Group list screen

  # ---------- Positive ----------

  @positive @p1 @e2e
  Scenario: Create Machine Group with one machine
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    Then Machine Group Name field should contain the entered name
    When User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    And Select Machines Submit should be disabled
    When User ticks machine 1 in Select Machines
    Then machine 1 should be ticked in Select Machines
    And Select Machines Submit should be enabled
    When User unticks machine 1 in Select Machines
    Then machine 1 should be unticked in Select Machines
    And Select Machines Submit should be disabled
    When User ticks machine 1 in Select Machines
    Then machine 1 should be ticked in Select Machines
    And Select Machines Submit should be enabled
    When User submits Select Machines
    Then Select Machines sheet should be closed
    And Machine Group machine count should read 1
    And the Machine Group popup should list exactly the picked machines
    And every listed machine should have a remove button
    When User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Record created successfully"
    And Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should show Status "Active"
    And Machine Group row should show 1 machine
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group ID in the popup should match the Machine Group row
    And Machine Group Name in the popup should equal the entered name
    And Machine Group machine count should read 1
    And the Machine Group popup should list exactly the picked machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p1
  Scenario: Create Machine Group with two machines
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    And User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    When User ticks machine 1 in Select Machines
    And User ticks machine 2 in Select Machines
    Then machine 1 should be ticked in Select Machines
    And machine 2 should be ticked in Select Machines
    And exactly 2 machines should be ticked in Select Machines
    When User submits Select Machines
    Then Select Machines sheet should be closed
    And Machine Group machine count should read 2
    And the Machine Group popup should list exactly the picked machines
    When User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Record created successfully"
    And Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should show Status "Active"
    And Machine Group row should show 2 machines
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group ID in the popup should match the Machine Group row
    And Machine Group Name in the popup should equal the entered name
    And Machine Group machine count should read 2
    And the Machine Group popup should list exactly the picked machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Create Machine Group with a machine found through the sheet search in any letter case
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    And User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    When User searches Select Machines for the name of the machine at position 3
    Then Select Machines should list only machines matching the search
    And the noted machine should be offered in Select Machines
    When User searches Select Machines for the noted machine's name in upper case
    Then Select Machines should list only machines matching the search
    And the noted machine should be offered in Select Machines
    When User ticks the noted machine in Select Machines
    Then the noted machine should be ticked in Select Machines
    When User submits Select Machines
    Then Select Machines sheet should be closed
    And Machine Group machine count should read 1
    And the Machine Group popup should list exactly the picked machines
    When User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Record created successfully"
    And Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should show Status "Active"
    And Machine Group row should show 1 machine
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group ID in the popup should match the Machine Group row
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the picked machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Create Machine Group after removing a machine and adding another
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    And User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User ticks machine 2 in Select Machines
    And User submits Select Machines
    Then Machine Group machine count should read 2
    When User removes picked machine 1 from the Machine Group popup
    Then Machine Group machine count should read 1
    And the Machine Group popup should list exactly the picked machines
    When User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    When User ticks machine 1 in Select Machines
    And User submits Select Machines
    Then Select Machines sheet should be closed
    And Machine Group machine count should read 2
    And the Machine Group popup should list exactly the picked machines
    When User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Record created successfully"
    And Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should show 2 machines
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group ID in the popup should match the Machine Group row
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the picked machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Create Machine Group with special characters in the name
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters Machine Group Name with special characters
    Then Machine Group Name field should contain the entered name
    When User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    Then Machine Group machine count should read 1
    When User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Record created successfully"
    And Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should show 1 machine
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group ID in the popup should match the Machine Group row
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the picked machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Create Machine Group with leading and trailing spaces in the name saves it trimmed
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters Machine Group Name with leading and trailing spaces
    And User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    Then Machine Group machine count should read 1
    When User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Record created successfully"
    And Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should show 1 machine
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group ID in the popup should match the Machine Group row
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the picked machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Create Machine Group with the name of an existing group
    Given another Machine Group exists with a known name
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters the name of the other Machine Group
    And User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    And User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Record created successfully"
    And Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And exactly 2 Machine Groups should be listed with the entered name, each with its own ID
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario Outline: Search Machine Groups by <term>
    When User has already created a Machine Group
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Machine Group search term "<term>"
    And User waits for search results to load
    Then Machine Group search results should be "the Machine Group listed"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

    Examples:
      | term                   |
      | the exact name         |
      | a partial name         |
      | the name in upper case |
      | the name in lower case |

  @regression @positive @p3
  Scenario: The header counts the search results
    When User has already created a Machine Group
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And the Machine Group header should count exactly the listed groups
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Sort Machine Groups by Name ascending
    When User clicks the Sort button on the Machine Groups list
    Then Machine Group Sort popup should be displayed
    When User chooses "Name" "Asc" in the Machine Group Sort popup
    And User applies the Machine Group Sort
    Then Machine Group Sort popup should be closed
    And Machine Groups should be ordered by name "asc"
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Sort Machine Groups by Name descending
    When User clicks the Sort button on the Machine Groups list
    Then Machine Group Sort popup should be displayed
    When User chooses "Name" "Desc" in the Machine Group Sort popup
    And User applies the Machine Group Sort
    Then Machine Group Sort popup should be closed
    And Machine Groups should be ordered by name "desc"
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Sort Machine Groups by Id ascending
    When User clicks the Sort button on the Machine Groups list
    Then Machine Group Sort popup should be displayed
    When User chooses "Id" "Asc" in the Machine Group Sort popup
    And User applies the Machine Group Sort
    Then Machine Group Sort popup should be closed
    And Machine Groups should be ordered by id "asc"
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Sort Machine Groups by Id descending
    When User clicks the Sort button on the Machine Groups list
    Then Machine Group Sort popup should be displayed
    When User chooses "Id" "Desc" in the Machine Group Sort popup
    And User applies the Machine Group Sort
    Then Machine Group Sort popup should be closed
    And Machine Groups should be ordered by id "desc"
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Sort by Status ascending and descending group the list oppositely
    When User clicks the Sort button on the Machine Groups list
    Then Machine Group Sort popup should be displayed
    When User chooses "Status" "Asc" in the Machine Group Sort popup
    And User applies the Machine Group Sort
    Then Machine Group Sort popup should be closed
    And Machine Groups should be grouped by Status
    And the first Machine Group row should have Status "Active"
    When User clicks the Sort button on the Machine Groups list
    Then Machine Group Sort popup should be displayed
    When User chooses "Status" "Desc" in the Machine Group Sort popup
    And User applies the Machine Group Sort
    Then Machine Group Sort popup should be closed
    And Machine Groups should be grouped by Status
    And the first Machine Group row should have Status "Inactive"
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Filtering by Active and by Inactive together accounts for every Machine Group
    When User notes the Machine Group count
    And User clicks the Filter button on the Machine Groups list
    Then Machine Group Filter popup should be displayed
    When User selects the "Active" Machine Group filter chip
    And User applies the Machine Group Filter
    Then Machine Group Filter popup should be closed
    And every rendered Machine Group should have Status "Active"
    And User notes the filtered Machine Group count as "active"
    When User clicks the Filter button on the Machine Groups list
    Then Machine Group Filter popup should be displayed
    When User selects the "Active" Machine Group filter chip
    And User applies the Machine Group Filter
    Then Machine Group Filter popup should be closed
    And Machine Group count should be unchanged
    When User clicks the Filter button on the Machine Groups list
    Then Machine Group Filter popup should be displayed
    When User selects the "Inactive" Machine Group filter chip
    And User applies the Machine Group Filter
    Then Machine Group Filter popup should be closed
    And every rendered Machine Group should have Status "Inactive"
    And User notes the filtered Machine Group count as "inactive"
    When User clicks the Filter button on the Machine Groups list
    Then Machine Group Filter popup should be displayed
    When User selects the "Inactive" Machine Group filter chip
    And User applies the Machine Group Filter
    Then Machine Group Filter popup should be closed
    And Machine Group count should be unchanged
    And the "active" and "inactive" Machine Group counts should add up to the noted count
    And User should return to Machine Group list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Submit an empty Add New Machine Group popup
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks Submit button in Machine Group popup
    Then Machine Group Name field should show "Machine Group Name *, This field is required"
    And Machine Group popup should still be displayed
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    And Machine Group count should be unchanged
    And User should return to Machine Group list screen

  @regression @negative @p1
  Scenario: Create Machine Group without a name
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    Then Machine Group machine count should read 1
    When User clicks Submit button in Machine Group popup
    Then Machine Group Name field should show "Machine Group Name *, This field is required"
    And Machine Group popup should still be displayed
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And Machine Group count should be unchanged
    And User should return to Machine Group list screen

  @regression @negative @p2
  Scenario: Create Machine Group with only spaces in the name
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters only spaces in Machine Group Name
    And User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    And User clicks Submit button in Machine Group popup
    Then Machine Group Name field should show "Machine Group Name *, This field is required"
    And Machine Group popup should still be displayed
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And Machine Group count should be unchanged
    And User should return to Machine Group list screen

  @regression @negative @p1
  Scenario: Create Machine Group without any machine
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    And User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Invalid"
    And the Machine Group banner should read "Please add machines."
    And Machine Group popup should still be displayed
    When User dismisses the Machine Group banner "Please add machines."
    Then the Machine Group banner "Please add machines." should be gone
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And Machine Group count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Machine Group Name
    And User waits for search results to load
    Then no Machine Group should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @negative @p2
  Scenario: Create Machine Group after removing its only machine
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    And User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    Then Machine Group machine count should read 1
    When User removes picked machine 1 from the Machine Group popup
    Then Machine Group machine count should read 0
    And no machine should be listed in the Machine Group popup
    When User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Please add machines."
    And Machine Group popup should still be displayed
    When User dismisses the Machine Group banner "Please add machines."
    Then the Machine Group banner "Please add machines." should be gone
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And Machine Group count should be unchanged
    And User should return to Machine Group list screen

  @regression @negative @p2
  Scenario: Searching Select Machines for a machine that does not exist lists nothing
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    When User searches Select Machines for a machine that does not exist
    Then Select Machines should show no results
    When User clears the Select Machines search with its clear button
    Then every machine tile should have an unticked check box
    When User dismisses Select Machines
    Then Select Machines sheet should be closed
    And Machine Group machine count should read 0
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    And User should return to Machine Group list screen

  @regression @negative @p3
  Scenario: Searching the list for a Machine Group that does not exist lists nothing
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Machine Group search term "a name that does not exist"
    And User waits for search results to load
    Then Machine Group search results should be "no Machine Groups listed"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid Submit clicks create only one Machine Group
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    And User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    And User clicks Submit button multiple times in Machine Group popup
    Then Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And exactly 1 Machine Groups should be listed with the entered name, each with its own ID
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @edge @p3
  Scenario: Rapid taps on the Add Machines button open one sheet
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks the Add Machines button twice quickly
    Then exactly one Select Machines sheet should be open
    When User dismisses Select Machines
    Then Select Machines sheet should be closed
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    And User should return to Machine Group list screen

  @edge @p3
  Scenario: Reopening the Add popup after closing it starts empty
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    And User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    And User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    And Machine Group Name field should be empty
    And Machine Group machine count should read 0
    And no machine should be listed in the Machine Group popup
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    And User should return to Machine Group list screen

  @regression @edge @p2
  Scenario: Dismissing Select Machines discards the ticked machines
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User ticks machine 2 in Select Machines
    And User dismisses Select Machines
    Then Select Machines sheet should be closed
    And Machine Group machine count should read 0
    And no machine should be listed in the Machine Group popup
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    And User should return to Machine Group list screen

  @regression @edge @p2
  Scenario: A machine ticked during a sheet search stays ticked once the search is cleared and is saved
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User enters valid Machine Group Name
    And User clicks the Add Machines button
    And User searches Select Machines for the name of the machine at position 2
    And User ticks the noted machine in Select Machines
    And User clears the Select Machines search with its clear button
    Then the noted machine should be ticked in Select Machines
    And exactly 1 machine should be ticked in Select Machines
    When User submits Select Machines
    Then Machine Group machine count should read 1
    And the Machine Group popup should list exactly the picked machines
    When User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Record created successfully"
    And Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should show 1 machine
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the picked machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @edge @p2
  Scenario: Select Machines does not offer a machine already added
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    Then Machine Group machine count should read 1
    When User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    When User searches Select Machines for the name of picked machine 1
    Then Select Machines should not offer picked machine 1
    When User dismisses Select Machines
    Then Machine Group machine count should read 1
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And User should return to Machine Group list screen

  @regression @edge @p2
  Scenario: Select All ticks every listed machine
    When User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    When User taps Select All in Select Machines
    Then every listed machine tile should be ticked
    And Select Machines Submit should be enabled
    When User dismisses Select Machines
    Then Select Machines sheet should be closed
    And Machine Group machine count should read 0
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    And User should return to Machine Group list screen

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario: Machine Group Name stops at 50 characters and the 50 are saved
    When User notes the Machine Group count
    And User clicks on "+ Add" button in Machine Group list screen
    Then "Add New Machine Group" popup should be displayed
    When User types a 60-character Machine Group Name
    Then Machine Group Name field should hold exactly 50 characters
    When User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    Then Machine Group machine count should read 1
    When User clicks Submit button in Machine Group popup
    Then the Machine Group banner should read "Record created successfully"
    And Machine Group should be created successfully
    And Machine Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the picked machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen
