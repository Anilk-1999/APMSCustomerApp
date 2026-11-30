# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductCreation.md
@regression @create
Feature: Create Product via Configuration Module

  Background:
    Given User is on the "Products" list screen


  # ---------- Navigation - open Add New Product ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Products list screen
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Products" feature
    Then verify user navigates to "Products" list screen
    Then Products list should be displayed
    And Add "+ Add" button should be visible in Products list

  @navigation @p1 @sanity
  Scenario: Open Add New Product popup and verify all fields
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    And Product Name field should be visible
    And Product Code field should be visible
    And Product Group dropdown should be visible
    And Description field should be visible
    And Product UOM dropdown should be visible
    And Conversion Value field should be visible
    And Conversion UOM dropdown should be visible
    And Submit button should be visible
    And Close "X" button should be visible
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Open Add New Product popup and verify optional sections
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    And Raw Materials section with "+" button should be visible
    And Machine Subscription section with "+" button should be visible
    And Upload PDF section should be visible
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @navigation @p3
  Scenario: Add New Product popup body scrolls with Submit staying reachable
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User scrolls Add New Product popup to the bottom
    Then Raw Materials section with "+" button should be visible
    And Machine Subscription section with "+" button should be visible
    And Submit button should be visible
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list


  # ---------- Field defaults and mandatory markers ----------

  @regression @navigation @p1 @sanity
  Scenario: Mandatory fields are marked with an asterisk
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    Then Product Name field should be marked mandatory
    And Product UOM dropdown should be marked mandatory
    And Conversion Value field should be marked mandatory
    And Conversion UOM dropdown should be marked mandatory
    And Product Code field should not be marked mandatory
    And Product Group dropdown should not be marked mandatory
    And Description field should not be marked mandatory
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @navigation @p1 @sanity
  Scenario: Product UOM and Conversion UOM open defaulted to Nos
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    Then Product UOM should default to "Nos"
    And Conversion UOM should default to "Nos"
    And Product Group should be empty by default
    And Product Name field should be empty by default
    And Product Code field should be empty by default
    And Description field should be empty by default
    And Conversion Value field should be empty by default
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list


  # ---------- Positive - successful creation ----------

  @regression @positive @p1
  Scenario: Create Product with mandatory fields only
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p1 @e2e
  Scenario: Create Product with all fields
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Product Code
    And User selects Product Group from dropdown
    And User enters Description
    And User selects Product UOM from dropdown
    And User enters valid Conversion Value
    And User selects Conversion UOM from dropdown
    And User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Create Product without optional Description
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Product Code
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Create Product with Product Code
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Product Code
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Create Product with trimmed Product Name
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters Product Name with leading and trailing spaces
    And User enters valid Conversion Value
    And User clicks Submit button
    Then system should trim spaces and create Product successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Create Product keeping both UOM dropdowns at their Nos default
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    Then Product UOM should default to "Nos"
    And Conversion UOM should default to "Nos"
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Positive - field input (strict value retention) ----------

  @regression @positive @p2
  Scenario: Product Name, Product Code and Description retain entered values
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    Then Product Name field should retain the entered value
    When User enters valid Product Code
    Then Product Code field should retain the entered value
    When User enters Description
    Then Description field should retain the entered value
    When User enters valid Conversion Value
    Then Conversion Value field should retain the entered value
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Selected Product Group is retained in the field
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User selects Product Group from dropdown
    Then Product Group field should retain the selected option
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Selected Product UOM and Conversion UOM are retained in their fields
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User selects Product UOM from dropdown
    Then Product UOM field should retain the selected option
    When User selects Conversion UOM from dropdown
    Then Conversion UOM field should retain the selected option
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list


  # ---------- Create, search and check the created data ----------

  @regression @navigation @p1
  Scenario: Create Product then search for it and validate the saved data
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Product Code
    And User enters Description
    And User selects Product UOM from dropdown
    And User enters valid Conversion Value
    And User selects Conversion UOM from dropdown
    And User clicks Submit button
    Then Product should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And User verifies Product appears in list
    When User opens the newly created Product record
    Then "View Product" popup should be displayed
    And Product Name should match created data
    And Product Code should match created data
    And Description should match created data
    And Conversion Value should match created data
    And Product UOM should match created data
    And Conversion UOM should match created data
    When User clicks Close "X" button
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Created Product carries a Product ID with the PSA prefix
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    And Product ID should start with hash PSA prefix
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Duplicate creation ----------

  @regression @navigation @p1
  Scenario: A Product can be created with a name that already exists
    And User has already created a Product
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters existing Product Name
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    When User searches for the existing Product Name
    Then system should display matching Product results
    And more than one Product should exist with that name

  @regression @navigation @p2
  Scenario: Create Product reusing an existing Product Code with a new Product Name
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Product Code
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters existing Product Code
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list


  # ---------- Dropdowns - Product Group, Product UOM, Conversion UOM ----------

  @regression @positive @p2
  Scenario: Verify Product Group dropdown options
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks on Product Group dropdown
    Then Product Group options should be displayed
    When User dismisses the open dropdown
    And User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Verify Product UOM dropdown options
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks on Product UOM dropdown
    Then Product UOM options should be displayed
    When User dismisses the open dropdown
    And User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Verify Conversion UOM dropdown options
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks on Conversion UOM dropdown
    Then Conversion UOM options should be displayed
    When User dismisses the open dropdown
    And User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @positive @p3
  Scenario: Dismissing the Product Group dropdown leaves the field unchanged
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    Then Product Group should be empty by default
    When User clicks on Product Group dropdown
    Then Product Group options should be displayed
    When User dismisses the open dropdown
    Then Product Group should be empty by default
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @positive @p3
  Scenario: Dismissing the Product UOM dropdown keeps the Nos default
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks on Product UOM dropdown
    Then Product UOM options should be displayed
    When User dismisses the open dropdown
    Then Product UOM should default to "Nos"
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @positive @p3
  Scenario: Reselecting a different Product UOM replaces the previous selection
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User selects Product UOM from dropdown
    Then Product UOM field should retain the selected option
    When User selects a different Product UOM from dropdown
    Then Product UOM field should retain the selected option
    And previously selected Product UOM should no longer be shown
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list


  # ---------- Raw Materials bottom sheet ----------

  @regression @positive @p2
  Scenario: Create Product with Raw Materials
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Raw Materials "+" button
    Then Raw Material List bottom sheet should be displayed
    When User selects multiple raw materials
    And User clicks Submit in Raw Material bottom sheet
    Then selected raw materials should be added to product
    When User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Create Product with a single Raw Material
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Raw Materials "+" button
    Then Raw Material List bottom sheet should be displayed
    When User selects one raw material
    And User clicks Submit in Raw Material bottom sheet
    Then selected raw materials should be added to product
    When User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p3
  Scenario: Dismissing the Raw Material bottom sheet adds nothing to the Product
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks Raw Materials "+" button
    Then Raw Material List bottom sheet should be displayed
    When User dismisses the Raw Material bottom sheet
    Then "Add New Product" popup should be displayed
    And no raw materials should be added to product
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list


  # ---------- Machine Subscription bottom sheet ----------

  @regression @positive @p2
  Scenario: Create Product with Machine Subscription
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Machine Subscription "+" button
    Then Machine List bottom sheet should be displayed
    When User selects multiple machines
    And User clicks Submit in Machine bottom sheet
    Then selected machines should be added to product
    When User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Create Product with a single subscribed Machine
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Machine Subscription "+" button
    Then Machine List bottom sheet should be displayed
    When User selects one machine
    And User clicks Submit in Machine bottom sheet
    Then selected machines should be added to product
    When User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @positive @p3
  Scenario: Dismissing the Machine bottom sheet adds nothing to the Product
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks Machine Subscription "+" button
    Then Machine List bottom sheet should be displayed
    When User dismisses the Machine bottom sheet
    Then "Add New Product" popup should be displayed
    And no machines should be added to product
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @positive @p2
  Scenario: Create Product with both Raw Materials and Machine Subscription
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Raw Materials "+" button
    Then Raw Material List bottom sheet should be displayed
    When User selects one raw material
    And User clicks Submit in Raw Material bottom sheet
    Then selected raw materials should be added to product
    When User clicks Machine Subscription "+" button
    Then Machine List bottom sheet should be displayed
    When User selects one machine
    And User clicks Submit in Machine bottom sheet
    Then selected machines should be added to product
    When User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Negative - mandatory fields ----------

  @regression @negative @p1
  Scenario: Submit Add New Product without any data
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks Submit button
    Then "This field is required" error should be displayed for Product Name
    And "This field is required" error should be displayed for Conversion Value
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @negative @p1
  Scenario: Create Product without Product Name
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User leaves Product Name empty
    And User enters valid Conversion Value
    And User clicks Submit button
    Then "This field is required" error should be displayed for Product Name
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @negative @p1
  Scenario: Create Product without Conversion Value
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User leaves Conversion Value empty
    And User clicks Submit button
    Then "This field is required" error should be displayed for Conversion Value
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Create Product with only spaces in Product Name
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters only spaces in Product Name field
    And User enters valid Conversion Value
    And User clicks Submit button
    Then "This field is required" error should be displayed for Product Name
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Create Product with only spaces in Conversion Value
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters only spaces in Conversion Value field
    And User clicks Submit button
    Then "This field is required" error should be displayed for Conversion Value
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Validation error clears once the mandatory field is filled
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks Submit button
    Then "This field is required" error should be displayed for Product Name
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And newly created Product should be visible in Products list screen
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list


  # ---------- Boundary / edge - Product Name (strict retention) ----------

  @regression @negative @p2
  Scenario: Create Product with special characters in Product Name
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters special characters in Product Name field
    Then Product Name field should retain the entered value
    When User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @edge @p2
  Scenario: Create Product with maximum length Product Name
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters maximum length Product Name
    Then Product Name field should retain the entered value
    When User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @edge @p3
  Scenario: Create Product with a single character Product Name
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters single character Product Name
    Then Product Name field should retain the entered value
    When User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @edge @p3
  Scenario: Create Product with a numeric Product Name
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters numeric Product Name
    Then Product Name field should retain the entered value
    When User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list


  # ---------- Boundary / edge - Product Code (strict retention) ----------

  @regression @edge @p3
  Scenario: Product Code accepts its maximum length
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters maximum length Product Code
    Then Product Code field should retain the entered value
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @edge @p3
  Scenario: Product Code accepts special characters
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters special characters in Product Code field
    Then Product Code field should retain the entered value
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @edge @p3
  Scenario: Create Product with only spaces in Product Code
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters only spaces in Product Code field
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list


  # ---------- Boundary / edge - Conversion Value (strict retention) ----------

  @regression @devicekeyboard @edge @p2
  Scenario: Conversion Value field shows a numeric keyboard
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User taps Conversion Value field
    Then Conversion Value field should show numeric keyboard only
    When User dismisses the keyboard
    And User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: Non-numeric Conversion Value is refused with an inline format error
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters non-numeric Conversion Value
    Then "Invalid format" error should be displayed under Conversion Value
    When User clicks Submit button
    Then "Invalid format" error should be displayed under Conversion Value
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @negative @p3
  Scenario: Negative Conversion Value is refused with an inline format error
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters negative Conversion Value
    Then "Invalid format" error should be displayed under Conversion Value
    When User clicks Submit button
    Then "Invalid format" error should be displayed under Conversion Value
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @negative @p3
  Scenario: Create Product with zero Conversion Value
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters zero Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @edge @p3
  Scenario: Create Product with a decimal Conversion Value
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters decimal Conversion Value
    Then Conversion Value field should retain the entered value
    When User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @edge @p3
  Scenario: Create Product with a large Conversion Value
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters maximum length Conversion Value
    Then Conversion Value field should retain the entered value
    When User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @negative @p2
  Scenario: A Conversion Value with too many digits is refused
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters a Conversion Value with too many digits
    And User clicks Submit button
    Then the digit limit error should be displayed for Conversion Value
    And "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And entered Product should not be created
    And Product should be navigate into "Products" list


  # ---------- Boundary / edge - Description (optional, multi-line) ----------

  @regression @edge @p3
  Scenario: Create Product with long Description text
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters long Description
    Then Description field should retain the entered value
    When User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @edge @p3
  Scenario: Create Product with special characters in Description
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters special characters in Description field
    Then Description field should retain the entered value
    When User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list

  @regression @edge @p3
  Scenario: Create Product with only spaces in Description
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters only spaces in Description field
    And User enters valid Conversion Value
    And User clicks Submit button
    Then Product should be created successfully
    And Product should be navigate into "Products" list


  # ---------- Close, reopen and reset ----------

  @regression @navigation @p2
  Scenario: Close Add New Product popup without entering data
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Close Add New Product popup with entered data discards it
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Close "X" button
    Then popup should be closed without saving data
    And entered Product should not be created
    And Product should be navigate into "Products" list

  @edge @p3
  Scenario: Reopen Add New Product popup resets all fields
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User clicks Close "X" button
    Then popup should be closed without saving data
    When User reopens Add New Product popup
    Then "Add New Product" popup should be displayed
    And all fields should be reset
    And Product UOM should default to "Nos"
    And Conversion UOM should default to "Nos"
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list


  # ---------- Products list - search, sort and filter ----------

  @regression @navigation @p2
  Scenario: Search the Products list for a Product that does not exist
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User searches for a Product name that does not exist
    And User waits for search results to load
    Then no matching Product results should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  @regression @navigation @p2
  Scenario: Clearing the search text restores the full Products list
    And User has already created a Product
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Name
    And User waits for search results to load
    Then system should display matching Product results
    When User clears existing text in search field
    And User waits for search results to load
    Then full Products list should be restored
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product should be navigate into "Products" list

  # ---------- Image and PDF upload ----------

  @regression @upload @realdevice @navigation @p1
  Scenario: Create a Product with an image
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks the product image edit pencil
    Then image picker sheet should be displayed
    When User chooses an image from the gallery
    Then the product image should be attached
    When User clicks Submit button
    Then Product should be created successfully
    When User searches for the newly created Product
    Then system should display matching Product results

  @regression @upload @realdevice @navigation @p1
  Scenario: Create a Product with a PDF
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Upload PDF button
    Then the system file picker should be displayed
    When User chooses a PDF from the file picker
    Then uploaded PDF file name should be displayed
    And uploaded PDF row should have a delete icon
    When User clicks Submit button
    Then Product should be created successfully
    When User searches for the newly created Product
    Then system should display matching Product results

  @regression @upload @realdevice @navigation @p2
  Scenario: Create a Product with both an image and a PDF
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks the product image edit pencil
    And User chooses an image from the gallery
    Then the product image should be attached
    When User clicks Upload PDF button
    And User chooses a PDF from the file picker
    Then uploaded PDF file name should be displayed
    When User clicks Submit button
    Then Product should be created successfully
    When User searches for the newly created Product
    Then system should display matching Product results

  @regression @upload @realdevice @navigation @p2
  Scenario: Remove an uploaded PDF before saving
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Upload PDF button
    And User chooses a PDF from the file picker
    Then uploaded PDF file name should be displayed
    When User clicks delete icon on the uploaded PDF row
    Then no uploaded PDF should be listed
    When User clicks Submit button
    Then Product should be created successfully
    When User searches for the newly created Product
    Then system should display matching Product results


  @regression @navigation @p2
  Scenario: Verify Sort and Filter controls are available on Products list
    Then Products list should be displayed
    And Sort control should be available
    And Filter control should be available

  @regression @navigation @p3
  Scenario: Add control is hidden while the Products list is in search mode
    When User clicks on search icon
    Then search field should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Add "+ Add" button should be visible in Products list


  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid multiple Submit clicks should prevent duplicate Product creation
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User enters valid Product Name
    And User enters valid Conversion Value
    And User clicks Submit button multiple times quickly
    Then system should prevent duplicate Product creation

  @edge @p3
  Scenario: Rapid open and close of the Add New Product popup
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Add New Product popup UI elements are aligned properly
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    And all fields should be properly aligned
    And labels should be clearly visible
    And Product Name field should be visible
    And Conversion Value field should be visible
    And Submit button should be visible
    And Close "X" button should be visible
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list

  @negative @p2
  Scenario: Verify validation message UI
    When User clicks on "+ Add" button in Products list screen
    Then "Add New Product" popup should be displayed
    When User clicks Submit button
    Then "This field is required" error should be displayed for Product Name
    And validation messages should be displayed below their fields
    When User clicks Close "X" button
    Then popup should be closed without saving data
    And Product should be navigate into "Products" list
