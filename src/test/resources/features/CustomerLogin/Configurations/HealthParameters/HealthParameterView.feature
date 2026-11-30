@regression @view @healthparameter
Feature: View Health Parameters on a machine

  View Health is opened by tapping a row. It shows the saved record with every control read-only;
  a Manual record also offers Duplicate.

  A view counts as passed only when View Health shows every value the record was saved with and offers no
  way to change it. A Duplicate counts as passed only when the clone is created, listed, and its own View
  shows every value the cloned form held when it was submitted.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Machines" feature
    And User has a machine for Health Parameters
    And User is on the Health Parameters list of the Health test machine

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: View Health opens from a tapped row and its back arrow returns to the list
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
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health breadcrumb should read "Configuration > Machines > Health Parameter > View"
    And Health record id on the form should match the Health row
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Analog ----------

  @analog @positive @p1 @sanity @e2e
  Scenario: View Health shows the saved Analog record read-only — range, reserved range and timeout
    When User has already created a "Analog" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health record id on the form should match the Health row
    And Health status chip should read "Active"
    And every Health field should be read-only with no upload or delete control
    And Health View should offer no button
    And the Health form should hold the saved record
    And Health dropdown "Range Type" should read "Both"
    And Reserved Range should read "Lower : 5.0 - 10.5" and "Upper : 20.25 - 25.0" followed by the saved UOM
    And Health Timeout toggle should be on
    And Health field "Stop Trigger" should hold "2m 3s"
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Duration ----------

  @regression @digitalduration @positive @p1 @sanity
  Scenario: View Health shows the saved Digital Duration record read-only — one-sided range
    When User has already created a "Digital Duration" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health record id on the form should match the Health row
    And Health status chip should read "Active"
    And every Health field should be read-only with no upload or delete control
    And Health View should offer no button
    And the Health form should hold the saved record
    And Health dropdown "Range Type" should read "Upper Limit Only"
    And Reserved Range should read "40 - 60" followed by the saved UOM
    And Health Timeout toggle should be off
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Counter ----------

  @regression @digitalcounter @positive @p1 @sanity
  Scenario: View Health shows the saved Digital Counter record read-only — Running status and one-sided range
    When User has already created a "Digital Counter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health record id on the form should match the Health row
    And Health status chip should read "Active"
    And every Health field should be read-only with no upload or delete control
    And Health View should offer no button
    And the Health form should hold the saved record
    And Health dropdown "Machine Status" should read "Running"
    And Health dropdown "Range Type" should read "Upper Limit Only"
    And Reserved Range should read "40 - 60" followed by the saved UOM
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Status ----------

  @regression @digitalstatus @positive @p1
  Scenario: View Health shows the saved Digital Status record read-only — its statuses
    When User has already created a "Digital Status" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health record id on the form should match the Health row
    And Health status chip should read "Active"
    And every Health field should be read-only with no upload or delete control
    And Health View should offer no button
    And the Health form should hold the saved record
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Digital Meter ----------

  @regression @digitalmeter @positive @p1
  Scenario: View Health shows the saved Digital Meter record read-only
    When User has already created a "Digital Meter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health record id on the form should match the Health row
    And Health status chip should read "Active"
    And every Health field should be read-only with no upload or delete control
    And Health View should offer no button
    And the Health form should hold the saved record
    And Health dropdown "No of Decimal" should read "3"
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @positive @p2
  Scenario: An uploaded image of a Digital Meter record opens in Preview
    When User has already created a "Digital Meter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Upload Image should read "(1/2 Uploaded)"
    When User taps the first uploaded image
    Then the image Preview should be displayed reading "1/1"
    When User clicks the back arrow on the image Preview
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @positive @p2
  Scenario: A saved PDF of a Digital Meter record opens in PDF Preview
    When User has already created a "Digital Meter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Upload PDF should list exactly "health-doc-1.pdf"
    When User taps the saved PDF "health-doc-1.pdf"
    Then PDF Preview should be displayed with its page counter
    And PDF Preview should offer Download and Share
    When User clicks the back arrow on PDF Preview
    Then "View Health" screen should be displayed
    And the Health form should hold the saved record
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @positive @p2
  Scenario: Download on PDF Preview saves the PDF of a Digital Meter record to the device
    When User has already created a "Digital Meter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    When User taps the saved PDF "health-doc-1.pdf"
    Then PDF Preview should be displayed with its page counter
    When User taps Download on PDF Preview
    Then the Android Save screen should offer a PDF file name
    When User saves the PDF on the Android Save screen
    Then the Health banner "Success" should read "PDF saved to disk"
    And PDF Preview should be displayed with its page counter
    And the device's Downloads should hold the saved PDF
    When the saved PDF is deleted from the device's Downloads
    Then the device's Downloads should no longer hold the saved PDF
    When User clicks the back arrow on PDF Preview
    Then "View Health" screen should be displayed
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalmeter @positive @p2
  Scenario: Share on PDF Preview opens the Android share sheet with the PDF of a Digital Meter record
    When User has already created a "Digital Meter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    When User taps the saved PDF "health-doc-1.pdf"
    Then PDF Preview should be displayed with its page counter
    When User taps Share on PDF Preview
    Then the Android share sheet should offer a PDF file
    When User dismisses the Android share sheet
    Then PDF Preview should be displayed with its page counter
    When User clicks the back arrow on PDF Preview
    Then "View Health" screen should be displayed
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Positive - Manual ----------

  @regression @manual @positive @p1
  Scenario: View Health shows the saved Manual record read-only — reminder and users — and offers only Duplicate
    When User has already created a "Manual" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health record id on the form should match the Health row
    And Health status chip should read "Active"
    And every Health field should be read-only with no upload or delete control
    And Health form button should read "Duplicate"
    And the Health form should hold the saved record
    And Health field "Set Reminder" should hold the saved reminder
    And the Health form should list the saved users
    And Reserved Range should read "Lower : 5 - 10" and "Upper : 20 - 25" followed by the saved UOM
    When User clicks the back arrow on the Health form
    Then the Health exit alert should not be displayed
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @manual @positive @p1
  Scenario: Duplicate on a Manual record opens a cloned Add New Health holding every saved value
    When User has already created a "Manual" Health Parameter
    And User notes the Health Parameters count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health form button should read "Duplicate"
    When User clicks Duplicate on View Health
    Then "Add New Health" screen should be displayed
    And Health note "This is a cloned Manual Health record. Please select a machine to assign it correctly." should be displayed
    And Health dropdown "Machine Name" should read the Health test machine
    And the Health form should hold the cloned record
    And Health form button should read "Submit"
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters header should show the noted count

  @regression @manual @positive @p1
  Scenario: Submitting a duplicated Manual record creates a new record holding the cloned values
    When User has already created a "Manual" Health Parameter
    And User notes the Health Parameters count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    When User clicks Duplicate on View Health
    Then "Add New Health" screen should be displayed
    And Health dropdown "Machine Name" should read the Health test machine
    When User enters a unique Health Name
    Then Health field "Health Name" should hold the entered name
    When User notes every value on the Health form
    And User clicks Submit on the Health form
    Then the Health banner "Success" should read "Record created successfully"
    And Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters header should show one more than the noted count
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the new Health Name in search
    And User waits for search results to load
    Then the new Health record should be the only one listed
    And the Health record should be listed with the noted Data Source, Parameter Name and UOM
    And the Health record should be listed as "Manual" with the cloned Parameter Name and UOM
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

  @regression @digitalmeter @negative @p1
  Scenario: Tapping the status chip in View changes nothing
    When User has already created a "Digital Meter" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And Health status chip should read "Active"
    When User taps the Health status chip
    Then Status Update should not appear
    And Health status chip should read "Active"
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    And the Health row should show the status "Active"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  @regression @digitalstatus @negative @p2
  Scenario: Tapping a status in View does not open it for editing
    When User has already created a "Digital Status" Health Parameter
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User taps the listed status "1 / On" in View
    Then Add Status and Values sheet should not open
    And the Health form should list the statuses "1 / On, 0 / Off"
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine

  # ---------- Edge cases ----------

  @regression @manual @edge @p2
  Scenario: The cloned form asks before it is left although nothing was typed, and its X keeps the clone
    When User has already created a "Manual" Health Parameter
    And User notes the Health Parameters count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    When User clicks Duplicate on View Health
    Then "Add New Health" screen should be displayed
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User closes the Health exit alert
    Then the Health exit alert should be closed
    And "Add New Health" screen should still be displayed
    And the Health form should hold the cloned record
    When User clicks the back arrow on the Health form
    Then the Health exit alert should be displayed
    When User confirms the Health exit alert
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters header should show the noted count

  # ---------- Boundary values (BVA) ----------

  @regression @digitalmeter @bva @p2
  Scenario: View Health shows a record holding the maximum of two PDFs and two images
    When User has already created a "Digital Meter" Health Parameter with two PDFs and two images
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Health record's name in search
    And User waits for search results to load
    Then the Health record should be the only one listed
    When User taps the Health record
    Then "View Health" screen should be displayed
    And every Health field should be read-only with no upload or delete control
    And the Health form should hold the saved record
    And Upload PDF should list exactly "health-doc-1.pdf, health-doc-2.pdf"
    And Upload Image should read "(2/2 Uploaded)"
    When User taps the first uploaded image
    Then the image Preview should be displayed reading "1/2"
    When User clicks the back arrow on the image Preview
    Then "View Health" screen should be displayed
    When User clicks the back arrow on the Health form
    Then Health Parameters list should be displayed for the Health test machine
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Health Parameters list should be displayed for the Health test machine
