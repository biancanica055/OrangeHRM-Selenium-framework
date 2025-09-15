package com.orangehrm.pages;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.base.BaseClass;
import io.reactivex.rxjava3.internal.operators.parallel.ParallelRunOn;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import javax.swing.*;
import java.io.IOException;

public class HomePage {
    private ActionDriver actionDriver;
    private By adminTab = By.xpath("//span[text()='Admin']");
    private By userIdButton = By.className("oxd-userdropdown-name");
    private By logoutButton = By.xpath("//a[text()='Logout']");
    private By orangeHRMLogo = By.xpath("//div[@class='oxd-brand-banner']//img");
    private By pimTab = By.xpath("//span[text()='PIM']");
    private By employeeSearch = By.xpath("//label[text()='Employee Name']/parent::div/following-sibling::div/div/div/input");
    private By searchButton = By.xpath("//button[@type='submit']");
    private By emplFirstAndMiddleName = By.xpath("//div[@class='oxd-table-card']/div/div[3]");
    private By emplLastName = By.xpath("//div[@class='oxd-table-card']/div/div[4]");
//    private By userRoleDropdown = By.xpath("//label[text()='User Role']/../following-sibling::div//div[contains(@class,'oxd-select-text')]");

    //Initialize the ActionDriver obj by passing WebDriver instance
    /*public HomePage(WebDriver driver) {
        this.actionDriver = new ActionDriver(driver);
    }*/

    public HomePage(WebDriver driver) {
        this.actionDriver = BaseClass.getActionDriver();

    }

    //Is admin tab visible?
    public boolean isAdminTabVisible() throws IOException {
        return actionDriver.isDisplayed(adminTab);
    }

    public boolean verifyOrangeHRMLogo() throws IOException {
        return actionDriver.isDisplayed(orangeHRMLogo);
    }

    //Method to Navigate to PIM tab
    public void clickOnPIM() throws IOException {
        actionDriver.click(pimTab);
    }

    // Wait for employee name to be fully populated
    public void waitForEmployeeNameToBePopulated() {
        actionDriver.waitForTextToBePopulated(emplFirstAndMiddleName, 10);
    }

    // Refactored verify method for first + middle name
    public boolean verifyEmployeeFirstAndMiddleName(String expected) {
        String actual = actionDriver.getText(emplFirstAndMiddleName, 10);

        System.out.println("DB expected raw: >" + expected + "<");
        System.out.println("UI actual raw:   >" + actual + "<");

        String normalizedExpected = normalizeString(expected);
        String normalizedActual = normalizeString(actual);

        System.out.println("Normalized expected: >" + normalizedExpected + "<");
        System.out.println("Normalized actual:   >" + normalizedActual + "<");

        return normalizedActual.equalsIgnoreCase(normalizedExpected);
    }

    // Normalize string utility
    private String normalizeString(String str) {
        if (str == null) return "";
        return str.trim()
                .replaceAll("\\s+", " ")          // multiple spaces -> single space
                .replace("\u00A0", " ")           // non-breaking spaces
                .replaceAll("[\\u200B-\\u200D]", ""); // zero-width chars
    }

    // Refactored employee search with wait
    public void employeeSearch(String value) throws IOException {
        actionDriver.enterText(employeeSearch, value);
        actionDriver.click(searchButton);
        waitForEmployeeNameToBePopulated();
        actionDriver.scrollToElement(emplFirstAndMiddleName);
    }

    // Refactored method to get full first+middle name from DB safely
    public static String buildFirstAndMiddleName(String firstName, String middleName) {
        if (middleName == null || middleName.isEmpty()) {
            return firstName;
        }
        return firstName + " " + middleName;
    }

    // Verifică dacă last name-ul angajatului din UI corespunde cu cel așteptat
    public boolean verifyEmployeeLastName(String expected) throws IOException {
        String actual = actionDriver.getText(emplLastName, 5);
        System.out.println("DB expected raw: >" + expected + "<");
        System.out.println("UI actual raw:   >" + actual + "<");

        // Normalizare (trim, spații multiple, caractere invizibile)
        String normalizedExpected = normalizeString(expected);
        String normalizedActual = normalizeString(actual);

        return normalizedActual.equalsIgnoreCase(normalizedExpected);
    }

    // Logout din aplicație
    public void logout() throws IOException {
        actionDriver.click(userIdButton);
        actionDriver.click(logoutButton);
    }

}