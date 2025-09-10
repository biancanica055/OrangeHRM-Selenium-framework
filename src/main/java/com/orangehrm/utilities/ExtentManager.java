package com.orangehrm.utilities;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ExtentManager {

    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    private static Map<Long, WebDriver> driverMap = new HashMap<>(); // storing webdriver instances and their ids

    //Initialize Extent Report
    public synchronized static ExtentReports getReporter(){
        if(extent == null){
            String reportPath = System.getProperty("user.dir") + "/src/test/resources/ExtentReport/ExtentReport.html";
            ExtentSparkReporter spark= new ExtentSparkReporter(reportPath);
            spark.config().setReportName("Automation Test Report");
            spark.config().setDocumentTitle("OrangeHRM Report");
            spark.config().setTheme(Theme.DARK);

            extent = new ExtentReports();
            extent.attachReporter(spark);
            //System info
            extent.setSystemInfo("Operating System: ", System.getProperty("os.name"));
            extent.setSystemInfo("Java version: ", System.getProperty("java.version"));
            extent.setSystemInfo("User Name: ", System.getProperty("user.name"));

        }
        return extent;
    }
    //Start the test
    public synchronized static ExtentTest startTest(String testName){
          ExtentTest extentTest = getReporter().createTest(testName);
          test.set(extentTest); //creating the test
          return extentTest;
    }

    //End the test
    public  synchronized static void endTest(){
        getReporter().flush();
    }

    //Get current thread's test
//    public static ExtentTest getTest(){
//        return test.get();
//    }
    public static ExtentTest getTest(){
        if(test.get() == null){
            // creating a temporary test
            ExtentTest tempTest = getReporter().createTest("TempTest");
            test.set(tempTest);
        }
        return test.get();
    }

    //Get current test name
    public static String getTestName(){
        ExtentTest currentTest = getTest();
        if (currentTest != null){
            return currentTest.getModel().getName();
        }
        else {
            return "No test is currently active for this thread";
        }
    }


    //Log a step
    public static void logStep(String logMessage){
        getTest().info(logMessage);
    }

    //Log a step validation with screenshot
    public static void logStepWithScreenshot(WebDriver driver, String logMessage, String screenShotMessage) throws IOException {
       getTest().pass(logMessage);
       //call screenshot method
        attachScreenshot(driver, screenShotMessage);

    }

    //Log a step validation for API
    public static void logStepValidationForAPI(String logMessage) throws IOException {
        getTest().pass(logMessage);
    }

    //Log a failure
    public static void logFailure(WebDriver driver, String logMessage, String screenShotMessage) throws IOException {
        String colorMessage = String.format("<span style='color:red;'>%s</span>", logMessage);
        getTest().fail(colorMessage);
        //call screenshot method
        attachScreenshot(driver, screenShotMessage);

    }

    //Log a failure for API - we don't need the WebDriver & ss since it's for BE
    public static void logFailureApi(String logMessage) throws IOException {
        String colorMessage = String.format("<span style='color:red;'>%s</span>", logMessage);
        getTest().fail(colorMessage);
    }

    //Log a skip
    public static void logSkip(String logMessage){
        String colorMessage = String.format("<span style='color:orange;'>%s</span>", logMessage);
        getTest().skip(colorMessage);
    }

    //Take screenshot with date and time in the file
    public synchronized static String takeScreenshot(WebDriver driver, String screenShotName) throws IOException {
        TakesScreenshot ts = (TakesScreenshot)driver;
        File src = ts.getScreenshotAs(OutputType.FILE);
        //Format date & time
        String timeStamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        String destPath = System.getProperty("user.dir") + "/src/test/resources/ExtentReport/screenshots/"
                + screenShotName + "_" + timeStamp + ".png";

        File finalPath = new File(destPath);
        try {
            FileUtils.copyFile(src, finalPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
        //Convert screenshot to base64 for embedding into the report
        String base64Format = convertToBase64(src);
        return base64Format;
    }

    //Convert screenshot to base64 format
    public static String convertToBase64(File screenShotFile){
        String base64Format = "";
        try {
            byte[] fileContent = FileUtils.readFileToByteArray(screenShotFile);
            base64Format = Base64.getEncoder().encodeToString(fileContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return base64Format;
    }

    //Attach screenshot to report using Base64
    public synchronized static void attachScreenshot(WebDriver driver, String message) throws IOException {
        try {
            String screenshotBase64 = takeScreenshot(driver, getTestName());
            getTest().info(message, com.aventstack.extentreports.MediaEntityBuilder.createScreenCaptureFromBase64String(screenshotBase64).build());
        } catch (Exception e){
            getTest().fail("Failed to attach a screenshot:"+message);
            e.printStackTrace();
        }

    }

    //Register WebDriver for current thread
    public static void registerDriver(WebDriver driver){
        driverMap.put(Thread.currentThread().threadId(),driver);
    }

}
