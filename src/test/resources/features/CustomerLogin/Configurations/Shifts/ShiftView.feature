@regression @view
Feature: View Shift Details via Configuration Module


  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Shifts" feature


  # ---------- Navigation - open the View Shift popup ----------

  @navigation @p1 @sanity
  Scenario: Open View Shift popup by clicking on Shift record
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Shifts" feature
    Then verify user navigates to "Shifts" list screen
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Field visibility ----------

  @regression @navigation @p1 @sanity @e2e
  Scenario: Verify all fields are visible in View Shift popup
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    And Shift ID should be visible
    And Shift Name should be visible
    And Shift Start should be visible
    And Shift End should be visible
    And Shift Duration should be visible
    And Work Hours should be visible
    And Close "X" button should be visible
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Read-only ----------

  @regression @devicekeyboard @navigation @p1 @sanity
  Scenario: Verify all fields are non-editable in View Shift popup
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    When User tries to edit Shift Name field
    Then Shift Name field should not be editable
    When User tries to edit Shift Start field
    Then Shift Start field should not be editable
    When User tries to edit Shift End field
    Then Shift End field should not be editable
    Then Shift Duration field should be non-editable
    Then Work Hours field should be non-editable
    Then all fields should appear disabled in View Shift popup
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @navigation @p2
  Scenario: Verify no action buttons in View Shift popup
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    Then Save button should NOT be visible
    And Edit option should NOT be available
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Data accuracy ----------

  @regression @navigation @p1 @sanity
  Scenario: Verify displayed data matches created Shift
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    And all displayed Shift values should match previously saved data
    And Shift ID should start with hash SHA prefix
    And Shift Start and Shift End values should be displayed
    And Shift Duration and Work Hours values should be displayed
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @appfieldmissing @navigation @p2
  Scenario: Verify Shift status is displayed as Active or Inactive
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    Then status should be clearly displayed as Active or Inactive
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @regression @navigation @p2
  Scenario: Verify auto-computed field values are displayed in View Shift popup
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    And dependent field values should be displayed in View Shift popup
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- After an update ----------

  @regression @navigation @p2
  Scenario: Verify View Shift popup shows updated data after an update
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User swipes Shift record from right to left
    Then Edit option should be visible
    When User clicks on Edit button
    Then "Edit Shift" popup should be displayed
    When User updates Shift Name
    Then Shift Name should match updated data
    When User clicks Save button
    Then Shift should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    And Shift Name should match updated data
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid multiple clicks on Shift record should open only one View popup
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks multiple times quickly on Shift record
    Then only one View Shift popup should be displayed
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

  @edge @p3
  Scenario: Reopen View Shift popup multiple times
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User opens and closes View Shift popup multiple times
    Then Shift details should load correctly each time
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify View Shift popup UI elements and layout
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    And all fields should be properly aligned
    And labels should be clearly visible
    And values should be readable
    And all fields should appear disabled in View Shift popup
    When User clicks Close "X" button
    Then "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Navigation ----------

  @regression @navigation @p2
  Scenario: Close View Shift popup returns to list without Confirmation Alert
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Shift Name
    And User waits for search results to load
    Then system should display matching Shift results
    And User verifies Shift appears in list
    When User clicks on the Shift record
    Then "View Shift" popup should be displayed
    When User clicks Close "X" button
    Then no Confirmation Alert should appear
    And "View Shift" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list


  # ---------- Search ----------

  @regression @navigation @p3
  Scenario Outline: Validate Shift search behaviour
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters "<input>" in search field
    And User waits for search results to load
    Then system should return "<result>"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list

    Examples:
      | input      | result            |
      | Shift      | relevant results  |
      | zzznomatch | no results        |

  @regression @appdefect @search @navigation @p3
  Scenario: Shift search matches regardless of the case typed
    And User has already created a Shift
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters "SHIFT" in search field
    And User waits for search results to load
    Then system should return "record found"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Shift should be navigate into "Shifts" list
