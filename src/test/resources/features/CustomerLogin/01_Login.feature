@login
Feature: Login Functionality

  # ---------- Onboarding (runs once at app launch) ----------

  @navigation @p1 @smoke @sanity @e2e
  Scenario: Verify onboarding screens and navigate to login
    Given the app is launched
    And Verify the "Digitization" screen is displayed
    When the user clicks on Next
    Then Verify the "World of Machines" screen should be displayed
    When the user clicks on Next again
    Then Verify the "Accelerating Growth" screen should displayed
    When the user clicks on Finish
    Then Verify the "Login to Your Account" screen should be visible
    When the user double taps on the APMS AI footer if needed

  # ---------- Positive ----------

  @positive @p1 @smoke @sanity @e2e
  Scenario: Verify user is able to login successfully
    Given the user is on the login screen
    When the user enters email "anilkumar.m@apms.ai"
    And the user enters password "1234"
    And the user clicks on Login
    Then Verify the user should be logged in successfully
