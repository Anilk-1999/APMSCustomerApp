# Rejection of a machine (Insights > Machines > a machine > Information > Rejection)

Features: `src/test/resources/features/CustomerLogin/Insights/Machines/Rejection/RejectionSummary.feature`,
`RejectionDetails.feature`, `RejectionAnalysis.feature`
Runner: `mvn test -Dtest=RejectionRunner` (one feature: `-Dcucumber.filter.tags="@rejectiondetails"`)

Same screens and the same steps as Scrap (docs/feature-notes/ScrapCoverage.md); only what differs is listed here.
Nothing is created or changed; the machine's Control Plan is only read (its Rejection Entry event names).

## App facts (qa.76, 2026-11-25)

- Machine view section "Rejection | <count> | Summary of today's rejections", arrow `m2Rejection_summaryArrowBtn`.
- Summary, Details and Analysis show their range in `rejection<Tab>_dateRangeFilter` with the shared
  `dateRangeTile_filterBtn` inside it (Scrap has `scrapSummary_filterBtn`, `scrapDetails_filterBtn`,
  `scrapAnalysis_dateRangeBtn`). Summary and Details open the Sort & Filter sheet `rejectionFilter_*`; Analysis opens
  the range sheet `rangeFilterRejection_*` directly.
- Summary card: "#RJ002 | dimensional | Rejected | 170815781 pcs | over | 227 | entries. | Last update : | 20 Nov 26 20:15".
- Details "Rejection Logs <n>": a log is shown field by field (no card node) - event, operator, team, product, time,
  job sheet, "Date & Time", then per rejection: reason, quantity ("222 pcs"), "Rejection Reason", "Quantity". The event
  line is indented (it has an icon) above the operator line; that is how a log's start is found.
- Filter types: Rejection Reason, Category, Product, Shift - no Operator - and the options show no count
  ("Dimensional", not "Dimensional (12)"); a range without data says "No filter available". So each option is checked
  to list only its own logs / cards, and the options of a type together to list every log / all the entries.
- Analysis "Highlights for Rejection": Reason, Category, Product, Operator, Shift, Event, Phase (Production / Setup;
  below the bottom of a small screen) - valued in rejected PIECES
  ("170815781 pcs | 100.0%"), shares with one decimal. Without rejections in its dates it shows "No results found"
  and no heading at all (Scrap shows its heading and "---"). The list sheet `rejectionHighBottomSheet_item_N`:
  "dimensional | 100.0% of rejected pieces are for this reason. | 170815781 | Count". A tap on a name in the list opens
  the Details.
- Category is not shown on a log: the Category list is compared with the Details filtered by each Category option.
- Download: "Rejection-Detail_<from>_to_<to>_<stamp>.xlsx" - a blank row, "Rejection Detail Report", then Job Sheet
  Id | Product | Operator | Rejection Reason | Category | Qty (Pcs) | Phase | Asked By | Event | Entry Type | Comments |
  Shift | Date Time. "Asked By" is "Event" or "Reminder"; a Reminder entry's Event is "---". The phase shows only in the
  file, so the Phase list is checked against it. Share makes the file again with a new stamp.
- Details sort: Last Updated Date orders the logs both ways.

## Defects and open questions

- @rejectionanalysisevent: the Event list leaves out the "Reminder" entries - 20 Nov "All 242 pcs", while its shares
  are of 243 (Exit From Production 229 shows 94.24%).
- @rejectiondetailssort: Rejection Name and Count leave the logs in no order of the reason or quantity a log shows
  (Count Asc: 6, 6, 0, 0, 1 ... 2, 222) - what these two sort by is to be confirmed by the dev team.
- As Scrap: the Analysis keeps the dates it opened with after a new range is applied (@rejectionanalysisrange,
  @rejectionanalysispresets); a pull to refresh puts the dates back to the default and lists nothing (24 Nov:
  "Last week", 148 logs -> 23 Nov, 0 logs) (@rejectiondetailsrefresh, @rejectionsummaryrefresh).
- (Answered 25 Nov) the dates picked on the Analysis or the Details stay between these two tabs; moving to the Summary
  puts them back - covered by @rejectiondetailstabkeep, @rejectiondetailstabfromanalysis, @rejectiondetailstabsummary.
