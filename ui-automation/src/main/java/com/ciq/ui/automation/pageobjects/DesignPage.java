package com.ciq.ui.automation.pageobjects;

import com.ciq.ui.automation.driver.PlaywrightManager;
import com.ciq.ui.automation.reports.ExtentLogger;

/**
 * Page object for the Design Package log page (reached via the Precon menu
 * &rarr; Design). URL: {@code /project/<id>/design-packages}.
 *
 * <p>Backs CIQ-11728 &mdash; the search text typed into the Design Package log
 * must be retained after the user navigates out of the log and returns.</p>
 *
 * <p>Selectors below were captured live against {@code https://qa.constructiviq.com}.</p>
 */
public final class DesignPage extends BasePage {

// ============================================= PAGE LOCATORS =========================================== //

	// Search box on the Design Package log (ag-Grid quick filter).
	private final String designSearch = "//input[@data-testid='ciq-ag-search-input']";

// ============================================= CONSTRUCTOR ============================================= //

	public DesignPage() {
		this.page = PlaywrightManager.getPage(); // thread-local
	}

// ============================================= ACTIONS ================================================= //

	/** Type the given text into the Design Package log search field. */
	public DesignPage searchDesignPackage(String text) {
		typeSearch(designSearch, text);
		return this;
	}

	/** Clear the Design Package log search field. */
	public DesignPage clearSearchText() {
		clearSearch(designSearch);
		return this;
	}

	/** Current value of the search input (single read; used to assert cleared). */
	public String getSearchText() {
		return getInputValue(designSearch);
	}

	/**
	 * Retained value of the search input, polling for the async restore after the
	 * log re-mounts. {@code textContent()} is empty for inputs, so this reads the
	 * {@code value} property via {@code inputValue()}.
	 */
	public String getRetainedSearchText() {
		String value = readRetainedInputValue(designSearch);
		ExtentLogger.pass("Design Package search field value: " + value, true);
		return value;
	}
}
