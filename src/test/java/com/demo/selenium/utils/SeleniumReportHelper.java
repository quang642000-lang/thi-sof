package com.demo.selenium.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class SeleniumReportHelper {

    private static final String REPORT_PATH = "target/reports/selenium-extent-report.html";
    private static final String SCREENSHOT_DIR = "target/reports/screenshots";
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private static ExtentReports extent;

    private SeleniumReportHelper() {
    }

    public static synchronized ExtentReports getExtent() {
        if (extent == null) {
            File reportDir = new File("target/reports");
            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setDocumentTitle("Library Mini — Selenium E2E Report");
            spark.config().setReportName("SOF309 Selenium WebDriver POM Suite");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Suite", "Selenium WebDriver POM");
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }
        return extent;
    }

    public static ExtentTest createTest(String testName, String description) {
        return getExtent().createTest(testName, description);
    }

    public static String captureScreenshot(WebDriver driver, String name) {
        if (driver == null) {
            return null;
        }
        try {
            File dir = new File(SCREENSHOT_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String safeName = name.replaceAll("[^a-zA-Z0-9_-]", "_");
            String fileName = safeName + "_" + LocalDateTime.now().format(TS_FORMAT) + ".png";
            Path target = Path.of(SCREENSHOT_DIR, fileName);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            return "screenshots/" + fileName;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
