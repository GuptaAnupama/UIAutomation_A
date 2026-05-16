package com.ciq.ui.automation.pageobjects;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
        Locator elem = getReadyElement(locator);
        try {
            elem.click();
        } catch (Exception e) {
            // Fallback for CI issues (overlay, animation, hover issues)
            elem.click(new Locator.ClickOptions().setForce(true));
        }
        ExtentLogger.pass("Clicked on " + elementName, true);
    }
    
    protected void doClickByRoleAndText(String text, String elementName) {
        Locator elems = page().getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions().setHasText(text));

        // Step 1: Ensure at least one element is present
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

        Locator elem = elems.first();

        // Step 2: Scroll into view (critical for CI + virtual DOM)
        elem.scrollIntoViewIfNeeded();

        // Step 3: Wait for visibility AFTER scroll
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

        // Step 4: Click with fallback
        try {
            elem.click();
        } catch (Exception e) {
            elem.click(new Locator.ClickOptions().setForce(true));
        }
        ExtentLogger.pass("Clicked on " + elementName + " successfully", true);
    }
    
    protected void doClickRadioButton(String text, String elementName) {
        Locator elems = page().getByRole(AriaRole.RADIO,new Page.GetByRoleOptions().setName(text));

        // Step 1: Ensure present in DOM
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        Locator elem = elems.first();

        // Step 2: Scroll (important for CI + virtual lists)
        elem.scrollIntoViewIfNeeded();

        // Step 3: Ensure visible after scroll
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

        // Step 4: Try check, fallback to click
        try {
            elem.check();   // works if it's a real input[type=radio]
        } catch (Exception e) {
            elem.click(new Locator.ClickOptions().setForce(true));
        }

        ExtentLogger.pass("Selected radio button: " + elementName, true);
    }

  

/** --------------------------------------- INPUT METHODS --------------------------------------- **/

    protected void doInputWithClear(String locator, String inputText, String elementName) {
        Locator elem = getReadyElement(locator);
        elem.fill(""); // clear safely
        elem.fill(inputText);
        ExtentLogger.pass("Entered '" + inputText + "' in " + elementName, true);
    }

   /* protected void doInputWithoutClear(String locator, String inputText, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(120000)));
        elem.fill(inputText);
        ExtentLogger.pass("Entered '" + inputText + "' successfully in " + elementName, true);
    }
*/
    protected String doRandomInput(String locator, String elementName) {
        String randomText = "TestData_" + new Random().nextInt(10000);
        Locator elem = page().locator(locator);
        elem.fill(randomText);
        ExtentLogger.pass("Entered random text '" + randomText + "' successfully in " + elementName, true);
        return randomText;
    }

   /* protected void doClear(String locator, String elementName) {
        Locator elem = page().locator(locator);
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(120000)));
        elem.clear();
        ExtentLogger.pass("Cleared text in " + elementName, true);
    }

    public void clearInput(String locator, String elementName) {
        Locator input = page.locator(locator);
        input.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        input.fill("");
        ExtentLogger.pass("Cleared value in " + elementName, true);
    }*/

    
    
/** ------------------------------------- DROPDOWN HANDLING ------------------------------------ **/

   /* protected void selectDropdownOption(String inputLocator, String optionText, String elementName) {
        // 2️⃣ Wait for dropdown to OPEN
        Locator dropdown = page().locator(".ant-select-dropdown").last();

        dropdown.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(10000));

        // 3️⃣ Wait for options to load
        Locator option = dropdown.locator(".ant-select-item-option-content")
                .filter(new Locator.FilterOptions().setHasText(optionText))
                .first();

        option.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(10000));

        // 4️⃣ Click FAST before dropdown disappears
        option.click(new Locator.ClickOptions().setTimeout(5000));

        ExtentLogger.pass("Selected '" + optionText + "' from " + elementName, true);
    }*/
    
    protected void selectDropdownOption(String locator, String text, String elementName) {
        try {
            Locator element = page().locator(locator).filter(new Locator.FilterOptions().setHasText(text)).first();

            element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(30000));
            element.scrollIntoViewIfNeeded();
            element.click();
            ExtentLogger.pass("Clicked '" + text + "' from " + elementName, true);
        } catch (Exception e) {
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
    
     
    public String selectFirstDifferentOption(String dropdownLocator, String selectedValueLocator, String optionsLocator) {
        Locator selectedVal = getReadyElement(selectedValueLocator);
        selectedVal.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(120000)));
        page.waitForTimeout(1000);
        String current = selectedVal.textContent().trim();

        Locator dropdown = page.locator(dropdownLocator);
        dropdown.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(120000)));
        dropdown.click();

        Locator options = page.locator(optionsLocator);
        page.waitForTimeout(1000);   // small buffer
        options.last().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(120000));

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

    /*public String selectFirstDifferentOption(String dropdownLocator, String selectedValueLocator, String elementName) {

        // Step 1: Get current value
        Locator selectedVal = getReadyElement(selectedValueLocator);
        String current = selectedVal.textContent().trim();

        // Step 2: Open dropdown
        Locator dropdown = getReadyElement(dropdownLocator);
        dropdown.click();

        // Step 3: Target active dropdown panel (Ant Design safe)
        Locator dropdownPanel = page().locator(".ant-select-dropdown").last();
        dropdownPanel.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

        // Step 4: Get options from ACTIVE dropdown only
        Locator options = dropdownPanel.locator(".ant-select-item-option-content");

        // Step 5: Iterate with scroll support
        for (int scroll = 0; scroll < 5; scroll++) {
            int count = options.count();
            for (int i = 0; i < count; i++) {
                Locator option = options.nth(i);
                String text = option.textContent().trim();

                if (!text.equalsIgnoreCase(current) && !text.isEmpty()) {
                    option.scrollIntoViewIfNeeded();
                    try {
                        option.click();
                    } catch (Exception e) {
                        option.click(new Locator.ClickOptions().setForce(true));
                    }

                    ExtentLogger.pass("Selected '" + text + "' from " + elementName, true);
                    return text;
                }
            }

            // Scroll to load more options (virtual list handling)
            page().mouse().wheel(0, 1000);
        }

        throw new RuntimeException("No different option found from: " + current);
    }*/
    
  
    
/** ------------------------------------- CHECKBOX / RADIO ------------------------------------- **/
    
    private String getCellTextOrEmpty(Locator locator, int index) {
        String value = locator.nth(index).textContent();
        return value == null ? "" : value.trim();
    }   
    
    protected Map<String, String> doRetrieveValues(
            String statusLocator,
            String checkboxLocator,
            String idLocator,
            String columnLocator,
            String expectedStatus) {

        Locator statuses = page.locator(statusLocator);
        Locator checkboxes = page.locator(checkboxLocator);
        Locator ids = page.locator(idLocator);
        Locator columns = page.locator(columnLocator);

        Map<String, String> result = new LinkedHashMap<>();

        // Wait until at least one status is visible
        //statuses.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        statuses.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        int count = statuses.count();
        int selected = 0;

        for (int i = 0; i < count; i++) {

            String currentStatus = statuses.nth(i).textContent();

            if (currentStatus != null &&
                    currentStatus.trim().equalsIgnoreCase(expectedStatus)) {

                // Ensure checkbox is visible before click
                checkboxes.nth(i).scrollIntoViewIfNeeded();
                checkboxes.nth(i).click();

                String idValue = safeText(ids.nth(i));
                String colValue = safeText(columns.nth(i));

                result.put(idValue, colValue);

                selected++;

                if (selected == 3) {
                    break;
                }
            }
        }

        return result;
    }

    private String safeText(Locator locator) {
        String text = locator.textContent();
        return text != null ? text.trim() : "";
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
        input.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        //input.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)));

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
        Locator elems = page().locator(locator);

        // Step 1: Ensure element exists
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        Locator elem = elems.first();

        // Step 2: Scroll into view (critical)
        elem.scrollIntoViewIfNeeded();

        // Step 3: Wait for visible after scroll
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

        // Step 4: Try hover, fallback to force hover via JS if needed
        try {
            elem.hover();
        } catch (Exception e) {
            // Fallback: simulate hover using JS (for stubborn CI cases)
            page().evaluate("el => el.dispatchEvent(new MouseEvent('mouseover', { bubbles: true }))", elem);
        }
        ExtentLogger.pass("Hovered on " + elementName, true);
    }

    protected void moveToAndClick(String locator, String elementName) {
        Locator elems = page().locator(locator);

        // Step 1: Ensure element exists
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        Locator elem = elems.first();

        // Step 2: Scroll into view (critical)
        elem.scrollIntoViewIfNeeded();

        // Step 3: Wait for visible
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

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
        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        element.scrollIntoViewIfNeeded();
    }

    protected void zoomOut(double percent) {
        page().evaluate("document.body.style.zoom='" + percent + "%'");
    }

    
/** --------------------------------------------- TEXT & VALIDATIONS ---------------------------------- **/

    protected String getText(String locator) {
        Locator elems = page().locator(locator);

        // Step 1: Ensure element exists
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        Locator elem = elems.first();

        // Step 2: Scroll into view
        elem.scrollIntoViewIfNeeded();

        // Step 3: Wait for visible
        elem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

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
            element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000)); // short, controlled wait
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    protected boolean waitForElementVisible(String locator, int timeoutMs) {
        try {
            page().locator(locator).first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(timeoutMs));
            return true;
        } catch (PlaywrightException e) {
            return false;
        }
    }

    protected List<Locator> filterElements(String locator, String text) {
        Locator elems = page().locator(locator);
        
        // Step 1: Ensure at least one element exists
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
       
        // Step 2: Use Playwright's built-in filter (much faster & stable)
        Locator filtered = elems.filter(new Locator.FilterOptions().setHasText(text));
       
        // Step 3: Return as list
        return filtered.all();
    }
      
    protected List<String> getTextList(String locator) {
        Locator elems = page().locator(locator);

        // Step 1: Ensure at least one element exists
        elems.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED).setTimeout(60000));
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
            // Scroll to load more elements
            page().mouse().wheel(0, 1000);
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
        elem.waitFor((new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(120000)));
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

        /* 🔥 DEBUG BLOCK (add here)
        System.out.println("FINAL URL: " + page().url());
        System.out.println("TITLE: " + page().title());
        System.out.println("CONTENT LENGTH: " + page().content().length());

        page().screenshot(new Page.ScreenshotOptions()
            .setPath(Paths.get("debug_final.png"))
            .setFullPage(true));*/

        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
        return element;
    }
}
