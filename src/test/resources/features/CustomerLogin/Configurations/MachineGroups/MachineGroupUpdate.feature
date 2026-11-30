@regression @update @machinegroup
Feature: Update Machine Group via Configuration Module

  Each scenario edits the Machine Group this run created and shares, found by searching its name. A scenario whose
  saved name no later scenario can search for (a 50-character name, or the name of another group) edits a group of
  its own instead.

  An update counts as passed only when the app reports "Record updated successfully", the row keeps its ID, and
  View Machine Group shows the saved name and exactly the saved machines. A refused or abandoned edit counts as
  passed only when the row still shows the record as it was saved before.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machine Groups" feature
    And User has already created a Machine Group

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Machine Group popup and verify all fields
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    Then Edit and Delete should be offered on the swiped Machine Group row
    When User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    And Machine Group ID in the popup should match the Machine Group row
    And Machine Group Name in the popup should match the Machine Group row
    And Machine Group Name field should show the hint "Machine Group Name *"
    And Add Machines section should be marked mandatory
    And Machine Group machine count should match the Machine Group row
    And the number of machines listed should match the Machine Group row
    And every listed machine should have a remove button
    And Machine Group popup should offer no Description field and no Status control
    And Machine Group popup button should read "Save"
    And Close "X" button should be visible in Machine Group popup
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @navigation @p1 @sanity
  Scenario: Closing Edit after a rename asks for confirmation and keeps the old name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User updates Machine Group Name with a valid value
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
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    When User clicks search close X button
    And User clicks on search icon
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
  Scenario: Closing Edit after renaming back to the original name closes without confirmation
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User updates Machine Group Name with a valid value
    And User restores the original Machine Group Name
    And User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @navigation @p2
  Scenario: Closing Edit after adding a machine discards it
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    And User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And User verifies Machine Group appears in list
    And Machine Group row should show the machine count it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  # ---------- Positive ----------

  @positive @p1 @sanity @e2e
  Scenario: Rename a Machine Group
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User notes the machines listed in the Machine Group popup
    And User updates Machine Group Name with a valid value
    Then Machine Group Name field should contain the entered name
    When User clicks Save button in Machine Group popup
    Then the Machine Group banner should read "Record updated successfully"
    And Machine Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    And Machine Group row should show the machine count it had before
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group ID in the popup should match the Machine Group row
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the noted machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p1 @sanity
  Scenario: Add a machine to an existing Machine Group
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User notes the machines listed in the Machine Group popup
    And User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    When User ticks machine 1 in Select Machines
    And User submits Select Machines
    Then Select Machines sheet should be closed
    And the Machine Group popup should list the noted machines plus the picked ones
    When User clicks Save button in Machine Group popup
    Then the Machine Group banner should read "Record updated successfully"
    And Machine Group should be updated successfully
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    And Machine Group row should show one more machine than before
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list the noted machines plus the picked ones
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p1
  Scenario: Replace a saved machine with another one
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User notes the machines listed in the Machine Group popup
    And User clicks the Add Machines button
    And User ticks machine 1 in Select Machines
    And User submits Select Machines
    And User removes the first saved machine from the Machine Group popup
    Then the Machine Group popup should not list the removed machine
    And the Machine Group popup should list the noted machines plus the picked ones, without the removed one
    When User clicks Save button in Machine Group popup
    Then the Machine Group banner should read "Record updated successfully"
    And Machine Group should be updated successfully
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    And Machine Group row should show the machine count it had before
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list the noted machines plus the picked ones, without the removed one
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Save without making any changes keeps the record as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User notes the machines listed in the Machine Group popup
    And User clicks Save button in Machine Group popup
    Then the Machine Group banner should read "Record updated successfully"
    And Machine Group should be updated successfully
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    And Machine Group row should show the machine count it had before
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the noted machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Rename a Machine Group to the name of another group
    Given another Machine Group exists with a known name
    And User has a Machine Group of its own to rename
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User enters the name of the other Machine Group
    And User clicks Save button in Machine Group popup
    Then the Machine Group banner should read "Record updated successfully"
    And Machine Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And exactly 2 Machine Groups should be listed with the entered name, each with its own ID
    And the renamed Machine Group should keep the ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Rename a Machine Group with special characters
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User notes the machines listed in the Machine Group popup
    And User enters Machine Group Name with special characters
    And User clicks Save button in Machine Group popup
    Then the Machine Group banner should read "Record updated successfully"
    And Machine Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the noted machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @positive @p2
  Scenario: Rename a Machine Group with leading and trailing spaces saves it trimmed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User notes the machines listed in the Machine Group popup
    And User enters Machine Group Name with leading and trailing spaces
    And User clicks Save button in Machine Group popup
    Then the Machine Group banner should read "Record updated successfully"
    And Machine Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the noted machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Save a Machine Group without a name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User clears Machine Group Name
    And User clicks Save button in Machine Group popup
    Then Machine Group Name field should show "Machine Group Name *, This field is required"
    And Machine Group popup should still be displayed
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    And Machine Group row should show the machine count it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @negative @p2
  Scenario: Save a Machine Group with only spaces in the name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User enters only spaces in Machine Group Name
    And User clicks Save button in Machine Group popup
    Then Machine Group Name field should show "Machine Group Name *, This field is required"
    And Machine Group popup should still be displayed
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    And Machine Group row should show the machine count it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @regression @negative @p1
  Scenario: Save a Machine Group after removing every machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User removes every machine from the Machine Group popup
    Then Machine Group machine count should read 0
    And no machine should be listed in the Machine Group popup
    When User clicks Save button in Machine Group popup
    Then the Machine Group banner should read "Invalid"
    And the Machine Group banner should read "Please add machines."
    And Machine Group popup should still be displayed
    When User dismisses the Machine Group banner "Please add machines."
    Then the Machine Group banner "Please add machines." should be gone
    When User clicks Close "X" button in Machine Group popup
    Then exit Confirmation Alert should be displayed for Machine Group
    When User clicks "Yes, Exit" on the Machine Group Confirmation Alert
    Then Machine Group popup should be closed
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    And Machine Group row should show the machine count it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  # ---------- Edge cases ----------

  @regression @edge @p2
  Scenario: Select Machines in Edit does not offer a machine already in the group
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User notes the machines listed in the Machine Group popup
    And User clicks the Add Machines button
    Then Select Machines sheet should be displayed
    When User searches Select Machines for the name of the first saved machine
    Then Select Machines should not offer the first saved machine
    When User dismisses Select Machines
    Then Select Machines sheet should be closed
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  @edge @p3
  Scenario: Rapid Save clicks save the Machine Group once
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User updates Machine Group Name with a valid value
    And User clicks Save button multiple times quickly in Machine Group popup
    Then Machine Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And exactly 1 Machine Groups should be listed with the entered name, each with its own ID
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario: Renaming stops at 50 characters and the 50 are saved
    Given User has a Machine Group of its own to rename
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    When User swipes Machine Group record from right to left
    And User clicks Edit on the swiped Machine Group record
    Then "Edit Machine Group" popup should be displayed
    When User notes the machines listed in the Machine Group popup
    And User types a 60-character Machine Group Name
    Then Machine Group Name field should hold exactly 50 characters
    When User clicks Save button in Machine Group popup
    Then the Machine Group banner should read "Record updated successfully"
    And Machine Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Machine Group Name
    And User waits for search results to load
    Then system should display matching Machine Groups
    And User verifies Machine Group appears in list
    And Machine Group row should keep the ID it had before
    When User clicks on the Machine Group record
    Then "View Machine Group" popup should be displayed
    And Machine Group Name in the popup should equal the entered name
    And the Machine Group popup should list exactly the noted machines
    When User clicks Close "X" button in Machine Group popup
    Then Machine Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Machine Group list screen
