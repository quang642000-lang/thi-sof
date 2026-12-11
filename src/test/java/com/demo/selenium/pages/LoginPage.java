package com.demo.selenium.pages;

import com.demo.selenium.utils.SlowMo;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("btn-login");
    private final By errorMessage = By.id("error-msg");
    private final By successMessage = By.id("success-msg");
    private final By registerLink = By.id("link-register");
    private final By loginForm = By.id("login-form");

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(loginForm));
        SlowMo.pause();
    }

    public void login(String username, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput)).clear();
        driver.findElement(usernameInput).sendKeys(username);
        driver.findElement(passwordInput).clear();
        driver.findElement(passwordInput).sendKeys(password);
        SlowMo.pause();
        driver.findElement(loginButton).click();
        SlowMo.pause();
    }

    public boolean isAtLoginPage() {
        return !driver.findElements(loginForm).isEmpty() && driver.getCurrentUrl().contains("/login");
    }

    private void waitForAlertIfPresent() {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(errorMessage),
                    ExpectedConditions.visibilityOfElementLocated(successMessage)
            ));
        } catch (TimeoutException ignored) {
        }
    }

    public boolean hasErrorMessage() {
        waitForAlertIfPresent();
        return !driver.findElements(errorMessage).isEmpty();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText();
    }

    public boolean hasSuccessMessage() {
        waitForAlertIfPresent();
        return !driver.findElements(successMessage).isEmpty();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).getText();
    }

    public void clickRegisterLink() {
        driver.findElement(registerLink).click();
    }
}
