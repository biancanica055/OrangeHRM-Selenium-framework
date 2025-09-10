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

public class HomePageTest extends BaseClass {
    private LoginPage loginPage;
    private HomePage homePage;

    @BeforeMethod
    public void setupPages(){
        loginPage = new LoginPage(getDriver());
        homePage = new HomePage(getDriver());
    }

    @Test(dataProvider="ValidLoginData", dataProviderClass = DataProviders.class)
    public void verifyOrangeHRMLogo(String username, String password) throws IOException {
//        ExtentManager.startTest("Test"); -- Implemented in TestListener

        ExtentManager.logStep("Navigating login page entering username and password.");
        loginPage.login(username, password);
        ExtentManager.logStep("Verifying logo is visible or not.");
        Assert.assertTrue(homePage.verifyOrangeHRMLogo(),"Logo isn't visible, test failed");
        ExtentManager.logStep("Validation successful!");
    }


}
