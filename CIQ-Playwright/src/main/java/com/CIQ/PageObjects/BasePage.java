package com.CIQ.PageObjects;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.CIQ.Driver.PlaywrightManager;
import com.CIQ.Reports.ExtentLogger;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class BasePage {

	protected Page page;

    public BasePage() {
        this.page = PlaywrightManager.getPage();
    }

    protected Page page() {
        return this.page;
    }

/** ----------------------------------- BASIC CLICK METHODS ------------------------------------ **/

    protected void doClick(String locator, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.click();
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }
    
    protected void doClickByRoleAndText(String text, String elementName) {
        Locator elem = page().getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions().setHasText(text));
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.click();
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }
    
    protected void doClickRadioButton(String text, String elementName) {
        Locator elem = page().getByRole(AriaRole.RADIO,new Page.GetByRoleOptions().setName(text));
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.check(); 
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }

    protected void doClickWithRetry(String locator, String elementName, int retries) {
        for (int i = 0; i < retries; i++) {
            try {
                Locator elem = page().locator(locator);
                elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
                elem.click();
                ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
                return;
            } catch (Exception e) {
                if (i == retries - 1)
                    throw e;
                page().waitForTimeout(1000);
            }
        }
    }

/** --------------------------------------- INPUT METHODS --------------------------------------- **/

    protected void doInputWithClear(String locator, String inputText, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.clear();
        elem.fill(inputText);
        ExtentLogger.pass("Entered '" + inputText + "' successfully in " + elementName, true);
    }

    protected void doInputWithoutClear(String locator, String inputText, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.fill(inputText);
        ExtentLogger.pass("Entered '" + inputText + "' successfully in " + elementName, true);
    }

    protected void doRandomInput(String locator, String elementName) {
        String randomText = "TestData_" + new Random().nextInt(10000);
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.fill(randomText);
        ExtentLogger.pass("Entered random text '" + randomText + "' successfully in " + elementName, true);
    }

    protected void doClear(String locator, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.clear();
        ExtentLogger.pass("Cleared text in " + elementName, true);
    }

/** ------------------------------------- DROPDOWN HANDLING ------------------------------------ **/

    protected void selectDropdownOption(String locator, String optionText, String elementName) {
        try {
            Locator option = page()
                    .locator(locator)
                    .filter(new Locator.FilterOptions().setHasText(optionText))
                    .first();

            // Wait until the option is visible & attached before clicking
            option.waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE));

            option.click();

            ExtentLogger.pass("Selected '" + optionText + "' from " + elementName, true);

        } catch (Exception e) {
            ExtentLogger.fail("Unable to select '" + optionText + "' from " + elementName 
                    + " - " + e.getMessage(), true);
            throw e; // rethrow so test fails visibly
        }
    }

    
    
/** ------------------------------------- CHECKBOX / RADIO ------------------------------------- **/

    protected void selectFirstNCheckboxes(String locator, int count, String elementName) {
        List<Locator> checkboxes = page().locator(locator).all();
        int selected = 0;
        for (Locator box : checkboxes) {
            if (!box.isChecked()) {
                box.click();
                selected++;
                if (selected >= count) break;
            }
        }
        ExtentLogger.pass("Selected " + count + " checkboxes for " + elementName, true);
    }

/** ------------------------------------ MOUSE ACTIONS ------------------------------------------- **/

    protected void hoverElement(String locator, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.hover();
        ExtentLogger.pass("Hovered on " + elementName, true);
    }

    protected void moveToAndClick(String locator, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.hover();
        elem.click();
        ExtentLogger.pass("Moved to and clicked on " + elementName, true);
    }

/** ------------------------------------------------ PAGE ACTIONS ---------------------------------- **/

    protected void refreshPage() {
        page().reload();
        page().waitForLoadState();
        ExtentLogger.pass("Page refreshed successfully", true);
    }

    protected String randomValues() {
		String text = ("TestName" + "_" + (int)(Math.random()*10000));
		return text;
	}
    protected String getPageTitle() {
        return page().title();
    }

    protected String getPageURL() {
        return page().url();
    }

    protected void scrollIntoView(String locator) {
        page().locator(locator).scrollIntoViewIfNeeded();
    }

    protected void zoomOut(double percent) {
        page().evaluate("document.body.style.zoom='" + percent + "%'");
    }

/** --------------------------------------------- TEXT & VALIDATIONS ---------------------------------- **/

    protected String getText(String locator) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(1000));
        return elem.textContent();
    }

    protected boolean isElementVisible(String locator) {
    	 try {
    	        Locator element = page().locator(locator);
    	        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    	        return element.isVisible();

    	    } catch (Exception e) {
    	        return false;
    	    }
    }

    protected List<String> getElementsText(String locator) {
        return page().locator(locator).allTextContents();
    }

    protected List<Locator> filterElements(String locator, String text) {
        return page().locator(locator)
                .all()
                .stream()
                .filter(e -> e.textContent().contains(text))
                .collect(Collectors.toList());
    }

/** --------------------------------------------- KEYBOARD & UPLOAD --------------------------------------- **/

    protected void pressEnterKey(String locator) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        elem.press("Enter");
    }

    protected void uploadFileUsingRobot(String filePath) throws AWTException {
        Robot rb = new Robot();
        StringSelection str = new StringSelection(filePath);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(str, null);
        rb.delay(200);
        rb.keyPress(KeyEvent.VK_CONTROL);
        rb.keyPress(KeyEvent.VK_V);
        rb.keyRelease(KeyEvent.VK_V);
        rb.keyRelease(KeyEvent.VK_CONTROL);
        rb.keyPress(KeyEvent.VK_ENTER);
        rb.keyRelease(KeyEvent.VK_ENTER);
        ExtentLogger.pass("File uploaded successfully: " + filePath, true);
    }

    protected void uploadFileDirect(String locator, String filePath) throws IOException {
        File file = new File(filePath);
        page().locator(locator).setInputFiles(Paths.get(file.getAbsolutePath()));
        ExtentLogger.pass("File uploaded successfully via Playwright API: " + file.getName(), true);
    }

   
/** -------------------------------------------------- WINDOW HANDLING --------------------------------------------- **/

    protected void switchToWindow(int index) {
        List<Page> pages = PlaywrightManager.getContext().pages();
        if (index < pages.size()) {
            PlaywrightManager.setPage(pages.get(index));
            ExtentLogger.pass("Switched to window index: " + index, true);
        } else {
            ExtentLogger.fail("Window index " + index + " not available");
        }
    }
}
