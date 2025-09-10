package com.orangehrm.base;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.LoggerManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import org.apache.logging.log4j.Logger;
import org.testng.asserts.SoftAssert;

public class BaseClass {

    protected static Properties prop;
   // protected static WebDriver driver;
    // private static ActionDriver actionDriver;
    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static ThreadLocal<ActionDriver> actionDriver = new ThreadLocal<>();
    protected ThreadLocal<SoftAssert> softAssert = ThreadLocal.withInitial(SoftAssert::new);
    public static final Logger Logger = LoggerManager.getLogger(BaseClass.class);

    public SoftAssert getSoftAssert(){
        return softAssert.get();
    }
    @BeforeSuite
    public void loadConfig() throws IOException{
        prop = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new FileNotFoundException("config.properties not found in resources folder");
            }
            prop.load(input);
        }
        Logger.info("config.properties file loaded");

        //Start Extent Report
//        ExtentManager.getReporter(); --Implemented in TestListener
    }
    @BeforeMethod
    public synchronized void setup() throws IOException {
        System.out.println("Setting up the environment for:" + this.getClass().getSimpleName());
        launchBrowser();
        configureBrowser();
        staticWait(2);
        Logger.info("Webdriver initialized and Browser maximized");

        //Initialize the actionDriver obj only once
        /*if(actionDriver == null)
        {
             actionDriver = new ActionDriver(driver);
             Logger.info("ActionDriver instance is created."+Thread.currentThread().threadId());
//             Logger.trace("This is a trace message");
//             Logger.error("This is an error message");
//             Logger.debug("This is a debug message");
//             Logger.fatal("This is a fatal message");
//             Logger.warn("This is a warn message");
        } */

        //Initialize ActionDriver for the current Thread
        actionDriver.set(new ActionDriver(getDriver()));
        Logger.info("ActionDriver initialized for thread:" + Thread.currentThread().threadId());
    }

    private synchronized void launchBrowser(){

        String browser = prop.getProperty("browser");

        if(browser.equalsIgnoreCase("chrome"))
        {
            ChromeOptions options = new ChromeOptions();

            // Run Chrome in headless mode (without opening a browser window)
            //options.addArguments("--headless");
            // Disable GPU hardware acceleration (useful in headless mode)
            //options.addArguments("--disable-gpu");
            // Disable browser notifications
            options.addArguments("--disable-notification");
            // Bypass OS security model restrictions (useful in some Linux environments)
            options.addArguments("--no-sandbox");
            // Overcome limited /dev/shm size in some environments (prevents Chrome crashes)
            options.addArguments("--disable-dev-shm-usage");

            driver.set(new ChromeDriver(options)); // New changes as per Thread
            ExtentManager.registerDriver(getDriver());
            Logger.info("Chrome driver created");
        }
        else if (browser.equalsIgnoreCase("firefox"))
        {
            FirefoxOptions options = new FirefoxOptions();

            // Run Chrome in headless mode (without opening a browser window)
            options.addArguments("--headless");
            // Disable GPU hardware acceleration (useful in headless mode)
            options.addArguments("--disable-gpu");
            // Disable browser notifications
            options.addArguments("--disable-notification");
            // Bypass OS security model restrictions (useful in some Linux environments)
            options.addArguments("--no-sandbox");
            // Overcome limited /dev/shm size in some environments (prevents Chrome crashes)
            options.addArguments("--disable-dev-shm-usage");

            driver.set(new FirefoxDriver(options));
            ExtentManager.registerDriver(getDriver());
            Logger.info("Firefox driver created");
        }
        else if (browser.equalsIgnoreCase("edge"))
        {
            EdgeOptions options = new EdgeOptions();

            // Run Chrome in headless mode (without opening a browser window)
            options.addArguments("--headless");
            // Disable GPU hardware acceleration (useful in headless mode)
            options.addArguments("--disable-gpu");
            // Disable browser notifications
            options.addArguments("--disable-notification");
            // Bypass OS security model restrictions (useful in some Linux environments)
            options.addArguments("--no-sandbox");
            // Overcome limited /dev/shm size in some environments (prevents Chrome crashes)
            options.addArguments("--disable-dev-shm-usage");

            driver.set(new EdgeDriver(options));
            ExtentManager.registerDriver(getDriver());
            Logger.info("Edge driver created");
        }

//        else if (browser.equalsIgnoreCase("safari"))
//        {
//            driver.set(new SafariDriver());
//            Logger.info("Safari driver created"); // if i had macos
//        }
        else {
            throw new IllegalArgumentException("Browser not supported");
        }
    }

    private void configureBrowser() {

        int implicitWait = Integer.parseInt(prop.getProperty("implicitWait"));
        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));

        //maximize the browser
        getDriver().manage().window().maximize();

        try{
//            driver.get(prop.getProperty("url"));
            getDriver().get(prop.getProperty("url"));
        } catch (Exception e) {
            System.out.println("Failed to navigate to the URL" + e.getMessage());
        }


    }
        @AfterMethod
        public synchronized void tearDown(){
            if(driver != null){
                try {
                    getDriver().quit();
                } catch (Exception e) {
                    System.out.println("Couldn't quit driver" + e.getMessage());
                }
            }
            Logger.info("Webdriver instance is closed.");
            driver.remove();
            actionDriver.remove();
//            driver = null;
//            actionDriver = null;
//            ExtentManager.endTest(); --Implemented in TestListener

        }
    public static Properties getProp(){
        return prop;
    } // static because we only load the config file only once
    public static WebDriver getDriver() {

        if(driver.get() == null){
            System.out.println("Webdriver is not initialized");
            throw new IllegalStateException("Webdriver is not initialized");
        }
        return driver.get();
    } //using this for being accessible outside the package

    public static ActionDriver getActionDriver() {

        if(actionDriver.get() == null){
            System.out.println("ActionDriver is not initialized");
            throw new IllegalStateException("ActionDriver is not initialized");
        }
        return actionDriver.get();
    } //using this for being accessible outside the package

    public void setDriver(ThreadLocal<WebDriver> driver) {
        this.driver = driver;
    }

    public void staticWait(int seconds) {
            LockSupport.parkNanos(TimeUnit.SECONDS.toNanos(seconds));
        }


}
