# Scrap of a machine (Insights > Machines > a machine > Information > Scrap)

Features: `src/test/resources/features/CustomerLogin/Insights/Machines/Scrap/ScrapSummary.feature`, `ScrapDetails.feature`,
`ScrapAnalysis.feature`
Runner: `mvn test -Dtest=ScrapRunner` (one feature: `-Dcucumber.filter.tags="@scrapdetails"`)

Nothing is created or changed. The machine is the HMI's machine from the run settings. The machine's Control Plan is
only read (its Scrap Entry event names) and left without saving.

## Test data

- Days with scrap are found, never fixed: "the latest past day that has scrap" goes back one day at a time from
  yesterday (a day already over, so an HMI entry made during the run cannot change the numbers compared); "the nearest
  Date Range option that has scrap" tries Today, then the wider options.
- A day with no scrap is the same day one year ago.
- Lists the app can change (filter options, sort options, Date Range options, Control Plan events) are read from the
  screen, never written in the features.
- The live records of the machine view need scrap entered today: on a day without any, that scenario is skipped with
  the reason (the section count reading 0 is still checked against the Summary).

## App facts (qa.76, 2026-11-25)

- Machine view section "Scrap | <count> | Summary of today's scrap", up to 5 of today's records, arrow
  `m2Scrap_summaryArrowBtn` opens the Scrap screen (tabs Summary, Analysis, Details; path "Machine > Info > Scrap > ...").
  The floating "Talk & Go" mic sits by the arrow low on the screen: the section is scrolled up before the tap.
- Summary card: "#9 | Rejected Scrap | Scrap of 3927085512.0 Kg is generated over 23 scrap events | Last update". A tap
  on a card opens nothing. Its events are the logs of that scrap, its quantity their sum.
- Details log: event, operator, product, job sheet, date and time, and one or more scrap rows (name, quantity with
  unit); a "Setup to Production" log has its setup type ("Setup") on a line of its own. "Scrap Logs <n>" counts logs.
- The range box and the "Scrap Logs" header stay pinned while the list scrolls; the path row (with Download and Share)
  scrolls away. A pull down at the very top refreshes the screen.
- Download / Share show only when the Details list logs; "Success / File saved successfully."; the file is
  "Scrap-Detail_<from>_to_<to>_<stamp>.xlsx": a blank row, "Scrap Detail Report", then the columns Job Sheet Id |
  Product | Operator | Scrap Name | Scrap Qty | Uom | Mc Status | Entry Type | Reason | Scrap Event | Stop Reason |
  Date Time, one row per scrap row of the app.
- Filter types: Scrap Name, Product, Shift, Operator, each option "Name (count)"; a range without data says
  "No Filter Available". The options render a moment after the type is tapped.
- Clear All clears the filter and also puts the dates back to the ones the screen opened with.
- Summary sort: Last Updated Date and Count order the cards; Scrap Name sorts with its case (capitals first:
  "Damage Scrap, Process Scrap, Rejected Scrap, process length, reject grams"), as Shifts do.
- Date Range options: Today, Yesterday, This week, Last week, This month, Last month, This year, Custom. The shift day
  runs 08:00 to 07:59 next morning.
- Analysis: "Highlights for Scrap" with Operator, Product, Shift, Event, Reason ("---" for a range without scrap). It
  counts scrap entries - each scrap row of a log (this month: Operator "Anil kumar m 672" where the Details filtered to
  him list 390 logs; on 20 Nov entries and logs were both 15). "Reason" is a reason given with an entry, not the
  scrap name: the Details do not show it, the downloaded file does ("Reason" column; "---" for none - on 20 Nov no
  entry had one, the list was empty and its card "---"), so the Reason list is checked against the file. A tap on a
  highlight opens the "Highlights" sheet: "All | <item> | <total> | Count", then per name its count and share
  ("97.37% of scrap is attributed by this operator."). A tap outside closes it; a tap on a name opens the Details of
  that name, on the Analysis' dates, its filter set to it ("Operator | 1 selected").
- Tabs (user, 25 Nov): the dates picked on the Analysis or the Details stay between these two tabs; moving to the
  Summary puts them back to the ones the screens open with.
- Scrap events are the Control Plan's Scrap Entry events (Actual Reason, Exit From Production, Exit From Setup, Manual
  Button, Operator Change, Product Change, Setup to Production, Production to Setup, Tentative Reason) plus "Reminder"
  for an entry the check's Default Reminder asked for (a valid event - user, 25 Nov).
- Test data: a scrap named "0" with no unit ("Scrap of 0.0 is generated over 1 scrap event", 16 Nov).
  A Summary range that holds it fails "every card shows ... quantity with unit" - the data is to be fixed.

## Defects and open questions

- @scrapdetailssort: the Details sort does nothing - every option, Asc and Desc, leaves the logs newest first (25 Nov).
- @scrapanalysisevent: the Event list leaves out the "Reminder" entries - 20 Nov "All 14", while its shares are of 15
  (Tentative Reason 4 shows 26.67%).
- @scrapanalysisrange, @scrapanalysispresets: the Analysis keeps showing the dates it opened with after a new Date
  Range is applied (its numbers do change). On 24 Nov it showed the Details' dates (16-23 Nov) with this month's numbers.
- @scrapdetailsrefresh, @scrapsummaryrefresh: a pull to refresh puts the dates back to the default and lists nothing
  (24 Nov, seen on Rejection: "Last week", 148 logs -> 23 Nov, 0 logs).
- The downloaded file writes "---" as the Scrap Event of a Reminder entry, where the app shows "Reminder" (20 Nov 17:07).
- The dates the screens open with are not the same from day to day: 24 Nov 16:45 they opened on 23 Nov 08:00 to 24 Nov
  07:59 with "Custom" selected, 25 Nov they opened on Today (25 Nov) - waiting for the expected default.
- The machine view does not update its sections while it stays open: 25 Nov a view open since the morning read
  "Scrap 0", opened again it read "Scrap 1" (an entry made at 15:35). The live-record scenarios open it again first -
  is a view that updates by itself expected?
- With a job running on the machine the machine view redraws all the time and a look can catch it half drawn.
- 24 Nov a "Summary against Details" mismatch (Damage Scrap 8 / 104 Kg against 10 / 105 Kg) was the test reading a row
  twice, not the app: with each row once the cards match.
