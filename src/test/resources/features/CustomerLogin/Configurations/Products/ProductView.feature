# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductView.md
@regression @view
Feature: View Product Details from Products List

  Background:
    Given User is on the "Products" list screen


  # ---------- Open - search, tap the record, every field is shown ----------

  @navigation @p1 @sanity @e2e
  Scenario: Search and open View Product popup and verify every field
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Products" feature
    Then verify user navigates to "Products" list screen
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User clicks on the Product record
    Then "View Product" popup should be displayed
    And Product Name field should be visible
    And Product Code field should be visible
    And Product Group dropdown should be visible
    And Description field should be visible
    And Product UOM dropdown should be visible
    And Conversion Value field should be visible
    And Latest Conversion Value field should be pre-filled and read-only
    And Conversion UOM dropdown should be visible
    When User clicks Close "X" button
    Then "View Product" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Read-only - nothing on this screen can be changed ----------

  @regression @navigation @p1 @sanity
  Scenario: Nothing in View Product can be changed
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User clicks on the Product record
    Then "View Product" popup should be displayed
    And Product Name field should not be editable
    And Product Code field should not be editable
    And Description field should not be editable
    And Conversion Value field should not be editable
    And Latest Conversion Value field should be pre-filled and read-only
    And Product Group field should not be editable
    And Product UOM field should not be editable
    And Conversion UOM field should not be editable
    And Save button should not be visible
    And Submit button should not be visible
    And Product image edit pencil should not be visible
    When User clicks Close "X" button
    Then no Confirmation Alert should appear
    And "View Product" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Data accuracy - the values belong to this Product ----------

  @regression @navigation @p1 @sanity
  Scenario: Displayed values match the Product that was created
    And User has already created a Product with all fields filled
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User clicks on the Product record
    Then "View Product" popup should be displayed
    And Product Name shown should match the created Product Name
    And Product Code shown should match the created Product Code
    And Product Group shown should match the selected Product Group
    And Description shown should match the created Description
    And Product UOM shown should match the selected Product UOM
    And Conversion Value shown should match the created Conversion Value
    And Conversion UOM shown should match the selected Conversion UOM
    When User scrolls View Product popup to the bottom
    Then subscribed Raw Material should be listed in View Product popup
    And subscribed Machine should be listed in View Product popup
    When User clicks Close "X" button
    Then "View Product" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Sections - listed, but with no way to add or remove ----------

  @regression @navigation @p1 @sanity
  Scenario: Subscribed sections are listed without add or delete controls
    And User has already created a Product with a Raw Material
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User clicks on the Product record
    Then "View Product" popup should be displayed
    When User scrolls View Product popup to the bottom
    Then Raw Materials section should be visible
    And Machine Subscription section should be visible
    And Upload PDF section should be visible
    And Raw Materials rows should be listed in View Product popup
    And Raw Materials section should have no "+" button
    And Machine Subscription section should have no "+" button
    And no section row should have a delete icon
    And Duplicate button should be visible
    When User clicks Close "X" button
    Then "View Product" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Duplicate - the only action the screen offers ----------

  @regression @navigation @p1
  Scenario: Duplicate opens the Add New Product popup prefilled
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User clicks on the Product record
    Then "View Product" popup should be displayed
    When User clicks Duplicate button in View Product popup
    Then "Add New Product" popup should be displayed
    And Product Name field should be pre-filled from the duplicated Product
    When User clears Product Name field
    And User enters valid Product Name
    And User clicks Submit button
    Then Product should be created successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list
