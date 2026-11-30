# Notes for this feature (app facts, defects, history): docs/feature-notes/HealthParameterCreation.md
@regression @create @healthparameter
Feature: Create Health Parameters on a machine

  Health Parameters belong to a machine: Machines > long-press the machine > Action Menus > Health Parameters.
  The suite works on its own test machine, so the list holds only what this suite created.
  Parameter and UOM values are tenant master data: every scenario picks from what the dropdown offers,
  except the Count rule, which is about the Count parameter itself.

  A create counts as passed only when the app reports "Record created successfully", the list gains exactly
  one row with the submitted Data Source, Parameter Name and UOM, and View Health shows every value the form
  held when it was submitted. A refusal counts as passed only when the app names the problem and the list
  gains no row.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature
    And User has a machine for Health Parameters
    And User is on the Health Parameters list of the Health test machine

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Health Parameters opens from the machine's Action Menus
    When User clicks the back arrow on the Health Parameters list
    Then Machines list should be displayed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health test machine name in search
    And User waits for search results to load
    Then the Health test machine should be the only machine listed
    When User long presses the Health test machine
    Then Action Menus should be displayed
    And Action Menus should offer "Health Parameters"
    And Action Menus should offer "Health Register Sort"
    When User taps "Health Parameters" in Action Menus
    Then Health Parameters list should be displayed for the Health test machine
    And Health Parameters breadcrumb should read "Configuration > Machines > Health Parameters"
    And Health Parameters header should read "All Health Parameter Information In This Machine"
    And Health Parameters header should show the number of health parameters
    And Health Parameters list should offer Search, Add, Sort and Filter

  @navigation @p1 @sanity
  Scenario: Add New Health opens with every common field and its back arrow returns to the list
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    And Health breadcrumb should read "Configuration > Machines > Health Parameter > Add"
    And Health field "Health Name" should show the hint "Health Name *"
    And Health field "Health Name" should be empty
    And Health field "Description" should show the hint "Description"
    And Health field "Hardware Description" should show the hint "Hardware Description"
    And Health dropdown "Data Source" should be empty and enabled
    And Health dropdown "Machine Status" should be empty and enabled
    And Health note "Default : If machine is Run / Wait / Stop." should be displayed
    And Health dropdown "Parameter Name" should be empty and disabled
    And Health dropdown "UOM" should be empty and disabled
    And Health Timeout toggle should be off
    And Upload PDF should be marked mandatory with no file attached
    And Upload Image should be marked mandatory and read "(0/2 Uploaded)"
    And Health form button should read "Submit"
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    And Health Parameters header should show the noted count

  # ---------- Positive - Analog ----------

  @analog @devicekeyboard @positive @p1 @smoke @sanity @e2e
  Scenario: Create an Analog Health Parameter with every field — Range Both, Running, 2 decimals and a Health Timeout
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User enters "Analog description @#1" in the Health field "Description"
    Then Health field "Description" should hold "Analog description @#1"
    When User enters "Hardware: PT100 / rev-2" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Hardware: PT100 / rev-2"
    When User opens the Health dropdown "Data Source"
    Then the open Health dropdown should offer exactly "Analog, Digital Counter, Digital Duration, Digital Meter, Digital Status, Manual"
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    And Health dropdown "Machine Status" should read "Default"
    And Health dropdown "Machine Status" should be enabled
    And the Health form should show "Parameter Name, UOM, Range Type, No of Decimal, Safe Min, Safe Max, Critical Min, Critical Max, Health Timeout" and not show "Safe, Critical, Add status and values, Set Reminder, Add Users"
    When User opens the Health dropdown "Machine Status"
    Then the open Health dropdown should offer exactly "Default, Running"
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    When User selects "Running" in the Health dropdown "Machine Status"
    Then Health dropdown "Machine Status" should read "Running"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the last offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    And Health dropdown "Range Type" should read "Both"
    And Health dropdown "Range Type" should be enabled
    When User opens the Health dropdown "Range Type"
    Then the open Health dropdown should offer exactly "Both, Upper Limit Only, Lower Limit Only"
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    And Health field "Safe Min" should show the prefix "≥"
    And Health field "Safe Max" should show the prefix "≤"
    And Health field "Critical Min" should show the prefix "<"
    And Health field "Critical Max" should show the prefix ">"
    And Health dropdown "No of Decimal" should read "0"
    When User opens the Health dropdown "No of Decimal"
    Then the open Health dropdown should offer exactly "0, 1, 2, 3, 4"
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    When User selects "2" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "2"
    When User taps the Health field "Safe Min"
    Then the numeric keypad should be shown
    When User closes the keypad
    Then the numeric keypad should be hidden
    When User enters "10.5" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10.5"
    When User enters "20.25" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20.25"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    And Reserved Range should read "Lower : 5 - 10.5" and "Upper : 20.25 - 25" followed by the chosen UOM
    And Health Timeout toggle should be off
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    And Health field "Stop Trigger" should show the hint "Stop Trigger *"
    And Health field "Stop Trigger" should be empty
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    And Select Duration should read "00:00"
    And Select Duration wheels should read "0 hour", "0 min" and "0 sec"
    When User closes Select Duration with its X
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should be empty
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 0
    And User turns the "min" wheel of Select Duration to 2
    And User turns the "sec" wheel of Select Duration to 3
    Then Select Duration wheels should read "0 hour", "2 min" and "3 sec"
    And Select Duration should read "02:03"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "2m 3s"
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    And Select Duration wheels should read "0 hour", "2 min" and "3 sec"
    When User closes Select Duration with its X
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "2m 3s"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @positive @p1 @sanity @devicekeyboard
  Scenario: Create an Analog Health Parameter with Range Upper Limit Only after the UOM list follows a changed Parameter Name
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    And Health dropdown "UOM" should be empty and disabled
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should be enabled
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the last offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User selects another Parameter Name with a different UOM list
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    And the UOM dropdown should offer a different list than the first Parameter Name did
    When User selects the first offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User selects "Upper Limit Only" in the Health dropdown "Range Type"
    Then Health dropdown "Range Type" should read "Upper Limit Only"
    And the Health form should show "Safe, Critical" and not show "Safe Min, Safe Max, Critical Min, Critical Max"
    And Health field "Safe" should show the prefix "≤"
    And Health field "Critical" should show the prefix ">"
    When User enters "50" in the Health field "Safe"
    Then Health field "Safe" should hold "50"
    When User enters "80" in the Health field "Critical"
    Then Health field "Critical" should hold "80"
    And Reserved Range should read "50 - 80" followed by the chosen UOM
    And Health Timeout toggle should be off
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @positive @p1 @devicekeyboard
  Scenario: Create an Analog Health Parameter with Range Lower Limit Only, a Parameter Name found by search and a timeout in hours
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    When User opens the Health dropdown "Parameter Name"
    Then the open Health dropdown should offer a search box
    When User searches the open Health dropdown for the first three letters of its first option
    Then every option in the open Health dropdown should contain the searched letters
    When User picks the first Parameter Name the search offers
    Then the Health dropdown options should be closed
    And Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the first offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User selects "Lower Limit Only" in the Health dropdown "Range Type"
    Then Health dropdown "Range Type" should read "Lower Limit Only"
    And Health field "Safe" should show the prefix "≥"
    And Health field "Critical" should show the prefix "<"
    When User enters "30" in the Health field "Safe"
    Then Health field "Safe" should hold "30"
    When User enters "10" in the Health field "Critical"
    Then Health field "Critical" should hold "10"
    And Reserved Range should read "30 - 10" followed by the chosen UOM
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 1
    And User turns the "min" wheel of Select Duration to 2
    And User turns the "sec" wheel of Select Duration to 3
    Then Select Duration wheels should read "1 hour", "2 min" and "3 sec"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "1h 2m 3s"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @positive @p1
  Scenario: Create an Analog Health Parameter with only the mandatory fields after the exit alert keeps the typed name
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    And the Health exit alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User closes the Health exit alert
    Then the Health exit alert should be closed
    And "Add New Health" screen should still be displayed
    And Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    And Health dropdown "Machine Status" should read "Default"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    And Health dropdown "Range Type" should read "Both"
    And Health dropdown "No of Decimal" should read "0"
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    And Health field "Description" should be empty
    And Health field "Hardware Description" should be empty
    And Health Timeout toggle should be off
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @positive @p1
  Scenario: Create an Analog Health Parameter for the Count parameter with No of Decimal locked at 0
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    When User selects "2" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "2"
    And Health dropdown "No of Decimal" should be enabled
    When User selects "Count" in the Health dropdown "Parameter Name"
    Then Health dropdown "Parameter Name" should read "Count"
    And Health dropdown "No of Decimal" should read "0"
    And Health dropdown "No of Decimal" should be disabled
    When User selects the first offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    And Health dropdown "No of Decimal" should read "0"
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Duration ----------

  @digitalduration @devicekeyboard @positive @p1
  Scenario: Create a Digital Duration Health Parameter with every field — Running, 1 decimal and a Health Timeout
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User enters "Duration description #1" in the Health field "Description"
    Then Health field "Description" should hold "Duration description #1"
    When User enters "Timer relay / rev-1" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Timer relay / rev-1"
    When User selects "Digital Duration" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Duration"
    And Health dropdown "Machine Status" should read "Default"
    And Health dropdown "Machine Status" should be enabled
    And the Health form should show "Parameter Name, UOM, Range Type, No of Decimal, Safe, Critical, Health Timeout" and not show "Safe Min, Safe Max, Critical Min, Critical Max, Add status and values, Set Reminder, Add Users"
    And Health dropdown "Range Type" should read "Upper Limit Only"
    And Health dropdown "Range Type" should be disabled
    And Health field "Safe" should show the hint "Safe *"
    And Health field "Critical" should show the hint "Critical *"
    And Health field "Safe" should show the prefix "≤"
    And Health field "Critical" should show the prefix ">"
    When User selects "Running" in the Health dropdown "Machine Status"
    Then Health dropdown "Machine Status" should read "Running"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the last offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User opens the Health dropdown "No of Decimal"
    Then the open Health dropdown should offer exactly "0, 1, 2, 3, 4"
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    When User selects "1" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "1"
    When User taps the Health field "Safe"
    Then the numeric keypad should be shown
    When User closes the keypad
    Then the numeric keypad should be hidden
    When User enters "40.5" in the Health field "Safe"
    Then Health field "Safe" should hold "40.5"
    When User enters "60.5" in the Health field "Critical"
    Then Health field "Critical" should hold "60.5"
    And Reserved Range should read "40.5 - 60.5" followed by the chosen UOM
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 0
    And User turns the "min" wheel of Select Duration to 5
    And User turns the "sec" wheel of Select Duration to 30
    Then Select Duration wheels should read "0 hour", "5 min" and "30 sec"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "5m 30s"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalduration @positive @p1
  Scenario: Create a Digital Duration Health Parameter with only the mandatory fields
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Duration" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Duration"
    And Health dropdown "Machine Status" should read "Default"
    And Health dropdown "Range Type" should read "Upper Limit Only"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    And Health dropdown "No of Decimal" should read "0"
    When User enters "40" in the Health field "Safe"
    Then Health field "Safe" should hold "40"
    When User enters "60" in the Health field "Critical"
    Then Health field "Critical" should hold "60"
    And Health Timeout toggle should be off
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Counter ----------

  @digitalcounter @positive @p1 @devicekeyboard
  Scenario: Create a Digital Counter Health Parameter with every field — 2 decimals and a Health Timeout
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User enters "Counter description #1" in the Health field "Description"
    Then Health field "Description" should hold "Counter description #1"
    When User enters "Pulse counter / rev-4" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Pulse counter / rev-4"
    When User selects "Digital Counter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Counter"
    And Health dropdown "Machine Status" should read "Running"
    And Health dropdown "Machine Status" should be disabled
    And the Health form should show "Parameter Name, UOM, Range Type, No of Decimal, Safe, Critical, Health Timeout" and not show "Safe Min, Safe Max, Critical Min, Critical Max, Add status and values, Set Reminder, Add Users"
    And Health dropdown "Range Type" should read "Upper Limit Only"
    And Health dropdown "Range Type" should be disabled
    And Health field "Safe" should show the prefix "≤"
    And Health field "Critical" should show the prefix ">"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the first offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User opens the Health dropdown "No of Decimal"
    Then the open Health dropdown should offer exactly "0, 1, 2, 3, 4"
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    When User selects "2" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "2"
    When User enters "40.25" in the Health field "Safe"
    Then Health field "Safe" should hold "40.25"
    When User enters "60.75" in the Health field "Critical"
    Then Health field "Critical" should hold "60.75"
    And Reserved Range should read "40.25 - 60.75" followed by the chosen UOM
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 0
    And User turns the "min" wheel of Select Duration to 3
    And User turns the "sec" wheel of Select Duration to 15
    Then Select Duration wheels should read "0 hour", "3 min" and "15 sec"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "3m 15s"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalcounter @positive @p1
  Scenario: Create a Digital Counter Health Parameter with only the mandatory fields
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Counter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Counter"
    And Health dropdown "Machine Status" should read "Running"
    And Health dropdown "Range Type" should read "Upper Limit Only"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    And Health dropdown "No of Decimal" should read "0"
    When User enters "40" in the Health field "Safe"
    Then Health field "Safe" should hold "40"
    When User enters "60" in the Health field "Critical"
    Then Health field "Critical" should hold "60"
    And Health Timeout toggle should be off
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Status ----------

  @digitalstatus @devicekeyboard @positive @p1
  Scenario: Create a Digital Status Health Parameter with every field — four statuses, one edited and one deleted
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User enters "Status description #1" in the Health field "Description"
    Then Health field "Description" should hold "Status description #1"
    When User enters "Limit switch / rev-2" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Limit switch / rev-2"
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    And Health dropdown "Machine Status" should read "Default"
    And Health dropdown "Machine Status" should be enabled
    And the Health form should show "Add status and values" and not show "Parameter Name, UOM, Range Type, No of Decimal, Safe Min, Safe, Health Timeout, Set Reminder, Add Users"
    And no status should be listed on the Health form
    When User selects "Running" in the Health dropdown "Machine Status"
    Then Health dropdown "Machine Status" should read "Running"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    And Status field "Status Name" should show the hint "Status Name *"
    And Status field "Status Name" should be empty
    And Status field "Status value" should show the hint "Status value *"
    And Status field "Status value" should hold "0"
    And Status Color should offer "Green, Red, Yellow, Grey"
    And the Status note "Please select a color" should be displayed
    And Add Status and Values sheet button should read "Add"
    When User taps the Status field "Status value"
    Then the numeric keypad should be shown
    When User closes the keypad
    Then the numeric keypad should be hidden
    When User enters "On" in the Status field "Status Name"
    Then Status field "Status Name" should hold "On"
    When User enters "1" in the Status field "Status value"
    Then Status field "Status value" should hold "1"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Off" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Off"
    When User enters "0" in the Status field "Status value"
    Then Status field "Status value" should hold "0"
    When User picks the Status Color "Red"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Idle" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Idle"
    When User enters "2" in the Status field "Status value"
    Then Status field "Status value" should hold "2"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User notes how the Status Colors look
    And User picks the Status Color "Yellow"
    Then Status Color "Yellow" should now look selected
    And Status Color "Green" should no longer look selected
    And Status Colors "Red, Grey" should look unchanged
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On, 0 / Off, 2 / Idle"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Fault" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Fault"
    When User enters "3" in the Status field "Status value"
    Then Status field "Status value" should hold "3"
    When User picks the Status Color "Grey"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On, 0 / Off, 2 / Idle, 3 / Fault"
    When User taps the listed status "2 / Idle"
    Then Add Status and Values sheet should be displayed
    And Status field "Status Name" should hold "Idle"
    And Status field "Status value" should hold "2"
    And Add Status and Values sheet button should read "Save"
    When User enters "Standby" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Standby"
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On, 0 / Off, 2 / Standby, 3 / Fault"
    When User clicks delete on the listed status "3 / Fault"
    Then the Health delete confirmation should read "Are you sure you want to delete this Health Data?"
    When User closes the Health delete confirmation
    Then the Health delete confirmation should be closed
    And the Health form should list the statuses "1 / On, 0 / Off, 2 / Standby, 3 / Fault"
    When User clicks delete on the listed status "3 / Fault"
    Then the Health delete confirmation should read "Are you sure you want to delete this Health Data?"
    When User confirms the Health delete
    Then the Health delete confirmation should be closed
    And the Health form should list the statuses "1 / On, 0 / Off, 2 / Standby"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalstatus @positive @p1
  Scenario: Create a Digital Status Health Parameter with only the mandatory fields — two statuses
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    And Health dropdown "Machine Status" should read "Default"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "On" in the Status field "Status Name"
    Then Status field "Status Name" should hold "On"
    When User enters "1" in the Status field "Status value"
    Then Status field "Status value" should hold "1"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Off" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Off"
    When User enters "0" in the Status field "Status value"
    Then Status field "Status value" should hold "0"
    When User picks the Status Color "Red"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Meter ----------

  @digitalmeter @positive @p1
  Scenario: Create a Digital Meter Health Parameter with every field — 3 decimals, two PDFs and two images
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User enters "Meter description #1" in the Health field "Description"
    Then Health field "Description" should hold "Meter description #1"
    When User enters "Energy meter / rev-5" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Energy meter / rev-5"
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    And Health dropdown "Machine Status" should read "Default"
    And Health dropdown "Machine Status" should be disabled
    And the Health form should show "Parameter Name, UOM, No of Decimal" and not show "Range Type, Safe Min, Safe, Health Timeout, Add status and values, Set Reminder, Add Users"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the last offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User opens the Health dropdown "No of Decimal"
    Then the open Health dropdown should offer exactly "0, 1, 2, 3, 4"
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    When User selects "3" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "3"
    And Upload PDF should be marked mandatory with no file attached
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-2.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf, health-doc-2.pdf"
    When User removes the uploaded PDF "health-doc-1.pdf"
    Then Upload PDF should list exactly "health-doc-2.pdf"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-3.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-2.pdf, health-doc-3.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-2.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(2/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @positive @p1
  Scenario: Create a Digital Meter Health Parameter with only the mandatory fields and a camera picture
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    And Health dropdown "Machine Status" should read "Default"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    And Health dropdown "No of Decimal" should read "0"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User dismisses the image source sheet
    Then the image source sheet should be closed
    And Upload Image should read "(0/2 Uploaded)"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Take a Photo" on the image source sheet
    Then the camera should be displayed
    When User presses the camera shutter
    Then the camera should offer Done for the picture
    When User accepts the camera picture
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    And Add Image should be offered
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Manual ----------

  @manual @positive @p1 @devicekeyboard
  Scenario: Create a Manual Health Parameter with every field — reminder with stop trigger, every user, 1 decimal and a Health Timeout
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User enters "Manual description #1" in the Health field "Description"
    Then Health field "Description" should hold "Manual description #1"
    When User enters "Manual gauge / rev-3" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Manual gauge / rev-3"
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    And Health dropdown "Machine Status" should read "Default"
    And Health dropdown "Machine Status" should be disabled
    And the Health form should show "Parameter Name, UOM, Set Reminder, Add Users, Range Type, No of Decimal, Safe Min, Safe Max, Critical Min, Critical Max, Health Timeout" and not show "Safe, Critical, Add status and values"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the last offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    And Health field "Set Reminder" should be empty
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    And Manual Health Reminder should offer the days "Mon, Tue, Wed, Thu, Fri, Sat, Sun"
    And Manual Health Reminder should offer Add Time Slots
    And Manual Health Reminder should show "User Notification (Mins)" set to "05"
    When User turns the reminder wheel "Manual Health Reminder (Hrs)" to its highest value
    Then Manual Health Reminder should show "Manual Health Reminder (Hrs)" set to "12"
    And Manual Health Reminder should not show "Trigger to HMI (Mins)"
    And the reminder summary should name the days "Mon"
    And the reminder summary should end with "Machine Timeout Disabled."
    And the reminder should list no time slot
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    And Add Time Slot should offer an Hour and a Minute
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    And the reminder summary should name the listed time slot
    When User selects the reminder days "Mon, Fri"
    Then the reminder summary should name the days "Mon and Fri"
    When User switches Set Machine Stop Trigger on
    Then Manual Health Reminder should show "Trigger to HMI (Mins)" set to "05"
    And the Manual Health Reminder note "After trigger to HMI, machine stop by time slots." should be displayed
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary with trigger and stop timeouts of "5" minutes
    And no user should be listed under Add Users
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    And Select Users title should read "Select Users"
    And Select Users search should show the hint "Search user name"
    And Select Users should offer Select All
    And every listed user should be unticked
    When User clicks Select All on Select Users
    Then every listed user should be ticked
    And Select Users title should count every listed user as selected
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list every user that was listed
    And Health dropdown "Range Type" should read "Both"
    When User opens the Health dropdown "Range Type"
    Then the open Health dropdown should offer exactly "Both, Upper Limit Only, Lower Limit Only"
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    And Health dropdown "No of Decimal" should read "0"
    When User opens the Health dropdown "No of Decimal"
    Then the open Health dropdown should offer exactly "0, 1, 2, 3, 4"
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    When User selects "1" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "1"
    When User enters "10.5" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10.5"
    When User enters "20.5" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20.5"
    When User enters "5.5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5.5"
    When User enters "25.5" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25.5"
    And Reserved Range should read "Lower : 5.5 - 10.5" and "Upper : 20.5 - 25.5" followed by the chosen UOM
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 0
    And User turns the "min" wheel of Select Duration to 4
    And User turns the "sec" wheel of Select Duration to 20
    Then Select Duration wheels should read "0 hour", "4 min" and "20 sec"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "4m 20s"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @positive @p1 @devicekeyboard
  Scenario: Create a Manual Health Parameter with Range Upper Limit Only and one user found by search
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the first offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User removes the listed time slot
    Then the reminder should list no time slot
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User switches Set Machine Stop Trigger on
    Then Manual Health Reminder should show "Trigger to HMI (Mins)" set to "05"
    When User switches Set Machine Stop Trigger off
    Then Manual Health Reminder should not show "Trigger to HMI (Mins)"
    And the reminder summary should end with "Machine Timeout Disabled."
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User searches Select Users for the first letters of the first listed user
    Then Select Users should list only users containing the searched letters
    When User clears the Select Users search
    Then Select Users should list the users it listed before the search
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    And Select Users title should read "Select Users 1 selected"
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    And Select Users should no longer offer the ticked user
    When User dismisses Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User selects "Upper Limit Only" in the Health dropdown "Range Type"
    Then Health dropdown "Range Type" should read "Upper Limit Only"
    And Health field "Safe" should show the prefix "≤"
    And Health field "Critical" should show the prefix ">"
    When User enters "10" in the Health field "Safe"
    Then Health field "Safe" should hold "10"
    When User enters "20" in the Health field "Critical"
    Then Health field "Critical" should hold "20"
    And Reserved Range should read "10 - 20" followed by the chosen UOM
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @positive @p1 @devicekeyboard
  Scenario: Create a Manual Health Parameter with Range Lower Limit Only after a reminder change is discarded and a user is swapped
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the first offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User selects the reminder days "Mon, Tue"
    Then the reminder summary should name the days "Mon and Tue"
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    And the reminder summary should name the days "Mon and Tue"
    When User deselects the reminder day "Tue"
    Then the reminder summary should name the days "Mon"
    When User closes the Manual Health Reminder popup
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    And Health field "Set Reminder" should name the days "Mon and Tue"
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User removes the ticked user from Add Users
    Then no user should be listed under Add Users
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    And Select Users should offer the ticked user again
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User selects "Lower Limit Only" in the Health dropdown "Range Type"
    Then Health dropdown "Range Type" should read "Lower Limit Only"
    And Health field "Safe" should show the prefix "≥"
    And Health field "Critical" should show the prefix "<"
    When User enters "20" in the Health field "Safe"
    Then Health field "Safe" should hold "20"
    When User enters "10" in the Health field "Critical"
    Then Health field "Critical" should hold "10"
    And Reserved Range should read "20 - 10" followed by the chosen UOM
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @positive @p1
  Scenario: Create a Manual Health Parameter with only the mandatory fields
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    And Health dropdown "Machine Status" should read "Default"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    And Health dropdown "Range Type" should read "Both"
    And Health dropdown "No of Decimal" should read "0"
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    And Health Timeout toggle should be off
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Submitting an empty form flags every required field and creates nothing
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User clicks Submit on the Health form
    Then Health field "Health Name" should show the error "This field is required"
    And Health dropdown "Data Source" should show the error "This field is required"
    And Health dropdown "Machine Status" should show the error "This field is required"
    And Health dropdown "Parameter Name" should show the error "This field is required"
    And Health dropdown "UOM" should show the error "This field is required"
    And "Add New Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    And Health Parameters header should show the noted count

  @regression @negative @p1
  Scenario Outline: Submitting <source> with nothing else filled flags its own required fields and creates nothing
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    When User clicks Submit on the Health form
    Then Health fields "<required>" should each show the error "This field is required"
    And "Add New Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    And Health Parameters header should show the noted count

    Examples:
      | source           | required                                                                  |
      | Analog           | Health Name, Parameter Name, UOM, Safe Min, Safe Max, Critical Min, Critical Max |
      | Digital Duration | Health Name, Parameter Name, UOM, Safe, Critical                          |
      | Digital Counter  | Health Name, Parameter Name, UOM, Safe, Critical                          |
      | Digital Meter    | Health Name, Parameter Name, UOM                                          |
      | Manual           | Health Name, Parameter Name, UOM, Set Reminder, Safe Min, Safe Max, Critical Min, Critical Max |

  @regression @negative @p1
  Scenario Outline: A <source> Health Name of only spaces is not accepted
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    When User enters only spaces in the Health Name
    Then Health field "Health Name" should hold only spaces
    When User clicks Submit on the Health form
    Then Health field "Health Name" should show the error "This field is required"
    And "Add New Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    And Health Parameters header should show the noted count

    Examples:
      | source           |
      | Analog           |
      | Digital Duration |
      | Digital Counter  |
      | Digital Status   |
      | Digital Meter    |
      | Manual           |

  @regression @analog @negative @p1
  Scenario: A complete Analog form is refused until its PDF and then its image are attached
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    When User clicks Submit on the Health form
    Then the Health banner "PDF Required" should read "Please upload at least one PDF."
    And "Add New Health" screen should still be displayed
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User clicks Submit on the Health form
    Then the Health banner "Image Required" should read "Please upload at least one image."
    And "Add New Health" screen should still be displayed
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalduration @digitalcounter @negative @p1
  Scenario Outline: A complete <source> form is refused until its PDF and then its image are attached
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User enters "40" in the Health field "Safe"
    Then Health field "Safe" should hold "40"
    When User enters "60" in the Health field "Critical"
    Then Health field "Critical" should hold "60"
    When User clicks Submit on the Health form
    Then the Health banner "PDF Required" should read "Please upload at least one PDF."
    And "Add New Health" screen should still be displayed
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User clicks Submit on the Health form
    Then the Health banner "Image Required" should read "Please upload at least one image."
    And "Add New Health" screen should still be displayed
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | source           |
      | Digital Duration |
      | Digital Counter  |

  @regression @digitalstatus @negative @p1
  Scenario: A complete Digital Status form is refused until its PDF and then its image are attached
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "On" in the Status field "Status Name"
    Then Status field "Status Name" should hold "On"
    When User enters "1" in the Status field "Status value"
    Then Status field "Status value" should hold "1"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Off" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Off"
    When User enters "0" in the Status field "Status value"
    Then Status field "Status value" should hold "0"
    When User picks the Status Color "Red"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User clicks Submit on the Health form
    Then the Health banner "PDF Required" should read "Please upload at least one PDF."
    And "Add New Health" screen should still be displayed
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User clicks Submit on the Health form
    Then the Health banner "Image Required" should read "Please upload at least one image."
    And "Add New Health" screen should still be displayed
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @negative @p1
  Scenario: A complete Digital Meter form is refused until its PDF and then its image are attached
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User clicks Submit on the Health form
    Then the Health banner "PDF Required" should read "Please upload at least one PDF."
    And "Add New Health" screen should still be displayed
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User clicks Submit on the Health form
    Then the Health banner "Image Required" should read "Please upload at least one image."
    And "Add New Health" screen should still be displayed
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @negative @p1
  Scenario: A complete Manual form is refused until its PDF and then its image are attached
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    When User clicks Submit on the Health form
    Then the Health banner "PDF Required" should read "Please upload at least one PDF."
    And "Add New Health" screen should still be displayed
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User clicks Submit on the Health form
    Then the Health banner "Image Required" should read "Please upload at least one image."
    And "Add New Health" screen should still be displayed
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @negative @p1
  Scenario: A complete Manual form without a user is refused and saves once a user is added
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    And no user should be listed under Add Users
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User clicks Submit on the Health form
    Then the Health banner "Invalid" should read "Should be assigned to at least one user"
    And "Add New Health" screen should still be displayed
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @negative @p2
  Scenario Outline: A <source> Parameter Name search with no match offers nothing
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    When User opens the Health dropdown "Parameter Name"
    Then the open Health dropdown should offer a search box
    When User searches the open Health dropdown for "zzzzqq"
    Then the open Health dropdown should offer no options
    When User dismisses the open Health dropdown
    Then the Health dropdown options should be closed
    And Health dropdown "Parameter Name" should be empty and enabled
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

    Examples:
      | source           |
      | Analog           |
      | Digital Counter  |
      | Manual           |

  @regression @negative @p1 @devicekeyboard
  Scenario Outline: Range Both on <source> refuses <case> and creates nothing
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    And Health dropdown "Range Type" should read "Both"
    When User enters "<safe min>" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "<safe min>"
    When User enters "<safe max>" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "<safe max>"
    When User enters "<critical min>" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "<critical min>"
    When User enters "<critical max>" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "<critical max>"
    When User clicks Submit on the Health form
    Then the Health range should be rejected for 0 decimals
    And Reserved Range should read "Lower : <critical min> - <safe min>" and "Upper : <safe max> - <critical max>"
    And "Add New Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    And Health Parameters header should show the noted count

    Examples:
      | source | case                        | safe min | safe max | critical min | critical max |
      | Analog | Safe Min above Safe Max     | 20       | 10       | 5            | 25           |
      | Analog | Critical Min above Safe Min | 10       | 20       | 15           | 25           |
      | Analog | Critical Max below Safe Max | 10       | 20       | 5            | 15           |
      | Manual | Safe Min above Safe Max     | 20       | 10       | 5            | 25           |
      | Manual | Critical Min above Safe Min | 10       | 20       | 15           | 25           |
      | Manual | Critical Max below Safe Max | 10       | 20       | 5            | 15           |

  @regression @negative @p1 @devicekeyboard
  Scenario Outline: Range <type> on <source> refuses a Safe <relation> Critical and creates nothing
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    When User selects "<type>" in the Health dropdown "Range Type" unless it is fixed
    Then Health dropdown "Range Type" should read "<type>"
    When User enters "<safe>" in the Health field "Safe"
    Then Health field "Safe" should hold "<safe>"
    When User enters "<critical>" in the Health field "Critical"
    Then Health field "Critical" should hold "<critical>"
    When User clicks Submit on the Health form
    Then the Health range should be rejected for 0 decimals
    And Reserved Range should read "<safe> - <critical>"
    And "Add New Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    And Health Parameters header should show the noted count

    Examples:
      | source           | type             | relation | safe | critical |
      | Analog           | Upper Limit Only | above    | 20   | 10       |
      | Analog           | Lower Limit Only | below    | 10   | 20       |
      | Digital Duration | Upper Limit Only | above    | 20   | 10       |
      | Digital Counter  | Upper Limit Only | above    | 20   | 10       |
      | Manual           | Upper Limit Only | above    | 20   | 10       |
      | Manual           | Lower Limit Only | below    | 10   | 20       |

  @regression @negative @p1
  Scenario Outline: Health Timeout on <source> switched on without a Stop Trigger is refused
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    And Health Timeout toggle should be off
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    And Health field "Stop Trigger" should be empty
    When User clicks Submit on the Health form
    Then Health field "Stop Trigger" should show the error "This field is required"
    And "Add New Health" screen should still be displayed
    When User switches the Health Timeout off
    Then Health Timeout toggle should be off
    And the Health form should not show "Stop Trigger"
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    And Health Parameters header should show the noted count

    Examples:
      | source           |
      | Analog           |
      | Digital Duration |
      | Digital Counter  |
      | Manual           |

  @regression @negative @p1
  Scenario Outline: Select Duration on <source> refuses a zero duration
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    And Select Duration wheels should read "0 hour", "0 min" and "0 sec"
    When User saves Select Duration
    Then the Health banner "Alert" should read "Duration should be at least 1 minute"
    And Select Duration popup should be displayed
    When User closes Select Duration with its X
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should be empty
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

    Examples:
      | source           |
      | Analog           |
      | Digital Duration |
      | Digital Counter  |
      | Manual           |

  @regression @digitalstatus @negative @p1
  Scenario: A status needs a name, a value and a colour
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User clears the Status field "Status value"
    Then Status field "Status value" should be empty
    When User clicks Add on the Add Status and Values sheet
    Then Status field "Status Name" should show the error "This field is required"
    And Status field "Status value" should show the error "This field is required"
    And the Status note "Please select a color" should be displayed
    And Add Status and Values sheet should be displayed
    When User enters "Running" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Running"
    When User enters "1" in the Status field "Status value"
    Then Status field "Status value" should hold "1"
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be displayed
    And the Status note "Please select a color" should be displayed
    When User closes the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And no status should be listed on the Health form
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

  @regression @digitalstatus @negative @p1
  Scenario Outline: Status value <value> is refused because it is not a whole number
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Running" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Running"
    When User enters "<value>" in the Status field "Status value"
    Then Status field "Status value" should hold "<value>"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be displayed
    And Status field "Status value" should show the error "Enter a valid number (max 8 digits)"
    When User closes the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And no status should be listed on the Health form
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

    Examples:
      | value |
      | 1.5   |
      | -1    |

  @regression @digitalstatus @negative @p1
  Scenario: Two statuses cannot share a value
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "On" in the Status field "Status Name"
    Then Status field "Status Name" should hold "On"
    When User enters "1" in the Status field "Status value"
    Then Status field "Status value" should hold "1"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Idle" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Idle"
    When User enters "1" in the Status field "Status value"
    Then Status field "Status value" should hold "1"
    When User picks the Status Color "Yellow"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then the Health banner "Validation Error" should be displayed
    And Add Status and Values sheet should be displayed
    When User closes the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On"
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

  @regression @manual @negative @p1
  Scenario: The reminder needs at least one time slot
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    And the reminder should list no time slot
    When User submits the Manual Health Reminder
    Then the Health banner "Required" should read "Please select at least one time slot."
    And Manual Health Reminder popup should be displayed
    When User closes the Manual Health Reminder popup
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should be empty
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

  @regression @manual @negative @p2
  Scenario: A Select Users search with no match lists nobody
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User searches Select Users for "zzzzqq"
    Then Select Users should list no user
    When User clears the Select Users search
    Then Select Users should list the users it listed before the search
    When User dismisses Select Users
    Then Select Users sheet should be closed
    And no user should be listed under Add Users
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

  @regression @manual @negative @p2
  Scenario: Submit on Select Users does nothing until a user is ticked
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    And every listed user should be unticked
    When User taps Submit on Select Users with no user ticked
    Then Select Users sheet should still be displayed
    When User dismisses Select Users
    Then Select Users sheet should be closed
    And no user should be listed under Add Users
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

  # ---------- Edge cases ----------

  @regression @manual @appdefect @edge @p3
  Scenario: A new Manual reminder opens with its defaults — Mon, User Notification 05, Hrs 12 and Trigger to HMI 05
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    And the reminder summary should name the days "Mon"
    And Manual Health Reminder should show "User Notification (Mins)" set to "05"
    And Manual Health Reminder should show "Manual Health Reminder (Hrs)" set to "12"
    When User switches Set Machine Stop Trigger on
    Then Manual Health Reminder should show "Trigger to HMI (Mins)" set to "05"
    When User closes the Manual Health Reminder popup
    Then Manual Health Reminder popup should be closed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

  @regression @analog @edge @p1
  Scenario: Changing the Data Source clears what the previous Data Source held, and the record saves the new values
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    And Health dropdown "Parameter Name" should hold no value
    And Health dropdown "UOM" should hold no value
    And Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    And Health dropdown "UOM" should hold no value
    And Health field "Safe Min" should be empty
    And Health field "Safe Max" should be empty
    And Health field "Health Name" should hold the entered name
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User enters "11" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "11"
    When User enters "21" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "21"
    When User enters "6" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "6"
    When User enters "26" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "26"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @edge @p2
  Scenario: An Analog Health Parameter with negative range values in order is created
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User enters "-10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "-10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "-15" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "-15"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalstatus @edge @p2
  Scenario: A Digital Status Health Parameter whose two statuses share a name is created
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "On" in the Status field "Status Name"
    Then Status field "Status Name" should hold "On"
    When User enters "1" in the Status field "Status value"
    Then Status field "Status value" should hold "1"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "On" in the Status field "Status Name"
    Then Status field "Status Name" should hold "On"
    When User enters "2" in the Status field "Status value"
    Then Status field "Status value" should hold "2"
    When User picks the Status Color "Grey"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On, 2 / On"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @edge @p2
  Scenario: A Manual reminder keeps its last day and ignores a repeated time slot, and the record saves one day and one slot
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    And the reminder summary should name the days "Mon"
    When User taps the reminder day "Mon"
    Then the reminder summary should name the days "Mon"
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot without moving the wheels
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    And Health field "Set Reminder" should name the days "Mon"
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @edge @p2
  Scenario: Select All a second time unticks every user, and the record saves the one user ticked afterwards
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User clicks Select All on Select Users
    Then every listed user should be ticked
    And Select Users title should count every listed user as selected
    When User clicks Select All on Select Users
    Then every listed user should be unticked
    And Select Users title should read "Select Users"
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    And Select Users title should read "Select Users 1 selected"
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @edge @p2
  Scenario: Leaving the image editor with its back arrow attaches nothing, and the record saves the image attached afterwards
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User leaves the image editor with its back arrow
    Then the image editor should be closed
    And "Add New Health" screen should still be displayed
    And Upload Image should read "(0/2 Uploaded)"
    And Add Image should be offered
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-2.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @edge @p2
  Scenario: A Health Name with symbols and digits is saved as typed
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name with symbols and digits
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @edge @p2
  Scenario: A Health Name with leading and trailing spaces is saved trimmed
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name with leading and trailing spaces
    Then Health field "Health Name" should hold the name with its spaces
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed under the trimmed name
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @appdefect @edge @p2
  Scenario: The reminder summary shows the minutes its wheels hold once Set Machine Stop Trigger is on
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User switches Set Machine Stop Trigger on
    Then Manual Health Reminder should show "User Notification (Mins)" set to "05"
    And Manual Health Reminder should show "Trigger to HMI (Mins)" set to "05"
    And the reminder summary should end with "Trigger timeout: 5 minutes, Stop timeout: 5 minutes."
    When User closes the Manual Health Reminder popup
    Then Manual Health Reminder popup should be closed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

  # ---------- Boundary values (BVA) ----------

  @regression @digitalmeter @bva @p2
  Scenario Outline: Text typed at <name typed> / <text typed> characters is kept at <name kept> / <text kept> and saved
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User types a unique Health Name of <name typed> characters
    Then Health field "Health Name" should hold exactly <name kept> characters of the entered name
    When User types <text typed> characters into the Health field "Description"
    Then Health field "Description" should hold exactly <text kept> characters
    And Health field "Description" should show the hint "Description (<text kept>/250)"
    When User types <text typed> characters into the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold exactly <text kept> characters
    And Health field "Hardware Description" should show the hint "Hardware Description (<text kept>/250)"
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | name typed | name kept | text typed | text kept |
      | 49         | 49        | 249        | 249       |
      | 50         | 50        | 250        | 250       |
      | 51         | 50        | 251        | 250       |

  @regression @analog @bva @p1
  Scenario Outline: An Analog range at the boundary — <case> — is accepted and saved
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects "<decimals>" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "<decimals>"
    When User enters "<safe min>" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "<safe min>"
    When User enters "<safe max>" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "<safe max>"
    When User enters "<critical min>" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "<critical min>"
    When User enters "<critical max>" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "<critical max>"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | case                          | decimals | safe min | safe max | critical min | critical max |
      | 8 digits                      | 0        | 10000000 | 20000000 | 5000000      | 30000000     |
      | 2 decimals when 2 are allowed | 2        | 10.55    | 20.55    | 5.55         | 25.55        |
      | 4 decimals when 4 are allowed | 4        | 10.5555  | 20.5555  | 5.5555       | 25.5555      |

  @regression @manual @bva @p1
  Scenario Outline: A Manual range at the boundary — <case> — is accepted and saved
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User selects "<decimals>" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "<decimals>"
    When User enters "<safe min>" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "<safe min>"
    When User enters "<safe max>" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "<safe max>"
    When User enters "<critical min>" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "<critical min>"
    When User enters "<critical max>" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "<critical max>"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | case                        | decimals | safe min | safe max | critical min | critical max |
      | 8 digits                    | 0        | 10000000 | 20000000 | 5000000      | 30000000     |
      | 1 decimal when 1 is allowed | 1        | 10.5     | 20.5     | 5.5          | 25.5         |

  @regression @bva @p1 @devicekeyboard
  Scenario Outline: Range Both on <source> at the boundary — <case> — is refused and creates nothing
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    And Health dropdown "Range Type" should read "Both"
    When User selects "<decimals>" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "<decimals>"
    When User enters "<safe min>" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "<safe min>"
    When User enters "<safe max>" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "<safe max>"
    When User enters "<critical min>" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "<critical min>"
    When User enters "<critical max>" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "<critical max>"
    When User clicks Submit on the Health form
    Then the Health range should be rejected for <decimals> decimals
    And Reserved Range should read "Lower : <critical min> - <safe min>" and "Upper : <safe max> - <critical max>"
    And "Add New Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    And Health Parameters header should show the noted count

    Examples:
      | source | case                                  | decimals | safe min | safe max | critical min | critical max |
      | Analog | Safe Min equal to Safe Max            | 0        | 10       | 10       | 5            | 25           |
      | Analog | Critical Min equal to Safe Min        | 0        | 10       | 20       | 10           | 25           |
      | Analog | Critical Max equal to Safe Max        | 0        | 10       | 20       | 5            | 20           |
      | Analog | 9 digits                              | 0        | 10       | 20       | 5            | 123456789    |
      | Analog | a decimal when 0 decimals are allowed | 0        | 10.5     | 20       | 5            | 25           |
      | Analog | 3 decimals when 2 are allowed         | 2        | 10.555   | 20       | 5            | 25           |
      | Manual | Safe Min equal to Safe Max            | 0        | 10       | 10       | 5            | 25           |
      | Manual | Critical Min equal to Safe Min        | 0        | 10       | 20       | 10           | 25           |
      | Manual | Critical Max equal to Safe Max        | 0        | 10       | 20       | 5            | 20           |
      | Manual | 9 digits                              | 0        | 10       | 20       | 5            | 123456789    |
      | Manual | a decimal when 0 decimals are allowed | 0        | 10.5     | 20       | 5            | 25           |

  @regression @bva @p1
  Scenario Outline: Range <type> on <source> at the boundary — <case> — is accepted and saved
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects "<type>" in the Health dropdown "Range Type" unless it is fixed
    Then Health dropdown "Range Type" should read "<type>"
    When User enters "<safe>" in the Health field "Safe"
    Then Health field "Safe" should hold "<safe>"
    When User enters "<critical>" in the Health field "Critical"
    Then Health field "Critical" should hold "<critical>"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | source           | type             | case                    | safe     | critical |
      | Analog           | Upper Limit Only | Safe equal to Critical  | 10       | 10       |
      | Analog           | Lower Limit Only | Safe equal to Critical  | 10       | 10       |
      | Digital Duration | Upper Limit Only | Safe equal to Critical  | 10       | 10       |
      | Digital Duration | Upper Limit Only | 8 digits                | 12345670 | 12345678 |
      | Digital Counter  | Upper Limit Only | Safe equal to Critical  | 10       | 10       |
      | Digital Counter  | Upper Limit Only | 8 digits                | 12345670 | 12345678 |

  @regression @manual @bva @p1
  Scenario Outline: A Manual Range <type> with Safe equal to Critical is accepted and saved
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User selects "<type>" in the Health dropdown "Range Type"
    Then Health dropdown "Range Type" should read "<type>"
    When User enters "10" in the Health field "Safe"
    Then Health field "Safe" should hold "10"
    When User enters "10" in the Health field "Critical"
    Then Health field "Critical" should hold "10"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | type             |
      | Upper Limit Only |
      | Lower Limit Only |

  @regression @bva @p1 @devicekeyboard
  Scenario Outline: Range <type> on <source> at the boundary — <case> — is refused and creates nothing
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "<source>" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "<source>"
    When User selects "<type>" in the Health dropdown "Range Type" unless it is fixed
    Then Health dropdown "Range Type" should read "<type>"
    When User enters "<safe>" in the Health field "Safe"
    Then Health field "Safe" should hold "<safe>"
    When User enters "<critical>" in the Health field "Critical"
    Then Health field "Critical" should hold "<critical>"
    When User clicks Submit on the Health form
    Then the Health range should be rejected for 0 decimals
    And Reserved Range should read "<safe> - <critical>"
    And "Add New Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    And Health Parameters header should show the noted count

    Examples:
      | source           | type             | case                                  | safe | critical  |
      | Analog           | Upper Limit Only | 9 digits                              | 10   | 123456789 |
      | Digital Duration | Upper Limit Only | 9 digits                              | 10   | 123456789 |
      | Digital Duration | Upper Limit Only | a decimal when 0 decimals are allowed | 10.5 | 20        |
      | Digital Counter  | Upper Limit Only | 9 digits                              | 10   | 123456789 |
      | Digital Counter  | Upper Limit Only | a decimal when 0 decimals are allowed | 10.5 | 20        |
      | Manual           | Upper Limit Only | 9 digits                              | 10   | 123456789 |

  @regression @digitalstatus @bva @p1
  Scenario Outline: A Digital Status Health Parameter with the status value <value> is accepted and saved
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Running" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Running"
    When User enters "<value>" in the Status field "Status value"
    Then Status field "Status value" should hold "<value>"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "<value> / Running"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Stopped" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Stopped"
    When User enters "5" in the Status field "Status value"
    Then Status field "Status value" should hold "5"
    When User picks the Status Color "Red"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "<value> / Running, 5 / Stopped"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | value    |
      | 0        |
      | 12345678 |

  @regression @digitalstatus @bva @p1
  Scenario: Status value 123456789 past 8 digits is refused
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Running" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Running"
    When User enters "123456789" in the Status field "Status value"
    Then Status field "Status value" should hold "123456789"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be displayed
    And Status field "Status value" should show the error "Enter a valid number (max 8 digits)"
    When User closes the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And no status should be listed on the Health form
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

  @regression @digitalstatus @bva @p1
  Scenario: A Digital Status with one status is refused and the same form saves once a second status is added
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Status" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Status"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "On" in the Status field "Status Name"
    Then Status field "Status Name" should hold "On"
    When User enters "1" in the Status field "Status value"
    Then Status field "Status value" should hold "1"
    When User picks the Status Color "Green"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User clicks Submit on the Health form
    Then the Health form should refuse a single status
    And "Add New Health" screen should still be displayed
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Off" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Off"
    When User enters "0" in the Status field "Status value"
    Then Status field "Status value" should hold "0"
    When User picks the Status Color "Red"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @bva @p1
  Scenario: Select Duration refuses 59 seconds, one under the minimum
    When User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 0
    And User turns the "min" wheel of Select Duration to 0
    And User turns the "sec" wheel of Select Duration to 59
    Then Select Duration wheels should read "0 hour", "0 min" and "59 sec"
    When User saves Select Duration
    Then the Health banner "Alert" should read "Duration should be at least 1 minute"
    And Select Duration popup should be displayed
    When User closes Select Duration with its X
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should be empty
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine

  @regression @analog @bva @p1
  Scenario: An Analog Health Parameter with a Health Timeout of exactly one minute is accepted and saved
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Analog" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Analog"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 0
    And User turns the "min" wheel of Select Duration to 1
    And User turns the "sec" wheel of Select Duration to 0
    Then Select Duration wheels should read "0 hour", "1 min" and "0 sec"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "1m"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @bva @p1
  Scenario: A third PDF is refused and the record saves the two that were attached
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-2.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf, health-doc-2.pdf"
    When User taps Upload PDF
    Then the Health banner "Limit Exceeded" should read "Maximum 2 PDFs allowed."
    And the file picker should not have opened
    And Upload PDF should list exactly "health-doc-1.pdf, health-doc-2.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @bva @p1
  Scenario: Add Image is withdrawn at two images, offered again after one is removed, and the record saves two images
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Digital Meter" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Digital Meter"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    And Add Image should be offered
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-2.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(2/2 Uploaded)"
    And Add Image should no longer be offered
    When User removes the first uploaded image
    Then Upload Image should read "(1/2 Uploaded)"
    And Add Image should be offered
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-3.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(2/2 Uploaded)"
    And Add Image should no longer be offered
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @bva @p2
  Scenario Outline: The reminder wheel <wheel> runs from <lowest> to <highest> and the record saves the reminder
    When User notes the Health Parameters count
    And User clicks Add on the Health Parameters list
    Then "Add New Health" screen should be displayed
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User selects "Manual" in the Health dropdown "Data Source"
    Then Health dropdown "Data Source" should read "Manual"
    When User selects the first Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User switches Set Machine Stop Trigger on
    Then Manual Health Reminder should show "Trigger to HMI (Mins)" set to "05"
    When User turns the reminder wheel "<wheel>" to its lowest value
    Then Manual Health Reminder should show "<wheel>" set to "<lowest>"
    When User turns the reminder wheel "<wheel>" to its highest value
    Then Manual Health Reminder should show "<wheel>" set to "<highest>"
    When User clicks Add Time Slots
    Then Add Time Slot popup should be displayed
    When User saves the time slot
    Then Add Time Slot popup should be closed
    And the reminder should list one time slot
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary with trigger and stop timeouts of "5" minutes
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the ticked user under Add Users
    When User enters "10" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "10"
    When User enters "20" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "20"
    When User enters "5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "5"
    When User enters "25" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "25"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-1.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-1.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health record should be created
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the new Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | wheel                        | lowest | highest |
      | Manual Health Reminder (Hrs) | 1      | 12      |

    @appdefect
    Examples:
      | wheel                    | lowest | highest |
      | User Notification (Mins) | 01     | 35      |
      | Trigger to HMI (Mins)    | 01     | 35      |
