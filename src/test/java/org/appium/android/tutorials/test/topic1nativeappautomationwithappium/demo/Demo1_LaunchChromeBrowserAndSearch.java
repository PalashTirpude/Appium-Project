package org.appium.android.tutorials.test.topic1nativeappautomationwithappium.demo;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.net.MalformedURLException;
import java.net.URL;

public class Demo1_LaunchChromeBrowserAndSearch {

    public static void main(String[] args) throws MalformedURLException, InterruptedException {
        DesiredCapabilities capabilities=new DesiredCapabilities();
        capabilities.setCapability("platformName", "Android");
        capabilities.setCapability("appium:automationName", "UiAutomator2");
        capabilities.setCapability("appium:deviceName", "emulator-5554");
        capabilities.setCapability("appium:noReset", false);
        capabilities.setCapability("browserName", "chrome");
        capabilities.setCapability("appium:chromedriverExecutable", "./drivers/chromedriver.exe");
        AppiumDriverLocalService service=AppiumDriverLocalService.buildDefaultService();
        service.start();
        AndroidDriver driver=new AndroidDriver(new URL("http://127.0.0.1:4723/"),capabilities);


        driver.get("http://google.com");
        //driver.findElement(By.xpath("//*[@name='q']")).sendKeys("Mobile Testing");
        driver.findElement(By.name("q")).sendKeys("Mobile Testing meaning"+ Keys.ENTER);
        Thread.sleep(6000);
        System.out.println(driver.findElement(By.xpath("//span[text()='Show more']")).getText());
        driver.quit();
        service.stop();
    }
}
