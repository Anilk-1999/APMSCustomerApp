# Notes for this feature (app facts, defects, history): docs/feature-notes/RawMaterialUpdate.md
@regression @update
Feature: Update Raw Material via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Raw Materials" feature
    And User has a Raw Material to edit


  # ---------- UI validation ----------

  @positive @p1 @sanity
  Scenario: Swipe a row to reveal Edit and Delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Raw Material Name being edited
    And User waits for search results to load
    Then system should display matching Raw Material results
    When User swipes the Raw Material record from right to left
    Then Edit option should be visible for Raw Material
    And Delete option should be visible for Raw Material
    When User clicks on Edit button for Raw Material
    Then "Edit Raw Material" popup should be displayed
    When User clicks Close "X" button in Raw Material popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @positive @p1 @sanity
  Scenario: Verify every control on the Edit Raw Material popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Raw Material Name being edited
    And User waits for search results to load
    Then system should display matching Raw Material results
    When User swipes the Raw Material record from right to left
    And User clicks on Edit button for Raw Material
    Then "Edit Raw Material" popup should be displayed
    And Raw Material ID should be visible in Edit popup
    And Raw Material Name field should be pre-filled with the record's name
    And Raw Material Name field should be editable
    And UOM dropdown should show the record's unit of measure
    And Description field should be editable
    And Add Image tile should be visible
    And Save button should be visible in Edit Raw Material popup
    And Submit button should not be visible in Edit Raw Material popup
    And Close "X" button should be visible in Raw Material popup
    When User clicks Close "X" button in Raw Material popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Positive ----------

  @regression @positive @p1 @sanity
  Scenario: Rename a Raw Material
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User enters a new Raw Material Name
    And User clicks Save button in Edit Raw Material popup
    Then Raw Material should be updated successfully
    When User searches for the Raw Material being edited
    Then system should display matching Raw Material results
    And the Raw Material row should carry the new name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1 @sanity
  Scenario: The unit of measure cannot be changed once the record exists
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User notes the current unit of measure
    And User clicks on UOM dropdown
    Then UOM options sheet should not be displayed
    And "Edit Raw Material" popup should remain open
    And UOM dropdown should show the unit of measure that was noted
    When User clicks Close "X" button in Raw Material popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Add a Description to a record that had none
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Description
    And User enters a Description
    And User clicks Save button in Edit Raw Material popup
    Then Raw Material should be updated successfully
    When User opens the Edit form for the Raw Material being edited
    Then Description field should hold the description that was entered
    When User clicks Close "X" button in Raw Material popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Clear the Description, which is optional
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Description
    And User clicks Save button in Edit Raw Material popup
    Then Raw Material should be updated successfully
    When User opens the Edit form for the Raw Material being edited
    Then Description field should be empty
    When User clicks Close "X" button in Raw Material popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2 @e2e
  Scenario: Change the name and the Description in one save
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User enters a new Raw Material Name
    And User notes the current unit of measure
    And User clears the Description
    And User enters a Description
    And User clicks Save button in Edit Raw Material popup
    Then Raw Material should be updated successfully
    When User opens the Edit form for the Raw Material being edited
    Then Raw Material Name field should be pre-filled with the record's name
    And UOM dropdown should show the unit of measure that was noted
    And Description field should hold the description that was entered
    When User clicks Close "X" button in Raw Material popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Rename a Raw Material to the maximum 50 characters
    When User has a throwaway Raw Material to edit
    And User opens the Edit form for the throwaway Raw Material
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User enters a Raw Material Name of 50 characters
    Then Raw Material Name field should hold exactly 50 characters
    When User clicks Save button in Edit Raw Material popup
    Then Raw Material should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Rename a Raw Material onto a name that already exists
    When User has two throwaway Raw Materials
    And User opens the Edit form for the second throwaway Raw Material
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User enters the name of the first throwaway Raw Material
    And User clicks Save button in Edit Raw Material popup
    Then Raw Material should be updated successfully
    When User searches for the first throwaway Raw Material
    Then two Raw Materials with the first throwaway's name should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Saving without changing anything leaves the record as it was
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User notes the current unit of measure
    And User clicks Save button in Edit Raw Material popup
    Then Raw Material should be updated successfully
    When User opens the Edit form for the Raw Material being edited
    Then Raw Material Name field should be pre-filled with the record's name
    And UOM dropdown should show the unit of measure that was noted
    When User clicks Close "X" button in Raw Material popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Saving with the name cleared is refused
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User clicks Save button in Edit Raw Material popup
    Then "Edit Raw Material" popup should remain open
    And Raw Material Name field should show the error "This field is required"
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Edit Raw Material" popup should be closed
    When User searches for the Raw Material being edited
    Then system should display matching Raw Material results
    And the Raw Material row should still carry its original name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @negative @p2
  Scenario: A name of only spaces is refused on the Edit form
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User enters only spaces in Raw Material Name
    And User clicks Save button in Edit Raw Material popup
    Then "Edit Raw Material" popup should remain open
    And Raw Material Name field should show the error "This field is required"
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Field validation ----------

  @regression @negative @p2
  Scenario: The Edit form keeps the same 50 and 250 character caps
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User enters 80 characters in Raw Material Name
    Then Raw Material Name field should hold exactly 50 characters
    When User clears the Description
    And User enters 300 characters in Description
    Then Description field should hold exactly 250 characters
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Edge cases ----------

  @regression @edge @p1
  Scenario: Closing the Edit form with changes asks before discarding them
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User enters a new Raw Material Name
    And User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    And confirmation message should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Edit Raw Material" popup should be closed
    When User searches for the Raw Material being edited
    Then system should display matching Raw Material results
    And the Raw Material row should still carry its original name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Dismissing the Confirmation Alert leaves the edit and its changes alone
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User enters a new Raw Material Name
    And User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User dismisses the Confirmation Alert
    Then Confirmation Alert should be closed
    And "Edit Raw Material" popup should remain open
    And Raw Material Name field should hold the name that was entered
    When User clicks Save button in Edit Raw Material popup
    Then Raw Material should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Closing the Edit form without touching it asks nothing
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clicks Close "X" button in Raw Material popup
    Then no Confirmation Alert should be displayed for Raw Material
    And "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p2
  Scenario: Rapid Save clicks update the Raw Material only once
    When User notes the Raw Materials count
    And User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clears the Raw Material Name
    And User enters a new Raw Material Name
    And User clicks Save button multiple times quickly
    Then Raw Material should be updated successfully
    When User searches for the Raw Material being edited
    Then only one Raw Material with that name should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Raw Materials count should be unchanged

  @edge @p3
  Scenario: Swiping a second row closes the first row's actions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User waits for search results to load
    When User swipes the first Raw Material row from right to left
    Then Edit option should be visible for Raw Material
    When User swipes the second Raw Material row from right to left
    Then only one row should show its Edit and Delete actions
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Image ----------

  @regression @edge @p2
  Scenario: The image tile is offered on the Edit form too
    When User opens the Edit form for the Raw Material being edited
    Then "Edit Raw Material" popup should be displayed
    When User clicks the Add Image tile
    Then image source options should be displayed
    When User dismisses the image source options
    Then image source options should be closed
    And "Edit Raw Material" popup should remain open
    When User clicks Close "X" button in Raw Material popup
    Then "Edit Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
