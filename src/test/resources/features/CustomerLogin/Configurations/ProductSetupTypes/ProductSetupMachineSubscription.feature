# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductSetupMachineSubscription.md
@regression @machine-subscription
Feature: Product Setup Type Machine Subscription via Action Menu

  Background:
    Given User is on the "Product Setup Types" list screen
    And User has a Product Setup Type for Machine Subscription


  # ---------- Navigation - long press and Action Menus ----------

  @navigation @p1 @smoke @sanity
  Scenario: Long press a record to open the Action Menus sheet
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Product Setup Types" feature
    Then verify user navigates to "Product Setup Types" list screen
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    Then Action Menus bottom sheet should be displayed
    And Machine Subscription option should be visible in Action Menus
    When User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @navigation @p1 @sanity
  Scenario: Verify every element on the Machine Subscription popup
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And Add Machines label should be visible in Machine Subscription popup
    And Add Machines count should be 0
    And Machine Subscription list should show empty state
    And "+" add machine button should be visible
    And Submit button should be visible in Machine Subscription popup
    And Close "X" button should be visible in Machine Subscription popup
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- The Select Machines sheet ----------

  @regression @navigation @p1 @sanity
  Scenario: Verify every element on the Select Machines sheet
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    And Search machine field should be visible in bottom sheet
    And Select All button should be visible in bottom sheet
    And machines list should be displayed in bottom sheet
    And multi-selection should be enabled in Select Machines bottom sheet
    And Submit button should be visible in Select Machines bottom sheet
    When User dismisses the Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    And Machine Subscription popup should be displayed
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @negative @p1
  Scenario: Submit stays disabled until a machine is ticked
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    And no machines should be selected in bottom sheet
    And Submit button should be disabled in Select Machines bottom sheet
    When User selects one machine from bottom sheet
    Then Submit button should be enabled in Select Machines bottom sheet
    When User dismisses the Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    And Add Machines count should be 0
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Selected count matches the machines that are ticked
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    When User selects multiple machines from bottom sheet
    Then selected count should match the ticked machines
    And Clear link should be visible in bottom sheet
    When User clicks Clear in Select Machines bottom sheet
    Then no machines should be selected in bottom sheet
    And Submit button should be disabled in Select Machines bottom sheet
    When User dismisses the Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Select All ticks every machine and Deselect All clears them
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    And Select All button should be visible in bottom sheet
    When User clicks Select All in Select Machines bottom sheet
    Then all machines should be selected
    And Select All button should now read "Deselect All"
    And Submit button should be enabled in Select Machines bottom sheet
    When User clicks Deselect All in Select Machines bottom sheet
    Then no machines should be selected in bottom sheet
    And Submit button should be disabled in Select Machines bottom sheet
    When User dismisses the Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Search filters the machines and clearing it restores the list
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    And Search machine field should be visible in bottom sheet
    When User searches for a machine in Select Machines bottom sheet
    Then matching machines should be displayed in bottom sheet
    And every machine shown should match the search text
    When User clears the machine search in bottom sheet
    Then the full machine list should be displayed again
    When User dismisses the Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Adding machines ----------

  @regression @navigation @p1 @sanity @e2e
  Scenario: Add a single machine subscription
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And Add Machines count should be 0
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    When User selects one machine from bottom sheet
    And User clicks Submit button in Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    And selected machine should be added to Machine Subscription list
    And Add Machines count should be 1
    And Add Machines count should match the number of machine rows
    And each machine row should show its machine code and name
    And each machine in list should have a delete icon
    When User clicks Submit button in Machine Subscription popup
    Then Machine Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1
  Scenario: Add multiple machine subscriptions
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    When User selects multiple machines from bottom sheet
    And User clicks Submit button in Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    And selected machines should be added to Machine Subscription list
    And Add Machines count should match the number of machine rows
    And every selected machine should be listed in Machine Subscription
    When User clicks Submit button in Machine Subscription popup
    Then Machine Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Select All after a search subscribes exactly the machines it ticked
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And Add Machines count should be 0
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    When User searches one machine by its full name in Select Machines bottom sheet
    Then matching machines should be displayed in bottom sheet
    And every machine shown should match the search text
    When User clicks Select All in Select Machines bottom sheet
    Then all machines should be selected
    And Select All button should now read "Deselect All"
    And selected count should match the ticked machines
    And Submit button should be enabled in Select Machines bottom sheet
    When User notes the ticked machines
    And User clicks Submit button in Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    And selected machines should be added to Machine Subscription list
    And Add Machines count should match the number of machine rows
    And Add Machines count should match the machines that were ticked
    And every selected machine should be listed in Machine Subscription
    When User clicks Submit button in Machine Subscription popup
    Then Machine Subscription should be saved successfully
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And every selected machine should be listed in Machine Subscription
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Add more machines to a record that already has some
    And that Product Setup Type has machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And User notes the current Add Machines count
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    When User selects one machine from bottom sheet
    And User clicks Submit button in Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    And Add Machines count should have grown by 1
    And Add Machines count should match the number of machine rows
    When User clicks Submit button in Machine Subscription popup
    Then Machine Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Subscribed machines persist after save and reopen
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    And User selects multiple machines from bottom sheet
    And User clicks Submit button in Select Machines bottom sheet
    Then selected machines should be added to Machine Subscription list
    And User notes the current Add Machines count
    When User clicks Submit button in Machine Subscription popup
    Then Machine Subscription should be saved successfully
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And Add Machines count should be unchanged
    And every selected machine should be listed in Machine Subscription
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: An already subscribed machine is not offered again by the sheet
    And that Product Setup Type has machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And User notes the subscribed machine names
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    And already subscribed machines should not be listed in bottom sheet
    When User dismisses the Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Removing machines ----------

  @regression @navigation @p1
  Scenario: Delete a single machine from the subscription
    And that Product Setup Type has machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And User notes the current Add Machines count
    When User clicks delete icon on one machine in list
    Then one machine should disappear from the Machine Subscription list
    And Add Machines count should have dropped by 1
    And Add Machines count should match the number of machine rows
    And remaining machines should still be displayed
    When User clicks Submit button in Machine Subscription popup
    Then Machine Subscription should be saved successfully
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And the machine whose delete icon was tapped should no longer be subscribed
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Delete every machine and submit
    And that Product Setup Type has machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User deletes all machines from Machine Subscription list
    Then Machine Subscription list should be empty
    And Add Machines count should be 0
    And Machine Subscription list should show empty state
    When User clicks Submit button in Machine Subscription popup
    Then Machine Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: A deletion persists after save and reopen
    And that Product Setup Type has machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And User notes the current Add Machines count
    When User clicks delete icon on one machine in list
    Then one machine should disappear from the Machine Subscription list
    When User clicks Submit button in Machine Subscription popup
    Then Machine Subscription should be saved successfully
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And Add Machines count should have dropped by 1
    And the machine whose delete icon was tapped should no longer be subscribed
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Discarding changes ----------

  @edge @p1
  Scenario: Closing the popup with unsaved machines asks before discarding them
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    And User selects one machine from bottom sheet
    And User clicks Submit button in Select Machines bottom sheet
    Then selected machine should be added to Machine Subscription list
    And Add Machines count should be 1
    When User clicks Close "X" button in Machine Subscription popup
    Then Confirmation Alert should be displayed
    And confirmation message should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine Subscription popup should be closed
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And Add Machines count should be 0
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @edge @p2
  Scenario: Dismissing the Confirmation Alert leaves the machines in place
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    And User selects one machine from bottom sheet
    And User clicks Submit button in Select Machines bottom sheet
    Then Add Machines count should be 1
    When User clicks Close "X" button in Machine Subscription popup
    Then Confirmation Alert should be displayed
    When User clicks Close "X" button on the confirmation popup
    Then Confirmation Alert should be closed
    And Machine Subscription popup should be displayed
    And Add Machines count should be 1
    When User clicks Close "X" button in Machine Subscription popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @negative @p2
  Scenario: Dismissing the Select Machines sheet adds nothing
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    Then "Select Machines" bottom sheet should be displayed
    When User selects one machine from bottom sheet
    And User dismisses the Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    And Machine Subscription popup should be displayed
    And Add Machines count should be 0
    And Machine Subscription list should show empty state
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Edge cases - repeated taps ----------

  @edge @p3
  Scenario: Rapid "+" clicks open only one Select Machines sheet
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup multiple times quickly
    Then only one "Select Machines" bottom sheet should be displayed
    When User dismisses the Select Machines bottom sheet
    Then "Select Machines" bottom sheet should be closed
    And Machine Subscription popup should be displayed
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @edge @p3
  Scenario: Rapid Submit clicks save the subscription only once
    And that Product Setup Type has no machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    When User clicks "+" button in Machine Subscription popup
    And User selects one machine from bottom sheet
    And User clicks Submit button in Select Machines bottom sheet
    Then selected machine should be added to Machine Subscription list
    When User clicks Submit button in Machine Subscription popup multiple times quickly
    Then Machine Subscription should be saved successfully
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And Add Machines count should be 1
    When User clicks Close "X" button in Machine Subscription popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @appdefect @edge @p3
  Scenario: Rapid delete icon clicks remove the machine only once
    And that Product Setup Type has machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And User notes the current Add Machines count
    When User clicks delete icon multiple times quickly on one machine
    Then that machine should be removed only once from Machine Subscription list
    And Add Machines count should have dropped by 1
    When User clicks Close "X" button in Machine Subscription popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @appdefect @regression @edge @p2
  Scenario: The popup drops the machine whose delete icon was tapped
    And that Product Setup Type has machine subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User long presses on Product Setup Type record
    And User clicks on Machine Subscription option
    Then Machine Subscription popup should be displayed
    And User notes the current Add Machines count
    When User clicks delete icon on one machine in list
    Then the machine whose delete icon was tapped should disappear from the list
    And Add Machines count should have dropped by 1
    When User clicks Close "X" button in Machine Subscription popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Machine Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list
