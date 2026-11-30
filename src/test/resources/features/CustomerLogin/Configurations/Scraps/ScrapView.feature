# Notes for this feature (app facts, defects, history): docs/feature-notes/ScrapView.md
@regression @view
Feature: View Scrap Item via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Scraps" feature
    And User has a Scrap with every field filled


  # ---------- UI validation ----------

  @positive @p1 @sanity
  Scenario: Search and open the View popup and verify every control
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being viewed
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks on the Scrap record
    Then the "View Scrap Item" popup should be displayed
    And Scrap ID should be visible in View popup
    And Scrap ID shown should start with hash SCA
    And Scrap Name field should be visible in View popup
    And Description field should be visible in View popup
    And Scrap Type dropdown should be visible in View popup
    And Matrics dropdown should be visible in View popup
    And UOM dropdown should be visible in View popup
    And Close "X" button should be visible in Scrap popup
    And no Submit button should be present in View Scrap popup
    And no Save button should be present in View Scrap popup
    And no Add Image tile should be present in View Scrap popup
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Read-only ----------

  @regression @devicekeyboard @positive @p1 @sanity
  Scenario: Scrap Name and Description are read-only on the View popup
    When User opens the View popup for the Scrap being viewed
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name field should be a disabled view in View popup
    And Description field should be a disabled view in View popup
    When User taps on Scrap Name field in View popup
    Then the keyboard should not be shown
    When User taps on Description field in View popup
    Then the keyboard should not be shown
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1 @sanity
  Scenario: The dropdowns on the View popup do not open their options
    When User opens the View popup for the Scrap being viewed
    Then the "View Scrap Item" popup should be displayed
    When User clicks on Scrap Type dropdown
    Then dropdown options should not be displayed
    And the "View Scrap Item" popup should remain open
    When User clicks on Matrics dropdown
    Then dropdown options should not be displayed
    And the "View Scrap Item" popup should remain open
    When User clicks on UOM dropdown
    Then dropdown options should not be displayed
    And the "View Scrap Item" popup should remain open
    And Scrap Type dropdown should show the scrap type that was created
    And Matrics dropdown should show the metric that was created
    And UOM dropdown should show the unit of measure that was created
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Data accuracy ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: The displayed values match the Scrap that was created
    When User opens the View popup for the Scrap being viewed
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should be the name that was created
    And Description shown should be the description that was created
    And Scrap Type dropdown should show the scrap type that was created
    And Matrics dropdown should show the metric that was created
    And UOM dropdown should show the unit of measure that was created
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: The popup shows the same record as the row that opened it
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being viewed
    And User waits for search results to load
    Then system should display matching Scrap results
    And the Scrap row should carry a Scrap ID starting with "#SCA"
    And User notes the Scrap row name, type, metric and UOM
    When User clicks on the Scrap record
    Then the "View Scrap Item" popup should be displayed
    And Scrap ID on the popup should match the row
    And Scrap Name shown should match the name on the row
    And Scrap Type dropdown should match the type on the row
    And Matrics dropdown should match the metric on the row
    And UOM dropdown should match the UOM on the row
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: The View popup shows the updated values after an edit
    When User opens the Edit popup for the Scrap being viewed
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Description
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being viewed
    Then the "View Scrap Item" popup should be displayed
    And Description shown should be the description that was entered
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  @regression @positive @p1
  Scenario: A Scrap with no Description shows an empty Description, not a placeholder
    When User creates a Scrap with no Description
    And User opens the View popup for that Scrap
    Then the "View Scrap Item" popup should be displayed
    And Description shown should be empty
    And Description shown should not read "null"
    And Scrap Name shown should be the name that was created
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: A Scrap at the field limits shows both values whole
    When User creates a Scrap with a 50 character name and a 250 character Description
    And User opens the View popup for that Scrap
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should hold exactly 50 characters
    And Description shown should hold exactly 250 characters
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: A Scrap created with Matrics None shows None and the UOM that was chosen
    When User creates a Scrap with Matrics left as None and UOM "Piece"
    And User opens the View popup for that Scrap
    Then the "View Scrap Item" popup should be displayed
    And Matrics dropdown should show "None"
    And UOM dropdown should show "Piece"
    And Scrap Type dropdown should show the scrap type that was created
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Edge cases ----------

  @regression @edge @p2
  Scenario: Reopening the View popup shows the same values
    When User opens the View popup for the Scrap being viewed
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should be the name that was created
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks on the Scrap record
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should be the name that was created
    And Scrap Type dropdown should show the scrap type that was created
    And Matrics dropdown should show the metric that was created
    And UOM dropdown should show the unit of measure that was created
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Closing the View popup asks nothing and returns to the list
    When User opens the View popup for the Scrap being viewed
    Then the "View Scrap Item" popup should be displayed
    When User clicks Close "X" button in Scrap popup
    Then no Confirmation Alert should be displayed for Scrap
    And the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scraps list should be displayed

  @edge @p2
  Scenario: Rapid taps on a Scrap record open only one View popup
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being viewed
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks on the Scrap record multiple times quickly
    Then only one "View Scrap Item" popup should be displayed
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
