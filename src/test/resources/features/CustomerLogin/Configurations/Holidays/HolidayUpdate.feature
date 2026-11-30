@regression @update
Feature: Update Holiday via Swipe Action from Holidays List

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Holidays" feature
    And User has already created a Holiday

  # ---------- Navigation - search, swipe and Edit ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Holiday popup and verify all fields
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Holidays" feature
    Then verify user navigates to "Holidays" list screen
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    And Holiday ID in the popup should match the Holiday row
    And Holiday Name in the popup should match the Holiday row
    And Holiday Date in the popup should match the Holiday row
    And Holiday Name field should show the hint "Holiday Name *"
    And Holiday Date field should show the hint "Holiday Date *"
    And National Holiday switch should be labelled "Is National Holiday"
    And Holiday popup button should read "Save"
    And Close "X" button should be visible in Holiday popup
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  # ---------- Positive - field updates ----------

  @regression @positive @p2
  Scenario: Update Holiday Name only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User updates Holiday Name with a valid value
    Then Holiday Name field should contain the entered Holiday Name
    When User clicks Save button in Holiday popup
    Then Holiday should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should keep the Holiday ID it had before
    And Holiday row should show the Holiday Date it had before
    And Holiday row should show the Holiday Type it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @positive @p2
  Scenario: Update Holiday Date only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a different future Holiday Date
    And User clicks date picker OK button
    Then Holiday date picker should be closed
    And Holiday Date field should show the selected date
    When User clicks Save button in Holiday popup
    Then Holiday should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should show the selected Holiday Date
    And Holiday row should keep the Holiday ID it had before
    And Holiday row should show the Holiday Type it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @positive @p2
  Scenario: Update National Holiday switch only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User taps the National Holiday switch
    And User clicks Save button in Holiday popup
    Then Holiday should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should show the opposite Holiday Type to before
    And Holiday row should keep the Holiday ID it had before
    And Holiday row should show the Holiday Date it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @positive @p1 @sanity
  Scenario: Update Holiday with all editable fields
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User updates Holiday Name with a valid value
    Then Holiday Name field should contain the entered Holiday Name
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a different future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User taps the National Holiday switch
    And User clicks Save button in Holiday popup
    Then Holiday should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should keep the Holiday ID it had before
    And Holiday row should show the selected Holiday Date
    And Holiday row should show the opposite Holiday Type to before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @appdefect @positive @p2
  Scenario: Update Holiday Name with leading and trailing spaces
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User enters Holiday Name with leading and trailing spaces
    And User clicks Save button in Holiday popup
    Then Holiday should be updated successfully
    When User clicks search close X button
    Then search field should be closed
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
  Scenario: Update Holiday to a date that already has a Holiday
    Given another Holiday already exists on a known date
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects the date of the other Holiday
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User clicks Save button in Holiday popup
    Then Holiday should be updated successfully
    When User clicks search close X button
    Then search field should be closed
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

  @regression @negative @p3
  Scenario: Save without making any changes
    When User notes the Holidays count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User clicks Save button in Holiday popup
    Then Holiday should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should keep the Holiday ID it had before
    And Holiday row should show the Holiday Date it had before
    And Holiday row should show the Holiday Type it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Holidays count should be unchanged
    And User should return to Holidays list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Update Holiday without Holiday Name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User clears Holiday Name
    And User clicks Save button in Holiday popup
    Then Holiday Name field should show "This field is required"
    And Holiday Date field should not show an error
    And Holiday popup should still be displayed
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should keep the Holiday ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @negative @p2
  Scenario: Update Holiday with only spaces in Holiday Name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User enters only spaces in Holiday Name
    And User clicks Save button in Holiday popup
    Then Holiday Name field should show "This field is required"
    And Holiday popup should still be displayed
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @negative @p2
  Scenario: Holiday Name accepts at most 50 characters during update
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User types 51 characters into Holiday Name
    Then Holiday Name field should hold exactly 50 characters
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  # ---------- Date picker ----------

  @regression @negative @p2
  Scenario: Date picker opens on the saved date and Cancel keeps it
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    And date picker should open on the Holiday's saved date
    When User clicks date picker Cancel button
    Then Holiday date picker should be closed
    And Holiday Date in the popup should match the Holiday row
    When User clicks Close "X" button in Holiday popup
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  # ---------- Close behaviour ----------

  @regression @negative @p2
  Scenario: Closing Edit after a name change discards the new name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User updates Holiday Name with a valid value
    And User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Holiday Name
    And User waits for search results to load
    Then no Holiday should be listed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should keep the Holiday ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  @regression @negative @p2
  Scenario: Closing Edit after a date change discards the new date
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User clicks Holiday Date field
    Then Holiday date picker should be displayed
    When User selects a different future Holiday Date
    And User clicks date picker OK button
    Then Holiday Date field should show the selected date
    When User clicks Close "X" button in Holiday popup
    Then exit Confirmation Alert should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then Holiday popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    And Holiday row should show the Holiday Date it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Holidays list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid multiple Save clicks
    When User notes the Holidays count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And User verifies Holiday appears in list
    When User swipes Holiday record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Holiday record
    Then "Edit Holiday" popup should be displayed
    When User updates Holiday Name with a valid value
    And User clicks Save button multiple times quickly in Holiday popup
    Then Holiday should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Holiday Name
    And User waits for search results to load
    Then system should display matching Holidays
    And exactly one Holiday should be listed with the entered Holiday Name
    And User verifies Holiday appears in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Holidays count should be unchanged
    And User should return to Holidays list screen
