package org.appium.android.tutorials.test.topic2automationscenariosfornativeapplications.demos;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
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
import java.util.Collections;

public class Demo6_DragAndDropGesture {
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
        capabilities.setCapability("appium:noReset",true);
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
    public void testDragAndDrop(){
        driver.activateApp("com.example.draganddropdemo");
        By locatorDraggableObject= By.id("com.example.draganddropdemo:id/dragView");
        wait.until(ExpectedConditions.visibilityOfElementLocated(locatorDraggableObject));
        WebElement source=driver.findElement(By.id("com.example.draganddropdemo:id/dragView"));
        WebElement destination=driver.findElement(By.id("com.example.draganddropdemo:id/dropTarget"));
        performDragAndDrop(driver,source,destination);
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

    public static void performDragAndDrop(AndroidDriver driver, WebElement source, WebElement target) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence dragNDrop = new Sequence(finger, 1);

        int startX = source.getLocation().getX() + (source.getSize().getWidth() / 2);
        int startY = source.getLocation().getY() + (source.getSize().getHeight() / 2);

        int endX = target.getLocation().getX() + (target.getSize().getWidth() / 2);
        int endY = target.getLocation().getY() + (target.getSize().getHeight() / 2);

        dragNDrop.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        dragNDrop.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        dragNDrop.addAction(new Pause(finger,Duration.ofSeconds(3)));
        dragNDrop.addAction(finger.createPointerMove(Duration.ofMillis(1000), PointerInput.Origin.viewport(), endX, endY));
        dragNDrop.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(dragNDrop));
    }
}
