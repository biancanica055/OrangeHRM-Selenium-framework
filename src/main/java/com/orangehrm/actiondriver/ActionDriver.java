package com.orangehrm.actiondriver;

import com.mysql.cj.log.Log;
import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.Logger;


public class ActionDriver {
    private WebDriver driver;
    private WebDriverWait wait;
    public static final Logger Logger = BaseClass.Logger;

    public ActionDriver(WebDriver driver) {
        this.driver = driver;
        int explicitWait = Integer.parseInt(BaseClass.getProp().getProperty("explicitWait"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWait));
        Logger.info("WebDriver instance is created.");
    } // Class-constructor

    //method to click an elm
    public void click(By by) throws IOException {
        String elementDescription = getElementDescription(by);
        try {
            waitForElementToBeClickable(by);
            applyBorder(by,"green");
            driver.findElement(by).click();
            ExtentManager.logStep("Clicked an element: "+elementDescription);
            Logger.info("Clicked an element: "+elementDescription);
        } catch (Exception e){
            applyBorder(by,"red");
            System.out.println("Unable to click the element: " + e.getMessage());
            ExtentManager.logFailure(BaseClass.getDriver(), "Unable to click the element: ", elementDescription+"..unable to click");
            Logger.error("Unable to click the element!");
        }
    }

    //method to enter input into a field
    public void enterText(By by, String value) throws IOException {
        try {
            waitForTheElementToBeVisible(by);
            applyBorder(by,"green");
            WebElement element = driver.findElement(by);
            element.clear();
            element.sendKeys(value);
            ExtentManager.logStep("Entered text: "+ value);
            Logger.info("Entered text on: "+getElementDescription(by)+" "+value);
        } catch (Exception e){
            applyBorder(by,"red");
            System.out.println("Unable to add input into the element: " + e.getMessage());
            ExtentManager.logFailure(BaseClass.getDriver(), "Entering text", "Couldn't enter text into the element!");
            Logger.error("Unable to add input into the element");
        }
    }

    // wait for element text to be populated (not empty)
    public void waitForTextToBePopulated(By by, int timeoutSec) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                    .until(d -> {
                        String text = d.findElement(by).getText();
                        return text != null && !text.trim().isEmpty();
                    });
            applyBorder(by, "green");
            Logger.info("Text is populated for element: " + getElementDescription(by));
        } catch (Exception e) {
            applyBorder(by, "red");
            Logger.error("Text not populated for element: " + getElementDescription(by) + " - " + e.getMessage());
        }
    }

    // updated getText with wait
    public String getText(By by, int timeoutSec) {
        try {
            waitForTextToBePopulated(by, timeoutSec);
            return driver.findElement(by).getText();
        } catch (Exception e) {
            applyBorder(by,"red");
            Logger.error("Unable to get text: " + e.getMessage());
            return "";
        }
    }


    public boolean compareText(By by, String expectedText) {
        try {
            waitForTheElementToBeVisible(by);
            String actualText = driver.findElement(by).getText();
            if (expectedText.equals(actualText)) {
                applyBorder(by,"green");
                Logger.info("Texts are matching: " + actualText + " equals " + expectedText);
                ExtentManager.logStepWithScreenshot(BaseClass.getDriver(), "Compare text", "Text Verified Successfully! " + actualText + " equals " + expectedText);
                return true;
            } else {
                applyBorder(by,"red");
                Logger.error("Texts aren't matching: " + actualText + " equals " + expectedText);
                ExtentManager.logFailure(BaseClass.getDriver(), "Text comparison failed!", "Text comparison failed: " + actualText + " not equal with " + expectedText);
                return false;
            }
    } catch (Exception e){
            Logger.error("Unable to compare the texts:" +e.getMessage());
        }
        return false;
    }

    public boolean isDisplayed(By by) throws IOException {
        try{
            waitForTheElementToBeVisible(by);
            applyBorder(by,"green");
            Logger.info("Element is displayed: " + getElementDescription(by));
            ExtentManager.logStep("Element is displayed" + getElementDescription(by));
            ExtentManager.logStepWithScreenshot(BaseClass.getDriver(),"Element is displayed ", "Element is displayed " + getElementDescription(by));
            return driver.findElement(by).isDisplayed();
        } catch (Exception e){
            applyBorder(by,"red");
            Logger.error("Element is not displayed" + e.getMessage());
            ExtentManager.logFailure(BaseClass.getDriver(), "Element isn't displayed ", "Element isn't displayed "+ getElementDescription(by) );
            return false;
        }
    }

    //Page load
    public void waitForPageToLoad(int timeOutInSec){
        try{
            wait.withTimeout(Duration.ofSeconds(timeOutInSec)).until(WebDriver -> ((JavascriptExecutor) WebDriver)
                    .executeScript("return document.readyState").equals("complete"));
            Logger.info("Page loaded successfully!");
        } catch (Exception e){
            Logger.error("Timeout waiting for Page Load Request to complete after "
                    + timeOutInSec + " seconds");
        }
    }

    //Method to scroll to an element-JS
    public void scrollToElement(By by){
        try {
            applyBorder(by,"green");
            JavascriptExecutor js = (JavascriptExecutor) driver;
            WebElement element = driver.findElement(by);
            //Goes into the element, scrolls to it
            js.executeScript("arguments[0].scrollIntoView(true);", element);
        } catch (Exception e)
        {
            applyBorder(by,"red");
            Logger.error("Unable to locate the element: " + e.getMessage());
        }
    }

    //Method to click an element-JS
    public void clickElementJS(By by){
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            WebElement element = driver.findElement(by);
            //Goes into the element, scrolls to it
            js.executeScript("arguments[0].click;", element);
            applyBorder(by,"green");
            Logger.info("Clicked an element using JS: "+getElementDescription(by));
        } catch (Exception e)
        {
            applyBorder(by,"red");
            Logger.error("Unable to click the element using JS: " + e.getMessage());
        }
    }

    //Method to scroll to the bottom of the page
    public void scrollToBottom(){
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
        Logger.info("Scrolled to the bottom of the page");
    }

    //waiting for the element to be clickable
    public void waitForElementToBeClickable(By by) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(by));
        } catch (Exception e) {
            Logger.error("Element isn't clickable: " + e.getMessage());
        }
    } // dynamic wait

    //waiting for the element to be visible
    public void waitForTheElementToBeVisible(By by){
        try{
            //wait.until(ExpectedConditions.elementToBeClickable(by));
            wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        } catch(Exception e) {
            Logger.error("Element isn't visible: " + e.getMessage());
        }
    }

    //Method for role-selecting dropdown
    public void selectFromDropdown(By dropdown, String optionText) {
        try {
            // Click pe dropdown
            waitForElementToBeClickable(dropdown);
            applyBorder(dropdown,"green");
            driver.findElement(dropdown).click();

            // Select option by text
            By option = By.xpath("//div[@role='listbox']//span[normalize-space()='" + optionText + "']");
            waitForElementToBeClickable(option);
            driver.findElement(option).click();

        } catch (Exception e) {
            applyBorder(dropdown,"red");
            Logger.error("Unable to select option from dropdown: " + e.getMessage());
        }
    }

    //Different method for menu-like dropdown
    public void selectFromMenu(By menuButton, String optionText) {
        try {
            waitForElementToBeClickable(menuButton);
            applyBorder(menuButton,"green");
            driver.findElement(menuButton).click();

            By option = By.xpath("//ul[@role='menu']//a[normalize-space()='" + optionText + "']");
            waitForElementToBeClickable(option);
            driver.findElement(option).click();

        } catch (Exception e) {
            applyBorder(menuButton,"red");
            Logger.error("Unable to select option from menu: " + e.getMessage());
        }
    }

    //Method to select a dropdown by visible text
    public void selectByVisibleText(By by, String value){
        try{
            WebElement element = driver.findElement(by);
            new Select(element).selectByVisibleText(value);
            applyBorder(by,"green");
            Logger.info("Selected dropdown value: "+value);
        }catch (Exception e){
            applyBorder(by,"red");
            Logger.error("Unable to select dropdown value: "+value, e);
        }
    }

    //Method to select a dropdown by value
    public void selectByValue(By by, String value){
        try{
            WebElement element = driver.findElement(by);
            new Select(element).selectByValue(value);
            applyBorder(by,"green");
            Logger.info("Selected dropdown value: "+value);
        }catch (Exception e){
            applyBorder(by,"red");
            Logger.error("Unable to select dropdown value: "+value, e);
        }
    }

    //Method to select a dropdown by index
    public void selectByIndex(By by, int index){
        try{
            WebElement element = driver.findElement(by);
            new Select(element).selectByIndex(index);
            applyBorder(by,"green");
            Logger.info("Selected dropdown index: "+index);
        }catch (Exception e){
            applyBorder(by,"red");
            Logger.error("Unable to select dropdown index: "+index, e);
        }
    }

    public List<String> getDropdownOptions(By by){
        List<String> optionsList = new ArrayList<>();
        try{
            WebElement dropdownElement = driver.findElement(by);
            Select select = new Select(dropdownElement);
            for (WebElement option: select.getOptions()){
                optionsList.add(option.getText());
            }
            applyBorder(by,"green");
            Logger.info("Retrieved dropdown options for: "+getElementDescription(by));
        }catch (Exception e){
            applyBorder(by,"red");
            Logger.error("Unable to get dropdown options: "+e.getMessage());
        }
        return optionsList;
    }


    //Method to get the description of an element using By locator
    //Utility method to check if the string is not null or empty
    private boolean isNotEmpty(String value) {
        return value != null && !value.isEmpty();
    }

    //Method for element description
    public String getElementDescription(By locator) {
        if (driver == null) return "Driver is null";
        if (locator == null) return "Locator is null";

        try {
            WebElement element = driver.findElement(locator);

            String name = element.getDomAttribute("name");
            String id = element.getDomAttribute("id");
            String text = element.getText();
            String className = element.getDomAttribute("class");
            String placeHolder = element.getDomAttribute("placeholder");

            if (isNotEmpty(name)) {
                return "Element with name: " + name;
            } else if (isNotEmpty(id)) {
                return "Element with id: " + id;
            } else if (isNotEmpty(text)) {
                return "Element with text: " + truncate(text, 15);
            } else if (isNotEmpty(className)) {
                return "Element with class named: " + className;
            } else if (isNotEmpty(placeHolder)) {
                return "Element with placeholder: " + placeHolder;
            }
        } catch (Exception e) {
            Logger.error("Unable to describe the element: " + e.getMessage());
        }

        // fallback ca să nu întoarcă null
        return "Element with locator: " + locator.toString();
    }


    //Utility method to check if the string is not null or empty
//    private boolean isNotEmpty(String value) {
//        return value != null && value.isEmpty();
//    }

    //Utility method to truncate long String
    private String truncate(String value, int maxLength) {
        if(value == null || value.length()<=maxLength){
            return value;
        }
        return value.substring(0,maxLength)+"...";
    }

    //Utility method to border an element
    public void applyBorder(By by, String color) {
        try {
            //Locating the element
            WebElement element = driver.findElement(by);
            //applying the border
            String script = "arguments[0].style.border='3px solid " + color + "'";
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript(script, element);
            Logger.info("Applied the border with color " + color + "to element " + getElementDescription(by));
        } catch (Exception e){
            Logger.warn("Failed to apply the border to an element "+ getElementDescription(by),e);
        }
        }

    public WebDriver getDriver() {
        return driver;
    }
}
