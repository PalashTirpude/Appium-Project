package org.appium.android.tutorials.test.topic3advancedgestures.demo;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.appium.android.tutorials.test.topic2automationscenariosfornativeapplications.demos.Demo4_ScrollAndClick;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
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
import java.util.Collections;

public class AdvancedGestures {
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
//        capabilities.setCapability("appium:appPackage","com.google.android.apps.nexuslauncher");
//        capabilities.setCapability("appium:appActivity","com.google.android.apps.nexuslauncher.NexusLauncherActivity");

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
    public void testAllowPermissionPopups() throws IOException, InterruptedException {
        driver.pressKey(new KeyEvent(AndroidKey.HOME));
        Thread.sleep(2000);
        swipeUpAppDrawer(driver);
        Thread.sleep(2000);
        swipeUp(driver);
        Thread.sleep(2000);
        swipeDown(driver);
        Thread.sleep(2000);
        driver.pressKey(new KeyEvent(AndroidKey.HOME));
        Thread.sleep(2000);
        swipeLeft(driver);
        Thread.sleep(2000);
        swipeRight(driver);
        Thread.sleep(2000);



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

    public void swipeUpAppDrawer(AndroidDriver driver){
        Dimension dimension= driver.manage().window().getSize();
        Point start=new Point((int)(dimension.getWidth()*0.5),(int)(dimension.getHeight()*0.9));
        Point end=new Point((int)(dimension.getWidth()*0.5),(int)(dimension.getHeight()*0.2));
        swipe(driver,start,end);
    }

    public void swipeUp(AndroidDriver driver){
        Dimension dimension= driver.manage().window().getSize();
        Point start=new Point((int)(dimension.getWidth()*0.5),(int)(dimension.getHeight()*0.9));
        Point end=new Point((int)(dimension.getWidth()*0.5),(int)(dimension.getHeight()*0.1));
        swipe(driver,start,end);
    }

    public void swipeDown(AndroidDriver driver){
        Dimension dimension= driver.manage().window().getSize();
        Point start=new Point((int)(dimension.getWidth()*0.5),(int)(dimension.getHeight()*0.1));
        Point end=new Point((int)(dimension.getWidth()*0.5),(int)(dimension.getHeight()*0.9));
        swipe(driver,start,end);
    }

    public void swipeLeft(AndroidDriver driver){
        Dimension dimension= driver.manage().window().getSize();
        Point start=new Point((int)(dimension.getWidth()*0.9),(int)(dimension.getHeight()*0.5));
        Point end=new Point((int)(dimension.getWidth()*0.1),(int)(dimension.getHeight()*0.5));
        swipe(driver,start,end);
    }

    public void swipeRight(AndroidDriver driver){
        Dimension dimension= driver.manage().window().getSize();
        Point start=new Point((int)(dimension.getWidth()*0.1),(int)(dimension.getHeight()*0.5));
        Point end=new Point((int)(dimension.getWidth()*0.9),(int)(dimension.getHeight()*0.5));
        swipe(driver,start,end);
    }

    public void swipe(AndroidDriver driver,Point startPoint,Point endPoint){
        PointerInput pointerInput = new PointerInput(PointerInput.Kind.TOUCH,"finger");
        Sequence sequence=new Sequence(pointerInput,1)
                .addAction(pointerInput.createPointerMove(Duration.ZERO,PointerInput.Origin.viewport(),startPoint.getX(),startPoint.getY()))
                .addAction(pointerInput.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(pointerInput.createPointerMove(Duration.ofMillis(500),PointerInput.Origin.viewport(),endPoint.getX(),endPoint.getY()))
                .addAction(pointerInput.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(sequence));
    }
}
