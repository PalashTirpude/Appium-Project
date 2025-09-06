package org.appium.android.tutorials.test.topic2automationscenariosfornativeapplications.exercise;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.appium.android.tutorials.test.topic2automationscenariosfornativeapplications.demos.Demo4_ScrollAndClick;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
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
import java.util.List;

public class Exercise1_ScrollTapLogPress {

    String userHome = System.getProperty("user.home");
    private AppiumDriverLocalService service;
    private AppiumServiceBuilder serviceBuilder;
    private AndroidDriver driver;
    private WebDriverWait wait;
    private static final Logger log = LoggerFactory.getLogger(Demo4_ScrollAndClick.class);

    @BeforeClass
    public void startAppiumServiceAndSetupAndroidBrowser() throws IOException {
        service=AppiumDriverLocalService.buildService(
                new AppiumServiceBuilder()
                        .usingPort(4723)
                        .withIPAddress("127.0.0.1")
                        .withAppiumJS(new File(userHome + "\\AppData\\Roaming\\npm\\node_modules\\appium\\build\\lib\\main.js"))
                        .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                        .withArgument(GeneralServerFlag.LOG_LEVEL,"info")
                        .withLogFile(new File("./logs/ScrollAndClick.log"))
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
    public void testScrollTapAndLogPress(){
        driver.activateApp("com.google.android.contacts");
        By locatorCreateContact=By.xpath("//com.google.android.material.floatingactionbutton.FloatingActionButton[@content-desc='Create contact']");
        wait.until(ExpectedConditions.elementToBeClickable(locatorCreateContact));
        driver.findElement(locatorCreateContact).click();

        By locatorFirstName=By.xpath("//android.widget.EditText[@text='First name']");
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locatorFirstName));
        driver.findElement(locatorFirstName).sendKeys("Jason");

        By locatorLastName=By.xpath("//android.widget.EditText[@text='Last name']");
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locatorLastName));
        driver.findElement(locatorLastName).sendKeys("Brodie");

        By locatorCompanyName=By.xpath("//android.widget.TextView[@text='Company']/parent::android.widget.EditText");
        driver.findElement(locatorCompanyName).sendKeys("Far Cry");

        driver.findElement(getMobileInputField("Phone (Mobile)")).click();
        driver.findElement(getMobileInputField("Phone")).clear();
        driver.findElement(getMobileInputField("Phone")).sendKeys("+91 9999999999");

        By locatorSaveButton=By.xpath("//android.view.View[./android.widget.TextView[@text='Save']]/android.widget.Button");
        wait.until(ExpectedConditions.elementToBeClickable(locatorSaveButton));
        driver.findElement(locatorSaveButton).click();
        driver.pressKey(new KeyEvent(AndroidKey.BACK));

        Point location = driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView("
                + "new UiSelector().text(\"Jason Brodie\"));")).getLocation();
        PointerInput pointerInput=new PointerInput(PointerInput.Kind.TOUCH,"finger");
        Sequence sequence=new Sequence(pointerInput,1)
                .addAction(pointerInput.createPointerMove(Duration.ZERO,PointerInput.Origin.viewport(),location.getX(),location.getY()))
                .addAction(pointerInput.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(pointerInput,Duration.ofSeconds(5)))
                .addAction(pointerInput.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(sequence));

        By locatorDeleteButton=By.id("com.google.android.contacts:id/menu_delete");
        wait.until(ExpectedConditions.elementToBeClickable(locatorDeleteButton));
        driver.findElement(locatorDeleteButton).click();
        driver.findElement(By.id("android:id/button1")).click();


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
