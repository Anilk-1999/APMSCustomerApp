# QA build 1.0.22-qa.40: findings from automation

Build `com.apms.ai.qa` 1.0.22-qa.40 (installed 30 Oct 2026), stage backend `stage-cas.apmsai.com`, unit "Apms Stage Test.",
Android 15 emulator 720x1600. Each item was seen in the automation run and checked by hand on the device.

## 1. The APK has no x86_64 Flutter libraries

`libflutter.so` and `libapp.so` are only in `lib/arm64-v8a`. On an x86_64 emulator the app crashes at launch
(`UnsatisfiedLinkError: libflutter.so is for EM_AARCH64`). Earlier builds (1.0.21) included x86_64.

**Ask:** build the QA APK with `--target-platform android-arm,android-arm64,android-x64` as one APK.

## 2. Holidays: tapping the Holiday Date field does not open the date picker

In Add New Holiday and Edit Holiday, tapping the date field itself does nothing. Only the small calendar icon at its
right end (`addHoliday_dateCalendarBtn`) opens the picker. In 1.0.21 tapping anywhere on the field opened it.

## 3. A quick double tap opens the same popup or sheet twice

A quick double tap on a list row (or on "+") opens two copies of the popup or sheet, one on top of the other. Closing
it once leaves the second copy open. Seen on:

- a Holiday row (View Holiday), in two runs out of two
- a Reason Group row (View Reason Group), in one run out of two
- "+" in a Scrap's Product Subscription (Select Products sheet), once

The same double tap opens only one copy in Activities, Reasons and Users. It shows most on a slow device.

## 4. Reasons: a deleted Reason's name and #ID are reused at once

After Review Deletion the banner reads "Deletion queued for processing", and the Reason leaves the list straight away.
Its name is back in the Reason Name dropdown straight away too. Saving a new Reason under that name gives it the
deleted Reason's #ID: two Reasons created one after the other as "Area Cleanup" were both #ALA0220. A third save of
the name was gone by the time it was searched. Once, right after such a save, the app logged out.

## 5. Popup bounds are reported late

In Operator → Machine Subscription, after a machine is added the popup grows. For a moment the accessibility tree still
reports the title bar and Submit at their old positions, about 167 px off from where they are drawn. A tap at the
reported position misses. (In 1.0.21 the reported bounds stayed wrong; in 1.0.22 they catch up after a few seconds.)

## Fixed in this build

- Creating a Reason now shows "Success / Record created successfully" (no message in 1.0.21).
