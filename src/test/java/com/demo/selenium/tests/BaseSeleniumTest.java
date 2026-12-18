package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public abstract class BaseSeleniumTest {
    protected static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");
    private static final String REPORT_DIR = "target/selenium-reports";
    private static final String SCREENSHOT_DIR = REPORT_DIR + "/screenshots";

    private static Tomcat embeddedTomcat;
    private static ExtentReports extentReports;

    protected WebDriver driver;
    private ExtentTest currentTest;

    @RegisterExtension
    final AfterTestExecutionCallback reportCallback = new AfterTestExecutionCallback() {
        @Override
        public void afterTestExecution(ExtensionContext context) {
            if (currentTest == null || driver == null) {
                return;
            }
            String testName = context.getRequiredTestMethod().getName();
            String screenshotRelPath = captureScreenshot(testName);
            if (context.getExecutionException().isPresent()) {
                currentTest.fail(context.getExecutionException().get());
            } else {
                currentTest.pass("Test passed");
            }
            if (screenshotRelPath != null) {
                currentTest.addScreenCaptureFromPath(screenshotRelPath);
            }
        }
    };

    @BeforeAll
    static void initSuite() throws Exception {
        Files.createDirectories(Path.of(SCREENSHOT_DIR));
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_DIR + "/extent-report.html");
        spark.config().setDocumentTitle("EV Bike Mini - Selenium Test Report");
        spark.config().setReportName("Selenium E2E UI Tests");
        extentReports = new ExtentReports();
        extentReports.attachReporter(spark);

        if (!isServerRunning(BASE_URL + "/login")) {
            embeddedTomcat = AppServer.createAndStart(8080);
        }
    }

    @AfterAll
    static void tearDownSuite() throws Exception {
        if (extentReports != null) {
            extentReports.flush();
        }
        if (embeddedTomcat != null) {
            embeddedTomcat.stop();
            embeddedTomcat.destroy();
        }
    }

    @BeforeEach
    void setUpBrowser(TestInfo testInfo) {
        currentTest = extentReports.createTest(testInfo.getDisplayName());
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"))
                || "true".equalsIgnoreCase(System.getenv("CI"));
        String browser = System.getProperty("browser", "chrome");
        if ("edge".equalsIgnoreCase(browser)) {
            driver = createEdgeDriver(headless);
        } else {
            driver = createChromeDriver(headless);
        }
    }

    private WebDriver createChromeDriver(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,800");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        return new ChromeDriver(options);
    }

    private WebDriver createEdgeDriver(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,800");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        return new EdgeDriver(options);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    private String captureScreenshot(String fileName) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = Path.of(SCREENSHOT_DIR, fileName + ".png");
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return "screenshots/" + fileName + ".png";
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static boolean isServerRunning(String urlStr) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(urlStr).toURL().openConnection();
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            conn.setRequestMethod("GET");
            return conn.getResponseCode() >= 200 && conn.getResponseCode() < 500;
        } catch (IOException e) {
            return false;
        }
    }
}
