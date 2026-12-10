package Neet;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Setting {

    static WebDriver driver;
    static WebDriverWait wait;
    static JavascriptExecutor js;
    static String BASE = "http://192.168.50.210:8123/testregion/";

    static int SLOW_MS = 1000;            // pause after each step so you can watch (2000 = slower, 0 = fast)
    static int patientNo = 0;

    // the first patient uses this doctor, then every next patient gets the next doctor in the list
    static String START_DOCTOR = "Abhiraj Rajagopal";
    static boolean doctorResolved = false;
    static int startDocPos = 1;           // position of START_DOCTOR in the list (set automatically)
    static int doctorTotal = 1;           // number of real doctors in the list (set automatically)
    static int doctorShift = 0;           // grows when a doctor has no free token left

    // token digits are tracked separately for every doctor
    static int[] DIGITS = {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
    static Map<Integer, Integer> tokenPosByDoctor = new HashMap<>();

    static String lastAlert = "";
    static long lastMobile = 0;
    static List<String> results = new ArrayList<>();

    // a different age for every patient (it repeats after the list ends)
    static int[] AGES = {
        5, 12, 18, 25, 30, 35, 42, 50, 58, 65,
        70, 78, 2, 8, 15, 22, 28, 40, 55, 62
    };

    // a different name for every patient (it repeats after the list ends)
    static String[] NAMES = {
        "bharath test", "sruthika", "jose", "aaryan", "vineetha",
        "mehra", "ramesh pillai", "hiranmai", "sreethu", "shiju",
        "Kaveri", "Lolita", "Varghese", "Nishani", "issac",
        "Priyamani", "rajitha", "poorni", "divanka", "maheswari",
        "Anagha", "Biju", "Chandni", "Dileep", "Elsa",
        "Faisal", "Geetha", "Hari", "Indira", "Jacob",
        "Kiran", "Leena", "Manoj", "Nimmi", "Oommen",
        "Pooja", "Rahul", "Sneha", "Tomy", "Uma"
    };

    public static void main(String[] args) throws Exception {

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        js = (JavascriptExecutor) driver;

        // {setting label, value 1, value 2}   ON/OFF = slider
        String[][] settings = {
            {"Registration Fee", "100", "50"},
            {"Sequence no. generation for visit id", "Calendar year wise", "Financial year wise"},
            {"Show lab tests in registration screen", "ON", "OFF"},
            {"Show Patient Type (Corporate) in Registration", "ON", "OFF"},
            {"Hide Last Name from registration", "ON", "OFF"},
            {"Show Reference in Registration", "ON", "OFF"},
            {"Mandatory check for Reference hospital name in Registration", "ON", "OFF"},
            {"Make Reference Doctor Mandatory", "ON", "OFF"},
            {"Show Occupation in Registration", "ON", "OFF"},
            {"Show Email in registration", "ON", "OFF"},
            {"Show OP number in Registration", "ON", "OFF"},
            {"Show Blood Group in Registration", "ON", "OFF"},
            {"Show Relative Details in Registration", "ON", "OFF"},
            {"Show chief complaint column in registration", "ON", "OFF"},
            {"Show patient type in registration", "ON", "OFF"},
            {"Show House Name in registration", "ON", "OFF"},
            {"Show visit type in registration", "ON", "OFF"},
            {"Image on Registration", "ON", "OFF"},
            {"Date of Birth Mandatory", "ON", "OFF"},
            {"Mobile number max length", "10", "12"},
            {"Enable Nationality Selection", "ON", "OFF"},
            {"Enable Marital Status", "ON", "OFF"},
            {"New Born Registration", "ON", "OFF"},
            {"Show Reference Doctor Hospital in Registration", "ON", "OFF"},
            {"Make Reference Doctor Hospital Mandatory", "ON", "OFF"},
            {"Consultation Type on Registration Screen", "ON", "OFF"},
            {"Hide Date of birth", "ON", "OFF"},
            {"Show Registration Type", "ON", "OFF"},
            {"Enable Client Bill Number", "ON", "OFF"},
            {"Mobile no mandaratory", "ON", "OFF"},
            {"OP Number Prefix", "KH", "OP"},
            {"Showing registration fee", "ON", "OFF"},
            {"No registration fee required for newborn", "ON", "OFF"},
            {"Exclude Registration Fee For NewBorn", "ON", "OFF"},
            {"Mandatory last name in registration", "ON", "OFF"},
            {"Mandatory title in registration", "ON", "OFF"},
            {"Free Revisit Under Same Specialization", "ON", "OFF"},
            {"Show Patient Checklist button in visit history", "ON", "OFF"},
            {"Gestation Week In Registration", "ON", "OFF"},
            {"Registration Payment on Registration Screen", "ON", "OFF"},
            {"Auto Token Generation", "ON", "OFF"},
            {"Vulnerable visit type age from", "60", "65"},
            {"Vulnerable visit type age till", "90", "100"},
            {"Set Department Selection Mandatory in Registration", "ON", "OFF"},
            {"Duplicate visit block seconds", "30", "60"},
            {"Prevent multiple patients", "ON", "OFF"},
            {"Gender Mandatory", "ON", "OFF"},

            // zero bill settings
            {"Registration Fee", "0", "100"},      // fee must be 0 so the two settings below have an effect
            {"Allow Bill Generation for Zero Registration Fee", "OFF", "ON"},   // OFF first, so it ends ON
            {"Allow Bill Generation for Zero Consultation", "OFF", "ON"}        // OFF first, so it ends ON
        };

        long runStart = System.currentTimeMillis();
        int total = settings.length * 2;
        int count = 0;

        try {
            System.out.println("STEP 1: login");
            login();

            System.out.println("STEP 2: switch to new view");
            switchToNewView();

            for (String[] s : settings) {
                for (int state = 1; state <= 2; state++) {

                    count++;
                    long t0 = System.currentTimeMillis();
                    String title = s[0] + " = " + s[state];
                    System.out.println("\n---- [" + count + "/" + total + "] " + title + " ----");

                    String status;
                    boolean skip = false;

                    try {
                        openRegistrationSection();

                        if (!changeSetting(s[0], s[state])) {
                            status = "SKIPPED";
                            skip = true;
                        } else {
                            try {
                                String note = registerPatient(s[0], s[state]);
                                status = "DONE";
                                title = title + "   [" + note + "]";
                            } catch (Exception e) {
                                status = "REG FAIL";
                                title = title + "   (" + shortMsg(e) + ")";
                                System.out.println("   REGISTER FAILED: " + shortMsg(e));
                            }
                        }
                    } catch (Exception e) {
                        status = "ERROR";
                        title = title + "   (" + shortMsg(e) + ")";
                        System.out.println("   ERROR: " + shortMsg(e));
                        recover();
                    }

                    long secs = (System.currentTimeMillis() - t0) / 1000;
                    System.out.println("   TIME TAKEN: " + secs + " sec   (running total: "
                            + (System.currentTimeMillis() - runStart) / 60000 + " min)");
                    results.add(String.format("%-9s %4ds  %s", status, secs, title));

                    if (skip) break;        // go to the next setting
                }
            }

        } catch (Exception e) {
            System.out.println("STOPPED BEFORE THE LOOP: " + shortMsg(e));
        }

        long totalSec = (System.currentTimeMillis() - runStart) / 1000;
        System.out.println("\n================ SUMMARY ================");
        for (String r : results) System.out.println(r);
        System.out.println("TOTAL TIME: " + totalSec / 60 + " min " + totalSec % 60 + " sec");
        System.out.println("=========================================");

        try {
            Files.write(Paths.get("run_summary.txt"), results);
            System.out.println("Summary also saved in run_summary.txt (in your project folder)");
        } catch (Exception ignored) { }

        System.out.println("Press Enter in the Console to close the browser.");
        System.in.read();
        driver.quit();
    }

    // ---------------- Small helpers ----------------
    static void pause() {
        try { Thread.sleep(SLOW_MS); } catch (InterruptedException ignored) { }
    }

    static String shortMsg(Exception e) {
        String m = String.valueOf(e.getMessage());
        int nl = m.indexOf('\n');
        return nl > 0 ? m.substring(0, nl) : m;
    }

    static void recover() {
        quickAlert();
        try { driver.get(BASE + "emr"); } catch (Exception ignored) { }
    }

    // reads and closes an alert at once (no waiting)
    static String quickAlert() {
        try {
            Alert a = driver.switchTo().alert();
            String t = a.getText();
            a.accept();
            return t;
        } catch (NoAlertPresentException e) {
            return "";
        }
    }

    // waits up to 3 sec for an alert and accepts it
    static void acceptAlertIfPresent() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.alertIsPresent()).accept();
        } catch (TimeoutException e) {
            // no alert
        }
    }

    static void fill(String id, String text) {
        List<WebElement> l = driver.findElements(By.id(id));
        if (!l.isEmpty() && l.get(0).isDisplayed()) {
            l.get(0).clear();
            l.get(0).sendKeys(text);
        } else {
            System.out.println("   field not shown: " + id);
        }
    }

    // gives a new 10 digit mobile number every time, and never repeats (even in a later run)
    static String nextMobile() {
        long timeBase = 6_000_000_000L + (System.currentTimeMillis() / 1000 % 3_999_999_999L);   // grows with time

        long fromFile = 0;
        try {
            fromFile = Long.parseLong(new String(Files.readAllBytes(Paths.get("last_mobile.txt"))).trim());
        } catch (Exception ignored) { }                              // first run: no file yet

        long next = Math.max(Math.max(timeBase, fromFile + 1), lastMobile + 1);
        lastMobile = next;

        try {
            Files.write(Paths.get("last_mobile.txt"), String.valueOf(next).getBytes());
        } catch (Exception ignored) { }

        return String.valueOf(next);
    }

    // ---------------- Login (outlet is a normal dropdown now) ----------------
    static void login() throws Exception {
        driver.get(BASE + "emr");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("exampleInputEmail2"))).sendKeys("admin");
        driver.findElement(By.name("password")).sendKeys("123");

        // select the outlet
        new Select(wait.until(ExpectedConditions.presenceOfElementLocated(By.id("outlet"))))
                .selectByVisibleText("Casuality");
        Thread.sleep(1000);
        System.out.println("   Outlet: " + new Select(driver.findElement(By.id("outlet"))).getFirstSelectedOption().getText());

        // sign in (found by its text, not by an id)
        WebElement signIn = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//form[@id='loginForm']//button[normalize-space()='Sign In']")));
        js.executeScript("arguments[0].click();", signIn);

        // wait until the login form is gone; if it is not, show what the page says
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loginForm")));
            System.out.println("   Logged in -> " + driver.getCurrentUrl());
        } catch (TimeoutException e) {
            System.out.println("   LOGIN DID NOT GO THROUGH. Page says: "
                    + driver.findElement(By.tagName("body")).getText().replace("\n", " | "));
            throw new Exception("login failed");
        }
    }

    static void switchToNewView() throws Exception {
        try {
            WebElement link = new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                    ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//a[normalize-space()='Switch to new view']")));
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", link);
            Thread.sleep(500);
            js.executeScript("arguments[0].click();", link);
            Thread.sleep(2000);
        } catch (TimeoutException e) {
            System.out.println("   Switch link not found, assuming the new view is already open");
        }
    }

    // ---------------- Settings page ----------------
    static void openRegistrationSection() throws Exception {
        driver.get(BASE + "SettingsMaster/index");

        WebElement reg = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//button[contains(@class,'accordion-button')][.//span[normalize-space()='Registration']]")));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", reg);

        if ("false".equals(reg.getAttribute("aria-expanded"))) {
            js.executeScript("arguments[0].click();", reg);
        }
        Thread.sleep(1000);
    }

    static boolean changeSetting(String name, String value) throws Exception {

        List<WebElement> labels = driver.findElements(By.xpath("//label[@title='" + name + "' or @title='" + name + " ?']"));
        if (labels.isEmpty()) {
            labels = driver.findElements(By.xpath("//label[contains(@title,'" + name + "')]"));
        }
        if (labels.isEmpty()) {
            System.out.println("   NOT FOUND: " + name);
            return false;
        }
        if (labels.size() > 1) {
            System.out.println("   " + labels.size() + " labels match, using the first");
        }

        String id = labels.get(0).getAttribute("for");
        if (id == null || id.isEmpty()) {
            System.out.println("   Label has no 'for' id: " + name);
            return false;
        }

        WebElement el = driver.findElement(By.id(id));
        String type = el.getAttribute("type");
        boolean isSlider = "checkbox".equals(type);
        boolean isSelect = "select".equals(el.getTagName());
        boolean wantsSwitch = value.equals("ON") || value.equals("OFF");

        if (isSlider && wantsSwitch) {                              // slider
            WebElement slider = driver.findElement(
                    By.xpath("//input[@id='" + id + "']/following-sibling::span[@class='slider']"));
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", slider);
            pause();

            if (el.isSelected() != value.equals("ON")) {
                try { slider.click(); }
                catch (Exception e) { js.executeScript("arguments[0].click();", slider); }
                acceptAlertIfPresent();
                Thread.sleep(1500);
            }

        } else if (isSelect && !wantsSwitch) {                      // dropdown
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
            pause();
            new Select(el).selectByVisibleText(value);
            acceptAlertIfPresent();
            Thread.sleep(1500);

        } else if (!isSlider && !isSelect && !wantsSwitch) {        // text or number box
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
            pause();
            el.click();
            el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            el.sendKeys(value);
            el.sendKeys(Keys.TAB);
            acceptAlertIfPresent();
            Thread.sleep(1500);

        } else {
            System.out.println("   CHECK MANUALLY (setting type does not match the value): " + name);
            return false;
        }

        System.out.println("   SET: " + name + " -> " + value);
        pause();
        return true;
    }

    // ---------------- Register a patient ----------------
    static String registerPatient(String name, String value) throws Exception {

        patientNo++;
        String patientName = NAMES[(patientNo - 1) % NAMES.length].trim();
        int age = AGES[(patientNo - 1) % AGES.length];              // different age for every patient
        String mobile = nextMobile();                               // unique 10 digit number, never repeats

        driver.get(BASE + "emr");
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("registerNewPatientBtn")));
        js.executeScript("arguments[0].click();", btn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first_name")));
        pause();

        fill("first_name", patientName);  pause();
        fill("age_year", String.valueOf(age));  pause();

        // special check for the mobile max length setting
        if (name.contains("Mobile number max length")) {
            WebElement m = driver.findElement(By.id("mobile_no"));
            m.clear();
            m.sendKeys("353322434535999");                          // 15 digits
            int len = m.getAttribute("value").length();
            int max = Integer.parseInt(value);
            System.out.println("   Mobile length accepted: " + len + " (max " + max + ") -> "
                    + (len <= max ? "PASS" : "FAIL"));
        }
        fill("mobile_no", mobile);        pause();

        // ---- doctor + department + token ----
        resolveStartDoctor();                                       // finds START_DOCTOR and the doctor count (first time only)

        boolean tokenField = !driver.findElements(By.id("c_token")).isEmpty()
                && driver.findElement(By.id("c_token")).isDisplayed();
        String usedToken = "auto";
        String usedDoctor = "";
        String usedDept = "";
        boolean registered = false;

        // every patient starts with the next doctor; if that doctor has no free token, the next one is tried
        for (int d = 0; d < doctorTotal && !registered; d++) {

            int pos = doctorPosition(patientNo - 1 + doctorShift + d);

            selectDoctorByIndex(pos);
            pause();

            usedDoctor = currentDoctorName();
            usedDept = selectDepartmentByIndex(patientNo - 1);      // different department for every patient

            if (!tokenField) {                                      // e.g. Auto Token Generation is ON
                clickRegister();
                registered = true;
                break;
            }

            int tp = tokenPosByDoctor.getOrDefault(pos, 0);         // token position of THIS doctor

            while (tp < DIGITS.length && !registered) {
                String tk = String.valueOf(DIGITS[tp]);
                enterToken(tk);

                if (tokenTaken()) {
                    System.out.println("   token " + tk + " already taken, trying the next one");
                    tp++;
                    continue;
                }
                clickRegister();
                if (tokenTaken()) {                                 // rejected when Register was clicked
                    System.out.println("   token " + tk + " rejected at Register, trying the next one");
                    tp++;
                    continue;
                }
                usedToken = tk;
                registered = true;
                tp++;
            }
            tokenPosByDoctor.put(pos, tp);

            if (!registered) {
                System.out.println("   all tokens used for doctor [" + usedDoctor + "], trying the next doctor");
                doctorShift++;
            }
        }
        if (!registered) throw new Exception("no free token found for any doctor");

        System.out.println("   Registered " + patientName + " | age " + age + " | mobile " + mobile
                + " | doctor " + usedDoctor + " | dept " + usedDept
                + " | token " + usedToken + " | " + driver.getCurrentUrl());

        if (name.contains("Zero")) {
            boolean billPage = driver.getCurrentUrl().toLowerCase().contains("bill");
            boolean messageShown = !driver.findElements(
                    By.cssSelector(".swal2-popup, .sweet-alert, .toast, .alert")).isEmpty();
            System.out.println("   ZERO CHECK | " + name + " = " + value
                    + " | bill page opened: " + billPage
                    + " | message shown: " + messageShown
                    + "   (ON should open the bill, OFF should show a message)");
        }
        return patientName + ", age " + age + ", " + mobile + ", " + usedDoctor + ", " + usedDept + ", token " + usedToken;
    }

    // ---------------- Department dropdown ----------------
    // picks the n-th real department (n rotates, so every patient gets a different one)
    // the department list loads after the doctor is selected
    static String selectDepartmentByIndex(int n) throws Exception {
        WebElement dept;
        try {
            dept = new WebDriverWait(driver, Duration.ofSeconds(8)).until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath(
                    "//label[starts-with(normalize-space(.),'Department')]/following::select[1]")));
        } catch (TimeoutException e) {
            System.out.println("   Department field not found, skipping");
            return "-";
        }
        final WebElement deptEl = dept;

        // wait until the department options are loaded
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d ->
                    ((Long) js.executeScript("return arguments[0].options.length;", deptEl)) > 1);
        } catch (TimeoutException e) {
            System.out.println("   Department list is empty for this doctor");
            return "-";
        }

        js.executeScript(
            "var s = arguments[0], n = arguments[1], real = [];" +
            "for (var i = 0; i < s.options.length; i++) {" +
            "  var t = s.options[i].text.trim(), v = s.options[i].value;" +
            "  if (v && t.toLowerCase() !== 'select') real.push(i); }" +
            "if (real.length) {" +
            "  s.selectedIndex = real[n % real.length];" +
            "  var j = window.jQuery || window.$;" +
            "  if (j) { j(s).trigger('chosen:updated').trigger('change'); }" +
            "  else { s.dispatchEvent(new Event('change', {bubbles: true})); } }", deptEl, n);

        Thread.sleep(1500);

        String picked = (String) js.executeScript(
                "return arguments[0].options[arguments[0].selectedIndex].text.trim();", deptEl);
        System.out.println("   Department -> " + picked);
        return picked;
    }

    // clears the default 0 and types the token
    static void enterToken(String tk) {
        WebElement t = driver.findElement(By.id("c_token"));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", t);
        t.click();
        t.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        t.sendKeys(tk);
        t.sendKeys(Keys.TAB);                                       // leaving the box makes the page check it
        pause();
    }

    static void clickRegister() throws Exception {
        WebElement register = driver.findElement(By.id("billing_float_checkin"));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", register);
        pause();
        js.executeScript("arguments[0].click();", register);
        Thread.sleep(1500);
        String a = quickAlert();
        if (!a.isEmpty()) lastAlert = a;
        Thread.sleep(1500);
    }

    // true if the page says the token is already taken (change the text below if the wording is different)
    static boolean tokenTaken() throws Exception {
        Thread.sleep(800);
        String a = quickAlert();
        if (!a.isEmpty()) lastAlert = a;

        boolean taken = lastAlert.toLowerCase().contains("already taken");
        lastAlert = "";

        if (!taken) {
            List<WebElement> msgs = driver.findElements(By.xpath(
                    "//*[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'already taken')]"));
            for (WebElement m : msgs) {
                if (m.isDisplayed()) { taken = true; break; }
            }
        }
        if (taken) {                                                // close a popup if there is one
            try {
                driver.findElement(By.cssSelector(".swal2-confirm, .swal-button--confirm, button.confirm")).click();
            } catch (Exception ignored) { }
        }
        return taken;
    }

    // ---------------- Doctor dropdown (Chosen box) ----------------

    // waits until the doctor list is loaded and the "Loading..." label is gone
    static void waitDoctorsLoaded() {
        wait.until(d -> ((Long) js.executeScript(
                "return document.getElementById('doctor_details').options.length;")) > 1);
        wait.until(d -> (Boolean) js.executeScript(
                "var e=document.getElementById('dr_load_status'); return !e || e.offsetParent===null;"));
    }

    // finds START_DOCTOR in the list once, and counts the doctors
    static void resolveStartDoctor() {
        if (doctorResolved || driver.findElements(By.id("doctor_details")).isEmpty()) return;

        waitDoctorsLoaded();

        long count = (Long) js.executeScript("return document.getElementById('doctor_details').options.length;");
        doctorTotal = (int) count - 1;                              // position 0 is "Select Doctor"

        Long pos = (Long) js.executeScript(
                "var s=document.getElementById('doctor_details');" +
                "for (var k=0; k<s.options.length; k++) { if (s.options[k].text.indexOf(arguments[0])>-1) return k; }" +
                "return -1;", START_DOCTOR);

        if (pos >= 1) {
            startDocPos = pos.intValue();
            System.out.println("   Start doctor: " + START_DOCTOR + " (position " + startDocPos + ")");
        } else {
            System.out.println("   Start doctor '" + START_DOCTOR + "' not found, starting from position " + startDocPos);
        }
        System.out.println("   Doctors in the list: " + doctorTotal);
        doctorResolved = true;
    }

    // position in the list for the n-th patient: starts at START_DOCTOR, moves to the next doctor each time, wraps round
    static int doctorPosition(int n) {
        return 1 + ((startDocPos - 1 + n) % doctorTotal);
    }

    // name of the doctor now shown in the doctor box
    static String currentDoctorName() {
        try {
            return driver.findElement(By.cssSelector("#doctor_details_chosen a.chosen-single span")).getText().trim();
        } catch (Exception e) {
            return "?";
        }
    }

    // position in the list: 0 = Select Doctor, 1 = first doctor, 2 = second doctor ...
    static void selectDoctorByIndex(int idx) throws Exception {

        if (driver.findElements(By.id("doctor_details")).isEmpty()) {
            System.out.println("   doctor field not found");
            return;
        }

        waitDoctorsLoaded();

        long count = (Long) js.executeScript("return document.getElementById('doctor_details').options.length;");
        if (idx >= count) throw new Exception("no more doctors in the list (position " + idx + ")");

        for (int attempt = 1; attempt <= 3; attempt++) {

            // real clicks on the visible Chosen box
            try {
                WebElement box = wait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("#doctor_details_chosen a.chosen-single")));
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", box);
                box.click();

                WebElement item = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(
                        "#doctor_details_chosen ul.chosen-results li[data-option-array-index='" + idx + "']")));
                js.executeScript("arguments[0].scrollIntoView({block:'nearest'});", item);
                item.click();

            } catch (Exception e) {
                // fallback: set the hidden select and fire the page's change event
                System.out.println("   Doctor click failed, using JS fallback: " + shortMsg(e));
                js.executeScript(
                    "var s = document.getElementById('doctor_details');" +
                    "s.selectedIndex = arguments[0];" +
                    "s.dispatchEvent(new Event('change', {bubbles:true}));" +
                    "var j = window.jQuery || window.$; if (j) { j('#doctor_details').trigger('chosen:updated'); }", idx);
            }

            // give the page time to load the doctor's data, then check
            Thread.sleep(2500);
            waitDoctorsLoaded();

            long now = (Long) js.executeScript("return document.getElementById('doctor_details').selectedIndex;");
            String hidden = (String) js.executeScript(
                    "var s=document.getElementById('doctor_details'); return s.options[s.selectedIndex].text.trim();");
            String shown = driver.findElement(By.cssSelector("#doctor_details_chosen a.chosen-single span")).getText().trim();

            System.out.println("   Doctor attempt " + attempt + " -> select: [" + hidden + "] | box: [" + shown + "]");

            if (now == idx && shown.equals(hidden)) break;          // selected, and the box shows the same doctor
        }
    }
}