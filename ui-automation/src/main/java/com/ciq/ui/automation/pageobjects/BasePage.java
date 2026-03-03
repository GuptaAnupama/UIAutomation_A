package com.ciq.ui.automation.pageobjects;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.ciq.ui.automation.driver.PlaywrightManager;
import com.ciq.ui.automation.reports.ExtentLogger;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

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
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        page.waitForTimeout(1000);
        elem.click();
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }
    
    protected void doClickByRoleAndText(String text, String elementName) {
        Locator elem = page().getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions().setHasText(text));
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        elem.click();
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }
    
    protected void doClickRadioButton(String text, String elementName) {
        Locator elem = page().getByRole(AriaRole.RADIO,new Page.GetByRoleOptions().setName(text));
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        elem.check(); 
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }

    protected void doClickWithRetry(String locator, String elementName, int retries) {
        for (int i = 0; i < retries; i++) {
            try {
                Locator elem = page().locator(locator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
                elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
                elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
                elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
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
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        elem.clear();
        elem.fill(inputText);
        ExtentLogger.pass("Entered '" + inputText + "' successfully in " + elementName, true);
    }

    protected void doInputWithoutClear(String locator, String inputText, String elementName) {
        Locator elem = page().locator(locator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(510000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(510000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        elem.fill(inputText);
        ExtentLogger.pass("Entered '" + inputText + "' successfully in " + elementName, true);
    }

    protected String doRandomInput(String locator, String elementName) {
        String randomText = "TestData_" + new Random().nextInt(10000);
        Locator elem = page().locator(locator);
        elem.fill(randomText);
        ExtentLogger.pass("Entered random text '" + randomText + "' successfully in " + elementName, true);
        return randomText;
    }

    protected void doClear(String locator, String elementName) {
        Locator elem = page().locator(locator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        elem.clear();
        ExtentLogger.pass("Cleared text in " + elementName, true);
    }

    public void clearInput(String locator, String elementName) {
        Locator input = page.locator(locator);
        input.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        input.fill("");
        ExtentLogger.pass("Cleared value in " + elementName, true);
    }

    
    
/** ------------------------------------- DROPDOWN HANDLING ------------------------------------ **/

    protected void selectDropdownOption(String locator, String optionText, String elementName) {
        try {
            Locator option = page().locator(locator).filter(new Locator.FilterOptions().setHasText(optionText)).first();
<<<<<<< Updated upstream
<<<<<<< Updated upstream
            option.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
            option.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
            option.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
            option.click();
            ExtentLogger.pass("Selected '" + optionText + "' from " + elementName, true);
        } catch (Exception e) {
            ExtentLogger.fail("Unable to select '" + optionText + "' from " + elementName + " - " + e.getMessage(), true);
            throw e;
        }
    }
     
    public String selectFirstDifferentOption(String dropdownLocator, String selectedValueLocator, String optionsLocator) {
        Locator selectedVal = page.locator(selectedValueLocator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        selectedVal.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
        selectedVal.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
>>>>>>> Stashed changes
=======
=======
        selectedVal.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
>>>>>>> Stashed changes
        page.waitForTimeout(1000);
        String current = selectedVal.textContent().trim();

        Locator dropdown = page.locator(dropdownLocator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        dropdown.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        dropdown.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        dropdown.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        dropdown.click();

        Locator options = page.locator(optionsLocator);
        page.waitForTimeout(1000);   // small buffer
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        options.last().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        options.last().waitFor(new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE));
=======
        options.last().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes

        int count = options.count();
        if (count == 0) {
            throw new RuntimeException("No options found in dropdown!");
        }
        for (int i = 0; i < count; i++) {
            String text = options.nth(i).textContent().trim();
            if (!text.equalsIgnoreCase(current) && !text.isEmpty()) {
                options.nth(i).click();
                return text;
            }
        }
        throw new RuntimeException("No different option found from: " + current);
    }

    
  
    
/** ------------------------------------- CHECKBOX / RADIO ------------------------------------- **/
    
    private String getCellTextOrEmpty(Locator locator, int index) {
        String value = locator.nth(index).textContent();
        return value == null ? "" : value.trim();
    }   
    
    protected Map<String, String> doRetrieveValues(String statusLocator,String checkboxLocator,String idLocator,String columnLocator,String expectedStatus) {
    	page.waitForTimeout(2000);
        Locator status = page.locator(statusLocator);
        Locator checkboxes = page.locator(checkboxLocator);
        Locator ids = page.locator(idLocator);
        Locator column = page.locator(columnLocator);


        Map<String, String> result = new HashMap<>();
        int count = status.count();
        int selected = 0;
        	for (int i = 0; i < count; i++) {
        		String currentStatus = status.nth(i).textContent().trim();
        			if (currentStatus.equalsIgnoreCase(expectedStatus) && selected < 3) {
        				checkboxes.nth(i).click();
        				String idValue = ids.nth(i).textContent().trim();
        				//String colValue = column.nth(i).textContent().trim();
        				String colValue = getCellTextOrEmpty(column, i);
        				result.put(idValue, colValue);
        				selected++;
        			}
        			if (selected == 3) break;
        	}
        	return result;
    }
    
    protected List<String> doSelectCheckboxeswithConditions(String statusLocator, String checkboxLocator, String titleLocator, String condition) {
    	page.waitForSelector(statusLocator);
        Locator statusList = page.locator(statusLocator);
        Locator checkboxList = page.locator(checkboxLocator);
        Locator title = page.locator(titleLocator);
        
        List<String> list = new ArrayList<>();
        int count = statusList.count();
        int selected = 0;
        for (int i = 0; i < count; i++) {
            String statusText = statusList.nth(i).textContent().trim();
            	if (statusText.contains(condition) && selected < 3) {
            		Locator checkbox = checkboxList.nth(i);
            		checkbox.click();  // Playwright auto-waits
            		String titleValue = title.nth(i).textContent().trim();
            		list.add(titleValue);
            		selected++;
            	}
        	}
        return list;
    }
    
    public String setRandomValue1To20Different(String locator) {
        Locator input = page.locator(locator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        input.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
        input.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
>>>>>>> Stashed changes
=======
=======
        input.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
>>>>>>> Stashed changes

        String currentVal = "";
        try {
            currentVal = input.inputValue().trim();
        } catch (Exception e) {
            System.out.println("Unable to read current value, assuming empty.");
        }

        int currentValue = currentVal.isEmpty() ? -1 : Integer.parseInt(currentVal);
        int newValue;
        Random random = new Random();
        do {
            newValue = random.nextInt(20) + 1;
        } while (newValue == currentValue);

        input.click();
        input.press("Control+A");
        input.press("Delete");
        input.pressSequentially(String.valueOf(newValue));
        input.blur();  
        return(String.valueOf(newValue));
    }

    
    

/** ------------------------------------ MOUSE ACTIONS ------------------------------------------- **/

    protected void hoverElement(String locator, String elementName) {
        Locator elem = page().locator(locator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        elem.hover();
        ExtentLogger.pass("Hovered on " + elementName, true);
    }

    protected void moveToAndClick(String locator, String elementName) {
        Locator elem = page().locator(locator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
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
    
    public static String generateEmail() {
        int randomNum = new Random().nextInt(10000);
        return "ragini+" + randomNum + "@constructiviq.com";
    }

    public static String randomName(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
	        for (int i = 0; i < length; i++) {
	            sb.append(chars.charAt(random.nextInt(chars.length())));
	        }
        return sb.toString();
    }
    
    protected String getPageTitle() {
        return page().title();
    }

    protected String getPageURL() {
        return page().url();
    }

    protected void scrollIntoViewA(String locator) {
        page().locator(locator).scrollIntoViewIfNeeded();
    }
    
    protected void scrollIntoView(String locator) {
        Locator element = page.locator(locator);
        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED).setTimeout(10000));
        element.scrollIntoViewIfNeeded();
    }

    protected void zoomOut(double percent) {
        page().evaluate("document.body.style.zoom='" + percent + "%'");
    }

    
/** --------------------------------------------- TEXT & VALIDATIONS ---------------------------------- **/

    protected String getText(String locator) {
        Locator elem = page().locator(locator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(5000));
=======
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        return elem.textContent();
    }

    protected boolean isElementVisible(String locator) {
<<<<<<< Updated upstream
<<<<<<< Updated upstream
    	Locator element = page().locator(locator);
    	element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000));
    	return element.isVisible();
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
       	        Locator element = page().locator(locator);
    	        element.waitFor(new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE));
    	        return element.isVisible();
=======
    	Locator element = page().locator(locator);
    	element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000));
    	return element.isVisible();
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
    }
    
    protected boolean waitForElementVisible(String locator, int timeoutMs) {
        try {
            page().waitForSelector(locator,new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(timeoutMs));
            return true;
        } catch (PlaywrightException e) {
            return false;
        }
    }

    protected List<Locator> filterElements(String locator, String text) {
        return page().locator(locator).all().stream().filter(e -> e.textContent().contains(text)).collect(Collectors.toList());
    }
      
    protected List<String> getTextList(String locator) {
        Locator elements = page.locator(locator);
        elements.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000));
        return elements.allInnerTexts().stream().map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }
  
    public <T extends Comparable<? super T>> List<T> validateSort(String headerLocator,String valuesLocator,Function<String, T> mapper) {
    	page.locator(headerLocator).click();
    	List<T> ascUI = page.locator(valuesLocator).allTextContents().stream().map(mapper).collect(Collectors.toList());
    	page.waitForTimeout(500);
    	
    	List<T> sortedAsc = new ArrayList<>(ascUI);
    	Collections.sort(sortedAsc);
    	return sortedAsc;
    }
    
   

/** --------------------------------------------- KEYBOARD & UPLOAD --------------------------------------- **/

    protected void pressEnterKey(String locator) {
        Locator elem = page().locator(locator);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
=======
<<<<<<< Updated upstream
=======
>>>>>>> Stashed changes
        elem.waitFor((new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE)));
=======
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000)));
>>>>>>> Stashed changes
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        elem.press("Enter");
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
