@regression @downtime @downtimesummary
Feature: Downtime Summary

  Background:
    Given the machine's statuses may follow each other only in this order:
      | From        | To                                   |
      | Log Off     | Idle                                 |
      | Idle        | Log Off, Setup, Waiting, Maintenance |
      | Setup       | Idle, Waiting                        |
      | Waiting     | Running, Stopped, Idle, Setup        |
      | Running     | Stopped                              |
      | Stopped     | Waiting, Setup                       |
      | Maintenance | Idle                                 |
      | HMI Off     | Log Off                              |
      | Bypass      | Log Off                              |
      | Any status  | Bypass, HMI Off                      |
    And any status may be followed by "Log Off" with the reason "Power Cut", as after an HMI app crash
    And a status may follow itself only after a changeover, marked with its icon on the earlier session
    And the settings of the HMI, its machine and its PLC are loaded
    And the customer app shows the Information of "<machine>"

  # ==================== Navigation ====================

  @summaryscreen @navigation @p1 @sanity
  Scenario: The Downtime Summary opens with today's range, status cards, shift chips, hour chart and icon legend
    When User opens the machine's Downtime Summary in the customer app
    Then the Downtime Summary path should read "Machine", "Info", "Downtime" and "Summary"
    And the Downtime Summary range should run from the start of the machine's first shift today to one minute before it tomorrow
    And the Downtime Summary should show a chip for each shift of the machine
    And the Downtime Summary should show the hour chart
    And the Downtime Summary should have the "Running" and "Stopped" status cards selected
    And the Downtime Summary should list only "Running" and "Stopped" sessions
    When User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should have no status card selected
    And the Downtime Summary should list the sessions of every status
    And the Downtime Summary icon legend should list "Shift Changeover", "Operator Changeover", "Product Changeover", "Production Plan Changeover", "Raw Material Changeover", "Product Approved", "Setup Approved", "Comment", "Auth Image" and "Auth Audio"
    And the Downtime Summary should offer the tabs "Summary", "Analysis" and "Details"

  # ==================== Positive ====================

  @summarytoday @positive @p1 @sanity @e2e
  Scenario: Today's sessions read complete, in order, and add up to every status card
    When User opens the machine's Downtime Summary in the customer app
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    Then the oldest session of the day should start at the start of the Downtime Summary range
    And the Downtime Summary should list the live session at the top
    And every session of the day should start at the minute the session below it ended
    And every two sessions of the day next to each other should follow the allowed order
    And no session of the day should read "Data Lost"
    And each session of the day should last from its start to its end
    And every session card of the day should show its number, start, end, status and duration
    And every Stopped session of the day should show its actual reason
    And every status card should show the total duration of the day's sessions of that status
    And the status cards together should show the total duration of every session of the day
    And each status card's percentage should be its share of the day's total

  @summarystatusfilter @positive @p1
  Scenario: Each status card selected alone lists only its own sessions, adding up to its duration, for today
    When User opens the machine's Downtime Summary in the customer app
    And User picks today in the Downtime Summary's date picker
    Then the Downtime Summary range should run over today's shift day
    When User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    Then the Downtime Summary should have no status card selected
    And each status card selected alone should list only the sessions of its status, adding up to its duration

  @summarysheet @positive @p1
  Scenario: The sheet of a session repeats what its card shows, and Log Off and Idle cards open no sheet, on yesterday or the newest day before it with such sessions
    When User opens the machine's Downtime Summary in the customer app
    And User picks yesterday, or the newest day before it with time in "Setup, Running, Waiting, Stopped, Maintenance or Bypass" and in "Log Off or Idle", in the Downtime Summary's date picker
    And User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    Then the sheet of the newest finished session of each status with a sheet should repeat its card
    And the cards of "Log Off" and "Idle" sessions should open no sheet

  # ==================== Negative ====================

  @summaryfuturedate @negative @p1
  Scenario: A day after today cannot be picked: the date wheel comes back to today
    When User opens the machine's Downtime Summary in the customer app
    And User turns the Downtime Summary's day wheel one day past today and confirms
    Then the day wheel should have stayed on today
    And the Downtime Summary range should start on today's date

  # ==================== Edge ====================

  @summaryzerosecond @edge @p1
  Scenario: A changeover at the very start of Waiting leaves a 0-second session that still counts in the totals
    When User opens the machine's Downtime Summary in the customer app
    And User reads every session of yesterday, or of the newest day before it with "a 0-second session", in the Downtime Summary from the bottom up
    Then every 0-second session of the day should start and end at the same minute and read "0s"
    And every 0-second session of the day should be followed by a session of the same status starting that minute
    And the status cards together should show the total duration of every session of the day

  @summaryrefresh @edge @p2
  Scenario: Going back from yesterday to today refreshes the range, the default cards and the live session
    When User opens the machine's Downtime Summary in the customer app
    And User picks yesterday in the Downtime Summary's date picker
    Then the Downtime Summary range should run over yesterday's shift day
    When User picks today in the Downtime Summary's date picker
    Then the Downtime Summary range should run over today's shift day
    And the Downtime Summary should have the "Running" and "Stopped" status cards selected
    When User unselects the "Running" and "Stopped" status cards in the Downtime Summary
    And User reads every session of the day in the Downtime Summary from the bottom up
    Then the Downtime Summary should list the live session at the top
    And the oldest session of the day should start at the start of the Downtime Summary range

  # ==================== Boundary values ====================

  @summarydurationformat @bva @p2
  Scenario: Durations read in seconds under a minute, minutes and seconds under an hour, hours from an hour on
    When User opens the machine's Downtime Summary in the customer app
    And User reads every session of yesterday, or of the newest day before it with "sessions under a minute, under an hour and of an hour or more, and status cards under and over an hour", in the Downtime Summary from the bottom up
    Then every session of the day shorter than a minute should read its duration in seconds only, like 45s
    And every session of the day from a minute to under an hour should read its duration in minutes and seconds, like 23m 57s
    And every session of the day of an hour or more should read its duration in hours, minutes and seconds, like 6h 6m 49s
    And every status card under an hour should read its duration in minutes and seconds, like 32m 55s
    And every status card of an hour or more should read its duration in hours and minutes, like 6h 9m

  # ==================== Stopped session: comment, voice and photos ====================

  @stopupdates @summarystopcomment @positive @p1
  Scenario: A comment saved through the Summary's Edit marks the card, shows on both sheets and is notified, the stop still Unauthorized
    When User notes their own name from the profile in the customer app
    And User notes the newest notification of the machine in the customer app
    And User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    Then the picked session's sheet should read "Unauthorized"
    And the picked session's sheet should offer "Edit"
    When User taps "Edit" on the picked session's sheet
    Then the stop popup should offer the Authorized Reason only if the sheet offered "+ Authorize Reason"
    And the stop popup should count "0 / 2"
    And the stop popup should count "(0/10 Uploaded)"
    When User types a comment for the picked session
    And User submits the stop popup
    Then the app should confirm "Updated Successfully."
    And the picked session's Summary card should still show the Unauthorized mark and the "Comment" icon
    When User opens the picked session's sheet in the Downtime Summary
    Then the picked session's sheet should read "Unauthorized"
    And the picked session's sheet should show the comment typed, 0 images and 0 voice messages
    When User closes the picked session's sheet
    And User opens the Details tab of the Downtime Summary
    And User picks the picked session's day as a custom range in the Downtime Details filters
    And User picks "Stopped" in the Downtime Details status dropdown
    And User opens the picked session's sheet in the Downtime Details
    Then the picked session's sheet should read "Unauthorized"
    And the picked session's sheet should show the comment typed, 0 images and 0 voice messages
    When User closes the picked session's sheet
    Then the machine's notifications should have a new "Session Updated" saying the "Comment" of the picked session was updated by the user

  @stopupdates @summarystopcommentupdate @positive @p1
  Scenario: A comment changed through the Summary's Edit replaces the saved one on both sheets
    When User notes their own name from the profile in the customer app
    And User notes the newest notification of the machine in the customer app
    And User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    And User types a comment for the picked session
    And User submits the stop popup
    Then the app should confirm "Updated Successfully."
    When User opens the picked session's sheet in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    Then the stop popup should hold the comment typed
    When User replaces the comment of the picked session
    And User submits the stop popup
    Then the app should confirm "Updated Successfully."
    And the picked session's Summary card should still show the Unauthorized mark and the "Comment" icon
    When User opens the picked session's sheet in the Downtime Summary
    Then the picked session's sheet should show the comment typed, 0 images and 0 voice messages
    When User closes the picked session's sheet
    And User opens the Details tab of the Downtime Summary
    And User picks the picked session's day as a custom range in the Downtime Details filters
    And User picks "Stopped" in the Downtime Details status dropdown
    And User opens the picked session's sheet in the Downtime Details
    Then the picked session's sheet should show the comment typed, 0 images and 0 voice messages
    When User closes the picked session's sheet
    Then the machine's notifications should have a new "Session Updated" saying the "Comment" of the picked session was updated by the user

  @stopupdates @summarystopvoice @positive @p1
  Scenario: A voice message saved through the Summary's Edit marks the card with Auth Audio and is listed on both sheets
    When User notes their own name from the profile in the customer app
    And User notes the newest notification of the machine in the customer app
    And User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    And User records a voice message of 3 seconds
    Then the stop popup should count "1 / 2"
    When User submits the stop popup
    Then the app should confirm "Updated Successfully."
    And the picked session's Summary card should still show the Unauthorized mark and the "Auth Audio" icon
    When User opens the picked session's sheet in the Downtime Summary
    Then the picked session's sheet should show no comment, 0 images and 1 voice message
    When User closes the picked session's sheet
    And User opens the Details tab of the Downtime Summary
    And User picks the picked session's day as a custom range in the Downtime Details filters
    And User picks "Stopped" in the Downtime Details status dropdown
    And User opens the picked session's sheet in the Downtime Details
    Then the picked session's sheet should show no comment, 0 images and 1 voice message
    When User closes the picked session's sheet
    Then the machine's notifications should have a new "Session Updated" saying the "Audio" of the picked session was updated by the user

  @stopupdates @summarystopphoto @positive @p1
  Scenario: A photo saved through the Summary's Edit marks the card with Auth Image, shows on both sheets and is notified with the stop's reason
    When User notes their own name from the profile in the customer app
    And User notes the newest notification of the machine in the customer app
    And User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    And User takes 1 photo with the camera
    Then the stop popup should count "(1/10 Uploaded)"
    When User submits the stop popup
    Then the app should confirm "Updated Successfully."
    And the picked session's Summary card should still show the Unauthorized mark and the "Auth Image" icon
    When User opens the picked session's sheet in the Downtime Summary
    Then the picked session's sheet should show no comment, 1 image and 0 voice messages
    When User closes the picked session's sheet
    And User opens the Details tab of the Downtime Summary
    And User picks the picked session's day as a custom range in the Downtime Details filters
    And User picks "Stopped" in the Downtime Details status dropdown
    And User opens the picked session's sheet in the Downtime Details
    Then the picked session's sheet should show no comment, 1 image and 0 voice messages
    When User closes the picked session's sheet
    Then the machine's notifications should have a new "Session Updated" saying the "Image" of the picked session was updated by the user
    And the machine's notifications should have a new "Stop Reason Image Updated" for the picked session's reason, by the user

  @stopupdates @summarystopcombined @positive @p1
  Scenario: A comment, a photo and a voice message saved together show all three icons and all three on both sheets
    When User notes their own name from the profile in the customer app
    And User notes the newest notification of the machine in the customer app
    And User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    And User types a comment for the picked session
    And User takes 1 photo with the camera
    And User records a voice message of 3 seconds
    Then the stop popup should count "(1/10 Uploaded)"
    And the stop popup should count "1 / 2"
    When User submits the stop popup
    Then the app should confirm "Updated Successfully."
    And the picked session's Summary card should still show the Unauthorized mark and the "Comment", "Auth Image" and "Auth Audio" icons
    When User opens the picked session's sheet in the Downtime Summary
    Then the picked session's sheet should show the comment typed, 1 image and 1 voice message
    When User closes the picked session's sheet
    And User opens the Details tab of the Downtime Summary
    And User picks the picked session's day as a custom range in the Downtime Details filters
    And User picks "Stopped" in the Downtime Details status dropdown
    And User opens the picked session's sheet in the Downtime Details
    Then the picked session's sheet should show the comment typed, 1 image and 1 voice message
    When User closes the picked session's sheet
    Then the machine's notifications should have a new "Session Updated" saying the "Comment, Audio, and Image" of the picked session was updated by the user

  @stopupdates @summarystopexit @negative @p1
  Scenario: Closing the Summary's Edit with unsaved changes asks first, and "Yes, Exit" saves and notifies nothing
    When User notes the newest notification of the machine in the customer app
    And User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    And User closes the stop popup
    Then the stop popup should close without asking
    When User taps "Edit" on the picked session's sheet
    And User types a comment for the picked session
    And User takes 1 photo with the camera
    And User closes the stop popup
    Then the app should ask "Confirmation Alert" and "Are you sure you want to exit ? Any unsaved changes will be lost."
    When User closes the Confirmation Alert with its X
    Then the stop popup should hold the comment typed
    And the stop popup should count "(1/10 Uploaded)"
    When User closes the stop popup
    And User confirms "Yes, Exit" on the Confirmation Alert
    And User closes the picked session's sheet
    Then the picked session's Summary card should still show only the Unauthorized mark, nothing added
    And the machine's notifications should have no new "Session Updated" for the picked session
    And the machine's notifications should have no new "Stop Reason Image Updated" for the picked session

  @stopupdates @appdefect @summarystopemptysubmit @negative @p2
  Scenario: Submitting the Summary's Edit with nothing added saves and notifies nothing
    When User notes the newest notification of the machine in the customer app
    And User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    And User submits the stop popup
    Then the picked session's Summary card should still show only the Unauthorized mark, nothing added
    And the machine's notifications should have no new "Session Updated" for the picked session

  @stopupdates @summarystopcommentlimit @bva @p2
  Scenario: A stop's comment takes at most 250 characters
    When User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    And User types 251 characters in the comment
    Then the comment should hold only the first 250 characters typed
    When User closes the stop popup
    And User confirms "Yes, Exit" on the Confirmation Alert

  @stopupdates @summarystopvoicelimit @bva @p2
  Scenario: A stop takes at most 2 voice messages, and deleting one offers recording again
    When User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    And User records a voice message of 2 seconds
    And User records a voice message of 2 seconds
    Then the stop popup should count "2 / 2"
    And the stop popup should say "Maximum recordings reached" and offer no recording
    When User deletes the newest voice message
    Then the stop popup should count "1 / 2"
    And the stop popup should offer another recording
    When User closes the stop popup
    And User confirms "Yes, Exit" on the Confirmation Alert

  @stopupdates @summarystopgallery @edge @p1
  Scenario: A camera photo of the last 2 hours is added from the gallery
    Given a photo taken with the device's camera in the last 2 hours is the newest picture in the gallery
    When User opens the machine's Downtime Summary in the customer app
    And User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary
    And User taps "Edit" on the picked session's sheet
    And User chooses the camera photo from the gallery
    Then the stop popup should count "(1/10 Uploaded)"
    When User closes the stop popup
    And User confirms "Yes, Exit" on the Confirmation Alert
