package com.orangehrm.pages;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.base.BaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;


import java.io.IOException;


public class AdminTab extends BaseClass {
    private ActionDriver actionDriver;
    private By adminTab = By.xpath("//span[text()='Admin']");
    private By userRoleDropdown = By.xpath("//label[text()='User Role']/../following-sibling::div//div[contains(@class,'oxd-select-text')]");
    private By searchButton = By.xpath("//button[@type='submit']");
    private By resultTable = By.xpath("//div[@class='oxd-table']");
    private By addButton = By.xpath("//button[normalize-space()='Add']");
    private By addUserTable = By.cssSelector(".orangehrm-card-container");
    private By organizationButton = By.xpath("//span[normalize-space()='Organization']");
    private By generalInformationForm = By.cssSelector(".orangehrm-card-container");




    /*public AdminTab(WebDriver driver) {
        this.actionDriver = new ActionDriver(driver);

    }*/

    public AdminTab(WebDriver driver){
        this.actionDriver = BaseClass.getActionDriver();

    }

    public void goToAdminTab() throws IOException {
        actionDriver.isDisplayed(adminTab);
        actionDriver.click(adminTab);
    }

    public void selectUserRole(String roleName) {
        actionDriver.selectFromDropdown(userRoleDropdown, roleName);
    }

    public void clickSearch() throws IOException {
        actionDriver.click(searchButton);
    }

    public boolean isResultTableDisplayed() throws IOException {
        return actionDriver.isDisplayed(resultTable);
    }

    public void clickAddButton() throws IOException {
        actionDriver.click(addButton);
    }

    public boolean isAddUserTableDisplayed() throws IOException {
        return actionDriver.isDisplayed(addUserTable);
    }

    public void clickOrganization(){
        actionDriver.selectFromMenu(organizationButton, "General Information");
    }

    public boolean isGeneralInformationFormDisplayed() throws IOException {
        return actionDriver.isDisplayed(generalInformationForm);
    }

    public String getGeneralInformationTitle() {
        By title = By.cssSelector(".orangehrm-card-container h6");
        return actionDriver.getText(title, 3);
    }



}
