# Notes for this feature (app facts, defects, history): docs/feature-notes/ProductSetupTypeUpdate.md
@regression @update
Feature: Update Product Setup Type via Configuration Module

  Background:
    Given User is on the "Product Setup Types" list screen


  # ---------- Navigation - reaching the Edit form ----------

  @navigation @p1 @sanity
  Scenario: Swipe a record to reveal Edit and Delete and open the Edit form
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Product" section is displayed
    When User clicks on "Product Setup Types" feature
    Then verify user navigates to "Product Setup Types" list screen
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    Then Edit option should be visible
    And Delete option should be visible
    When User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @navigation @p1 @sanity
  Scenario: Verify every element on the Edit Product Setup Type popup
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    And Product Setup Type image with edit pencil should be visible
    And Product Setup Name field should be pre-filled and editable
    And Description field should be pre-filled and editable
    And Machine Output Timer field should be pre-filled
    And Product Setup Timer field should be pre-filled
    And Save button should be visible in Edit Product Setup Type popup
    And Submit button should not be visible in Edit popup
    And Close "X" button should be visible in popup header
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Updating fields ----------

  @regression @navigation @p1 @sanity
  Scenario: Update the Product Setup Name
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters updated Product Setup Name
    Then Product Setup Name field should retain the entered value
    When User clicks Save button
    Then Product Setup Type should be updated successfully
    And Edit Product Setup Type popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    And User verifies Product Setup Type appears in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1 @sanity
  Scenario: Update the Description
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Description field
    And User enters updated Description
    Then Description field should retain the entered value
    When User clicks Save button
    Then Product Setup Type should be updated successfully
    And Edit Product Setup Type popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1
  Scenario: Update the Machine Output Timer
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    And Machine Output Timer field should be pre-filled
    When User taps Machine Output Timer field
    Then "Select Duration" popup should be displayed
    When User selects 0 hour 2 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then "Select Duration" popup should be closed
    And Machine Output Timer field should show the duration that was set
    When User clicks Save button
    Then Product Setup Type should be updated successfully
    And Edit Product Setup Type popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1
  Scenario: Update the Product Setup Timer
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    And Product Setup Timer field should be pre-filled
    When User taps Product Setup Timer field
    Then "Select Duration" popup should be displayed
    When User selects 0 hour 3 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then "Select Duration" popup should be closed
    And Product Setup Timer field should show the duration that was set
    When User clicks Save button
    Then Product Setup Type should be updated successfully
    And Edit Product Setup Type popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1 @e2e
  Scenario: Update every field in one edit
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters updated Product Setup Name
    And User clears Description field
    And User enters updated Description
    And User taps Machine Output Timer field
    And User selects 0 hour 4 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User taps Product Setup Timer field
    And User selects 0 hour 5 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Save button
    Then Product Setup Type should be updated successfully
    And Edit Product Setup Type popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p1
  Scenario: An update survives a save and reopen
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters updated Product Setup Name
    And User clears Description field
    And User enters updated Description
    And User taps Machine Output Timer field
    And User selects 0 hour 6 minutes 0 seconds on the duration picker
    And User clicks Save button on the duration picker
    And User clicks Save button
    Then Product Setup Type should be updated successfully
    When User clicks search close X button
    Then search field should be closed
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
    When User clicks Close "X" button on Product Setup Type popup
    Then "View Product Setup Type" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Saving with nothing changed keeps the record as it was
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    And User notes every value on the Edit form
    When User clicks Save button
    Then Product Setup Type should be updated successfully
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    And every value on the Edit form should be unchanged
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- The duration picker from the Edit form ----------

  @regression @navigation @p1
  Scenario: The picker opens on the timer the Edit form already holds
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    And Machine Output Timer field should be pre-filled
    When User taps Machine Output Timer field
    Then "Select Duration" popup should be displayed
    And hour minute and second wheels should be visible on the duration picker
    And Save button should be visible on the duration picker
    And Close "X" button should be visible on the duration picker
    When User clicks Close "X" button on duration picker
    Then "Select Duration" popup should be closed
    And Machine Output Timer field should be unchanged
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @negative @p1
  Scenario: A duration under one minute is refused on the Edit form too
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User taps Machine Output Timer field
    Then "Select Duration" popup should be displayed
    When User selects 0 hour 0 minutes 2 seconds on the duration picker
    And User clicks Save button on the duration picker
    Then "Duration should be at least 1 minute" alert should be displayed
    And "Select Duration" popup should be displayed
    When User clicks Close "X" button on duration picker
    Then "Select Duration" popup should be closed
    And Machine Output Timer field should be unchanged
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Validation on the Edit form ----------

  @negative @p1
  Scenario: Clearing the name and saving is refused
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User clicks Save button
    Then "This field is required" error should be displayed for Product Setup Name
    And "Edit Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @negative @p2
  Scenario: A name of only spaces is refused on the Edit form
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters only spaces in Product Setup Name field
    And User clicks Save button
    Then "This field is required" error should be displayed for Product Setup Name
    And "Edit Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: The Description can be emptied and saved
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Description field
    And User clicks Save button
    Then Product Setup Type should be updated successfully
    And Edit Product Setup Type popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- What the Name field accepts on Edit ----------

  @regression @navigation @p2
  Scenario: Rename a Product Setup Type to a name with special characters
    And User has a Product Setup Type of its own to rename
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters special characters in Product Setup Name field
    Then Product Setup Name field should retain the entered value
    When User clicks Save button
    Then Product Setup Type should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Rename a Product Setup Type to a maximum length name
    And User has a Product Setup Type of its own to rename
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters maximum length Product Setup Name
    Then Product Setup Name field should retain the entered value
    When User clicks Save button
    Then Product Setup Type should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @navigation @p2
  Scenario: Two Product Setup Types can be renamed to the same name
    And User has already created two Product Setup Types
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters the other existing Product Setup Name
    And User clicks Save button
    Then Product Setup Type should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Discarding an edit ----------

  @edge @p1
  Scenario: Closing an edit that holds changes asks before discarding them
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters updated Product Setup Name
    And User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    And confirmation message should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    And the change should not have been saved
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @edge @p2
  Scenario: Closing an untouched edit needs no confirmation
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then no Confirmation Alert should be displayed
    And popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @edge @p2
  Scenario: Dismissing the Confirmation Alert leaves the edit and its changes alone
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters updated Product Setup Name
    And User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks Close "X" button on the confirmation popup
    Then Confirmation Alert should be closed
    And "Edit Product Setup Type" popup should be displayed
    And Product Setup Name field should retain the entered value
    When User clicks Close "X" button on Product Setup Type popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Image on the Edit form ----------

  @regression @navigation @p2
  Scenario: The avatar pencil on the Edit form opens the image picker sheet
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clicks the Product Setup Type image edit pencil
    Then image picker sheet should be displayed
    And "Take a Photo" option should be visible
    And "Choose from Gallery" option should be visible
    When User dismisses the image picker sheet
    Then image picker sheet should be closed
    And "Edit Product Setup Type" popup should be displayed
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @regression @upload @realdevice @navigation @p2
  Scenario: Change the image on an existing Product Setup Type
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clicks the Product Setup Type image edit pencil
    And User chooses an image from the gallery
    Then Product Setup Type image should be attached
    When User clicks Save button
    Then Product Setup Type should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list


  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid Save clicks update the record only once
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    And User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    When User clears Product Setup Name field
    And User enters updated Product Setup Name
    And User clicks Save button multiple times quickly
    Then Product Setup Type should be updated successfully
    When User clicks search close X button
    Then search field should be closed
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

  @edge @p3
  Scenario: Swiping a second record closes the first record's actions
    And User has already created two Product Setup Types
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    Then Edit option should be visible
    When User swipes Product Setup Type record from left to right
    Then row actions should be hidden
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list

  @appfieldmissing @regression @edge @p2
  Scenario: The Edit form shows the record id
    And User has already created a Product Setup Type
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Setup Name
    And User waits for search results to load
    Then system should display matching Product Setup Type results
    When User swipes Product Setup Type record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Product Setup Type" popup should be displayed
    And Product Setup Type ID should be visible in Edit popup
    And Product Setup Type ID shown on Edit should start with hash STA
    When User clicks Close "X" button on Product Setup Type popup
    Then popup should be closed without saving data
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Product Setup Type should be navigate into "Product Setup Types" list
