package com.example;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.android.AndroidDriver;

public class Twocents_goingwell {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public Twocents_goingwell(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(20));
    }

    public void runFlow() {
        System.out.println("Login completed");

        System.out.println(
                "Step 1: Select Twocents business manually. "
                        + "Waiting 15 seconds...");

        pause(15000);

        System.out.println("Twocents business selected");
        System.out.println("Waiting for Going Well home item");

        waitForText("Going");

        System.out.println("Step 2: Verify Going Well task");
        verifyGoingWellTask();

        System.out.println("Step 3: Validate snapshot");
        validateSnapshot();

        System.out.println("Step 4: Download snapshot");
        downloadSnapshot();

        System.out.println("Step 5: Validate Last 7 Days");

        tapText("Last 7 Days");

        printCard(
                "Reputation Saves",
                "[\\d,]+\\s+Saves?",
                "Unhappy customers");

        printCard(
                "Feedback Volume",
                "(?i)[\\d,]+(st|nd|rd|th)\\s+place",
                "Out of all businesses");

        /*
         * Average Satisfaction has a dynamic description.
         * An empty expected description means it only needs
         * to contain a non-empty description.
         */
        printCard(
                "Average Satisfaction",
                "\\d+(\\.\\d+)?%",
                "");

        printCardIfPresent(
                "Customers Cared For",
                "\\d+(\\.\\d+)?%",
                "feedback has been thanked");

        printCard(
                "Customer Connections Made",
                "[\\d,]+",
                "customers you have thanked");

        System.out.println("Step 6: Validate All Time");

        scrollDownToText("All Time");
        tapText("All Time");

        printCard(
                "Reputation Saves",
                "[\\d,]+\\s+Saves?",
                "Unhappy customers");

        printCardIfPresent(
                "Customers Cared For",
                "\\d+(\\.\\d+)?%",
                "feedback has been thanked");

        printCard(
                "Customer Connections Made",
                "[\\d,]+",
                "customers you have thanked");

        System.out.println(
                "Going Well full flow completed");
    }

    private void verifyGoingWellTask() {
        scrollToText("Going");

        if (isTextVisible("Completed")) {
            System.out.println(
                    "Going Well already completed");
            return;
        }

        findText("Incomplete");

        System.out.println(
                "Going Well is incomplete");

        tapText("Incomplete");
        findText("Quick Thanks");

        String caption =
                findText(
                        "Quickly acknowledge customers")
                        .getText();

        System.out.println(
                "Quick Thanks Caption: " + caption);

        tapText("Thank All");
        pause(3000);

        scrollToText("Going");
        findText("Completed");

        System.out.println(
                "Going Well completed");
    }

    private void validateSnapshot() {
        findText("Centsei's Snapshot");

        findText(
                "A quick overview of your feedback "
                        + "performance and key metrics");

        findText("Last 7 Days");
        findText("All Time");

        System.out.println("Snapshot validated");
    }

    private void downloadSnapshot() {
        Dimension size =
                driver.manage().window().getSize();

        tapByPoint(
                (int) (size.getWidth() * 0.96),
                (int) (size.getHeight() * 0.08));

        System.out.println("Download icon clicked");

        pause(3000);

        if (!tapTextIfPresent("USE THIS FOLDER")) {
            tapByPoint(
                    size.getWidth() / 2,
                    (int) (size.getHeight() * 0.96));
        }

        System.out.println("Use this folder clicked");

        pause(1000);

        if (tapTextIfPresent("ALLOW")) {
            System.out.println("Allow clicked");
        }

        pause(2000);
    }

    private void printCard(
            String title,
            String valuePattern,
            String descriptionText) {

        scrollToText(title);

        List<WebElement> cardDetails =
                waitForCardDetails(title);

        WebElement value =
                cardDetails.get(0);

        WebElement description =
                cardDetails.get(1);

        String actualValue =
                value.getText().trim();

        String actualDescription =
                description.getText().trim();

        if (!actualValue.matches(valuePattern)) {
            throw new RuntimeException(
                    title
                            + " value not matched: "
                            + actualValue);
        }

        if (actualDescription.isEmpty()) {
            throw new RuntimeException(
                    title + " description is empty");
        }

        if (!descriptionText.isEmpty()
                && !actualDescription.contains(
                        descriptionText)) {

            throw new RuntimeException(
                    title
                            + " description not matched: "
                            + actualDescription);
        }

        System.out.println(
                "Section: " + title);

        System.out.println(
                "Value: " + actualValue);

        System.out.println(
                "Description: " + actualDescription);
    }

    private void printCardIfPresent(
            String title,
            String valuePattern,
            String descriptionText) {

        if (!scrollToTextIfPresent(title)) {
            System.out.println(
                    "Optional section not found: "
                            + title);

            return;
        }

        printCard(
                title,
                valuePattern,
                descriptionText);
    }

    private List<WebElement> waitForCardDetails(
            String title) {

        By detailsLocator =
                By.xpath(
                        "//*[contains(@text, "
                                + xpathText(title)
                                + ")]/following::"
                                + "android.widget.TextView");

        for (int attempt = 0;
                attempt < 5;
                attempt++) {

            List<WebElement> details =
                    driver.findElements(
                            detailsLocator);

            if (details.size() >= 2
                    && details.get(0).isDisplayed()
                    && details.get(1).isDisplayed()) {

                return details;
            }

            /*
             * The title may be at the bottom of the screen
             * while its value and description are outside
             * the visible Android UI hierarchy.
             */
            swipe("up", 0.25);
            pause(500);
        }

        throw new RuntimeException(
                title
                        + " value and description "
                        + "were not visible");
    }

    private WebElement findText(String text) {
        return find(textLocator(text));
    }

    private WebElement waitForText(String text) {
        return wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(
                                textLocator(text)));
    }

    private void tapText(String text) {
        tap(textLocator(text));
    }

    private boolean tapTextIfPresent(
            String text) {

        List<WebElement> elements =
                driver.findElements(
                        textLocator(text));

        if (elements.isEmpty()) {
            return false;
        }

        try {
            elements.get(0).click();
        } catch (Exception exception) {
            Rectangle rect =
                    elements.get(0).getRect();

            tapByPoint(
                    rect.getX()
                            + rect.getWidth() / 2,
                    rect.getY()
                            + rect.getHeight() / 2);
        }

        return true;
    }

    private boolean isTextVisible(
            String text) {

        return findVisibleElement(
                textLocator(text)) != null;
    }

    private WebElement scrollToText(
            String text) {

        By locator = textLocator(text);

        /*
         * Only swipe upward while searching below.
         * This avoids triggering pull-to-refresh.
         */
        for (int i = 0; i < 8; i++) {
            WebElement visibleElement =
                    findVisibleElement(locator);

            if (visibleElement != null) {
                return visibleElement;
            }

            swipe("up");
            pause(500);
        }

        throw new RuntimeException(
                "Text not found: " + text);
    }

    private boolean scrollToTextIfPresent(
            String text) {

        By locator = textLocator(text);

        for (int i = 0; i < 8; i++) {
            WebElement visibleElement =
                    findVisibleElement(locator);

            if (visibleElement != null) {
                return true;
            }

            swipe("up");
            pause(500);
        }

        return false;
    }

    private WebElement scrollDownToText(
            String text) {

        By locator = textLocator(text);

        /*
         * Used after the Last 7 Days cards when
         * the All Time tab is above the screen.
         */
        for (int i = 0; i < 6; i++) {
            WebElement visibleElement =
                    findVisibleElement(locator);

            if (visibleElement != null) {
                return visibleElement;
            }

            swipe("down");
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

    private By textLocator(String text) {
        return By.xpath(
                "//*[contains(@text, "
                        + xpathText(text)
                        + ") or contains(@content-desc, "
                        + xpathText(text)
                        + ")]");
    }

    private WebElement find(By locator) {
        return wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(
                                locator));
    }

    private void tap(By locator) {
        WebElement element =
                wait.until(
                        ExpectedConditions
                                .elementToBeClickable(
                                        locator));

        Rectangle rect =
                element.getRect();

        tapByPoint(
                rect.getX() + rect.getWidth() / 2,
                rect.getY() + rect.getHeight() / 2);
    }

    private void tapByPoint(
            int x,
            int y) {

        HashMap<String, Object> tap =
                new HashMap<>();

        tap.put("x", x);
        tap.put("y", y);

        ((JavascriptExecutor) driver)
                .executeScript(
                        "mobile: clickGesture",
                        tap);
    }

    private void swipe(String direction) {
        swipe(direction, 0.55);
    }

    private void swipe(
            String direction,
            double percent) {

        Dimension screen =
                driver.manage().window().getSize();

        HashMap<String, Object> swipe =
                new HashMap<>();

        swipe.put(
                "left",
                (int) (screen.getWidth() * 0.10));

        swipe.put(
                "top",
                (int) (screen.getHeight() * 0.25));

        swipe.put(
                "width",
                (int) (screen.getWidth() * 0.80));

        swipe.put(
                "height",
                (int) (screen.getHeight() * 0.55));

        swipe.put("direction", direction);
        swipe.put("percent", percent);

        ((JavascriptExecutor) driver)
                .executeScript(
                        "mobile: swipeGesture",
                        swipe);
    }

    private void pause(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException exception) {
            Thread.currentThread()
                    .interrupt();

            throw new RuntimeException(
                    "Test interrupted",
                    exception);
        }
    }

    private String xpathText(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        }

        return "\"" + text + "\"";
    }

    public static void main(String[] args)
            throws Exception {

        AndroidDriver driver =
                Twocents_login.login();

        try {
            new Twocents_goingwell(driver)
                    .runFlow();
        } finally {
            driver.quit();
        }
    }
}
