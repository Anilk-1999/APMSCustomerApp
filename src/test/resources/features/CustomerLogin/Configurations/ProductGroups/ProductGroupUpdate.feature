@regression @update @productgroup
Feature: Update Product Group via Configuration Module

  Each scenario edits the Product Group this run created and shares, found by searching its name. A scenario whose
  saved values no later scenario can search for (a 50-character name, or the name of another group) edits a group
  of its own instead.

  An update counts as passed only when the app reports "Record updated successfully", the row keeps its ID and shows
  the saved Code, and View Product Group shows the saved Name, Code and Description. A refused or abandoned edit
  counts as passed only when the row and View still show the record as it was saved before.

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Product Groups" feature
    And User has already created a Product Group

  # ---------- Navigation ----------

  @navigation @p1 @sanity
  Scenario: Search and open Edit Product Group popup and verify all fields
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    Then Edit and Delete should be offered on the swiped Product Group row
    When User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    And Product Group ID in the popup should match the Product Group row
    And the Product Group popup should show the saved Name, Code and Description
    And Product Group Name field should show the hint "Product Group Name *"
    And Product Group Code field should show the hint "Product Group Code *"
    And Product Group popup should offer no Status control
    And Product Group popup button should read "Save"
    And Close "X" button should be visible in Product Group popup
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @navigation @p1 @sanity
  Scenario: Closing Edit after a change asks for confirmation and keeps the saved record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User enters a valid Product Group Name
    And User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User dismisses the Product Group Confirmation Alert
    Then the Product Group Confirmation Alert should be closed
    And Product Group popup should still be displayed
    And Product Group Name field should contain the entered value
    When User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User clicks "Yes, Exit" on the Product Group Confirmation Alert
    Then Product Group popup should be closed
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters the discarded Product Group Name
    And User waits for search results to load
    Then no Product Group should be listed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @navigation @p2
  Scenario: Closing Edit after retyping the saved name closes without confirmation
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User retypes the saved Product Group Name
    And User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  # ---------- Positive ----------

  @positive @p1 @sanity @e2e
  Scenario: Update the Product Group Name only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User enters a valid Product Group Name
    Then Product Group Name field should contain the entered value
    When User clicks Save button in Product Group popup
    Then the Product Group banner should read "Record updated successfully"
    And Product Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p1 @sanity
  Scenario: Update the Product Group Code only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User enters a valid Product Group Code
    Then Product Group Code field should contain the entered value
    When User clicks Save button in Product Group popup
    Then the Product Group banner should read "Record updated successfully"
    And Product Group should be updated successfully
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p1
  Scenario: Update the Description only
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User enters a valid Description
    Then Description field should contain the entered value
    When User clicks Save button in Product Group popup
    Then the Product Group banner should read "Record updated successfully"
    And Product Group should be updated successfully
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    And Product Group row should show the saved Description
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Clearing the Description saves the group without one
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User clears Description
    Then Description field should be empty
    When User clicks Save button in Product Group popup
    Then the Product Group banner should read "Record updated successfully"
    And Product Group should be updated successfully
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    And Product Group row should show the saved Description
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Save without making any changes keeps the record as it was
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User clicks Save button in Product Group popup
    Then the Product Group banner should read "Record updated successfully"
    And Product Group should be updated successfully
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Rename a Product Group to the name of another group
    Given another Product Group exists with a known name and code
    And User has a Product Group of its own to edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User enters the name of the other Product Group
    And User clicks Save button in Product Group popup
    Then the Product Group banner should read "Record updated successfully"
    And Product Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And exactly 2 Product Groups should be listed with the entered name, each with its own ID
    And the renamed Product Group should keep the ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  @regression @positive @p2
  Scenario: Update with special characters and padding saves them trimmed
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User enters Product Group Name with special characters
    And User enters Product Group Code with leading and trailing spaces
    And User enters Description with leading and trailing spaces
    And User clicks Save button in Product Group popup
    Then the Product Group banner should read "Record updated successfully"
    And Product Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  # ---------- Negative ----------

  @regression @negative @p1
  Scenario Outline: Saving with the <field> cleared is refused and keeps the saved record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User clears <field>
    And User clicks Save button in Product Group popup
    Then <field> field should show "<field> *, This field is required"
    And Product Group popup should still be displayed
    When User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User clicks "Yes, Exit" on the Product Group Confirmation Alert
    Then Product Group popup should be closed
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

    Examples:
      | field              |
      | Product Group Name |
      | Product Group Code |

  @regression @negative @p2
  Scenario: Saving with only spaces in the Name and Code is refused and keeps the saved record
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User enters only spaces in Product Group Name
    And User enters only spaces in Product Group Code
    And User clicks Save button in Product Group popup
    Then Product Group Name field should show "Product Group Name *, This field is required"
    And Product Group Code field should show "Product Group Code *, This field is required"
    And Product Group popup should still be displayed
    When User clicks Close "X" button in Product Group popup
    Then exit Confirmation Alert should be displayed for Product Group
    When User clicks "Yes, Exit" on the Product Group Confirmation Alert
    Then Product Group popup should be closed
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    And Product Group row should show the saved Product Group Code
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  # ---------- Edge cases ----------

  @edge @p3
  Scenario: Rapid Save clicks save the Product Group once
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User enters a valid Product Group Name
    And User clicks Save button multiple times quickly in Product Group popup
    Then Product Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And exactly 1 Product Groups should be listed with the entered name, each with its own ID
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen

  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario: Editing stops Name and Code at 50 characters and Description at 250, and all of them are saved
    Given User has a Product Group of its own to edit
    When User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    When User swipes Product Group record from right to left
    And User clicks Edit on the swiped Product Group record
    Then "Edit Product Group" popup should be displayed
    When User types a 60-character Product Group Name
    Then Product Group Name field should hold exactly 50 characters
    When User types a 60-character Product Group Code
    Then Product Group Code field should hold exactly 50 characters
    When User types a 300-character Description
    Then Description field should hold exactly 250 characters
    When User clicks Save button in Product Group popup
    Then the Product Group banner should read "Record updated successfully"
    And Product Group should be updated successfully
    When User clicks search close X button
    And User clicks on search icon
    And User taps on search input field
    And User clears existing text in search field
    And User enters newly created Product Group Name
    And User waits for search results to load
    Then system should display matching Product Groups
    And User verifies Product Group appears in list
    And Product Group row should keep the ID it had before
    And Product Group row should show the saved Product Group Code
    When User clicks on the Product Group record
    Then "View Product Group" popup should be displayed
    And the Product Group popup should show the saved Name, Code and Description
    When User clicks Close "X" button in Product Group popup
    Then Product Group popup should be closed
    When User clicks search close X button
    Then search field should be closed
    And module list should be in normal state
    And User should return to Product Group list screen
