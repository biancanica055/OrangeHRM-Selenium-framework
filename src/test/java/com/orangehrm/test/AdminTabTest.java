package com.orangehrm.test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.pages.AdminTab;
import com.orangehrm.pages.HomePage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utilities.DataProviders;
import com.orangehrm.utilities.ExtentManager;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;

public class AdminTabTest extends BaseClass {
    private LoginPage loginPage;
    private HomePage homePage;
    private AdminTab adminTab;

    @BeforeMethod
    public void setupPages(){
        loginPage = new LoginPage(getDriver());
        homePage = new HomePage(getDriver());
        adminTab = new AdminTab(getDriver());
    }

    @Test(dataProvider="ValidLoginData", dataProviderClass = DataProviders.class)
    public void verifyUserRoles(String username,String password) throws IOException {
       // ExtentManager.startTest("Admin tab verify user roles");
        ExtentManager.logStep("Navigating login page entering username and password.");
        loginPage.login(username,password);
        adminTab.goToAdminTab();
        adminTab.selectUserRole("ESS");
        adminTab.clickSearch();
        Assert.assertTrue(adminTab.isResultTableDisplayed(), "Results table was not displayed after filtering by ESS role!");
        ExtentManager.logStep("Validation successful!");
    }

    @Test(dataProvider="ValidLoginData", dataProviderClass = DataProviders.class)
    public void verifyAddButton(String username,String password) throws IOException {
       // ExtentManager.startTest("Admin tab verify add button");
        ExtentManager.logStep("Navigating login page entering username and password.");
        loginPage.login(username,password);
        adminTab.goToAdminTab();
        adminTab.clickAddButton();
        Assert.assertTrue(adminTab.isAddUserTableDisplayed(), "Add User form was not displayed!");
        ExtentManager.logStep("Validation successful!");
    }

    @Test(dataProvider="ValidLoginData", dataProviderClass = DataProviders.class)
    public void testGeneralInformationForm(String username,String password) throws IOException {
     //   ExtentManager.startTest("Admin tab verify General Information form");
        ExtentManager.logStep("Navigating login page entering username and password.");
        loginPage.login(username,password);
        adminTab.goToAdminTab();
        adminTab.clickOrganization();
        Assert.assertTrue(adminTab.isGeneralInformationFormDisplayed(), "General Information form was not displayed");
        ExtentManager.logStep("Validation successful!");
        String title = adminTab.getGeneralInformationTitle();
        Assert.assertEquals(title, "General Information",
                "Form title is not correct!");
        ExtentManager.logStep("Validation successful!");
    }






}

