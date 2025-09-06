package org.appium.android.titorials;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.openqa.selenium.Capabilities;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.remote.options.BaseOptions;

public class SampleTest {
	
	  private AndroidDriver driver;
	private AppiumDriverLocalService service;

	  @BeforeTest
	  public void setUp() throws MalformedURLException {
	    Capabilities options = new BaseOptions()
	      .amend("platformName", "Android")
	      .amend("appium:options"
				  , Map.ofEntries(
						  Map.entry("automationName", "UiAutomator2")
				  		, Map.entry("platformVersion", "16")
				  		, Map.entry("app", "./apk/ApiDemos.apk")
				  		, Map.entry("deviceName", "emulator-5554")
				  		, Map.entry("noReset", true)
				  		,Map.entry("adbExecTimeout", 60000)
				  )
		  );

		  service = new AppiumServiceBuilder()
				  .withIPAddress("127.0.0.1")
				  .usingPort(4723)
				  .build();
		  service.start();
	    driver = new AndroidDriver(new URL(service.getUrl().toString()), options);
	  }

	  @Test
	  public void sampleTest() {

	  }

	@AfterTest
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
		if (service != null) {
			service.stop();
		}

		// Restart emulator after test execution
		restartEmulator("emulator-5554"); // Replace with your emulator name
	}

	public void restartEmulator(String avdName) {
		try {
			// Kill emulator
			new ProcessBuilder("adb", "-s", "emulator-5554", "emu", "kill").start();
			System.out.println("Emulator killed.");

			// Wait a bit
			Thread.sleep(5000);

			// Relaunch emulator
			new ProcessBuilder("C:\\Users\\palas\\AppData\\Local\\Android\\Sdk\\emulator\\emulator.exe",
					"-avd", avdName).start();
			System.out.println("🚀 Emulator restarted: " + avdName);

		} catch (Exception e) {
			throw new RuntimeException("Failed to restart emulator.", e);
		}
	}

	public void waitForEmulatorToBoot(String deviceName) {
		try {
			System.out.println("Waiting for emulator to boot...");

			boolean bootCompleted = false;
			int maxRetries = 60; // max 60 retries (1 min)
			int retry = 0;

			while (!bootCompleted && retry < maxRetries) {
				ProcessBuilder builder = new ProcessBuilder(
						"adb", "-s", deviceName, "shell", "getprop", "sys.boot_completed");
				Process process = builder.start();

				java.io.InputStream inputStream = process.getInputStream();
				byte[] output = inputStream.readAllBytes();
				String result = new String(output).trim();

				if ("1".equals(result)) {
					bootCompleted = true;
					System.out.println("Emulator boot completed!");
				} else {
					Thread.sleep(1000); // wait 1 sec and check again
					retry++;
				}
			}

			if (!bootCompleted) {
				throw new RuntimeException("Emulator boot not completed after timeout!");
			}

		} catch (Exception e) {
			throw new RuntimeException("Failed while waiting for emulator boot.", e);
		}
	}

}
