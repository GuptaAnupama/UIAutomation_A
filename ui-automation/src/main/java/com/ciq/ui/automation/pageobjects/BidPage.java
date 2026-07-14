package com.ciq.ui.automation.pageobjects;

import com.ciq.ui.automation.driver.PlaywrightManager;
import com.ciq.ui.automation.reports.ExtentLogger;

/**
 * Page object for the Bid Packages log page (reached via the Precon menu
 * &rarr; Preconstruction). URL: {@code /project/<id>/bid-packages}.
 *
 * <p>Backs CIQ-11728 / CIQ-TC-5870 &mdash; the Bid log search text must be
 * retained after the user navigates out of the log and returns. The search box
 * is the shared ag-Grid quick filter ({@code data-testid=ciq-ag-search-input}).</p>
 */
public final class BidPage extends BasePage {

	private final String bidSearch = "//input[@data-testid='ciq-ag-search-input']";

	public BidPage() {
		this.page = PlaywrightManager.getPage(); // thread-local
	}

	/** Type the given text into the Bid Packages log search field. */
	public BidPage searchBidPackage(String text) {
		typeSearch(bidSearch, text);
		return this;
	}

	/** Clear the Bid Packages log search field. */
	public BidPage clearSearchText() {
		clearSearch(bidSearch);
		return this;
	}

	/** Current value of the search input (single read; used to assert cleared). */
	public String getSearchText() {
		return getInputValue(bidSearch);
	}

	/** Retained value of the Bid Packages log search field (polls for async restore). */
	public String getRetainedSearchText() {
		String value = readRetainedInputValue(bidSearch);
		ExtentLogger.pass("Bid Packages search field value: " + value, true);
		return value;
	}
}
