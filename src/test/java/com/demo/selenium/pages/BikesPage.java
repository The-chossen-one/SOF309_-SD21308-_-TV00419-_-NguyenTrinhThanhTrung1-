package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class BikesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By hourlyRateInput = By.id("hourlyRate");
    private final By batteryLevelInput = By.id("batteryLevel");
    private final By stationInput = By.id("station");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By successMsg = By.id("success-msg");
    private final By errorMsg = By.id("error-msg");
    private final By tableRows = By.cssSelector("#bike-table tbody tr");

    public BikesPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public void createBike(String code, String name, String hourlyRate, String batteryLevel, String station) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(codeInput));
        driver.findElement(codeInput).clear();
        driver.findElement(codeInput).sendKeys(code);
        driver.findElement(nameInput).clear();
        driver.findElement(nameInput).sendKeys(name);
        driver.findElement(hourlyRateInput).clear();
        driver.findElement(hourlyRateInput).sendKeys(hourlyRate);
        driver.findElement(batteryLevelInput).clear();
        driver.findElement(batteryLevelInput).sendKeys(batteryLevel);
        driver.findElement(stationInput).clear();
        driver.findElement(stationInput).sendKeys(station);
        driver.findElement(saveButton).click();
    }

    public void search(String keyword) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        driver.findElement(searchInput).clear();
        driver.findElement(searchInput).sendKeys(keyword);
        driver.findElement(searchButton).click();
    }

    public void clickEditByCode(String code) {
        By editBtn = By.cssSelector("tr[data-bike-code='" + code + "'] button.btn-edit");
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
    }

    public void updateNameAndSave(String newName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
        driver.findElement(nameInput).clear();
        driver.findElement(nameInput).sendKeys(newName);
        driver.findElement(saveButton).click();
    }

    public void clickDeleteByCode(String code) {
        By deleteBtn = By.cssSelector("tr[data-bike-code='" + code + "'] button.btn-danger");
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
    }

    public boolean hasBikeCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-bike-code='" + code + "']")).isEmpty();
    }

    public String getBikeRowText(String code) {
        By row = By.cssSelector("tr[data-bike-code='" + code + "']");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(row)).getText();
    }

    public int getRowCount() {
        List<WebElement> rows = driver.findElements(tableRows);
        return rows.size();
    }

    public boolean isSuccessMessageVisible() {
        return !driver.findElements(successMsg).isEmpty();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText();
    }

    public String getErrorMessageIfPresent() {
        List<WebElement> errors = driver.findElements(errorMsg);
        return errors.isEmpty() ? "" : errors.get(0).getText();
    }
}
