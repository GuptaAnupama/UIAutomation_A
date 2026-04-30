package com.ciq.perf.automation.utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MetricsLogger {

	    private static final String FILE_PATH = "reports/performance.csv";
	    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	    public static void log(String testName, long duration) {

	        try {
	            File file = new File(FILE_PATH);
	            file.getParentFile().mkdirs();

	            boolean isNewFile = file.length() == 0;

	            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {

	                // ✅ Write header only once
	                if (isNewFile) {
	                    writer.write("TestName,Duration(seconds),Timestamp");
	                    writer.newLine();
	                }

	                // ✅ Generate timestamp
	                String timestamp = LocalDateTime.now().format(FORMATTER);

	                // ✅ Build row
	                String row = String.join(",",testName,String.valueOf(duration),timestamp);

	                // ✅ Write row
	                writer.write(row);
	                writer.newLine();
	            }

	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	    }
}