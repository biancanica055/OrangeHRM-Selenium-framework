package com.orangehrm.test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentManager;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class DummyClass extends BaseClass {
        @Test
        public void dummyTest(){
           // ExtentManager.startTest("DummyTest1 Test");
            //Skipped
            String title = getDriver().getTitle();
            ExtentManager.logStep("Verifying title.");
            assert title.equals("OrangeHRM"):"Test Failed, title is not matching";

            System.out.println("Test Passed - Title is matching");
            //ExtentManager.logSkip("This case is skipped.");
            throw new SkipException("Skipping the test as part of testing");

        }
    }


