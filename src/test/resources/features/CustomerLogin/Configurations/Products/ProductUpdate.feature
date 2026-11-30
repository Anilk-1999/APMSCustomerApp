# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductUpdate.md
@regression @update
Feature: Update Product via Swipe Action from Products List

  Background:
    Given User is on the "Products" list screen


  # ---------- Navigation - search, swipe and Edit ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Product popup and verify every field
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
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Product ID should be visible and non-editable
    And Product image with edit pencil should be visible in Edit Product popup
    And Product Name field should be pre-filled and editable
    And Product Code field should be pre-filled and editable
    And Product Group dropdown should be pre-filled and editable
    And Description field should be pre-filled and editable
    And Product UOM dropdown should be pre-filled and read-only
    And Conversion Value field should be pre-filled and read-only
    And Latest Conversion Value field should be pre-filled and read-only
    And Conversion UOM dropdown should be pre-filled and read-only
    And Raw Materials section with "+" button should be visible
    And Machine Subscription section with "+" button should be visible
    And Upload PDF section should be visible
    And Save button should be visible in Edit Product popup
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Swiping a Product record reveals Edit, Delete and Duplicate
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    And Delete option should be visible
    And Duplicate option should be visible
    When User swipes Product record from left to right
    Then row actions should be hidden
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Rapid swipes on a Product record reveal the actions once
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left multiple times quickly
    Then Edit option should be visible
    And only one set of row actions should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Duplicate on the swiped row opens Add New Product prefilled
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Duplicate option should be visible
    When User clicks on Duplicate button
    Then "Add New Product" popup should be displayed
    And Product Name field should be pre-filled from the duplicated Product
    When User clicks Close "X" button
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Positive - the four editable fields ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Update Product Name and verify it persists
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Name field
    And User enters updated Product Name
    Then Product Name field should hold the updated value
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And updated Product Name should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p1 @sanity
  Scenario: Update Product Code and verify it persists
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Code field
    And User enters updated Product Code
    Then Product Code field should hold the updated value
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Product Code field should hold the updated value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p1 @sanity
  Scenario: Change Product Group and verify it persists
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User selects a different Product Group from dropdown
    Then Product Group should show the newly selected value
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Product Group should show the newly selected value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Update Description and verify it persists
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Description field
    And User enters updated Description
    Then Description field should hold the updated value
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Description field should hold the updated value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p1
  Scenario: Update every editable field in one save
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Name field
    And User enters updated Product Name
    Then Product Name field should hold the updated value
    When User clears Product Code field
    And User enters updated Product Code
    Then Product Code field should hold the updated value
    When User selects a different Product Group from dropdown
    Then Product Group should show the newly selected value
    When User clears Description field
    And User enters updated Description
    Then Description field should hold the updated value
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Product Name field should hold the updated value
    And Product Code field should hold the updated value
    And Description field should hold the updated value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Product Name with leading and trailing spaces is trimmed on save
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Name field
    And User enters Product Name with leading and trailing spaces
    And User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And Product name in list should have no leading or trailing spaces
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Save Edit Product without making any change
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clicks Save button
    Then Edit Product popup should be closed
    And only one Product should exist with that name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Read-only fields - units cannot be changed after creation ----------

  @regression @positive @p1
  Scenario: Product UOM cannot be changed from Edit Product
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Product UOM dropdown should be pre-filled and read-only
    When User taps on Product UOM dropdown
    Then no dropdown options should be displayed
    And Product UOM should still show its original value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p1
  Scenario: Conversion UOM cannot be changed from Edit Product
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Conversion UOM dropdown should be pre-filled and read-only
    When User taps on Conversion UOM dropdown
    Then no dropdown options should be displayed
    And Conversion UOM should still show its original value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p1
  Scenario: Conversion Value cannot be edited from Edit Product
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Conversion Value field should be pre-filled and read-only
    When User attempts to type into Conversion Value field
    Then Conversion Value should still show its original value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Latest Conversion Value is shown and read-only
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Latest Conversion Value field should be pre-filled and read-only
    When User attempts to type into Latest Conversion Value field
    Then Latest Conversion Value should still show its original value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Product ID is shown and non-editable
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Product ID should be visible and non-editable
    And Product ID should start with "#PSA"
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Raw Materials ----------

  @regression @positive @p1
  Scenario: Add a Raw Material to an existing Product
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User notes the current Raw Material count
    And User clicks Raw Materials "+" button
    Then "Raw Material List" bottom sheet should be displayed
    When User selects multiple raw materials
    And User clicks Submit in Raw Material bottom sheet
    Then selected raw materials should be added to product
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Raw Material count should have increased
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p1
  Scenario: Remove a Raw Material using its delete icon
    And User has already created a Product with a Raw Material
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User notes the current Raw Material count
    Then each Raw Material row should have a delete icon
    When User clicks delete icon on the first Raw Material row
    Then Raw Material count should have decreased by one
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Raw Material count should have decreased by one
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Removing every Raw Material leaves the section empty
    And User has already created a Product with a Raw Material
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User removes every Raw Material row
    Then Raw Materials section should be empty
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Raw Materials section should be empty
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Raw Material sheet dismissed without submitting adds nothing
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User notes the current Raw Material count
    And User clicks Raw Materials "+" button
    Then "Raw Material List" bottom sheet should be displayed
    When User dismisses the bottom sheet
    Then Raw Material count should be unchanged
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Machine Subscription ----------

  @regression @positive @p1
  Scenario: Add a Machine Subscription to an existing Product
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User notes the current Machine count
    And User clicks Machine Subscription "+" button
    Then "Machine List" bottom sheet should be displayed
    When User selects multiple machines
    And User clicks Submit in Machine bottom sheet
    Then selected machines should be added to product
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Machine count should have increased
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p1
  Scenario: Remove a Machine using its delete icon
    And User has already created a Product with a Machine Subscription
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User notes the current Machine count
    Then each Machine row should have a delete icon
    When User clicks delete icon on the first Machine row
    Then Machine count should have decreased by one
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Machine count should have decreased by one
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Removing every Machine leaves the section empty
    And User has already created a Product with a Machine Subscription
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User removes every Machine row
    Then Machine Subscription section should be empty
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Machine Subscription section should be empty
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Machine sheet dismissed without submitting adds nothing
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User notes the current Machine count
    And User clicks Machine Subscription "+" button
    Then "Machine List" bottom sheet should be displayed
    When User dismisses the bottom sheet
    Then Machine count should be unchanged
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Machine count on the list row reflects the subscription
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User notes the current Machine count
    And User clicks Machine Subscription "+" button
    Then "Machine List" bottom sheet should be displayed
    When User selects multiple machines
    And User clicks Submit in Machine bottom sheet
    Then selected machines should be added to product
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    Then Machine Count on the Product row should match the subscribed machines
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Upload PDF - one file only ----------

  @regression @positive @p2
  Scenario: Upload PDF section is available in Edit Product
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User scrolls Edit Product popup to the bottom
    Then Upload PDF section should be visible
    And Upload PDF button should be visible
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @upload @realdevice @positive @p2
  Scenario: An uploaded PDF is listed with a delete icon
    And User has already created a Product with an uploaded PDF
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User scrolls Edit Product popup to the bottom
    Then uploaded PDF file name should be displayed
    And uploaded PDF row should have a delete icon
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @upload @realdevice @positive @p1
  Scenario: Attaching a second PDF is rejected with the one-PDF limit
    And User has already created a Product with an uploaded PDF
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User scrolls Edit Product popup to the bottom
    Then uploaded PDF file name should be displayed
    When User notes the uploaded PDF file name
    And User clicks Upload PDF button
    Then "Limit Exceeded" banner should be displayed
    And banner message should read "Only one PDF is allowed."
    And the uploaded PDF file name should be unchanged
    And only one PDF should be listed
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @upload @realdevice @positive @p2
  Scenario: Remove an uploaded PDF
    And User has already created a Product with an uploaded PDF
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User scrolls Edit Product popup to the bottom
    Then uploaded PDF file name should be displayed
    When User clicks delete icon on the uploaded PDF row
    Then no uploaded PDF should be listed
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User scrolls Edit Product popup to the bottom
    Then no uploaded PDF should be listed
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @upload @realdevice @positive @p2
  Scenario: Attach a PDF to an existing Product
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User scrolls Edit Product popup to the bottom
    And User clicks Upload PDF button
    Then the system file picker should be displayed
    When User chooses a PDF from the file picker
    Then uploaded PDF file name should be displayed
    When User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User scrolls Edit Product popup to the bottom
    Then uploaded PDF file name should be displayed
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Product image ----------

  @regression @positive @p2
  Scenario: Product image edit pencil is available in Edit Product
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Product image with edit pencil should be visible in Edit Product popup
    And Product image edit pencil should be clickable
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p1
  Scenario: Image pencil opens the picker sheet from Edit Product
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clicks the product image edit pencil
    Then image picker sheet should be displayed
    And "Take a Photo" option should be visible
    And "Choose from Gallery" option should be visible
    When User dismisses the image picker sheet
    Then image picker sheet should be closed
    And "Edit Product" popup should be displayed
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Negative - validation ----------

  @regression @negative @p1
  Scenario: Save with an empty Product Name is rejected
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Name field
    And User clicks Save button
    Then validation error should be displayed for Product Name
    And Edit Product popup should remain open
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p1
  Scenario: Save with only spaces in Product Name is rejected
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Name field
    And User enters only spaces in Product Name field
    And User clicks Save button
    Then validation error should be displayed for Product Name
    And Edit Product popup should remain open
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Product Name accepts special characters
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Name field
    And User enters Product Name with special characters
    And User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Product Code accepts special characters
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Code field
    And User enters Product Code with special characters
    And User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Product Code field should hold the updated value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Product Name is capped at its maximum length
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Name field
    And User enters a Product Name longer than the allowed maximum
    Then Product Name field should hold no more than the allowed maximum
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p3
  Scenario: Description is capped at its maximum length
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Description field
    And User enters a Description longer than the allowed maximum
    Then Description field should hold no more than the allowed maximum
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: A Product can be renamed to a name that already exists
    And User has already created two Products
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Name field
    And User enters the other existing Product Name
    And User clicks Save button
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Popup behaviour ----------

  @regression @negative @p2
  Scenario: Closing Edit with unsaved changes discards them without asking
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User notes the current Product Name
    And User clears Product Name field
    And User enters updated Product Name
    And User clicks Close "X" button in Edit Product popup
    Then no Confirmation Alert should be displayed
    And Edit Product popup should be closed
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    And Product Name field should hold its original value
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Closing Edit without changes needs no confirmation
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clicks Close "X" button in Edit Product popup
    Then no Confirmation Alert should be displayed
    And Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Rapid Save clicks update the Product only once
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User clears Product Name field
    And User enters updated Product Name
    And User clicks Save button multiple times quickly
    Then Product should be updated successfully
    And Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And only one Product should exist with that name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Edit Product popup scrolls to its last section with Save reachable
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User swipes Product record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product" popup should be displayed
    When User scrolls Edit Product popup to the bottom
    Then Raw Materials section with "+" button should be visible
    And Machine Subscription section with "+" button should be visible
    And Upload PDF section should be visible
    And Save button should be visible in Edit Product popup
    When User clicks Close "X" button in Edit Product popup
    Then Edit Product popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list
