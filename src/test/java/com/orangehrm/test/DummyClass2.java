package com.orangehrm.test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentManager;
import org.testng.annotations.Test;

public class DummyClass2 extends BaseClass {
    @Test
    public void dummyTest(){
        //Test check
        //ExtentManager.startTest("DummyTes2 Test");
        String title = getDriver().getTitle();
        ExtentManager.logStep("Verifying title.");
        assert title.equals("OrangeHRM"):"Test Failed, title is not matching";

        System.out.println("Test Passed - Title is matching");
        ExtentManager.logStep("Validation successful!");

    }
}
