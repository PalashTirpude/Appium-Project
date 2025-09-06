package org.appium.android.tutorials.test.topic2automationscenariosfornativeapplications.demos;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public class Demo1_SwitchApplication {
    private static final String userHome=System.getProperty("user.home");
    private static final Logger log = LoggerFactory.getLogger(Demo1_SwitchApplication.class);
    private AppiumDriverLocalService service;
    private AndroidDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void startAppiumServerAnsSetAndroidDriver(){
        service=AppiumDriverLocalService.buildService(
                new AppiumServiceBuilder()
                        .usingPort(4723)
                        .withIPAddress("127.0.0.1")
                        .withAppiumJS(new File(userHome+"\\AppData\\Roaming\\npm\\node_modules\\appium\\build\\lib\\main.js"))
                        .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                        .withArgument(GeneralServerFlag.LOG_LEVEL,"info")
                        .withLogFile(new File("./logs/SwitchApplicationLogs.log"))
        );
        service.start();
        if(service.isRunning()){
            log.info("Appium service is started with {}",service.getUrl());
        }else{
            log.error("Appium service is not started");
        }

        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("appium:automationName","UiAutomator2");
        capabilities.setCapability("appium:platformName","Android");
        capabilities.setCapability("appium:platformVersion","16");
        capabilities.setCapability("appium:deviceName","emulator-5554");
        capabilities.setCapability("appium:noRest",true);

        try {
            driver=new AndroidDriver(new URL(service.getUrl().toString()),capabilities);
            log.info("Android Driver setup successful");
            wait= new WebDriverWait(driver, Duration.ofSeconds(10));
        } catch (MalformedURLException e) {
            log.error("Android driver setup is Failed. {}",e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Test
    public void switchApp() throws InterruptedException {
        driver.activateApp("com.google.android.contacts");
        By locatorCreateContact=By.xpath("//com.google.android.material.floatingactionbutton.FloatingActionButton[@content-desc='Create contact']");
        wait.until(ExpectedConditions.elementToBeClickable(locatorCreateContact));
        driver.findElement(locatorCreateContact).click();

        By locatorFirstName=By.xpath("//android.widget.EditText[@text='First name']");
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locatorFirstName));
        driver.findElement(locatorFirstName).sendKeys("Tony");

        By locatorLastName=By.xpath("//android.widget.EditText[@text='Last name']");
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locatorLastName));
        driver.findElement(locatorLastName).sendKeys("Stark");

        By locatorCompanyName=By.xpath("//android.widget.TextView[@text='Company']/parent::android.widget.EditText");
        /*

                Below comented part create an issue as after clicked on element, it going into view which causing to open side view bar

                WebElement companyNameTagElement = driver.findElement(locatorCompanyName);
                driver.findElement(locatorCompanyName).click();
                WebElement companyNameInputElement=companyNameTagElement.findElement(By.xpath("./parent::android.widget.EditText"));
                wait.until(ExpectedConditions.visibilityOf(companyNameInputElement));
        */
        driver.findElement(locatorCompanyName).sendKeys("Avengers");

        driver.findElement(getMobileInputField("Phone (Mobile)")).click();
        driver.findElement(getMobileInputField("Phone")).clear();
        driver.findElement(getMobileInputField("Phone")).sendKeys("+91 9999999999");

        By locatorSaveButton=By.xpath("//android.view.View[./android.widget.TextView[@text='Save']]/android.widget.Button");
        wait.until(ExpectedConditions.elementToBeClickable(locatorSaveButton));
        driver.findElement(locatorSaveButton).click();
        driver.pressKey(new KeyEvent(AndroidKey.BACK));
        driver.pressKey(new KeyEvent(AndroidKey.BACK));
        driver.pressKey(new KeyEvent(AndroidKey.APP_SWITCH));

    }

    @AfterClass
    public void tearDown(){
        if(driver!=null){
            driver.quit();
        }
        if(service!=null && service.isRunning()){
            service.stop();
        }
    }

    private By getMobileInputField(String fieldName){
        return By.xpath("//android.widget.EditText[./android.widget.TextView[@text='%s']]".formatted(fieldName));
    }
}
