package org.appium.android.tutorials.test.topic1nativeappautomationwithappium.demo;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

public class Demo3_AppiumLocatorsTest {

    private static final String userHome=System.getProperty("user.home");
    private static final Logger log = LoggerFactory.getLogger(Demo3_AppiumLocatorsTest.class);
    private AndroidDriver driver;
    private AppiumDriverLocalService service;

    @BeforeClass
    public void startAppiumServerAndSetAndroidDriver(){
        AppiumServiceBuilder appiumServiceBuilder=new AppiumServiceBuilder()
                .usingPort(4723)
                .withIPAddress("127.0.0.1")
                .withAppiumJS(new File(userHome+"\\AppData\\Roaming\\npm\\node_modules\\appium\\build\\lib\\main.js"))
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withArgument(GeneralServerFlag.LOG_LEVEL,"info")
                .withLogFile(new File("./logs/InstallUninstallTest.log"));
        service=AppiumDriverLocalService.buildService(appiumServiceBuilder);
        service.start();
        if(service.isRunning()){
            log.info("Appium service is started at {}", service.getUrl());
        }else{
            log.error("Failed to start appium server");
        }

        UiAutomator2Options options=new UiAutomator2Options();
        options.setAutomationName("UiAutomator2");
        options.setPlatformName("Android");
        options.setPlatformVersion("16");
        options.setApp("./apk/ApiDemos.apk");
        options.setAppPackage("io.appium.android.apis");
        options.setAppActivity("io.appium.android.apis.ApiDemos");
        options.setNoReset(true);
        options.setDeviceName("emulator-5554");

        try {
            driver=new AndroidDriver(new URL(service.getUrl().toString()),options);
            log.info("Android driver setup successful");
        } catch (MalformedURLException e) {
            log.error("Android driver setup failed. {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Test(priority=1)
    public void testLocators(){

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
