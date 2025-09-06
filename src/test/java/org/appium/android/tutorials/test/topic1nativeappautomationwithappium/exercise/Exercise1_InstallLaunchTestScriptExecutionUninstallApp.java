package org.appium.android.tutorials.test.topic1nativeappautomationwithappium.exercise;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.appium.android.tutorials.test.topic1nativeappautomationwithappium.demo.Demo3_AppiumLocatorsTest;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeClass;

import java.io.File;

public class Exercise1_InstallLaunchTestScriptExecutionUninstallApp {

    private static final String userHome=System.getProperty("user.home");
    private static final Logger log = LoggerFactory.getLogger(Demo3_AppiumLocatorsTest.class);
    private AndroidDriver driver;
    private AppiumDriverLocalService service;

    @BeforeClass
    public void startAppiumServerAndSetupAndroidDriver(){
        AppiumServiceBuilder appiumServiceBuilder = new AppiumServiceBuilder()
                .usingPort(4723)
                .withAppiumJS(new File(userHome+"\\AppData\\Roaming\\npm\\node_modules\\appium\\build\\lib\\main.js"))
                .withArgument(GeneralServerFlag.LOG_LEVEL,"info")
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withLogFile(new File("./logs/WebAppExerciseLogs.log"));
        service=AppiumDriverLocalService.buildService(appiumServiceBuilder);
        service.start();

        DesiredCapabilities capabilities=new DesiredCapabilities();
        capabilities.setCapability("appium:deviceName","emulator-5554");
        capabilities.setCapability("appium:platformName","Android");
        capabilities.setCapability("appium:platformVersion","16");
        capabilities.setCapability("appium:app","./apk/WebApp.apk");
        capabilities.setCapability("appium:appPackage","com.example.webapplicationnew");
        capabilities.setCapability("appium:appActivity","com.example.myapplication3.MainActivity ");
    }
}
