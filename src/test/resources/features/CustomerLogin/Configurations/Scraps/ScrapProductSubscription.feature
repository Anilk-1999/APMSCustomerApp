# Notes for this feature (app facts, defects, history): docs/feature-notes/ScrapProductSubscription.md
@regression @product-subscription
Feature: Scrap Product Subscription via Action Menu

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Scraps" feature
    And User has a Scrap for Product Subscription


  # ---------- Navigation - long press and Action Menus ----------

  @navigation @p1 @sanity
  Scenario: Long press a Scrap to open the Action Menus sheet
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being subscribed
    And User waits for search results to load
    Then system should display matching Scrap results
    When User long presses on the Scrap record
    Then Action Menus bottom sheet should be displayed
    And Product Subscription option should be visible in Action Menus
    And Action Menus should offer exactly 1 option
    When User dismisses the Action Menus sheet
    Then Action Menus bottom sheet should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @navigation @p2
  Scenario: Dismissing the Action Menus sheet leaves the list untouched
    When User notes the Scraps count
    And User opens the Action Menus for the Scrap being subscribed
    Then Action Menus bottom sheet should be displayed
    When User dismisses the Action Menus sheet
    Then Action Menus bottom sheet should be closed
    And Scraps list should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scraps count should be unchanged


  # ---------- UI validation - popup and sheet ----------

  @positive @p1 @sanity
  Scenario: Open the Product Subscription popup and the Select Products sheet and verify every control
    When User opens the Action Menus for the Scrap being subscribed
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Subscription option
    Then Product Subscription popup should be displayed
    And Product Subscription header note should read "Note: If enabled, scrap entry is mandatory on the HMI."
    And "+" add product button should be visible in Product Subscription popup
    And Submit button should be visible in Product Subscription popup
    And Close "X" button should be visible in Product Subscription popup
    And subscribed product count should be 0
    And Product Subscription list should show no products
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And product search field should be visible in Select Products sheet
    And Select All button should be visible in Select Products sheet
    And Submit button should be visible in Select Products sheet
    And at least one product tile should be listed in Select Products sheet
    And every product tile should carry a product code starting with "#PSA"
    And every product tile should carry a product name
    And no product should be ticked in Select Products sheet
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And Product Subscription popup should remain open
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Positive - add products ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Subscribe a single product
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    Then Select Products sheet title should read "1 selected"
    When User clicks Submit button in Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And Product Subscription popup should be displayed
    And subscribed product count should be 1
    And the ticked product should be listed in Product Subscription popup
    And every subscribed row should have a remove button naming its product
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    And the ticked product should be listed in Product Subscription popup
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1 @sanity
  Scenario: Subscribe two products at once
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And User notes the subscribed product count
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 2 products in Select Products sheet
    Then Select Products sheet title should read "2 selected"
    When User clicks Submit button in Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And subscribed product count should have grown by 2
    And every ticked product should be listed in Product Subscription popup
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should have grown by 2
    And every ticked product should be listed in Product Subscription popup
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Subscribe more products in a second visit
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should be 1
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should be 2
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: An already-subscribed product is no longer offered in the sheet
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And User notes the products offered in Select Products sheet
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should be 1
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    And User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And the subscribed product should not be offered in Select Products sheet
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    When User clicks Close "X" button in Product Subscription popup
    Then no Confirmation Alert should be displayed for Scrap
    And Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  @regression @positive @p1
  Scenario: A removed product is offered again only once the removal is saved
    When User has subscribed 1 product to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    When User notes the product on the first subscribed row
    And User clicks the remove button on the first subscribed row
    Then subscribed product count should be 0
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And the product that was just removed should not be offered in Select Products sheet
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And the product that was just removed should be offered in Select Products sheet
    When User ticks the product that was just removed
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should be 1
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Subscribe a searched set, remove them all, then subscribe them again
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And User notes the products offered in Select Products sheet
    When User searches the Select Products sheet for the first offered product
    Then every product tile listed should match the searched text
    And User notes how many product tiles the search left
    When User clicks Select All in Select Products sheet
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should equal the number of tiles the search left
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should equal the number of tiles the search left
    When User removes every subscribed product
    Then subscribed product count should be 0
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    And User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And every product that was offered before should be offered again
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Select All after a search ticks only the products the search showed
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And User notes the products offered in Select Products sheet
    When User searches the Select Products sheet for the first offered product
    Then every product tile listed should match the searched text
    And User notes how many product tiles the search left
    When User clicks Select All in Select Products sheet
    Then Select Products sheet title should report the searched products as selected
    When User clicks Submit button in Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And subscribed product count should equal the number of tiles the search left
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Subscribe the product that the search found
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And User notes the products offered in Select Products sheet
    When User searches the Select Products sheet for the first offered product
    Then every product tile listed should match the searched text
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should be 1
    And the ticked product should be listed in Product Subscription popup
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Two Scraps keep their own subscriptions
    When User has subscribed 1 product to the Scrap
    And User creates a second Scrap for Product Subscription
    And User opens the Product Subscription popup for the second Scrap
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    And Product Subscription list should show no products
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    And User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Positive - remove products ----------

  @regression @positive @p1
  Scenario: Remove a subscribed product
    When User has subscribed 2 products to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    When User notes the product on the first subscribed row
    And User clicks the remove button on the first subscribed row
    Then subscribed product count should be 1
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    And that product should no longer be listed in Product Subscription popup
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Remove every subscribed product
    When User has subscribed 2 products to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    When User removes every subscribed product
    Then subscribed product count should be 0
    And Product Subscription list should show no products
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    And Product Subscription list should show no products
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @appdefect @regression @positive @p1 @sanity
  Scenario: The remove button takes off the row it names
    When User has subscribed 2 products to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And User notes every subscribed product
    When User clicks the remove button for the second subscribed product
    Then the second subscribed product should no longer be listed
    And the first subscribed product should still be listed
    And subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: The save takes off the product whose remove button was tapped
    When User has subscribed 2 products to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    When User notes the product on the first subscribed row
    And User clicks the remove button on the first subscribed row
    Then subscribed product count should be 1
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    And that product should no longer be listed in Product Subscription popup
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: A removal that is not submitted is not saved
    When User has subscribed 2 products to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    When User clicks the remove button on the first subscribed row
    Then subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Product Subscription popup should be closed
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Select Products - search, Select All, Clear ----------

  @regression @navigation @p1
  Scenario: Search for a product inside the Select Products sheet
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And User notes the products offered in Select Products sheet
    When User searches the Select Products sheet for the first offered product
    Then every product tile listed should match the searched text
    When User clears the Select Products search field
    Then every offered product should be listed again
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @navigation @p2
  Scenario: Searching the Select Products sheet for something that is not there
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User searches the Select Products sheet for "ZZZnotaproductZZZ"
    Then no product tile should be listed in Select Products sheet
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And at least one product tile should be listed in Select Products sheet
    And no product should be ticked in Select Products sheet
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @navigation @p1
  Scenario: Select All ticks the whole sheet and Clear puts it back
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And no product should be ticked in Select Products sheet
    When User clicks Select All in Select Products sheet
    Then every product the sheet offers should be reported as selected
    And Clear button should be visible in Select Products sheet
    When User clicks Clear in Select Products sheet
    Then no product should be ticked in Select Products sheet
    And Select Products sheet title should read "Select Products"
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And subscribed product count should be 0
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @navigation @p1
  Scenario: Clear unticks everything that Select All ticked
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User clicks Select All in Select Products sheet
    Then Clear button should be visible in Select Products sheet
    When User clicks Clear in Select Products sheet
    Then no product should be ticked in Select Products sheet
    And Select Products sheet title should read "Select Products"
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And subscribed product count should be 0
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @navigation @p2
  Scenario: Ticking a product twice unticks it
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    Then Select Products sheet title should read "1 selected"
    When User ticks that same product again
    Then no product should be ticked in Select Products sheet
    And Select Products sheet title should read "Select Products"
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And subscribed product count should be 0
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Submitting the Select Products sheet with nothing ticked adds nothing
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And no product should be ticked in Select Products sheet
    When User clicks Submit button in Select Products sheet with nothing ticked
    Then "Select Products" bottom sheet should remain open
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And subscribed product count should be 0
    And Product Subscription list should show no products
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @negative @p2
  Scenario: Submitting the popup with nothing subscribed saves an empty subscription
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    And Product Subscription list should show no products
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  @regression @negative @p2
  Scenario: Submitting the sheet with a search active but nothing ticked adds nothing
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And User notes the products offered in Select Products sheet
    When User searches the Select Products sheet for the first offered product
    Then every product tile listed should match the searched text
    And no product should be ticked in Select Products sheet
    When User clicks Submit button in Select Products sheet with nothing ticked
    Then "Select Products" bottom sheet should remain open
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And subscribed product count should be 0
    And Product Subscription list should show no products
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @negative @p1
  Scenario: Removing every product without submitting keeps the saved subscription
    When User has subscribed 2 products to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    When User removes every subscribed product
    Then subscribed product count should be 0
    When User clicks Close "X" button in Product Subscription popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Product Subscription popup should be closed
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @negative @p2
  Scenario: A product cannot be subscribed twice
    When User has subscribed 1 product to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    When User notes the product on the first subscribed row
    And User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And the subscribed product should not be offered in Select Products sheet
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And subscribed product count should be 1
    And that product should be listed exactly once in Product Subscription popup
    When User clicks Close "X" button in Product Subscription popup
    Then no Confirmation Alert should be displayed for Scrap
    And Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Edge cases ----------

  @appdefect @regression @edge @p1 @sanity
  Scenario: Closing the popup with unsaved products asks before discarding them
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Confirmation Alert should be displayed
    And confirmation message should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Product Subscription popup should be closed
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 0
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @appdefect @regression @edge @p2
  Scenario: Dismissing the Confirmation Alert keeps the unsaved products
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Confirmation Alert should be displayed
    When User dismisses the Confirmation Alert
    Then Confirmation Alert should be closed
    And Product Subscription popup should remain open
    And subscribed product count should be 1
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Closing an untouched Product Subscription popup asks nothing
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks Close "X" button in Product Subscription popup
    Then no Confirmation Alert should be displayed for Scrap
    And Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Dismissing the Select Products sheet keeps what was already in the popup
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should be 1
    When User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    And User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And Product Subscription popup should remain open
    And subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p2
  Scenario: Rapid "+" clicks open only one Select Products sheet
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button multiple times quickly
    Then only one "Select Products" bottom sheet should be displayed
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And Product Subscription popup should remain open
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p2
  Scenario: Rapid Submit clicks save the subscription only once
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    Then subscribed product count should be 1
    When User clicks Submit button in Product Subscription popup multiple times quickly
    Then Product Subscription should be saved successfully
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p3
  Scenario: Rapid remove clicks take the product off only once
    When User has subscribed 2 products to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    When User clicks the remove button on the first subscribed row multiple times quickly
    Then subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p3
  Scenario: The subscription survives leaving the module and coming back
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    And User clicks Submit button in Select Products sheet
    And User clicks Submit button in Product Subscription popup
    Then Product Subscription should be saved successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on profile icon
    And User clicks on "Configurations" section
    And User clicks on "Scraps" feature
    Then Scraps list should be displayed
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: A long press on one Scrap opens the Action Menus for that Scrap only
    When User clicks search close X button
    Then search field should be closed
    And Scraps list should be displayed
    When User long presses on the first Scrap row
    Then Action Menus bottom sheet should be displayed
    When User dismisses the Action Menus sheet
    Then Action Menus bottom sheet should be closed
    When User long presses on the second Scrap row
    Then Action Menus bottom sheet should be displayed
    When User clicks on Product Subscription option
    Then Product Subscription popup should be displayed
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    And Scraps list should be displayed

  @regression @edge @p2
  Scenario: Swiping a row reveals Edit and Delete, not the Action Menus
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being subscribed
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes the Scrap row right to left
    Then Edit button should be visible on the Scrap row
    And Delete button should be visible on the Scrap row
    And Action Menus bottom sheet should not be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Reopening the Select Products sheet keeps nothing ticked
    When User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    When User ticks 1 product in Select Products sheet
    Then Select Products sheet title should read "1 selected"
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    And subscribed product count should be 0
    When User clicks "+" button in Product Subscription popup
    Then "Select Products" bottom sheet should be displayed
    And no product should be ticked in Select Products sheet
    And Select Products sheet title should read "Select Products"
    When User dismisses the Select Products sheet
    Then "Select Products" bottom sheet should be closed
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: The subscribed count on the header matches the rows listed
    When User has subscribed 2 products to the Scrap
    And User opens the Product Subscription popup for the Scrap being subscribed
    Then Product Subscription popup should be displayed
    And subscribed product count should be 2
    And the subscribed product count should match the number of rows listed
    And every subscribed row should have a remove button naming its product
    And every subscribed row should carry a product code starting with "#PSA"
    When User clicks the remove button on the first subscribed row
    Then subscribed product count should be 1
    And the subscribed product count should match the number of rows listed
    When User clicks Close "X" button in Product Subscription popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
