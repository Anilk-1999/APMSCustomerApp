# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductScrapSubscription.md
@regression @scrap-subscription
Feature: Product Scrap Subscription via Action Menu

  Background:
    Given User is on the "Products" list screen
    And User has a Product for Scrap Subscription


  # ---------- Navigation - search, long press and Action Menus ----------

  @navigation @p1 @sanity
  Scenario: Search Product and long press to open Action Menus bottom sheet
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Products" feature
    Then verify user navigates to "Products" list screen
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    And Machine & PPP Subscription option should be visible in Action Menus
    And Scrap Subscription option should be visible in Action Menus
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @navigation @p1 @sanity
  Scenario: Open Scrap Subscription popup and verify every element
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And Add Scraps label should be visible in Scrap Subscription popup
    And Add Scraps count should be 0
    And HMI note should be displayed in Scrap Subscription popup
    And Scrap Subscription list should show empty state
    And "+" add scrap button should be visible
    And Submit button should be visible in Scrap Subscription popup
    And Close "X" button should be visible in Scrap Subscription popup
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Add scraps ----------

  @regression @navigation @p1 @sanity @e2e
  Scenario: Add a single scrap subscription
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And Add Scraps count should be 0
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    When User selects one scrap from bottom sheet
    And User clicks Submit button in Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    And selected scrap should be added to Scrap Subscription list
    And Add Scraps count should be 1
    And Add Scraps count should match the number of scrap rows
    And each scrap row should show its scrap code, name and type
    And each scrap in list should have a delete icon
    When User clicks Submit button in Scrap Subscription popup
    Then Scrap Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p1 @sanity
  Scenario: Add multiple scrap subscriptions
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    When User selects multiple scraps from bottom sheet
    And User clicks Submit button in Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    And selected scraps should be added to Scrap Subscription list
    And Add Scraps count should match the number of scrap rows
    And every selected scrap should be listed in Scrap Subscription
    And each scrap in list should have a delete icon
    When User clicks Submit button in Scrap Subscription popup
    Then Scrap Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Add more scraps to a Product that already has some
    And that Product has scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And User notes the current Add Scraps count
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    When User selects one scrap from bottom sheet
    And User clicks Submit button in Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    And Add Scraps count should have grown by 1
    And Add Scraps count should match the number of scrap rows
    When User clicks Submit button in Scrap Subscription popup
    Then Scrap Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Subscribed scraps persist after save and reopen
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    And User selects multiple scraps from bottom sheet
    And User clicks Submit button in Select Scraps bottom sheet
    Then selected scraps should be added to Scrap Subscription list
    And User notes the current Add Scraps count
    When User clicks Submit button in Scrap Subscription popup
    Then Scrap Subscription should be saved successfully
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And Add Scraps count should be unchanged
    And every selected scrap should be listed in Scrap Subscription
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: An already subscribed scrap is not offered again by the sheet
    And that Product has scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And User notes the subscribed scrap codes
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    And already subscribed scraps should not be listed in bottom sheet
    And no scraps should be selected in bottom sheet
    When User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    And Scrap Subscription popup should be displayed
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Select Scraps bottom sheet ----------

  @regression @navigation @p2
  Scenario: Verify Select Scraps bottom sheet elements
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    And Search scrap field should be visible in bottom sheet
    And Select All button should be visible in bottom sheet
    And scraps list should be displayed in bottom sheet
    And every scrap tile should show its scrap code, name and type
    And multi-selection should be enabled in Select Scraps bottom sheet
    And Submit button should be visible in Select Scraps bottom sheet
    When User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p1
  Scenario: Submit stays disabled until a scrap is ticked
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    And no scraps should be selected in bottom sheet
    And Submit button should be disabled in Select Scraps bottom sheet
    When User selects one scrap from bottom sheet
    Then Submit button should be enabled in Select Scraps bottom sheet
    When User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    And Add Scraps count should be 0
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Selected count matches the scraps that are ticked
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    When User selects multiple scraps from bottom sheet
    Then selected count should match the ticked scraps
    And Clear link should be visible in bottom sheet
    When User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Clear resets the selection in the Select Scraps bottom sheet
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    When User selects multiple scraps from bottom sheet
    Then selected count should match the ticked scraps
    When User clicks Clear in Select Scraps bottom sheet
    Then no scraps should be selected in bottom sheet
    And Submit button should be disabled in Select Scraps bottom sheet
    When User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Select All ticks every scrap and Deselect All clears them
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    And Select All button should be visible in bottom sheet
    When User clicks Select All in Select Scraps bottom sheet
    Then all scraps should be selected
    And Select All button should now read "Deselect All"
    And Submit button should be enabled in Select Scraps bottom sheet
    When User clicks Deselect All in Select Scraps bottom sheet
    Then no scraps should be selected in bottom sheet
    And Submit button should be disabled in Select Scraps bottom sheet
    When User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Search filters the scraps and clearing it restores the list
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    And Search scrap field should be visible in bottom sheet
    And User notes the number of scraps in bottom sheet
    When User searches for a scrap in Select Scraps bottom sheet
    Then matching scraps should be displayed in bottom sheet
    And every scrap shown should match the search text
    When User clears the scrap search in bottom sheet
    Then the full scrap list should be displayed again
    When User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: A scrap can be picked from the filtered search results
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    When User searches for a scrap in Select Scraps bottom sheet
    Then matching scraps should be displayed in bottom sheet
    When User selects one scrap from bottom sheet
    And User clicks Submit button in Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    And selected scrap should be added to Scrap Subscription list
    And Add Scraps count should be 1
    When User clicks Submit button in Scrap Subscription popup
    Then Scrap Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Delete scraps ----------

  @regression @navigation @p1
  Scenario: Delete a single scrap from Scrap Subscription
    And that Product has scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And User notes the current Add Scraps count
    When User clicks delete icon on one scrap in list
    Then that scrap should be removed from Scrap Subscription list
    And Add Scraps count should have dropped by 1
    And Add Scraps count should match the number of scrap rows
    And remaining scraps should still be displayed
    When User clicks Submit button in Scrap Subscription popup
    Then Scrap Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Delete every scrap and submit
    And that Product has scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User deletes all scraps from Scrap Subscription list
    Then Scrap Subscription list should be empty
    And Add Scraps count should be 0
    And Scrap Subscription list should show empty state
    When User clicks Submit button in Scrap Subscription popup
    Then Scrap Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: A scrap removed but not yet submitted is not offered again
    And that Product has scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And User notes the current Add Scraps count
    When User clicks delete icon on one scrap in list
    Then that scrap should be removed from Scrap Subscription list
    And Add Scraps count should have dropped by 1
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    And the removed scrap should not be offered in bottom sheet
    When User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    And Add Scraps count should have dropped by 1
    When User clicks Submit button in Scrap Subscription popup
    Then Scrap Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @appdefect @regression @navigation @p1 @sanity
  Scenario: The scrap whose delete icon is tapped is the one removed
    And that Product has scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And User notes the current Add Scraps count
    When User clicks delete icon on one scrap in list
    Then the scrap whose delete icon was tapped should be the one removed
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @appdefect @regression @navigation @p2
  Scenario: A deletion persists after save and reopen
    And that Product has scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And User notes the current Add Scraps count
    When User clicks delete icon on one scrap in list
    Then that scrap should be removed from Scrap Subscription list
    When User clicks Submit button in Scrap Subscription popup
    Then Scrap Subscription should be saved successfully
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And Add Scraps count should have dropped by 1
    And the deleted scrap should not be listed in Scrap Subscription
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Discarding changes ----------

  @appdefect @edge @p2
  Scenario: Closing the popup without submitting discards the added scraps
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    And User selects one scrap from bottom sheet
    And User clicks Submit button in Select Scraps bottom sheet
    Then selected scrap should be added to Scrap Subscription list
    And Add Scraps count should be 1
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And Add Scraps count should be 0
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Dismissing the Select Scraps bottom sheet adds nothing
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    Then "Select Scraps" bottom sheet should be displayed
    When User selects one scrap from bottom sheet
    And User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    And Scrap Subscription popup should be displayed
    And Add Scraps count should be 0
    And Scrap Subscription list should show empty state
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Edge cases - repeated taps ----------

  @edge @p3
  Scenario: Rapid "+" clicks open only one Select Scraps bottom sheet
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup multiple times quickly
    Then only one "Select Scraps" bottom sheet should be displayed
    When User dismisses the Select Scraps bottom sheet
    Then "Select Scraps" bottom sheet should be closed
    And Scrap Subscription popup should be displayed
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @edge @p3
  Scenario: Rapid Submit clicks save the subscription only once
    And that Product has no scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User clicks "+" button in Scrap Subscription popup
    And User selects one scrap from bottom sheet
    And User clicks Submit button in Select Scraps bottom sheet
    Then selected scrap should be added to Scrap Subscription list
    When User clicks Submit button in Scrap Subscription popup multiple times quickly
    Then system should prevent duplicate Scrap Subscription save
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And Add Scraps count should be 1
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @edge @p3
  Scenario: Rapid delete icon clicks remove the scrap only once
    And that Product has scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    And User notes the current Add Scraps count
    When User clicks delete icon multiple times quickly on one scrap
    Then that scrap should be removed only once from Scrap Subscription list
    And Add Scraps count should have dropped by 1
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- App gap - kept visible, excluded from runs ----------

  @appfieldmissing @regression @edge @p2
  Scenario: Toggle a subscribed scrap enable state
    And that Product has scrap subscriptions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User long presses on Product record
    Then Action Menus bottom sheet should be displayed
    When User clicks on Scrap Subscription option
    Then Scrap Subscription popup should be displayed
    When User toggles the first subscribed scrap
    Then scrap enable state should change
    When User clicks Close "X" button in Scrap Subscription popup
    Then Scrap Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list
