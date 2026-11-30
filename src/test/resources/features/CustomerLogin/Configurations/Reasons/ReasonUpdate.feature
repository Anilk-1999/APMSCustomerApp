# Notes for this feature (app facts, defects, history): docs/feature-notes/ReasonUpdate.md
@regression @update @reason
Feature: Update Reason via Configuration Module

  Each scenario edits the Reason this run created and shares, found by searching its name. The Reason Name is
  read-only; Reason Types, Reason Group, Timeout and the Stop Trigger can change.
  An update counts as passed only when the app reports "Record updated successfully", the row keeps its ID and
  View Reason shows every saved value. A refused or abandoned edit counts as passed only when View still shows
  the Reason as it was saved before.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Reasons" feature
    And the Reasons an earlier scenario left behind are deleted
    And User has already created a Reason

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Reason popup and verify all fields
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    Then Edit should be offered on the swiped Reason row
    And Delete should be offered on the swiped Reason row
    When User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    And Reason ID in the popup should match the Reason row
    And Reason Name field should show the saved Reason Name
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    And Reason Name field should show the hint "Reason Name *"
    And Reason Name field should be read-only
    And Reason Types should offer the + button and a remove button on every type
    And Reason Group dropdown should be enabled
    And the Timeout note should read "If timeout is disabled, there's no set time to provide an actual reason."
    And Reason popup should offer no Status control
    And Reason popup should offer the Add Image tile
    And Reason popup button should read "Save"
    And Close "X" button should be visible in Reason popup
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: Tapping the read-only Reason Name opens no keyboard and leaves the name as saved
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User taps on the Reason Name field
    Then keyboard should NOT be displayed for Reason
    And Reason Name field should show the saved Reason Name
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @navigation @p1 @sanity
  Scenario: Closing Edit after a change asks for confirmation and keeps the saved Reason
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User selects Reason Group "Others"
    Then Reason Group should be "Others"
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    And the Reason Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User dismisses the Reason Confirmation Alert
    Then the Reason Confirmation Alert should be closed
    And Reason popup should still be displayed
    And Reason Group should be "Others"
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And User verifies Reason appears in list
    And Reason row should keep the ID it had before
    And Reason row should show the saved Reason Types
    And Reason row should show the saved Reason Group
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @navigation @p2
  Scenario: Closing an untouched Edit Reason popup closes without confirmation
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  # ---------- Positive ----------

  @positive @p1 @sanity @e2e
  Scenario: Update the Reason Group only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User selects Reason Group "Electrical"
    Then Reason Group should be "Electrical"
    When User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    And User verifies Reason appears in list
    And Reason row should keep the ID it had before
    And Reason row should show the saved Reason Types
    And Reason row should show the saved Reason Group
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason Name field should show the saved Reason Name
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @positive @p1 @sanity
  Scenario: Add a Reason Type and change the Reason Group, then remove the type again
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User selects Reason Types "Downtime, Product Setup"
    Then Reason Types should be "Downtime, Product Setup"
    And the Reason Types count should read 2
    And Reason Group should still be the saved Reason Group
    When User selects Reason Group "Product Setup"
    Then Reason Group should be "Product Setup"
    When User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    And User verifies Reason appears in list
    And Reason row should keep the ID it had before
    And Reason row should show the saved Reason Types
    And Reason row should show the saved Reason Group
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User removes Reason Type "Product Setup"
    Then Reason Types should be "Downtime"
    And Reason Group field should be empty
    When User selects Reason Group "Mechanical"
    And User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    And User verifies Reason appears in list
    And Reason row should show the saved Reason Types
    And Reason row should show the saved Reason Group
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @positive @p1
  Scenario: Turn Timeout on with a Stop Trigger of five minutes, then turn it off again
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User turns Timeout on
    Then Stop Trigger field should show "0s"
    When User taps the Stop Trigger field
    And User sets the duration wheels to "00:05:00"
    And User saves the duration
    Then Select Duration should be closed
    And Stop Trigger field should show the duration "00:05:00" as "5m"
    When User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Timeout should be the saved Timeout
    And Stop Trigger field should show the saved Stop Trigger
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    And Timeout should be on
    And Stop Trigger field should show the saved Stop Trigger
    When User turns Timeout off
    Then Stop Trigger field should not be shown
    When User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Timeout should be off
    And Stop Trigger field should not be shown
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @positive @p2
  Scenario: Saving Edit without a change keeps the Reason as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    And User verifies Reason appears in list
    And Reason row should keep the ID it had before
    And Reason row should show the saved Reason Types
    And Reason row should show the saved Reason Group
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason Name field should show the saved Reason Name
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Saving after removing the Reason Type the Reason Group belongs to is refused
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User selects Reason Types "Downtime, Product Setup"
    And User removes Reason Type "Downtime"
    Then Reason Types should be "Product Setup"
    And Reason Group field should be empty
    When User clicks Save button in Reason popup
    Then Reason Group field should show the error "Reason Group *, This field is required"
    And Reason popup should still be displayed
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @negative @p1
  Scenario: Saving with Timeout on and no Stop Trigger is refused
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User turns Timeout on
    Then Stop Trigger field should show "0s"
    When User clicks Save button in Reason popup
    Then Stop Trigger field should show the error "Stop Trigger *, Time must be at least 1 minute"
    And Reason popup should still be displayed
    When User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Timeout should be the saved Timeout
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid Save clicks update the Reason once and add no Reason
    When User notes the Reason count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User selects Reason Group "Others"
    And User clicks Save button multiple times in Reason popup
    Then Reason should be updated successfully
    And exactly 1 Reason should be listed with the saved name
    And User verifies Reason appears in list
    And Reason row should keep the ID it had before
    And Reason row should show the saved Reason Group
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Reason count should be unchanged
    And User should return to Reasons list screen

  @regression @edge @p2
  Scenario: Reopening Edit after discarding a change shows the saved values
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User selects Reason Types "Log Off"
    And User selects Reason Group "Log off"
    And User turns Timeout on
    And User clicks Close "X" button in Reason popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    And Reason Types field should show the saved Reason Types
    And Reason Group field should show the saved Reason Group
    And Timeout should be the saved Timeout
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p1
  Scenario: Edit saves a Stop Trigger of exactly one minute and refuses 00:00:59
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User turns Timeout on
    And User taps the Stop Trigger field
    And User sets the duration wheels to "00:00:59"
    And User saves the duration
    Then the Reason banner should read "Duration should be at least 1 minute"
    And Select Duration should still be displayed
    When User sets the duration wheels to "00:01:00"
    And User saves the duration
    Then Select Duration should be closed
    And Stop Trigger field should show the duration "00:01:00" as "1m"
    When User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    And User verifies Reason appears in list
    When User clicks on the Reason record
    Then "View Reason" popup should be displayed
    And Timeout should be the saved Timeout
    And Stop Trigger field should show the saved Stop Trigger
    When User clicks Close "X" button in Reason popup
    Then Reason popup should be closed
    When User swipes Reason record from right to left
    And User clicks Edit on the swiped Reason record
    Then "Edit Reason" popup should be displayed
    When User turns Timeout off
    And User clicks Save button in Reason popup
    Then the Reason banner should read "Record updated successfully"
    And Reason should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen
