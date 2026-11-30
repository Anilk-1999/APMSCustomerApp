# Notes for this feature (app facts, defects, history): docs/feature-notes/UserCreation.md
@regression @create
Feature: Create User via Configuration Module

  Background:
    When User clicks on profile icon
    When User clicks on "Configurations" section
    When User clicks on "Users" feature


  # ---------- Navigation ----------

  @navigation @p1 @smoke @sanity
  Scenario: Navigate to Users list screen
    When User clicks on profile icon
    Then verify that the "Account Preferences" screen is displayed
    When User clicks on "Configurations" section
    Then verify the "User" section is displayed
    When User clicks on "Users" feature
    Then verify user navigates to "Users" list screen
    Then Users list should be displayed
    And Add "+" button should be visible in Users list


  # ---------- Open the Add New User screen ----------

  @navigation @p1 @sanity
  Scenario: Open Add New User screen and verify all fields
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    And User Name field should be visible
    And Email ID field should be visible
    And Phone No field should be visible
    And Emergency No field should be visible
    And Emp Code field should be visible
    And Blood Group dropdown should be visible
    And DOB field should be visible
    And DOJ field should be visible
    And Address Line I field should be visible
    And Address Line II field should be visible
    And Pin Code field should be visible
    And City field should be visible
    And State field should be visible
    And Country field should be visible
    And Roles dropdown should be visible
    And Submit button should be visible in Add New User screen
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list


  # ---------- Positive ----------

  @regression @positive @p1 @smoke @sanity
  Scenario: Create User with mandatory fields only
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then User should be created successfully
    And newly created User should be visible in Users list screen

  @regression @positive @p1 @sanity @e2e
  Scenario: Create User with all fields
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User enters Emergency No
    And User enters Emp Code
    And User selects Blood Group from dropdown
    And User enters DOB
    And User enters DOJ
    And User enters Address Line I
    And User enters Address Line II
    And User enters Pin Code
    And User enters City
    And User enters State
    And User enters Country
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then User should be created successfully
    And newly created User should be visible in Users list screen

  @regression @negative @p2
  Scenario: Create User with DOB only without DOJ shows validation error
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    And User enters DOB
    When User clicks Submit button in Add New User screen
    Then DOJ validation error should be displayed below DOJ field
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p2
  Scenario: Clicking DOJ field without selecting DOB first shows toast
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User clicks on DOJ field without selecting DOB first
    Then "Please select a Date of Birth first" toast should be displayed
    And DOJ date picker should not open
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: Create User with both DOB and DOJ where DOB is less than DOJ
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    And User enters valid DOB less than DOJ
    And User enters valid DOJ greater than DOB
    When User clicks Submit button in Add New User screen
    Then User should be created successfully
    And User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: Create User with valid Emergency No
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User enters valid 10-digit Emergency No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then User should be created successfully
    And User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: Create User with valid 6-digit Pin Code
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    And User enters valid 6-digit Pin Code
    When User clicks Submit button in Add New User screen
    Then User should be created successfully
    And User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: Create User with leading and trailing spaces in User Name
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters User Name with leading and trailing spaces
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then system should trim spaces and create User successfully
    And User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: Create User without optional fields
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User leaves Emergency No empty
    And User leaves Emp Code empty
    And User leaves DOB empty
    And User leaves DOJ empty
    And User leaves Address Line I empty
    And User leaves Address Line II empty
    And User leaves Pin Code empty
    And User leaves City empty
    And User leaves State empty
    And User leaves Country empty
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then User should be created successfully
    And User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: Create User with all address fields
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    And User enters Address Line I
    And User enters Address Line II
    And User enters valid 6-digit Pin Code
    And User enters City
    And User enters State
    And User enters Country
    When User clicks Submit button in Add New User screen
    Then User should be created successfully
    And User should be navigate into "Users" list


  # ---------- Dropdowns and field interaction ----------

  @regression @positive @p2
  Scenario: Verify Blood Group dropdown options
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User clicks on Blood Group dropdown
    Then Blood Group options list should be displayed
    And Blood Group dropdown should offer exactly 8 options
    And Blood Group dropdown should offer the option "A+"
    And Blood Group dropdown should offer the option "A-"
    And Blood Group dropdown should offer the option "B+"
    And Blood Group dropdown should offer the option "B-"
    And Blood Group dropdown should offer the option "AB+"
    And Blood Group dropdown should offer the option "AB-"
    And Blood Group dropdown should offer the option "O+"
    And Blood Group dropdown should offer the option "O-"
    And User should be able to select one Blood Group value
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: The Roles list shows every role down to the last one and keeps a single choice
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User clicks on Roles dropdown
    Then Roles options list should be displayed
    When User reads every role in the Roles list, scrolling to its end
    And User selects the last role of the Roles list
    Then the Roles field should show only the role selected
    When User clicks on Roles dropdown
    And User selects the first role of the Roles list
    Then the Roles field should show only the role selected
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @appdefect @positive @p2
  Scenario: Leaving the Add New User form with only a Role picked asks to confirm
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User selects Role from dropdown
    And User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: Both phone fields carry the country code
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    And the form should show exactly 2 country code controls
    And every country code control should read "+91"
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list

  @regression @positive @p3
  Scenario: Verify date picker opens for DOB field
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User clicks on DOB field
    Then date picker should be displayed for DOB
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list

  @regression @negative @p3
  Scenario: Verify clicking DOJ field without DOB shows toast instead of date picker
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User clicks on DOJ field without selecting DOB first
    Then "Please select a Date of Birth first" toast should be displayed
    And date picker should not be displayed for DOJ
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list


  # ---------- Negative - mandatory fields ----------

  @regression @negative @p1
  Scenario: Submit Add New User without any data
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User clicks Submit button in Add New User screen
    Then "This field is required" should be displayed
    And "Email is Required" should be displayed
    And "Phone No is required" should be displayed
    And "Blood Group is required" should be displayed
    And "This field is required" should be displayed
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list

  @regression @negative @p1
  Scenario: Create User without User Name
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User leaves User Name empty
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then "This field is required" should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p1
  Scenario: Create User without Email ID
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User leaves Email ID empty
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then "Email is Required" should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p1
  Scenario: Create User without Phone No
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User leaves Phone No empty
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then "Phone No is required" should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p1
  Scenario: Create User without Blood Group
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User does not select Blood Group
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then "Blood Group is required" should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p1
  Scenario: Create User without Role
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User does not select Role
    When User clicks Submit button in Add New User screen
    Then "This field is required" should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list


  # ---------- Negative - Email ----------

  @regression @negative @p1
  Scenario: Create User with invalid Email ID format
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters invalid Email ID format
    And User clicks Submit button in Add New User screen
    Then email format validation error should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p1
  Scenario: Create User with duplicate Email ID
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters existing Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then duplicate Email ID error should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p2
  Scenario: Create User with only spaces in Email ID
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters only spaces in Email ID field
    And User enters valid User Name
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then "Email is Required" should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list


  # ---------- Negative - Phone No ----------

  @regression @negative @p1
  Scenario: Create User with duplicate Phone No
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters existing Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then duplicate Phone No error should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p2
  Scenario: Create User with Phone No less than 10 digits
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters Phone No with less than 10 digits
    And User clicks Submit button in Add New User screen
    Then phone number format validation error should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p2
  Scenario: Verify Phone No field enforces maximum 10 digits
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User attempts to enter more than 10 digits in Phone No field
    Then Phone No field should not accept more than 10 digits
    And Phone No field should contain exactly 10 digits
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p2
  Scenario: Create User with non-numeric Phone No
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters non-numeric value in Phone No field
    And User clicks Submit button in Add New User screen
    Then phone number format validation error should be displayed
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list

  @regression @negative @p2
  Scenario: Create User with only spaces in Phone No
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters only spaces in Phone No field
    And User enters valid User Name
    And User enters valid Email ID
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then "Phone No is required" should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list


  # ---------- Negative - Emergency No ----------

  @regression @devicekeyboard @negative @p2
  Scenario: Verify Emergency No field shows numeric keyboard only
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User taps on Emergency No field
    Then Emergency No field should show numeric keyboard only
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list

  @regression @negative @p2
  Scenario: Create User with Emergency No less than 10 digits
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters Emergency No with less than 10 digits
    And User clicks Submit button in Add New User screen
    Then emergency number format validation error should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p2
  Scenario: Verify Emergency No field enforces maximum 10 digits
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User attempts to enter more than 10 digits in Emergency No field
    Then Emergency No field should not accept more than 10 digits
    And Emergency No field should contain exactly 10 digits
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list


  # ---------- Negative - Pin Code ----------

  @regression @negative @p2
  Scenario: Create User with Pin Code less than 6 digits
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters Pin Code with less than 6 digits
    And User clicks Submit button in Add New User screen
    Then pin code format validation error should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @negative @p2
  Scenario: Verify Pin Code field enforces maximum 6 digits
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User attempts to enter more than 6 digits in Pin Code field
    Then Pin Code field should not accept more than 6 digits
    And Pin Code field should contain exactly 6 digits
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

  @regression @devicekeyboard @negative @p2
  Scenario: Verify Pin Code field shows numeric keyboard only
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User taps on Pin Code field
    Then Pin Code field should show numeric keyboard only
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list


  # ---------- Negative - User Name ----------

  @regression @negative @p2
  Scenario: Create User with only spaces in User Name
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters only spaces in User Name field
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button in Add New User screen
    Then "This field is required" should be displayed
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list


  # ---------- Edge cases ----------

  @edge @p2
  Scenario: Close Add New User screen with data shows Confirmation Alert
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then screen should be closed without saving User data
    And User should be navigate into "Users" list

  @edge @p3
  Scenario: Close Add New User screen without any data should not show Confirmation Alert
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list

  @edge @p2
  Scenario: Rapid multiple Submit clicks should prevent duplicate User creation
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters valid User Name
    And User enters valid Email ID
    And User enters valid Phone No
    And User selects Blood Group from dropdown
    And User selects Role from dropdown
    When User clicks Submit button multiple times quickly in Add New User screen
    Then system should prevent duplicate User creation
    Then User should be navigate into "Users" list


  @edge @p3
  Scenario: Verify Add New User form can be scrolled
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    Then user should be able to scroll the Add New User form
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list


  # ---------- UI validation ----------

  @regression @positive @p2
  Scenario: Verify Add New User screen UI elements are aligned properly
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    And all Add New User fields should be aligned properly
    And User Name field should be visible
    And Email ID field should be visible
    And Phone No field should be visible
    And Emergency No field should be visible
    And Emp Code field should be visible
    And Blood Group dropdown should be visible
    And DOB field should be visible
    And DOJ field should be visible
    And Address Line I field should be visible
    And Address Line II field should be visible
    And Pin Code field should be visible
    And City field should be visible
    And State field should be visible
    And Country field should be visible
    And Roles dropdown should be visible
    And Submit button should be visible in Add New User screen
    When User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list

  @regression @positive @p2
  Scenario: Verify Users list screen UI elements
    Then Users list should be displayed
    And each User record should show User ID
    And each User record should show User Name
    And each User record should show Email ID
    And each User record should show Phone No
    And each User record should show Role

  @regression @positive @p2
  Scenario: Users list rows show Status
    Then Users list should be displayed
    And each User record should show Status


  # ---------- List screen - count, sort and filter ----------

  @regression @positive @p2
  Scenario: Users list shows its count badge and both list controls
    Then Users list should be displayed
    And Users count badge should be visible
    And Users list should hold at least one row
    And Sort button should be visible in Users list screen
    And Filter button should be visible in Users list screen

  @regression @positive @p2
  Scenario: The Sort popup offers every sortable field with both directions
    When User clicks on Sort button in Users list screen
    Then Sort popup should be displayed for Users
    And Sort popup should offer the field "Id" for Users
    And Sort popup should offer the field "Name" for Users
    And Sort popup should offer the field "Status" for Users
    And Sort popup should offer the field "EMP Code" for Users
    And every sortable User field should offer Asc and Desc
    And Apply button should be visible in Users Sort popup
    When User clicks close X on the Users list popup
    Then Sort popup should be closed for Users
    And Users list should be displayed

  @regression @positive @p2
  Scenario: Sorting Users by Name ascending reorders the list
    When User notes the Users count
    And User clicks on Sort button in Users list screen
    Then Sort popup should be displayed for Users
    When User selects "Name" with direction "Asc" in the Users Sort popup
    And User clicks Apply button in Users Sort popup
    Then Sort popup should be closed for Users
    And Users list should be displayed
    And User rows should be ordered by name "ascending"
    And Users count should be unchanged

  @regression @positive @p2
  Scenario: Sorting Users by Name descending reorders the list the other way
    When User clicks on Sort button in Users list screen
    Then Sort popup should be displayed for Users
    When User selects "Name" with direction "Desc" in the Users Sort popup
    And User clicks Apply button in Users Sort popup
    Then Sort popup should be closed for Users
    And Users list should be displayed
    And User rows should be ordered by name "descending"

  @regression @positive @p2
  Scenario: The Filter popup offers the Status and Role groups, each Role chip a role of the Add New User form
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User clicks on Roles dropdown
    And User reads every role in the Roles list, scrolling to its end
    And User closes the Roles list without picking a role
    And User clicks back arrow in Add New User screen
    Then User should be navigate into "Users" list
    When User clicks on Filter button in Users list screen
    Then Filter popup should be displayed for Users
    And Filter popup should offer the group "Status" for Users
    And Filter popup should offer the group "Role" for Users
    And Filter popup should offer the chip "Active" for Users
    And every Role chip of the Users Filter should be a role the Roles list offers
    And every User filter chip should start unselected
    And Apply button should be visible in Users Filter popup
    When User clicks close X on the Users list popup
    Then Filter popup should be closed for Users
    And Users list should be displayed


  # ---------- Boundary values (BVA) ----------

  @regression @bva @p2
  Scenario Outline: The <field> field holds <kept> characters when <typed> are typed
    When User clicks on "+ Add" button in Users list screen
    Then "Add New User" screen should be displayed
    When User enters <typed> characters in the "<field>" field
    Then the "<field>" field should hold exactly <kept> characters
    When User clicks back arrow in Add New User screen
    Then "Confirmation Alert" popup should be displayed
    When User clicks on "Yes, Exit" button on the confirmation popup
    Then User should be navigate into "Users" list

    Examples:
      | field           | typed | kept |
      | User Name *     | 49    | 49   |
      | User Name *     | 50    | 50   |
      | User Name *     | 51    | 50   |
      | Email ID *      | 50    | 50   |
      | Email ID *      | 51    | 50   |
      | Emp Code        | 50    | 50   |
      | Emp Code        | 51    | 50   |
      | Address Line I  | 50    | 50   |
      | Address Line I  | 51    | 50   |
      | City            | 51    | 50   |
      | Phone No *      | 9     | 9    |
      | Phone No *      | 10    | 10   |
      | Phone No *      | 11    | 10   |
      | Emergency No    | 10    | 10   |
      | Emergency No    | 11    | 10   |
      | Pin Code        | 5     | 5    |
      | Pin Code        | 6     | 6    |
      | Pin Code        | 7     | 6    |
