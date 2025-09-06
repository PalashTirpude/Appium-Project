package org.appium.android.tutorials.test.topic2automationscenariosfornativeapplications.demos;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.openqa.selenium.By;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public class Demo2_KeepTheApplicationInBackground {

    private AppiumDriverLocalService service;
    private AppiumServiceBuilder serviceBuilder;
    private AndroidDriver driver;
    private WebDriverWait wait;
    private static final Logger log = LoggerFactory.getLogger(Demo2_KeepTheApplicationInBackground.class);

    @BeforeClass
    public void startAppiumServiceAndSetupAndroidBrowser() throws IOException {
        service=AppiumDriverLocalService.buildService(
                new AppiumServiceBuilder()
                        .usingPort(4723)
                        .withIPAddress("127.0.0.1")
                        .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                        .withArgument(GeneralServerFlag.LOG_LEVEL,"info")
                        .withLogFile(new File("./logs/KeepTheApplicationRunningInBackgroundLogs.log"))
        );
        service.start();
        if(service.isRunning()){
            log.info("Appium service is started with {}",service.getUrl());
        }else{
            log.error("Appium service is not started");
        }

        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("appium:platformName","Android");
        capabilities.setCapability("appium:platformVersion","16");
        capabilities.setCapability("appium:deviceName","emulator-5554");
        capabilities.setCapability("appium:noReset",false);
        capabilities.setCapability("appium:automationName","UiAutomator2");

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
    public void testApplicationInBackground(){
        By locatorContactsWidgetIcon=By.xpath("//android.widget.TextView[@text='Contacts']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(locatorContactsWidgetIcon));
        driver.findElement(locatorContactsWidgetIcon).click();

        By locatorCreateContact=By.xpath("//com.google.android.material.floatingactionbutton.FloatingActionButton[@content-desc='Create contact']");
        wait.until(ExpectedConditions.elementToBeClickable(locatorCreateContact));
        driver.findElement(locatorCreateContact).click();

        By locatorFirstName=By.xpath("//android.widget.EditText[@text='First name']");
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locatorFirstName));
        driver.findElement(locatorFirstName).sendKeys("Tony");

        driver.hideKeyboard();
        driver.runAppInBackground(Duration.ofSeconds(10));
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

}
