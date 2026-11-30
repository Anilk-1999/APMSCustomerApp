@regression @create
Feature: Create Holiday via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Holidays" feature

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Holidays list screen and verify the list
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Holidays" feature
    Then verify user navigates to "Holidays" list screen
    Then Holidays list should be displayed
    And Holidays header should show the number of Holidays
    And every rendered Holiday row should show an id, a name, a status, a date and a Holiday Type
    And Add "+" button should be visible in Holidays list
    And Search button should be visible in Holidays list
    And Sort button should be visible in Holidays list
    And Filter button should be visible in Holidays list

  # ---------- Open the Add New Holiday popup ----------

  @navigation @p1 @sanity
  Scenario: Open Add New Holiday popup and verify all fields
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    And Holiday Name field should show the hint "Holiday Name *"
    And Holiday Name field should be empty
    And Holiday Date field should show the hint "Holiday Date *"
    And Holiday Date field should remain empty
    And National Holiday switch should be labelled "Is National Holiday"
    And Holiday popup button should read "Submit"
    And Close "X" button should be visible in Holiday popup
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  # ---------- Positive ----------

  @regression @positive @p1 @smoke @sanity
  Scenario: Create Holiday with mandatory fields only
    When User notes the Holidays count
    And User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters valid Holiday Name
    Then Holiday Name field should contain the entered Holiday Name
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker OK button
    Then Holiday date picker should be closed
    And Holiday Date field should show the selected date
    When User clicks Submit button in Holiday popup
    Then Holiday should be created successfully
    And Holidays count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should show the selected Holiday Date
    And Holiday row should show Status "Active"
    And Holiday row should show Holiday Type "State"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @positive @p1 @sanity @e2e
  Scenario: Create Holiday with National Holiday switched on
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters valid Holiday Name
    Then Holiday Name field should contain the entered Holiday Name
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User taps the National Holiday switch
    And User clicks Submit button in Holiday popup
    Then Holiday should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should show Holiday Type "National"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @positive @p2
  Scenario: Create Holiday with National Holiday switched on and back off
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters valid Holiday Name
    Then Holiday Name field should contain the entered Holiday Name
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User taps the National Holiday switch
    And User taps the National Holiday switch
    And User clicks Submit button in Holiday popup
    Then Holiday should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should show Holiday Type "State"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @appdefect @positive @p2
  Scenario: Create Holiday with leading and trailing spaces in Holiday Name
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters Holiday Name with leading and trailing spaces
    And User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User clicks Submit button in Holiday popup
    Then Holiday should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks on the Holiday record
    Then "View Holiday" popup should be displayed
    And Holiday Name in the popup should equal the entered Holiday Name
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @positive @p2
  Scenario: Create Holiday with special characters in Holiday Name
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters Holiday Name with special characters
    Then Holiday Name field should contain the entered Holiday Name
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User clicks Submit button in Holiday popup
    Then Holiday should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks on the Holiday record
    Then "View Holiday" popup should be displayed
    And Holiday Name in the popup should equal the entered Holiday Name
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @positive @p2
  Scenario: Create Holiday with a 50-character Holiday Name
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters a Holiday Name of 50 characters
    Then Holiday Name field should contain the entered Holiday Name
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User clicks Submit button in Holiday popup
    Then Holiday should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @positive @p2
  Scenario: Create a second Holiday on a date that already has one
    Given another Holiday already exists on a known date
    When User notes the Holidays count
    And User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters valid Holiday Name
    And User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects the date of the other Holiday
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User clicks Submit button in Holiday popup
    Then Holiday should be created successfully
    And Holidays count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should show the selected Holiday Date
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Create Holiday without Holiday Name
    When User notes the Holidays count
    And User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User clicks Submit button in Holiday popup
    Then Holiday Name field should show "This field is required"
    And Holiday Date field should not show an error
    And Holiday popup should still be displayed
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    And Holidays count should be unchanged
    And User should return to Holidays list screen

  @regression @negative @p1
  Scenario: Create Holiday without Holiday Date
    When User notes the Holidays count
    And User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters valid Holiday Name
    Then Holiday Name field should contain the entered Holiday Name
    And Holiday Date field should remain empty
    When User clicks Submit button in Holiday popup
    Then Holiday Date field should show "This field is required"
    And Holiday Name field should not show an error
    And Holiday popup should still be displayed
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    And Holidays count should be unchanged
    And User should return to Holidays list screen

  @regression @negative @p1
  Scenario: Submit an empty Add New Holiday popup
    When User notes the Holidays count
    And User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User clicks Submit button in Holiday popup
    Then Holiday Name field should show "This field is required"
    And Holiday Date field should show "This field is required"
    And Holiday popup should still be displayed
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    And Holidays count should be unchanged
    And User should return to Holidays list screen

  @regression @negative @p2
  Scenario: Create Holiday with only spaces in Holiday Name
    When User notes the Holidays count
    And User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters only spaces in Holiday Name
    And User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User clicks Submit button in Holiday popup
    Then Holiday Name field should show "This field is required"
    And Holiday popup should still be displayed
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    And Holidays count should be unchanged
    And User should return to Holidays list screen

  @regression @negative @p2
  Scenario: Holiday Name accepts at most 50 characters
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User types 51 characters into Holiday Name
    Then Holiday Name field should hold exactly 50 characters
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    And User should return to Holidays list screen

  # ---------- Date picker ----------

  @regression @negative @p2
  Scenario: Date picker opens on today and refuses past dates
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    And date picker should open on today's date
    And calendar grid should be visible in date picker
    And date picker OK button should be visible
    And date picker Cancel button should be visible
    And today should be selectable in the date picker
    And yesterday should not be selectable in the date picker
    When User clicks date picker Cancel button
    Then Holiday date picker should be closed
    And Holiday Date field should remain empty
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    And User should return to Holidays list screen

  @regression @negative @p2
  Scenario: Close date picker without selecting a date
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters valid Holiday Name
    And User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker Cancel button
    Then Holiday date picker should be closed
    And Holiday Date field should remain empty
    And "Add New Holiday" popup should be displayed
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    And User should return to Holidays list screen

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid multiple Submit clicks
    When User notes the Holidays count
    And User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters valid Holiday Name
    And User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User clicks Submit button multiple times
    Then Holiday should be created successfully
    And Holidays count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And exactly one Holiday should be listed with the entered Holiday Name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @edge @p3
  Scenario: Rapid Holiday Date field clicks
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User clicks Holiday Date field multiple times quickly
    Then only one Holiday date picker should be displayed
    When User clicks date picker Cancel button
    Then Holiday date picker should be closed
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    And User should return to Holidays list screen

  # ---------- Close behaviour ----------

  @regression @edge @p2
  Scenario: Close popup after typing a name asks for confirmation and discards it
    When User notes the Holidays count
    And User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters valid Holiday Name
    Then Holiday Name field should contain the entered Holiday Name
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    And Holidays count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then no Holiday should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @edge @p2
  Scenario: Dismissing the exit confirmation keeps the typed Holiday Name
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User enters valid Holiday Name
    Then Holiday Name field should contain the entered Holiday Name
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User dismisses the Confirmation Alert
    Then the Confirmation Alert should be closed
    And "Add New Holiday" popup should be displayed
    And Holiday Name field should contain the entered Holiday Name
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    And User should return to Holidays list screen

  @edge @p3
  Scenario: Closing an untouched popup needs no confirmation and reopens empty
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks on "+ Add" button in Holidays list screen
    Then "Add New Holiday" popup should be displayed
    And Holiday Name field should be empty
    And Holiday Date field should remain empty
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    And User should return to Holidays list screen
