# HmiDowntime features - what each scenario covers

Folder `Insights/Machines/HmiDowntime`, runner `HmiDowntimeRunner` (tag @downtime): `HmiSessionSequences.feature` drives the
HMI and reads the sessions it made; `DowntimeSummary.feature` needs no HMI - the screen, each status card on its own,
today's totals and yesterday's finished day (24 hours, no missing time, every card adding up its sessions).

Rules from the user (2026-11-19). The Downtime Summary list is read from the bottom (oldest) to the top. The Running
and Stopped status cards are selected when the screen opens; the scenarios unselect them so every status is listed.

| From \ To | Allowed next status |
|---|---|
| Log Off | Idle |
| Idle | Log Off, Setup, Waiting, Maintenance |
| Setup | Idle, Waiting |
| Waiting | Running, Stopped, Idle, Setup |
| Running | Stopped |
| Stopped | Waiting, Setup |
| Maintenance | Idle |
| HMI Off | Log Off |
| Bypass | Log Off (user, 2026-11-21; seen three times on 20 Nov) |
| Any status | Bypass, HMI Off; Log Off with the reason "Power Cut" (HMI app crash) |

- Idle to Waiting with a raw material picked, and a product setup with one picked, give two sessions of that
  status: the first without the raw material (with the Raw Material Changeover icon), the second with it (user, 2026-11-20).
  But Idle > Production > job sheet > product > Continue > raw material > Submit gives ONE Waiting session (user,
  2026-11-21, seen live): @powercut and @powercutlong list one.
- Same status twice in a row only after a changeover; the changeover icon is on the earlier session (the one that ends
  at the change).
- Operator changeover: any status except Log Off. Product and job sheet (production plan) changeover: Waiting and
  Running only. Shift changeover: when the shift ends.
- A sequence that breaks the table, a gap or overlap between sessions, or a "Data Lost" session (the app's own status for missing time) is a defect.
- Every status card's duration = the total of the day's sessions of that status; all cards together = all sessions.

## Status changes

| Change | Scenario (tag) |
|---|---|
| Log Off > Idle | every HMI scenario (team login) |
| Idle > Log Off | every HMI scenario (logout) |
| Idle > Setup | @idlesetup, @operatorchangesetup, @noswitchjob |
| Idle > Waiting | @fullsequence, @operatorchangestopped, @jobsheetchange, @approvalicons, @powercut |
| Idle > Maintenance, Maintenance > Idle | @maintenancesession (not implemented) |
| Setup > Idle | @fullsequence, @idlesetup, @operatorchangesetup, @noswitchjob |
| Setup > Waiting | @fullsequence, @idlesetup, @approvalicons |
| Waiting > Stopped | @fullsequence, @operatorchangestopped, @noswitchjob |
| Waiting > Idle | @idlesetup, @operatorchangestopped, @jobsheetchange, @approvalicons, @noswitchjob |
| Waiting > Setup | @fullsequence, @approvalicons |
| Waiting > Running, Running > Stopped | @runningsession (not implemented) |
| Stopped > Waiting | @fullsequence, @operatorchangestopped, @noswitchjob |
| Stopped > Setup | @fullsequence |
| Any > Bypass | @bypasssession (not implemented) |
| Any > Log Off "Power cut" | @powercut |

## Changeovers and icons

| Changeover / icon | Idle | Setup | Waiting | Running | Stopped | Maintenance |
|---|---|---|---|---|---|---|
| Operator Changeover | @operatorchangeidle | @operatorchangesetup | @fullsequence | @runningsession | @operatorchangestopped | @maintenancesession |
| Product Changeover | not offered (@noswitchjob) | not offered (@noswitchjob) | @fullsequence | @runningsession | not offered (@noswitchjob) | - |
| Production Plan Changeover | not offered | not offered | @jobsheetchange | @runningsession | not offered | - |
| Raw Material Changeover | - | @fullsequence, @idlesetup | @fullsequence, @rawmaterialwaiting | - | - | - |
| Shift Changeover | | | @shiftchange (not implemented) | | | |
| Product Approved / Setup Approved | | Setup Approved (@approvalicons) | Product Approved (@approvalicons) | | | |
| Comment, Auth Image, Auth Audio | | | | | @authorizestop (not implemented) | |
| None at Log Off | @nooperatorchangelogoff | | | | | |

Day-level checks (DowntimeSummary.feature, no HMI): @downtimesummary (screen), @statusfilter (each card alone),
@downtimetotals (today: cards = sessions, order, gaps, Data Lost), @downtimeyesterday (yesterday: 24 hours, no missing
time, order, every card), @zerosecondsession (0 s changeover sessions), @durationformat (duration formats).

## Still open (tagged @notimplemented, the runner leaves them out)

- Running: how to make the machine run and stop on its PLC from a test.
- Bypass: how the machine is put in and taken out of bypass (Bypass is followed by Log Off).
- Maintenance from the HMI's IDLE tile: the screens are not explored yet.
- Raw material changeover from WAITING: the screens are not explored yet.
- Authorize Reason (comment, image, audio) in the customer app: not explored yet.
- Shift end: the scenario must start shortly before the machine's shift ends.
- Network drop: needs the user's go-ahead to switch the HMI's Wi-Fi off for a few minutes.

## Expected session tables

The tables follow what the 2026-11-19 12:05-12:59 run left in the Downtime Summary (the user's screenshots): an Idle to
Production raw material makes a 0-second Waiting session with the Raw Material Changeover icon; a Switch Job marks the
session that ends at the change; a setup's raw material marks the first Setup session. Where a first run shows
otherwise, the user decides whether the app or the table is wrong.

Seen on 2026-11-19: Stopped #441 from 08:00 to 14:06 overlaps every session from 11:57 on (and Stopped > Log Off is not
in the table) - @downtimetotals fails on it until it is explained.
