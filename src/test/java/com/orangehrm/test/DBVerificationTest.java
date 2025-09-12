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
    public void verifyEmployeeNameFromDB(String emplID, String empName) throws IOException, InterruptedException {

//        SoftAssert softAssert = new SoftAssert(); //not thread safe only like this -- implementing threadlocal in baseclass
        SoftAssert softAssert = getSoftAssert();

        ExtentManager.logStep("Logging with Admin Credentials");
        loginPage.login(prop.getProperty("username"), prop.getProperty("password"));
        ExtentManager.logStep("Click on PIM tab");
        homePage.clickOnPIM();
        ExtentManager.logStep("Searching for the employee");
        homePage.employeeSearch(empName);
        ExtentManager.logStep("Getting employee's name from DB");

        String employee_id = emplID;
        //Fetching the data into a map
        Map<String,String> employeeDetails = DBConnection.getEmployeeDetails(employee_id);
        String emplFirstName = employeeDetails.get("firstName");
        String emplMiddleName = employeeDetails.get("middleName");
        String emplLastName = employeeDetails.get("lastName");

        String emplFirstAndMiddleName;
        if (emplMiddleName == null || emplMiddleName.isEmpty()) {
            emplFirstAndMiddleName = emplFirstName; // only the first name
        } else {
            emplFirstAndMiddleName = emplFirstName + " " + emplMiddleName; // exactly like in the UI
        }
        //concatenate

        ExtentManager.logStep("Verifying employee's first and middle name");
        softAssert.assertTrue(homePage.verifyEmployeeFirstAndMiddleName(emplFirstAndMiddleName),"First name and middle name are not matching.");
        ExtentManager.logStep("Validation successful!");

        ExtentManager.logStep("Verifying employee's last name...");
        softAssert.assertTrue(homePage.verifyEmployeeLastName(emplLastName),"Last name isn't matching");
        ExtentManager.logStep("Validation successful!");

        ExtentManager.logStep("DB Validation Completed");

        softAssert.assertAll(); //mandatory for getting all the asserts info




    }
}
