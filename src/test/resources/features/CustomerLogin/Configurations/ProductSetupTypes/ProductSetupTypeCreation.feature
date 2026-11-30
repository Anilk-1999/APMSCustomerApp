# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductSetupTypeCreation.md
@regression @create
Feature: Create Product Setup Type via Configuration Module

  Background:
    Given User is on the "Product Setup Types" list screen


  # ---------- Navigation and the Add popup ----------

  @navigation @p1 @sanity
  Scenario: Navigate to Product Setup Types and open the Add popup
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Product Setup Types" feature
    Then verify user navigates to "Product Setup Types" list screen
    And Product Setup Types list should be displayed
    And Add "+ Add" button should be visible in Product Setup Types list
    And Search control should be available
    And Sort control should be available
    And Filter control should be available
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @navigation @p1 @sanity
  Scenario: Verify every element on the Add Product Setup Type popup
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    And Product Setup Type image with edit pencil should be visible
    And Product Setup Name field should be visible
    And Description field should be visible
    And Machine Output Timer section with its caption should be visible
    And Machine Output Timer field should be visible
    And Product Setup Timer section with its caption should be visible
    And Product Setup Timer field should be visible
    And Submit button should be visible
    And Close "X" button should be visible in popup header
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @navigation @p1 @sanity
  Scenario: Mandatory fields are marked and the form opens empty
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    And Product Setup Name field should be marked mandatory
    And Machine Output Timer field should be marked mandatory
    And Product Setup Timer field should be marked mandatory
    And Description field should not be marked mandatory
    And Product Setup Name field should be empty by default
    And Description field should be empty by default
    And Machine Output Timer field should be empty by default
    And Product Setup Timer field should be empty by default
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- The Select Duration picker ----------

  @regression @navigation @p1 @sanity
  Scenario: Verify every element on the Select Duration picker
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    Then "Select Duration" popup should be displayed
    And hour minute and second wheels should be visible on the duration picker
    And duration readout should show "00:00:00"
    And Save button should be visible on the duration picker
    And Close "X" button should be visible on the duration picker
    When User clicks Close "X" button on duration picker
    Then "Select Duration" popup should be closed
    And Machine Output Timer field should be empty by default
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1
  Scenario: The duration readout follows the wheels
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    Then "Select Duration" popup should be displayed
    And duration readout should show "00:00:00"
    When User selects 1 hour 2 minutes 0 seconds on the duration picker
    Then duration readout should show "01:02:00"
    When User clicks Save button on the duration picker
    Then "Select Duration" popup should be closed
    And Machine Output Timer field should show the duration that was set
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @negative @p1
  Scenario: A duration under one minute is refused
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    Then "Select Duration" popup should be displayed
    When User selects 0 hour 0 minutes 1 seconds on the duration picker
    Then duration readout should show "00:00:01"
    When User clicks Save button on the duration picker
    Then "Duration should be at least 1 minute" alert should be displayed
    And "Select Duration" popup should be displayed
    When User clicks Close "X" button on duration picker
    Then "Select Duration" popup should be closed
    And Machine Output Timer field should be empty by default
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @negative @p2
  Scenario: A duration of exactly zero is refused
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    Then "Select Duration" popup should be displayed
    And duration readout should show "00:00:00"
    When User clicks Save button on the duration picker
    Then "Duration should be at least 1 minute" alert should be displayed
    And "Select Duration" popup should be displayed
    When User clicks Close "X" button on duration picker
    Then "Select Duration" popup should be closed
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Exactly one minute is accepted
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    Then "Select Duration" popup should be displayed
    When User selects 0 hour 1 minutes 0 seconds on the duration picker
    Then duration readout should show "00:01:00"
    When User clicks Save button on the duration picker
    Then "Select Duration" popup should be closed
    And no alert should be displayed
    And Machine Output Timer field should show the duration that was set
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Reopening a timer lets its duration be changed
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    And User selects 0 hour 5 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then Machine Output Timer field should show the duration that was set
    When User taps Machine Output Timer field
    Then "Select Duration" popup should be displayed
    When User selects 2 hour 0 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then "Select Duration" popup should be closed
    And Machine Output Timer field should show the duration that was set
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Both timers can hold different durations
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then Machine Output Timer field should show the duration that was set
    When User taps Product Setup Timer field
    Then "Select Duration" popup should be displayed
    When User selects 1 hour 0 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then Product Setup Timer field should show the duration that was set
    And Machine Output Timer field should still show its own duration
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Creating a Product Setup Type ----------

  @regression @navigation @p1
  Scenario: Create Product Setup Type with the mandatory fields only
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters valid Product Setup Name
    Then Product Setup Name field should retain the entered value
    When User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then Machine Output Timer field should show the duration that was set
    When User taps Product Setup Timer field
    And User selects 0 hour 5 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then Product Setup Timer field should show the duration that was set
    When User clicks Submit button
    Then Product Setup Type should be created successfully
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1 @e2e
  Scenario: Create Product Setup Type with every field filled
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters valid Product Setup Name
    Then Product Setup Name field should retain the entered value
    When User enters Description
    Then Description field should retain the entered value
    When User taps Machine Output Timer field
    And User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then Machine Output Timer field should show the duration that was set
    When User taps Product Setup Timer field
    And User selects 0 hour 7 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then Product Setup Timer field should show the duration that was set
    When User clicks Submit button
    Then Product Setup Type should be created successfully
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1
  Scenario: A created Product Setup Type appears in the list with its id status and timers
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters valid Product Setup Name
    And User taps Machine Output Timer field
    And User selects 0 hour 4 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 9 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then Product Setup Type should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    And the Product Setup Type row should carry an id starting with hash STA
    And the Product Setup Type row should show status "Active"
    And the Product Setup Type row should show both timer chips
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1
  Scenario: The saved Product Setup Type reads back the values it was created with
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters valid Product Setup Name
    And User enters Description
    And User taps Machine Output Timer field
    And User selects 0 hour 6 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 8 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then Product Setup Type should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User clicks on the Product Setup Type record
    Then "View Product Setup Type" popup should be displayed
    And Product Setup Name shown should match the created name
    And Description shown should match the created description
    And Machine Output Timer shown should match the duration that was set
    And Product Setup Timer shown should match the duration that was set
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Two Product Setup Types can carry the same name
    And User has already created a Product Setup Type
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters the existing Product Setup Name
    And User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then Product Setup Type should be created successfully
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Validation ----------

  @negative @p1
  Scenario: Submitting an empty form reports every mandatory field
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User clicks Submit button
    Then "This field is required" error should be displayed for Product Setup Name
    And "This field is required" error should be displayed for Machine Output Timer
    And "This field is required" error should be displayed for Product Setup Timer
    And "Add Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @negative @p1
  Scenario: A name on its own is not enough to submit
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters valid Product Setup Name
    And User clicks Submit button
    Then "This field is required" error should be displayed for Machine Output Timer
    And "This field is required" error should be displayed for Product Setup Timer
    And "Add Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And entered Product Setup Type should not be created
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @negative @p1
  Scenario: Both timers on their own are not enough to submit
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 4 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then "This field is required" error should be displayed for Product Setup Name
    And "Add Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @negative @p2
  Scenario: A name of only spaces is refused
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters only spaces in Product Setup Name field
    And User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then "This field is required" error should be displayed for Product Setup Name
    And "Add Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Name and Description - what the fields accept ----------

  @regression @navigation @p2
  Scenario: Create Product Setup Type with special characters in the name
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters special characters in Product Setup Name field
    Then Product Setup Name field should retain the entered value
    When User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then Product Setup Type should be created successfully
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Create Product Setup Type with a single character name
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters single character Product Setup Name
    Then Product Setup Name field should retain the entered value
    When User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then Product Setup Type should be created successfully
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Create Product Setup Type with a maximum length name
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters maximum length Product Setup Name
    Then Product Setup Name field should retain the entered value
    When User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then Product Setup Type should be created successfully
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p3
  Scenario: Create Product Setup Type with a long Description
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters valid Product Setup Name
    And User enters long Description
    Then Description field should retain the entered value
    When User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then Product Setup Type should be created successfully
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Closing and discarding ----------

  @edge @p2
  Scenario: Closing an untouched form needs no confirmation
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then no Confirmation Alert should be displayed
    And popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @edge @p1
  Scenario: Closing a form that holds data asks before discarding it
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters valid Product Setup Name
    And User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    And confirmation message should read "Are you sure you want to exit? Any unsaved changes will be lost."
    And "Yes, Exit" button should be visible on the confirmation popup
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And entered Product Setup Type should not be created
    And Product Setup Type should be navigate into "Product Setup Types" list

  @edge @p2
  Scenario: Dismissing the Confirmation Alert leaves the form and its data alone
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters valid Product Setup Name
    And User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks Close "X" button on the confirmation popup
    Then Confirmation Alert should be closed
    And "Add Product Setup Type" popup should be displayed
    And Product Setup Name field should retain the entered value
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Image ----------

  @regression @navigation @p2
  Scenario: The avatar pencil opens the image picker sheet
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User clicks the Product Setup Type image edit pencil
    Then image picker sheet should be displayed
    And "Take a Photo" option should be visible
    And "Choose from Gallery" option should be visible
    When User dismisses the image picker sheet
    Then image picker sheet should be closed
    And "Add Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @upload @realdevice @navigation @p2
  Scenario: Create Product Setup Type with an image
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User clicks the Product Setup Type image edit pencil
    Then image picker sheet should be displayed
    When User chooses an image from the gallery
    Then Product Setup Type image should be attached
    When User enters valid Product Setup Name
    And User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button
    Then Product Setup Type should be created successfully
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- List controls ----------

  @regression @navigation @p2
  Scenario: Search the list for a Product Setup Type that does not exist
    When User clicks on search icon
    Then search field should be displayed
    When User taps on search input field
    And User clears existing text in search field
    And User searches for a Product Setup Name that does not exist
    And User waits for search results to load
    Then no matching Product Setup Type results should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p3
  Scenario: Add control is hidden while the list is in search mode
    When User clicks on search icon
    Then search field should be displayed
    And Add "+ Add" button should not be visible in Product Setup Types list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Add "+ Add" button should be visible in Product Setup Types list

  @edge @p3
  Scenario: Rapid Submit clicks create the Product Setup Type only once
    When User clicks on "+ Add" button in Product Setup Types list screen
    Then "Add Product Setup Type" popup should be displayed
    When User enters valid Product Setup Name
    And User taps Machine Output Timer field
    And User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Submit button multiple times quickly
    Then Product Setup Type should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then only one Product Setup Type should be listed with that name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list
