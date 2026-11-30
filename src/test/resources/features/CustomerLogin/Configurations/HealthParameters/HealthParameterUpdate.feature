# Notes for this feature (app facts, defects, history): docs/feature-notes/HealthParameterUpdate.md
@regression @update @healthparameter
Feature: Update Health Parameters on a machine

  Each scenario edits a record of one Data Source that this run created with known values
  (Analog, Digital Duration, Digital Counter, Digital Status, Digital Meter, Manual).
  A scenario whose saved changes no later scenario may inherit creates a record of its own.

  An update counts as passed only when the app reports "Record updated successfully", the row keeps its id
  and shows the saved Data Source, Parameter Name and UOM, and View Health shows every value the form held
  when it was saved. A refused edit counts as passed only when the app names the problem and View Health
  still shows the record exactly as it was saved before.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature
    And User has a machine for Health Parameters
    And User is on the Health Parameters list of the Health test machine

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Edit Health opens from a swiped row with the saved record and Data Source and Range Type locked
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
    When User taps "Health Parameters" in Action Menus
    Then Health Parameters list should be displayed for the Health test machine
    When User has already created a "Analog" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And Health breadcrumb should read "Configuration > Machines > Health Parameter > Edit"
    And Health record id on the form should match the Health row
    And Health status chip should read "Active"
    And the Health form should hold the saved record
    And Health dropdown "Data Source" should be disabled
    And Health dropdown "Range Type" should be disabled
    And Health form button should read "Save"
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @navigation @p2
  Scenario: Leaving Edit without a change returns to the list without asking
    When User has already created a "Digital Counter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Analog ----------

  @analog @positive @p1 @sanity @e2e @devicekeyboard
  Scenario: Every editable field of an Analog record can be changed and saved
    When User has just created a new "Analog" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should hold the saved record
    And Health dropdown "Data Source" should be disabled
    And Health dropdown "Range Type" should be disabled
    And Health dropdown "Machine Status" should be enabled
    And Health dropdown "Parameter Name" should be enabled
    And Health dropdown "UOM" should be enabled
    And Health dropdown "No of Decimal" should be enabled
    When User renames the Health record to a new unique name
    Then Health field "Health Name" should hold the entered name
    When User enters "Edited analog #2" in the Health field "Description"
    Then Health field "Description" should hold "Edited analog #2"
    When User enters "Edited hardware / rev-9" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Edited hardware / rev-9"
    When User selects "Default" in the Health dropdown "Machine Status"
    Then Health dropdown "Machine Status" should read "Default"
    When User selects another Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the last offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User selects "1" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "1"
    When User enters "12.5" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "12.5"
    When User enters "22.5" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "22.5"
    When User enters "7.5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "7.5"
    When User enters "30.5" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "30.5"
    And Reserved Range should read "Lower : 7.5 - 12.5" and "Upper : 22.5 - 30.5" followed by the chosen UOM
    And Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 1
    And User turns the "min" wheel of Select Duration to 0
    And User turns the "sec" wheel of Select Duration to 5
    Then Select Duration wheels should read "1 hour", "0 min" and "5 sec"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "1h 5s"
    When User removes every uploaded PDF
    Then Upload PDF should be marked mandatory with no file attached
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-2.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-2.pdf"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-2.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(2/2 Uploaded)"
    When User taps the Health status chip
    Then Status Update should read "Are you sure you want to change the status from Active to Repair?"
    When User confirms the Status Update
    Then Status Update should be closed
    And Health status chip should read "Repair"
    When User notes every value on the Health form
    And User clicks Save on the Health form
    Then the Health record should be updated
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    And the Health row should keep its id
    And the Health row should show the status "Repair"
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    And Health status chip should read "Repair"
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @positive @p1 @sanity
  Scenario: The Health Timeout of an Analog record can be switched off and saved
    When User has already created a "Analog" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should hold the saved record
    And Health Timeout toggle should be on
    When User switches the Health Timeout off
    Then Health Timeout toggle should be off
    And the Health form should not show "Stop Trigger"
    When User notes every value on the Health form
    And User clicks Save on the Health form
    Then the Health record should be updated
    And the Health row should keep its id
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    And Health Timeout toggle should be off
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Duration ----------

  @digitalduration @positive @p1 @sanity @devicekeyboard
  Scenario: Every editable field of a Digital Duration record can be changed and saved
    When User has just created a new "Digital Duration" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should hold the saved record
    And Health dropdown "Data Source" should be disabled
    And Health dropdown "Range Type" should be disabled
    And Health dropdown "Machine Status" should be enabled
    When User renames the Health record to a new unique name
    Then Health field "Health Name" should hold the entered name
    When User enters "Edited duration #2" in the Health field "Description"
    Then Health field "Description" should hold "Edited duration #2"
    When User enters "Edited timer / rev-7" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Edited timer / rev-7"
    When User selects "Running" in the Health dropdown "Machine Status"
    Then Health dropdown "Machine Status" should read "Running"
    When User selects "1" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "1"
    When User enters "45.5" in the Health field "Safe"
    Then Health field "Safe" should hold "45.5"
    When User enters "65.5" in the Health field "Critical"
    Then Health field "Critical" should hold "65.5"
    And Reserved Range should read "45.5 - 65.5" followed by the saved UOM
    And Health Timeout toggle should be off
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 0
    And User turns the "min" wheel of Select Duration to 2
    And User turns the "sec" wheel of Select Duration to 30
    Then Select Duration wheels should read "0 hour", "2 min" and "30 sec"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "2m 30s"
    When User removes every uploaded PDF
    Then Upload PDF should be marked mandatory with no file attached
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-2.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-2.pdf"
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
    And User clicks Save on the Health form
    Then the Health record should be updated
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    And the Health row should keep its id
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @digitalduration @positive @p1
  Scenario: The status chip switches a Digital Duration record from Active to Repair and back after confirmation
    When User has already created a "Digital Duration" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should hold the saved record
    And Health status chip should read "Active"
    When User taps the Health status chip
    Then Status Update should read "Are you sure you want to change the status from Active to Repair?"
    When User confirms the Status Update
    Then Status Update should be closed
    And Health status chip should read "Repair"
    When User notes every value on the Health form
    And User clicks Save on the Health form
    Then the Health record should be updated
    And the Health row should keep its id
    And the Health row should show the status "Repair"
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    And Health status chip should read "Repair"
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And Health status chip should read "Repair"
    When User taps the Health status chip
    Then Status Update should read "Are you sure you want to change the status from Repair to Active?"
    When User confirms the Status Update
    Then Status Update should be closed
    And Health status chip should read "Active"
    When User notes every value on the Health form
    And User clicks Save on the Health form
    Then the Health record should be updated
    And the Health row should keep its id
    And the Health row should show the status "Active"
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    And Health status chip should read "Active"
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Counter ----------

  @digitalcounter @positive @p1 @devicekeyboard
  Scenario: Every editable field of a Digital Counter record can be changed and saved
    When User has just created a new "Digital Counter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should hold the saved record
    And Health dropdown "Data Source" should be disabled
    And Health dropdown "Range Type" should be disabled
    And Health dropdown "Machine Status" should be disabled
    And Health dropdown "Machine Status" should read "Running"
    When User renames the Health record to a new unique name
    Then Health field "Health Name" should hold the entered name
    When User enters "Edited counter #2" in the Health field "Description"
    Then Health field "Description" should hold "Edited counter #2"
    When User enters "Edited counter / rev-8" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Edited counter / rev-8"
    When User selects another Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the first offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User selects "2" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "2"
    When User enters "45.25" in the Health field "Safe"
    Then Health field "Safe" should hold "45.25"
    When User enters "65.75" in the Health field "Critical"
    Then Health field "Critical" should hold "65.75"
    And Reserved Range should read "45.25 - 65.75" followed by the chosen UOM
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 0
    And User turns the "min" wheel of Select Duration to 1
    And User turns the "sec" wheel of Select Duration to 30
    Then Select Duration wheels should read "0 hour", "1 min" and "30 sec"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "1m 30s"
    When User removes every uploaded PDF
    Then Upload PDF should be marked mandatory with no file attached
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-3.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-3.pdf"
    When User removes every uploaded image
    Then Upload Image should read "(0/2 Uploaded)"
    When User taps Add Image
    Then the image source sheet should offer "Take a Photo" and "Choose from Gallery"
    When User chooses "Choose from Gallery" on the image source sheet
    Then the file picker should be displayed
    When User picks "health-img-3.jpg" in the file picker
    Then the image editor should be displayed
    When User confirms the image editor
    Then Upload Image should show one more image
    And Upload Image should read "(1/2 Uploaded)"
    When User notes every value on the Health form
    And User clicks Save on the Health form
    Then the Health record should be updated
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    And the Health row should keep its id
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Status ----------

  @digitalstatus @positive @p1
  Scenario: Every editable field of a Digital Status record can be changed and saved — statuses added, renamed and deleted
    When User has just created a new "Digital Status" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should hold the saved record
    And Health dropdown "Data Source" should be disabled
    And Health dropdown "Machine Status" should be enabled
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User renames the Health record to a new unique name
    Then Health field "Health Name" should hold the entered name
    When User enters "Edited status #2" in the Health field "Description"
    Then Health field "Description" should hold "Edited status #2"
    When User enters "Edited switch / rev-6" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Edited switch / rev-6"
    When User selects "Running" in the Health dropdown "Machine Status"
    Then Health dropdown "Machine Status" should read "Running"
    When User clicks Add status and values
    Then Add Status and Values sheet should be displayed
    When User enters "Idle" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Idle"
    When User enters "2" in the Status field "Status value"
    Then Status field "Status value" should hold "2"
    When User picks the Status Color "Yellow"
    Then the Status note "Please select a color" should not be displayed
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / On, 0 / Off, 2 / Idle"
    When User taps the listed status "1 / On"
    Then Add Status and Values sheet should be displayed
    And Status field "Status Name" should hold "On"
    And Add Status and Values sheet button should read "Save"
    When User enters "Running" in the Status field "Status Name"
    Then Status field "Status Name" should hold "Running"
    When User clicks Add on the Add Status and Values sheet
    Then Add Status and Values sheet should be closed
    And the Health form should list the statuses "1 / Running, 0 / Off, 2 / Idle"
    When User clicks delete on the listed status "0 / Off"
    Then the Health delete confirmation should read "Are you sure you want to delete this Health Data?"
    When User confirms the Health delete
    Then the Health delete confirmation should be closed
    And the Health form should list the statuses "1 / Running, 2 / Idle"
    When User removes every uploaded PDF
    Then Upload PDF should be marked mandatory with no file attached
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-2.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-2.pdf"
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
    And User clicks Save on the Health form
    Then the Health record should be updated
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    And the Health row should keep its id
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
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
  Scenario: Every editable field of a Digital Meter record can be changed and saved
    When User has just created a new "Digital Meter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should hold the saved record
    And Health dropdown "Data Source" should be disabled
    And Health dropdown "Machine Status" should be disabled
    And Health dropdown "Machine Status" should read "Default"
    When User renames the Health record to a new unique name
    Then Health field "Health Name" should hold the entered name
    When User enters "Edited meter #2" in the Health field "Description"
    Then Health field "Description" should hold "Edited meter #2"
    When User enters "Edited meter / rev-6" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Edited meter / rev-6"
    When User selects another Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the last offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User selects "1" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "1"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-2.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf, health-doc-2.pdf"
    When User removes every uploaded image
    Then Upload Image should read "(0/2 Uploaded)"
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
    And User clicks Save on the Health form
    Then the Health record should be updated
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    And the Health row should keep its id
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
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
  Scenario: Every editable field of a Manual record can be changed and saved — reminder, users, range and timeout
    When User has just created a new "Manual" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should hold the saved record
    And Health dropdown "Data Source" should be disabled
    And Health dropdown "Range Type" should be disabled
    And Health dropdown "Machine Status" should be disabled
    And Health field "Set Reminder" should hold the saved reminder
    And the Health form should list the saved users
    When User renames the Health record to a new unique name
    Then Health field "Health Name" should hold the entered name
    When User enters "Edited manual #2" in the Health field "Description"
    Then Health field "Description" should hold "Edited manual #2"
    When User enters "Edited gauge / rev-4" in the Health field "Hardware Description"
    Then Health field "Hardware Description" should hold "Edited gauge / rev-4"
    When User selects another Parameter Name that has a UOM
    Then Health dropdown "Parameter Name" should read the chosen Parameter Name
    And Health dropdown "UOM" should read the first UOM the Parameter Name offers
    When User selects the first offered UOM
    Then Health dropdown "UOM" should read the chosen UOM
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User selects the reminder days "Mon, Thu"
    Then the reminder summary should name the days "Mon and Thu"
    When User switches Set Machine Stop Trigger on
    And User turns the reminder wheel "Trigger to HMI (Mins)" to its lowest value
    Then Manual Health Reminder should show "Trigger to HMI (Mins)" set to "05"
    When User submits the Manual Health Reminder
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the reminder summary with trigger and stop timeouts of "5" minutes
    When User clicks Add Users on the Health form
    Then Select Users sheet should be displayed
    And Select Users should no longer offer the saved users
    When User ticks the first listed user
    Then the ticked user should be ticked on Select Users
    When User submits Select Users
    Then Select Users sheet should be closed
    And the Health form should list the saved users and the ticked user
    When User removes every saved user from Add Users
    Then the Health form should list the ticked user under Add Users
    When User selects "1" in the Health dropdown "No of Decimal"
    Then Health dropdown "No of Decimal" should read "1"
    When User enters "11.5" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "11.5"
    When User enters "21.5" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "21.5"
    When User enters "6.5" in the Health field "Critical Min"
    Then Health field "Critical Min" should hold "6.5"
    When User enters "26.5" in the Health field "Critical Max"
    Then Health field "Critical Max" should hold "26.5"
    And Reserved Range should read "Lower : 6.5 - 11.5" and "Upper : 21.5 - 26.5" followed by the chosen UOM
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    When User taps the Health field "Stop Trigger"
    Then Select Duration popup should be displayed
    When User turns the "hour" wheel of Select Duration to 0
    And User turns the "min" wheel of Select Duration to 3
    And User turns the "sec" wheel of Select Duration to 10
    Then Select Duration wheels should read "0 hour", "3 min" and "10 sec"
    When User saves Select Duration
    Then Select Duration popup should be closed
    And Health field "Stop Trigger" should hold "3m 10s"
    When User removes every uploaded PDF
    Then Upload PDF should be marked mandatory with no file attached
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-2.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-2.pdf"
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
    And User clicks Save on the Health form
    Then the Health record should be updated
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    And the Health row should keep its id
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    And Health field "Set Reminder" should name the days "Mon and Thu"
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Negative ----------

  @regression @analog @negative @p1
  Scenario: Clearing the Health Name in Edit is refused and the record stays as saved
    When User has already created a "Analog" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User clears the Health field "Health Name"
    Then Health field "Health Name" should be empty
    When User clicks Save on the Health form
    Then Health field "Health Name" should show the error "This field is required"
    And "Edit Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    And the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @negative @p1
  Scenario Outline: An invalid Range Both on a <source> record is refused in Edit — <case>
    When User has already created a "<source>" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User enters "<safe min>" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "<safe min>"
    When User enters "<safe max>" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "<safe max>"
    When User clicks Save on the Health form
    Then the Health range should be rejected for <decimals> decimals
    And "Edit Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | source | case                        | decimals | safe min | safe max |
      | Analog | Safe Min above Safe Max     | 2        | 22       | 12       |
      | Manual | Safe Min above Safe Max     | 0        | 22       | 12       |
      | Manual | Safe Max above Critical Max | 0        | 10       | 30       |

  @regression @negative @p1
  Scenario Outline: A <source> record refuses a Safe above Critical in Edit
    When User has already created a "<source>" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User enters "70" in the Health field "Safe"
    Then Health field "Safe" should hold "70"
    When User enters "50" in the Health field "Critical"
    Then Health field "Critical" should hold "50"
    When User clicks Save on the Health form
    Then the Health range should be rejected for 0 decimals
    And "Edit Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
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

  @regression @digitalduration @negative @p1
  Scenario: Switching the Health Timeout on in Edit without a Stop Trigger is refused
    When User has already created a "Digital Duration" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And Health Timeout toggle should be off
    When User switches the Health Timeout on
    Then Health Timeout toggle should be on
    And Health field "Stop Trigger" should be empty
    When User clicks Save on the Health form
    Then Health field "Stop Trigger" should show the error "This field is required"
    And "Edit Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @negative @p1
  Scenario: Removing every PDF in Edit is refused and the record keeps its PDF
    When User has already created a "Analog" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User removes every uploaded PDF
    Then Upload PDF should be marked mandatory with no file attached
    When User clicks Save on the Health form
    Then the Health banner "PDF Required" should read "Please upload at least one PDF."
    And "Edit Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @negative @p1
  Scenario: Removing every image in Edit is refused and the record keeps its image
    When User has already created a "Analog" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User removes every uploaded image
    Then Upload Image should read "(0/2 Uploaded)"
    When User clicks Save on the Health form
    Then the Health banner "Image Required" should read "Please upload at least one image."
    And "Edit Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @manual @negative @p1
  Scenario: Removing every user of a Manual record in Edit is refused and the record keeps its users
    When User has already created a "Manual" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User removes every user from Add Users
    Then no user should be listed under Add Users
    When User clicks Save on the Health form
    Then the Health banner "Invalid" should read "Should be assigned to at least one user"
    And "Edit Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Edge cases ----------

  @regression @manual @appdefect @edge @p3
  Scenario: Switching the stop trigger on in Edit starts Trigger to HMI at its default 05
    When User has just created a new "Manual" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User taps the Health field "Set Reminder"
    Then Manual Health Reminder popup should be displayed
    When User switches Set Machine Stop Trigger on
    Then Manual Health Reminder should show "Trigger to HMI (Mins)" set to "05"
    When User closes the Manual Health Reminder popup
    Then Manual Health Reminder popup should be closed
    And Health field "Set Reminder" should hold the saved reminder
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @analog @edge @p1
  Scenario: Save without changes reports success and keeps every saved value
    When User has already created a "Analog" Health Parameter
    And User notes the Health Parameters count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should hold the saved record
    When User notes every value on the Health form
    And User clicks Save on the Health form
    Then the Health record should be updated
    And the Health row should keep its id
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters header should show the noted count

  @regression @digitalduration @edge @p1
  Scenario: Closing Status Update with its X keeps the status
    When User has already created a "Digital Duration" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And Health status chip should read "Active"
    When User taps the Health status chip
    Then Status Update should read "Are you sure you want to change the status from Active to Repair?"
    When User closes the Status Update
    Then Status Update should be closed
    And Health status chip should read "Active"
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    And the Health row should show the status "Active"
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health status chip should read "Active"
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalcounter @edge @p1
  Scenario: Leaving Edit with a change asks first, its X keeps the change, and confirming discards it
    When User has already created a "Digital Counter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User renames the Health record to a new unique name
    Then Health field "Health Name" should hold the entered name
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    And the Health exit alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User closes the Health exit alert
    Then the Health exit alert should be closed
    And "Edit Health" screen should still be displayed
    And Health field "Health Name" should hold the entered name
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    And the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Boundary values (BVA) ----------

  @regression @analog @bva @p2
  Scenario: A Health Name of exactly 50 characters can be saved in Edit
    When User has already created a "Analog" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User renames the Health record to a unique name of 50 characters
    Then Health field "Health Name" should hold the entered name
    And Health field "Health Name" should hold exactly 50 characters of the entered name
    When User notes every value on the Health form
    And User clicks Save on the Health form
    Then the Health record should be updated
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    And the Health row should keep its id
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @analog @bva @p1
  Scenario Outline: An Analog range at the boundary in Edit — <case> — is refused and the record stays as saved
    When User has already created a "Analog" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User enters "<safe min>" in the Health field "Safe Min"
    Then Health field "Safe Min" should hold "<safe min>"
    When User enters "<safe max>" in the Health field "Safe Max"
    Then Health field "Safe Max" should hold "<safe max>"
    When User clicks Save on the Health form
    Then the Health range should be rejected for 2 decimals
    And "Edit Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

    Examples:
      | case                       | safe min | safe max  |
      | Safe Min equal to Safe Max | 15       | 15        |
      | 9 digits                   | 10       | 123456789 |

  @regression @digitalcounter @bva @p1 @devicekeyboard
  Scenario: A one-sided range with Safe equal to Critical can be saved in Edit
    When User has already created a "Digital Counter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    When User enters "45" in the Health field "Safe"
    Then Health field "Safe" should hold "45"
    When User enters "45" in the Health field "Critical"
    Then Health field "Critical" should hold "45"
    When User notes every value on the Health form
    And User clicks Save on the Health form
    Then the Health record should be updated
    And the Health row should keep its id
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    And Reserved Range should read "45 - 45" followed by the saved UOM
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @bva @p1
  Scenario: A Digital Meter record takes a second PDF in Edit, refuses a third and saves two
    When User has already created a "Digital Meter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And Upload PDF should list exactly "health-doc-1.pdf"
    When User taps Upload PDF
    Then the file picker should be displayed
    When User picks "health-doc-2.pdf" in the file picker
    Then Upload PDF should list exactly "health-doc-1.pdf, health-doc-2.pdf"
    When User taps Upload PDF
    Then the Health banner "Limit Exceeded" should read "Maximum 2 PDFs allowed."
    And the file picker should not have opened
    And Upload PDF should list exactly "health-doc-1.pdf, health-doc-2.pdf"
    When User notes every value on the Health form
    And User clicks Save on the Health form
    Then the Health record should be updated
    And the Health row should keep its id
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalstatus @bva @p1
  Scenario: A Digital Status record takes a second image in Edit, Add Image is withdrawn at two and two are saved
    When User has already created a "Digital Status" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And Upload Image should read "(1/2 Uploaded)"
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
    And User clicks Save on the Health form
    Then the Health record should be updated
    And the Health row should keep its id
    When User taps the Health record
    Then "View Health" screen should be displayed
    And View Health should hold every value noted before saving
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalstatus @bva @p1
  Scenario: Removing the statuses of a Digital Status record in Edit until one is left is refused
    When User has already created a "Digital Status" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User swipes the Health record from right to left
    Then Edit and Delete should be offered on the swiped Health row
    When User clicks Edit on the swiped Health row
    Then "Edit Health" screen should be displayed
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User clicks delete on the listed status "0 / Off"
    Then the Health delete confirmation should read "Are you sure you want to delete this Health Data?"
    When User confirms the Health delete
    Then the Health delete confirmation should be closed
    And the Health form should list the statuses "1 / On"
    When User clicks Save on the Health form
    Then the Health form should refuse a single status
    And "Edit Health" screen should still be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine
