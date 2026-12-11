package com.demo.selenium.pages;

import com.demo.selenium.utils.SlowMo;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class BooksPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By errorMessage = By.id("error-msg");
    private final By successMessage = By.id("success-msg");

    private final By bookIdHidden = By.id("book-id");
    private final By codeInput = By.id("code");
    private final By titleInput = By.id("title");
    private final By priceInput = By.id("price");
    private final By copiesInput = By.id("copies");
    private final By categoryInput = By.id("category");
    private final By saveButton = By.id("btn-save");
    private final By resetButton = By.id("btn-reset");

    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By bookTable = By.id("book-table");
    private final By bookRows = By.cssSelector("#book-table tbody tr");

    public BooksPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/books");
    }

    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(bookTable));
        wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser));
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public void logout() {
        SlowMo.pause();
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
    }

    public void createBook(String code, String title, String price, String copies, String category) {
        waitUntilLoaded();
        driver.findElement(resetButton).click();
        driver.findElement(codeInput).sendKeys(code);
        driver.findElement(titleInput).sendKeys(title);
        driver.findElement(priceInput).sendKeys(price);
        driver.findElement(copiesInput).sendKeys(copies);
        driver.findElement(categoryInput).sendKeys(category);
        SlowMo.pause();
        driver.findElement(saveButton).click();
        SlowMo.pause();
    }

    public void clickEditByCode(String code) {
        By editBtn = By.cssSelector("tr[data-book-code='" + code + "'] button[id^='btn-edit-']");
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
        wait.until(d -> {
            String val = d.findElement(bookIdHidden).getAttribute("value");
            return val != null && !val.isEmpty();
        });
        SlowMo.pause();
    }

    public void updateTitleAndPriceAndSave(String newTitle, String newPrice) {
        WebElement titleEl = driver.findElement(titleInput);
        titleEl.clear();
        titleEl.sendKeys(newTitle);

        WebElement priceEl = driver.findElement(priceInput);
        priceEl.clear();
        priceEl.sendKeys(newPrice);

        SlowMo.pause();
        driver.findElement(saveButton).click();
        SlowMo.pause();
    }

    public void deleteBookByCode(String code) {
        By deleteBtn = By.cssSelector("tr[data-book-code='" + code + "'] button[id^='btn-delete-']");
        SlowMo.pause();
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
        SlowMo.pause();
    }

    public void search(String keyword) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        if (keyword != null && !keyword.isEmpty()) {
            input.sendKeys(keyword);
        }
        SlowMo.pause();
        driver.findElement(searchButton).click();
        waitUntilLoaded();
        SlowMo.pause();
    }

    public boolean hasBookCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-book-code='" + code + "']")).isEmpty();
    }

    public String getTitleByCode(String code) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("tr[data-book-code='" + code + "']")));
        List<WebElement> cells = row.findElements(By.tagName("td"));
        return cells.get(2).getText();
    }

    public int getRowCount() {
        return driver.findElements(bookRows).size();
    }

    private void waitForAlertIfPresent() {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(successMessage),
                    ExpectedConditions.visibilityOfElementLocated(errorMessage)
            ));
        } catch (TimeoutException ignored) {
        }
    }

    public boolean hasSuccessMessage() {
        waitForAlertIfPresent();
        return !driver.findElements(successMessage).isEmpty();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).getText();
    }

    public boolean hasErrorMessage() {
        waitForAlertIfPresent();
        return !driver.findElements(errorMessage).isEmpty();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText();
    }
}
