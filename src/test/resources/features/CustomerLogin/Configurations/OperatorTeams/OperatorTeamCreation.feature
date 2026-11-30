@regression @create
Feature: Create Operator Team via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Operator Team" feature

  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Operator Team list screen and verify the list
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Operator Team" feature
    Then verify user navigates to "Operator Team" list screen
    Then Operator Team list should be displayed
    And Operator Team header should show the number of teams
    And every rendered Operator Team row should show an id, a name, a status and an operator count
    And Search button should be visible in Operator Team list
    And Add button should be visible in Operator Team list

  # ---------- Open the Add New Operator Team popup ----------

  @navigation @p1 @sanity
  Scenario: Open Add New Operator Team popup and verify all fields
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    And Team Code field should show the hint "Team Code"
    And Team Name field should show the hint "Team Name *"
    And Description field should show the hint "Description"
    And Team Code field should be empty
    And Team Name field should be empty
    And Description field should be empty
    And Add Team Members section should be marked mandatory
    And Add Team Members section should explain "Select an operator and mark one member as the lead. The level shown is the operator's own, set on the Operator form."
    And Add Team Members section should say "Add an operator to start the team"
    And Operator Team popup button should read "Submit"
    And Close "X" button should be visible in Operator Team popup
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Positive ----------

  @regression @positive @p1 @smoke @sanity
  Scenario: Create Operator Team with mandatory fields only
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Name
    Then Team Name field should contain the entered Team Name
    When User clicks the Add Team Member button
    Then team member 1 should be added
    When User picks operator 1 for team member 1
    Then team member 1 should show the picked operator
    Then team member 1 Level should be filled from its operator
    Then team member 1 header should show its Level
    When User clicks Submit button in Operator Team popup
    Then the Operator Team banner should read "Operator team created with 1 member"
    And Operator Team should be created successfully
    And Operator Team count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show Status "Active"
    And Operator Team row should show 1 operator
    And Operator Team row should show a Team Code generated from the Team Name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p1 @sanity @e2e
  Scenario: Create Operator Team with all fields and two members
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Code
    Then Team Code field should contain the entered Team Code
    When User enters valid Team Name
    Then Team Name field should contain the entered Team Name
    When User enters valid Description
    Then Description field should contain the entered Description
    When User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks the Add Team Member button
    Then team member 2 should be added
    When User picks operator 2 for team member 2
    And team member 2 Level should be filled from its operator
    Then Add Team Members count should read 2
    When User clicks Submit button in Operator Team popup
    Then the Operator Team banner should read "Operator team created with 2 members"
    And Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show the entered Team Code
    And Operator Team row should show 2 operators
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And Description in the popup should equal the entered Description
    And the popup should list exactly the operators picked for the team with their Levels
    And the Team lead in the popup should be the operator picked for team member 1
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p2
  Scenario: Create Operator Team with the second member as Team lead
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks the Add Team Member button
    And User picks operator 2 for team member 2
    And team member 2 Level should be filled from its operator
    And User makes team member 2 the Team lead
    Then team member 2 should be the Team lead
    And team member 1 should not be the Team lead
    When User clicks Submit button in Operator Team popup
    Then Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And the Team lead in the popup should be the operator picked for team member 2
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p2
  Scenario: Create Operator Team with special characters in Team Name
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters Team Name with special characters
    Then Team Name field should contain the entered Team Name
    When User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And Team Name in the popup should equal the entered Team Name
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p2
  Scenario: Create Operator Team with leading and trailing spaces in Team Name
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters Team Name with leading and trailing spaces
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And Team Name in the popup should equal the entered Team Name
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Team members ----------

  @regression @positive @p1
  Scenario: The first team member becomes the Team lead automatically
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User clicks the Add Team Member button
    Then team member 1 should be added
    And team member 1 should be the Team lead
    And Add Team Members count should read 1
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  @regression @positive @p1
  Scenario: Making another member Team lead moves the lead
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User clicks the Add Team Member button
    And User clicks the Add Team Member button
    Then team member 2 should be added
    And team member 1 should be the Team lead
    And team member 2 should not be the Team lead
    When User makes team member 2 the Team lead
    Then team member 2 should be the Team lead
    And team member 1 should not be the Team lead
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  @regression @positive @p2
  Scenario: Removing the Team lead hands the lead to the remaining member
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User clicks the Add Team Member button
    And User clicks the Add Team Member button
    And User makes team member 2 the Team lead
    Then team member 2 should be the Team lead
    When User removes team member 2
    Then Add Team Members count should read 1
    And team member 1 should be the Team lead
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  @regression @positive @p2
  Scenario: Removing every member brings back the empty-team message
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User clicks the Add Team Member button
    Then team member 1 should be added
    When User removes team member 1
    Then no team member should be listed
    And Add Team Members section should say "Add an operator to start the team"
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Submit an empty Add New Operator Team popup
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User clicks Submit button in Operator Team popup
    Then Team Name field should show "This field is required"
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: Create Operator Team without any team member
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Name
    And User clicks Submit button in Operator Team popup
    Then the Operator Team banner should read "Add at least one team member."
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: Create Operator Team with a member that has no operator
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Name
    And User clicks the Add Team Member button
    And User clicks Submit button in Operator Team popup
    Then team member 1 Operator should show "This field is required"
    And team member 1 Level should not show an error
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen

  # "A member that has an operator but no level" is gone: build 1.0.25 fills the Level from the operator.

  @regression @negative @p2
  Scenario: Create Operator Team with only spaces in Team Name
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters only spaces in Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then Team Name field should show "This field is required"
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen

  @regression @negative @p2
  Scenario: Team Name accepts at most 50 characters
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User types 51 characters into Team Name
    Then Team Name field should hold exactly 50 characters
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: Team Code must be at least 2 characters
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User types a 1-character Team Code
    Then Team Code field should show "Team code must be at least 2 characters"
    When User types a 2-character Team Code
    Then Team Code field should not show an error
    When User types a 1-character Team Code
    And User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then Team Code field should show "Team code must be at least 2 characters"
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: Team Code allows at most 50 characters
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User types a 50-character Team Code
    Then Team Code field should not show an error
    When User types a 51-character Team Code
    Then Team Code field should show "Maximum 50 characters allowed."
    When User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then Team Code field should show "Maximum 50 characters allowed."
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen

  @regression @negative @p2
  Scenario: Create Operator Team with a 50-character Team Code
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User types a 50-character Team Code
    Then Team Code field should not show an error
    When User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show the entered Team Code
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: Team Code must be unique
    Given another Operator Team exists with a known Team Code
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters the Team Code of the other Operator Team
    And User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then Team Code field should show "This team code already exists."
    And the Operator Team banner should name the duplicated Team Code
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen

  @regression @negative @p2
  Scenario: Description accepts at most 250 characters
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User types 251 characters into Description
    Then Description field should hold exactly 250 characters
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: An operator already in the team is not offered for another member
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    Then team member 1 should show the picked operator
    When User clicks the Add Team Member button
    Then the Operator menu of team member 2 should not offer the operator picked for team member 1
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  # ---------- Team Name and Team Code rules ----------

  @regression @negative @p2
  Scenario: Two Operator Teams can share the same Team Name
    Given another Operator Team exists with a known Team Name
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters the Team Name of the other Operator Team
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then the Operator Team banner should read "Operator team created with 1 member"
    And Operator Team should be created successfully
    And Operator Team count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And exactly 2 Operator Teams should be listed with the entered Team Name, each with its own ID
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p2
  Scenario: Team Code is converted to upper case as it is typed
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User types a lower-case Team Code
    Then Team Code field should show the typed code in upper case
    And Team Code field should not show an error
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: Team Code uniqueness ignores letter case
    Given another Operator Team exists with a known Team Code
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters the Team Code of the other Operator Team in lower case
    Then Team Code field should show the typed code in upper case
    When User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then Team Code field should show "This team code already exists."
    And the Operator Team banner should name the duplicated Team Code
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen

  @regression @negative @p2
  Scenario: Spaces around the Team Code are trimmed on save
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters a Team Code with leading and trailing spaces
    And User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then the Operator Team banner should read "Operator team created with 1 member"
    And Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show the entered Team Code without its spaces
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p2
  Scenario: Team Code accepts special characters
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters a Team Code with special characters
    Then Team Code field should not show an error
    When User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then the Operator Team banner should read "Operator team created with 1 member"
    And Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show the entered Team Code
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p2
  Scenario: A Team Code of only spaces is replaced by one generated from the Team Name
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters a Team Code of only spaces
    And User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then the Operator Team banner should read "Operator team created with 1 member"
    And Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show a Team Code generated from the Team Name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Team members - levels, operators, expand and collapse ----------

  @regression @negative @p1
  Scenario: The same operator can be in two teams and shows the same Level in both
    Given another Operator Team exists with a known member
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks the other Operator Team's operator for team member 1
    Then team member 1 Level should be the one the other Operator Team shows for that operator
    When User clicks Submit button in Operator Team popup
    Then the Operator Team banner should read "Operator team created with 1 member"
    And Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And the popup should list exactly the operators picked for the team with their Levels
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the other Operator Team Name
    And User waits for search results to load
    Then the other Operator Team should be listed
    When User clicks on the other Operator Team record
    Then "View Operator Team" popup should be displayed
    And the other Operator Team should still list its operator with its original level
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p2
  Scenario: Collapsing a team member hides its fields and expanding shows them again
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User collapses team member 1
    Then team member 1 Operator and Level fields should be hidden
    And team member 1 should show the picked operator
    And team member 1 header should show its Level
    When User expands team member 1
    Then team member 1 Operator field should show the picked operator
    And team member 1 Level field should show its Level
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: A team member's Level is one of the levels defined in Roles & Levels and cannot be changed
    When User goes back to Account Preferences from the list
    And User opens Roles & Levels from Configurations
    Then Roles & Levels should list at least one role
    When User reads the skill levels of every role in Roles & Levels
    And User goes back to Account Preferences from the list
    And User clicks on "Operator Team" feature
    Then Operator Team list should be displayed
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    Then team member 1 Level should be filled from its operator
    And team member 1 Level should be one of the skill levels from Roles & Levels
    And team member 1 Level should be locked
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  # ---------- Where Operator Teams are used - Machine Operator Team Subscription ----------

  @regression @integration @negative @p1
  Scenario: A new Operator Team is offered in a team-operated machine's Operator Team Subscription
    Given a Production machine operated by a team exists
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button in Operator Team popup
    Then Operator Team should be created successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User clicks search close X button
    Then search field should be closed
    When User goes back to Account Preferences from the list
    And User clicks on "Machines" feature
    And User searches for the team-operated machine
    And User long presses the team-operated machine
    Then Action Menus should offer "Operator Team"
    When User opens Operator Team Subscription from Action Menus
    Then Operator Team Subscription popup should be displayed
    When User clicks the add button in Operator Team Subscription
    Then Select Operator Teams sheet should be displayed
    When User searches the Select Operator Teams sheet for the new Operator Team
    Then the Select Operator Teams sheet should offer the new Operator Team with its ID
    When User dismisses the Select Operator Teams sheet
    Then Select Operator Teams sheet should be closed
    When User closes the Operator Team Subscription popup
    Then Operator Team Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User goes back to Account Preferences from the list
    And User clicks on "Operator Team" feature
    Then Operator Team list should be displayed
    And User should return to Operator Team list screen

  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Rapid multiple Submit clicks create one Operator Team
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Name
    And User clicks the Add Team Member button
    And User picks operator 1 for team member 1
    And team member 1 Level should be filled from its operator
    And User clicks Submit button multiple times in Operator Team popup
    Then Operator Team should be created successfully
    And Operator Team count should increase by 1
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And exactly one Operator Team should be listed with the entered Team Name
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Close behaviour ----------

  @regression @edge @p2
  Scenario: Close popup after typing a name asks for confirmation and discards it
    When User notes the Operator Team count
    And User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Name
    Then Team Name field should contain the entered Team Name
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And Operator Team count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then no Operator Team should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @edge @p2
  Scenario: Dismissing the exit confirmation keeps the typed Team Name
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User enters valid Team Name
    And User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User dismisses the Operator Team Confirmation Alert
    Then the Operator Team Confirmation Alert should be closed
    And "Add New Operator Team" popup should be displayed
    And Team Name field should contain the entered Team Name
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen

  @edge @p3
  Scenario: Closing an untouched popup needs no confirmation and reopens empty
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks on "+ Add" button in Operator Team list screen
    Then "Add New Operator Team" popup should be displayed
    And Team Name field should be empty
    And no team member should be listed
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    And User should return to Operator Team list screen
