package org.appium.android.tutorials.test.topic1nativeappautomationwithappium.demo;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.annotations.*;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

public class Demo2_InstallUninstallNativeApp {

    String userHome = System.getProperty("user.home");

    private AppiumDriverLocalService service;
    private AndroidDriver driver;

    @BeforeClass
    public void StartAppiumServer(){
        AppiumServiceBuilder  localService=new AppiumServiceBuilder()
                .usingPort(4723)
                .withIPAddress("127.0.0.1")
                .withAppiumJS(new File(userHome + "\\AppData\\Roaming\\npm\\node_modules\\appium\\build\\lib\\main.js"))
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE);
//                .withArgument(GeneralServerFlag.LOG_LEVEL, "info")
//                .withLogFile(new File("appium.log"));
        service=AppiumDriverLocalService.buildService(localService);
        service.start();
        if (service.isRunning()) {
            System.out.println("Appium server started at: " + service.getUrl());
        } else {
            throw new RuntimeException("Failed to start Appium server");
        }
    }

    @Test(priority = 1)
    public void launchDemosApiApp(){
        DesiredCapabilities capabilities=new DesiredCapabilities();
        capabilities.setCapability("platformName","Android");
        capabilities.setCapability("appium:automationName","UiAutomator2");
        capabilities.setCapability("appium:deviceName","emulator-5554");
        capabilities.setCapability("appium:noReset",true);
        capabilities.setCapability("appium:platformVersion","16");

        try {
            driver=new AndroidDriver(new URL(service.getUrl().toString()),capabilities);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }

        System.out.printf("current Activity %s%n", driver.currentActivity());
    }

    @Test(priority = 2)
    public void installNativeApp(){
        driver.installApp("./apk/ApiDemos.apk");
        System.out.printf("Is ApiDemos.apk installed ? %n%s%n",driver.isAppInstalled("io.appium.android.apis"));
        driver.activateApp("io.appium.android.apis");
    }

    @Test(priority = 3)
    public void unInstallNativeApp(){
        driver.terminateApp("io.appium.android.apis");
        driver.removeApp("io.appium.android.apis");
        System.out.printf("Is ApiDemos.apk installed ? %n%s%n",driver.isAppInstalled("io.appium.android.apis"));

    }

    @AfterClass
    public void teardown(){
        if (driver != null) {
            driver.quit();
        }
        if (service != null && service.isRunning()) {
            service.stop();
        }
    }

}
