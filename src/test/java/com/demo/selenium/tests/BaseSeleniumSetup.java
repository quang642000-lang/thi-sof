package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.demo.AppServer;
import com.demo.selenium.utils.SeleniumReportHelper;
import com.demo.selenium.utils.SlowMo;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

public class BaseSeleniumSetup {

    private static final AtomicInteger SEQUENCE = new AtomicInteger(1);
    private static Tomcat embeddedTomcat;
    private static boolean startedByTest = false;
    protected static String baseUrl;

    protected WebDriver driver;
    protected WebDriverWait wait;
    private ExtentTest currentExtentTest;

    @RegisterExtension
    final ReportingExtension reportingExtension = new ReportingExtension();

    @BeforeAll
    static void startServerIfNeeded() throws Exception {
        String configuredUrl = System.getProperty("baseUrl",
                System.getenv().getOrDefault("BASE_URL", "http://localhost:8080"));
        baseUrl = configuredUrl.endsWith("/")
                ? configuredUrl.substring(0, configuredUrl.length() - 1)
                : configuredUrl;

        URI uri = URI.create(baseUrl);
        String host = uri.getHost() != null ? uri.getHost() : "localhost";
        int port = uri.getPort() > 0 ? uri.getPort() : 8080;

        if (!isPortOpen(host, port)) {
            embeddedTomcat = AppServer.createAndStart(port);
            startedByTest = true;
        }
    }

    @AfterAll
    static void tearDownSuite() throws Exception {
        SeleniumReportHelper.flush();
        if (startedByTest && embeddedTomcat != null) {
            embeddedTomcat.stop();
            embeddedTomcat.destroy();
            embeddedTomcat = null;
            startedByTest = false;
        }
    }

    @BeforeEach
    void initBrowser() {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless",
                System.getenv().getOrDefault("HEADLESS",
                        System.getenv().getOrDefault("CI", "false"))));
        if (headless) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        options.addArguments("--window-size=1440,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void quitBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    protected static String uniqueUsername() {
        long suffix = (System.currentTimeMillis() % 1_000_000L);
        return "u" + suffix + "_" + SEQUENCE.getAndIncrement();
    }

    protected static String uniqueBookCode() {
        long sixDigits = (System.currentTimeMillis() + SEQUENCE.getAndIncrement() * 17L) % 1_000_000L;
        return String.format("BK-%06d", Math.abs(sixDigits));
    }

    private static boolean isPortOpen(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 1000);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private class ReportingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {
        @Override
        public void beforeTestExecution(ExtensionContext context) {
            String className = context.getRequiredTestClass().getSimpleName();
            String methodName = context.getRequiredTestMethod().getName();
            currentExtentTest = SeleniumReportHelper.createTest(
                    className + "." + methodName,
                    context.getDisplayName()
            );
        }

        @Override
        public void afterTestExecution(ExtensionContext context) {
            if (currentExtentTest == null) {
                return;
            }
            String methodName = context.getRequiredTestMethod().getName();
            String screenshotPath = SeleniumReportHelper.captureScreenshot(driver, methodName);
            Throwable failure = context.getExecutionException().orElse(null);

            if (failure != null) {
                if (screenshotPath != null) {
                    currentExtentTest.fail(failure,
                            MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                } else {
                    currentExtentTest.fail(failure);
                }
            } else {
                if (screenshotPath != null) {
                    currentExtentTest.log(Status.PASS, "Test PASSED",
                            MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                } else {
                    currentExtentTest.log(Status.PASS, "Test PASSED");
                }
            }
            SlowMo.pause(2);
        }
    }
}
