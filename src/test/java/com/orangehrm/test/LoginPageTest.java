package com.orangehrm.test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.pages.HomePage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utilities.DataProviders;
import com.orangehrm.utilities.ExtentManager;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

//extend baseclass to access the driver
public class LoginPageTest extends BaseClass {

    private LoginPage loginPage;
    private HomePage homePage;

    @BeforeMethod
    public void setupPages(){
        loginPage = new LoginPage(getDriver());
        homePage = new HomePage(getDriver());
    }

   @Test(dataProvider="ValidLoginData", dataProviderClass = DataProviders.class)
    public void verifyValidLoginTest(String username, String password) throws IOException {

       // ExtentManager.startTest("Valid login test");
        ExtentManager.logStep("Navigating login page entering username and password.");
        loginPage.login(username, password);
       ExtentManager.logStep("Verifying admin tab is visible or not.");
        Assert.assertTrue(homePage.isAdminTabVisible(), "Test failed, admin tab should be visible after login");
        ExtentManager.logStep("Validation successful!");
        homePage.logout();
        ExtentManager.logStep("Logged out successfully!");
        staticWait(2);
    }

    @Test(dataProvider="InvalidLoginData", dataProviderClass = DataProviders.class)
    public void invalidLoginTest(String username, String password) throws IOException {
       // ExtentManager.startTest("Invalid login test");
        ExtentManager.logStep("Navigating login page entering wrong username and password.");
        loginPage.login(username, password);
        String expectedText = "Invalid credentials";
        Assert.assertTrue(loginPage.verifyErrorMessage(expectedText), "Test failed, error message is invalid.");
        ExtentManager.logStep("Validation successful!");
    }

    @Test(dataProvider="NoCredentials", dataProviderClass = DataProviders.class)
    public void noCredentialsTest(String username, String password) throws IOException {
      //  ExtentManager.startTest("Invalid login test with blank spaces.");
        loginPage.login(username, password);
        ExtentManager.logStep("Navigating login page entering blank spaces.");
        Assert.assertTrue(loginPage.isRequiredMessageDisplayed(), "Test failed");
        ExtentManager.logStep("Validation successful!");
    }
}
