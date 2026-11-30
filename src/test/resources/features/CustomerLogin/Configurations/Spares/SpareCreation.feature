# Notes for this feature (app facts, defects, history): docs/feature-notes/SpareCreation.md
@regression @create @spare
Feature: Create Spare via Configuration Module

  A Spare counts as created only when the app reports "Record created successfully", the list count rises by one,
  the row shows the spare as Active with the saved Spare Code, UOM and Stock, and View Spare shows the saved Name,
  Code, UOM, Current Stock and Description. A refused save counts as passed only when the app names the problem and
  the list count is unchanged.

  The app saves the Spare Code in lower case ("SPR123456" is listed as "spr123456") and shows a stock as a decimal
  number ("10" is listed as "10.0"); the saved values are compared in that form. Current Stock opens the number
  keypad, so only what that keypad can type is entered into it: digits, the decimal point and the minus key.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Spares" feature

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Spares list screen and verify the list
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Maintenance" section is displayed
    When User clicks on "Spares" feature
    Then verify user navigates to "Spares" list screen
    Then Spares list should be displayed
    And Spares header should read "Spares", a count and "All spares information in the unit"
    And the Spares header count should not be below the number of rendered rows
    And every rendered Spare row should show an id and the status "Active"
    And every rendered Spare row should show a Spare Code
    And every rendered Spare row should show a UOM
    And every rendered Spare row should show a decimal Stock
    And Search button should be visible in Spares list
    And Add button should be visible in Spares list
    And Sort button should be visible in Spares list
    And Filter button should be visible in Spares list

  @navigation @p1 @sanity
  Scenario: Open Add New Spare popup and verify all fields
    When User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    And Spare Name field should show the hint "Spare Name *"
    And Spare Code field should show the hint "Spare Code *"
    And UOM field should show the hint "UOM *"
    And Current Stock field should show the hint "Current Stock *"
    And Description field should show the hint "Description"
    And Spare Name field should be empty
    And Spare Code field should be empty
    And UOM field should be empty
    And Current Stock field should be empty
    And Description field should be empty
    And Spare popup should offer no Status control
    And Spare popup should offer the Add Image tile
    And Spare popup button should read "Submit"
    And Close "X" button should be visible in Spare popup
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @devicekeyboard @navigation @p2
  Scenario: Current Stock opens the number keypad
    When User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User taps the Current Stock field
    Then a keyboard should be open
    And the keyboard should offer digit keys
    And the keyboard should offer no letter keys
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    And User should return to Spares list screen

  @regression @navigation @p2
  Scenario: The UOM dropdown offers the units and closing it without a choice leaves UOM empty
    When User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User opens the UOM dropdown
    Then the UOM dropdown should offer "Kilo grams"
    And the UOM dropdown should offer "Meters"
    And the UOM dropdown should offer "Centimeter"
    When User closes the UOM dropdown without choosing
    Then UOM should still be unselected
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    And User should return to Spares list screen

  @regression @navigation @p2
  Scenario: Sort popup offers Spare Id, Name, UOM and Status
    When User clicks the Sort button on the Spares list
    Then Spare Sort popup should be displayed
    And Spare Sort popup should offer "Spare Id"
    And Spare Sort popup should offer "Name"
    And Spare Sort popup should offer "UOM"
    And Spare Sort popup should offer "Status"
    When User closes the Spare Sort popup with its X
    Then Spare Sort popup should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @navigation @p2
  Scenario: Filter popup offers only Active under Status and the units in use under UOM Id
    When User has already created a Spare
    And User clicks the Filter button on the Spares list
    Then Spare Filter popup should be displayed
    And Spare Filter popup should offer only "Active" under "Status"
    And Spare Filter popup should offer the saved UOM under "UOM Id"
    When User closes the Spare Filter popup with its X
    Then Spare Filter popup should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @navigation @p3
  Scenario: The back arrow returns to Account Preferences
    When User goes back to Account Preferences from the Spares list
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Spares" feature
    Then verify user navigates to "Spares" list screen
    And Spares list should be displayed

  @regression @navigation @p1 @sanity
  Scenario: Closing after typing a name asks for confirmation and discards the spare
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User dismisses the Spare Confirmation Alert
    Then the Spare Confirmation Alert should be closed
    And Spare popup should still be displayed
    And Spare Name field should contain the entered value
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Spare Name
    And User waits for search results to load
    Then no Spare should be listed
    And Spares header should count 0
    And "No results found" should be shown in the Spares list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @navigation @p2
  Scenario Outline: Closing after entering only a <field> asks for confirmation
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid <field>
    And User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    And User should return to Spares list screen

    Examples:
      | field         |
      | Spare Code    |
      | Current Stock |
      | Description   |

  @regression @navigation @p2
  Scenario: Closing after choosing only a UOM asks for confirmation
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User selects UOM "Kilo grams"
    Then UOM field should contain the entered value
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    And User should return to Spares list screen

  @regression @navigation @p2
  Scenario: Closing after typing a name and clearing it closes without confirmation
    When User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User clears Spare Name
    Then Spare Name field should be empty
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    And User should return to Spares list screen

  # ---------- Positive ----------

  @positive @p1 @smoke @sanity @e2e
  Scenario: Create Spare with every field
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    Then Spare Name field should contain the entered value
    When User enters a valid Spare Code
    Then Spare Code field should contain the entered value
    When User selects UOM "Kilo grams"
    Then UOM field should contain the entered value
    When User enters a valid Current Stock
    Then Current Stock field should contain the entered value
    When User enters a valid Description
    Then Description field should contain the entered value
    When User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show Status "Active"
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    And Spare row should show no Stock Remark
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare ID in the popup should match the Spare row
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @positive @p1
  Scenario: Create Spare with the mandatory fields only
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User selects UOM "Meters"
    And User enters a valid Current Stock
    Then Description field should be empty
    When User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show Status "Active"
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare ID in the popup should match the Spare row
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @positive @p2
  Scenario: Create Spare with special characters in the Name, Code and Description
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters Spare Name with special characters
    Then Spare Name field should contain the entered value
    When User enters Spare Code with special characters
    Then Spare Code field should contain the entered value
    When User enters Description with special characters
    Then Description field should contain the entered value
    When User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @positive @p2
  Scenario: Create Spare with leading and trailing spaces saves every field trimmed
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters Spare Name with leading and trailing spaces
    And User enters Spare Code with leading and trailing spaces
    And User enters Description with leading and trailing spaces
    And User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @positive @p2
  Scenario Outline: Create Spare with Current Stock "<stock>" saves it as "<shown>"
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User enters Current Stock as "<stock>"
    And User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

    Examples:
      | stock    | shown    |
      | 12345.67 | 12345.67 |
      | 25       | 25.0     |
      | 0        | 0.0      |

  @regression @positive @p2
  Scenario: Create Spare with the name of an existing spare
    Given another Spare exists with a known name and code
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters the name of the other Spare
    And User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And exactly 2 Spares should be listed with the entered name
    And the Spares listed with the entered name should each have their own ID
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @positive @p2
  Scenario: Create Spare with the code of an existing spare
    Given another Spare exists with a known name and code
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters the code of the other Spare
    And User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @positive @p2
  Scenario Outline: Search Spares by <term>
    When User has already created a Spare
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Spare search term "<term>"
    And User waits for search results to load
    Then the searched Spare should be listed
    And every listed Spare should match the search term by <match>
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

    Examples:
      | term                         | match        |
      | the exact name               | name         |
      | a partial name               | name         |
      | the name in upper case       | name         |
      | the name in lower case       | name         |
      | the Spare Code               | name or code |
      | the Spare Code in upper case | name or code |

  @regression @positive @p3
  Scenario: The header counts the search results
    When User has already created a Spare
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And the Spare header should count exactly the listed spares
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @positive @p2
  Scenario Outline: Sort Spares by <option> <direction>
    When User clicks the Sort button on the Spares list
    Then Spare Sort popup should be displayed
    When User chooses "<option>" "<direction>" in the Spare Sort popup
    And User applies the Spare Sort
    Then Spare Sort popup should be closed
    And Spares should be ordered by <key> "<direction>"
    And User should return to Spares list screen

    Examples:
      | option   | direction | key  |
      | Name     | Asc       | name |
      | Name     | Desc      | name |
      | Spare Id | Asc       | id   |
      | Spare Id | Desc      | id   |
      | UOM      | Asc       | UOM  |
      | UOM      | Desc      | UOM  |

  @regression @positive @p2
  Scenario: Filtering by Active keeps every Spare
    When User notes the Spare count
    And User clicks the Filter button on the Spares list
    Then Spare Filter popup should be displayed
    When User selects the "Active" Spare filter chip
    And User applies the Spare Filter
    Then Spare Filter popup should be closed
    And every listed Spare should have Status "Active"
    And Spare count should be unchanged
    And User should return to Spares list screen

  @regression @positive @p2
  Scenario: Filtering by a UOM lists only the spares in that unit
    When User has already created a Spare
    And User notes the Spare count
    And User clicks the Filter button on the Spares list
    Then Spare Filter popup should be displayed
    When User selects the saved UOM as a Spare filter chip
    And User applies the Spare Filter
    Then Spare Filter popup should be closed
    And every listed Spare should have the saved UOM
    And the filtered Spare count should be at least 1
    And the filtered Spare count should be below the noted count
    And User should return to Spares list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Submit an empty Add New Spare popup
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User clicks Submit button in Spare popup
    Then Spare Name field should show "Spare Name *, This field is required"
    And Spare Code field should show "Spare Code *, This field is required"
    And UOM field should show "UOM *, This field is required"
    And Current Stock field should show "Current Stock *, This field is required"
    And Description field should show "Description"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    And Spare count should be unchanged
    And User should return to Spares list screen

  @regression @negative @p1
  Scenario: Create Spare without a Name
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then Spare Name field should show "Spare Name *, This field is required"
    And Spare Code field should show "Spare Code *"
    And Current Stock field should show "Current Stock *"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    And User should return to Spares list screen

  @regression @negative @p1
  Scenario: Create Spare without a Code
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then Spare Code field should show "Spare Code *, This field is required"
    And Spare Name field should show "Spare Name *"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Spare Name
    And User waits for search results to load
    Then no Spare should be listed
    And Spares header should count 0
    And "No results found" should be shown in the Spares list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @negative @p1
  Scenario: Create Spare without a UOM
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then UOM field should show "UOM *, This field is required"
    And Spare Name field should show "Spare Name *"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    And User should return to Spares list screen

  @regression @negative @p1
  Scenario: Create Spare without a Current Stock
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User clicks Submit button in Spare popup
    Then Current Stock field should show "Current Stock *, This field is required"
    And Spare Name field should show "Spare Name *"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    And User should return to Spares list screen

  @regression @negative @p2
  Scenario: Create Spare with only spaces in the Name and Code
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters only spaces in Spare Name
    And User enters only spaces in Spare Code
    And User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then Spare Name field should show "Spare Name *, This field is required"
    And Spare Code field should show "Spare Code *, This field is required"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    And User should return to Spares list screen

  @regression @negative @p2
  Scenario Outline: Current Stock "<stock>" is refused as not a valid number
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User enters Current Stock as "<stock>"
    And User clicks Submit button in Spare popup
    Then Current Stock field should show "Current Stock *, Enter a valid number"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    And User should return to Spares list screen

    Examples:
      | stock |
      | -5    |
      | 1.2.3 |

  @regression @negative @p3
  Scenario: Searching the list for a Spare that does not exist lists nothing
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Spare search term "a name that does not exist"
    And User waits for search results to load
    Then no Spare should be listed
    And Spares header should count 0
    And "No results found" should be shown in the Spares list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid Submit clicks create only one Spare
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button multiple times in Spare popup
    Then Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And exactly 1 Spares should be listed with the entered name
    And the Spares listed with the entered name should each have their own ID
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @edge @p3
  Scenario: Rapid Add clicks open only one Add popup
    When User clicks on "+ Add" button multiple times quickly in Spares list screen
    Then exactly one Add New Spare popup should be open
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    And User should return to Spares list screen

  @edge @p3
  Scenario: Reopening the Add popup after closing it starts empty
    When User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User enters a valid Description
    And User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    When User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    And Spare Name field should be empty
    And Spare Code field should be empty
    And UOM field should be empty
    And Current Stock field should be empty
    And Description field should be empty
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    And User should return to Spares list screen

  @regression @edge @p3
  Scenario Outline: Current Stock "<stock>" without a digit on one side of the point is saved as "<shown>"
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User enters Current Stock as "<stock>"
    And User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

    Examples:
      | stock | shown |
      | .5    | 0.5   |
      | 7.    | 7.0   |

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario: Name stops at 50 characters, Description at 250, and a 20-character Code is saved with them
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User types a 60-character Spare Name
    Then Spare Name field should hold exactly 50 characters
    When User types a 20-character Spare Code
    Then Spare Code field should hold exactly 20 characters
    When User types a 300-character Description
    Then Description field should hold exactly 250 characters
    When User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @bva @p2
  Scenario: A 21-character Spare Code is refused and no spare is created
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User types a 21-character Spare Code
    Then Spare Code field should hold exactly 21 characters
    When User selects UOM "Kilo grams"
    And User enters a valid Current Stock
    And User clicks Submit button in Spare popup
    Then the Spare banner should read "Spare code must not exceed 20 characters"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Spare Name
    And User waits for search results to load
    Then no Spare should be listed
    And Spares header should count 0
    And "No results found" should be shown in the Spares list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @appdefect @regression @bva @p3
  Scenario: The Spare Code field stops at 20 characters, the limit the save enforces
    When User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User types a 60-character Spare Code
    Then Spare Code field should hold exactly 20 characters
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User should return to Spares list screen

  @regression @bva @p2
  Scenario Outline: Current Stock at the limit "<stock>" is accepted and saved as "<shown>"
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User enters Current Stock as "<stock>"
    And User clicks Submit button in Spare popup
    Then the Spare banner should read "Record created successfully"
    And Spare should be created successfully
    And Spare count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

    Examples:
      | stock     | shown     |
      | 999999.99 | 999999.99 |
      | 0.01      | 0.01      |

  @regression @bva @p2
  Scenario Outline: Current Stock just past the limit "<stock>" is refused
    When User notes the Spare count
    And User clicks on "+ Add" button in Spares list screen
    Then "Add New Spare" popup should be displayed
    When User enters a valid Spare Name
    And User enters a valid Spare Code
    And User selects UOM "Kilo grams"
    And User enters Current Stock as "<stock>"
    And User clicks Submit button in Spare popup
    Then Current Stock field should show "Current Stock *, Max 6 digits before and 2 decimals allowed"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And Spare count should be unchanged
    And User should return to Spares list screen

    Examples:
      | stock      |
      | 1000000    |
      | 999999.999 |
      | 12.345     |
