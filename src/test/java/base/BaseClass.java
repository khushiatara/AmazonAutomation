package base;

// Manages browser driver setup automatically
import io.github.bonigarcia.wdm.WebDriverManager;

// Selenium core classes
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.*;

// TestNG annotations and result handling
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;

// Java utility classes
import java.io.File;
import java.io.FileInputStream;
import java.time.Duration;
import java.util.Properties;

public class BaseClass {

    // WebDriver reference
    public WebDriver driver;

    // Property file object
    public Properties prop;

    // Load browser and URL details from config file
    public void loadConfig() throws Exception {
        prop = new Properties();
        FileInputStream fis =
                new FileInputStream("src/test/resources/config.properties");
        prop.load(fis);
    }

    // Launch browser based on configuration value
    public void openBrowser() {

        String browser = prop.getProperty("browser");

        if (browser.equalsIgnoreCase("firefox")) {
            driver = new FirefoxDriver();
        } else {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
        }
    }

    // Open application URL and maximize browser
    public void openUrl() {
        driver.manage().window().maximize();
        driver.get(prop.getProperty("url"));
    }

    // Complete browser launch process
    public void launchBrowser() throws Exception {
        loadConfig();
        openBrowser();
        openUrl();
        System.out.println("Browser launched successfully");
    }

    // Wait until search results are visible
    public void waitForResults() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(15));

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("search")));
    }

    // Wait until Amazon loading spinner disappears
    public void waitForLoaderToDisappear() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(15));

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.a-spinner-wrapper")));
    }

    // Capture screenshot after page load
    public void takeScreenshot(String name) {

        try {
            waitForResults();
            waitForLoaderToDisappear();

            TakesScreenshot ts = (TakesScreenshot) driver;
            File src = ts.getScreenshotAs(OutputType.FILE);
            File dest = new File("screenshots/" + name + ".png");

            FileHandler.copy(src, dest);
            System.out.println("Screenshot captured");

        } catch (Exception e) {
            System.out.println("Screenshot failed");
        }
    }

    // Close browser after every test execution
    @AfterMethod
    public void closeBrowser(ITestResult result) {

        if (driver != null) {

            String testName =
                    result.getMethod().getMethodName();

            if (result.getStatus() == ITestResult.FAILURE) {
                takeScreenshot(testName + "_FAIL");
            } else {
                takeScreenshot(testName + "_PASS");
            }

            driver.quit();
            System.out.println("Browser closed");
        }
    }
}