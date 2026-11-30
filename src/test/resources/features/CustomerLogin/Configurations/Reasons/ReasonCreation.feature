# Notes for this feature (app facts, defects, history): docs/feature-notes/ReasonCreation.md
@regression @create @reason
Feature: Create Reason via Configuration Module

  A Reason is a Reason Name from a fixed pool, one or more Reason Types, a Reason Group and an optional Timeout
  with a Stop Trigger. Every scenario that creates a Reason deletes it again so its name returns to the pool; the
  suite deletes only Reasons it created.
  A Reason counts as created only when the list count rises by one, the row shows the saved Reason Types and Reason
  Group, and View Reason shows every saved value. A refused save counts as passed only when the app names the
  problem and the list count is unchanged.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Reasons" feature
    And the Reasons an earlier scenario left behind are deleted

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Reasons list screen and verify the list
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Reason" section is displayed
    When User clicks on "Reasons" feature
    Then verify user navigates to "Reasons" list screen
    Then Reasons list should be displayed
    And Reasons header should read "Reasons", a count and "All Reasons In The Unit"
    And the Reasons header count should not be below the number of rendered rows
    And every rendered Reason row should show an id and the status "Active", or "Delete Pending" for a Reason this run deleted
    And every rendered Reason row should show a Reason Group
    And every rendered Reason row should show at least one Reason Type
    And Search button should be visible in Reasons list
    And Add button should be visible in Reasons list
    And Sort button should be visible in Reasons list
    And Filter button should be visible in Reasons list

  @navigation @p1 @sanity
  Scenario: Open Add New Reason popup and verify all fields
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    And Reason Name field should show the hint "Reason Name *"
    And Reason Group field should show the hint "Reason Group *"
    And Reason Name field should be empty
    And no Reason Type should be picked
    And the note under Reason Types should read "The Reason Group list follows the types picked here."
    And Reason Group field should read "Select Reason Types first"
    And Reason Group dropdown should be disabled
    And Timeout should be off
    And the Timeout note should read "If timeout is disabled, there's no set time to provide an actual reason."
    And Stop Trigger field should not be shown
    And Reason popup should offer no Status control
    And Reason popup should offer the Add Image tile
    And Reason popup button should read "Submit"
    And Close "X" button should be visible in Reason popup
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: The Select Reason Types sheet offers a search field, Select All and the Reason Types in use
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User opens the Select Reason Types sheet
    Then the Select Reason Types sheet title should read "Select Reason Types"
    And the Select Reason Types sheet should offer a search field
    And the Select Reason Types sheet should offer the "Select All" button
    And the Select Reason Types sheet should offer the Reason Type "Bypass"
    And the Select Reason Types sheet should offer the Reason Type "Downtime"
    And the Select Reason Types sheet should offer the Reason Type "Log Off"
    And the Select Reason Types sheet should offer the Reason Type "Product Setup"
    And no Reason Type should be ticked in the Select Reason Types sheet
    And the Select Reason Types Submit should be disabled
    When User ticks Reason Type "Downtime" in the Select Reason Types sheet
    Then Reason Type "Downtime" should be ticked in the Select Reason Types sheet
    And the Select Reason Types sheet title should read "Select Reason Types / 1 selected"
    And the Select Reason Types Submit should be enabled
    When User closes the Select Reason Types sheet without submitting
    Then the Select Reason Types sheet should be closed
    And no Reason Type should be picked
    And Reason Group dropdown should be disabled
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: Select All ticks every Reason Type, Deselect All and Clear untick them, and the form lists three types with Show More
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User opens the Select Reason Types sheet
    And User taps "Select All" in the Select Reason Types sheet
    Then every Reason Type should be ticked in the Select Reason Types sheet
    And the Select Reason Types sheet should offer the "Deselect All" button
    When User taps "Deselect All" in the Select Reason Types sheet
    Then no Reason Type should be ticked in the Select Reason Types sheet
    And the Select Reason Types sheet should offer the "Select All" button
    And the Select Reason Types Submit should be disabled
    When User ticks Reason Type "Downtime" in the Select Reason Types sheet
    And User ticks Reason Type "Log Off" in the Select Reason Types sheet
    Then the Select Reason Types sheet title should read "Select Reason Types / 2 selected"
    When User taps "Clear" in the Select Reason Types sheet
    Then no Reason Type should be ticked in the Select Reason Types sheet
    When User taps "Select All" in the Select Reason Types sheet
    And User submits the Select Reason Types sheet
    Then the Select Reason Types sheet should be closed
    And Reason Types should show 3 types and a "Show More (2)" button
    When User taps the Show More button under Reason Types
    Then Reason Types should show every offered Reason Type
    And the Reason Types count should read 5
    And Reason Types should show 5 types and a "Show Less" button
    And Reason Group dropdown should be enabled
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: The Reason Group dropdown offers the groups of the picked Reason Types
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects Reason Types "Downtime"
    Then Reason Types should be "Downtime"
    And the Reason Types count should read 1
    And Reason Group dropdown should be enabled
    When User opens the Reason Group dropdown
    Then the Reason Group dropdown should offer "Electrical"
    And the Reason Group dropdown should offer "Mechanical"
    And the Reason Group dropdown should offer "Others"
    And the Reason Group dropdown should not offer "Product Setup"
    When User closes the dropdown without choosing
    Then the dropdown should be closed
    When User selects Reason Types "Product Setup"
    Then Reason Types should be "Product Setup"
    When User opens the Reason Group dropdown
    Then the Reason Group dropdown should offer "Product Setup"
    And the Reason Group dropdown should not offer "Mechanical"
    When User closes the dropdown without choosing
    And User selects Reason Types "Downtime, Product Setup"
    Then Reason Types should be "Downtime, Product Setup"
    And the Reason Types count should read 2
    When User opens the Reason Group dropdown
    Then the Reason Group dropdown should offer "Mechanical"
    And the Reason Group dropdown should offer "Product Setup"
    When User closes the dropdown without choosing
    And User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: Removing a Reason Type clears a Reason Group that only it has, and removing the last one disables the group
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects Reason Types "Downtime, Product Setup"
    And User selects Reason Group "Mechanical"
    Then Reason Group should be "Mechanical"
    When User removes Reason Type "Downtime"
    Then Reason Types should be "Product Setup"
    And the Reason Types count should read 1
    And Reason Group field should be empty
    When User removes Reason Type "Product Setup"
    Then no Reason Type should be picked
    And Reason Group dropdown should be disabled
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: The Reason Name dropdown search lists only the names holding the searched letters
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User opens the Reason Name dropdown
    Then the Reason Name dropdown should offer a search field
    When User searches the Reason Name dropdown for the first four letters of a free name
    Then every Reason Name offered should contain the searched letters
    And the Reason Name dropdown should offer the name the search was made from
    When User closes the dropdown without choosing
    And User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: Turning Timeout on shows an empty Stop Trigger and turning it off hides it again
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User turns Timeout on
    Then Timeout should be on
    And Stop Trigger field should be shown
    And Stop Trigger field should show the hint "Stop Trigger *"
    And Stop Trigger field should be empty
    When User turns Timeout off
    Then Timeout should be off
    And Stop Trigger field should not be shown
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: The Stop Trigger opens Select Duration at zero and its X keeps the field empty
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User turns Timeout on
    And User taps the Stop Trigger field
    Then Select Duration should be displayed
    And Select Duration should read "00:00:00"
    And the hour wheel should read "0 hour"
    And the min wheel should read "0 min"
    And the sec wheel should read "0 sec"
    When User sets the duration wheels to "00:01:30"
    Then Select Duration should read "00:01:30"
    When User closes Select Duration with its X
    Then Select Duration should be closed
    And Stop Trigger field should be empty
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: Sort popup offers Reason Id, Name, Reason Group, Reason Type and Status
    When User clicks the Sort button on the Reasons list
    Then Reason Sort popup should be displayed
    And Reason Sort popup should offer "Reason Id"
    And Reason Sort popup should offer "Name"
    And Reason Sort popup should offer "Reason Group"
    And Reason Sort popup should offer "Reason Type"
    And Reason Sort popup should offer "Status"
    When User closes the Reason Sort popup with its X
    Then Reason Sort popup should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: Filter popup offers the Reason Types and Groups in use and Active under Status
    When User clicks the Filter button on the Reasons list
    Then Reason Filter popup should be displayed
    And Reason Filter popup should offer "Bypass" under "Reason Type"
    And Reason Filter popup should offer "Downtime" under "Reason Type"
    And Reason Filter popup should offer "Log Off" under "Reason Type"
    And Reason Filter popup should offer "Product Setup" under "Reason Type"
    And Reason Filter popup should offer "Mechanical" under "Reason Group"
    And Reason Filter popup should offer "Others" under "Reason Group"
    And Reason Filter popup should offer "Product Setup" under "Reason Group"
    And Reason Filter popup should offer only "Active" under "Status"
    When User closes the Reason Filter popup with its X
    Then Reason Filter popup should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @navigation @p3
  Scenario: The back arrow returns to Account Preferences
    When User goes back to Account Preferences from the Reasons list
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Reasons" feature
    Then verify user navigates to "Reasons" list screen
    And Reasons list should be displayed

  @regression @navigation @p1 @sanity
  Scenario: Closing after choosing a Reason Name asks for confirmation and uses up no name
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    Then Reason Name should be the chosen value
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    And the Reason Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User dismisses the Reason Confirmation Alert
    Then the Reason Confirmation Alert should be closed
    And Reason popup should still be displayed
    And Reason Name should be the chosen value
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And Reason count should be unchanged
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User opens the Reason Name dropdown
    Then the Reason Name dropdown should still offer the discarded Reason Name
    When User closes the dropdown without choosing
    And User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: Closing after choosing only a Reason Type asks for confirmation
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects Reason Types "Downtime"
    Then Reason Types should be "Downtime"
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    And the Reason Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And Reason count should be unchanged
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: Closing an untouched Add New Reason popup closes without confirmation
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

  # ---------- Positive ----------

  @positive @p1 @smoke @sanity
  Scenario: Create a Downtime Reason with Timeout off, then delete it
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    Then Reason Name should be the chosen value
    When User selects Reason Types "Downtime"
    Then Reason Types should be "Downtime"
    When User selects Reason Group "Mechanical"
    Then Reason Group should be "Mechanical"
    And Timeout should be off
    When User clicks Submit button in Reason popup
    Then Reason should be created successfully
    And Reason count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    And Reason row should show Status "Active"
    And Reason row should show the saved Reason Types
    And Reason row should show the saved Reason Group
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason ID in the popup should match the Reason row
    And Reason Name field should show the saved Reason Name
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    And Stop Trigger field should not be shown
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    Then Edit should be offered on the swiped Reason row
    And Delete should be offered on the swiped Reason row
    When User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    And the Reason Delete Confirmation should read "Are you sure you want to delete this Reason?"
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    And the Review Deletion should say the Reason can be deleted with no replacement
    When User confirms the Review Deletion
    Then the Reason banner should read "Success"
    And the Reason banner should read "Deletion queued for processing"
    And the deleted Reason should no longer be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @appdefect @positive @p2
  Scenario: Creating a Reason confirms the save with a success banner
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    Then Reason Name should be the chosen value
    When User selects Reason Types "Downtime"
    Then Reason Types should be "Downtime"
    When User selects Reason Group "Mechanical"
    Then Reason Group should be "Mechanical"
    When User clicks Submit button in Reason popup
    Then the Reason banner should read "Success"
    And the Reason banner should read "Record created successfully"
    And Reason should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    When User confirms the Review Deletion
    Then the Reason banner should read "Deletion queued for processing"
    And the deleted Reason should no longer be listed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @positive @p1 @e2e
  Scenario: Create a Reason for two Reason Types with a Stop Trigger of one minute and thirty seconds
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Downtime, Product Setup"
    Then Reason Types should be "Downtime, Product Setup"
    And the Reason Types count should read 2
    When User selects Reason Group "Product Setup"
    Then Reason Group should be "Product Setup"
    When User turns Timeout on
    And User taps the Stop Trigger field
    Then Select Duration should be displayed
    When User sets the duration wheels to "00:01:30"
    Then Select Duration should read "00:01:30"
    When User saves the duration
    Then Select Duration should be closed
    And Stop Trigger field should show the duration "00:01:30" as "1m 30s"
    When User clicks Submit button in Reason popup
    Then Reason should be created successfully
    And Reason count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    And Reason row should show Status "Active"
    And Reason row should show the saved Reason Types
    And Reason row should show the saved Reason Group
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason ID in the popup should match the Reason row
    And Reason Name field should show the saved Reason Name
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    And Stop Trigger field should show the saved Stop Trigger
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    And the Review Deletion should say the Reason can be deleted with no replacement
    When User confirms the Review Deletion
    Then the Reason banner should read "Success"
    And the Reason banner should read "Deletion queued for processing"
    And the deleted Reason should no longer be listed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @positive @p1
  Scenario: A saved Reason Name leaves the Reason Name dropdown and comes back once the Reason's deletion is processed
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Log Off"
    And User selects Reason Group "Log off"
    And User clicks Submit button in Reason popup
    Then Reason should be created successfully
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User opens the Reason Name dropdown
    Then the Reason Name dropdown should not offer the saved Reason Name
    When User closes the dropdown without choosing
    And User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    And Reason row should show the saved Reason Types
    And Reason row should show the saved Reason Group
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    And the Review Deletion should say the Reason can be deleted with no replacement
    When User confirms the Review Deletion
    Then the Reason banner should read "Success"
    And the Reason banner should read "Deletion queued for processing"
    And the deleted Reason should no longer be listed
    And no Reason should be listed
    And Reasons header should count 0
    And "No results found" should be shown in the Reasons list
    When User clicks search close X button
    Then search field should be closed
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User opens the Reason Name dropdown
    Then the Reason Name dropdown should offer the deleted Reason Name again
    When User closes the dropdown without choosing
    And User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @positive @p2
  Scenario Outline: Search Reasons by <term>
    When User has already created a Reason
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Reason search term "<term>"
    And User waits for search results to load
    Then the searched Reason should be listed
    And every listed Reason should match the search term
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

    Examples:
      | term                   |
      | the exact name         |
      | a partial name         |
      | the name in upper case |
      | the name in lower case |

  @regression @positive @p2
  Scenario Outline: Sort Reasons by <option> <direction>
    When User clicks the Sort button on the Reasons list
    Then Reason Sort popup should be displayed
    When User chooses "<option>" "<direction>" in the Reason Sort popup
    And User applies the Reason Sort
    Then Reason Sort popup should be closed
    And Reasons should be ordered by <key> "<direction>"
    And User should return to Reasons list screen

    Examples:
      | option       | direction | key          |
      | Reason Id    | Asc       | id           |
      | Reason Id    | Desc      | id           |
      | Name         | Asc       | name         |
      | Name         | Desc      | name         |
      | Reason Group | Asc       | Reason Group |
      | Reason Group | Desc      | Reason Group |
      | Reason Type  | Asc       | Reason Type  |
      | Reason Type  | Desc      | Reason Type  |

  @regression @positive @p2
  Scenario Outline: Filter Reasons by <group> "<chip>"
    When User notes the Reason count
    And User clicks the Filter button on the Reasons list
    Then Reason Filter popup should be displayed
    When User selects the "<chip>" chip under "<group>" in the Reason Filter
    And User applies the Reason Filter
    Then Reason Filter popup should be closed
    And every listed Reason should have <group> "<chip>"
    And the filtered Reason count should be below the noted count
    And User should return to Reasons list screen

    Examples:
      | group        | chip       |
      | Reason Type  | Downtime   |
      | Reason Group | Mechanical |

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Submit an empty Add New Reason popup
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User clicks Submit button in Reason popup
    Then Reason Name field should show the error "Reason Name *, This field is required"
    And no Reason Type should be picked
    And Reason Group field should show the error "Reason Group * / Select Reason Types first, This field is required"
    And Reason popup should still be displayed
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And Reason count should be unchanged
    And User should return to Reasons list screen

  @regression @negative @p1
  Scenario: Create Reason without a Reason Name
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects Reason Types "Downtime"
    And User selects Reason Group "Mechanical"
    And User clicks Submit button in Reason popup
    Then Reason Name field should show the error "Reason Name *, This field is required"
    And Reason popup should still be displayed
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And Reason count should be unchanged
    And User should return to Reasons list screen

  @regression @negative @p1
  Scenario: Create Reason without a Reason Type
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User clicks Submit button in Reason popup
    Then no Reason Type should be picked
    And Reason Group field should show the error "Reason Group * / Select Reason Types first, This field is required"
    And Reason popup should still be displayed
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And Reason count should be unchanged
    And User should return to Reasons list screen

  @regression @negative @p1
  Scenario: Create Reason without a Reason Group
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Downtime"
    And User clicks Submit button in Reason popup
    Then Reason Group field should show the error "Reason Group *, This field is required"
    And Reason popup should still be displayed
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And Reason count should be unchanged
    And User should return to Reasons list screen

  @regression @negative @p1
  Scenario: Create Reason with Timeout on and no Stop Trigger
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Downtime"
    And User selects Reason Group "Mechanical"
    And User turns Timeout on
    And User clicks Submit button in Reason popup
    Then Stop Trigger field should show the error "Stop Trigger *, This field is required"
    And Reason popup should still be displayed
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And Reason count should be unchanged
    And User should return to Reasons list screen

  @regression @negative @p3
  Scenario: Searching the list for a Reason that does not exist lists nothing
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters a Reason search term that matches no Reason
    And User waits for search results to load
    Then no Reason should be listed
    And Reasons header should count 0
    And "No results found" should be shown in the Reasons list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid Submit clicks create only one Reason
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Downtime"
    And User selects Reason Group "Electrical"
    And User clicks Submit button multiple times in Reason popup
    Then Reason should be created successfully
    And Reason count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And exactly 1 Reason should be listed with the saved name
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    And the Review Deletion should say the Reason can be deleted with no replacement
    When User confirms the Review Deletion
    Then the Reason banner should read "Success"
    And the Reason banner should read "Deletion queued for processing"
    And the deleted Reason should no longer be listed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @edge @p3
  Scenario: Rapid Add clicks open only one Add popup
    When User clicks on "+ Add" button multiple times quickly in Reasons list screen
    Then exactly one Add New Reason popup should be open
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @edge @p3
  Scenario: Reopening the Add popup after discarding it starts empty
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Downtime"
    And User selects Reason Group "Others"
    And User turns Timeout on
    And User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    And Reason Name field should be empty
    And no Reason Type should be picked
    And Reason Group field should read "Select Reason Types first"
    And Timeout should be off
    And Stop Trigger field should not be shown
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

  @regression @edge @p2
  Scenario: Turning Timeout off after setting a Stop Trigger saves the Reason without a timeout
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Downtime"
    And User selects Reason Group "Mechanical"
    And User turns Timeout on
    And User taps the Stop Trigger field
    And User sets the duration wheels to "00:02:00"
    And User saves the duration
    Then Stop Trigger field should show the duration "00:02:00" as "2m"
    When User turns Timeout off
    Then Stop Trigger field should not be shown
    When User clicks Submit button in Reason popup
    Then Reason should be created successfully
    And Reason count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Timeout should be off
    And Stop Trigger field should not be shown
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    And the Review Deletion should say the Reason can be deleted with no replacement
    When User confirms the Review Deletion
    Then the Reason banner should read "Success"
    And the Reason banner should read "Deletion queued for processing"
    And the deleted Reason should no longer be listed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @edge @p2
  Scenario: Closing the Delete Confirmation with its X keeps the Reason
    When User has already created a Reason
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User closes the Reason Delete Confirmation with its X
    Then User verifies Reason appears in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @edge @p2
  Scenario: Cancelling Review Deletion keeps the Reason Active
    When User has already created a Reason
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    When User cancels the Review Deletion
    Then the Reason delete dialogs should be closed
    And User verifies Reason appears in list
    And Reason row should keep the ID it had before
    And Reason row should show Status "Active"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @appdefect @edge @p1 @sanity
  Scenario: A deleted Reason's name stays out of the Reason Name dropdown until its delete has run
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Downtime"
    And User selects Reason Group "Mechanical"
    And User clicks Submit button in Reason popup
    Then Reason should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    When User confirms the Review Deletion
    Then the deleted Reason should be listed as "Delete Pending"
    When User clicks search close X button
    Then search field should be closed
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User opens the Reason Name dropdown
    Then the Reason Name dropdown should not offer the deleted Reason Name
    When User closes the dropdown without choosing
    And User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User waits until the deletion of the Reason is processed
    And User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p1
  Scenario Outline: Select Duration refuses a Stop Trigger of <duration>, under one minute
    When User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User turns Timeout on
    And User taps the Stop Trigger field
    And User sets the duration wheels to "<duration>"
    Then Select Duration should read "<duration>"
    When User saves the duration
    Then the Reason banner should read "Alert"
    And the Reason banner should read "Duration should be at least 1 minute"
    And Select Duration should still be displayed
    When User closes Select Duration with its X
    Then Select Duration should be closed
    And Stop Trigger field should be empty
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    And User should return to Reasons list screen

    Examples:
      | duration |
      | 00:00:00 |
      | 00:00:59 |

  @regression @bva @p1
  Scenario: A Stop Trigger of exactly one minute is saved
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Downtime"
    And User selects Reason Group "Electrical"
    And User turns Timeout on
    And User taps the Stop Trigger field
    And User sets the duration wheels to "00:01:00"
    And User saves the duration
    Then Select Duration should be closed
    And Stop Trigger field should show the duration "00:01:00" as "1m"
    When User clicks Submit button in Reason popup
    Then Reason should be created successfully
    And Reason count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Timeout should be the saved Timeout
    And Stop Trigger field should show the saved Stop Trigger
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    And the Review Deletion should say the Reason can be deleted with no replacement
    When User confirms the Review Deletion
    Then the Reason banner should read "Success"
    And the Reason banner should read "Deletion queued for processing"
    And the deleted Reason should no longer be listed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @bva @p2
  Scenario: The largest Stop Trigger the wheels allow, 23:59:59, is saved
    When User notes the Reason count
    And User clicks on "+ Add" button in Reasons list screen
    Then "Add New Reason" popup should be displayed
    When User selects a free Reason Name
    And User selects Reason Types "Downtime"
    And User selects Reason Group "Others"
    And User turns Timeout on
    And User taps the Stop Trigger field
    And User sets the duration wheels to "23:59:59"
    Then Select Duration should read "23:59:59"
    And the hour wheel should read "23 hour"
    And the min wheel should read "59 min"
    And the sec wheel should read "59 sec"
    When User saves the duration
    Then Select Duration should be closed
    And Stop Trigger field should show the duration "23:59:59" as "23h 59m 59s"
    When User clicks Submit button in Reason popup
    Then Reason should be created successfully
    And Reason count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Timeout should be the saved Timeout
    And Stop Trigger field should show the saved Stop Trigger
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    And the Review Deletion should say the Reason can be deleted with no replacement
    When User confirms the Review Deletion
    Then the Reason banner should read "Success"
    And the Reason banner should read "Deletion queued for processing"
    And the deleted Reason should no longer be listed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen
