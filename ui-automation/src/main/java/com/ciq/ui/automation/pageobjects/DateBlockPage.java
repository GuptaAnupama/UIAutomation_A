package com.ciq.ui.automation.pageobjects;

import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.ciq.ui.automation.pageobjects.BasePage;
import com.ciq.ui.automation.utils.ExcelUtils;


public final class DateBlockPage extends BasePage {
	

	//============================================= PAGE LOCATORS ===========================================// 
		
		String submittalTitle = randomValues(); 
		private final String submittalTitleColumn = "//div[@data-testid='title' and @class='truncated-text-container truncate max-w-full w-full ']";
		private final String submittalSearch = "//input[@class='ant-input'][@placeholder='Search Submittals']";
		private final String updateMessage = "//div[@class='ant-message-custom-content ant-message-success']//span[2]";
		private final String materialCalendarIcon = "//div[@class='flex flex-col'][2]//div[@class='break-normal']//following-sibling::div//button[@data-testid='datepickerwithicon-button']";
		private final String datePickerTitleValue = "//div[@class='ant-picker-header-view']";
		private final String calendarNextButton = "//button[@type='button'][@class='ant-picker-header-next-btn']";
		//private final String pickerDate = "//td[contains(@class,'ant-picker-cell-in-view') and not(contains(@class,'ant-picker-cell ant-picker-cell-disabled'))]//div[@class='ant-picker-cell-inner']";
		private final String submittalPlannedDates = "//div[@class='flex flex-col'][1]//div[@class='flex-1 flex-col text-block-card space-y-1']//div[@class='font-semibold']//following-sibling::span";
		private final String materialPlannedDates = "//div[@class='flex flex-col'][2]//div[@class='flex-1 flex-col text-block-card space-y-1']//div[@class='font-semibold']//following-sibling::span";
		private final String submittalProjectedDates = "//div[@class='flex flex-col'][1]//div[@class='flex-1 pt-2']/child::span";
		private final String submittalActualDates = "//div[@class='flex flex-col'][1]//div[@class='flex space-x-1 items-center']//following-sibling::span";
		private final String submittalDurations = "//div[@class='flex flex-col'][1]//div[@class='flex space-x-1']//div[contains(@data-testid, 'timeline-durations')]";
		private final String materialDurations = "//div[@class='flex flex-col'][2]//div[@class='flex space-x-1']//div[contains(@data-testid, 'timeline-durations')]";
		private final String submittalPlannedFloat = "//div[@class='flex flex-col'][1]//div[@class='font-semibold space-x-1 flex items-center']//div";
		private final String materialPlannedFloat = "//div[@class='flex flex-col'][2]//div[@class='font-semibold space-x-1 flex items-center']//div";
		private final String materialActualDates = "//div[@class='flex flex-col'][2]//div[@class='flex space-x-1 items-center']/following-sibling::span";
		private final String materialProjectedDates = "//div[@class='flex flex-col'][2]//div[@class='flex-1 pt-2']/child::span";
		private final String submittalSchedule = "//div[@class='flex items-center space-x-4']/div[contains(text(),'Schedule') and @data-testid='slts-title-section']";
		private final String clearDate = "//button[@class='ant-btn ant-btn-default']//span[contains(text(),'Clear Date')]";
		private final String materialOnsiteStorage = "//div[@class='flex flex-col'][2]//div[@class='flex flex-col items-center text-xs space-y-1 font-semibold']//div[contains(text(),'On-site Storage')]";
		private final String materialDeadlineDate = "//div[@class='flex flex-col'][2]//div[@class='font-semibold flex space-x-1 items-center']/child::div[1]";
		private final String submittalDeadlineDate = "//div[@class='flex flex-col'][1]//div[@class='font-semibold flex space-x-1 items-center']/child::div[1]";
		private final String currentDelay = "//div[@class='flex items-center justify-center lowercase']//span[1]";
		private final String materialTitleColumn = "//div[@col-id='name']//div[@class='truncated-text-container truncate max-w-full w-full ' and @data-testid='name']";
		private final String materialSearch = "//input[@placeholder='Search Materials']";
		private final String materialSchedule = "//div[@class='flex items-center space-x-4']/div[contains(text(),'Material Schedule')]";
		private final String addLinkIcon = "//span[@class='anticon anticon-link']";
		private final String materialTemplate = "//div[@class='flex flex-col'][2]//span[@class='ant-select-selection-item']";
		private final String materialDeadline = "//div[@class='flex flex-col'][2]//div[contains(@class,'break-normal')]";
		
		
	//============================================= PAGE METHODS ======================================================================================// 
		
		public void clickSubmittalTitle(String submittalName) throws InterruptedException {
			page.waitForTimeout(2000);
			doInputWithClear(submittalSearch,submittalName, "Search text is entered");
			page.waitForTimeout(1000);
			doClick(submittalTitleColumn, "Submittal Title is clicked");
			isElementVisible(submittalSchedule);
		}
		
		public void clickMaterialTitle(String materialName) throws InterruptedException {
			page.waitForTimeout(1000);
			doInputWithClear(materialSearch,materialName,"Search text is entered");
			page.waitForTimeout(1000);
			doClick(materialTitleColumn, "Title is clicked");
			isElementVisible(materialSchedule);
		}
		
		public String materialTemplate() {
			return getText(materialTemplate);
		}
		
		public void materialOnsiteStorageScroll() {
			scrollIntoView(materialOnsiteStorage);
			isElementVisible(materialOnsiteStorage);
		}
		
		public void materialCalendarButtonScroll() {
			scrollIntoView(materialCalendarIcon);
			isElementVisible(materialDeadline);
		}
		
		public void submittalScheduleScroll() throws InterruptedException {
			scrollIntoView(addLinkIcon);
			isElementVisible(submittalSchedule);	
			page.waitForTimeout(1000);
		}
		
		public void selectDatefromDatePicker(int cellNum) throws InterruptedException {	
			doClick(materialCalendarIcon, "Material calendar icon is clicked");
			
			String excelDate = ExcelUtils.getExcelDataValue("Date_Block", 7, cellNum);
			String[] trimDate = excelDate.split("-");
			
			String currentDateValue = getText(datePickerTitleValue);
			String currentMonth = currentDateValue.substring(0,3).trim().toString();
			String currentYear = currentDateValue.substring(3, 7).trim().toString();
			
			String month = String.valueOf(Month.of(Integer.parseInt(trimDate[0]))).substring(0,3).toString();
			//String date = trimDate[1].replaceAll("^0+", "").trim().toString();
			String year = trimDate[2].trim().toString();

				while(!(currentMonth.equalsIgnoreCase(month) && currentYear.equals(year))) {
					doClick(calendarNextButton, "Next button is clicked");	
					currentDateValue = getText(datePickerTitleValue);
					currentMonth = currentDateValue.substring(0,3).trim().toString();
					currentYear = currentDateValue.substring(3, 7).trim().toString();
				}		
			
				//doSelectFromDropdownWithBreak(pickerDate, date, WaitStrategy.VISIBLE, "Date is selected");
				isElementVisible(updateMessage);	
				Thread.sleep(2000);
		}
		
		public List<String> submittalPlannedDate() {
			page.waitForTimeout(500);
			List<String> submittalPlannedDatesList = getTextList(submittalPlannedDates);
			submittalPlannedDatesList.removeIf(date -> date.equals("-") || date.trim().isEmpty());
			return submittalPlannedDatesList;		
		}
		
		public List<String> materialPlannedDate() {
			page.waitForTimeout(500);
			List<String> materialPlannedDatesList = getTextList(materialPlannedDates);
			materialPlannedDatesList.removeIf(date -> date.equals("-") || date.trim().isEmpty());
			return materialPlannedDatesList;		
		}
		
		public List<String> submittalProjectedDate() {
			page.waitForTimeout(500);
			List<String> submittalProjectedDatesList = getTextList(submittalProjectedDates);
			submittalProjectedDatesList.removeIf(date -> date.equals("-") || date.trim().isEmpty());
			return submittalProjectedDatesList;		
		}
		
		public List<String> materialProjectedDate() {
			page.waitForTimeout(500);
			List<String> materialProjectedList = getTextList(materialProjectedDates);
			materialProjectedList.removeIf(date -> date.equals("-") || date.trim().isEmpty());
			return materialProjectedList;		
		}
		
		public List<String> submittalActualDate() {
			page.waitForTimeout(500);
			List<String> submittalActualDateList = getTextList(submittalActualDates);
			return submittalActualDateList;		
		}
		
		public List<String> materialActualDate() {
			page.waitForTimeout(500);
			List<String> materialActualDateList = getTextList(materialActualDates);
			return materialActualDateList;		
		}
		
		public List<String> materialDuration() {
			page.waitForTimeout(500);
			List<String> listDuration = getTextList(materialDurations);
			List<String> mDurations = listDuration.stream().map(s -> s.replaceAll("[^0-9]", "")).collect(Collectors.toList());
			return mDurations;		
		}
		
		public List<String> submittalDuration() {
			page.waitForTimeout(500);
			List<String> listDuration = getTextList(submittalDurations);
			List<String> sDurations = listDuration.stream().map(s -> s.replaceAll("[^0-9]", "")).collect(Collectors.toList());
			return sDurations;		
		}
		
		public void clearCalanderDate() throws InterruptedException {
				doClick(materialCalendarIcon, "Material calendar icon is clicked");
				doClick(clearDate, "Clear Button is clicked");
				isElementVisible(updateMessage);			
		}
		
		public String materialDeadline() {
			isElementVisible(addLinkIcon);
				if(!isElementVisible(materialOnsiteStorage)) {
				scrollIntoView(materialCalendarIcon);
				}
			String materialDeadline = getText(materialDeadlineDate);
			return materialDeadline;		
		}
		
		public String submittalDeadline() {
			isElementVisible(submittalSchedule);	
			String submittalDeadline = getText(submittalDeadlineDate);
			return submittalDeadline;		
		}
		
		public String materialPlannedFloatDuration() {
			isElementVisible(addLinkIcon);
			scrollIntoView(materialCalendarIcon);
			String plannedFloat = getText(materialPlannedFloat).replaceAll("[^0-9]", "");
			return plannedFloat;		
		}
		
		public String submittalPlannedFloatDuration() {
			isElementVisible(submittalSchedule);
			page.waitForTimeout(500);
			String plannedFloat = getText(submittalPlannedFloat).replaceAll("[^0-9]", "");
			return plannedFloat;		
		}
			
		public String currentDelay() {
			isElementVisible(submittalSchedule);	
			String currentDelayDays = getText(currentDelay).replaceAll("[^0-9]", "");
			return currentDelayDays;		
		}

		
	//*********************************************************************************************************************************************
		
		public void excelRefresh() throws InterruptedException {
			ExcelUtils.batExecutor();
			//Thread.sleep(10000);
		}
		
		/*public List<String> validateSubmittalExcelDates(int rowNum) throws InterruptedException {
			List<String> excelSubmittalDateList = new ArrayList<String>();
			excelSubmittalDateList.add(ExcelUtils.getExcelDataValue("Date_Block", rowNum, 1));
			excelSubmittalDateList.add(ExcelUtils.getExcelDataValue("Date_Block", rowNum, 3));
			excelSubmittalDateList.add(ExcelUtils.getExcelDataValue("Date_Block", rowNum, 5));
			excelSubmittalDateList.add(ExcelUtils.getExcelDataValue("Date_Block", rowNum, 7));
			excelSubmittalDateList.add(ExcelUtils.getExcelDataValue("Date_Block", rowNum, 9));	
			return excelSubmittalDateList;		
		}*/
		
		public List<String> validateSubmittalExcelDates(int rowNum) throws InterruptedException {
			List<String> excelPlannedDateList = new ArrayList<String>();
			int cellNum = 1;
			while(!((ExcelUtils.getExcelCachedValue("Date_Block", rowNum,cellNum)).isEmpty())) {
			if(cellNum<=10) {
				excelPlannedDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum,cellNum));
				}
					cellNum+=2;
			}
				return excelPlannedDateList;
		}
		
		public List<String> validateMaterialExcelDates(int rowNum) throws InterruptedException {
			List<String> excelPlannedDateList = new ArrayList<String>();
			int cellNum = 11;
			while(!((ExcelUtils.getExcelCachedValue("Date_Block", rowNum,cellNum)).isEmpty())) {
			if(cellNum<18) {
				excelPlannedDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum,cellNum));
				}
					cellNum+=2;
			}
				return excelPlannedDateList;
		}
		
		/*public List<String> validateMaterialExcelDates(int rowNum) throws InterruptedException {
			List<String> excelMaterialDateList = new ArrayList<String>();
			excelMaterialDateList.add(ExcelUtils.getExcelDataValue("Date_Block", rowNum, 11));
			excelMaterialDateList.add(ExcelUtils.getExcelDataValue("Date_Block", rowNum, 13));
			excelMaterialDateList.add(ExcelUtils.getExcelDataValue("Date_Block", rowNum, 15));
			excelMaterialDateList.add(ExcelUtils.getExcelDataValue("Date_Block", rowNum, 17));
			return excelMaterialDateList;		
		}*/
		
		public List<String> validateSubmittalExcelDuration(int rowNum) throws InterruptedException {
			List<String> excelSubmittalDuration = new ArrayList<String>();
			excelSubmittalDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 2));
			excelSubmittalDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 4));
			excelSubmittalDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 6));
			excelSubmittalDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 8));
			List<String> sDurations = excelSubmittalDuration.stream().map(Double::parseDouble).map(d -> String.valueOf((int) d.doubleValue())).collect(Collectors.toList());
			return sDurations;		
		}
		
		public List<String> validateMaterialExcelDuration(int rowNum) throws InterruptedException {
			List<String> excelMaterialDuration = new ArrayList<String>();
			excelMaterialDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 12));
			excelMaterialDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 14));
			excelMaterialDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 16));
			excelMaterialDuration.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 19));	
			return excelMaterialDuration;		
		}
		
		public List<String> validateMaterialExcelDatesA(int rowNum) throws InterruptedException {
			List<String> excelMaterialDateList = new ArrayList<String>();
			excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 11));
			excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 13));
			excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 15));
			excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 17));
			excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 19));
			excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 21));
			return excelMaterialDateList;		
		}
		
		public String validateExcelMaterialDeadline(int rowNum) throws InterruptedException {
			return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 20));
		}
		
		public String validateExcelMaterialDeadlineA(int rowNum) throws InterruptedException {
			return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 24));
		}
		
		public String validateExcelMaterialPlannedFloat(int rowNum) throws InterruptedException {
			return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 18));
		}
		
		public String validateExcelMaterialPlannedFloatA(int rowNum) throws InterruptedException {
			return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 22));
		}
		
		public String validateExcelSubmittalPlannedFloat(int rowNum) throws InterruptedException {
			return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 10));
		}
		
		public String validateExcelSubmittalDeadline(int rowNum) throws InterruptedException {
			return (ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 11));
		}
		
		public String validateExcelCurrentDelay(int rowNum, int cellNum) throws InterruptedException {
			String result = ExcelUtils.getExcelCachedValue("Date_Block", rowNum, cellNum);
			String excelCurrentDelay = String.valueOf((int) Math.abs(Double.parseDouble(result)));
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