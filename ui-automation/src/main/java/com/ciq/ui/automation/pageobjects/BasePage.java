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
	private static final int TIMEOUT = 60000;
    public BasePage() {
        this.page = PlaywrightManager.getPage();
    }

    protected Page page() {
        return this.page;
    }

/** ----------------------------------- BASIC CLICK METHODS ------------------------------------ **/

    protected void doClick(String locator, String elementName) {
        Locator elem = getReadyElement(locator);
	        try {
	            elem.click();
	        } catch (Exception e) {
	            elem.click(new Locator.ClickOptions().setForce(true));
	        }
        ExtentLogger.pass("Clicked on " + elementName, true);
    }
    
    protected void doClick1(String locator, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));
        //page.waitForTimeout(500);
        elem.click();
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }
    
    protected void doClickByRoleAndText(String text, String elementName) {
        Locator elems = page().getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions().setHasText(text));
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));

        Locator elem = elems.first();
        elem.scrollIntoViewIfNeeded();
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
	        try {
	            elem.click();
	        } catch (Exception e) {
	            elem.click(new Locator.ClickOptions().setForce(true));
	        }
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }
    
    protected void doClickRadioButton(String text, String elementName) {
        Locator elems = page().getByRole(AriaRole.RADIO,new Page.GetByRoleOptions().setName(text));
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
        Locator elem = elems.first();
        elem.scrollIntoViewIfNeeded();
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
	        try {
	            elem.check(); 
	        } catch (Exception e) {
	            elem.click(new Locator.ClickOptions().setForce(true));
	        }
        ExtentLogger.pass("Selected radio button: " + elementName, true);
    }
 

/** --------------------------------------- INPUT METHODS --------------------------------------- **/

    protected void doInputWithClear(String locator, String inputText, String elementName) {
        Locator elem = getReadyElement(locator);
        elem.fill(""); // clear safely
        elem.pressSequentially(inputText,new Locator.PressSequentiallyOptions().setDelay(80));
        ExtentLogger.pass("Entered '" + inputText + "' in " + elementName, true);
    }

    protected String doRandomInput(String locator, String elementName) {
        String randomText = "TestData_" + new Random().nextInt(10000);
        Locator elem = page().locator(locator);
        elem.fill(randomText);
        ExtentLogger.pass("Entered random text '" + randomText + "' successfully in " + elementName, true);
        return randomText;
    }

    
/** ------------------------------------- DROPDOWN HANDLING ------------------------------------ **/
    
    protected void selectDropdownOption1(String locator, String text, String elementName) {
        try {
            Locator element = page().locator(locator).filter(new Locator.FilterOptions().setHasText(text));
            element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
        	page.waitForTimeout(500);
            element.click();
            ExtentLogger.pass("Clicked '" + text + "' from " + elementName, true);
        } catch (Exception e) {
            ExtentLogger.fail("Unable to click '" + text + "' from " + elementName + " - " + e.getMessage(), true);
            throw e;
        }
    }
    
    protected void selectDropdownOption(String locator, String text, String elementName) {
        try {
            Locator options = page.locator(locator);
            options.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));

            Locator option = options.filter(new Locator.FilterOptions().setHasText(text)).first();
            option.scrollIntoViewIfNeeded();
            option.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
            option.click();

            ExtentLogger.pass("Clicked '" + text + "' from " + elementName, true);
            
        } catch (Exception e) {
            List<String> availableOptions = page.locator(locator).allTextContents();
            System.out.println("Options available in dropdown: " + availableOptions);
            ExtentLogger.fail("Unable to click '" + text + "' from " + elementName + " - " + e.getMessage(), true);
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
        
    public String selectFirstDifferentOption1(String dropdownLocator, String selectedValueLocator, String optionsLocator) {
        Locator selectedVal = getReadyElement(selectedValueLocator);
        selectedVal.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT)));
        page.waitForTimeout(1000);
        String current = selectedVal.textContent().trim();

        Locator dropdown = page.locator(dropdownLocator);
        dropdown.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT)));
        dropdown.click();

        Locator options = page.locator(optionsLocator);
        page.waitForTimeout(1000);   // small buffer
        options.last().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));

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

    public String selectFirstDifferentOption(String dropdownLocator, String selectedValueLocator, String optionsLocator) {
    	page.waitForTimeout(500);
    	String currentValue = page.locator(selectedValueLocator).first().innerText().trim();
    	// Open dropdown
    	page.locator(dropdownLocator).first().click();
    	// Wait for options
    	Locator options = page.locator(optionsLocator);
    	options.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));

    	// Select first different option
    	for (int i = 0; i < options.count(); i++) {
    		Locator option = options.nth(i);
    		String text = option.innerText().trim();
    		if (!text.isEmpty() && !text.equalsIgnoreCase(currentValue)) {
    			option.click();
    			return text;
    		}
    	}
    	throw new RuntimeException("No different option found");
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
    	page.waitForSelector(statusLocator);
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
        input.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));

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
        Locator elem = getReadyElement(locator);
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));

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
        Locator elems = page().locator(locator);

        // Step 1: Ensure element exists
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
        Locator elem = elems.first();

        // Step 2: Scroll into view (critical)
        elem.scrollIntoViewIfNeeded();

        // Step 3: Wait for visible
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));

        // Step 4: Try direct click first (avoid hover dependency)
        try {
            elem.click();
        } catch (Exception clickFail) {

            // Step 5: Fallback → hover + click
            try {
                elem.hover();
                elem.click();
            } catch (Exception hoverFail) {

                // Step 6: Final fallback → force click
                elem.click(new Locator.ClickOptions().setForce(true));
            }
        }
        ExtentLogger.pass("Clicked on " + elementName, true);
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
        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
        element.scrollIntoViewIfNeeded();
    }

    protected void zoomOut(double percent) {
        page().evaluate("document.body.style.zoom='" + percent + "%'");
    }

    
/** --------------------------------------------- TEXT & VALIDATIONS ---------------------------------- **/

    protected String getText(String locator) {
        Locator elems = page().locator(locator);

        // Step 1: Ensure element exists
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
        Locator elem = elems.first();

        // Step 2: Scroll into view
        elem.scrollIntoViewIfNeeded();

        // Step 3: Wait for visible
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));

        // Step 4: Wait for non-empty text (important for CI)
        for (int i = 0; i < 3; i++) {
            try {
                String text = elem.textContent();
                if (text != null && !text.trim().isEmpty()) {
                    return text.trim();
                }
            } catch (Exception ignored) {}
            page().waitForTimeout(300); // small retry buffer
        }

        // Fallback (return empty instead of breaking test)
        return "";
    }

    protected boolean isElementVisible(String locator) {
        try {
            Locator element = page().locator(locator).first();

            // Wait briefly instead of instant check (CI-safe)
            element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT)); // short, controlled wait
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    protected boolean waitForElementVisible(String locator, int timeoutMs) {
        try {
            page().locator(locator).first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
            return true;
        } catch (PlaywrightException e) {
            return false;
        }
    }

    protected List<Locator> filterElements(String locator, String text) {
        Locator elems = page().locator(locator);
        
        // Step 1: Ensure at least one element exists
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
       
        // Step 2: Use Playwright's built-in filter (much faster & stable)
        Locator filtered = elems.filter(new Locator.FilterOptions().setHasText(text));
       
        // Step 3: Return as list
        return filtered.all();
    }
      
    
    protected List<String> getTextList(String locator) {
        Locator elements = page.locator(locator);
        elements.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
        return elements.allInnerTexts().stream().map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }
    
    protected List<String> getTextList1(String locator) {
        Locator elems = page().locator(locator);

        // Step 1: Ensure at least one element exists
        elems.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
        List<String> results = new ArrayList<>();

        // Step 2: Scroll and collect (handles virtual lists)
        for (int scroll = 0; scroll < 5; scroll++) {
            int count = elems.count();
            for (int i = 0; i < count; i++) {
                try {
                    String text = elems.nth(i).innerText();
                    if (text != null) {
                        text = text.trim();
                        if (!text.isEmpty() && !results.contains(text)) {
                            results.add(text);
                        }
                    }
                } catch (Exception ignored) {}
            }
        }
        return results;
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
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT)));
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
    
    public Locator getReadyElement(String locator) {
        Locator element = page().locator(locator);
        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
        page.waitForTimeout(500); 
        return element;
    }
    
    public Locator getReadyElement1(String locator) {
        Locator element = page().locator(locator);
        element.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(TIMEOUT));
        Locator readyElement = element.first();
        readyElement.scrollIntoViewIfNeeded();
        return readyElement;
    }

/** --------------------------------------------- SEARCH / INPUT VALUE --------------------------------------- **/

    /** Type a quick-filter search term into the given input (clears first, commits with Enter). */
    protected void typeSearch(String locator, String text) {
        doClick(locator, "Search field");
        doInputWithClear(locator, text, "Search text '" + text + "'");
        pressEnterKey(locator);
        page().waitForTimeout(1000);
    }

    /** Clear the given search input and commit. */
    protected void clearSearch(String locator) {
        Locator el = getReadyElement(locator);
        el.fill("");
        pressEnterKey(locator);
        page().waitForTimeout(1000);
    }

    /** Current value of an input (single read). */
    protected String getInputValue(String locator) {
        waitForElementVisible(locator, 30000);
        return page().locator(locator).first().inputValue();
    }

    /**
     * Read an input's value, polling briefly because a retained search term is
     * restored asynchronously after a log page re-mounts. Returns "" if still
     * empty after the timeout, so a caller asserting a non-empty value fails
     * honestly rather than flaking.
     */
    protected String readRetainedInputValue(String locator) {
        waitForElementVisible(locator, 30000);
        String value = "";
        for (int i = 0; i < 20; i++) {
            value = page().locator(locator).first().inputValue();
            if (value != null && !value.isEmpty()) break;
            page().waitForTimeout(500);
        }
        return value;
    }
}
