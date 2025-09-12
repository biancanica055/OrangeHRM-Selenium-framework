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

    public HomePage(WebDriver driver){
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

    public void employeeSearch(String value) throws IOException {
        actionDriver.enterText(employeeSearch,value);
        actionDriver.click(searchButton);
        actionDriver.scrollToElement(emplFirstAndMiddleName);
    }

    //Verify employee's first and middle name
    // sa nu uit sa readaug String emplFirstAndMiddleNameFromDB la param
    public boolean verifyEmployeeFirstAndMiddleName(String expected) throws InterruptedException {
        String actual = actionDriver.getText(emplFirstAndMiddleName);

        System.out.println("DB expected raw: >" + expected + "<");
        System.out.println("UI actual raw:   >" + actual + "<");

        // show char codes
        for (char c : actual.toCharArray()) {
            System.out.print((int)c + " ");
        }
        System.out.println();
        for (char c : expected.toCharArray()) {
            System.out.print((int)c + " ");
        }
        System.out.println();

        // Normalize both strings: trim, collapse multiple spaces, remove invisible chars
        String normalizedExpected = normalizeString(expected);
        String normalizedActual = normalizeString(actual);

        return normalizedActual.equalsIgnoreCase(normalizedExpected);
    }

    private String normalizeString(String str) {
        if (str == null) return "";
        // trim, replace multiple spaces with single, remove non-breaking spaces
        return str.trim()
                .replaceAll("\\s+", " ")     // multiple spaces -> 1 space
                .replace("\u00A0", " ")      // non-breaking space
                .replaceAll("[\\u200B-\\u200D]", ""); // zero-width chars
    }

    public boolean verifyEmployeeLastName(String expected) {
        String actual = actionDriver.getText(emplLastName);
        return normalizeString(actual).equalsIgnoreCase(normalizeString(expected));
    }


    public void logout() throws IOException {
        actionDriver.click(userIdButton);
        actionDriver.click(logoutButton);
    }

}
