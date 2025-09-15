package com.orangehrm.pages;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.base.BaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.io.IOException;

public class LoginPage extends BaseClass {
    private ActionDriver actionDriver;

    //Defining all the locators
    private By userNameField = By.name("username");
    private By passwordField = By.cssSelector("input[type='password']");
    private By loginButton = By.xpath("//button[@type='submit']");
    private By errorMessage = By.xpath("//p[text()='Invalid credentials']");
    private By requiredMessage = By.xpath("//span[text()='Required']");

    //Initialize the ActionDriver obj by passing WebDriver instance
    /*public LoginPage(WebDriver driver) {
        this.actionDriver = new ActionDriver(driver);
    }*/

    public LoginPage(WebDriver driver){
        this.actionDriver = BaseClass.getActionDriver();

    }

    // Login method
    public void login(String username, String password) throws IOException {
        actionDriver.enterText(userNameField,username);
        actionDriver.enterText(passwordField,password);
        actionDriver.click(loginButton);
    }

    // Check if error message gets displayed
    public boolean isErrorMessageDisplayed() throws IOException {
        return actionDriver.isDisplayed(errorMessage);
    }

    public String getErrorMessageText(){
        return actionDriver.getText(errorMessage, 5);
    }

    public boolean verifyErrorMessage(String expectedError){
        return actionDriver.compareText(errorMessage,expectedError);
    }

    // Check if required message gets displayed
    public boolean isRequiredMessageDisplayed() throws IOException {
        return actionDriver.isDisplayed(requiredMessage);
    }


}
