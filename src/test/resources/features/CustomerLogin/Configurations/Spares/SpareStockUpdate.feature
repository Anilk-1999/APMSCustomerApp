# Notes for this feature (app facts, defects, history): docs/feature-notes/SpareStockUpdate.md
@regression @stockupdate @spare
Feature: Spare Stock Update via the long-press Action Menus

  A long press on a Spare row opens the Action Menus, whose one action opens Spare Stock Update. The New Update Stock
  REPLACES the Current Stock: a spare at 10 saved with 5 is listed at 5.0. An update counts as passed only when the
  app reports "Record updated successfully", the row shows the new stock and the saved remark, and View Spare and
  the next Stock Update both show the new Current Stock. A refused or abandoned update counts as passed only when the
  row still shows the stock as it was.

  New Update Stock opens the number keypad, so only what that keypad can type is entered into it: digits, the
  decimal point and the minus key.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Spares" feature
    And User has already created a Spare

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Long press opens the Action Menus, and Stock Update shows the spare with its stock
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    Then Action Menus should be displayed
    And Action Menus should offer "Stock Update"
    When User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    And Stock Update Spare Name should show the saved Spare Name
    And Stock Update Part No should show the saved Spare Code
    And Stock Update UOM should show the saved UOM
    And Stock Update Current Stock should show the saved Current Stock
    And Stock Update Spare Name field should be read-only
    And Stock Update Part No field should be read-only
    And Stock Update Current Stock field should be read-only
    And Stock Update UOM should be read-only
    And Stock Update New Update Stock field should be editable
    And Stock Update Remarks field should be editable
    And Stock Update New Update Stock field should be empty
    And Stock Update Remarks field should be empty
    And Stock Update New Update Stock field should show the hint "New Update Stock *"
    And Stock Update Remarks field should show the hint "Remarks *"
    And Stock Update popup button should read "Save"
    And Close "X" button should be visible in Spare popup
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @navigation @p2
  Scenario: Dismissing the Action Menus returns to the list
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    Then Action Menus should be displayed
    And Action Menus should offer "Stock Update"
    When User dismisses the Action Menus
    Then Action Menus should be closed
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @devicekeyboard @navigation @p2
  Scenario: New Update Stock opens the number keypad
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User taps the New Update Stock field
    Then a keyboard should be open
    And the keyboard should offer digit keys
    And the keyboard should offer no letter keys
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @navigation @p1 @sanity
  Scenario: Closing after typing a stock asks for confirmation and keeps the stock as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "5"
    And User enters valid Remarks
    And User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User dismisses the Spare Confirmation Alert
    Then the Spare Confirmation Alert should be closed
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Positive ----------

  @positive @p1 @sanity
  Scenario Outline: Stock Update with "<stock>" replaces the Current Stock with "<shown>"
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "<stock>"
    And User enters valid Remarks
    And User clicks Save button in Stock Update popup
    Then the Spare banner should read "Record updated successfully"
    And Stock Update should be saved successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Stock
    And Spare row should show the saved Stock Remark
    When User clicks on the Spare record
    Then "View Spare" popup should be displayed
    And Spare Name field should show the saved Spare Name
    And Spare Code field should show the saved Spare Code
    And UOM field should show the saved UOM
    And Current Stock field should show the saved Current Stock
    And Description field should show the saved Description
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    And Stock Update Spare Name should show the saved Spare Name
    And Stock Update Part No should show the saved Spare Code
    And Stock Update UOM should show the saved UOM
    And Stock Update Current Stock should show the saved Current Stock
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

    Examples:
      | stock | shown |
      | 45    | 45.0  |
      | 12.34 | 12.34 |
      | 0     | 0.0   |

  @regression @positive @p1 @sanity @e2e
  Scenario: A second Stock Update replaces the first
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "30"
    And User enters valid Remarks
    And User clicks Save button in Stock Update popup
    Then the Spare banner should read "Record updated successfully"
    And Stock Update should be saved successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Stock
    And Spare row should show the saved Stock Remark
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    And Stock Update Spare Name should show the saved Spare Name
    And Stock Update Part No should show the saved Spare Code
    And Stock Update UOM should show the saved UOM
    And Stock Update Current Stock should show the saved Current Stock
    When User enters New Update Stock as "7.5"
    And User enters valid Remarks
    And User clicks Save button in Stock Update popup
    Then the Spare banner should read "Record updated successfully"
    And Stock Update should be saved successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Stock
    And Spare row should show the saved Stock Remark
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
  Scenario: Remarks with leading and trailing spaces are saved trimmed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "15"
    And User enters Remarks with leading and trailing spaces
    And User clicks Save button in Stock Update popup
    Then the Spare banner should read "Record updated successfully"
    And Stock Update should be saved successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Stock
    And Spare row should show the saved Stock Remark
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Saving an empty Stock Update is refused and keeps the stock as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User clicks Save button in Stock Update popup
    Then Stock Update New Update Stock field should show "New Update Stock *, This field is required"
    And Stock Update Remarks field should show "Remarks *, This field is required"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @negative @p1
  Scenario: Saving without a New Update Stock is refused and keeps the stock as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters valid Remarks
    And User clicks Save button in Stock Update popup
    Then Stock Update New Update Stock field should show "New Update Stock *, This field is required"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @negative @p1
  Scenario: Saving without Remarks is refused and keeps the stock as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "9"
    And User clicks Save button in Stock Update popup
    Then Stock Update Remarks field should show "Remarks *, This field is required"
    And Stock Update New Update Stock field should show "New Update Stock *"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @negative @p2
  Scenario: Remarks of only spaces are refused and keep the stock as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "9"
    And User enters only spaces in Remarks
    And User clicks Save button in Stock Update popup
    Then Stock Update Remarks field should show "Remarks (5/250) *, This field is required"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @negative @p2
  Scenario Outline: New Update Stock "<stock>" is refused as not a valid number
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "<stock>"
    And User enters valid Remarks
    And User clicks Save button in Stock Update popup
    Then Stock Update New Update Stock field should show "New Update Stock *, Enter a valid number"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

    Examples:
      | stock |
      | -3    |
      | 1.2.3 |

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid Save clicks save the stock once
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "21"
    And User enters valid Remarks
    And User clicks Save button multiple times quickly in Stock Update popup
    Then Stock Update should be saved successfully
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
    And Spare row should show the saved Stock
    And Spare row should show the saved Stock Remark
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario Outline: New Update Stock at the limit "<stock>" is accepted and saved as "<shown>"
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "<stock>"
    And User enters valid Remarks
    And User clicks Save button in Stock Update popup
    Then the Spare banner should read "Record updated successfully"
    And Stock Update should be saved successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Stock
    And Spare row should show the saved Stock Remark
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
  Scenario Outline: New Update Stock just past the limit "<stock>" is refused
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "<stock>"
    And User enters valid Remarks
    And User clicks Save button in Stock Update popup
    Then Stock Update New Update Stock field should show "New Update Stock *, Max 6 digits before and 2 decimals allowed"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

    Examples:
      | stock      |
      | 1000000    |
      | 999999.999 |
      | 12.345     |

  @regression @bva @p2
  Scenario: Remarks of 51 characters are refused and keep the stock as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "11"
    And User types a 51-character Remarks
    Then Remarks field should hold exactly 51 characters
    When User clicks Save button in Stock Update popup
    Then Stock Update Remarks field should show "Remarks (51/250) *, Maximum 50 characters allowed"
    And Spare popup should still be displayed
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    And User verifies Spare appears in list
    And Spare row should show the saved Spare Code
    And Spare row should show the saved UOM
    And Spare row should show the saved Stock
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @appdefect @regression @bva @p3
  Scenario: The Remarks field stops at 50 characters, the limit the save enforces
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User types a 300-character Remarks
    Then Remarks field should hold exactly 50 characters
    When User clicks Close "X" button in Spare popup
    Then exit Confirmation Alert should be displayed for Spare
    And the Spare Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Spare Confirmation Alert
    Then Spare popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen

  @regression @bva @p2
  Scenario: Remarks of 50 characters are saved in full
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    When User long presses on the Spare record
    And User clicks Stock Update in the Action Menus
    Then "Spare Stock Update" popup should be displayed
    When User enters New Update Stock as "11"
    And User types a 50-character Remarks
    Then Remarks field should hold exactly 50 characters
    When User clicks Save button in Stock Update popup
    Then the Spare banner should read "Record updated successfully"
    And Stock Update should be saved successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Spare Name
    And User waits for search results to load
    Then system should display matching Spares
    And User verifies Spare appears in list
    And Spare row should show the saved Stock
    And Spare row should show the saved Stock Remark
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Spares list screen
