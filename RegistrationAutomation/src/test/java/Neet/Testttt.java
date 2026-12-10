
package Neet;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Testttt {

    static WebDriver driver;
    static WebDriverWait wait;
    static JavascriptExecutor js;
    static String BASE = "http://192.168.50.210:8123/testregion/";

    static int SLOW_MS = 1000;            // pause after each step so you can watch (2000 = slower, 0 = fast)
    static int patientNo = 0;
    static boolean stopAll = false;       // set when the browser is closed or crashed

    // the run starts with this doctor, then moves to the next doctor in the list after every 10 tokens
    static String START_DOCTOR = "Abhiraj Rajagopal";
    static boolean doctorResolved = false;
    static int doctorIdx = 1;             // set automatically from START_DOCTOR

    static int tokenPos = 0;              // position in DIGITS
    static int[] DIGITS = {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
    static long lastMobile = 0;
    static List<String> results = new ArrayList<>();

    static String[] NAMES = {
        "yohanan test", "amerendran test", "joji test", "veronika", "tini",
        "malavika test", "farhan test", "Haritha", "indhu", "thomas delta",
        "Kaveri", "Lolita", "Varghese", "Nishani", "issac",
        "Priyanka", "nakshathra", "Sreelekha", "thomson", "mallika"
    };

    public static void main(String[] args) throws Exception {

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        js = (JavascriptExecutor) driver;

        // {setting label, value 1, value 2}   ON/OFF = slider.  Each setting is restored to its original value after the test.
        // "Sequence no. generation for visit id" is NOT in this list: it is fixed to Default at the start.
        String[][] settings = {
            {"Registration Fee", "100", "50"},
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

            // zero bill settings (the fee is set to 0 automatically for these two, then put back)
            {"Allow Bill Generation for Zero Registration Fee", "ON", "OFF"},
            {"Allow Bill Generation for Zero Consultation", "ON", "OFF"}
        };

        long runStart = System.currentTimeMillis();
        int total = settings.length * 2;
        int count = 0;

        try {
            System.out.println("STEP 1: login");
            login();

            System.out.println("STEP 2: switch to new view");
            switchToNewView();

            System.out.println("STEP 3: Sequence no. generation for visit id -> Default");
            ensureSequenceDefault();

            for (String[] s : settings) {
                if (stopAll) break;

                String name = s[0];
                boolean zero = name.contains("Zero");
                String original = null;
                String originalFee = null;

                // ---------- read the original value (and set the fee to 0 for the zero settings) ----------
                try {
                    openRegistrationSection();
                    original = getCurrent(name);

                    if (original == null) {
                        System.out.println("\n---- " + name + " ----");
                        System.out.println("   NOT FOUND: " + name);
                        results.add(String.format("%-9s %4ds  %s", "SKIPPED", 0, name));
                        count += 2;
                        continue;
                    }
                    System.out.println("\n########## " + name + "   (original value: " + original + ") ##########");

                    if (zero) {
                        originalFee = getCurrent("Registration Fee");
                        changeSetting("Registration Fee", "0");
                    }
                } catch (Exception e) {
                    System.out.println("   ERROR reading " + name + ": " + shortMsg(e));
                    results.add(String.format("%-9s %4ds  %s   (%s)", "ERROR", 0, name, shortMsg(e)));
                    count += 2;
                    if (isDead(e)) { stopAll = true; break; }
                    recover();
                    continue;
                }

                // ---------- test value 1, then value 2 ----------
                for (int state = 1; state <= 2 && !stopAll; state++) {

                    count++;
                    long t0 = System.currentTimeMillis();
                    String title = name + " = " + s[state];
                    System.out.println("\n---- [" + count + "/" + total + "] " + title + " ----");

                    String status;
                    try {
                        openRegistrationSection();                  // fresh page, so old notifications are gone

                        if (!changeSetting(name, s[state])) {
                            status = "SKIPPED";
                        } else {
                            clearNotifications();
                            try {
                                String note = registerPatient(name, s[state]);
                                status = "DONE";
                                title = title + "   [" + note + "]";
                            } catch (Exception e) {
                                status = "REG FAIL";
                                title = title + "   (" + shortMsg(e).replace("\n", " ") + ")";
                                System.out.println("   REGISTER FAILED: " + shortMsg(e));
                                if (isDead(e)) stopAll = true;
                            }
                        }
                    } catch (Exception e) {
                        status = "ERROR";
                        title = title + "   (" + shortMsg(e) + ")";
                        System.out.println("   ERROR: " + shortMsg(e));
                        if (isDead(e)) stopAll = true; else recover();
                    }

                    long secs = (System.currentTimeMillis() - t0) / 1000;
                    System.out.println("   TIME TAKEN: " + secs + " sec   (running total: "
                            + (System.currentTimeMillis() - runStart) / 60000 + " min)");
                    results.add(String.format("%-9s %4ds  %s", status, secs, title));
                }
                if (stopAll) break;

                // ---------- put everything back the way it was ----------
                try {
                    openRegistrationSection();
                    String now = getCurrent(name);
                    if (now != null && !now.equals(original)) {
                        changeSetting(name, original);
                    }
                    System.out.println("   RESTORED: " + name + " -> " + original);

                    if (zero && originalFee != null) {
                        openRegistrationSection();
                        changeSetting("Registration Fee", originalFee);
                        System.out.println("   RESTORED: Registration Fee -> " + originalFee);
                    }
                } catch (Exception e) {
                    System.out.println("   COULD NOT RESTORE " + name + " (was " + original + "): " + shortMsg(e));
                    results.add(String.format("%-9s %4ds  %s   (was %s)", "NOT RESTORED", 0, name, original));
                    if (isDead(e)) { stopAll = true; break; }
                    recover();
                }
            }

        } catch (Exception e) {
            System.out.println("STOPPED: " + shortMsg(e));
        }

        if (stopAll) {
            System.out.println("\n*** The browser was closed or crashed, so the run stopped here. ***");
        }

        long totalSec = (System.currentTimeMillis() - runStart) / 1000;
        int done = 0, failed = 0;
        for (String r : results) {
            if (r.startsWith("DONE")) done++;
            else if (r.startsWith("REG FAIL") || r.startsWith("ERROR") || r.startsWith("NOT RESTORED")) failed++;
        }

        System.out.println("\n================ SUMMARY ================");
        for (String r : results) System.out.println(r);
        System.out.println("DONE: " + done + "   FAILED: " + failed);
        System.out.println("TOTAL TIME: " + totalSec / 60 + " min " + totalSec % 60 + " sec");
        System.out.println("=========================================");

        try {
            Files.write(Paths.get("run_summary.txt"), results);
            System.out.println("Summary also saved in run_summary.txt (in your project folder)");
        } catch (Exception ignored) { }

        if (!stopAll) {
            System.out.println("Press Enter in the Console to close the browser.");
            System.in.read();
        }
        try { driver.quit(); } catch (Exception ignored) { }
    }

    // ---------------- Sequence no. generation for visit id: always Default ----------------
    static void ensureSequenceDefault() throws Exception {
        String name = "Sequence no. generation for visit id";

        openRegistrationSection();
        String id = findSettingId(name);
        if (id == null) {
            System.out.println("   NOT FOUND: " + name);
            return;
        }

        WebElement el = driver.findElement(By.id(id));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        Select sel = new Select(el);

        String current = sel.getFirstSelectedOption().getText().trim();
        if (current.equals("Default")) {
            System.out.println("   " + name + " is already Default");
            return;
        }

        sel.selectByIndex(0);                                       // the first option is the real Default (the list repeats its options)
        if (!sel.getFirstSelectedOption().getText().trim().equals("Default")) {
            sel.selectByVisibleText("Default");
        }
        acceptAlertIfPresent();
        Thread.sleep(1500);

        // reload and check that it was saved
        openRegistrationSection();
        String after = getCurrent(name);
        System.out.println("   " + name + ": " + current + " -> " + after
                + (("Default".equals(after)) ? "  (saved)" : "  (NOT SAVED, check it by hand)"));
        results.add(String.format("%-9s %4ds  %s -> %s", "SETUP", 0, name, after));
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

    static boolean isDead(Exception e) {
        String m = String.valueOf(e.getMessage()).toLowerCase();
        return m.contains("invalid session id") || m.contains("no such window")
                || m.contains("not reachable") || m.contains("disconnected")
                || m.contains("target window already closed");
    }

    // opens a page; clears the "Leave site?" prompt that a half-filled form can raise
    static void go(String url) {
        try {
            js.executeScript("window.onbeforeunload=null; if (window.jQuery) { jQuery(window).off('beforeunload'); }");
        } catch (Exception ignored) { }
        try {
            driver.get(url);
        } catch (UnhandledAlertException e) {
            quickAlert();
            driver.get(url);
        }
    }

    static void recover() {
        quickAlert();
        try { go(BASE + "emr"); } catch (Exception ignored) { }
    }

    // removes toast / popup notifications that are left on the page
    static void clearNotifications() {
        try {
            js.executeScript("document.querySelectorAll("
                    + "'.toast, .toast-container, #toast-container, .toastr, .swal2-container, "
                    + ".noty_bar, .iziToast, .notification, .alert-dismissible'"
                    + ").forEach(function(e){ e.remove(); });");
        } catch (Exception ignored) { }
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

    // sets a value with JavaScript (works for read-only boxes) and fires the events the page listens for
    static void jsSet(WebElement e, String v) {
        js.executeScript(
            "var e=arguments[0], v=arguments[1];" +
            "var proto=(e.tagName==='TEXTAREA')?HTMLTextAreaElement.prototype:HTMLInputElement.prototype;" +
            "Object.getOwnPropertyDescriptor(proto,'value').set.call(e,v);" +
            "['input','change','blur'].forEach(function(n){ e.dispatchEvent(new Event(n,{bubbles:true})); });",
            e, v);
    }

    // types in a field; if the keyboard cannot type into it (read-only), sets it with JavaScript and says so
    static void setValue(String id, String text) {
        List<WebElement> l = driver.findElements(By.id(id));
        if (l.isEmpty() || !l.get(0).isDisplayed()) {
            System.out.println("   field not shown: " + id);
            return;
        }
        WebElement e = l.get(0);
        if (!e.isEnabled()) {
            System.out.println("   field disabled, skipped: " + id);
            return;
        }
        try {
            e.clear();
            e.sendKeys(text);
        } catch (Exception ex) {
            System.out.println("   '" + id + "' can't be typed into (" + shortMsg(ex) + "), setting it with JavaScript");
            jsSet(e, text);
        }
    }

    // gives a new 10 digit mobile number every time, and never repeats (even in a later run)
    static String nextMobile() {
        long timeBase = 6_000_000_000L + (System.currentTimeMillis() / 1000 % 3_999_999_999L);

        long fromFile = 0;
        try {
            fromFile = Long.parseLong(new String(Files.readAllBytes(Paths.get("last_mobile.txt"))).trim());
        } catch (Exception ignored) { }

        long next = Math.max(Math.max(timeBase, fromFile + 1), lastMobile + 1);
        lastMobile = next;

        try {
            Files.write(Paths.get("last_mobile.txt"), String.valueOf(next).getBytes());
        } catch (Exception ignored) { }

        return String.valueOf(next);
    }

    // visible error / validation / notification texts on the page
    static String visibleMessages() {
        Object r = js.executeScript(
            "var out=[];" +
            "document.querySelectorAll('.error,.text-danger,.invalid-feedback,.field-error,.help-block,label.error,"
            + ".toast-message,.toast-body,.swal2-html-container,.alert-danger,.alert-warning').forEach(function(e){" +
            "  if (e.offsetParent===null) return;" +
            "  var t=(e.innerText||'').trim().replace(/\\s+/g,' ');" +
            "  if (t && t!=='*' && out.indexOf(t)<0) out.push(t.substring(0,120));" +
            "});" +
            "return out.join(' | ');");
        return r == null ? "" : r.toString();
    }

    // ---------------- Login (outlet is a normal dropdown now) ----------------
    static void login() throws Exception {
        driver.get(BASE + "emr");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("exampleInputEmail2"))).sendKeys("admin");
        driver.findElement(By.name("password")).sendKeys("123");

        new Select(wait.until(ExpectedConditions.presenceOfElementLocated(By.id("outlet"))))
                .selectByVisibleText("Casuality");
        Thread.sleep(1000);
        System.out.println("   Outlet: " + new Select(driver.findElement(By.id("outlet"))).getFirstSelectedOption().getText());

        WebElement signIn = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//form[@id='loginForm']//button[normalize-space()='Sign In']")));
        js.executeScript("arguments[0].click();", signIn);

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
        go(BASE + "SettingsMaster/index");

        WebElement reg = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//button[contains(@class,'accordion-button')][.//span[normalize-space()='Registration']]")));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", reg);

        if ("false".equals(reg.getAttribute("aria-expanded"))) {
            js.executeScript("arguments[0].click();", reg);
        }
        Thread.sleep(1000);
    }

    // finds the id of a setting from its label text (null if the setting is not on the page)
    static String findSettingId(String name) {
        List<WebElement> labels = driver.findElements(By.xpath("//label[@title='" + name + "' or @title='" + name + " ?']"));
        if (labels.isEmpty()) {
            labels = driver.findElements(By.xpath("//label[contains(@title,'" + name + "')]"));
        }
        if (labels.isEmpty()) return null;
        if (labels.size() > 1) {
            System.out.println("   " + labels.size() + " labels match '" + name + "', using the first");
        }
        String id = labels.get(0).getAttribute("for");
        return (id == null || id.isEmpty()) ? null : id;
    }

    // current value of a setting: ON/OFF for a slider, the selected text for a dropdown, the typed value for a box
    static String getCurrent(String name) {
        String id = findSettingId(name);
        if (id == null) return null;

        WebElement el = driver.findElement(By.id(id));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);

        if ("checkbox".equals(el.getAttribute("type"))) return el.isSelected() ? "ON" : "OFF";
        if ("select".equals(el.getTagName())) return new Select(el).getFirstSelectedOption().getText().trim();

        String v = el.getAttribute("value");
        return v == null ? "" : v;
    }

    static boolean changeSetting(String name, String value) throws Exception {

        String id = findSettingId(name);
        if (id == null) {
            System.out.println("   NOT FOUND: " + name);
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
        String mobile = nextMobile();

        go(BASE + "emr");
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("registerNewPatientBtn")));
        js.executeScript("arguments[0].click();", btn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first_name")));
        pause();

        setValue("first_name", patientName);  pause();
        setValue("age_year", "30");           pause();

        // special check for the mobile max length setting
        if (name.contains("Mobile number max length")) {
            setValue("mobile_no", "353322434535999");               // 15 digits
            int len = driver.findElement(By.id("mobile_no")).getAttribute("value").length();
            int max = Integer.parseInt(value);
            System.out.println("   Mobile length accepted: " + len + " (max " + max + ") -> "
                    + (len <= max ? "PASS" : "FAIL"));
        }
        setValue("mobile_no", mobile);        pause();

        resolveStartDoctor();

        boolean tokenField = !driver.findElements(By.id("c_token")).isEmpty()
                && driver.findElement(By.id("c_token")).isDisplayed();
        String usedToken = "auto";
        boolean registered = false;

        for (int d = 0; d < 3 && !registered; d++) {

            selectDoctorByIndex(doctorIdx);
            pause();

            if (!tokenField) {                                      // e.g. Auto Token Generation is ON
                fillMandatory();
                String err = submit();
                if (err != null) throw new Exception("not registered: " + err);
                registered = true;
                break;
            }

            while (tokenPos < DIGITS.length && !registered) {
                ensureDoctor(doctorIdx);                            // selects again only if the page reset it
                String tk = String.valueOf(DIGITS[tokenPos]);
                enterToken(tk);

                if (tokenTaken()) {
                    System.out.println("   token " + tk + " already taken, trying the next one");
                    tokenPos++;
                    continue;
                }

                fillMandatory();                                    // every other mandatory (*) field
                String err = submit();

                if (err == null) {
                    usedToken = tk;
                    registered = true;
                } else if (err.toLowerCase().contains("already taken")) {
                    System.out.println("   token " + tk + " rejected at Register, trying the next one");
                    tokenPos++;
                } else {
                    throw new Exception("not registered: " + err);
                }
            }

            if (!registered) {                                      // all 10 digits used for this doctor
                System.out.println("   all tokens used for doctor " + doctorIdx + ", moving to the next doctor");
                doctorIdx++;
                tokenPos = 0;
            }
        }
        if (!registered) throw new Exception("no free token found");

        if (tokenField) {
            tokenPos++;
            if (tokenPos >= DIGITS.length) { doctorIdx++; tokenPos = 0; }
        }

        System.out.println("   Registered " + patientName + " | mobile " + mobile + " | doctor #" + doctorIdx
                + " | token " + usedToken + " | " + driver.getCurrentUrl());

        if (name.contains("Zero")) {
            boolean billPage = driver.getCurrentUrl().toLowerCase().contains("bill");
            boolean messageShown = !visibleMessages().isEmpty();
            System.out.println("   ZERO CHECK | " + name + " = " + value
                    + " | bill page opened: " + billPage
                    + " | message shown: " + messageShown
                    + "   (ON should open the bill, OFF should show a message)");
        }
        return patientName + ", " + mobile + ", token " + usedToken;
    }

    // fills every visible mandatory (*) field that is still empty, except the doctor and the token
    static void fillMandatory() {
        Object r = js.executeScript(
            "var out=[];" +
            "document.querySelectorAll('label[for]').forEach(function(lb){" +
            "  if (lb.textContent.indexOf('*')<0 || lb.offsetParent===null) return;" +
            "  var id=lb.getAttribute('for');" +
            "  if (id==='doctor_details' || id==='c_token') return;" +
            "  var el=document.getElementById(id);" +
            "  if (!el || el.disabled) return;" +
            "  var label=lb.textContent.replace('*','').trim();" +
            "  if (el.tagName==='SELECT') {" +
            "    var cur=el.selectedIndex>=0 ? el.options[el.selectedIndex] : null;" +
            "    if (cur && cur.value && cur.value!=='0' && cur.value!=='-1' && !/^select/i.test(cur.text.trim())) return;" +
            "    var pick=-1;" +
            "    for (var i=0;i<el.options.length;i++) {" +
            "      var o=el.options[i];" +
            "      if (!o.value || o.value==='0' || o.value==='-1' || o.disabled || /^select/i.test(o.text.trim())) continue;" +
            "      if (pick<0) pick=i;" +
            "      if (/gender/i.test(label) && /female/i.test(o.text)) { pick=i; break; }" +
            "    }" +
            "    if (pick<0) return;" +
            "    el.selectedIndex=pick;" +
            "    el.dispatchEvent(new Event('change',{bubbles:true}));" +
            "    var j=window.jQuery||window.$; if (j) { j(el).trigger('chosen:updated'); }" +
            "    out.push(label+' = '+el.options[pick].text.trim());" +
            "  } else if (el.type==='checkbox' || el.type==='radio' || el.type==='hidden') {" +
            "    return;" +
            "  } else {" +
            "    if (el.value && el.value.trim()!=='') return;" +
            "    var v='Test';" +
            "    if (el.type==='number') v='1';" +
            "    else if (el.type==='email') v='test@test.com';" +
            "    else if (el.type==='date') v='1995-01-01';" +
            "    else if (/date|birth/i.test(label)) v='01/01/1995';" +
            "    else if (/mobile|phone|contact/i.test(label)) v='9876543210';" +
            "    var proto=(el.tagName==='TEXTAREA')?HTMLTextAreaElement.prototype:HTMLInputElement.prototype;" +
            "    Object.getOwnPropertyDescriptor(proto,'value').set.call(el,v);" +
            "    ['input','change','blur'].forEach(function(n){ el.dispatchEvent(new Event(n,{bubbles:true})); });" +
            "    out.push(label+' = '+v);" +
            "  }" +
            "});" +
            "return out.join(' | ');");

        String s = r == null ? "" : r.toString();
        System.out.println("   Mandatory fields filled: " + (s.isEmpty() ? "nothing more needed" : s));
    }

    // clears the default 0 and types the token
    static void enterToken(String tk) {
        WebElement t = driver.findElement(By.id("c_token"));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", t);
        try {
            t.click();
            t.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            t.sendKeys(tk);
            t.sendKeys(Keys.TAB);                                   // leaving the box makes the page check it
        } catch (Exception ex) {
            System.out.println("   token box can't be typed into (" + shortMsg(ex) + "), setting it with JavaScript");
            jsSet(t, tk);
        }
        pause();
    }

    // clicks Register; returns null if it worked, or the error text if it did not
    static String submit() throws Exception {
        String urlBefore = driver.getCurrentUrl();

        WebElement register = driver.findElement(By.id("billing_float_checkin"));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", register);
        pause();
        js.executeScript("arguments[0].click();", register);

        Thread.sleep(2000);
        String alertText = quickAlert();
        Thread.sleep(2000);

        boolean formGone = driver.findElements(By.id("first_name")).isEmpty()
                || !driver.findElement(By.id("first_name")).isDisplayed();
        boolean urlChanged = !driver.getCurrentUrl().equals(urlBefore);

        if (formGone || urlChanged) {
            if (!alertText.isEmpty()) System.out.println("   Message after Register: " + alertText);
            return null;
        }

        String all = (alertText + " | " + visibleMessages()).replace("\n", " ").trim();
        if (all.equals("|")) all = "";
        return all.isEmpty() ? "form is still open after Register and no message was shown" : all;
    }

    // true if the page says the token is already taken (change the text below if the wording is different)
    static boolean tokenTaken() throws Exception {
        Thread.sleep(800);
        String a = quickAlert();
        boolean taken = (a + " " + visibleMessages()).toLowerCase().contains("already taken");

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
    static void waitDoctorsLoaded() {
        wait.until(d -> ((Long) js.executeScript(
                "return document.getElementById('doctor_details').options.length;")) > 1);
        wait.until(d -> (Boolean) js.executeScript(
                "var e=document.getElementById('dr_load_status'); return !e || e.offsetParent===null;"));
    }

    static void resolveStartDoctor() {
        if (doctorResolved || driver.findElements(By.id("doctor_details")).isEmpty()) return;

        waitDoctorsLoaded();
        Long pos = (Long) js.executeScript(
                "var s=document.getElementById('doctor_details');" +
                "for (var k=0; k<s.options.length; k++) { if (s.options[k].text.indexOf(arguments[0])>-1) return k; }" +
                "return -1;", START_DOCTOR);

        if (pos >= 1) {
            doctorIdx = pos.intValue();
            System.out.println("   Start doctor: " + START_DOCTOR + " (position " + doctorIdx + ")");
        } else {
            System.out.println("   Start doctor '" + START_DOCTOR + "' not found, using position " + doctorIdx);
        }
        doctorResolved = true;
    }

    // selects the doctor again only if the page changed it
    static void ensureDoctor(int idx) throws Exception {
        if (driver.findElements(By.id("doctor_details")).isEmpty()) return;
        long now = (Long) js.executeScript("return document.getElementById('doctor_details').selectedIndex;");
        if (now != idx) {
            System.out.println("   the page reset the doctor, selecting again");
            selectDoctorByIndex(idx);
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
                System.out.println("   Doctor click failed, using JS fallback: " + shortMsg(e));
                js.executeScript(
                    "var s = document.getElementById('doctor_details');" +
                    "s.selectedIndex = arguments[0];" +
                    "s.dispatchEvent(new Event('change', {bubbles:true}));" +
                    "var j = window.jQuery || window.$; if (j) { j('#doctor_details').trigger('chosen:updated'); }", idx);
            }

            Thread.sleep(2500);
            waitDoctorsLoaded();

            long now = (Long) js.executeScript("return document.getElementById('doctor_details').selectedIndex;");
            String hidden = (String) js.executeScript(
                    "var s=document.getElementById('doctor_details'); return s.options[s.selectedIndex].text.trim();");
            String shown = driver.findElement(By.cssSelector("#doctor_details_chosen a.chosen-single span")).getText().trim();

            System.out.println("   Doctor attempt " + attempt + " -> select: [" + hidden + "] | box: [" + shown + "]");

            if (now == idx && shown.equals(hidden)) break;
        }
    }
}