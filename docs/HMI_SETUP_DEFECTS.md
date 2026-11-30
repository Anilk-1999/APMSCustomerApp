# HMI setup (registration) - defects and findings

HMI operator console v2.0.8.1 (stage), machine "Quick QA APMS Production Machine", found 2026-11-10 while automating
`Insights/Machines/HmiSetup/HmiSetup.feature`. Scenarios tagged `@appdefect` fail until the app is fixed and are
left out of `HmiSetupRunner`; items 1, 2 and 7 were reproduced by those scenarios at 20:45 on 2026-11-10 (screenshots
in the Allure report of that run).

| # | Where | What happens | Expected | Scenario |
|---|---|---|---|---|
| 1 | PLC setup after a first launch | IP address is prefilled **192.168.1.6**; no PLC answers there (Modbus port 502 closed). Connect gives "Could not connect to PLC: Connect timed out". | The machine's PLC address, **192.168.1.5** (user: the value comes from the server, maybe hard-coded) | After a first launch PLC setup offers the machine's PLC address (`@appdefect`) |
| 2 | Verify data > Approvers | "This dataset was not downloaded. Go back to Sync data and sync again." although Sync data reported cp-approvers among "17 of 17 succeeded." | The approvers the sync downloaded, or an empty-state text if the machine has none (user to confirm) | Verify data shows the approvers that Sync data downloaded (`@appdefect`) |
| 3 | PLC setup, IP address and Port | No format or range validation: 300.1.1.1 and 192.168.1 are accepted and Connect is attempted; port 0 and 65536 likewise. The only feedback is the connection error. (An empty IP or Port does disable Connect.) | A validation message before connecting (user to confirm the wording) | Scenario Outlines in NEGATIVE and BVA assert today's messages |
| 4 | PLC setup, invalid IP | The error is technical and misspelt: "Could not connect to PLC: Failed to contruct ModbusTCPMaster instance." | "construct", and a message an engineer can act on | as above |
| 5 | Register mapping, Verify data tabs | The selected word order and health widths are shown only by colour, and the tab counts (Alarms 25, Product 22, Health 10) are not in the screen's accessibility at all. The tests read the screenshot's pixel colour and cannot read the counts. | An accessible "selected" state on the chosen button; the counts as text | 32 and 32F health widths ... put back to 16-bit CDAB |
| 6 | LOGOFF screen right after Go to operator login | The top-left machine chip still reads "Tap To Configure Machine" (no "DRA0001 • unit" line) while TEAM LOGIN, the teams and "PLC & MQTT connected" show; it changes only after another action on the HMI (user confirmed, 2026-11-10). Intermittent: at 18:35 the chip still read "Tap To Configure Machine" 30 s after the operator login; at 20:45 the name was there within ~8 s. | The machine's name and code at once | Go to operator login shows the machine's name in the top bar straight away (`@appdefect`) |
| 7 | Mobile number step | Send OTP is enabled from the 6th digit: disabled for 1-5 digits, enabled for 6-9 (counter "6 / 10" ... "9 / 10"), also after Delete takes a 10-digit number back to 9. A 6- to 9-digit number can be sent. | Send OTP enabled only at "10 / 10" | Send OTP stays disabled until the 10th digit of the mobile number (`@appdefect`) |
