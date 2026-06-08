package com.ciq.ui.automation.constants;

import java.io.File;
import java.nio.file.Paths;
import com.ciq.ui.automation.enums.ConfigProperties;
import com.ciq.ui.automation.utils.PropertyUtils;


/**
 * Framework Constants holds all the constant values used within the framework.
 * If some value needs to be changed or modified often, then it should be stored in the property files.
 */

public final class FrameworkConstants {

	private FrameworkConstants() {}

	private static final String RESOURCES_FOLDER_PATH = System.getProperty("user.dir")+"/src/test/resources";
	private static final String CONFIG_FILE_PATH = RESOURCES_FOLDER_PATH+"/Config/config.properties";
	private static final String TEST_DATA_EXCEL_PATH = RESOURCES_FOLDER_PATH+"/Excel/testdata.xlsx";
	private static final String DATE_BLOCK_EXCEL_PATH = RESOURCES_FOLDER_PATH+"/Excel/Date_Block.xlsx";
	private static final String DATE_BLOCK_TRIGGER_EXCEL_PATH = RESOURCES_FOLDER_PATH+"/Excel/Date_Block_Trigger.xlsx";
	private static final String LINKING_COMPUTATIONS_EXCEL_PATH = RESOURCES_FOLDER_PATH+"/Excel/Linking_Computations.xlsx";
	private static final String TEST_DATA_JSON_PATH = RESOURCES_FOLDER_PATH+"/JSON/data.json";
	private static final String EXTENT_REPORT_FOLDER_PATH = System.getProperty("user.dir")+"/extent-output/";
	private static final String RUNNER_MANAGER_SHEET_NAME = "RUNNERMANAGER";
	private static final String ITERATION_DATA_SHEET_NAME = "DATA";
	private static final String MATERIAL_IMPORT_CSV_PATH = RESOURCES_FOLDER_PATH +"/CSV/Material_Log.csv";
	private static final String SUBMITTAL_IMPORT_CSV_PATH = RESOURCES_FOLDER_PATH +"/CSV/Submittal_Log.csv";
	private static final String SCHEDULE_IMPORT_CSV_PATH = RESOURCES_FOLDER_PATH +"/CSV/Schedule_Log.csv";
	private static final String ATTACHMENT_FILE_PATH = RESOURCES_FOLDER_PATH+"/Sample.pdf";
	public static final String DOWNLOAD_FOLDER_PATH =  System.getProperty("user.dir") + File.separator + "download" + File.separator;
	public static final String BATCH_FILE_PATH = RESOURCES_FOLDER_PATH+"/RefreshDateBlockExcel.bat";
	private static String extentReporFilePath = "";

	
	
	public static String getConfigFilePath() {
		return CONFIG_FILE_PATH;
	}

	public static String getTestDataExcelPath() {
		return TEST_DATA_EXCEL_PATH;
	}
	
	public static String getMaterialImportCSVPath() {
		return MATERIAL_IMPORT_CSV_PATH;
	}
	
	public static String getSubmittalImportCSVPath() {
		return SUBMITTAL_IMPORT_CSV_PATH;
	}
	
	public static String getScheduleImportCSVPath() {
		return SCHEDULE_IMPORT_CSV_PATH;
	}
	
	public static String getAttachmentPath() {
		return ATTACHMENT_FILE_PATH;
	}

	public static String getTestDataJsonPath() {
		return TEST_DATA_JSON_PATH;
	}

	public static String getRunnerManagerSheetName() {
		return RUNNER_MANAGER_SHEET_NAME;
	}
	
	public static String getIterationDataSheetName() {
		return ITERATION_DATA_SHEET_NAME;
	}
	
	public static String getDateBlockExcelPath() {
		return DATE_BLOCK_EXCEL_PATH;
	}
	
	public static String getDateBlockTriggerExcelPath() {
		return DATE_BLOCK_TRIGGER_EXCEL_PATH;
	}

	public static String getLinkingComputationsExcelPath() {
		return LINKING_COMPUTATIONS_EXCEL_PATH;
	}
	
	public static String getDownloadPath() {
		 return (Paths.get(DOWNLOAD_FOLDER_PATH).toAbsolutePath().toString());
	}
	
	public static String getBatchFilePath() {
		return (Paths.get(BATCH_FILE_PATH).toAbsolutePath().toString());
	}
	
	/**
	 * @return Extent Report path where the index.html file will be generated.
	 */
	
	public static String getExtentReportFilePath() {
		if(extentReporFilePath.isEmpty()) {
			extentReporFilePath = createReportPath();
		}
		return extentReporFilePath;
	}
	
	
	public static String getExtentReportFolderPath() {
		return EXTENT_REPORT_FOLDER_PATH;
	}
	
	/**
	 * @return If Override reports value in the 
	 * property file is no,then the timestamp will be appended
	 */
	
	private static String createReportPath() {
		if(PropertyUtils.getValue(ConfigProperties.OVERRIDEREPORTS).equalsIgnoreCase("no")) {
			return getExtentReportFolderPath()+System.currentTimeMillis()+"_index.html";
		} else {
			return getExtentReportFolderPath()+"index.html";
		}
	}
}
