package com.example;

import java.net.MalformedURLException;
import java.net.URL;

import org.openqa.selenium.By;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.MobileBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.remote.MobileCapabilityType;

public class SauceDemoLogintest2 {

    static AndroidDriver driver;
    static WebDriverWait wait;

    public static void main(String[] args)
            throws MalformedURLException, InterruptedException {

        DesiredCapabilities dc = new DesiredCapabilities();

        dc.setCapability(MobileCapabilityType.AUTOMATION_NAME, "UiAutomator2");
        dc.setCapability(MobileCapabilityType.PLATFORM_NAME, "Android");
        dc.setCapability(MobileCapabilityType.DEVICE_NAME, "Pixel 7a");
        dc.setCapability(MobileCapabilityType.PLATFORM_VERSION, "17.0");
        dc.setCapability(MobileCapabilityType.APP,
                "/Users/ballavenkateswararao/mda-2.2.0-25.apk");

        driver = new AndroidDriver(
                new URL("http://127.0.0.1:4723"), dc);

        wait = new WebDriverWait(driver, 15);

        // Handle popup
        handlePopup();

        // Click hamburger menu
       driver.findElementByAccessibilityId("View menu").click();


        // Scroll to Login
        driver.findElement(
                MobileBy.AndroidUIAutomator(
                        "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollIntoView(new UiSelector().text(\"Log In\"));"));

        // Click Login
        driver.findElement(By.xpath("//*[@text='Log In']")).click();

        // Enter Email
        driver.findElement(By.xpath("//android.widget.EditText[1]"))
                .sendKeys("bob@example.com");

        // Enter Password
       driver.findElement(By.xpath("(//android.widget.EditText)[2]"))
      .sendKeys("10203040");

        // Click Login Button
        driver.findElement(By.xpath("//*[@text='Login']")).click();

        System.out.println("Login completed successfully");

        driver.quit();
    }

    private static void handlePopup() {

        try {
            driver.findElement(
                    By.xpath("//*[@text=\"Don't Show Again\"]"))
                    .click();
            Thread.sleep(1000);
        } catch (Exception e) {
        }

        try {
            driver.findElement(
                    By.xpath("//*[@text=\"Don't Show Again\"]"))
                    .click();
            Thread.sleep(1000);
        } catch (Exception e) {
        }
    }
}