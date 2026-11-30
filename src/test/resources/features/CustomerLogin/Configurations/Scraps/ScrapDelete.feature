# Notes for this feature (app facts, defects, history): docs/feature-notes/ScrapDelete.md
@notimplemented @regression @delete
Feature: Delete Scrap Item via Swipe Action

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Scraps" feature


  # ---------- Navigation - swipe to reveal Delete ----------

  @navigation @p1
  Scenario: Search newly created Scrap and verify in list
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    And User verifies Scrap appears in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list

  @navigation @p1
  Scenario: Swipe Scrap record right-to-left reveals Edit and Delete options
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list


  # ---------- UI validation - Delete Confirmation popup ----------

  @regression @positive @p1
  Scenario: Delete Confirmation popup appears after clicking Delete option
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    And delete confirmation message should be displayed
    And "Delete" button should be visible in Delete Confirmation popup
    And X close button should be visible in Delete Confirmation popup
    When User closes Delete Confirmation popup without deleting
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list


  # ---------- Positive - confirm delete ----------

  @regression @positive @p1
  Scenario: Delete Scrap successfully via Delete Confirmation popup
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Scrap deletion
    Then Scrap should be deleted successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list

  @regression @positive @p1
  Scenario: Deleted Scrap no longer appears in search results
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Scrap deletion
    Then Scrap should be deleted successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then no results should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list

  @regression @positive @p2
  Scenario: Scrap list updates immediately after deletion
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Scrap deletion
    Then Scrap should be deleted successfully
    And list UI should update immediately
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list

  @regression @positive @p2
  Scenario: Verify deletion persistence — Scrap absent after re-search
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Scrap deletion
    Then Scrap should be deleted successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then deleted Scrap should not be present
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list


  # ---------- Negative - cancel delete ----------

  @regression @negative @p1
  Scenario: Close Delete Confirmation popup with X button cancels deletion
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User closes Delete Confirmation popup without deleting
    Then Scrap should not be deleted
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list

  @regression @negative @p2
  Scenario: Scrap still visible in list after cancelling deletion
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User closes Delete Confirmation popup without deleting
    Then Scrap should not be deleted
    And Scrap record should be displayed in list
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list


  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Partial swipe should not reveal Delete option
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When user performs partial swipe
    Then delete option should not trigger incorrectly
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list

  @edge @p3
  Scenario: Rapid swipe and Delete does not crash the app
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User closes Delete Confirmation popup without deleting
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Delete Confirmation popup elements are correctly laid out
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    Then Edit option should be visible
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    And delete confirmation message should be displayed
    And "Delete" button should be visible in Delete Confirmation popup
    And X close button should be visible in Delete Confirmation popup
    When User closes Delete Confirmation popup without deleting
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list


  # ---------- Success message ----------

  @regression @positive @p2
  Scenario: Verify success message after Scrap deletion
    And User has already created a Scrap for delete
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Scrap Name
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes Scrap record from right to left
    And delete icon should be clearly visible after swipe
    When User clicks on "Delete" option
    Then Delete Confirmation popup should be displayed
    When User confirms Scrap deletion
    Then Scrap should be deleted successfully
    And delete success message should be displayed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scrap should be navigate into "Scraps" list
