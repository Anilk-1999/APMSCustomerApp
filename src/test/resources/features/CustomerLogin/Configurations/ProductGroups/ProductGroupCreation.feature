@regression @create @productgroup
Feature: Create Product Group via Configuration Module

  A Product Group counts as created only when the app reports "Record created successfully", the list count rises
  by one, the row shows the group as Active with the saved Code, and View Product Group shows the saved Name, Code
  and Description. A refused save counts as passed only when the app names the problem and the list count is
  unchanged.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Product Groups" feature

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Product Groups list screen and verify the list
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Product Groups" feature
    Then verify user navigates to "Product Groups" list screen
    Then Product Group list should be displayed
    And Product Group header should show the number of groups
    And every rendered Product Group row should show an id and a status
    And Search button should be visible in Product Group list
    And Add button should be visible in Product Group list
    And Sort button should be visible in Product Group list
    And Filter button should be visible in Product Group list

  @navigation @p1 @sanity
  Scenario: Open Add Product Group popup and verify all fields
    When User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    And Product Group Name field should show the hint "Product Group Name *"
    And Product Group Code field should show the hint "Product Group Code *"
    And Description field should show the hint "Description"
    And Product Group Name field should be empty
    And Product Group Code field should be empty
    And Description field should be empty
    And Product Group popup should offer no Status control
    And Product Group popup button should read "Submit"
    And Close "X" button should be visible in Product Group popup
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @navigation @p2
  Scenario: Sort popup offers Id, Name and Status
    When User clicks the Sort button on the Product Groups list
    Then Product Group Sort popup should be displayed
    And Product Group Sort popup should offer "Id"
    And Product Group Sort popup should offer "Name"
    And Product Group Sort popup should offer "Status"
    When User closes the Product Group Sort popup with its X
    Then Product Group Sort popup should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @navigation @p2
  Scenario: Filter popup offers Active and Inactive under Status
    When User clicks the Filter button on the Product Groups list
    Then Product Group Filter popup should be displayed
    And Product Group Filter popup should offer "Active" under "Status"
    And Product Group Filter popup should offer "Inactive" under "Status"
    And Product Group Filter popup should offer exactly 2 chips
    When User closes the Product Group Filter popup with its X
    Then Product Group Filter popup should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @navigation @p3
  Scenario: The back arrow returns to Account Preferences
    When User goes back to Account Preferences from the Product Groups list
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Product Groups" feature
    Then verify user navigates to "Product Groups" list screen
    And Product Group list should be displayed

  @regression @navigation @p1 @sanity
  Scenario: Closing after typing a name asks for confirmation and discards the group
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid Product Group Name
    And User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User dismisses the Product Group Confirmation Alert
    Then the Product Group Confirmation Alert should be closed
    And Product Group popup should still be displayed
    And Product Group Name field should contain the entered value
    When User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User clicks "Yes, Exit" on the Product Group Confirmation Alert
    Then Product Group popup should be closed
    And Product Group count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Product Group Name
    And User waits for search results to load
    Then no Product Group should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @navigation @p2
  Scenario Outline: Closing after typing only a <field> asks for confirmation
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid <field>
    And User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User clicks "Yes, Exit" on the Product Group Confirmation Alert
    Then Product Group popup should be closed
    And Product Group count should be unchanged
    And User should return to Product Group list screen

    Examples:
      | field              |
      | Product Group Code |
      | Description        |

  @regression @navigation @p2
  Scenario: Closing after typing a name and clearing it closes without confirmation
    When User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid Product Group Name
    And User clears Product Group Name
    Then Product Group Name field should be empty
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    And User should return to Product Group list screen

  # ---------- Positive ----------

  @positive @p1 @smoke @sanity @e2e
  Scenario: Create Product Group with every field
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid Product Group Name
    Then Product Group Name field should contain the entered value
    When User enters a valid Product Group Code
    Then Product Group Code field should contain the entered value
    When User enters a valid Description
    Then Description field should contain the entered value
    When User clicks Submit button in Product Group popup
    Then the Product Group banner should read "Record created successfully"
    And Product Group should be created successfully
    And Product Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    And Product Group row should show Status "Active"
    And Product Group row should show the saved Product Group Code
    And Product Group row should show the saved Description
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And Product Group ID in the popup should match the Product Group row
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p1
  Scenario: Create Product Group with the mandatory fields only
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid Product Group Name
    And User enters a valid Product Group Code
    Then Description field should be empty
    When User clicks Submit button in Product Group popup
    Then the Product Group banner should read "Record created successfully"
    And Product Group should be created successfully
    And Product Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    And Product Group row should show Status "Active"
    And Product Group row should show the saved Product Group Code
    And Product Group row should show the saved Description
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And Product Group ID in the popup should match the Product Group row
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Create Product Group with special characters in the Name and Code
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters Product Group Name with special characters
    Then Product Group Name field should contain the entered value
    When User enters Product Group Code with special characters
    Then Product Group Code field should contain the entered value
    When User clicks Submit button in Product Group popup
    Then the Product Group banner should read "Record created successfully"
    And Product Group should be created successfully
    And Product Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Create Product Group with leading and trailing spaces saves every field trimmed
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters Product Group Name with leading and trailing spaces
    And User enters Product Group Code with leading and trailing spaces
    And User enters Description with leading and trailing spaces
    And User clicks Submit button in Product Group popup
    Then the Product Group banner should read "Record created successfully"
    And Product Group should be created successfully
    And Product Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Create Product Group with the name of an existing group
    Given another Product Group exists with a known name and code
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters the name of the other Product Group
    And User enters a valid Product Group Code
    And User clicks Submit button in Product Group popup
    Then the Product Group banner should read "Record created successfully"
    And Product Group should be created successfully
    And Product Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And exactly 2 Product Groups should be listed with the entered name, each with its own ID
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Create Product Group with the code of an existing group
    Given another Product Group exists with a known name and code
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid Product Group Name
    And User enters the code of the other Product Group
    And User clicks Submit button in Product Group popup
    Then the Product Group banner should read "Record created successfully"
    And Product Group should be created successfully
    And Product Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario Outline: Search Product Groups by <term>
    When User has already created a Product Group
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Product Group search term "<term>"
    And User waits for search results to load
    Then Product Group search results should be "the Product Group listed"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

    Examples:
      | term                   |
      | the exact name         |
      | a partial name         |
      | the name in upper case |
      | the name in lower case |

  @regression @positive @p3
  Scenario: The header counts the search results
    When User has already created a Product Group
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And the Product Group header should count exactly the listed groups
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Sort Product Groups by Name ascending
    When User clicks the Sort button on the Product Groups list
    Then Product Group Sort popup should be displayed
    When User chooses "Name" "Asc" in the Product Group Sort popup
    And User applies the Product Group Sort
    Then Product Group Sort popup should be closed
    And Product Groups should be ordered by name "asc"
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Sort Product Groups by Name descending
    When User clicks the Sort button on the Product Groups list
    Then Product Group Sort popup should be displayed
    When User chooses "Name" "Desc" in the Product Group Sort popup
    And User applies the Product Group Sort
    Then Product Group Sort popup should be closed
    And Product Groups should be ordered by name "desc"
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Sort Product Groups by Id ascending
    When User clicks the Sort button on the Product Groups list
    Then Product Group Sort popup should be displayed
    When User chooses "Id" "Asc" in the Product Group Sort popup
    And User applies the Product Group Sort
    Then Product Group Sort popup should be closed
    And Product Groups should be ordered by id "asc"
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Sort Product Groups by Id descending
    When User clicks the Sort button on the Product Groups list
    Then Product Group Sort popup should be displayed
    When User chooses "Id" "Desc" in the Product Group Sort popup
    And User applies the Product Group Sort
    Then Product Group Sort popup should be closed
    And Product Groups should be ordered by id "desc"
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Filtering by Active and by Inactive together accounts for every Product Group
    When User notes the Product Group count
    And User clicks the Filter button on the Product Groups list
    Then Product Group Filter popup should be displayed
    When User selects the "Active" Product Group filter chip
    And User applies the Product Group Filter
    Then Product Group Filter popup should be closed
    And every listed Product Group should have Status "Active"
    And User notes the filtered Product Group count as "active"
    When User clicks the Filter button on the Product Groups list
    Then Product Group Filter popup should be displayed
    When User selects the "Active" Product Group filter chip
    And User applies the Product Group Filter
    Then Product Group Filter popup should be closed
    And Product Group count should be unchanged
    When User clicks the Filter button on the Product Groups list
    Then Product Group Filter popup should be displayed
    When User selects the "Inactive" Product Group filter chip
    And User applies the Product Group Filter
    Then Product Group Filter popup should be closed
    And every listed Product Group should have Status "Inactive"
    And User notes the filtered Product Group count as "inactive"
    When User clicks the Filter button on the Product Groups list
    Then Product Group Filter popup should be displayed
    When User selects the "Inactive" Product Group filter chip
    And User applies the Product Group Filter
    Then Product Group Filter popup should be closed
    And Product Group count should be unchanged
    And the "active" and "inactive" Product Group counts should add up to the noted count
    And User should return to Product Group list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Submit an empty Add Product Group popup
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User clicks Submit button in Product Group popup
    Then Product Group Name field should show "Product Group Name *, This field is required"
    And Product Group Code field should show "Product Group Code *, This field is required"
    And Description field should show "Description"
    And Product Group popup should still be displayed
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    And Product Group count should be unchanged
    And User should return to Product Group list screen

  @regression @negative @p1
  Scenario: Create Product Group without a Name
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid Product Group Code
    And User enters a valid Description
    And User clicks Submit button in Product Group popup
    Then Product Group Name field should show "Product Group Name *, This field is required"
    And Product Group Code field should show "Product Group Code *"
    And Product Group popup should still be displayed
    When User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User clicks "Yes, Exit" on the Product Group Confirmation Alert
    Then Product Group popup should be closed
    And Product Group count should be unchanged
    And User should return to Product Group list screen

  @regression @negative @p1
  Scenario: Create Product Group without a Code
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid Product Group Name
    And User enters a valid Description
    And User clicks Submit button in Product Group popup
    Then Product Group Code field should show "Product Group Code *, This field is required"
    And Product Group Name field should show "Product Group Name *"
    And Product Group popup should still be displayed
    When User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User clicks "Yes, Exit" on the Product Group Confirmation Alert
    Then Product Group popup should be closed
    And Product Group count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Product Group Name
    And User waits for search results to load
    Then no Product Group should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @negative @p2
  Scenario: Create Product Group with only spaces in the Name and Code
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters only spaces in Product Group Name
    And User enters only spaces in Product Group Code
    And User clicks Submit button in Product Group popup
    Then Product Group Name field should show "Product Group Name *, This field is required"
    And Product Group Code field should show "Product Group Code *, This field is required"
    And Product Group popup should still be displayed
    When User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User clicks "Yes, Exit" on the Product Group Confirmation Alert
    Then Product Group popup should be closed
    And Product Group count should be unchanged
    And User should return to Product Group list screen

  @regression @negative @p3
  Scenario: Searching the list for a Product Group that does not exist lists nothing
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Product Group search term "a name that does not exist"
    And User waits for search results to load
    Then Product Group search results should be "no Product Groups listed"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid Submit clicks create only one Product Group
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid Product Group Name
    And User enters a valid Product Group Code
    And User clicks Submit button multiple times in Product Group popup
    Then Product Group should be created successfully
    And Product Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And exactly 1 Product Groups should be listed with the entered name, each with its own ID
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @edge @p3
  Scenario: Rapid Add clicks open only one Add popup
    When User clicks on "+ Add" button multiple times quickly in Product Group list screen
    Then exactly one Add Product Group popup should be open
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    And User should return to Product Group list screen

  @edge @p3
  Scenario: Reopening the Add popup after closing it starts empty
    When User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User enters a valid Product Group Name
    And User enters a valid Product Group Code
    And User enters a valid Description
    And User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User clicks "Yes, Exit" on the Product Group Confirmation Alert
    Then Product Group popup should be closed
    When User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    And Product Group Name field should be empty
    And Product Group Code field should be empty
    And Description field should be empty
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    And User should return to Product Group list screen

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario: Name and Code stop at 50 characters, Description at 250, and all of them are saved
    When User notes the Product Group count
    And User clicks on "+ Add" button in Product Group list screen
    Then "Add Product Group" popup should be displayed
    When User types a 60-character Product Group Name
    Then Product Group Name field should hold exactly 50 characters
    When User types a 60-character Product Group Code
    Then Product Group Code field should hold exactly 50 characters
    When User types a 300-character Description
    Then Description field should hold exactly 250 characters
    When User clicks Submit button in Product Group popup
    Then the Product Group banner should read "Record created successfully"
    And Product Group should be created successfully
    And Product Group count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen
