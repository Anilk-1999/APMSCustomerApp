# Product Setup Type — defects found in the Machine Subscription flow

Found while automating the flow on 2026-10-08, against the dev build on a 720x1600 Android
device. Each one is reproducible by hand; the diagnostics that captured them are named so the
evidence can be re-taken.

All three affect screen readers and switch access as much as they affect automation: they are
accessibility-semantics problems, not test-tool problems.

---

## 1. The subscription list removes a different machine than the one whose delete icon was tapped

**Severity: high — the screen tells the user something untrue about their data.**

Steps: open a Product Setup Type → Action Menus → Machine Subscription, with three machines
subscribed. Tap the delete icon on one row. Submit.

Captured by `diagnostics/ProbeDeleteWrongRow`:

| | |
|---|---|
| subscribed before | `MCA0082, MCA0081, MCA0073` |
| delete icon tapped | `mcSubsPopup_removeBtn_MCA0081` |
| popup then showed | `MCA0082, MCA0081` — it dropped **MCA0073** |
| after Submit and reopen | `MCA0082, MCA0073` — the save dropped **MCA0081** |

The backend does the right thing: it removes the machine the user asked for. **The list on screen
removes a different row**, so between the tap and the save the user is looking at a list that
does not match what will be saved. A user who tapped delete on MCA0081, saw MCA0073 disappear and
pressed Submit has no way to know what actually happened.

The same defect exists in the Products scrap-subscription popup, so it is likely in the shared
list widget rather than in this screen.

---

## 2. Dialog contents report the wrong position until a touch lands

**Severity: high for accessibility — a screen reader or switch-access user cannot reach these
controls.**

The Machine Subscription popup re-centres when a machine row is added. Its accessibility nodes
keep reporting the layout from before the resize:

| Node | Reported | Actually painted |
|---|---|---|
| `mcSubsPopup_submitBtn` | `[49,736][671,820]` | `[49,966][671,1050]` |

A constant 229 px, and every node inside the popup is off by the same amount. The tree does
**not** correct itself over time — it was still reporting the old box after twenty seconds of
polling — and only refreshes once a touch event reaches the app.

Consequence: anything that targets a control by its reported bounds taps empty space. Assistive
technology draws its focus rectangle in the wrong place and sends its taps there too.

The Machine module's subscription popups and the Products scrap popup show the same 229 px error,
so again it looks like the shared dialog rather than this screen.

---

## 3. A selected machine tile does not report itself as checked

**Severity: medium for accessibility.**

In the Select Machines sheet, each row is an `android.widget.Button` carrying
`prodSetMcList_machineTile_<id>` and the machine's name. Selecting it leaves that node reading
`checked=false`; only the unlabelled `CheckBox` inside it flips to `checked=true`.

So the node that carries the name — the one a screen reader announces — never announces its
selected state. The node that does carry the state has no name.

Captured by `diagnostics/ProbeMachineTileTick`:

```
<Button  id=prodSetMcList_machineTile_2651  desc='. dup prod.'  checked=false
  <CheckBox id=(none)                       desc=(none)         checked=true
```

Suggested fix: put the checked state on the row that carries the label, or give the checkbox a
content description naming its machine.

---

## 4. The Edit form does not show the record id, although the View popup does

**Severity: low — a question for the dev team rather than a bug report.**

With the Edit popup open, the whole accessibility tree holds no node mentioning "STA". Opening
the View popup on the same record shows `#STA0066` at `[53,533][179,568]`. Is that intended? A
user who opens Edit from the list cannot see which record they are editing by its id, only by
its name — and names are not unique in this module.

(QA build 1.0.22: the Edit form now shows the id, e.g. `#STA0016` above the name.)

Captured by `diagnostics/ProbeRecordIdOnForms`. For comparison, the **Edit Product** popup in
the Products module does carry its id as a node of its own (`#PSA0068`), so this looks like an
omission in this screen rather than a deliberate rule.

Related: on the LIST, the id is part of the row's own description — one string reading
`"#STA0066 / @#$%&*PSType_0702 / Active / ..."` — rather than a node of its own, so a screen
reader announces the whole card at once.

---

## 5. A fast double tap on one machine's delete icon removes two machines

**Severity: medium — one quick double tap takes a second machine out of the subscription.**

Steps: open the Machine Subscription popup with several machines subscribed and tap one row's
delete icon three times in quick succession, the way an impatient double tap lands.

Seen on QA build 1.0.22 in three separate runs (2026-10-31 sweep plus two reruns), scenario
"Rapid delete icon clicks remove the machine only once". The three taps went to the same point
150 ms apart (13:44:54.403, .551, .724 in that run's Appium log). The popup lost **two**
machines, not one.

The first tap removes the row; the dialog then re-centres (defect 2) and a different row's
delete icon is under the finger when the next tap arrives. Nothing blocks the icon while the
removal is laid out, so the second tap is taken as a second delete. The Products scrap popup,
which uses the same list, removed only one scrap under the same three-tap burst in the same run.

Expected: taps that land while a removal is still being laid out are ignored, or the list keeps
its rows in place until the removal has finished, so a double tap removes one machine. The
scenario stays in the suite as `@appdefect`.


## Smaller notes

- `prodSetMcList_selectAllBtn` and `prodSetMcList_clearSelectedBtn` sit on wrapper views that
  carry no content description; the label ("Select All" / "Deselect All" / "Clear") is on the
  button inside. The id and the label are on different nodes.
- Select All in a **filtered** sheet reports the whole tenant in the sheet title
  ("372 selected") while only the filtered machines are ticked and only those are subscribed on
  Submit. The count is misleading, though the save is correct.
