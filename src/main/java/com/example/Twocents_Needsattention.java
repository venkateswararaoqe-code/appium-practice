package com.example;

import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.android.AndroidDriver;

public class Twocents_Needsattention {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public Twocents_Needsattention(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(30));
    }

    public void runFlow() {
        System.out.println(
                "Step 1: Select Twocents manually. Waiting 15 seconds...");

        pause(15000);

        System.out.println(
                "Step 2: Open Needs Attention");

        tap(scrollToText("Needs Attention"));

        System.out.println(
                "Step 3: Check Response Needed page");

        waitForResponseNeededPage();
        printAllVisibleText();

        Set<String> textBeforeGenerate =
                getVisibleText();

        System.out.println(
                "Step 4: Generate AI response manually");

        System.out.println(
                "1. Open Generate Response dropdown");

        System.out.println(
                "2. Select Generate with AI");

        System.out.println(
                "3. Click Generate Response");

        pause(10000);

        System.out.println(
                "Step 5: Print generated response");

        closeSpecialOfferPopupIfVisible();

        printGeneratedResponse(
                textBeforeGenerate);

        System.out.println(
                "Step 6: Open Offers");

        openOffersIfAvailable();

        System.out.println(
                "Needs Attention flow completed");
    }

    private void waitForResponseNeededPage() {
        By responsePageMarker =
                By.xpath(
                        "//*[contains(translate(@text,"
                                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                                + "'abcdefghijklmnopqrstuvwxyz'),"
                                + "'response')"
                                + " or contains(translate(@text,"
                                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                                + "'abcdefghijklmnopqrstuvwxyz'),"
                                + "'identified')"
                                + " or contains(translate("
                                + "@content-desc,"
                                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                                + "'abcdefghijklmnopqrstuvwxyz'),"
                                + "'response')]");

        try {
            WebDriverWait pageWait =
                    new WebDriverWait(
                            driver,
                            Duration.ofSeconds(10));

            WebElement element =
                    pageWait.until(
                            ExpectedConditions
                                    .visibilityOfElementLocated(
                                            responsePageMarker));

            System.out.println(
                    "Response page found: "
                            + getElementText(element));

        } catch (RuntimeException exception) {
            /*
             * Some app versions do not expose the page
             * heading to Android UiAutomator.
             */
            System.out.println(
                    "Response page heading is not exposed. "
                            + "Continuing with visible page text.");
        }
    }

    private void printAllVisibleText() {
        System.out.println(
                "----- Response Needed page -----");

        for (WebElement element :
                getTextElements()) {

            String text =
                    getElementText(element);

            if (element.isDisplayed()
                    && !text.isEmpty()) {

                System.out.println(text);
            }
        }

        System.out.println(
                "--------------------------------");
    }

    private Set<String> getVisibleText() {
        Set<String> texts =
                new HashSet<>();

        for (WebElement element :
                getTextElements()) {

            String text =
                    getElementText(element);

            if (element.isDisplayed()
                    && !text.isEmpty()) {

                texts.add(text);
            }
        }

        return texts;
    }

    private List<WebElement> getTextElements() {
        return driver.findElements(
                By.xpath(
                        "//android.widget.TextView"
                                + " | //android.widget.EditText"));
    }

    private void printGeneratedResponse(
            Set<String> textBeforeGenerate) {

        long timeout =
                System.currentTimeMillis()
                        + 20000;

        while (System.currentTimeMillis()
                < timeout) {

            for (WebElement element :
                    getTextElements()) {

                if (!element.isDisplayed()) {
                    continue;
                }

                String text =
                        getElementText(element);

                String lower =
                        text.toLowerCase();

                boolean newResponse =
                        text.length() > 20
                                && !textBeforeGenerate
                                        .contains(text);

                boolean screenLabel =
                        lower.contains(
                                "generate response")
                                || lower.contains(
                                        "generate with ai")
                                || lower.contains(
                                        "write my own response")
                                || lower.contains(
                                        "add a special offer");

                if (newResponse
                        && !screenLabel) {

                    System.out.println(
                            "AI generated response :");

                    System.out.println(text);

                    return;
                }
            }

            pause(500);
        }

        System.out.println(
                "AI generated response : text not found");
    }

    private String getElementText(
            WebElement element) {

        String text =
                element.getText();

        if (text == null
                || text.trim().isEmpty()) {

            text =
                    element.getAttribute("text");
        }

        if (text == null
                || text.trim().isEmpty()) {

            text =
                    element.getAttribute(
                            "content-desc");
        }

        return text == null
                ? ""
                : text.trim();
    }

    private void closeSpecialOfferPopupIfVisible() {
        WebElement title =
                findVisibleElement(
                        textLocator(
                                "Add a Special Offer"));

        if (title == null) {
            System.out.println(
                    "Special Offer popup not shown");

            return;
        }

        Rectangle rectangle =
                title.getRect();

        Dimension screen =
                driver.manage()
                        .window()
                        .getSize();

        tapByPoint(
                (int) (screen.getWidth()
                        * 0.79),
                rectangle.getY()
                        + rectangle.getHeight() / 2);

        pause(1000);

        System.out.println(
                "Add a Special Offer popup closed");
    }

    private void openOffersIfAvailable() {
        WebElement offers =
                findVisibleElement(
                        textLocator("Offers"));

        if (offers == null) {
            System.out.println(
                    "No offers available");

            return;
        }

        tap(offers);

        pause(1000);

        WebElement foodOffer =
                findVisibleElement(
                        textLocator(
                                "30% off on food"));

        if (foodOffer != null) {
            tap(foodOffer);

            System.out.println(
                    "Selected offer: "
                            + "30% off on food");
        } else {
            System.out.println(
                    "No offers available");
        }
    }

    private WebElement scrollToText(
            String text) {

        By locator =
                textLocator(text);

        for (int i = 0; i < 10; i++) {
            WebElement element =
                    findVisibleElement(
                            locator);

            if (element != null) {
                return element;
            }

            swipeUp();

            pause(500);
        }

        throw new RuntimeException(
                "Text not found: " + text);
    }

    private WebElement findVisibleElement(
            By locator) {

        for (WebElement element :
                driver.findElements(locator)) {

            if (element.isDisplayed()) {
                return element;
            }
        }

        return null;
    }

    private By textLocator(
            String text) {

        String lower =
                text.toLowerCase();

        return By.xpath(
                "//*[contains(translate(@text,"
                        + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                        + "'abcdefghijklmnopqrstuvwxyz'),'"
                        + lower
                        + "') or contains(translate("
                        + "@content-desc,"
                        + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                        + "'abcdefghijklmnopqrstuvwxyz'),'"
                        + lower
                        + "')]");
    }

    private void tap(
            WebElement element) {

        try {
            element.click();

        } catch (Exception exception) {
            Rectangle rectangle =
                    element.getRect();

            tapByPoint(
                    rectangle.getX()
                            + rectangle.getWidth() / 2,
                    rectangle.getY()
                            + rectangle.getHeight() / 2);
        }
    }

    private void tapByPoint(
            int x,
            int y) {

        HashMap<String, Object> arguments =
                new HashMap<>();

        arguments.put("x", x);
        arguments.put("y", y);

        ((JavascriptExecutor) driver)
                .executeScript(
                        "mobile: clickGesture",
                        arguments);
    }

    private void swipeUp() {
        Dimension screen =
                driver.manage()
                        .window()
                        .getSize();

        HashMap<String, Object> arguments =
                new HashMap<>();

        arguments.put(
                "left",
                (int) (screen.getWidth()
                        * 0.10));

        arguments.put(
                "top",
                (int) (screen.getHeight()
                        * 0.25));

        arguments.put(
                "width",
                (int) (screen.getWidth()
                        * 0.80));

        arguments.put(
                "height",
                (int) (screen.getHeight()
                        * 0.55));

        arguments.put(
                "direction",
                "up");

        arguments.put(
                "percent",
                0.50);

        ((JavascriptExecutor) driver)
                .executeScript(
                        "mobile: swipeGesture",
                        arguments);
    }

    private void pause(
            long milliseconds) {

        try {
            Thread.sleep(
                    milliseconds);

        } catch (InterruptedException exception) {
            Thread.currentThread()
                    .interrupt();

            throw new RuntimeException(
                    "Test interrupted",
                    exception);
        }
    }

    public static void main(
            String[] args)
            throws Exception {

        AndroidDriver driver =
                Twocents_login.login();

        try {
            new Twocents_Needsattention(
                    driver).runFlow();


        } finally {
            driver.quit();
        }
    }
}


