# Notes for this feature (app facts, defects, history): docs/feature-notes/RawMaterialCreation.md
@regression @create
Feature: Create Raw Material via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Raw Materials" feature


  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Raw Materials list screen
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Raw Materials" feature
    Then verify user navigates to "Raw Materials" list screen
    And Raw Materials list should be displayed
    And Raw Materials count badge should be visible
    And Add button should be visible in Raw Materials list screen
    And Search button should be visible in Raw Materials list screen
    And Sort button should be visible in Raw Materials list screen
    And Filter button should be visible in Raw Materials list screen


  # ---------- UI validation ----------

  @positive @p1 @smoke @sanity
  Scenario: Open the Add New Raw Material popup and verify every control
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    And Raw Material Name field should be visible
    And Raw Material Name field should be marked mandatory
    And Raw Material Name field should be empty
    And UOM dropdown should be visible
    And UOM dropdown should be marked mandatory
    And UOM dropdown should show no selection
    And Description field should be visible
    And Description field should be empty
    And Add Image tile should be visible
    And Submit button should be visible in Add Raw Material popup
    And Close "X" button should be visible in Raw Material popup
    When User clicks Close "X" button in Raw Material popup
    Then "Add New Raw Material" popup should be closed
    And verify user navigates to "Raw Materials" list screen

  @regression @positive @p1 @sanity
  Scenario: UOM dropdown lists every unit of measure
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User clicks on UOM dropdown
    Then UOM options sheet should be displayed
    And UOM options should include "Centimeter"
    And UOM options should include "Grams"
    And UOM options should include "Kilo grams"
    And UOM options should include "Kilometer"
    And UOM options should include "Liter"
    And UOM options should include "Meters"
    And UOM options should include "Milligram"
    And UOM options should include "Milliliter"
    And UOM options should include "Millimeter"
    When User dismisses the UOM options sheet
    Then UOM options sheet should be closed
    And UOM dropdown should show no selection
    When User clicks Close "X" button in Raw Material popup
    Then "Add New Raw Material" popup should be closed


  # ---------- Positive ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Create a Raw Material with every field filled
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a valid Raw Material Name
    And User selects "Kilo grams" from the UOM dropdown
    And User enters a Description
    Then Raw Material Name field should hold the name that was entered
    And UOM dropdown should show "Kilo grams"
    And Description field should hold the description that was entered
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully
    And Raw Materials count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Raw Material Name
    And User waits for search results to load
    Then system should display matching Raw Material results
    And the newly created Raw Material row should carry its name and UOM
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Create a Raw Material with the mandatory fields only
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a valid Raw Material Name
    And User selects "Grams" from the UOM dropdown
    And User leaves Description empty
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully
    And Raw Materials count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Raw Material Name
    And User waits for search results to load
    Then system should display matching Raw Material results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Create a Raw Material whose name is padded with spaces
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a Raw Material Name padded with spaces
    And User selects "Meters" from the UOM dropdown
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Raw Material Name
    And User waits for search results to load
    Then system should display matching Raw Material results
    And the stored Raw Material Name should have no leading or trailing spaces
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Create a Raw Material with a name of the maximum 50 characters
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a Raw Material Name of 50 characters
    And User selects "Kilometer" from the UOM dropdown
    Then Raw Material Name field should hold exactly 50 characters
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Raw Material Name
    And User waits for search results to load
    Then system should display matching Raw Material results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Create a Raw Material with special characters in its name
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a Raw Material Name made of special characters
    And User selects "Liter" from the UOM dropdown
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Raw Material Name
    And User waits for search results to load
    Then system should display matching Raw Material results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: A second Raw Material may carry a name that already exists
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a valid Raw Material Name
    And User selects "Grams" from the UOM dropdown
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters the same Raw Material Name again
    And User selects "Grams" from the UOM dropdown
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully
    And Raw Materials count should have grown by 2
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Raw Material Name
    And User waits for search results to load
    Then two Raw Materials with that name should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Selecting a UOM shows it on the dropdown and it can be changed
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User clicks on UOM dropdown
    Then UOM options sheet should be displayed
    When User selects "Kilo grams" from the UOM options
    Then UOM options sheet should be closed
    And UOM dropdown should show "Kilo grams"
    When User clicks on UOM dropdown
    Then UOM options sheet should be displayed
    When User selects "Liter" from the UOM options
    Then UOM options sheet should be closed
    And UOM dropdown should show "Liter"
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Add New Raw Material" popup should be closed

  @edge @p3
  Scenario: Switching the UOM repeatedly keeps the last choice
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User selects "Grams" from the UOM dropdown
    And User selects "Liter" from the UOM dropdown
    And User selects "Millimeter" from the UOM dropdown
    Then UOM dropdown should show "Millimeter"
    When User enters a valid Raw Material Name
    And User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Raw Material Name
    And User waits for search results to load
    Then system should display matching Raw Material results
    When User clicks on the Raw Material record
    Then "View Raw Material" popup should be displayed
    And UOM dropdown should show "Millimeter"
    When User clicks Close "X" button in Raw Material popup
    Then "View Raw Material" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Submit an empty form and see both mandatory fields complain
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User clicks Submit button in Add Raw Material popup
    Then "Add New Raw Material" popup should remain open
    And Raw Material Name field should show the error "This field is required"
    And UOM dropdown should show the error "Please select a UOM"
    And Description field should show no error
    When User clicks Close "X" button in Raw Material popup
    Then "Add New Raw Material" popup should be closed
    And Raw Materials count should be unchanged

  @regression @negative @p1
  Scenario: Submit without a name
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User leaves Raw Material Name empty
    And User selects "Kilo grams" from the UOM dropdown
    When User clicks Submit button in Add Raw Material popup
    Then "Add New Raw Material" popup should remain open
    And Raw Material Name field should show the error "This field is required"
    And UOM dropdown should show no error
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Add New Raw Material" popup should be closed
    And Raw Materials count should be unchanged

  @regression @negative @p1
  Scenario: Submit without a UOM
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a valid Raw Material Name
    And User leaves UOM unselected
    When User clicks Submit button in Add Raw Material popup
    Then "Add New Raw Material" popup should remain open
    And UOM dropdown should show the error "Please select a UOM"
    And Raw Material Name field should show no error
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Add New Raw Material" popup should be closed
    And Raw Materials count should be unchanged

  @regression @negative @p2
  Scenario: A name of only spaces is refused
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters only spaces in Raw Material Name
    And User selects "Grams" from the UOM dropdown
    When User clicks Submit button in Add Raw Material popup
    Then "Add New Raw Material" popup should remain open
    And Raw Material Name field should show the error "This field is required"
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Add New Raw Material" popup should be closed
    And Raw Materials count should be unchanged

  @regression @negative @p2
  Scenario: The validation message clears once the field is filled
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material Name field should show the error "This field is required"
    And UOM dropdown should show the error "Please select a UOM"
    When User enters a valid Raw Material Name
    Then Raw Material Name field should show no error
    When User selects "Kilo grams" from the UOM dropdown
    Then UOM dropdown should show no error
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully


  # ---------- Field validation ----------

  @regression @negative @p2
  Scenario: The Name field keeps only 50 characters
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters 80 characters in Raw Material Name
    Then Raw Material Name field should hold exactly 50 characters
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Add New Raw Material" popup should be closed

  @regression @negative @p2
  Scenario: The Description field keeps only 250 characters
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters 300 characters in Description
    Then Description field should hold exactly 250 characters
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Add New Raw Material" popup should be closed


  # ---------- Edge cases ----------

  @regression @edge @p1
  Scenario: Closing the form with data entered asks before discarding it
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a valid Raw Material Name
    And User selects "Kilo grams" from the UOM dropdown
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    And confirmation message should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Add New Raw Material" popup should be closed
    And Raw Materials count should be unchanged

  @regression @edge @p2
  Scenario: Dismissing the Confirmation Alert leaves the form and its data alone
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a valid Raw Material Name
    And User selects "Liter" from the UOM dropdown
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User dismisses the Confirmation Alert
    Then Confirmation Alert should be closed
    And "Add New Raw Material" popup should remain open
    And Raw Material Name field should hold the name that was entered
    And UOM dropdown should show "Liter"
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully

  @regression @edge @p2
  Scenario: Closing an untouched form asks nothing
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User clicks Close "X" button in Raw Material popup
    Then no Confirmation Alert should be displayed for Raw Material
    And "Add New Raw Material" popup should be closed
    And Raw Materials count should be unchanged

  @regression @edge @p2
  Scenario: Reopening the form after closing it shows empty fields
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a valid Raw Material Name
    And User selects "Grams" from the UOM dropdown
    When User clicks Close "X" button in Raw Material popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then "Add New Raw Material" popup should be closed
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    And Raw Material Name field should be empty
    And UOM dropdown should show no selection
    And Description field should be empty
    When User clicks Close "X" button in Raw Material popup
    Then "Add New Raw Material" popup should be closed

  @edge @p2
  Scenario: Rapid Submit clicks create the Raw Material only once
    When User notes the Raw Materials count
    And User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a valid Raw Material Name
    And User selects "Kilo grams" from the UOM dropdown
    When User clicks Submit button multiple times quickly
    Then Raw Material should be created successfully
    And Raw Materials count should have grown by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Raw Material Name
    And User waits for search results to load
    Then only one Raw Material with that name should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p2
  Scenario: Rapid Add clicks open only one form
    When User clicks on Add button multiple times quickly
    Then only one "Add New Raw Material" popup should be displayed
    When User clicks Close "X" button in Raw Material popup
    Then "Add New Raw Material" popup should be closed
    And verify user navigates to "Raw Materials" list screen


  # ---------- Image ----------

  @regression @edge @p2
  Scenario: The Add Image tile opens the image source options
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User clicks the Add Image tile
    Then image source options should be displayed
    When User dismisses the image source options
    Then image source options should be closed
    And "Add New Raw Material" popup should remain open
    When User clicks Close "X" button in Raw Material popup
    Then "Add New Raw Material" popup should be closed

  @realdevice @regression @edge @p2
  Scenario: Create a Raw Material with an image
    When User clicks on Add button in Raw Materials list screen
    Then "Add New Raw Material" popup should be displayed
    When User enters a valid Raw Material Name
    And User selects "Kilo grams" from the UOM dropdown
    And User clicks the Add Image tile
    Then image source options should be displayed
    When User chooses an image from the gallery
    Then the chosen image should be shown on the form
    When User clicks Submit button in Add Raw Material popup
    Then Raw Material should be created successfully


  # ---------- List screen ----------

  @regression @positive @p2
  Scenario: Search the list for a Raw Material that does not exist
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters a Raw Material Name that does not exist
    And User waits for search results to load
    Then no Raw Material results should be displayed
    And empty state message should be displayed for Raw Materials
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p3
  Scenario: Sort options open from the list screen
    When User clicks on Sort button in Raw Materials list screen
    Then Sort options should be displayed for Raw Materials
    When User dismisses the Sort options
    Then Sort options should be closed
    And verify user navigates to "Raw Materials" list screen

  @regression @positive @p3
  Scenario: Filter options open from the list screen
    When User clicks on Filter button in Raw Materials list screen
    Then Filter options should be displayed for Raw Materials
    When User dismisses the Filter options
    Then Filter options should be closed
    And verify user navigates to "Raw Materials" list screen

  @regression @positive @p2
  Scenario: Sorting by Name puts the list in order, both ways
    When User clicks on Sort button in Raw Materials list screen
    Then Sort options should be displayed for Raw Materials
    When User sorts Raw Materials by "Name" ascending
    Then Raw Materials should be listed in ascending order of name
    When User clicks on Sort button in Raw Materials list screen
    And User sorts Raw Materials by "Name" descending
    Then Raw Materials should be listed in descending order of name
    When User clicks on Sort button in Raw Materials list screen
    And User sorts Raw Materials by "Name" ascending
    Then Raw Materials should be listed in ascending order of name

  @appfieldmissing @regression @positive @p2
  Scenario: Filtering by Active keeps the active Raw Materials
    And User has a Raw Material to edit
    When User filters Raw Materials by "Active"
    Then the filtered list should hold no more Raw Materials than before
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Raw Material Name being edited
    And User waits for search results to load
    Then system should display matching Raw Material results
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p3
  Scenario: Every row shows its code, name and unit of measure
    Then every Raw Material row should carry a code starting with hash RMA
    And every Raw Material row should carry a name and a unit of measure
