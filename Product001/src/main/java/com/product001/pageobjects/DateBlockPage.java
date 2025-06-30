package com.product001.pageobjects;

import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import com.product001.enums.WaitStrategy;
import com.product001.Utils.ExcelUtils;


public final class DateBlockPage extends BasePage {
	

//============================================= PAGE LOCATORS ===========================================// 
	
	String submittalTitle = randomValues(); 
	private final By submittalTitleColumn = By.xpath("//a[@class='gridIdLink grow truncate text-left']");
	private final By submittalSearch = By.xpath("//input[@class='ant-input'][@placeholder='Search Submittals']");
	private final By updateMessage = By.xpath("//div[@class='ant-message-custom-content ant-message-success']//span[2]");
	private final By materialCalendarIcon = By.xpath("//div[@class='pr-2']//button[@type='button']//span[contains(@class,'anticon anticon-ca')]");
	private final By datePickerTitleValue = By.xpath("//div[@class='ant-picker-header-view']");
	private final By calendarNextButton = By.xpath("//button[@type='button'][@class='ant-picker-header-next-btn']");
	private final By pickerDate = By.xpath("//td[contains(@class,'ant-picker-cell-in-view') and not(contains(@class,'ant-picker-cell ant-picker-cell-disabled'))]//div[@class='ant-picker-cell-inner']");
	private final By submittalPlannedDates = By.xpath("//div[@class='pr-4']//div[@class='flex items-center relative pt-16']//div[@class='p-2 box-content']//child::div[@class='flex-1']/span");
	private final By materialPlannedDates = By.xpath("//div[@class='pr-2']//div[@class='flex items-center relative pt-16']//div[@class='p-2 box-content']//child::div[@class='flex-1']/span");
	private final By submittalProjectedDates = By.xpath("//div[@class='pr-4']//div[@class='flex items-center relative pt-16']//div[@class='p-2 box-content']//child::div[@class='flex-1 pt-2']/span");
	private final By submittalActualDates = By.xpath("//div[@class='pr-4']//div[@class='flex-1 pt-2 flex justify-between']/child::div/span");
	private final By submittalDurations = By.xpath("//div[@class='pr-4']//div[@class='duration-value']");
	private final By materialDurations = By.xpath("//div[@class='pr-2']//div[@class='duration-value']");
	private final By submittalPlannedFloat = By.xpath("//div[@class='pr-4']//div[@class='font-semibold space-x-1 flex items-center']/div[1]");
	private final By materialPlannedFloat = By.xpath("//div[@class='pr-2']//div[@class='font-semibold space-x-1 flex items-center']/div[1]");
	private final By materialActualDates = By.xpath("//div[@class='pr-2']//div[@class='flex-1 pt-2 flex justify-between']/child::div/span");
	private final By materialProjectedDates = By.xpath("//div[@class='pr-2']//div[@class='flex items-center relative pt-16']//div[@class='p-2 box-content']//child::div[@class='flex-1 pt-2']/span");
	private final By submittalSchedule = By.xpath("//div[@class='duration-box bl-above-text-div']/div[contains(text(),'SC Submittal Prep')]");
	private final By clearDate = By.xpath("//button[@class='ant-btn ant-btn-default']//span[contains(text(),'Clear Date')]");
	private final By materialOnsiteStorage = By.xpath("//div[@class='duration-box bl-above-text-div']//div[contains(text(),'On-site Storage')]");
	private final By materialDeadlineDate = By.xpath("//div[@class='pr-2']//div[@class='font-semibold flex space-x-1 items-center']/div[1]");
	private final By submittalDeadlineDate = By.xpath("//div[@class='pr-4']//div[@class='font-semibold flex space-x-1 items-center']/div[1]");
	private final By currentDelay = By.xpath("//div[@class='grow']//span[1]");
	
	
	
	
	
	
	
//============================================= PAGE METHODS ======================================================================================// 
	
	public void clickSubmittalTitle(String submittalName) throws InterruptedException {
		checkFluentElementDisplay(submittalSearch, "Search is visible");
		doInputWithClear(submittalSearch,submittalName,WaitStrategy.VISIBLE, "Search text is entered");
		Thread.sleep(2000);
		doFluentClick(submittalTitleColumn, "Submittal Title is clicked");
		checkFluentElementDisplay(submittalSchedule, "Submittal schedule text is visible");
	}
	
	public void materialOnsiteStorageScroll() {
		doScrollView(materialOnsiteStorage, WaitStrategy.VISIBLE);
		checkFluentElementDisplay(materialOnsiteStorage, "Material onsite storage text is visible");
	}
	
	public void submittalScheduleScroll() throws InterruptedException {
		doScrollView(submittalSchedule, WaitStrategy.VISIBLE);
		checkFluentElementDisplay(submittalSchedule, "Submittal schedule text is visible");	
		Thread.sleep(1000);
	}
	
	public void selectDatefromDatePicker(int cellNum) throws InterruptedException {	
		doFluentClick(materialCalendarIcon, "Material calendar icon is clicked");
		
		String excelDate = ExcelUtils.getExcelDataValue("Date_Block", 7, cellNum);
		String[] trimDate = excelDate.split("-");
		
		String currentDateValue = fetchText(datePickerTitleValue, WaitStrategy.VISIBLE, "Current month and year is fetched" );
		String currentMonth = currentDateValue.substring(0,3).trim().toString();
		String currentYear = currentDateValue.substring(3, 7).trim().toString();
		
		String month = String.valueOf(Month.of(Integer.parseInt(trimDate[0]))).substring(0,3).toString();
		String date = trimDate[1].replaceAll("^0+", "").trim().toString();
		String year = trimDate[2].trim().toString();

			while(!(currentMonth.equalsIgnoreCase(month) && currentYear.equals(year))) {
				doFluentClick(calendarNextButton, "Next button is clicked");	
				currentDateValue = fetchText(datePickerTitleValue, WaitStrategy.VISIBLE, "Current month and year is fetched" );
				currentMonth = currentDateValue.substring(0,3).trim().toString();
				currentYear = currentDateValue.substring(3, 7).trim().toString();
			}		
		
			doSelectFromDropdownWithBreak(pickerDate, date, WaitStrategy.VISIBLE, "Date is selected");
			checkFluentElementDisplay(updateMessage, "Successful message is displayed");	
			Thread.sleep(2000);
	}
	
	public List<String> submittalPlannedDate() {
		List<String> submittalPlannedDatesList = doStoreElementsTextList(submittalPlannedDates, WaitStrategy.VISIBLE, "List of Submittal planned dates are stored");
		return submittalPlannedDatesList;		
	}
	
	public List<String> materialPlannedDate() {
		List<String> materialPlannedDatesList = doStoreElementsTextList(materialPlannedDates, WaitStrategy.VISIBLE, "List of Material planned dates are stored");
		return materialPlannedDatesList;		
	}
	
	public List<String> submittalProjectedDate() {
		List<String> submittalPlannedDatesList = doStoreElementsTextList(submittalProjectedDates, WaitStrategy.VISIBLE, "List of Submittal Projected dates are stored");
		return submittalPlannedDatesList;		
	}
	
	public List<String> materialProjectedDate() {
		List<String> materialPlannedDatesList = doStoreElementsTextList(materialProjectedDates, WaitStrategy.VISIBLE, "List of Material Projected dates are stored");
		return materialPlannedDatesList;		
	}
	
	public List<String> submittalActualDate() {
		List<String> submittalActualDateList = doStoreElementsTextList(submittalActualDates, WaitStrategy.VISIBLE, "List of Submittal Actual dates are stored");
		return submittalActualDateList;		
	}
	
	public List<String> materialActualDate() {
		List<String> materialActualDateList = doStoreElementsTextList(materialActualDates, WaitStrategy.VISIBLE, "List of Material Actual dates are stored");
		return materialActualDateList;		
	}
	
	public List<String> materialDuration() {
		List<String> listDuration = doStoreElementsTextList(materialDurations, WaitStrategy.VISIBLE, "List of Material durations are stored");
		List<String> mDurations = listDuration.stream().map(s -> s.replaceAll("[^0-9]", "")).collect(Collectors.toList());
		return mDurations;		
	}
	
	public List<String> submittalDuration() {
		List<String> listDuration = doStoreElementsTextList(submittalDurations, WaitStrategy.VISIBLE, "List of Material durations are stored");
		List<String> sDurations = listDuration.stream().map(s -> s.replaceAll("[^0-9]", "")).collect(Collectors.toList());
		return sDurations;		
	}
	
	public void clearCalanderDate() throws InterruptedException {
			doFluentClick(materialCalendarIcon, "Material calendar icon is clicked");
			doFluentClick(clearDate, "Clear Button is clicked");
			checkFluentElementDisplay(updateMessage, "Successful message is displayed");			
	}
	
	public String materialDeadline() {
		checkFluentElementDisplay(submittalSchedule, "Submittal schedule text is visible");	
		doScrollView(materialCalendarIcon, WaitStrategy.VISIBLE);
		String materialDeadline = fetchText(materialDeadlineDate,WaitStrategy.VISIBLE, "Material deadline date is fetched");
		return materialDeadline;		
	}
	
	public String submittalDeadline() {
		checkFluentElementDisplay(submittalSchedule, "Submittal schedule text is visible");	
		String submittalDeadline = fetchText(submittalDeadlineDate,WaitStrategy.VISIBLE, "Submittal deadline date is fetched");
		return submittalDeadline;		
	}
	
	public String materialPlannedFloatDuration() {
		checkFluentElementDisplay(submittalSchedule, "Submittal schedule text is visible");	
		doScrollView(materialCalendarIcon, WaitStrategy.VISIBLE);
		String plannedFloat = fetchText(materialPlannedFloat,WaitStrategy.VISIBLE, "Material planned float duration is fetched").replaceAll("[^0-9]", "");
		return plannedFloat;		
	}
	
	public String submittalPlannedFloatDuration() {
		checkFluentElementDisplay(submittalSchedule, "Submittal schedule text is visible");	
		String plannedFloat = fetchText(submittalPlannedFloat,WaitStrategy.VISIBLE, "Submittal planned float duration is fetched").replaceAll("[^0-9]", "");
		return plannedFloat;		
	}
		
	public String currentDelay() {
		checkFluentElementDisplay(submittalSchedule, "Submittal schedule text is visible");	
		String currentDelayDays = fetchText(currentDelay,WaitStrategy.VISIBLE, "Current delay is fetched").replaceAll("[^0-9]", "");
		return currentDelayDays;		
	}

	
//*********************************************************************************************************************************************
	
	public void excelRefresh() throws InterruptedException {
		ExcelUtils.batExecutor();
		//Thread.sleep(10000);
	}
	
	public List<String> validateSubmittalExcelDates(int rowNum) throws InterruptedException {
		List<String> excelSubmittalDateList = new ArrayList<String>();
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 1));
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 3));
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 5));
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 7));
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 9));	
		return excelSubmittalDateList;		
	}
	
	public List<String> validateMaterialExcelDates(int rowNum) throws InterruptedException {
		List<String> excelMaterialDateList = new ArrayList<String>();
		excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 11));
		excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 13));
		excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 15));
		excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 17));
		return excelMaterialDateList;		
	}
	
	public List<String> validateSubmittalExcelDuration(int rowNum) throws InterruptedException {
		List<String> excelSubmittalDuration = new ArrayList<String>();
		excelSubmittalDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 2));
		excelSubmittalDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 4));
		excelSubmittalDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 6));
		excelSubmittalDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 8));
		return excelSubmittalDuration;		
	}
	
	public List<String> validateMaterialExcelDuration(int rowNum) throws InterruptedException {
		List<String> excelMaterialDuration = new ArrayList<String>();
		excelMaterialDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 12));
		excelMaterialDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 14));
		excelMaterialDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 16));
		excelMaterialDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 19));	
		return excelMaterialDuration;		
	}
	
	public String validateExcelMaterialDeadline(int rowNum) throws InterruptedException {
		return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 20));
	}
	
	public String validateExcelMaterialPlannedFloat(int rowNum) throws InterruptedException {
		return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 18));
	}
	
	public String validateExcelSubmittalPlannedFloat(int rowNum) throws InterruptedException {
		return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 10));
	}
	
	public String validateExcelSubmittalDeadline(int rowNum) throws InterruptedException {
		return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 11));
	}
	
	public String validateExcelCurrentDelay(int rowNum, int cellNum) throws InterruptedException {
		String excelCurrentDelay = ExcelUtils.getExcelCachedValue("Date_Block", rowNum, cellNum).replaceAll("[^0-9]", "");
		return excelCurrentDelay;
	}
	
	public List<String> validateExcelActualDate(int rowNum) throws InterruptedException {
		List<String> excelActualDateList = new ArrayList<String>();
		int cellNum = 1;
		while(!((ExcelUtils.getExcelCachedValue("Date_Block", rowNum,cellNum)).isEmpty())) {
		if(cellNum<=20) {
			excelActualDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum,cellNum));
			}
				cellNum+=2;
		}
			return excelActualDateList;
	}
}	