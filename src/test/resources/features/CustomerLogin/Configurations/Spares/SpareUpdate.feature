# Notes for this feature (app facts, defects, history): docs/feature-notes/SpareUpdate.md
@regression @update @spare
Feature: Update Spare via Configuration Module

  Each scenario edits the Spare this run created and shares, found by searching its name. A scenario whose saved
  values no later scenario can search for (a 50-character name, or the name of another spare) edits a spare of its
  own instead.

  An update counts as passed only when the app reports "Record updated successfully", the row keeps its ID and shows
  the saved Spare Code, UOM and Stock, and View Spare shows the saved Name, Code, UOM, Current Stock and
  Description. A refused or abandoned edit counts as passed only when the row and View still show the record as it
  was saved before. Edit cannot change the Current Stock; only Stock Update can (SpareStockUpdate.feature).

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Spares" feature
    And User has already created a Spare

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Spare popup and verify all fields
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    Then Edit should be offered on the swiped Spare row
    And Delete should be offered on the swiped Spare row
    When User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    And Spare ID in the popup should match the Spare row
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    And Spare Name field should show the hint "Spare Name *"
    And Spare Code field should show the hint "Spare Code *"
    And UOM field should show the hint "UOM *"
    And Spare Name field should be editable in Edit
    And Spare Code field should be editable in Edit
    And UOM field should be editable in Edit
    And Description field should be editable in Edit
    And Current Stock field should be read-only in Edit
    And Spare popup should offer no Status control
    And Spare popup should offer the Add Image tile
    And Spare popup button should read "Save"
    And Close "X" button should be visible in Spare popup
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @navigation @p1 @sanity
  Scenario: Closing Edit after a change asks for confirmation and keeps the saved record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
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
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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
    And User clicks on search icon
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
  Scenario: Closing Edit after retyping the saved name closes without confirmation
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User retypes the saved Spare Name
    And User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Positive ----------

  @positive @p1 @sanity @e2e
  Scenario: Update the Spare Name only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User enters a valid Spare Name
    Then Spare Name field should contain the entered value
    When User clicks Save button in Spare popup
    Then the Spare banner should read "Record updated successfully"
    And Spare should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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

  @regression @positive @p1 @sanity
  Scenario: Update the Spare Code only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User enters a valid Spare Code
    Then Spare Code field should contain the entered value
    When User clicks Save button in Spare popup
    Then the Spare banner should read "Record updated successfully"
    And Spare should be updated successfully
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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

  @regression @positive @p1
  Scenario: Update the UOM only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User selects a UOM other than the saved one
    Then UOM field should contain the entered value
    When User clicks Save button in Spare popup
    Then the Spare banner should read "Record updated successfully"
    And Spare should be updated successfully
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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

  @regression @positive @p1
  Scenario: Update the Description only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User enters a valid Description
    Then Description field should contain the entered value
    When User clicks Save button in Spare popup
    Then the Spare banner should read "Record updated successfully"
    And Spare should be updated successfully
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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
  Scenario: Clearing the Description saves the spare without one
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User clears Description
    Then Description field should be empty
    When User clicks Save button in Spare popup
    Then the Spare banner should read "Record updated successfully"
    And Spare should be updated successfully
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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
  Scenario: Save without making any changes keeps the record as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User clicks Save button in Spare popup
    Then the Spare banner should read "Record updated successfully"
    And Spare should be updated successfully
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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
  Scenario: Rename a Spare to the name of another spare
    Given another Spare exists with a known name and code
    And User has a Spare of its own to edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User enters the name of the other Spare
    And User clicks Save button in Spare popup
    Then the Spare banner should read "Record updated successfully"
    And Spare should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And exactly 2 Spares should be listed with the entered name
    And the Spares listed with the entered name should each have their own ID
    And the renamed Spare should keep the ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @positive @p2
  Scenario: Update with special characters and padding saves them trimmed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User enters Spare Name with special characters
    And User enters Spare Code with leading and trailing spaces
    And User enters Description with leading and trailing spaces
    And User clicks Save button in Spare popup
    Then the Spare banner should read "Record updated successfully"
    And Spare should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario Outline: Saving with the <field> cleared is refused and keeps the saved record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User clears <field>
    And User clicks Save button in Spare popup
    Then <field> field should show "<field> *, This field is required"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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
      | field      |
      | Spare Name |
      | Spare Code |

  @regression @negative @p2
  Scenario: Saving with only spaces in the Name and Code is refused and keeps the saved record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User enters only spaces in Spare Name
    And User enters only spaces in Spare Code
    And User clicks Save button in Spare popup
    Then Spare Name field should show "Spare Name *, This field is required"
    And Spare Code field should show "Spare Code *, This field is required"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid Save clicks save the Spare once
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User enters a valid Spare Name
    And User clicks Save button multiple times quickly in Spare popup
    Then Spare should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And exactly 1 Spares should be listed with the entered name
    And the Spares listed with the entered name should each have their own ID
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario: Saving a 21-character Spare Code is refused and keeps the saved record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User types a 21-character Spare Code
    Then Spare Code field should hold exactly 21 characters
    When User clicks Save button in Spare popup
    Then the Spare banner should read "Spare code must not exceed 20 characters"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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
  Scenario: Editing stops the Name at 50 characters and Description at 250, and saves them with a 20-character Code
    Given User has a Spare of its own to edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User swipes Spare record from right to left
    And User clicks Edit on the swiped Spare record
    Then "Edit Spare" popup should be displayed
    When User types a 60-character Spare Name
    Then Spare Name field should hold exactly 50 characters
    When User types a 20-character Spare Code
    Then Spare Code field should hold exactly 20 characters
    When User types a 300-character Description
    Then Description field should hold exactly 250 characters
    When User clicks Save button in Spare popup
    Then the Spare banner should read "Record updated successfully"
    And Spare should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should keep the ID it had before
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
