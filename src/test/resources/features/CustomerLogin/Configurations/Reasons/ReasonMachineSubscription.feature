# Notes for this feature (app facts, defects, history): docs/feature-notes/ReasonMachineSubscription.md
@regression @machine-subscription @reason
Feature: Machine Subscription of a Reason via Configuration Module

  Long press a Reason row, then "Machine Subscription" in Action Menus: "+" adds machines from the Select Machines
  sheet, each row has a remove button, and Submit saves. Each scenario works on the Reason this run created,
  emptied of machines by the Background.
  A save counts as passed only when the app reports "Record updated successfully" and the reopened popup lists
  exactly the saved machines; a discarded change only when it still lists the machines saved before.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Reasons" feature
    And the Reasons an earlier scenario left behind are deleted
    And User has already created a Reason
    And the Reason holds no machine subscription

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Long press a Reason to open Action Menus and dismiss it
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    Then Action Menus should be displayed for the Reason
    And Action Menus should offer "Machine Subscription"
    When User dismisses the Action Menus
    Then Action Menus should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @navigation @p1 @sanity
  Scenario: Open Machine Subscription and verify every element of the empty popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    Then Action Menus should be displayed for the Reason
    When User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Machine Subscription popup should show "Machine Subscription"
    And the Machine Subscription popup should show "Add Machines"
    And the Add Machines count should be 0
    And the Machine Subscription popup should list no machine
    And the Machine Subscription popup should offer the "+" button
    And the Machine Subscription popup should offer the Submit button
    And the Machine Subscription popup should offer the close X
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Reasons list screen

  @regression @navigation @p1 @sanity
  Scenario: Open the Select Machines sheet and verify every element
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    And the Select Machines sheet title should read "Select Machines"
    And the machine search should show the hint "Search Machine"
    And the Select All control should read "Select All"
    And the Select Machines sheet should list machines
    And the sheet Submit should be disabled
    And the Select Machines sheet should not offer Clear
    When User dismisses the Select Machines sheet
    Then Select Machines sheet should be closed
    And Machine Subscription popup should still be displayed
    And the Add Machines count should be 0
    And the Machine Subscription popup should list no machine
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  # ---------- Positive ----------

  @positive @p1 @sanity @e2e
  Scenario: Subscribe one machine to the Reason
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    When User ticks 1 machine in the Select Machines sheet
    Then the Select Machines sheet should count 1 selected
    And the Select Machines sheet title should read "Select Machines / 1 selected"
    And every ticked machine should show a tick
    And the Select Machines sheet should offer Clear
    And the sheet Submit should be enabled
    When User clicks Submit in the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Add Machines count should be 1
    And the Machine Subscription popup should list the saved machines and the ticked machines
    And every machine in the Machine Subscription popup should have a remove button
    When User clicks Submit in the Machine Subscription popup
    Then the Reason banner should read "Success"
    And the Reason banner should read "Record updated successfully"
    And the Machine Subscription should be saved
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 1
    And the Machine Subscription popup should list the saved machines
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @positive @p1
  Scenario: Subscribe two machines to the Reason
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    When User ticks 2 machines in the Select Machines sheet
    Then the Select Machines sheet should count 2 selected
    And the Select Machines sheet title should read "Select Machines / 2 selected"
    And every ticked machine should show a tick
    When User clicks Submit in the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Add Machines count should be 2
    And the Machine Subscription popup should list the saved machines and the ticked machines
    And every machine in the Machine Subscription popup should have a remove button
    When User clicks Submit in the Machine Subscription popup
    Then the Reason banner should read "Success"
    And the Reason banner should read "Record updated successfully"
    And the Machine Subscription should be saved
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 2
    And the Machine Subscription popup should list the saved machines
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @positive @p1
  Scenario: Add a machine to a Reason that already holds one
    Given the Reason holds 1 subscribed machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 1
    And the Machine Subscription popup should list the saved machines
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    When User ticks 1 machine in the Select Machines sheet
    Then the Select Machines sheet should count 1 selected
    When User clicks Submit in the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Add Machines count should be 2
    And the Machine Subscription popup should list the saved machines and the ticked machines
    When User clicks Submit in the Machine Subscription popup
    Then the Reason banner should read "Success"
    And the Reason banner should read "Record updated successfully"
    And the Machine Subscription should be saved
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 2
    And the Machine Subscription popup should list the saved machines
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @positive @p1
  Scenario: Remove one of two machines and save
    Given the Reason holds 2 subscribed machines
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 2
    And the Machine Subscription popup should list the saved machines
    When User removes the first subscribed machine
    Then the removed machine should not be listed in the Machine Subscription popup
    And the Add Machines count should be 1
    And the Machine Subscription popup should list the saved machines but the removed one
    When User clicks Submit in the Machine Subscription popup
    Then the Reason banner should read "Success"
    And the Reason banner should read "Record updated successfully"
    And the Machine Subscription should be saved
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 1
    And the Machine Subscription popup should list the saved machines
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @positive @p2
  Scenario: Search the Select Machines sheet ignoring case and clear the search
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    When User notes the machines the Select Machines sheet lists
    And User searches the Select Machines sheet for "prod"
    Then every machine the Select Machines sheet lists should contain "prod"
    When User searches the Select Machines sheet for "PROD"
    Then every machine the Select Machines sheet lists should contain "prod"
    When User clears the Select Machines search
    Then the Select Machines sheet should list the machines it listed before the search
    When User dismisses the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Add Machines count should be 0
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @positive @p1
  Scenario: Select All after a search ticks only the machines found and saves exactly those
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    When User searches the Select Machines sheet for "prod"
    Then every machine the Select Machines sheet lists should contain "prod"
    When User clicks Select All in the Select Machines sheet
    Then every machine the Select Machines sheet shows should be ticked
    And the Select Machines sheet should count every machine it shows as selected
    And the Select All control should read "Deselect All"
    And the Select Machines sheet should offer Clear
    When User clears the Select Machines search
    Then the Select Machines sheet should count the ticked machines as selected
    And the Select All control should read "Select All"
    When User clicks Submit in the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Machine Subscription popup should list the saved machines and the ticked machines
    When User clicks Submit in the Machine Subscription popup
    Then the Reason banner should read "Success"
    And the Reason banner should read "Record updated successfully"
    And the Machine Subscription should be saved
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Machine Subscription popup should list the saved machines
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @positive @p2
  Scenario: Select All, Deselect All and Clear change the selection without saving it
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    When User clicks Select All in the Select Machines sheet
    Then every machine the Select Machines sheet shows should be ticked
    And the Select All control should read "Deselect All"
    And the Select Machines sheet should offer Clear
    And the sheet Submit should be enabled
    When User clicks Select All in the Select Machines sheet
    Then no machine the Select Machines sheet shows should be ticked
    And the Select All control should read "Select All"
    And the Select Machines sheet title should read "Select Machines"
    And the Select Machines sheet should not offer Clear
    And the sheet Submit should be disabled
    When User clicks Select All in the Select Machines sheet
    Then every machine the Select Machines sheet shows should be ticked
    When User clicks Clear in the Select Machines sheet
    Then no machine the Select Machines sheet shows should be ticked
    And the Select Machines sheet title should read "Select Machines"
    And the Select All control should read "Select All"
    And the sheet Submit should be disabled
    When User dismisses the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Add Machines count should be 0
    And the Machine Subscription popup should list no machine
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  # ---------- Negative ----------

  @regression @negative @p2
  Scenario: The sheet Submit does nothing while no machine is ticked
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    And the sheet Submit should be disabled
    When User clicks Submit in the Select Machines sheet
    Then Select Machines sheet should still be displayed
    And the Select Machines sheet title should read "Select Machines"
    When User dismisses the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Add Machines count should be 0
    And the Machine Subscription popup should list no machine
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @negative @p2
  Scenario: A machine search that matches nothing lists no machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    When User notes the machines the Select Machines sheet lists
    And User searches the Select Machines sheet for "zzzz"
    Then the Select Machines sheet should list no machine
    And the Select Machines sheet title should read "Select Machines / No results found"
    And the sheet Submit should be disabled
    When User clears the Select Machines search
    Then the Select Machines sheet should list the machines it listed before the search
    When User dismisses the Select Machines sheet
    Then Select Machines sheet should be closed
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @negative @p1
  Scenario: Closing with an unsaved machine asks first, and Yes, Exit discards the machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    And User ticks 1 machine in the Select Machines sheet
    And User clicks Submit in the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Add Machines count should be 1
    When User clicks Close X in the Machine Subscription popup
    Then exit Confirmation Alert should be displayed for Reason
    And the Reason Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Machine Subscription popup should be closed
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 0
    And the Machine Subscription popup should list the saved machines
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @negative @p2
  Scenario: Dismissing the Confirmation Alert keeps the unsaved machine in the popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    And User ticks 1 machine in the Select Machines sheet
    And User clicks Submit in the Select Machines sheet
    Then Select Machines sheet should be closed
    When User clicks Close X in the Machine Subscription popup
    Then exit Confirmation Alert should be displayed for Reason
    When User dismisses the Reason Confirmation Alert
    Then the Reason Confirmation Alert should be closed
    And Machine Subscription popup should still be displayed
    And the Add Machines count should be 1
    And the Machine Subscription popup should list the saved machines and the ticked machines
    When User clicks Close X in the Machine Subscription popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @negative @p2
  Scenario: Dismissing the Select Machines sheet adds none of the ticked machines
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    And User ticks 2 machines in the Select Machines sheet
    Then the Select Machines sheet should count 2 selected
    When User dismisses the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Add Machines count should be 0
    And the Machine Subscription popup should list no machine
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @negative @p2
  Scenario: A machine removed without saving is still subscribed
    Given the Reason holds 1 subscribed machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User removes the first subscribed machine
    Then the removed machine should not be listed in the Machine Subscription popup
    And the Add Machines count should be 0
    When User clicks Close X in the Machine Subscription popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Machine Subscription popup should be closed
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 1
    And the Machine Subscription popup should list the saved machines
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  # ---------- Edge cases ----------

  @regression @edge @p3
  Scenario: Rapid Submit clicks save the subscription once
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    And User ticks 1 machine in the Select Machines sheet
    And User clicks Submit in the Select Machines sheet
    Then Select Machines sheet should be closed
    When User clicks Submit multiple times in the Machine Subscription popup
    Then the Reason banner should read "Record updated successfully"
    And the Machine Subscription should be saved
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 1
    And the Machine Subscription popup should list the saved machines
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @edge @p2
  Scenario: The Select Machines sheet leaves out the machines the Reason already holds
    Given the Reason holds 2 subscribed machines
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    Then Select Machines sheet should be displayed
    And the Select Machines sheet should not offer the saved machines
    When User dismisses the Select Machines sheet
    Then Select Machines sheet should be closed
    And the Add Machines count should be 2
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @appdefect @edge @p3
  Scenario: After a machine is removed, each remaining machine's remove button names that machine
    Given the Reason holds 2 subscribed machines
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And every machine in the Machine Subscription popup should have a remove button
    When User removes the first subscribed machine
    Then the removed machine should not be listed in the Machine Subscription popup
    And every machine in the Machine Subscription popup should have a remove button
    When User clicks Close X in the Machine Subscription popup
    Then exit Confirmation Alert should be displayed for Reason
    When User clicks "Yes, Exit" on the Reason Confirmation Alert
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @edge @p1
  Scenario: Deleting a subscribed Reason says its machines will be unsubscribed, and its Delete Pending row offers nothing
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
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    When User clicks the "+" in the Machine Subscription popup
    And User ticks 1 machine in the Select Machines sheet
    And User clicks Submit in the Select Machines sheet
    Then Select Machines sheet should be closed
    When User clicks Submit in the Machine Subscription popup
    Then the Reason banner should read "Record updated successfully"
    And the Machine Subscription should be saved
    When User swipes Reason record from right to left
    And User clicks Delete on the swiped Reason record
    Then Delete Confirmation should be displayed for Reason
    When User confirms the Reason delete
    Then Review Deletion should be displayed for the Reason
    And the Review Deletion should say the Reason can be deleted and its machines unsubscribed
    And the Review Deletion should show the heading "Deletion impact" with "Deleting this reason will also apply the following changes."
    And the Review Deletion should list the impact "1 machine(s) subscribe to this reason and will be unsubscribed when it is deleted."
    When User confirms the Review Deletion
    Then the Reason banner should read "Success"
    And the Reason banner should read "Deletion queued for processing"
    And the deleted Reason should be listed as "Delete Pending"
    When User clicks on the deleted Reason record
    Then the Reason banner should read "Delete Pending"
    And the Reason banner should read "You'll be notified once this reason is deleted."
    And no Reason popup should open
    When User swipes the deleted Reason record from right to left
    Then neither Edit nor Delete should be offered on the deleted Reason row
    When User long presses the deleted Reason record
    Then Action Menus should not be displayed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario: Submit on an empty subscription saves zero machines
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 0
    When User clicks Submit in the Machine Subscription popup
    Then the Reason banner should read "Success"
    And the Reason banner should read "Record updated successfully"
    And the Machine Subscription should be saved
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 0
    And the Machine Subscription popup should list no machine
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen

  @regression @bva @p1
  Scenario: Removing the last machine and saving leaves the subscription empty
    Given the Reason holds 1 subscribed machine
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Reason Name
    And User waits for search results to load
    Then system should display matching Reasons
    And User verifies Reason appears in list
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 1
    When User removes every subscribed machine
    Then the Add Machines count should be 0
    And the Machine Subscription popup should list no machine
    When User clicks Submit in the Machine Subscription popup
    Then the Reason banner should read "Success"
    And the Reason banner should read "Record updated successfully"
    And the Machine Subscription should be saved
    When User long presses the Reason record
    And User clicks Machine Subscription in the Action Menus
    Then Machine Subscription popup should be displayed
    And the Add Machines count should be 0
    And the Machine Subscription popup should list no machine
    When User clicks Close X in the Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And User should return to Reasons list screen
