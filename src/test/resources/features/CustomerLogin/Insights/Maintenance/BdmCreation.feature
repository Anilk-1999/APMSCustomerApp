# Notes for this feature (app facts, defects, history): docs/feature-notes/BdmCreation.md
@regression @maintenance @bdm
Feature: Create a Breakdown (BDM) maintenance request - Insights > Maintenance > Maintenance Tracker

  A BDM is created from the Maintenance Tracker's "+" > "Breakdown (BDM)" in two modes: Schedule plans a repair,
  Serviced records a repair already done. A Schedule BDM is read back in Upcoming, a Serviced BDM in Completed.
  BDMs are created only on the two machines set up for Maintenance automation.
  Lines marked "# confirm on the first run" hold texts the app has not shown yet; @needsdata scenarios wait for
  test data.

  Background:
    When User clicks on profile icon
    And User clicks on the "Maintenance" Insights tile
    Then the Maintenance Tracker should be displayed

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Open the Maintenance Tracker from Account Preferences > Insights > Maintenance
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    And the "Maintenance" Insights tile should be visible
    When User clicks on the "Maintenance" Insights tile
    Then the Maintenance Tracker should be displayed
    And the Maintenance Tracker should read "To make sure machine running smoothly and minimize downtime with the maintenance schedule tracker"
    And the "Upcoming" tracker tile should be visible with its count
    And the "Delayed" tracker tile should be visible with its count
    And the "Completed" tracker tile should be visible with its count
    And the "PM" tracker tile should be visible with its count
    And the "Cancelled" tracker tile should be visible with its count
    And the "Rescheduled" tracker tile should be visible with its count
    And the Maintenance Tracker "+" button should be visible

  @navigation @p1 @sanity
  Scenario: Open the Maintenance Tracker from Active Machines > machine > Maintenance
    When User clicks on the "Machines" dashboard tab
    Then the machines list should show the "All" tab
    When User opens the machine card of "Quick QA APMS Production Machine"
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User scrolls to the machine's Maintenance Tracker
    Then the machine's Maintenance Tracker should read "All maintenance events on the machine"
    And the machine's "Upcoming" maintenance card should be visible with its count
    And the machine's "Delayed" maintenance card should be visible with its count
    And the machine's "Completed" maintenance card should be visible with its count
    And the machine's "PM" maintenance card should be visible with its count
    And the machine's "Cancelled" maintenance card should be visible with its count
    And the machine's "Rescheduled" maintenance card should be visible with its count
    When User clicks the machine's Maintenance Tracker "+" button
    Then the "Select Request Form" sheet should be displayed
    When User closes the Select Request Form sheet with its X
    Then the "Select Request Form" sheet should be closed

  @navigation @p2
  Scenario: The machine's tracker "+" opens the BDM Request Form for that machine
    When User clicks on the "Machines" dashboard tab
    And User opens the machine card of "Quick QA APMS Production Machine"
    Then the machine view of "Quick QA APMS Production Machine" should be displayed
    When User scrolls to the machine's Maintenance Tracker
    And User clicks the machine's Maintenance Tracker "+" button
    Then the "Select Request Form" sheet should be displayed
    When User chooses the "Breakdown (BDM)" request form
    Then the "BDM Request Form" screen should be displayed
    And the Machine Name should be fixed to "Quick QA APMS Production Machine"
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the machine view of "Quick QA APMS Production Machine" should be displayed

  @navigation @p1
  Scenario: The tracker "+" offers the two request forms
    When User clicks the Maintenance Tracker "+" button
    Then the "Select Request Form" sheet should be displayed
    And the request form option "Preventive (PM)" should read "Scheduled periodically, to avoid equipment failures"
    And the request form option "Breakdown (BDM)" should read "Schedule, in response to machine failures."
    When User closes the Select Request Form sheet with its X
    Then the "Select Request Form" sheet should be closed
    And the Maintenance Tracker should be displayed

  @navigation @p1
  Scenario: Open the BDM Request Form - Schedule is selected and every field is shown
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    Then the "BDM Request Form" screen should be displayed
    And the BDM breadcrumb should read "BDM" > "Add"
    And the "Schedule" mode should be selected
    And the "Serviced" mode should not be selected
    And the "Machine Name *" dropdown should be visible
    And the "Reporting Date&Time *" field should be visible
    And the "Schedule Date&Time *" field should be visible
    And the "Duration *" field should be visible
    And the "Maintenance Stop Date & Time *" field should be visible
    And the Maintenance Stop section should read "Set the date and time for the machine to stop automatically for scheduled maintenance."
    And the "Cause *" field should be visible
    And the "Instructions" field should be visible
    And the "Assign Members" section should be visible with its "+" button
    And the Maintenance Activities section should read "Note: Add at least one Activity Group, Additional Activity, or Custom Activity."
    And the "Activity Groups" section should be visible with its "+" button
    And the "Additional Activities" section should be visible with its "+" button
    And the "Custom Activities" section should be visible with its "+" button
    And the "Add Image" button should be visible with "(0/10 Uploaded)"
    And the BDM Submit button should be visible
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @navigation @p1
  Scenario: Switch the BDM Request Form to Serviced - the Serviced fields are shown
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects the "Serviced" mode
    Then the "Serviced" mode should be selected
    And the "Schedule" mode should not be selected
    And the Reporting Date&Time should show today's date
    And the Start Date&Time should show today's date
    And the "Machine Name *" dropdown should be visible
    And the "Reporting Date&Time *" field should be visible
    And the "Start Date&Time *" field should be visible
    And the "End Date&Time *" field should be visible
    And the "Cause *" field should be visible
    And the "Instructions" field should be visible
    And the "Remarks" field should be visible
    And the "Corrective Measure" field should be visible
    And the "Assign Members" section should be visible with its "+" button
    And the "Activity Groups" section should be visible with its "+" button
    And the "Additional Activities" section should be visible with its "+" button
    And the "Custom Activities" section should be visible with its "+" button
    And the "Add Image" button should be visible with "(0/10 Uploaded)"
    And the BDM Submit button should be visible
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @navigation @p2
  Scenario: Switch back from Serviced to Schedule - the Schedule fields return
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects the "Serviced" mode
    Then the "Serviced" mode should be selected
    When User selects the "Schedule" mode
    Then the "Schedule" mode should be selected
    And the "Schedule Date&Time *" field should be visible
    And the "Duration *" field should be visible
    And the "Maintenance Stop Date & Time *" field should be visible
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @navigation @p2
  Scenario: The Upcoming tile lists Preventive (PM) and Breakdown (BDM) maintenance
    When User clicks the "Upcoming" tracker tile
    Then the "Upcoming" maintenance list should be displayed
    And the list should read "List of all upcoming maintenance"
    And the "Preventive (PM)" tab should be visible with its count
    And the "Breakdown (BDM)" tab should be visible with its count
    When User clicks the maintenance list back arrow
    Then the Maintenance Tracker should be displayed

  @navigation @p2
  Scenario: The Completed tile lists completed maintenance in a date range
    When User clicks the "Completed" tracker tile
    Then the "Completed Maintenance" maintenance list should be displayed
    And the list should read "List of all completed maintenances"
    And the completed list should show its "Selected Range"
    And the "Preventive (PM)" tab should be visible with its count
    And the "Breakdown (BDM)" tab should be visible with its count
    When User clicks the maintenance list back arrow
    Then the Maintenance Tracker should be displayed

  # ---------- Positive - Schedule ----------

  @positive @p1
  Scenario: Create a Schedule BDM with the mandatory fields and an activity group - read back in Upcoming > Breakdown (BDM)
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    Then the "BDM Request Form" screen should be displayed
    When User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    Then the Machine Name dropdown should show "Quick QA APMS Production Machine"
    And no "Machine license is not active" error should be shown
    When User sets the Reporting Date&Time to today at the current time
    Then the Reporting Date&Time should show today's date
    When User sets the Schedule Date&Time to tomorrow
    Then the Schedule Date&Time should show tomorrow's date
    When User sets the Duration to 2 day 2 hour 2 min
    Then the Duration field should show "2d 2h 2m"
    When User sets the Maintenance Stop Date & Time to the day after tomorrow
    Then the Maintenance Stop Date & Time should show the day after tomorrow's date
    When User enters a new BDM Cause
    Then the Cause field should hold the entered Cause
    When User adds the member "Anil Kumar M"
    Then the member "Anil Kumar M" should be listed under Assign Members
    When User adds the activity group "act grp 123"
    Then the activity group "act grp 123" should be listed under Activity Groups
    When User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show "Quick QA APMS Production Machine"
    And that BDM card should show "BDM"
    And that BDM card should show the noted Schedule Date&Time
    And that BDM card should read "Machine will stop on" the noted Maintenance Stop Date & Time
    When User opens that BDM card
    # confirm on the first run: the BDM view's labels
    Then the BDM view should show the noted Machine Name
    And the BDM view's "Date & Time" should show today's date
    And the BDM view should show the noted Schedule Date&Time
    And the BDM view should show the noted Duration
    And the BDM view should show the noted Maintenance Stop Date & Time
    And the BDM view should show the noted Cause
    And the BDM view should show the noted member "Anil Kumar M"
    And the BDM view should show the noted activity group "act grp 123"

  @positive @p1 @e2e
  Scenario: Create a Schedule BDM with every field - read back in Upcoming > Breakdown (BDM)
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User enters BDM Instructions "Check the hydraulic line and replace the worn seal"
    Then the Instructions field should hold "Check the hydraulic line and replace the worn seal"
    When User adds the member "Anil Kumar M"
    And User adds the member "Sumithra"
    Then the member "Anil Kumar M" should be listed under Assign Members
    And the member "Sumithra" should be listed under Assign Members
    When User adds the activity group "act grp 123"
    And User adds the additional activity "Activity_106947"
    And User adds the custom activity "Inspect the coupling for cracks"
    Then the activity group "act grp 123" should be listed under Activity Groups
    And the additional activity "Activity_106947" should be listed under Additional Activities
    And the custom activity "Inspect the coupling for cracks" should be listed under Custom Activities
    When User adds photo 1 from the gallery
    Then the image counter should read "(1/10 Uploaded)"
    When User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should read "Machine will stop on" the noted Maintenance Stop Date & Time
    When User opens that BDM card
    Then the BDM view should show the noted Machine Name
    And the BDM view's "Date & Time" should show today's date
    And the BDM view should show the noted Schedule Date&Time
    And the BDM view should show the noted Duration
    And the BDM view should show the noted Maintenance Stop Date & Time
    And the BDM view should show the noted Cause
    And the BDM view should show the noted Instructions
    And the BDM view should show the noted member "Anil Kumar M"
    And the BDM view should show the noted member "Sumithra"
    And the BDM view should show the noted activity group "act grp 123"
    And the BDM view should show the noted additional activity "Activity_106947"
    And the BDM view should show the noted custom activity "Inspect the coupling for cracks"
    And the BDM view should show 1 image

  @positive @p1
  Scenario: Create a Schedule BDM with only an additional activity
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the additional activity "Activity_106947"
    Then the additional activity "Activity_106947" should be listed under Additional Activities
    When User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the BDM view should show the noted Cause
    And the BDM view should show the noted additional activity "Activity_106947"

  @positive @p1
  Scenario: Create a Schedule BDM with only a custom activity
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the custom activity "Tighten the motor mounting bolts"
    Then the custom activity "Tighten the motor mounting bolts" should be listed under Custom Activities
    When User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the BDM view should show the noted Cause
    And the BDM view should show the noted custom activity "Tighten the motor mounting bolts"

  @positive @p2
  Scenario: Create a Schedule BDM assigned to every member with Select All
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User opens the Assign Members sheet
    Then the "Select Members" sheet should be displayed
    When User taps Select All in the sheet
    And User submits the sheet
    Then the member "admin" should be listed under Assign Members
    And the member "Ajith" should be listed under Assign Members
    And the member "Anil Kumar M" should be listed under Assign Members
    And the member "maintenance" should be listed under Assign Members
    And the member "nitish" should be listed under Assign Members
    And the member "sumi p" should be listed under Assign Members
    And the member "Sumithra" should be listed under Assign Members
    When User adds the activity group "act grp 123"
    And User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the BDM view should show the noted member "admin"
    And the BDM view should show the noted member "Ajith"
    And the BDM view should show the noted member "Anil Kumar M"
    And the BDM view should show the noted member "maintenance"
    And the BDM view should show the noted member "nitish"
    And the BDM view should show the noted member "sumi p"
    And the BDM view should show the noted member "Sumithra"

  @positive @p2
  Scenario: Create an activity group from the Select Activity Group sheet's "+" and use it in a Schedule BDM
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User opens the Activity Groups sheet
    Then the "Select Activity Group" sheet should be displayed
    When User clicks the sheet's "+" button
    Then the "Add Activity Group" popup should be displayed
    When User enters a new activity group Form Name in the popup
    And User enters the Form Description "Breakdown checks created from the BDM form" in the popup
    And User adds the activity "Activity_106947" to the popup's Activity Checklist
    Then the popup's Activity Checklist should list "Activity_106947"
    When User submits the popup
    Then the "Select Activity Group" sheet should be displayed
    And the sheet should list the new activity group
    When User picks the new activity group in the sheet
    And User submits the sheet
    Then the new activity group should be listed under Activity Groups
    When User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the BDM view should show the new activity group

  @positive @p2
  Scenario: Create an activity from the Select Activity sheet's "+" and use it in a Schedule BDM
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User opens the Additional Activities sheet
    Then the "Select Activity" sheet should be displayed
    When User clicks the sheet's "+" button
    Then the "Add New Activity" popup should be displayed
    When User enters a new Activity Name in the popup
    And User enters the Description "Breakdown check created from the BDM form" in the popup
    And User submits the popup
    Then the "Select Activity" sheet should be displayed
    And the sheet should list the new activity
    When User picks the new activity in the sheet
    And User submits the sheet
    Then the new activity should be listed under Additional Activities
    When User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the BDM view should show the new activity

  @positive @p1
  Scenario: Create a Schedule BDM on the second machine, Control plan Machine
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Control plan Machine" in the Machine Name dropdown
    Then the Machine Name dropdown should show "Control plan Machine"
    And no "Machine license is not active" error should be shown
    When User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show "Control plan Machine"
    And that BDM card should read "Machine will stop on" the noted Maintenance Stop Date & Time
    When User opens that BDM card
    Then the BDM view should show the noted Machine Name
    And the BDM view should show the noted Cause

  # ---------- Positive - Serviced ----------

  @positive @p1
  Scenario: Create a Serviced BDM with the mandatory fields - read back in Completed > Breakdown (BDM)
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects the "Serviced" mode
    And User selects "Control plan Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    Then the Reporting Date&Time should show today's date
    When User sets the Start Date&Time to earlier today
    Then the Start Date&Time should show today's date
    When User sets the End Date&Time to today one hour after the Start time
    Then the BDM Request Form's End Date&Time should read one hour after its Start Date&Time
    When User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the custom activity "Replace the drive belt"
    And User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    And that BDM card should show "Control plan Machine"
    When User opens that BDM card
    Then the BDM view should show the noted Machine Name
    And the BDM view's "Date & Time" should show today's date
    And the view's "Cause" should read the noted Cause
    And the view's "Custom Activities" count should read "1"
    When User expands the completed view's "Custom Activities" section
    Then the view should show "Replace the drive belt"
    When User expands the completed view's "Service Team Info" section
    Then the Service Team Info's "Start Date" should read the BDM Request Form's noted Start Date&Time
    And the Service Team Info's "End Date" should read the BDM Request Form's noted End Date&Time
    And the Service Team Info's member names should list "Anil Kumar M"

  @positive @p1
  Scenario: Create a Serviced BDM with every field - read back in Completed > Breakdown (BDM)
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects the "Serviced" mode
    And User selects "Control plan Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour after the Start time
    And User enters a new BDM Cause
    And User enters BDM Instructions "Isolate power before opening the gearbox"
    And User enters BDM Remarks "Gearbox oil was contaminated"
    And User enters BDM Corrective Measure "Flushed the gearbox and refilled with fresh oil"
    Then the Instructions field should hold "Isolate power before opening the gearbox"
    And the Remarks field should hold "Gearbox oil was contaminated"
    And the Corrective Measure field should hold "Flushed the gearbox and refilled with fresh oil"
    When User adds the member "Anil Kumar M"
    And User adds the member "Sumithra"
    And User adds the activity group "act grp 123"
    And User adds the additional activity "Activity_106947"
    And User adds the custom activity "Check the gearbox breather"
    And User adds photo 1 from the gallery
    Then the image counter should read "(1/10 Uploaded)"
    When User notes every value on the BDM Request Form
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Completed" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And a BDM card with the noted Cause should be listed
    When User opens that BDM card
    Then the BDM view should show the noted Machine Name
    And the view's "Cause" should read the noted Cause
    And the BDM view should show the noted Instructions
    And the BDM view should show the noted Remarks
    And the BDM view should show the noted Corrective Measure
    And the view's "Post-Maintenance" count should read "1"
    And the view's "Activity Groups" count should read "1"
    And the view's "Additional Activities" count should read "1"
    And the view's "Custom Activities" count should read "1"
    When User expands the completed view's "Activity Groups" section
    Then the view should show "act grp 123"
    When User expands the completed view's "Additional Activities" section
    Then the view should show "Activity_106947"
    When User expands the completed view's "Custom Activities" section
    Then the view should show "Check the gearbox breather"
    When User expands the completed view's "Service Team Info" section
    Then the Service Team Info's "Start Date" should read the BDM Request Form's noted Start Date&Time
    And the Service Team Info's "End Date" should read the BDM Request Form's noted End Date&Time
    And the Service Team Info's member names should list "Anil Kumar M"
    And the Service Team Info's member names should list "Sumithra"

  # ---------- Negative ----------

  @negative @p1
  Scenario: Submit an empty Schedule BDM - the banner and every mandatory field's error
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Fill All The Mandatory Fields"
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the Machine Name dropdown should show the error "Machine Name *, This field is required"
    And the "Reporting Date&Time *" field should show the error "This field is required"
    And the "Schedule Date&Time *" field should show the error "This Field Is Required"
    And the "Duration *" field should show the error "This field is required"
    And the "Maintenance Stop Date & Time *" field should show the error "This field is required"
    And the "Cause *" field should show the error "This field is required"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: Submit an empty Serviced BDM - the banner and every mandatory field's error
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects the "Serviced" mode
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Fill All The Mandatory Fields"
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the Machine Name dropdown should show the error "Machine Name *, This field is required"
    And the "End Date&Time *" field should show the error "This Field Is Required"
    And the "Cause *" field should show the error "This field is required"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A Schedule BDM without a Machine Name is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Fill All The Mandatory Fields"
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the Machine Name dropdown should show the error "Machine Name *, This field is required"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A Schedule BDM without a Reporting Date&Time is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Fill All The Mandatory Fields"
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the "Reporting Date&Time *" field should show the error "This field is required"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A Schedule BDM without a Schedule Date&Time is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Fill All The Mandatory Fields"
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the "Schedule Date&Time *" field should show the error "This Field Is Required"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A Schedule BDM without a Duration is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Fill All The Mandatory Fields"
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the "Duration *" field should show the error "This field is required"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A Schedule BDM without a Maintenance Stop Date & Time is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Fill All The Mandatory Fields"
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the "Maintenance Stop Date & Time *" field should show the error "This field is required"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A Schedule BDM without a Cause is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Fill All The Mandatory Fields"
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the "Cause *" field should show the error "This field is required"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A Cause of only spaces is refused
    # confirm on the first run: whether spaces count as empty
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters the BDM Cause "     "
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Fill All The Mandatory Fields"
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the "Cause *" field should show the error "This field is required"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A Schedule BDM without a member is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the BDM banner should read "Alert" and "Add Assign Member."
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A Schedule BDM without any activity is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User clicks the BDM Submit button
    Then the BDM banner should read "Add Activity Groups Or Additional Activities Or Custom Activities."
    When User taps the BDM banner
    Then the BDM banner should be dismissed
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: Schedule Date&Time earlier than Reporting Date&Time is refused
    # confirm on the first run: the error's exact text and whether it shows on picking or on Submit
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to today one hour before the Reporting time
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the "Schedule Date&Time *" field should show the error "Sched. Date ≥ Report Date"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: Maintenance Stop Date & Time earlier than Schedule Date&Time is refused
    # confirm on the first run: the error's exact text and whether it shows on picking or on Submit
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to the day after tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User clicks the BDM Submit button
    Then the "Maintenance Stop Date & Time *" field should show the error "Stop Date > Schedule Date"
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: Serviced End Date&Time earlier than Start Date&Time is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects the "Serviced" mode
    And User selects "Control plan Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Start Date&Time to earlier today
    And User sets the End Date&Time to today one hour before the Start time
    Then the BDM banner should read "Invalid" and "End must be after Start"
    And the "End Date&Time *" field should be empty
    And the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: A machine without an active license is not offered in the Machine Name dropdown
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    Then the Machine Name dropdown should not offer "Machine_0208"
    And the Machine Name dropdown should offer "Quick QA APMS Production Machine"
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: Reporting Date&Time offers only today
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Reporting Date&Time calendar
    Then today should be enabled in the calendar
    And yesterday should be disabled in the calendar
    And tomorrow should be disabled in the calendar
    When User cancels the calendar
    Then the Reporting Date&Time field should be empty
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: Schedule Date&Time does not offer a day before today
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Schedule Date&Time calendar
    Then today should be enabled in the calendar
    And tomorrow should be enabled in the calendar
    And yesterday should be disabled in the calendar
    When User cancels the calendar
    Then the Schedule Date&Time field should be empty
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @negative @p1
  Scenario: Maintenance Stop Date & Time does not offer a day before today
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Maintenance Stop Date & Time calendar
    Then today should be enabled in the calendar
    And tomorrow should be enabled in the calendar
    And yesterday should be disabled in the calendar
    When User cancels the calendar
    Then the Maintenance Stop Date & Time field should be empty
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @negative @p2
  Scenario: Serviced End Date&Time offers no later day than today
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects the "Serviced" mode
    And User opens the End Date&Time calendar
    Then today should be enabled in the calendar
    And tomorrow should be disabled in the calendar
    When User cancels the calendar
    Then the End Date&Time field should be empty
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  # ---------- Edge cases ----------

  @appdefect @edge @p1 @sanity
  Scenario: Leaving the BDM Request Form with typed data asks first - Yes, Exit leaves without saving
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User enters a new BDM Cause
    And User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    And the Confirmation Alert should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And no BDM card with the noted Cause should be listed

  @appdefect @edge @p2
  Scenario: Closing the Confirmation Alert with its X keeps the BDM Request Form and the typed data
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User enters a new BDM Cause
    And User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User closes the Confirmation Alert with its X
    Then the BDM Request Form should still be displayed
    And the Cause field should hold the entered Cause
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: Leaving the BDM Request Form with nothing entered does not ask
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    Then the "BDM Request Form" screen should be displayed
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p1
  Scenario: Leaving the BDM Request Form with nothing entered does not ask after a BDM record was viewed
    Given a Schedule BDM on "Quick QA APMS Production Machine" is listed in Upcoming > Breakdown (BDM)
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    And User opens that BDM card
    Then the "BDM View Form" view should be displayed
    When User clicks the view's back arrow
    Then the "Upcoming" maintenance list should be displayed
    When User clicks the maintenance list back arrow
    Then the Maintenance Tracker should be displayed
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    Then the "BDM Request Form" screen should be displayed
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: Closing the Select Duration popup with its X leaves Duration empty
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Duration popup
    Then the "Select Duration" popup should show "0 day", "0 hour" and "0 min"
    When User closes the Select Duration popup with its X
    Then the Duration field should be empty
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: Dismissing the Select Members sheet without a pick adds no member
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Assign Members sheet
    Then the "Select Members" sheet should be displayed
    When User dismisses the sheet
    Then no member should be listed under Assign Members
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: Dismissing the Select Activity Group sheet without a pick adds no activity group
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Activity Groups sheet
    Then the "Select Activity Group" sheet should be displayed
    When User dismisses the sheet
    Then no activity group should be listed under Activity Groups
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: Search in the Select Members sheet narrows the list to the typed name
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Assign Members sheet
    Then the "Select Members" sheet should be displayed
    When User searches the sheet for "Sumi"
    Then the sheet should list "sumi p"
    And the sheet should list "Sumithra"
    And the sheet should not list "Anil Kumar M"
    When User dismisses the sheet
    And User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: Search in the Select Activity Group sheet narrows the list to the typed name
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Activity Groups sheet
    Then the "Select Activity Group" sheet should be displayed
    When User searches the sheet for "act grp"
    Then the sheet should list "act grp 123"
    And the sheet should not list "ActGroup_592048"
    When User dismisses the sheet
    And User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: The Select Activity Group sheet's "+" opens Add Activity Group - closing it adds nothing
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Activity Groups sheet
    Then the "Select Activity Group" sheet should be displayed
    When User clicks the sheet's "+" button
    Then the "Add Activity Group" popup should be displayed
    And the "Form Name *" field should be visible in the popup
    And the "Form Description" field should be visible in the popup
    And the "Activity Checklist" section should be visible in the popup
    When User closes the popup with its X
    Then the "Select Activity Group" sheet should be displayed
    When User dismisses the sheet
    And User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: The Select Activity sheet's "+" opens Add New Activity - closing it adds nothing
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Additional Activities sheet
    Then the "Select Activity" sheet should be displayed
    When User clicks the sheet's "+" button
    Then the "Add New Activity" popup should be displayed
    And the "Activity Name *" field should be visible in the popup
    And the "Description" field should be visible in the popup
    And the "Is Function Applicable" switch should be visible in the popup
    When User closes the popup with its X
    Then the "Select Activity" sheet should be displayed
    When User dismisses the sheet
    And User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: Remove a member, an activity group, an additional activity and a custom activity before Submit
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User adds the member "Anil Kumar M"
    And User adds the member "Sumithra"
    And User adds the activity group "act grp 123"
    And User adds the additional activity "Activity_106947"
    And User adds the custom activity "Inspect the coupling for cracks"
    When User removes the member "Sumithra" with its delete icon
    Then the member "Sumithra" should not be listed under Assign Members
    And the member "Anil Kumar M" should be listed under Assign Members
    When User removes the activity group "act grp 123" with its delete icon
    Then the activity group "act grp 123" should not be listed under Activity Groups
    When User removes the additional activity "Activity_106947" with its delete icon
    Then the additional activity "Activity_106947" should not be listed under Additional Activities
    When User removes the custom activity "Inspect the coupling for cracks" with its delete icon
    Then the custom activity "Inspect the coupling for cracks" should not be listed under Custom Activities
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: Add Image offers the camera and the gallery - dismissing it adds nothing
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User clicks the Add Image button
    Then the image options should offer "Take a Photo"
    And the image options should offer "Choose from Gallery"
    When User dismisses the image options
    Then the image counter should read "(0/10 Uploaded)"
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: Remove an added image before Submit
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User adds photo 1 from the gallery
    Then the image counter should read "(1/10 Uploaded)"
    When User removes the added image
    Then the image counter should read "(0/10 Uploaded)"
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @edge @p2
  Scenario: The Cause typed in Schedule carries over to Serviced and back
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User enters a new BDM Cause
    And User selects the "Serviced" mode
    Then the "Serviced" mode should be selected
    And the Cause field should hold the entered Cause
    When User selects the "Schedule" mode
    Then the Cause field should hold the entered Cause
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @edge @p1
  Scenario: Tapping Submit twice quickly creates one BDM
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds the activity group "act grp 123"
    And User double-taps the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected
    And exactly one BDM card with the noted Cause should be listed

  # ---------- Boundary values (BVA) ----------

  @bva @p1
  Scenario: Duration 0 day 0 hour 30 min - the minimum - is accepted
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User sets the Duration to 0 day 0 hour 30 min
    Then the Duration field should show "30m"
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @bva @p1
  Scenario: Duration 0 day 0 hour 29 min - one minute under the minimum - is refused
    # confirm on the first run: the refusal's text
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User opens the Duration popup
    And User sets the duration drums to 0 day 0 hour 29 min
    And User clicks Apply in the Select Duration popup
    Then the Duration should be refused
    When User closes the Select Duration popup with its X
    Then the Duration field should be empty
    When User clicks the BDM form back arrow
    Then no Confirmation Alert should appear
    And the Maintenance Tracker should be displayed

  @bva @p2
  Scenario: A Cause of 250 characters - the limit - is kept whole
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User enters a BDM Cause of 250 characters
    Then the Cause field should hold all 250 characters
    And the "Cause" counter should read "(250/250)"
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @bva @p2
  Scenario: A Cause of 251 characters is cut to 250
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User enters a BDM Cause of 251 characters
    Then the Cause field should hold the first 250 characters
    And the "Cause" counter should read "(250/250)"
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @bva @p2
  Scenario: Instructions of 250 characters - the limit - are kept whole
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User enters BDM Instructions of 250 characters
    Then the Instructions field should hold all 250 characters
    And the "Instructions" counter should read "(250/250)"
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @bva @p2
  Scenario: Instructions of 251 characters are cut to 250
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User enters BDM Instructions of 251 characters
    Then the Instructions field should hold the first 250 characters
    And the "Instructions" counter should read "(250/250)"
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @bva @p2
  Scenario: Serviced Remarks and Corrective Measure of 250 characters - the limit - are kept whole
    # confirm on the first run: both fields' limits (their counters)
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects the "Serviced" mode
    And User enters BDM Remarks of 250 characters
    And User enters BDM Corrective Measure of 250 characters
    Then the "Remarks" counter should read "(250/250)"
    And the "Corrective Measure" counter should read "(250/250)"
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @bva @p2
  Scenario: Ten images - the limit - are accepted
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User adds photos 1 to 10 from the gallery
    Then the image counter should read "(10/10 Uploaded)"
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @bva @p2
  Scenario: An eleventh image is refused
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User adds photos 1 to 10 from the gallery
    Then the image counter should read "(10/10 Uploaded)"
    When User tries to add another image
    Then the BDM banner should read "Alert" and "You can only upload up to 10 images."
    And the image counter should read "(10/10 Uploaded)"
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed

  @needsdata @bva @p2
  Scenario: One hundred activities - the limit - are accepted
    # needs activities that add up to 100 (a group counts as its activities); the user to confirm the data
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds activities that add up to 100
    And User clicks the BDM Submit button
    Then the BDM Request Form should close
    And the Maintenance Tracker should be displayed
    When User clicks the "Upcoming" tracker tile
    And User opens the "Breakdown (BDM)" tab
    Then the "Breakdown (BDM)" tab should be selected

  @needsdata @bva @p2
  Scenario: A hundred and first activity is refused
    # needs activities that add up to 101; confirm on the first run: the refusal's text
    When User clicks the Maintenance Tracker "+" button
    And User chooses the "Breakdown (BDM)" request form
    And User selects "Quick QA APMS Production Machine" in the Machine Name dropdown
    And User sets the Reporting Date&Time to today at the current time
    And User sets the Schedule Date&Time to tomorrow
    And User sets the Duration to 2 day 2 hour 2 min
    And User sets the Maintenance Stop Date & Time to the day after tomorrow
    And User enters a new BDM Cause
    And User adds the member "Anil Kumar M"
    And User adds activities that add up to 101
    And User clicks the BDM Submit button
    Then the BDM Request Form should still be displayed
    When User clicks the BDM form back arrow
    Then the "Confirmation Alert" popup should be displayed
    When User clicks "Yes, Exit" on the Confirmation Alert
    Then the Maintenance Tracker should be displayed
