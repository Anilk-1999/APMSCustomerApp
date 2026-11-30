# Notes for this feature (app facts, defects, history): docs/feature-notes/ScrapCreation.md
@regression @create
Feature: Create Scrap Item via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Scraps" feature


  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Scraps list screen
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Scraps" feature
    Then verify user navigates to "Scraps" list screen
    And Scraps list should be displayed
    And Scraps count badge should be visible
    And Add button should be visible in Scraps list screen
    And Search button should be visible in Scraps list screen
    And Sort button should be visible in Scraps list screen
    And Filter button should be visible in Scraps list screen


  # ---------- UI validation ----------

  @positive @p1 @smoke @sanity
  Scenario: Open the Add New Scrap Item popup and verify every control and what it offers
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    And Scrap Name field should be visible
    And Scrap Name field should be marked mandatory
    And Scrap Name field should be empty
    And Description field should be visible
    And Description field should be empty
    And Scrap Type dropdown should be visible
    And Scrap Type dropdown should be marked mandatory
    And Scrap Type dropdown should show no selection
    And Matrics dropdown should be visible
    And Matrics dropdown should show "None"
    And UOM dropdown should be visible
    And UOM dropdown should be marked mandatory
    And UOM dropdown should show no selection
    And Add Image tile should be visible
    And Submit button should be visible in Add Scrap popup
    And Close "X" button should be visible in Scrap popup
    When User clicks on Scrap Type dropdown
    Then Scrap Type options should be displayed
    And Scrap Type options should be exactly 3
    And Scrap Type options should include "Process"
    And Scrap Type options should include "Damage"
    And Scrap Type options should include "Rejected"
    When User dismisses the open dropdown options
    Then dropdown options should be closed
    When User clicks on Matrics dropdown
    Then Matrics options should be displayed
    And Matrics options should be exactly 4
    And Matrics options should include "None"
    And Matrics options should include "Length"
    And Matrics options should include "Scraps"
    And Matrics options should include "Weight"
    When User dismisses the open dropdown options
    Then dropdown options should be closed
    When User clicks on UOM dropdown
    Then UOM options should be displayed
    And UOM options should be exactly 13
    And UOM options should include "Centimeter"
    And UOM options should include "Grams"
    And UOM options should include "Kilo grams"
    And UOM options should include "Kilometer"
    And UOM options should include "Liter"
    And UOM options should include "Meters"
    And UOM options should include "Milligram"
    And UOM options should include "Milliliter"
    And UOM options should include "Millimeter"
    And UOM options should include "Nos"
    And UOM options should include "Piece"
    And UOM options should include "Set"
    And UOM options should include "Unit"
    When User dismisses the open dropdown options
    Then dropdown options should be closed
    And Scrap Type dropdown should show no selection
    And Matrics dropdown should show "None"
    And UOM dropdown should show no selection
    When User clicks Close "X" button in Scrap popup
    Then the "Add New Scrap Item" popup should be closed
    And verify user navigates to "Scraps" list screen


  # ---------- Matrics drives UOM ----------

  @regression @positive @p1 @sanity
  Scenario: Choosing Matrics Length fills the UOM with Meters
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    And UOM dropdown should show no selection
    When User selects "Length" from the Matrics dropdown
    Then Matrics dropdown should show "Length"
    And UOM dropdown should show "Meters"
    When User clicks on UOM dropdown
    Then UOM options should be displayed
    And UOM options should include "Meters"
    And UOM options should be exactly 1
    When User dismisses the open dropdown options
    Then dropdown options should be closed
    And UOM dropdown should show "Meters"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed

  @regression @positive @p1 @sanity
  Scenario: Choosing Matrics Weight fills the UOM with Grams and offers two units
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    And UOM dropdown should show no selection
    When User selects "Weight" from the Matrics dropdown
    Then Matrics dropdown should show "Weight"
    And UOM dropdown should show "Grams"
    When User clicks on UOM dropdown
    Then UOM options should be displayed
    And UOM options should include "Grams"
    And UOM options should include "Kilo grams"
    And UOM options should be exactly 2
    When User selects "Kilo grams" from the UOM options
    Then dropdown options should be closed
    And UOM dropdown should show "Kilo grams"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed

  @regression @positive @p1
  Scenario: Switching Matrics from Length to Weight replaces the chosen UOM
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User selects "Length" from the Matrics dropdown
    Then UOM dropdown should show "Meters"
    When User selects "Weight" from the Matrics dropdown
    Then Matrics dropdown should show "Weight"
    And UOM dropdown should show "Grams"
    When User selects "Length" from the Matrics dropdown
    Then Matrics dropdown should show "Length"
    And UOM dropdown should show "Meters"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed

  @regression @positive @p2
  Scenario: Setting Matrics back to None leaves the UOM free again
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User selects "Weight" from the Matrics dropdown
    Then UOM dropdown should show "Grams"
    When User selects "None" from the Matrics dropdown
    Then Matrics dropdown should show "None"
    When User clicks on UOM dropdown
    Then UOM options should be displayed
    And UOM options should be exactly 13
    When User selects "Piece" from the UOM options
    Then dropdown options should be closed
    And UOM dropdown should show "Piece"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed


  # ---------- Positive ----------

  @regression @positive @p1 @e2e
  Scenario: Create a Scrap with every field filled
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User enters a Description
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    Then Scrap Name field should hold the name that was entered
    And Description field should hold the description that was entered
    And Scrap Type dropdown should show "Process"
    And Matrics dropdown should show "Length"
    And UOM dropdown should show "Meters"
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    And the newly created Scrap row should carry its code, name, type, metric and UOM
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Create a Scrap with the mandatory fields only
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User leaves Description empty
    And User selects "Damage" from the Scrap Type dropdown
    And User selects "Weight" from the Matrics dropdown
    Then UOM dropdown should show "Grams"
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Create a Scrap with Matrics left as None and a freely chosen UOM
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Rejected" from the Scrap Type dropdown
    And User selects "Nos" from the UOM dropdown
    Then Matrics dropdown should show "None"
    And UOM dropdown should show "Nos"
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Create a Scrap of each scrap type
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    Then Scrap Type dropdown should show "Process"
    When User selects "Damage" from the Scrap Type dropdown
    Then Scrap Type dropdown should show "Damage"
    When User selects "Rejected" from the Scrap Type dropdown
    Then Scrap Type dropdown should show "Rejected"
    When User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    And the newly created Scrap row should show the scrap type "Rejected"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Create a Scrap whose name is padded with spaces
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a Scrap Name padded with spaces
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    And the stored Scrap Name should have no leading or trailing spaces
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
  @regression @positive @p2
  Scenario: Create a Scrap with special characters in its name
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a Scrap Name made of special characters
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: A second Scrap may carry a name that already exists
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters the same Scrap Name again
    And User selects "Damage" from the Scrap Type dropdown
    And User selects "Weight" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 2
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then two Scraps with that name should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: The created Scrap carries a Scrap ID that the View popup shows
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    And the newly created Scrap row should carry a Scrap ID starting with "#SCA"
    When User clicks on the Scrap record
    Then the "View Scrap Item" popup should be displayed
    And Scrap ID on the popup should match the row
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  @regression @positive @p1
  Scenario: Create a Scrap with Matrics Weight and the UOM changed to Kilo grams
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Weight" from the Matrics dropdown
    Then UOM dropdown should show "Grams"
    When User clicks on UOM dropdown
    Then UOM options should be displayed
    When User selects "Kilo grams" from the UOM options
    Then UOM dropdown should show "Kilo grams"
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks on the Scrap record
    Then the "View Scrap Item" popup should be displayed
    And UOM dropdown should show "Kilo grams"
    And Matrics dropdown should show "Weight"
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
  @regression @positive @p2
  Scenario: Create a Scrap whose name is only digits
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a Scrap Name made only of digits
    And User selects "Damage" from the Scrap Type dropdown
    And User selects "Weight" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    And the newly created Scrap row should carry its code, name, type, metric and UOM
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Create two Scraps one after another and each gets its own Scrap ID
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And User notes the Scrap ID of the newly created Scrap
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Damage" from the Scrap Type dropdown
    And User selects "Weight" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 2
    And the Scrap ID of the newly created Scrap should differ from the one that was noted
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Fix the validation errors and create the Scrap in the same visit
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Abandon a form and create a Scrap on the second attempt
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    And Scrap Name field should be empty
    When User enters a valid Scrap Name
    And User selects "Rejected" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 1
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Submit an empty form and see the mandatory fields complain
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And exactly 3 validation errors should be displayed
    And Scrap Name field should show the error "This field is required"
    And Scrap Type dropdown should show the error "This field is required"
    And UOM dropdown should show the error "This field is required"
    And Matrics dropdown should show no error
    And Description field should show no error
    When User clicks Close "X" button in Scrap popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @negative @p1
  Scenario: Submit without a Scrap Name
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User leaves Scrap Name empty
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    And Scrap Type dropdown should show no error
    And UOM dropdown should show no error
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @negative @p1
  Scenario: Submit without a Scrap Type
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User leaves Scrap Type unselected
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And Scrap Type dropdown should show the error "This field is required"
    And Scrap Name field should show no error
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @negative @p1
  Scenario: Submit without a UOM
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User leaves UOM unselected
    Then Matrics dropdown should show "None"
    And UOM dropdown should show no selection
    When User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And UOM dropdown should show the error "This field is required"
    And Scrap Name field should show no error
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @negative @p2
  Scenario: A Scrap Name of only spaces is refused
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters only spaces in Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @negative @p2
  Scenario: The validation message clears once each field is filled
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks Submit button in Add Scrap popup
    Then Scrap Name field should show the error "This field is required"
    And Scrap Type dropdown should show the error "This field is required"
    And UOM dropdown should show the error "This field is required"
    When User enters a valid Scrap Name
    Then Scrap Name field should show no error
    When User selects "Process" from the Scrap Type dropdown
    Then Scrap Type dropdown should show no error
    When User selects "Length" from the Matrics dropdown
    Then UOM dropdown should show "Meters"
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully

  @appdefect @regression @negative @p2
  Scenario: The UOM error clears once Matrics fills the unit
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks Submit button in Add Scrap popup
    Then UOM dropdown should show the error "This field is required"
    When User selects "Length" from the Matrics dropdown
    Then UOM dropdown should show "Meters"
    And UOM dropdown should show no error
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed


  @regression @negative @p1
  Scenario: Submit with only a Description filled
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a Description
    And User leaves Scrap Name empty
    And User leaves Scrap Type unselected
    And User leaves UOM unselected
    And User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    And Scrap Type dropdown should show the error "This field is required"
    And UOM dropdown should show the error "This field is required"
    And Description field should show no error
    And Description field should hold the description that was entered
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @negative @p1
  Scenario: Clear a name that was typed and submit
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clears the Scrap Name field
    Then Scrap Name field should be empty
    When User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @negative @p2
  Scenario: Submitting twice without fixing anything creates nothing
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    When User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    And Scrap Type dropdown should show the error "This field is required"
    And UOM dropdown should show the error "This field is required"
    When User clicks Close "X" button in Scrap popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @negative @p2
  Scenario: Submit with a Scrap Type chosen but nothing else
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User selects "Damage" from the Scrap Type dropdown
    And User leaves Scrap Name empty
    And User leaves UOM unselected
    And User clicks Submit button in Add Scrap popup
    Then the "Add New Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    And UOM dropdown should show the error "This field is required"
    And Scrap Type dropdown should show no error
    And Scrap Type dropdown should show "Damage"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @negative @p2
  Scenario: The form cannot be submitted or closed while a dropdown is open
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User clicks on Scrap Type dropdown
    Then Scrap Type options should be displayed
    And Submit button should not be reachable while dropdown options are open
    And Close "X" button should not be reachable while dropdown options are open
    When User dismisses the open dropdown options
    Then dropdown options should be closed
    And Submit button should be visible in Add Scrap popup
    And Scrap Name field should hold the name that was entered
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario Outline: The Scrap Name field holds <kept> characters when <typed> are typed
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters <typed> characters in Scrap Name
    Then Scrap Name field should hold exactly <kept> characters
    And Scrap Name field should show no error
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And verify user navigates to "Scraps" list screen

    Examples:
      | typed | kept |
      | 1     | 1    |
      | 2     | 2    |
      | 49    | 49   |
      | 50    | 50   |
      | 51    | 50   |
      | 80    | 50   |

  @regression @bva @p2
  Scenario Outline: The Description field holds <kept> characters when <typed> are typed
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters <typed> characters in Description
    Then Description field should hold exactly <kept> characters
    And Description field should show no error
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And verify user navigates to "Scraps" list screen

    Examples:
      | typed | kept |
      | 1     | 1    |
      | 2     | 2    |
      | 249   | 249  |
      | 250   | 250  |
      | 251   | 250  |
      | 300   | 250  |

  @regression @bva @p1
  Scenario Outline: A Scrap with a <length> character name saves and reads back whole
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters <length> characters in Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    Then Scrap Name field should hold exactly <length> characters
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks on the Scrap record
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should hold exactly <length> characters
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

    Examples:
      | length |
      | 49     |
      | 50     |

  @regression @bva @p2
  Scenario Outline: A Scrap with a <length> character Description saves and reads back whole
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User enters <length> characters in Description
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    Then Description field should hold exactly <length> characters
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks on the Scrap record
    Then the "View Scrap Item" popup should be displayed
    And Description shown should hold exactly <length> characters
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

    Examples:
      | length |
      | 249    |
      | 250    |

  @regression @bva @p2
  Scenario: A Scrap with a one character name is accepted
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters 1 characters in Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    Then Scrap Name field should hold exactly 1 character
    And Scrap Name field should show no error
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 1

  @regression @bva @p2
  Scenario: A padded name is trimmed before the limit is counted
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters 48 characters padded with a space at each end in Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    And the stored Scrap Name should have no leading or trailing spaces
    And the stored Scrap Name should hold exactly 48 characters
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Edge cases ----------

  @regression @edge @p1
  Scenario: Closing the form with data entered asks before discarding it
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    And confirmation message should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @edge @p2
  Scenario: Dismissing the Confirmation Alert leaves the form and its data alone
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Damage" from the Scrap Type dropdown
    And User selects "Weight" from the Matrics dropdown
    And User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User dismisses the Confirmation Alert
    Then Confirmation Alert should be closed
    And the "Add New Scrap Item" popup should remain open
    And Scrap Name field should hold the name that was entered
    And Scrap Type dropdown should show "Damage"
    And Matrics dropdown should show "Weight"
    And UOM dropdown should show "Grams"
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully

  @regression @edge @p2
  Scenario: Closing an untouched form asks nothing
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks Close "X" button in Scrap popup
    Then no Confirmation Alert should be displayed for Scrap
    And the "Add New Scrap Item" popup should be closed
    And Scraps count should be unchanged

  @regression @edge @p2
  Scenario: Reopening the form after closing it shows empty fields
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    And Scrap Name field should be empty
    And Description field should be empty
    And Scrap Type dropdown should show no selection
    And Matrics dropdown should show "None"
    And UOM dropdown should show no selection
    When User clicks Close "X" button in Scrap popup
    Then the "Add New Scrap Item" popup should be closed

  @edge @p2
  Scenario: Rapid Submit clicks create the Scrap only once
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button multiple times quickly
    Then Scrap should be created successfully
    And Scraps count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then only one Scrap with that name should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p2
  Scenario: Rapid Add clicks open only one form
    When User clicks on Add button multiple times quickly
    Then only one "Add New Scrap Item" popup should be displayed
    When User clicks Close "X" button in Scrap popup
    Then the "Add New Scrap Item" popup should be closed
    And verify user navigates to "Scraps" list screen

  @edge @p3
  Scenario: Rapid dropdown taps open only one options overlay
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks on Scrap Type dropdown multiple times quickly
    Then only one dropdown options overlay should be displayed
    When User selects "Process" from the Scrap Type options
    Then dropdown options should be closed
    And Scrap Type dropdown should show "Process"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Add New Scrap Item" popup should be closed


  @regression @edge @p2
  Scenario: Two Scraps whose names differ only in case are both kept
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters the same Scrap Name in a different case
    And User selects "Damage" from the Scrap Type dropdown
    And User selects "Weight" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 2
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: A Scrap created while the search is open appears once the search is cleared
    When User notes the Scraps count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the name of an existing Scrap
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scraps count should have grown by 1

  @appdefect @regression @edge @p2
  Scenario: A Scrap created while a filter is applied is kept and shows once the filter is cleared
    When User clicks on Filter button in Scraps list screen
    Then Filter popup should be displayed
    When User selects the filter chip "Length"
    And User clicks Apply button in Filter popup
    Then Filter popup should be closed
    And Scraps list should be displayed
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Weight" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clears the Scraps filter
    Then Scraps list should be displayed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Opening each dropdown in turn leaves the form usable
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User clicks on Scrap Type dropdown
    Then Scrap Type options should be displayed
    When User dismisses the open dropdown options
    Then dropdown options should be closed
    When User clicks on Matrics dropdown
    Then Matrics options should be displayed
    When User dismisses the open dropdown options
    Then dropdown options should be closed
    When User clicks on UOM dropdown
    Then UOM options should be displayed
    When User dismisses the open dropdown options
    Then dropdown options should be closed
    And Scrap Name field should hold the name that was entered
    When User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p3
  Scenario: Opening and closing the form three times leaves it able to create
    When User notes the Scraps count
    And User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks Close "X" button in Scrap popup
    Then the "Add New Scrap Item" popup should be closed
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks Close "X" button in Scrap popup
    Then the "Add New Scrap Item" popup should be closed
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    And Scrap Name field should be empty
    And Scrap Type dropdown should show no selection
    And Matrics dropdown should show "None"
    And UOM dropdown should show no selection
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully
    And Scraps count should have grown by 1
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Image ----------

  @regression @edge @p2
  Scenario: The Add Image tile opens the image source options
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User clicks the Add Image tile
    Then image source options should be displayed
    When User dismisses the image source options
    Then image source options should be closed
    And the "Add New Scrap Item" popup should remain open
    When User clicks Close "X" button in Scrap popup
    Then the "Add New Scrap Item" popup should be closed

  @realdevice @regression @edge @p2
  Scenario: Create a Scrap with an image
    When User clicks on Add button in Scraps list screen
    Then the "Add New Scrap Item" popup should be displayed
    When User enters a valid Scrap Name
    And User selects "Process" from the Scrap Type dropdown
    And User selects "Length" from the Matrics dropdown
    And User clicks the Add Image tile
    Then image source options should be displayed
    When User chooses an image from the gallery
    Then the chosen image should be shown on the form
    When User clicks Submit button in Add Scrap popup
    Then Scrap should be created successfully


  # ---------- List screen ----------

  @regression @positive @p2
  Scenario: Every Scraps list row carries its code, name, type, metric and UOM
    Then Scraps list should be displayed
    And Scraps count badge should be visible
    And every Scrap row should carry a Scrap ID starting with "#SCA"
    And every Scrap row should carry a name
    And every Scrap row should carry a scrap type
    And every Scrap row should carry a metric
    And every Scrap row should carry a UOM

  @regression @positive @p2
  Scenario: Search the list for a Scrap that does not exist
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters a Scrap Name that does not exist
    And User waits for search results to load
    Then no Scrap results should be displayed
    And empty state message should be displayed for Scraps
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scraps list should be displayed

  @regression @positive @p2
  Scenario: Search narrows the list and closing the search restores it
    When User notes the Scraps count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the name of an existing Scrap
    And User waits for search results to load
    Then system should display matching Scrap results
    And every Scrap row listed should contain the searched text
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scraps count should be unchanged

  @regression @positive @p2
  Scenario: The Sort popup offers every sortable field with both directions
    When User clicks on Sort button in Scraps list screen
    Then Sort popup should be displayed
    And Sort popup should offer the field "Scrap Id"
    And Sort popup should offer the field "Name"
    And Sort popup should offer the field "Scrap Type"
    And Sort popup should offer the field "Metric"
    And Sort popup should offer the field "Uom"
    And Sort popup should offer the field "Status"
    And every sortable field should offer Asc and Desc
    And Apply button should be visible in Sort popup
    When User clicks Close "X" button in Scrap popup
    Then Sort popup should be closed
    And Scraps list should be displayed

  @regression @positive @p2
  Scenario: Sorting by Name ascending reorders the list
    When User notes the Scraps count
    And User clicks on Sort button in Scraps list screen
    Then Sort popup should be displayed
    When User selects "Name" with direction "Asc" in the Sort popup
    And User clicks Apply button in Sort popup
    Then Sort popup should be closed
    And Scraps list should be displayed
    And Scrap rows should be ordered by name ascending
    And Scraps count should be unchanged

  @regression @positive @p2
  Scenario: Sorting by Name descending reorders the list the other way
    When User clicks on Sort button in Scraps list screen
    Then Sort popup should be displayed
    When User selects "Name" with direction "Desc" in the Sort popup
    And User clicks Apply button in Sort popup
    Then Sort popup should be closed
    And Scraps list should be displayed
    And Scrap rows should be ordered by name descending

  @regression @positive @p2
  Scenario: Closing the Sort popup leaves the order alone
    When User clicks on Sort button in Scraps list screen
    Then Sort popup should be displayed
    When User selects "Name" with direction "Asc" in the Sort popup
    And User clicks Apply button in Sort popup
    Then Sort popup should be closed
    And Scraps list should be displayed
    When User notes the order of the Scrap rows
    And User clicks on Sort button in Scraps list screen
    Then Sort popup should be displayed
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Sort popup should be closed
    And Scraps list should be displayed
    And the order of the Scrap rows should be unchanged

  @regression @positive @p2
  Scenario: The Filter popup offers a chip for each value present in the list
    When User clicks on Filter button in Scraps list screen
    Then Filter popup should be displayed
    And Filter popup should offer the group "Status"
    And Filter popup should offer the group "Metric"
    And Filter popup should offer the group "Uom"
    And Filter popup should offer the group "Scrap Type"
    And Filter popup should offer the chip "Length"
    And Filter popup should offer the chip "Weight"
    And every filter chip should start unselected
    And Apply button should be visible in Filter popup
    When User clicks Close "X" button in Scrap popup
    Then Filter popup should be closed
    And Scraps list should be displayed

  @appdefect @regression @positive @p2
  Scenario: Filtering by the metric Length lists only Length scraps
    When User clicks on Filter button in Scraps list screen
    Then Filter popup should be displayed
    When User selects the filter chip "Length"
    Then the filter chip "Length" should be selected
    When User clicks Apply button in Filter popup
    Then Filter popup should be closed
    And Scraps list should be displayed
    And every Scrap row listed should show the metric "Length"
    When User clears the Scraps filter
    Then Scraps list should be displayed

  @appdefect @regression @positive @p2
  Scenario: Filtering by the scrap type Process lists only Process scraps
    When User clicks on Filter button in Scraps list screen
    Then Filter popup should be displayed
    When User selects the filter chip "Process"
    Then the filter chip "Process" should be selected
    When User clicks Apply button in Filter popup
    Then Filter popup should be closed
    And Scraps list should be displayed
    And every Scrap row listed should show the scrap type "Process"
    When User clears the Scraps filter
    Then Scraps list should be displayed

  @regression @positive @p3
  Scenario: Closing the Filter popup leaves the list unfiltered
    When User notes the Scraps count
    And User clicks on Filter button in Scraps list screen
    Then Filter popup should be displayed
    When User selects the filter chip "Length"
    And User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then Filter popup should be closed
    And Scraps list should be displayed
    And Scraps count should be unchanged
