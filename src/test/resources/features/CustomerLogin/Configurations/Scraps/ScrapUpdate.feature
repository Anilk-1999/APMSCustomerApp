# Notes for this feature (app facts, defects, history): docs/feature-notes/ScrapUpdate.md
@regression @update
Feature: Update Scrap Item via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Scraps" feature
    And User has a Scrap to update


  # ---------- Navigation - open the Edit form ----------

  @navigation @p1 @sanity
  Scenario: Search, swipe and open the Edit popup and verify every control
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being updated
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes the Scrap row right to left
    Then Edit button should be visible on the Scrap row
    And Delete button should be visible on the Scrap row
    When User clicks Edit button on the Scrap row
    Then the "Edit Scrap Item" popup should be displayed
    And Save button should be visible in Edit Scrap popup
    And Scrap ID should be visible in Edit popup
    And Scrap ID shown should start with hash SCA
    And Scrap Name field should be visible
    And Scrap Name field should hold the name being updated
    And Description field should be visible
    And Scrap Type dropdown should be visible
    And Scrap Type dropdown should show the scrap type that was created
    And Matrics dropdown should be visible
    And Matrics dropdown should show the metric that was created
    And UOM dropdown should be visible
    And UOM dropdown should show the unit of measure that was created
    And Add Image tile should be visible
    And Close "X" button should be visible in Scrap popup
    When User clicks Close "X" button in Scrap popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Positive ----------

  @regression @positive @p1 @sanity @e2e
  Scenario: Update every editable field at once
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Scrap Name
    And User enters a new Description
    And User selects "Damage" from the Scrap Type dropdown
    Then Scrap Name field should hold the name that was entered
    And Description field should hold the description that was entered
    And Scrap Type dropdown should show "Damage"
    When User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    And the "Edit Scrap Item" popup should be closed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being updated
    And User waits for search results to load
    Then system should display matching Scrap results
    And the Scrap row should show the scrap type "Damage"
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1 @sanity
  Scenario: Update only the Scrap Name
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And User notes the Description on the Edit form
    When User enters a new Scrap Name
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should be the name that was entered
    And Description shown should be unchanged
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1 @sanity
  Scenario: Update only the Description
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Description
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Description shown should be the description that was entered
    And Scrap Name shown should be the name being updated
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Update only the Scrap Type
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clicks on Scrap Type dropdown
    Then Scrap Type options should be displayed
    And Scrap Type options should include "Process"
    And Scrap Type options should include "Damage"
    And Scrap Type options should include "Rejected"
    When User selects "Rejected" from the Scrap Type options
    Then dropdown options should be closed
    And Scrap Type dropdown should show "Rejected"
    When User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap Type dropdown should show "Rejected"
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Clear the Description and save
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Description
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And Description field should hold the description that was entered
    When User clears the Description field
    Then Description field should be empty
    When User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Description shown should be empty
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Update the Scrap Name with leading and trailing spaces
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Scrap Name padded with spaces
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being updated
    And User waits for search results to load
    Then system should display matching Scrap results
    And the stored Scrap Name should have no leading or trailing spaces
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
  @regression @positive @p2
  Scenario: Saving with nothing changed leaves the record as it was
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And User notes every value on the Edit form
    When User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And every value shown should match what was noted
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: A Scrap may be renamed to a name that already exists
    When User creates a throwaway Scrap to rename
    And User opens the Edit popup for the throwaway Scrap
    Then the "Edit Scrap Item" popup should be displayed
    When User enters the Scrap Name being updated as the new name
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being updated
    And User waits for search results to load
    Then two Scraps with that name should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
  @regression @positive @p1
  Scenario: Update the same Scrap twice in a row
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Description
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And Description field should hold the description that was entered
    When User enters a new Scrap Name
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should be the name that was entered
    And Description shown should be the description that was entered
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Add a Description to a Scrap that had none
    When User creates a Scrap with no Description
    And User opens the Edit popup for that Scrap
    Then the "Edit Scrap Item" popup should be displayed
    And Description field should be empty
    When User enters a new Description
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for that Scrap
    Then the "View Scrap Item" popup should be displayed
    And Description shown should be the description that was entered
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: Updating a Scrap keeps its product subscriptions
    When User has subscribed 1 product to the Scrap being updated
    And User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Scrap Name
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the Product Subscription popup for the Scrap being updated
    Then Product Subscription popup should be displayed
    And subscribed product count should be 1
    When User clicks Close "X" button in Product Subscription popup
    Then Product Subscription popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Rename a Scrap and then rename it back
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And User notes the Scrap Name on the Edit form
    When User enters a new Scrap Name
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters the Scrap Name that was noted
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should be the name that was noted
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Non-editable fields ----------

  @regression @positive @p1
  Scenario: Matrics cannot be changed once the Scrap exists
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And Matrics dropdown should show the metric that was created
    When User clicks on Matrics dropdown
    Then dropdown options should not be displayed
    And the "Edit Scrap Item" popup should remain open
    And Matrics dropdown should show the metric that was created
    When User clicks Close "X" button in Scrap popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p1
  Scenario: UOM cannot be changed once the Scrap exists
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And UOM dropdown should show the unit of measure that was created
    When User clicks on UOM dropdown
    Then dropdown options should not be displayed
    And the "Edit Scrap Item" popup should remain open
    And UOM dropdown should show the unit of measure that was created
    When User clicks Close "X" button in Scrap popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @devicekeyboard @positive @p2
  Scenario: The Scrap ID cannot be edited
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And Scrap ID should be visible in Edit popup
    And Scrap ID should not be an editable field
    When User taps on the Scrap ID on the Edit form
    Then the keyboard should not be shown
    And Scrap ID shown should start with hash SCA
    When User clicks Close "X" button in Scrap popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: Saving after an update keeps the same Scrap ID
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And User notes the Scrap ID on the Edit form
    When User enters a new Scrap Name
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap ID shown should match the one that was noted
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- Negative ----------

  @regression @negative @p1
  Scenario: Save with the Scrap Name cleared
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clears the Scrap Name field
    Then Scrap Name field should be empty
    When User clicks Save button in Edit Scrap popup
    Then the "Edit Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Edit Scrap Item" popup should be closed
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should be the name being updated
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @negative @p2
  Scenario: Save with a Scrap Name of only spaces
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clears the Scrap Name field
    And User enters only spaces in Scrap Name
    And User clicks Save button in Edit Scrap popup
    Then the "Edit Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @negative @p2
  Scenario: The validation message clears once the name is typed again
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clears the Scrap Name field
    And User clicks Save button in Edit Scrap popup
    Then Scrap Name field should show the error "This field is required"
    When User enters a new Scrap Name
    Then Scrap Name field should show no error
    When User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  @regression @negative @p2
  Scenario: Dismissing the alert after clearing the name leaves the field cleared
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clears the Scrap Name field
    Then Scrap Name field should be empty
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User dismisses the Confirmation Alert
    Then Confirmation Alert should be closed
    And the "Edit Scrap Item" popup should remain open
    And Scrap Name field should be empty
    When User enters a new Scrap Name
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @negative @p2
  Scenario: Saving twice without fixing the name saves nothing
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And User notes the Scrap Name on the Edit form
    When User clears the Scrap Name field
    And User clicks Save button in Edit Scrap popup
    Then the "Edit Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    When User clicks Save button in Edit Scrap popup
    Then the "Edit Scrap Item" popup should remain open
    And Scrap Name field should show the error "This field is required"
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Edit Scrap Item" popup should be closed
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should be the name that was noted
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @negative @p2
  Scenario: The Edit form cannot be saved or closed while the Scrap Type dropdown is open
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clicks on Scrap Type dropdown
    Then Scrap Type options should be displayed
    And Save button should not be reachable while dropdown options are open
    And Close "X" button should not be reachable while dropdown options are open
    When User dismisses the open dropdown options
    Then dropdown options should be closed
    And Save button should be visible in Edit Scrap popup
    When User clicks Close "X" button in Scrap popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario Outline: The Scrap Name field on the Edit form holds <kept> of <typed> characters
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clears the Scrap Name field
    And User enters <typed> characters in Scrap Name
    Then Scrap Name field should hold exactly <kept> characters
    And Scrap Name field should show no error
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

    Examples:
      | typed | kept |
      | 1     | 1    |
      | 49    | 49   |
      | 50    | 50   |
      | 51    | 50   |
      | 80    | 50   |

  @regression @bva @p2
  Scenario Outline: The Description field on the Edit form holds <kept> of <typed> characters
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clears the Description field
    And User enters <typed> characters in Description
    Then Description field should hold exactly <kept> characters
    And Description field should show no error
    When User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

    Examples:
      | typed | kept |
      | 1     | 1    |
      | 249   | 249  |
      | 250   | 250  |
      | 251   | 250  |
      | 300   | 250  |

  @regression @bva @p1
  Scenario Outline: A Scrap Name of <length> characters saves from the Edit form
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clears the Scrap Name field
    And User enters <length> characters in Scrap Name
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should hold exactly <length> characters
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

    Examples:
      | length |
      | 49     |
      | 50     |


  # ---------- Edge cases ----------

  @regression @edge @p1
  Scenario: Closing the Edit form after a change asks before discarding it
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Scrap Name
    And User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    And confirmation message should read "Are you sure you want to exit? Any unsaved changes will be lost."
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Edit Scrap Item" popup should be closed
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap Name shown should be the name being updated
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Dismissing the Confirmation Alert keeps the Edit form and its changes
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Description
    And User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User dismisses the Confirmation Alert
    Then Confirmation Alert should be closed
    And the "Edit Scrap Item" popup should remain open
    And Description field should hold the description that was entered
    When User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Closing an untouched Edit form asks nothing
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User clicks Close "X" button in Scrap popup
    Then no Confirmation Alert should be displayed for Scrap
    And the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scraps list should be displayed

  @regression @edge @p2
  Scenario: Reopening the Edit form shows the values that were saved
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Scrap Name
    And User enters a new Description
    And User selects "Process" from the Scrap Type dropdown
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And Scrap Name field should hold the name that was entered
    And Description field should hold the description that was entered
    And Scrap Type dropdown should show "Process"
    When User clicks Close "X" button in Scrap popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p2
  Scenario: Rapid Save clicks update the Scrap only once
    When User notes the Scraps count
    And User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Scrap Name
    And User clicks Save button multiple times quickly
    Then Scrap should be updated successfully
    And Scraps count should be unchanged
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being updated
    And User waits for search results to load
    Then only one Scrap with that name should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p3
  Scenario: Swiping the row twice leaves one set of actions
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being updated
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes the Scrap row right to left
    And User swipes the Scrap row right to left
    Then Edit button should be visible on the Scrap row
    And Delete button should be visible on the Scrap row
    And only one Edit button should be visible on the list
    When User clicks Edit button on the Scrap row
    Then the "Edit Scrap Item" popup should be displayed
    When User clicks Close "X" button in Scrap popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @edge @p3
  Scenario: Swiping the row back left to right hides the actions again
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being updated
    And User waits for search results to load
    Then system should display matching Scrap results
    When User swipes the Scrap row right to left
    Then Edit button should be visible on the Scrap row
    When User swipes the Scrap row left to right
    Then Edit button should not be visible on the Scrap row
    And Delete button should not be visible on the Scrap row
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  @regression @edge @p2
  Scenario: An unsaved change is gone when the Edit form is reopened
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And User notes the Scrap Name on the Edit form
    When User enters a new Scrap Name
    And User enters a new Description
    And User clicks Close "X" button in Scrap popup
    Then Confirmation Alert should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then the "Edit Scrap Item" popup should be closed
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And Scrap Name field should hold the name that was noted
    When User clicks Close "X" button in Scrap popup
    Then the "Edit Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @edge @p2
  Scenario: Swiping a second row closes the actions on the first
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being updated
    And User waits for search results to load
    Then system should display matching Scrap results
    When User clicks search close X button
    Then search field should be closed
    And Scraps list should be displayed
    When User swipes the first Scrap row right to left
    Then Edit button should be visible on the Scrap row
    When User swipes the second Scrap row right to left
    Then only one Edit button should be visible on the list
    And the second Scrap row should show its Edit button
    And Scraps list should be displayed

  @regression @edge @p2
  Scenario: A Scrap edited from a search result is the same one on the full list
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    And User notes the Scrap ID on the Edit form
    When User enters a new Scrap Name
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    When User opens the View popup for the Scrap being updated
    Then the "View Scrap Item" popup should be displayed
    And Scrap ID shown should match the one that was noted
    And Scrap Name shown should be the name that was entered
    When User clicks Close "X" button in Scrap popup
    Then the "View Scrap Item" popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state


  # ---------- List screen ----------

  @regression @positive @p1
  Scenario: The list row shows the updated name and type
    When User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Scrap Name
    And User selects "Damage" from the Scrap Type dropdown
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the Scrap Name being updated
    And User waits for search results to load
    Then system should display matching Scrap results
    And the Scrap row should carry the name that was entered
    And the Scrap row should show the scrap type "Damage"
    And the Scrap row should still show the metric that was created
    And the Scrap row should still show the UOM that was created
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state

  @regression @positive @p2
  Scenario: An update does not change how many Scraps there are
    When User notes the Scraps count
    And User opens the Edit popup for the Scrap being updated
    Then the "Edit Scrap Item" popup should be displayed
    When User enters a new Description
    And User clicks Save button in Edit Scrap popup
    Then Scrap should be updated successfully
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And Scraps count should be unchanged
