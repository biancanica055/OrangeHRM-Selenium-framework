package com.orangehrm.listeners;
import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.RetryAnalyzer;
import org.testng.IAnnotationTransformer;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public class TestListener implements ITestListener, IAnnotationTransformer{
    @Override
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }

    //Triggered when test succeeds
    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        if (!result.getTestClass().getName().toLowerCase().contains("api")) {
            try {
                ExtentManager.logStepWithScreenshot(BaseClass.getDriver(), "Test passed successfully!", "Test ended: " + testName + " - Test passed!");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        else{
            try {
                ExtentManager.logStepValidationForAPI("Test ended: " + testName + " - Test passed!");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }

    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable throwable = result.getThrowable();

        if (!result.getTestClass().getName().toLowerCase().contains("api")) {
            try {
                ExtentManager.logFailure(BaseClass.getDriver(),
                        "Test failed! " + (throwable != null ? throwable.getMessage() : ""),
                        "Test ended: " + testName + " - Test failed!");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            try {
                ExtentManager.logFailureApi("Test ended: " + testName + " - Test failed!"
                        + (throwable != null ? " Reason: " + throwable.getMessage() : ""));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }


    //Trigger when a test skips
    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        ExtentManager.logSkip("Test skipped: "+testName);
    }

   //Triggered when the suite starts
    @Override
    public void onStart(ITestContext context) {
        //Initialize the Extent Report
        ExtentManager.getReporter();

    }

    //Triggered when the suite ends
    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.endTest();
    }

    //Trigger when the test starts
    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        //Start logging in Extent Report
        ExtentManager.startTest(testName);
        ExtentManager.logStep("Test started: "+ testName);

    }
}
