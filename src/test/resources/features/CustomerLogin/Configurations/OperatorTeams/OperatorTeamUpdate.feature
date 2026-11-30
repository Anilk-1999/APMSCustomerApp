@regression @update
Feature: Update Operator Team via Swipe Action from Operator Team List

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Operator Team" feature
    And User has already created an Operator Team

  # ---------- Navigation - search, swipe and Edit ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Operator Team popup and verify all fields
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "Unit" section is displayed
    When User clicks on "Operator Team" feature
    Then verify user navigates to "Operator Team" list screen
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    And Operator Team ID in the popup should match the Operator Team row
    And Team Name in the popup should match the Operator Team row
    And Team Code in the popup should match the Operator Team row
    And Add Team Members count should match the Operator Team row
    And Operator Team popup button should read "Save"
    And Close "X" button should be visible in Operator Team popup
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Positive - field updates ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Update Team Name only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User updates Team Name with a valid value
    Then Team Name field should contain the entered Team Name
    When User clicks Save button in Operator Team popup
    Then the Operator Team banner should read "Operator team and roster updated"
    And Operator Team should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should keep the ID it had before
    And Operator Team row should show the Team Code it had before
    And Operator Team row should show the operator count it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p2
  Scenario: Update Team Code only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User enters valid Team Code
    Then Team Code field should contain the entered Team Code
    When User clicks Save button in Operator Team popup
    Then Operator Team should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should keep the ID it had before
    And Operator Team row should show the entered Team Code
    And Operator Team row should show the operator count it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p2
  Scenario: Update Description only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User enters valid Description
    Then Description field should contain the entered Description
    When User clicks Save button in Operator Team popup
    Then Operator Team should be updated successfully
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And Description in the popup should equal the entered Description
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p1 @sanity
  Scenario: Add a team member to an existing Operator Team
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User clicks the Add Team Member button
    And User picks an operator not yet in the team for the new team member
    And the new team member's Level should be filled from its operator
    And User clicks Save button in Operator Team popup
    Then Operator Team should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should keep the ID it had before
    And Operator Team row should show one more operator than before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p1 @sanity
  Scenario: Remove a team member from an existing Operator Team
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User makes sure the team has at least 2 members
    And User removes the last team member
    And User clicks Save button in Operator Team popup
    Then Operator Team should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should keep the ID it had before
    And Operator Team row should show the operator count the Edit popup was saved with
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p2
  Scenario: Change the Team lead of an existing Operator Team
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User makes sure the team has at least 2 members
    And User makes a member who is not the Team lead the Team lead
    Then that member should be the Team lead
    When User clicks Save button in Operator Team popup
    Then Operator Team should be updated successfully
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And the Team lead in the popup should be the member made Team lead
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p3
  Scenario: Save Operator Team without making any changes says there is nothing to save
    When User notes the Operator Team count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User clicks Save button in Operator Team popup
    Then the Operator Team banner should read "No changes to save"
    And Operator Team popup should still be displayed
    And the Operator Team banner "No changes to save" should go away
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen

  # ---------- Editing existing team members ----------

  # Build 1.0.25: a member's Level is the operator's own (set on the Operator form) and is locked in the team.
  @regression @negative @p1
  Scenario: An existing team member's Level cannot be changed in Edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User expands team member 1
    Then team member 1 Operator and Level should match its header
    And team member 1 Level should be locked
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p1
  Scenario: Change an existing team member's Operator
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User expands team member 1
    And User picks an operator not yet in the team for team member 1
    Then team member 1 should show the picked operator
    And team member 1 Level should be filled from its operator
    And team member 1 header should show its Level
    When User clicks Save button in Operator Team popup
    Then the Operator Team banner should read "Operator team and roster updated"
    And Operator Team should be updated successfully
    When User clicks on the Operator Team record
    Then "View Operator Team" popup should be displayed
    And the popup should list the picked operator and no longer list the operator it replaced
    When User clicks Close "X" button in Operator Team popup
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Team Code and field limits in Edit ----------

  @regression @negative @p1
  Scenario: Team Code minimum and maximum length are enforced in Edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User types a 1-character Team Code
    Then Team Code field should show "Team code must be at least 2 characters"
    When User clicks Save button in Operator Team popup
    Then Team Code field should show "Team code must be at least 2 characters"
    And Operator Team popup should still be displayed
    When User types a 51-character Team Code
    Then Team Code field should show "Maximum 50 characters allowed."
    When User clicks Save button in Operator Team popup
    Then Team Code field should show "Maximum 50 characters allowed."
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show the Team Code it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: Team Code must stay unique in Edit
    Given another Operator Team exists with a known Team Code
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User enters the Team Code of the other Operator Team
    And User clicks Save button in Operator Team popup
    Then Team Code field should show "This team code already exists."
    And the Operator Team banner should name the duplicated Team Code
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show the Team Code it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @positive @p2
  Scenario: Clearing the Team Code in Edit keeps the existing code
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User clears Team Code
    Then Team Code field should be empty
    When User clicks Save button in Operator Team popup
    Then the Operator Team banner should read "Operator team and roster updated"
    And Operator Team should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show the Team Code it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p2
  Scenario: Team Name and Description limits apply in Edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User types 51 characters into Team Name
    Then Team Name field should hold exactly 50 characters
    When User types 251 characters into Description
    Then Description field should hold exactly 250 characters
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Update Operator Team without Team Name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User clears Team Name
    And User clicks Save button in Operator Team popup
    Then Team Name field should show "This field is required"
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should keep the ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  @regression @negative @p1
  Scenario: Update Operator Team after removing every member
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User removes every team member
    Then no team member should be listed
    When User clicks Save button in Operator Team popup
    Then the Operator Team banner should read "Add at least one team member."
    And Operator Team popup should still be displayed
    When User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should show the operator count it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Close behaviour ----------

  @regression @negative @p2
  Scenario: Closing Edit after a name change discards the new name
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User updates Team Name with a valid value
    And User clicks Close "X" button in Operator Team popup
    Then exit Confirmation Alert should be displayed for Operator Team
    When User clicks "Yes, Exit" on the Operator Team Confirmation Alert
    Then Operator Team popup should be closed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Operator Team Name
    And User waits for search results to load
    Then no Operator Team should be listed
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    And Operator Team row should keep the ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Operator Team list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid multiple Save clicks keep one Operator Team
    When User notes the Operator Team count
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And User verifies Operator Team appears in list
    When User swipes Operator Team record from right to left
    Then Edit option should be visible
    When User clicks Edit on the swiped Operator Team record
    Then "Edit Operator Team" popup should be displayed
    When User updates Team Name with a valid value
    And User clicks Save button multiple times quickly in Operator Team popup
    Then Operator Team should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Operator Team Name
    And User waits for search results to load
    Then system should display matching Operator Teams
    And exactly one Operator Team should be listed with the entered Team Name
    And User verifies Operator Team appears in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Operator Team count should be unchanged
    And User should return to Operator Team list screen
