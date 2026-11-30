package StepDefinitions.insights.machines;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.Assert;

import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.DowntimeAuthorizationPage;
import pageObject.insights.machines.MachineNotificationsPage.Card;
import pageObject.insights.machines.DowntimeDetailsPage;
import pageObject.insights.machines.DowntimeDetailsPage.Event;
import pageObject.insights.machines.DowntimeSessions.Session;
import pageObject.insights.machines.DowntimeSummaryPage;
import pageObject.insights.machines.DowntimeSummaryPage.SheetState;
import pageObject.insights.machines.DowntimeSummaryPage.Tile;

/**
 * Authorizing a Stopped session's reason and adding to it (comment, voice, images) from its sheet - the Details'
 * "+ Authorize Reason" and Edit, the Summary's Edit - and what the app shows after: the snackbar, the sheet, the
 * Details card and the Summary card with its icons. The session is picked from the app's own list (the newest
 * unauthorized Stopped session of the range), never named in the feature.
 */
public class DowntimeAuthorizationSteps extends HmiFlowSteps {

    /** The icons a save of a comment, an image or a voice message adds to a Stopped card (the Summary's legend names). */
    private static final List<String> ADDED_ICONS = List.of("Comment", "Auth Image", "Auth Audio");
    private static final DateTimeFormatter CARD_DATE = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);

    /** Finished days the run found without any stop (shift days before today). */
    private static final java.util.Set<LocalDate> PAST_DAYS_WITHOUT_STOPS = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private final DowntimeSessionSteps sessions;

    public DowntimeAuthorizationSteps(DowntimeSessionSteps sessions) {
        this.sessions = sessions;
    }

    private Event picked;
    /** The picked stop's actual reason ("No Raw Material"): an image upload's notification names it. */
    private String pickedActualReason = "";
    private String pickedReason = "";
    private String typedComment = "";
    private String snackbar = "";

    private DowntimeDetailsPage details() {
        return new DowntimeDetailsPage(AppHooks.getDriver());
    }

    private DowntimeSummaryPage summary() {
        return new DowntimeSummaryPage(AppHooks.getDriver());
    }

    private DowntimeAuthorizationPage popup() {
        return new DowntimeAuthorizationPage(AppHooks.getDriver());
    }

    // ═══════════════════════════════════════════════════════
    //  THE SESSION
    // ═══════════════════════════════════════════════════════

    /**
     * The newest Unauthorized stop of the list whose sheet offers the button, its sheet left open. Whether an
     * Unauthorized stop offers "+ Authorize Reason" goes with its reason (2026-11-22: every "Band feed" stop did; "No Raw
     * Material", "No Scrap Entry", "RLA Material Break Down" and "In Progress Quality Check" stops offered only Edit), so
     * a stop whose actual reason was already seen without it is not opened again - this run or a later one (kept in
     * target/downtime-reasons.properties; 2026-11-22: four such sheets opened again in each scenario cost 258 s); the
     * sheet stays the judge - at most 8 sheets are opened.
     */
    @When("User opens the sheet of the newest Unauthorized Stopped session that offers {string}")
    public void userOpensTheSheetOfTheNewestUnauthorizedStopThatOffers(String button) {
        Assert.assertEquals(details().status(), "Stopped", "Downtime Details: the status dropdown before a stop is picked");
        String range = details().range();
        java.util.Set<String> passedOver = new java.util.LinkedHashSet<>();
        java.util.Set<String> reasonsWithout = reasonsWithout(button);
        if (!reasonsWithout.isEmpty()) System.out.println("[App] passed over without a look, their reasons offer no \"" + button + "\": " + reasonsWithout);
        for (int i = 0; i < 8; i++) {
            Event e = details().findEvent(ev -> ev.lines().contains("Unauthorized") && !passedOver.contains(ev.id())
                    && !reasonsWithout.contains(actualReason(ev)));
            Assert.assertNotNull(e, "Downtime Details " + range + ": no Unauthorized Stopped session offers \"" + button
                    + "\" (passed over, as their sheets offer only Edit: " + passedOver + ")");
            details().openEventSheet(e.id());
            SheetState s = summary().sheetState();
            if (offers(s, button)) {
                picked = e;
                pickedActualReason = actualReason(e);
                HmiRunData.put("picked session", e.id());
                System.out.println("[App] the stop to work on: " + e.label() + " " + e.lines() + (passedOver.isEmpty() ? "" : ", passed over " + passedOver));
                return;
            }
            System.out.println("[App] #" + e.id() + " (" + actualReason(e) + ") is Unauthorized but its sheet offers no \"" + button + "\": " + s.texts());
            passedOver.add(e.id());
            rememberReasonWithout(button, actualReason(e));
            summary().closeDetails();
        }
        Assert.fail("Downtime Details " + range + ": the 8 newest Unauthorized stops " + passedOver + " offer no \"" + button + "\" on their sheets");
    }

    /** Actual reasons whose stops' sheets offer no such button, from this run and the earlier ones. */
    private static final java.nio.file.Path KNOWN_REASONS = java.nio.file.Paths.get("target", "downtime-reasons.properties");
    private static final java.util.Map<String, java.util.Set<String>> REASONS_WITHOUT = new java.util.concurrent.ConcurrentHashMap<>();

    private static synchronized java.util.Set<String> reasonsWithout(String button) {
        return REASONS_WITHOUT.computeIfAbsent(button, b -> {
            java.util.Set<String> out = java.util.concurrent.ConcurrentHashMap.newKeySet();
            java.util.Properties p = new java.util.Properties();
            if (java.nio.file.Files.isRegularFile(KNOWN_REASONS)) {
                try (java.io.Reader r = java.nio.file.Files.newBufferedReader(KNOWN_REASONS)) {
                    p.load(r);
                } catch (java.io.IOException e) {
                    System.out.println("[App] " + KNOWN_REASONS + " could not be read (" + e.getMessage() + "): every stop's sheet is looked at");
                }
            }
            String prefix = "no " + b + "|";
            for (String key : p.stringPropertyNames()) if (key.startsWith(prefix)) out.add(key.substring(prefix.length()));
            return out;
        });
    }

    private static synchronized void rememberReasonWithout(String button, String reason) {
        if (reason.isBlank()) return;
        reasonsWithout(button).add(reason);
        java.util.Properties p = new java.util.Properties();
        try {
            if (java.nio.file.Files.isRegularFile(KNOWN_REASONS)) {
                try (java.io.Reader r = java.nio.file.Files.newBufferedReader(KNOWN_REASONS)) {
                    p.load(r);
                }
            }
            p.setProperty("no " + button + "|" + reason, "seen on a stop's sheet");
            java.nio.file.Files.createDirectories(KNOWN_REASONS.getParent());
            try (java.io.Writer w = java.nio.file.Files.newBufferedWriter(KNOWN_REASONS)) {
                p.store(w, "Stop reasons whose sheets offer no such button (DowntimeAuthorizationSteps)");
            }
        } catch (java.io.IOException e) {
            System.out.println("[App] " + KNOWN_REASONS + " could not be written: " + e.getMessage());
        }
    }

    /** "Actual Reason: Band feed" on the card gives "Band feed"; "" when the card names none. */
    private static String actualReason(Event e) {
        for (String l : e.lines()) if (l.startsWith("Actual Reason:")) return l.substring("Actual Reason:".length()).trim();
        return "";
    }

    private static boolean offers(SheetState s, String button) {
        return switch (button) {
            case "Edit" -> s.offersEdit();
            case "+ Authorize Reason" -> s.offersAuthorize();
            default -> throw new IllegalArgumentException("Stop sheet: no button called \"" + button + "\"");
        };
    }

    @When("User opens the picked session's sheet in the Downtime Details")
    public void userOpensThePickedSessionsSheetInTheDowntimeDetails() {
        details().openEventSheet(picked.id());
    }

    /**
     * The Summary's own pick, any stop that will do (user, 2026-11-22: "any Unauthorized Stopped session will do, why
     * search even a minute"): from today back, 30 days at most, each day with only the Stopped card selected, the cards
     * of the list's first two pages looked at, the first Stopped card whose only icon is the red Unauthorized mark
     * taken (nothing added: no Comment, Auth Image or Auth Audio; the counts the scenario checks start from zero). A
     * day whose first pages hold none is not looked at that way again. Only when no day's first pages hold one are whole
     * days read, the last week's; a finished day read whole without one is not opened again either (2026-11-22: two
     * whole days read cost a scenario 311 s). The live stop carries no icons yet, so it is never picked.
     */
    @When("User opens the sheet of an Unauthorized Stopped session with nothing added yet, in the Downtime Summary")
    public void userOpensTheSheetOfACleanUnauthorizedStopInTheSummary() {
        // a card marked "Image Required" (2026-11-22, #394) is passed over: a save without a photo may not be taken there
        java.util.function.Predicate<Session> clean = s -> s.status().equals("Stopped") && s.icons().equals(List.of("Unauthorized"))
                && s.marks().isEmpty();
        LocalDate today = sessions.shiftDay("today");
        List<String> looked = new java.util.ArrayList<>();
        loadKnownDays();
        for (boolean wholeDays : new boolean[] {false, true}) {
            for (int back = 0; back <= (wholeDays ? 7 : 30); back++) {
                LocalDate day = today.minusDays(back);
                if (PAST_DAYS_WITHOUT_STOPS.contains(day) || (!wholeDays && DAYS_WITH_USED_TOPS.contains(day))) continue;
                if (!showStoppedOnly(day)) {
                    // a finished day gains no stop: not opened again (each costs the date wheel and the cards); today is
                    // passed over for the rest of this run only - a stop it gains meanwhile is not needed, any stop will do
                    if (back > 0) rememberDay(day, "no stop", PAST_DAYS_WITHOUT_STOPS);
                    else PAST_DAYS_WITHOUT_STOPS.add(day);
                    looked.add(day.format(CARD_DATE) + ": no stop");
                    continue;
                }
                DowntimeSummaryPage.Found f = wholeDays ? summary().findFromTop(clean) : summary().findNearTop(clean, 2);
                if (f == null) {
                    // a finished day's first cards only get used up: not looked at again (today's can gain new stops)
                    if (!wholeDays) {
                        if (back > 0) rememberDay(day, "first pages used", DAYS_WITH_USED_TOPS);
                        else DAYS_WITH_USED_TOPS.add(day);
                    } else if (back > 0) {
                        rememberDay(day, "no stop with nothing added", PAST_DAYS_WITHOUT_STOPS);
                    }
                    looked.add(day.format(CARD_DATE) + (wholeDays ? ": no stop with nothing added" : ": none with nothing added on its first pages"));
                    continue;
                }
                Session s = f.session();
                picked = new Event(s.id(), "", day.format(CARD_DATE), s.start(), s.end(), s.duration(), List.of());
                pickedActualReason = s.reason();
                HmiRunData.put("picked session", s.id());
                System.out.println("[App] the stop to work on: " + s.label() + " of " + picked.date() + " " + s.icons()
                        + (looked.isEmpty() ? "" : " (" + String.join("; ", looked) + ")"));
                summary().openFound(f);
                return;
            }
        }
        Assert.fail("Test data, not an app defect: no Unauthorized Stopped session with nothing added on the first pages of the last 30 days"
                + " or in the last week's whole days (days already used up are kept in " + KNOWN_DAYS + ") - " + looked);
    }

    /** Days whose list's first pages held no stop with nothing added (the runs themselves use them up). */
    private static final java.util.Set<LocalDate> DAYS_WITH_USED_TOPS = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /**
     * What earlier runs learnt about finished days of this machine (no stop; first pages used up), kept in
     * target/downtime-days.properties as "<machine>|<yyyy-MM-dd>=no stop", so a run does not open those days again
     * (user, 2026-11-22: "already read screen na mathe yake read madbeku"). Neither ever changes back: a finished day
     * gains no stop, and a stop with something added keeps it. A clean target/ starts over.
     */
    private static final java.nio.file.Path KNOWN_DAYS = java.nio.file.Paths.get("target", "downtime-days.properties");
    private static boolean knownDaysLoaded;

    private void loadKnownDays() {
        if (knownDaysLoaded) return;
        knownDaysLoaded = true;
        if (!java.nio.file.Files.isRegularFile(KNOWN_DAYS)) return;
        java.util.Properties p = new java.util.Properties();
        try (java.io.Reader r = java.nio.file.Files.newBufferedReader(KNOWN_DAYS)) {
            p.load(r);
        } catch (java.io.IOException e) {
            System.out.println("[App] " + KNOWN_DAYS + " could not be read (" + e.getMessage() + "): every day is looked at");
            return;
        }
        String prefix = machine() + "|";
        for (String key : p.stringPropertyNames()) {
            if (!key.startsWith(prefix)) continue;
            LocalDate day = LocalDate.parse(key.substring(prefix.length()));
            if ("no stop".equals(p.getProperty(key)) || "no stop with nothing added".equals(p.getProperty(key))) PAST_DAYS_WITHOUT_STOPS.add(day);
            else if ("first pages used".equals(p.getProperty(key))) DAYS_WITH_USED_TOPS.add(day);
        }
    }

    private void rememberDay(LocalDate day, String what, java.util.Set<LocalDate> into) {
        into.add(day);
        java.util.Properties p = new java.util.Properties();
        try {
            if (java.nio.file.Files.isRegularFile(KNOWN_DAYS)) {
                try (java.io.Reader r = java.nio.file.Files.newBufferedReader(KNOWN_DAYS)) {
                    p.load(r);
                }
            }
            p.setProperty(machine() + "|" + day, what);
            java.nio.file.Files.createDirectories(KNOWN_DAYS.getParent());
            try (java.io.Writer w = java.nio.file.Files.newBufferedWriter(KNOWN_DAYS)) {
                p.store(w, "Downtime Summary days already looked at (DowntimeAuthorizationSteps)");
            }
        } catch (java.io.IOException e) {
            System.out.println("[App] " + KNOWN_DAYS + " could not be written: " + e.getMessage());
        }
    }

    /**
     * The card check just before leaves the list on the picked card: it is tapped where it was found, and the sheet's
     * number decides - the list is searched again only when it is another stop's sheet (2026-11-22: a second search
     * down to the card cost 130-150 s).
     */
    @When("User opens the picked session's sheet in the Downtime Summary")
    public void userOpensThePickedSessionsSheetInTheDowntimeSummary() {
        DowntimeSummaryPage.Found last = lastFound;
        lastFound = null;
        if (last != null && last.session().id().equals(picked.id())) {
            summary().openFound(last);
            String id = summary().details().id();
            if (id.equals(picked.id())) return;
            System.out.println("[App] the tap where #" + picked.id() + " was found opened #" + id + ": searching the list again");
            summary().closeDetails();
        }
        summary().openFound(foundCardOfThePickedSession());
    }

    /** Where the last card check left the picked card (the list is not moved after it). */
    private DowntimeSummaryPage.Found lastFound;

    @When("User picks the picked session's day as a custom range in the Downtime Details filters")
    public void userPicksThePickedSessionsDayAsACustomRange() {
        LocalDate day = LocalDate.parse(picked.date(), CARD_DATE);
        details().pickCustomRange(day, day);
    }

    @Then("the picked session's sheet should read {string}")
    public void thePickedSessionsSheetShouldRead(String chip) {
        SheetState s = summary().sheetState();
        Assert.assertEquals(s.id(), picked.id(), "the open sheet's number");
        Assert.assertEquals(s.chip(), chip, "Stop #" + picked.id() + " sheet: the chip beside its number " + s.texts());
    }

    @Then("the picked session's sheet should offer {string}")
    public void thePickedSessionsSheetShouldOffer(String button) {
        SheetState s = summary().sheetState();
        lastSheet = s;
        Assert.assertEquals(s.id(), picked.id(), "the open sheet's number");
        Assert.assertTrue(offers(s, button), "Stop #" + picked.id() + " sheet: no \"" + button + "\" " + s.texts());
    }

    @Then("the picked session's sheet should offer no {string} and no {string}")
    public void thePickedSessionsSheetShouldOfferNo(String a, String b) {
        SheetState s = summary().sheetState();
        for (String button : List.of(a, b)) {
            Assert.assertFalse(offers(s, button), "Stop #" + picked.id() + " sheet (" + s.chip() + "): still offers \"" + button + "\" " + s.texts());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE POPUP
    // ═══════════════════════════════════════════════════════

    @When("User taps {string} on the picked session's sheet")
    public void userTapsOnThePickedSessionsSheet(String button) {
        popup().openFromSheet(button);
    }

    @When("User picks the first authorized reason the popup offers")
    public void userPicksTheFirstAuthorizedReasonThePopupOffers() {
        pickedReason = popup().pickFirstAuthorizedReason();
        System.out.println("[App] authorized reason picked: " + pickedReason);
    }

    @When("User types a comment for the picked session")
    public void userTypesACommentForThePickedSession() {
        typedComment = "Checked by automation, stop " + picked.id() + " " + LocalDate.now();
        String held = popup().typeComment(typedComment);
        Assert.assertEquals(held, typedComment, "Stop popup: the comment field after typing");
    }

    /** A different text in place of the saved one: the field emptied first, so the old text cannot linger. */
    @When("User replaces the comment of the picked session")
    public void userReplacesTheCommentOfThePickedSession() {
        typedComment = "Updated by automation, stop " + picked.id() + " " + java.time.LocalDateTime.now().withNano(0);
        String held = popup().typeComment(typedComment);
        Assert.assertEquals(held, typedComment, "Stop popup: the comment field after replacing the comment");
    }

    /** The field's own text: its "Add Comment (n/250)" label is drawn, not in the tree, once the field holds text. */
    @Then("the stop popup should hold the comment typed")
    public void theStopPopupShouldHoldTheCommentTyped() {
        Assert.assertEquals(popup().comment(), typedComment, "Stop #" + picked.id() + " popup: the comment it holds");
    }

    /** A text of exactly that many characters, numbered so a cut can be seen: "Limit test 0001 ...". */
    @When("User types {int} characters in the comment")
    public void userTypesCharactersInTheComment(int count) {
        StringBuilder text = new StringBuilder("Limit test #" + picked.id() + " ");
        for (int i = 0; text.length() < count; i++) text.append((char) ('a' + i % 26));
        typedComment = text.substring(0, count);
        popup().typeComment(typedComment);
    }

    @Then("the comment should hold only the first {int} characters typed")
    public void theCommentShouldHoldOnlyTheFirstCharactersTyped(int limit) {
        String held = popup().comment();
        Assert.assertEquals(held.length(), limit, "Stop #" + picked.id() + " popup: " + typedComment.length() + " characters typed, the field holds " + held.length());
        Assert.assertEquals(held, typedComment.substring(0, limit), "Stop #" + picked.id() + " popup: the comment kept is not the first " + limit + " characters typed");
    }

    // ═══════════════════════════════════════════════════════
    //  GALLERY PICTURES (the app takes only camera photos of the last 3 hours, user 2026-11-22)
    // ═══════════════════════════════════════════════════════

    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final Pattern IMG = Pattern.compile("IMG_(\\d{8}_\\d{6})\\.jpg");
    private java.time.LocalDateTime cameraPhotoAt;

    /**
     * The gallery's newest picture is a photo from the device's own camera app of the last 2 hours (the app takes camera
     * photos of the last 3): the one an earlier run took when it is still that recent and nothing newer was put on the
     * device since, else one taken now. Its time is read from its file name (IMG_20261122_192143.jpg) against the
     * device's clock. Taking one leaves the customer app (2026-11-22: it came back on its login screen, 51 s with the
     * login), so a recent one is used again.
     */
    @Given("a photo taken with the device's camera in the last 2 hours is the newest picture in the gallery")
    public void aCameraPhotoIsInTheGallery() {
        String recent = recentCameraPhoto();
        if (recent != null) {
            cameraPhotoAt = takenAt(recent.substring(recent.lastIndexOf('/') + 1));
            System.out.println("[Device] gallery: camera photo " + recent + " (taken earlier, still the newest picture)");
            return;
        }
        java.util.Set<String> photos = new java.util.HashSet<>(List.of(adb("shell", "ls", "/sdcard/Pictures", "/sdcard/DCIM/Camera").split("\\s+")));
        adb("shell", "am", "start", "-a", "android.media.action.STILL_IMAGE_CAMERA");
        String photo = null;
        // a shutter tapped while the camera still starts takes nothing: tapped again until a photo is saved
        for (int tap = 0; tap < 3 && photo == null; tap++) {
            popup().tapCameraShutter();
            try {
                photo = waitForNewFile("/sdcard/Pictures /sdcard/DCIM/Camera", IMG, photos, "a camera photo");
            } catch (AssertionError none) {
                photo = null;
            }
        }
        adb("shell", "am", "force-stop", "com.android.camera2");
        Assert.assertNotNull(photo, "The device's camera app saved no photo after 3 shutter taps");
        cameraPhotoAt = takenAt(photo);
        waitForTheCustomerAppInFront();
        // the customer app can come back on its login screen after the camera app (2026-11-22): logged in again, then
        // the machine view the scenario started from
        AppHooks.reLoginIfNeeded();
        openMachineView(machine());
        System.out.println("[Device] gallery: camera photo " + photo);
    }

    /** The photo just taken is the newest picture on the device: the first tile of the photo picker. */
    @When("User chooses the camera photo from the gallery")
    public void userChoosesTheCameraPhotoFromTheGallery() {
        Assert.assertNotNull(cameraPhotoAt, "No camera photo was taken in this scenario");
        popup().addImages(1, 1);
    }


    private static java.time.LocalDateTime takenAt(String file) {
        Matcher m = IMG.matcher(file);
        if (!m.matches()) throw new IllegalArgumentException("Not a camera photo's name: " + file);
        return java.time.LocalDateTime.parse(m.group(1), FILE_TIME);
    }

    /**
     * The newest camera photo (IMG_*.jpg in Pictures or DCIM/Camera) when it was taken in the last 2 hours by the
     * device's clock and no picture was put on the device after it (the photo picker shows the newest first); else null.
     */
    private String recentCameraPhoto() {
        String newest = null;
        java.time.LocalDateTime at = null;
        for (String dir : List.of("/sdcard/Pictures", "/sdcard/DCIM/Camera")) {
            for (String f : adb("shell", "ls " + dir + " 2>/dev/null").split("\\s+")) {
                if (!IMG.matcher(f.trim()).matches()) continue;
                java.time.LocalDateTime t = takenAt(f.trim());
                if (at == null || t.isAfter(at)) {
                    at = t;
                    newest = dir + "/" + f.trim();
                }
            }
        }
        if (newest == null) return null;
        java.time.LocalDateTime now = java.time.LocalDateTime.parse(adb("shell", "date +%Y%m%d_%H%M%S").trim(), FILE_TIME);
        if (at.isAfter(now) || at.isBefore(now.minusHours(2))) return null;
        String newer = adb("shell", "find /sdcard/DCIM /sdcard/Pictures /sdcard/Download /sdcard/Movies -type f -newer " + newest
                + " -not -path '*/.*' 2>/dev/null").trim();
        return newer.isEmpty() ? newest : null;
    }

    private String waitForNewFile(String dirs, Pattern name, java.util.Set<String> before, String what) {
        String[] found = {null};
        utilities.ElementUtils.waitFor(what + " in " + dirs, java.time.Duration.ofSeconds(10), java.time.Duration.ofMillis(500), () -> {
            List<String> args = new java.util.ArrayList<>(List.of("shell", "ls"));
            args.addAll(List.of(dirs.split(" ")));
            for (String f : adb(args.toArray(String[]::new)).split("\\s+")) {
                if (name.matcher(f.trim()).matches() && !before.contains(f.trim())) return found[0] = f.trim();
            }
            return null;
        });
        if (found[0] == null) throw new AssertionError("No new " + what + " in " + dirs + " within 10 s");
        return found[0];
    }

    private void waitForTheCustomerAppInFront() {
        String[] focus = {""};
        utilities.ElementUtils.waitFor("the customer app in front", java.time.Duration.ofSeconds(15), java.time.Duration.ofMillis(500), () -> {
            focus[0] = adb("shell", "dumpsys", "window").lines().filter(l -> l.contains("mCurrentFocus")).findFirst().orElse("");
            return focus[0].contains("com.apms.ai") ? focus[0] : null;
        });
        Assert.assertTrue(focus[0].contains("com.apms.ai"), "The customer app is not in front again: " + focus[0]);
    }

    private static String adb(String... args) {
        List<String> cmd = new java.util.ArrayList<>(List.of(testBase.LocalSetup.adbCommand(), "-s", System.getProperty("udid", "emulator-5554")));
        cmd.addAll(List.of(args));
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            p.waitFor();
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("adb " + String.join(" ", args) + ": " + e.getMessage(), e);
        }
    }

    @When("User takes {int} photo(s) with the camera")
    public void userTakesPhotosWithTheCamera(int count) {
        int before = Math.max(0, popup().imageCount()[0]);
        for (int i = 0; i < count; i++) popup().takePhoto();
        Assert.assertEquals(popup().imageCount()[0], before + count, "Stop popup: the images counted after " + count + " photo(s)");
    }

    @Then("the stop popup should count {string}")
    public void theStopPopupShouldCount(String expected) {
        String shown;
        if (expected.contains("Uploaded")) {
            int[] c = popup().imageCount();
            shown = "(" + c[0] + "/" + c[1] + " Uploaded)";
        } else {
            int[] c = popup().voiceCount();
            shown = c[0] + " / " + c[1];
        }
        Assert.assertEquals(shown, expected, "Stop #" + picked.id() + " popup: the count");
    }

    @Then("the stop popup should say {string} and offer no recording")
    public void theStopPopupShouldSayAndOfferNoRecording(String text) {
        Assert.assertTrue(popup().saysMaximumRecordingsReached() && text.equals("Maximum recordings reached"),
                "Stop #" + picked.id() + " popup: no \"" + text + "\" with the voice messages at " + popup().voiceCount()[0]);
        Assert.assertFalse(popup().offersRecording(), "Stop #" + picked.id() + " popup: still offers a recording at " + popup().voiceCount()[0] + " / " + popup().voiceCount()[1]);
    }

    @When("User deletes the newest voice message")
    public void userDeletesTheNewestVoiceMessage() {
        popup().deleteNewestClip();
    }

    @Then("the stop popup should offer another recording")
    public void theStopPopupShouldOfferAnotherRecording() {
        Assert.assertTrue(popup().offersRecording(), "Stop #" + picked.id() + " popup: no record button at " + popup().voiceCount()[0] + " / " + popup().voiceCount()[1]);
    }

    // ═══════════════════════════════════════════════════════
    //  LEAVING THE POPUP
    // ═══════════════════════════════════════════════════════

    @When("User closes the stop popup")
    public void userClosesTheStopPopup() {
        popup().tapClose();
    }

    @Then("the app should ask {string} and {string}")
    public void theAppShouldAsk(String title, String message) {
        String alert = popup().confirmationAlert();
        Assert.assertEquals(alert, title + " | " + message, "Stop #" + picked.id() + ": what the app asked on closing the popup with unsaved changes");
    }

    @Then("the stop popup should close without asking")
    public void theStopPopupShouldCloseWithoutAsking() {
        Assert.assertEquals(popup().confirmationAlert(), "", "Stop #" + picked.id() + ": closing the popup with nothing changed asked first");
        Assert.assertFalse(popup().isOpen(1), "Stop #" + picked.id() + ": the popup is still open after its close button");
    }

    @When("User closes the Confirmation Alert with its X")
    public void userClosesTheConfirmationAlertWithItsX() {
        popup().closeConfirmationAlert();
    }

    @When("User confirms {string} on the Confirmation Alert")
    public void userConfirmsOnTheConfirmationAlert(String button) {
        Assert.assertEquals(button, "Yes, Exit", "the Confirmation Alert has one confirm button");
        popup().confirmExit();
    }

    /**
     * Whether a stop can be authorized depends on its reason (2026-11-22: 20 Nov's stops offered neither, #470 of 19 Nov
     * offered the Authorized Reason in the Summary's Edit): the popup offers the Authorized Reason exactly when the
     * stop's sheet, read just before, offered "+ Authorize Reason".
     */
    @Then("the stop popup should offer the Authorized Reason only if the sheet offered \"+ Authorize Reason\"")
    public void theStopPopupShouldOfferTheAuthorizedReasonOnlyIfTheSheetDid() {
        Assert.assertNotNull(lastSheet, "No sheet of stop #" + picked.id() + " was read before its popup opened");
        Assert.assertEquals(popup().offersAuthorizedReason(), lastSheet.offersAuthorize(), "Stop #" + picked.id() + " ("
                + pickedActualReason + "): the popup offers \"Select Authorized Reason\" while its sheet "
                + (lastSheet.offersAuthorize() ? "offered" : "did not offer") + " \"+ Authorize Reason\" " + lastSheet.texts());
    }

    /** The picked stop's sheet as the last sheet step read it. */
    private SheetState lastSheet;

    @Then("the picked session's sheet should show the comment typed")
    public void thePickedSessionsSheetShouldShowTheCommentTyped() {
        SheetState s = summary().sheetState();
        Assert.assertEquals(s.comment(), typedComment, "Stop #" + picked.id() + " sheet: the comment " + s.texts());
    }

    @Then("the picked session's sheet should show the comment typed, {int} image(s) and {int} voice message(s)")
    public void thePickedSessionsSheetShouldShowTheCommentImagesAndVoices(int images, int voices) {
        SheetState s = summary().sheetState();
        Assert.assertEquals(s.comment(), typedComment, "Stop #" + picked.id() + " sheet: the comment " + s.texts());
        Assert.assertEquals(s.images(), images, "Stop #" + picked.id() + " sheet: the images it lists " + s.texts());
        Assert.assertEquals(s.voices(), voices, "Stop #" + picked.id() + " sheet: the voice messages it lists " + s.texts());
    }

    @Then("the picked session's sheet should show no comment, {int} image(s) and {int} voice message(s)")
    public void thePickedSessionsSheetShouldShowNoCommentImagesAndVoices(int images, int voices) {
        SheetState s = summary().sheetState();
        Assert.assertEquals(s.comment(), "", "Stop #" + picked.id() + " sheet: a comment " + s.texts());
        Assert.assertEquals(s.images(), images, "Stop #" + picked.id() + " sheet: the images it lists " + s.texts());
        Assert.assertEquals(s.voices(), voices, "Stop #" + picked.id() + " sheet: the voice messages it lists " + s.texts());
    }

    // ═══════════════════════════════════════════════════════
    //  NOTIFICATIONS
    // ═══════════════════════════════════════════════════════

    /**
     * The signed-in user's name, as the profile drawer shows it, read once a run: the notifications name who saved.
     * From the machine view: back to the Machines list, the drawer, then the machine view again.
     */
    @When("User notes their own name from the profile in the customer app")
    public void userNotesTheirOwnNameFromTheProfile() {
        if (HmiRunData.has("customer user")) {
            System.out.println("[App] the customer app user, read earlier this run: " + HmiRunData.get("customer user"));
            return;
        }
        InsightsNavigationPage nav = new InsightsNavigationPage(AppHooks.getDriver());
        showInformation();
        nav.clickMachineViewBack();
        HmiRunData.put("customer user", nav.profileName());
        nav.clickInsightsTile("Machines");
        openMachineView(machine());
    }

    /**
     * The machine's Notifications (machine view ⋮ > Notifications) after the one noted at the start: a new card with
     * the title for the picked session ("session ID 482"), reading "At <unit>, the <what> for session ID <id> on
     * <machine> (stopped) was updated by <user>." - the user compared without case (the profile reads "Anil kumar m",
     * the notification "Anil Kumar M"). The list is opened twice at most, as opening it loads it from the server.
     */
    @Then("the machine's notifications should have a new {string} saying the {string} of the picked session was updated by the user")
    public void theMachinesNotificationsShouldSayThePickedSessionWasUpdated(String title, String what) {
        int noted = Integer.parseInt(HmiRunData.get("noted notification"));
        String mark = "session ID " + picked.id() + " ";
        List<Card> since = List.of();
        Card card = null;
        for (int look = 0; look < 2 && card == null; look++) {
            showInformation();
            notifications().open();
            since = notifications().loadedCardsSince(noted);
            card = since.stream().filter(c -> c.title().equals(title) && c.text().contains(mark))
                    .max(java.util.Comparator.comparingInt(Card::id)).orElse(null);
        }
        Assert.assertNotNull(card, "Customer app Notifications of " + machine() + ": no new \"" + title + "\" for session ID " + picked.id()
                + " after #" + noted + ". Arrived: " + since.stream().map(c -> "#" + c.id() + " " + c.title() + ": " + c.text()).toList());
        String expected = "At " + HmiRunData.get("unit") + ", the " + what + " for session ID " + picked.id() + " on " + machine() + " (stopped) was updated by ";
        Assert.assertTrue(card.text().startsWith(expected) && card.text().endsWith("."),
                "Customer app \"" + title + "\" #" + card.id() + ": expected \"" + expected + "<user>.\", it reads \"" + card.text() + "\"");
        String by = card.text().substring(expected.length(), card.text().length() - 1);
        Assert.assertTrue(by.equalsIgnoreCase(HmiRunData.get("customer user")),
                "Customer app \"" + title + "\" #" + card.id() + ": updated by \"" + by + "\", not the signed-in user \"" + HmiRunData.get("customer user") + "\"");
        System.out.println("[App] notification #" + card.id() + ": " + card.text());
    }

    /**
     * The card an image upload sends: "At <unit>,<machine> for <the stop's reason>, Reason Image has updated by <user> at
     * 22-Nov-2026 16:41." It names the reason, not the session: it is told apart by coming after the noted card.
     */
    @Then("the machine's notifications should have a new {string} for the picked session's reason, by the user")
    public void theMachinesNotificationsShouldHaveANewForThePickedSessionsReason(String title) {
        int noted = Integer.parseInt(HmiRunData.get("noted notification"));
        Pattern text = Pattern.compile(Pattern.quote("At " + HmiRunData.get("unit") + "," + machine() + " for " + pickedActualReason
                + ", Reason Image has updated by ") + "(.+) at \\d{2}-[A-Z][a-z]{2}-\\d{4} \\d{2}:\\d{2}\\.");
        List<Card> since = List.of();
        Card card = null;
        for (int look = 0; look < 2 && card == null; look++) {
            showInformation();
            notifications().open();
            since = notifications().loadedCardsSince(noted);
            card = since.stream().filter(c -> c.title().equals(title)).max(java.util.Comparator.comparingInt(Card::id)).orElse(null);
        }
        Assert.assertNotNull(card, "Customer app Notifications of " + machine() + ": no new \"" + title + "\" after #" + noted
                + ". Arrived: " + since.stream().map(c -> "#" + c.id() + " " + c.title() + ": " + c.text()).toList());
        Matcher m = text.matcher(card.text());
        Assert.assertTrue(m.matches(), "Customer app \"" + title + "\" #" + card.id() + ": expected \"" + text.pattern() + "\", it reads \"" + card.text() + "\"");
        Assert.assertTrue(m.group(1).equalsIgnoreCase(HmiRunData.get("customer user")),
                "Customer app \"" + title + "\" #" + card.id() + ": by \"" + m.group(1) + "\", not the signed-in user \"" + HmiRunData.get("customer user") + "\"");
    }

    /** Nothing saved, nothing told: no new card with the title naming the picked session (or its reason, for images). */
    @Then("the machine's notifications should have no new {string} for the picked session")
    public void theMachinesNotificationsShouldHaveNoNewForThePickedSession(String title) {
        int noted = Integer.parseInt(HmiRunData.get("noted notification"));
        showInformation();
        notifications().open();
        List<Card> since = notifications().loadedCardsSince(noted);
        List<String> found = since.stream().filter(c -> c.title().equals(title)
                && (c.text().contains("session ID " + picked.id() + " ") || title.startsWith("Stop Reason")))
                .map(c -> "#" + c.id() + ": " + c.text()).toList();
        Assert.assertTrue(found.isEmpty(), "Customer app Notifications of " + machine() + ": nothing was saved for stop #" + picked.id()
                + ", yet new \"" + title + "\" arrived after #" + noted + ": " + found);
    }

    @When("User records a voice message of {int} seconds")
    public void userRecordsAVoiceMessageOfSeconds(int seconds) {
        popup().recordVoice(seconds);
    }

    /** Photos 2.. of the gallery: the test images downtime-auth-*.png are the newest; the first is the 15 MB one. */
    @When("User adds {int} image(s) from the gallery")
    public void userAddsImagesFromTheGallery(int count) {
        int before = Math.max(0, popup().imageCount()[0]);
        popup().addImages(2, 1 + count);
        Assert.assertEquals(popup().imageCount()[0], before + count, "Stop popup: the images counted after adding " + count);
    }

    @When("User submits the stop popup")
    public void userSubmitsTheStopPopup() {
        snackbar = popup().submit();
        System.out.println("[App] after Submit: \"" + snackbar + "\"");
    }

    @Then("the app should confirm {string}")
    public void theAppShouldConfirm(String text) {
        Assert.assertTrue(snackbar.contains(text), "Stop #" + picked.id() + ": after Submit the app showed \"" + snackbar + "\", not \"" + text + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  WHAT THE APP SHOWS AFTER
    // ═══════════════════════════════════════════════════════

    @Then("the picked session should read {string} with the authorized reason in the Downtime Details list")
    public void thePickedSessionShouldReadWithTheAuthorizedReason(String chip) {
        Event now = details().findEvent(e -> e.id().equals(picked.id()));
        Assert.assertNotNull(now, "Downtime Details: stop #" + picked.id() + " is no longer listed");
        Assert.assertTrue(now.lines().contains(chip), "Downtime Details: stop #" + picked.id() + " reads " + now.lines() + ", not \"" + chip + "\"");
        Assert.assertTrue(now.lines().contains("Authorized Reason: " + pickedReason),
                "Downtime Details: stop #" + picked.id() + " reads " + now.lines() + ", not \"Authorized Reason: " + pickedReason + "\"");
    }

    @Then("the picked session should still read {string} in the Downtime Details list")
    public void thePickedSessionShouldStillReadInTheDowntimeDetailsList(String chip) {
        Event now = details().findEvent(e -> e.id().equals(picked.id()));
        Assert.assertNotNull(now, "Downtime Details: stop #" + picked.id() + " is no longer listed");
        Assert.assertTrue(now.lines().contains(chip), "Downtime Details: stop #" + picked.id() + " reads " + now.lines() + ", not \"" + chip + "\"");
    }

    @Then("the picked session's sheet should show the authorized reason, who authorized it and the comment")
    public void thePickedSessionsSheetShouldShowTheAuthorization() {
        SheetState s = summary().sheetState();
        Assert.assertEquals(s.authorizedReason(), pickedReason, "Stop #" + picked.id() + " sheet: Authorized Reason " + s.texts());
        Assert.assertFalse(s.authorizedBy().isBlank(), "Stop #" + picked.id() + " sheet: no Authorized By " + s.texts());
        Assert.assertEquals(s.comment(), typedComment, "Stop #" + picked.id() + " sheet: the comment " + s.texts());
    }

    @When("User closes the picked session's sheet")
    public void userClosesThePickedSessionsSheet() {
        summary().closeDetails();
    }

    /**
     * The Summary of the stop's day with only the Stopped card selected: its card reads "Authorized Reason: <reason>",
     * shows the icon named, and no longer the red Unauthorized mark.
     */
    @Then("the picked session's Summary card should read the authorized reason, show the {string} icon and no Unauthorized mark")
    public void thePickedSessionsSummaryCardShouldShowTheAuthorization(String icon) {
        Session card = summaryCardOfThePickedSession();
        Assert.assertTrue(card.reasonLabel().startsWith("Authorized") && card.reason().equals(pickedReason),
                "Downtime Summary: " + card.label() + " reads \"" + card.reasonLabel() + ": " + card.reason() + "\", not the authorized reason \"" + pickedReason + "\"");
        Assert.assertTrue(card.icons().contains(icon), "Downtime Summary: " + card.label() + " shows the icons " + card.icons() + ", not \"" + icon + "\"");
        Assert.assertFalse(card.icons().contains("Unauthorized"), "Downtime Summary: " + card.label() + " still shows the Unauthorized mark " + card.icons());
    }

    @Then("the picked session's Summary card should still show the Unauthorized mark and the {string} icon")
    public void thePickedSessionsSummaryCardShouldStillBeUnauthorized(String icon) {
        cardShowsUnauthorizedAnd(List.of(icon));
    }

    @Then("the picked session's Summary card should still show the Unauthorized mark and the {string}, {string} and {string} icons")
    public void thePickedSessionsSummaryCardShouldStillBeUnauthorizedWithIcons(String a, String b, String c) {
        cardShowsUnauthorizedAnd(List.of(a, b, c));
    }

    /** Nothing saved: the card still has its Unauthorized mark and none of the icons a save adds. */
    @Then("the picked session's Summary card should still show only the Unauthorized mark, nothing added")
    public void thePickedSessionsSummaryCardShouldShowNothingAdded() {
        Session card = summaryCardOfThePickedSession();
        Assert.assertTrue(card.icons().contains("Unauthorized"), "Downtime Summary: " + card.label() + " lost its Unauthorized mark " + card.icons());
        List<String> added = ADDED_ICONS.stream().filter(card.icons()::contains).toList();
        Assert.assertTrue(added.isEmpty(), "Downtime Summary: " + card.label() + " shows " + added + " though nothing was saved " + card.icons());
    }

    private void cardShowsUnauthorizedAnd(List<String> icons) {
        Session card = summaryCardOfThePickedSession();
        Assert.assertTrue(card.icons().contains("Unauthorized"), "Downtime Summary: " + card.label() + " lost its Unauthorized mark " + card.icons());
        List<String> missing = icons.stream().filter(i -> !card.icons().contains(i)).toList();
        Assert.assertTrue(missing.isEmpty(), "Downtime Summary: " + card.label() + " shows the icons " + card.icons() + ", without " + missing);
        List<String> extra = ADDED_ICONS.stream().filter(i -> card.icons().contains(i) && !icons.contains(i)).toList();
        Assert.assertTrue(extra.isEmpty(), "Downtime Summary: " + card.label() + " also shows " + extra + ", which nothing added " + card.icons());
    }

    /** The picked stop's card on the Summary of its day: read from the list's top down to it, with its icons. */
    private Session summaryCardOfThePickedSession() {
        lastFound = foundCardOfThePickedSession();
        return lastFound.session();
    }

    private DowntimeSummaryPage.Found foundCardOfThePickedSession() {
        LocalDate day = LocalDate.parse(picked.date(), CARD_DATE);
        Assert.assertTrue(showStoppedOnly(day), "Downtime Summary " + picked.date() + ": no Stopped card, so no stop #" + picked.id());
        DowntimeSummaryPage.Found f = summary().findFromTop(s -> s.id().equals(picked.id()));
        if (f == null) throw new AssertionError("Downtime Summary " + picked.date() + ": no card for Stopped #" + picked.id() + " from the list's top to its foot");
        Assert.assertEquals(f.session().status(), "Stopped", "Downtime Summary " + picked.date() + " with only \"Stopped\" selected: card #" + picked.id());
        return f;
    }

    /**
     * The Summary of the day with only the Stopped card selected (by default Running and Stopped are). What is already
     * so is left alone: the day is picked only when the range starts on another day, the cards tapped only when their
     * selection differs (each costs seconds on a long day). False when the day has no Stopped card.
     */
    private boolean showStoppedOnly(LocalDate day) {
        DowntimeSummaryPage page = summary();
        if (page.tabs().isEmpty()) {
            // away from the Downtime screens (the machine's Notifications were read): the machine view, then the Summary
            showInformation();
            page.openFromMachineView();
        }
        // on the Details or the Analysis tab: back to the Summary tab
        if (!page.isOpen(2)) page.openSummaryTab();
        if (!page.rangeParts().group(1).equals(day.format(CARD_DATE))) page.pickDate(day);
        // read only as far as Running and Stopped; a day whose row has no Running is read to its end for Stopped
        Map<String, Tile> tiles = page.tiles(java.util.Set.of("Running", "Stopped"));
        if (!tiles.containsKey("Stopped")) return false;
        if (tiles.containsKey("Running") && tiles.get("Running").selected()) page.toggle("Running");
        if (!tiles.get("Stopped").selected()) page.toggle("Stopped");
        return true;
    }
}
