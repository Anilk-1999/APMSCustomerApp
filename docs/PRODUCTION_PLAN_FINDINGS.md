# Production Plan - findings to confirm (QA build 1.0.22-qa.61, stage, 2026-11-04)

Machine: Quick QA APMS Production Machine. Insights > Machines > machine view (M2) > Production Plan.
These are observations from the automation runs. None is labelled an app defect until it is confirmed.
On the user's word (2026-11-05, "fix the failed scenarios") the scenarios now expect what the app does; each one names
its item here in a comment, so a change in the app (or an answer below) shows up as a failing scenario.

## 1. The New count on the machine view does not change after a plan is saved

Requirement 11: after a successful save the plan "should be displayed under the New card ... visible without requiring
the user to manually refresh the screen."

| Step | What the app showed |
|---|---|
| Open the machine view fresh | New = 4 |
| Add Production Plan, one product, Submit | "Success / Record created successfully", back on the machine view |
| Read the New cell every 10 s for 2 minutes | New = 4 at +0, +10 ... +120 s |
| Tap the New cell (from the same screen) | the list reads "Production Plan 8", the new plan is listed as "New" |
| Earlier runs: cancel plans in the list, go back | the machine view count DID update |

So the machine view refreshes its counts when it is reached back from the plan list, but not when it is reached back
from the Add Production Plan form. Evidence: diagnostics/ProbePlanCountRefresh (run log 21:46-21:51).

Automation: the positive scenarios read the saved plan back from the New list and its View (strict counts there);
"A new plan shows under the New cell without pulling to refresh" checks the New cell itself and reports this.

## 2. Reschedule popup shows the schedule end before the start

Swipe a New plan left > Reschedule opens "Production Plan Reschedule". For #JS26A0064 (start 04 Nov 26 19:06, end
04 Nov 26 20:06) the "Schedule Date" line reads "04 Nov 26 20:06 to 04 Nov 26 19:06". Seen in
target/ids/production-plan/reschedule-popup-0.xml. Belongs to the Reschedule flow (not automated yet).

## 3. A plan saved with a blank Target Quantity shows "0" on its View

The form's note says "Leave the quantity field blank for no target." A plan saved that way shows Target Quantity "0"
on View Production Plan (10*10 Products, 2026-11-04). Question for the user: is "0" the intended way to show "no
target"? The automation currently expects exactly "0".

## 4. A decimal Target Quantity is saved without its decimals

Requirement 6.1: Target Quantity accepts integer and decimal values (up to 5 digits before the point). On the form
"12345.67" is accepted and shown; after Submit, View Production Plan shows Target Quantity "12345" for 10*10 Products
(UOM Nos), 2026-11-04. The same on 2026-11-05: "750.5" for 20*20 Products (Nos) is shown as "750" on the View.
Question for the user: is a "Nos" product meant to drop decimals, or should "12345.67" be kept?
The scenario expects "12345.67" (the requirement) and is left failing until this is answered.

## 5. Leaving the Add Production Plan form never asks for confirmation

With an Instruction typed, or with dates and a product filled, the form's back arrow closes the form straight back to
the machine view - no "Confirmation Alert" (2026-11-04/05). The app has job sheet exit-alert ids (jobAlert_*) in its
code. The written requirement does not mention an exit confirmation; the expectation comes from the team's module flow
standard. Question for the user: should this form ask before discarding what was entered? The navigation scenario
that checks the alert is left failing until this is answered.

## 6. Target Quantity takes a second decimal point

Typing "12.3.4" into a product's Target Quantity leaves "12.3.4" in the field (letters are dropped, a 9th digit is
not). The scenario "A Target Quantity with two decimal points is not saved" checks that Submit refuses it.

## 7. Target Quantity and raw material Quantity take six digits before a decimal point

Requirement 6.1: "When a decimal value is entered, a maximum of five digits should be allowed before the decimal
point." Typing "123456.7" leaves "123456.7" in the field (2026-11-05). The same holds for a raw material's Quantity
(requirement 7.2 has the same rule). Both BVA scenarios expect the sixth digit to be refused and are left failing.

## 8. A plan whose Schedule End equals its Schedule Start is saved

Requirement 3.2: "The user must not be allowed to select an end date and time earlier than or equal to the start date
and time." Start tomorrow 10:00, End tomorrow 10:00, one product, Submit: the plan is saved - #JS26A0100, schedule
06 Nov 26 10:00, Job Duartion "0s" (2026-11-05 00:0x). With the End on an EARLIER day (Start in 2 days 10:00, End
tomorrow 10:00) the plan is saved the same way with the End equal to the Start - #JS26A0101, 07 Nov 26 10:00, "0s".
An End earlier on the same day (11:00 -> 10:00) is not taken: the End stays empty and Submit shows "Date is required".
Both scenarios expect the save to be refused and are left failing.

## 9. (environment) Back from the file picker the app lands on Login on the emulator

Upload PDF > choose any PDF: about 4 s later the app shows "Login to your account" (diagnostics/ProbePdfReturn,
2026-11-05 03:04). Logcat at that moment: "BiometricService/PreAuthInfo: Package: com.apms.ai.qa ... Status: 7" - the
app's App Lock re-authenticates on resume, and the emulator has no screen lock. The four PDF scenarios are tagged
@needsdata until a device PIN is set on the emulator (the suite already passes -DdevicePin) or App Lock is switched off
for the automation account - the user's choice.

## 10. Switching Rejection and Scrap Entry off does not let a product without reasons be planned

Requirements 8.5 / 9.4: rejection reasons (and scraps) are mandatory when Rejection Entry (Scrap Entry) is ENABLED.
For a product with no reasons and no scraps (Product_0782, unsubscribed; a product created from the sheet's "+"),
switching both entries off in the plan's Control Plan and tapping Done still refuses the save: the app opens the
product's Control Plan with "<product> › Rejection Entry: add at least one rejection reason." (2026-11-05 03:18).
The positive scenarios add a reason and a scrap instead; ProductionPlanControlPlan.feature keeps a scenario for the
switched-off case. Seen again at 04:26: both switches read off before Done, and after Submit the reopened Control Plan
still lists both entries under "Entries 2". Plainer still (10:51): "new 14*34" starts with In-Process Quality Check,
Rejection Entry and Scrap Entry all OFF in a new plan (0 reasons, 5 scraps), and Submit is refused with
"new 14*34 › Rejection Entry: add at least one rejection reason." The scenario now records exactly that.

## 11. Done takes an empty Pieces reminder on a plan's Control Plan

10*10 Products, In-Process Quality Check, Pieces: clearing "Remind At (Pcs)" and tapping Done returns to the form with
no message (2026-11-05 04:37). An empty Limit with Stop Machine at Limit on IS refused ("This field is required"), and
a Limit at or below the reminder shows "Above Remind At". The user's rule (2026-11-04) is "a check that is on needs a
reminder - Pieces or Running Time", so "An empty Pieces reminder is refused" expects Done to stay on the Control Plan
and is left failing. Question for the user: does that rule mean the Remind At value is required, or only that Pieces
or Running Time is chosen?

## 12. With "save this plan as template" on, the product cards offer no Raw Materials

With the template switch off a product card shows Target Quantity, Instruction, Raw Materials (count and "+") and
Control Plan (Reminder). With it on, the same card shows Target Quantity, Instruction and Control Plan (Reminder) only:
no Raw Materials label, no addNewPlan_addRawMaterialBtn_<id> (diagnostics/ProbeTwoProductCards,
target/ids/production-plan/every-field-*.xml, 2026-11-05). The old "every field filled" scenario (template plus raw
materials) could never pass; it is now two positives - every field without a template, and a template plan with
targets and instructions - plus the edge case "Switching the template on takes Raw Materials off the product cards".
Question for the user: is a template meant to leave raw materials out (serial numbers and PDFs belong to one plan)?

## 13. A reason added in a plan's Control Plan is saved to the product, not only to the plan

The plan's Control Plan screen says "Note: Changes apply to this production plan only. A new plan starts from the
product's Control Plan in PPP." The Rejection Subscription popup on that screen does not follow it: its rows carry
productToRejectionSubs_removeBtn_<code>, and Submit on the popup changes the product's own rejection reasons at once,
before (and without) saving the plan.

| Time (2026-11-05) | What happened |
|---|---|
| up to 06:2x | a new plan for 10*10 Products starts with 1 reason (#RJRA0002 dimensional), the user's configuration |
| 06:32 | "Adding a second rejection reason in a plan" adds #RJRA0007 and taps Submit on the popup; the scenario then fails before Done - no plan is saved |
| 07:xx and 08:xx | every new plan for 10*10 Products starts with 2 reasons (#RJRA0007 and #RJRA0002) |
| 08:4x | diagnostics/RestoreProductRejectionReasons removes #RJRA0007 the same way (popup, Submit, no plan saved); a fresh plan starts with 1 reason again |

So 10*10 Products is back to the user's configuration. The scenario now carries @reasonchange: a teardown hook removes
the reason it added. Related: after "Create a plan for a product the machine is not subscribed to" saved a plan with
Product_0782 (07:xx), Product_0782 no longer heads the Unsubscribed group (Product_1986 does). Saving a plan with an
unsubscribed product seems to subscribe it; each run of that scenario then uses up one more unsubscribed product.
Questions for the user: is the popup meant to change the product's reasons for every plan? Which products may the
unsubscribed-product scenarios use up (Product_0782 and Product_1986 look like automation data from the Products suite)?

Probe side note: after three drags that started inside a product card's left padding, with the form already at its
end, the two cards had swapped places (target/ids/production-plan/two-products-card-drag-3.xml). The products look
reorderable by dragging; the automation drags only in the screen gutter, outside the cards.

## 14. WITHDRAWN - the Cancelled card does show the cancel time; the test PC's clock was fast

First read (2026-11-05, run pp-full-4): a plan cancelled at 22:45:55 showed "05 Nov 26 22:43" on its Cancelled card,
which looked like its creation time. A second case disproved it (2026-11-06, pp-rerun-4): a plan first listed at 01:46
and cancelled at about 02:13:30 showed 02:11. Both are the cancel time about 2.5 minutes early, and the reason is on
our side: this PC's clock ran 135 s ahead of internet time (checked 2026-11-06 ~02:16), and the emulator follows it.
Not an app finding. The user's call (2026-11-06): the card's plan number is enough, so the scenario no longer checks
the card's time.

## 15. A saved plan's Rejection Entry follows a later change to the product's reasons

The user's rule (2026-11-05): what a plan has when it is created stays; a Product & PPP change after that reaches only
the next new plan. Run pp-full-4 (2026-11-05 ~22:55, "A Product & PPP change after a plan is saved reaches only the
next new plan"): a plan saved with Rejection Entry showing 1 reason; a reason then added to 10*10 Products (through the
Rejection Subscription popup, which writes the product - item 13); the SAVED plan's Control Plan, opened from its View,
then shows 2 reasons. The scenario keeps the user's rule and fails here. Question for the user: are a plan's rejection
reasons (and scraps) meant to be its own copy, like its reminders, or always the product's current list?

**Answered by the user (2026-11-05 night): by design.** "the reason can update if we update on the configuration also it
will get update both rejection and scrap both are same" - a plan's rejection reasons and scraps always follow the
product's configuration, saved plans included; only its reminders are the plan's own. The scenario is now "A change to
the product's rejection reasons reaches saved plans and new plans alike". This also reads on item 13: the popup writing
the product's list matches reasons being product-level.

## 16. The Rejection / Scrap Subscription popup keeps Submit enabled with every row removed

Run pp-full-5 (2026-11-05 23:56-23:57), "Rejection Entry with every reason removed cannot be kept" and the Scrap twin:
after removing every row the popup reads "Add Rejection Reasons 0" / "No results found" and its Submit button is
still the solid blue of an enabled button (screenshot in the run's Allure report). The user's rule: an enabled
Rejection Entry needs at least one reason and Scrap Entry at least one scrap. Submit was NOT tapped: this popup writes
the product's own list (item 13), so an accepted empty Submit would empty 10*10 Products' reasons. Question for the
user: should Submit be disabled with no rows, or should tapping it show an error and keep the popup open?

## 17. At 01:00 the Schedule Start Date took 00:00 the same day (an hour in the past)

Run pp-full-5, "A Schedule Start earlier today than the current time is refused", 2026-11-06 01:00: today picked in
the calendar, the clock set to one hour before the current time (12:00 AM in the clock's text input), OK - the field
then reads "2026-11-06 00:00:00" (screenshot in the run's Allure report). The same scenario refused the past time in
run pp-full-1 (2026-11-05). Possibly only 12 AM slips through the past-time check; to be confirmed with the dev team.

Second observation (rerun pp-rerun-1, 2026-11-06 01:45): the clock set to 00:45 the same day, the form accepted
"2026-11-06 00:45:00" too - so it is not only 12 AM: a Schedule Start an hour in the past is accepted tonight.
A hint for the dev team, not a finding: if the past-time check compared the chosen local (IST, UTC+5:30) time with a
UTC "now", every time in the last 5.5 hours would look like the future.
