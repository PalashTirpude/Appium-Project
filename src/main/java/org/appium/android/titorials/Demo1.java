package org.appium.android.titorials;

import java.net.MalformedURLException;
import java.net.URL;

import org.openqa.selenium.remote.DesiredCapabilities;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;

public class Demo1 {
	
    public static void main(String[] args) throws MalformedURLException {
        // Start Appium server
        AppiumDriverLocalService service = new AppiumServiceBuilder()
            .withIPAddress("127.0.0.1")
            .usingPort(4723)
            .build();
        service.start();

        try {
            // Set Desired Capabilities (new way with Options)
            UiAutomator2Options options = new UiAutomator2Options();
            options.setPlatformName("Android");
            options.setDeviceName("emulator-5554 ");
            options.setAutomationName("UiAutomator2");
            options.setAppPackage("com.google.android.apps.chrome");
            options.setAppActivity("com.google.android.apps.chrome.Main}");
            // Create Driver
            AndroidDriver driver = new AndroidDriver(new URL(service.getUrl().toString()), options);

            // Your test steps here
            System.out.println("App launched successfully!");
            
            driver.get("https://www.google.com/");
            System.out.println(driver.getCurrentUrl());

            // Quit driver after test
            driver.quit();
        } finally {
            // Stop Appium server
            service.stop();
            System.out.println("Appium server stopped!");
        }
    }

}
