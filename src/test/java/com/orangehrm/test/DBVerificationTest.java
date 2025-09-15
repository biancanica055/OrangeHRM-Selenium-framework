package com.orangehrm.test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.pages.HomePage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utilities.DBConnection;
import com.orangehrm.utilities.DataProviders;
import com.orangehrm.utilities.ExtentManager;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.io.IOException;
import java.util.Map;

public class DBVerificationTest extends BaseClass{
    private LoginPage loginPage;
    private HomePage homePage;

    @BeforeMethod
    public void setupPages(){
        loginPage = new LoginPage(getDriver());
        homePage = new HomePage(getDriver());
    }

    @Test(dataProvider="EmployeeVerificationDB", dataProviderClass = DataProviders.class)
    public void verifyEmployeeNameFromDB(String emplID, String empName) throws IOException {

        SoftAssert softAssert = getSoftAssert();

        ExtentManager.logStep("Logging with Admin Credentials");
        loginPage.login(prop.getProperty("username"), prop.getProperty("password"));

        ExtentManager.logStep("Click on PIM tab");
        homePage.clickOnPIM();

        ExtentManager.logStep("Searching for the employee");
        homePage.employeeSearch(empName);  // aici se așteaptă textul să fie populat

        ExtentManager.logStep("Getting employee's name from DB");
        Map<String,String> employeeDetails = DBConnection.getEmployeeDetails(emplID);
        String emplFirstName = employeeDetails.get("firstName");
        String emplMiddleName = employeeDetails.get("middleName");
        String emplLastName = employeeDetails.get("lastName");

        // Folosim metoda utilitară pentru concatenare first + middle
        String emplFirstAndMiddleName = HomePage.buildFirstAndMiddleName(emplFirstName, emplMiddleName);

        ExtentManager.logStep("Verifying employee's first and middle name");
        softAssert.assertTrue(
                homePage.verifyEmployeeFirstAndMiddleName(emplFirstAndMiddleName),
                "First name and middle name are not matching."
        );
        ExtentManager.logStep("Validation successful!");

        ExtentManager.logStep("Verifying employee's last name...");
        softAssert.assertTrue(
                homePage.verifyEmployeeLastName(emplLastName),
                "Last name isn't matching"
        );
        ExtentManager.logStep("Validation successful!");

        ExtentManager.logStep("DB Validation Completed");

        softAssert.assertAll();
    }

}
