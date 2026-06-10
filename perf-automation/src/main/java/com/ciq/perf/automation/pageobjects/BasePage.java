package com.ciq.perf.automation.pageobjects;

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

import com.ciq.perf.automation.driver.PlaywrightManager;
import com.ciq.perf.automation.reports.ExtentLogger;
import com.ciq.perf.automation.utils.WaitUtils;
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
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
        //page.waitForTimeout(1000);
        elem.click();
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }
    
    protected void doClickByRoleAndText(String text, String elementName) {
        Locator elem = page().getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions().setHasText(text));
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
        elem.click();
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }
    
    protected void doClickRadioButton(String text, String elementName) {
        Locator elem = page().getByRole(AriaRole.RADIO,new Page.GetByRoleOptions().setName(text));
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
        elem.check(); 
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }

    protected void doClickWithRetry(String locator, String elementName, int retries) {
        for (int i = 0; i < retries; i++) {
            try {
                Locator elem = page().locator(locator);
                elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
                elem.click();
                ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
                return;
            } catch (Exception e) {
                if (i == retries - 1)
                    throw e;
               // page().waitForTimeout(1000);
            }
        }
    }

/** --------------------------------------- INPUT METHODS --------------------------------------- **/

    protected void doInputWithClear(String locator, String inputText, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
        //elem.clear();
        elem.fill(inputText);
        ExtentLogger.pass("Entered '" + inputText + "' successfully in " + elementName, true);
    }

    protected void doInputWithoutClear(String locator, String inputText, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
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
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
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
            option.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
            option.click();
            ExtentLogger.pass("Selected '" + optionText + "' from " + elementName, true);
        } catch (Exception e) {
            //ExtentLogger.fail("Unable to select '" + optionText + "' from " + elementName + " - " + e.getMessage(), true);
            throw e;
        }
    }
    
    
    protected void selectDropdownOptionWithText(String locator, String optionText, String elementName) {
        try {
        	page().locator("//input[@type='search' and @id='company']").fill(optionText);
        	Locator dropdown = page().locator(".ant-select-dropdown"); // visible dropdown
        	Locator option = dropdown.locator(".ant-select-item-option-content").filter(new Locator.FilterOptions().setHasText(optionText));
        	option.click();
            ExtentLogger.pass("Selected '" + optionText + "' from " + elementName, true);
        } catch (Exception e) {
            ExtentLogger.fail("Unable to select '" + optionText + "' from " + elementName + " - " + e.getMessage(), true);
            throw e;
        }
    }
    
     
    public String selectFirstDifferentOption(String dropdownLocator, String selectedValueLocator, String optionsLocator) {
    	page.waitForTimeout(1000);
        Locator selectedVal = page.locator(selectedValueLocator);
        selectedVal.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
        String current = selectedVal.textContent().trim();
        //System.out.println("Current selected value: " + current);

        Locator dropdown = page.locator(dropdownLocator);
        dropdown.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
        dropdown.click();

        Locator options = page.locator(optionsLocator);
        page.waitForTimeout(1000);   // small buffer
        options.last().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

        int count = options.count();
        if (count == 0) {
            throw new RuntimeException("No options found in dropdown!");
        }
        for (int i = 0; i < count; i++) {
            String text = options.nth(i).textContent().trim();
            //System.out.println("Option " + i + ": " + text);
            if (!text.equalsIgnoreCase(current) && !text.isEmpty()) {
                options.nth(i).click();
                return text;
            }
        }
        throw new RuntimeException("No different option found from: " + current);
    }
    
   public String selectFirstDifferentOptionLogic(String dropdownLocator,String selectedValueLocator,String optionsLocator) throws InterruptedException {

    	String current = null;
    	page.waitForTimeout(1000);
    	// Step 1: Try to get current value safely
    	if (selectedValueLocator != null && !selectedValueLocator.isEmpty()) {
    		Locator selectedVal = page.locator(selectedValueLocator);

    		if (selectedVal.count() > 0 && selectedVal.first().isVisible()) {
    			current = selectedVal.first().textContent();
    			if (current != null) {
    				current = current.trim();
    			}
    		}
    	}
    	
    	// Step 2: Open dropdown
    	Locator dropdown = page.locator(dropdownLocator);
    	dropdown.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
    	dropdown.click();
    	page.waitForTimeout(1000);
    	// Step 3: Wait for options
    	Locator options = page.locator(optionsLocator);
    	options.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

    	int count = options.count();
    	if (count == 0) {
    		throw new RuntimeException("No options found in dropdown!");
    	}

    	// Step 4: Select logic
    	for (int i = 0; i < count; i++) {
    		Locator option = options.nth(i);
    		String text = option.textContent();

    		if (text != null) {
    			text = text.trim();
    		}

    		// Case 1: No current value → pick first non-empty
    		if (current == null || current.isEmpty()) {
    			if (text != null && !text.isEmpty()) {
    				option.click();
    				return text;
    			}
    		}

    		// Case 2: Pick different value
    		else if (!text.equalsIgnoreCase(current) && !text.isEmpty()) {
    			option.click();
    			return text;
    		}
    	}

    	throw new RuntimeException("No suitable option found. Current value: " + current);
    }
  
    
/** ------------------------------------- CHECKBOX / RADIO ------------------------------------- **/
    
    private String getCellTextOrEmpty(Locator locator, int index) {
        if (locator.count() <= index) {
            return "";
        }
        String value = locator.nth(index).textContent();
        return value == null ? "" : value.trim();
    }  
    
    protected Map<String, String> doRetrieveValues(String statusLocator,String checkboxLocator,String idLocator,String columnLocator,String expectedStatus) {
    	WaitUtils.waitForPageLoad(page);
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
    	page.waitForSelector(statusLocator, new Page.WaitForSelectorOptions().setTimeout(10000).setState(WaitForSelectorState.VISIBLE));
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
        input.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));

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

    protected void hoverElement1(String locator, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

        elem.scrollIntoViewIfNeeded(); // 🔥 critical for hover
        elem.hover(new Locator.HoverOptions().setForce(true)); // helps when overlay issues exist
        ExtentLogger.pass("Hovered on " + elementName, true);
    }
    
    protected void hoverElement(String locator, String elementName) {
        Locator element = getReadyElement(locator);
        element.scrollIntoViewIfNeeded();
        page().waitForTimeout(200);
        element.hover(new Locator.HoverOptions().setForce(true));
        ExtentLogger.pass("Hovered on " + elementName, true);
    }

    protected void moveToAndClick(String locator, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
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
        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED).setTimeout(60000));
        element.scrollIntoViewIfNeeded();
    }

    protected void zoomOut(double percent) {
        page().evaluate("document.body.style.zoom='" + percent + "%'");
    }

    
/** --------------------------------------------- TEXT & VALIDATIONS ---------------------------------- **/

    protected String getText(String locator) {
        Locator elem = page().locator(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        return elem.textContent();
    }

    protected boolean isElementVisible(String locator) {
    	Locator element = page().locator(locator);
    	element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
    	return element.isVisible();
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
        elements.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        return elements.allInnerTexts().stream().map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }
  
    public <T extends Comparable<? super T>> List<T> validateSort(String headerLocator,String valuesLocator,Function<String, T> mapper) {
    	page.locator(headerLocator).click();
    	List<T> ascUI = page.locator(valuesLocator).allTextContents().stream().map(mapper).collect(Collectors.toList());
    	page.waitForTimeout(1000);
    	
    	List<T> sortedAsc = new ArrayList<>(ascUI);
    	Collections.sort(sortedAsc);
    	return sortedAsc;
    }
    
   

/** --------------------------------------------- KEYBOARD & UPLOAD --------------------------------------- **/

    protected void pressEnterKey(String locator) {
        Locator elem = page().locator(locator);
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
        elem.press("Enter");
    }

    protected void uploadFileDirect(String locator, String filePath) throws IOException {
        File file = new File(filePath);
        page().locator(locator).setInputFiles(Paths.get(file.getAbsolutePath()));
        ExtentLogger.pass("File uploaded successfully via Playwright API: " + file.getName(), true);
    }

    public Locator getReadyElement(String locator) {
        Locator element = page().locator(locator);
        element.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        Locator readyElement = element.first();
        readyElement.scrollIntoViewIfNeeded();
        return readyElement;
    }
}
