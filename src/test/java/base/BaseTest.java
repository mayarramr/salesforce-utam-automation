package base;

import java.time.Duration;
import java.util.Map;
import java.util.ResourceBundle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import utam.core.framework.consumer.UtamLoader;
import utam.core.framework.consumer.UtamLoaderConfig;
import utam.core.framework.consumer.UtamLoaderConfigImpl;
import utam.core.framework.consumer.UtamLoaderImpl;
import utam.login.pageobjects.PasswordPage;
import utam.login.pageobjects.UsernamePage;
import utam.login.pageobjects.VerifyCodePage;

public abstract class BaseTest {

    protected WebDriver driver;   // controls Chrome
    protected UtamLoader loader;  // loads UTAM page objects

    @BeforeClass // runs once, before the tests
    public void setUp() {
        // Block Chrome's notification popup (2 = block)
        ChromeOptions options = new ChromeOptions();
        options.setBrowserVersion("157"); // Chrome 158+ breaks UTAM in Salesforce's shadow DOM
        options.setExperimentalOption("prefs",
                Map.of("profile.default_content_setting_values.notifications", 2));

        driver = new ChromeDriver(options);   // open Chrome
        driver.manage().window().maximize();  // full-size window

        UtamLoaderConfig config = new UtamLoaderConfigImpl("loader.config.json"); // read the settings
        config.setExplicitTimeout(Duration.ofSeconds(60)); // wait up to 60s for a page
        config.setImplicitTimeout(Duration.ZERO);          // no hidden waiting on each search
        loader = new UtamLoaderImpl(config, driver);       // connect UTAM to Chrome

        login();
    }

    private void login() {
        ResourceBundle env = ResourceBundle.getBundle("env"); // read env.properties
        driver.get(env.getString("dev.url"));                 // open the login page

        submitUsername(env.getString("dev.username"));
        loader.load(PasswordPage.class).submitPassword(env.getString("dev.password"));

        // Next is either the code page or Lightning
        waitUpTo(60).until(d -> isLightning() || isCodePage());
        if (isCodePage()) {
            waitForCodeAndVerify();
        }
        waitUpTo(180).until(d -> isLightning()); // login finished
    }

    // Submits the username, and tries again if the password step doesn't appear
    private void submitUsername(String username) {
        waitUpTo(60).ignoring(TimeoutException.class).until(d -> {
            loader.load(UsernamePage.class).submitUsername(username);
            return waitUpTo(10).until(x -> loader.getDocument().containsObject(PasswordPage.class));
        });
    }

    // Waits until you type 6 digits, then clicks Verify
    private void waitForCodeAndVerify() {
        VerifyCodePage codePage = loader.load(VerifyCodePage.class);
        waitUpTo(180).until(d -> codePage.getCodeInput().getValue().trim().matches("\\d{6}"));
        codePage.getVerifyButton().click();
    }

    // Is the code page open?
    private boolean isCodePage() {
        return loader.getDocument().containsObject(VerifyCodePage.class);
    }

    // Are we inside Salesforce?
    private boolean isLightning() {
        return driver.getCurrentUrl().contains("/lightning/");
    }

    // Shortcut for "wait up to this many seconds"
    private WebDriverWait waitUpTo(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    //    @AfterClass(alwaysRun = true) // runs at the end, even if a test failed
    //    public void tearDown() {
    //        if (driver != null) driver.quit(); // close Chrome
    //    }
}