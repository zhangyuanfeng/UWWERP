package com.bpt.util.analysis;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bpt.util.StringUtils;

public class ComCSVAnalysis {
	
	private final static Logger logger = LoggerFactory.getLogger(ComCSVAnalysis.class);
	
	private List<String[]> list = new ArrayList<>();

	public List<String[]> getList() {
		return list;
	}
	
	public void process(File csv) throws Exception {
		if (!csv.exists() || !csv.isFile())
			return ;
		
		if (!csv.getName().toLowerCase().endsWith(".csv") && !csv.getName().toLowerCase().endsWith(".txt"))
			return ;
		
		String suffix = "csv";
		if (csv.getName().toLowerCase().endsWith(".txt"))
			suffix = "txt";
		
		logger.info("CSVAnalysis.process("+ csv.getAbsolutePath() +")...start");
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new InputStreamReader(new FileInputStream(csv), "GBK"));
			
			String line = null;
			 while((line = reader.readLine()) != null){
				 if (StringUtils.isTrimEmpty(line))
					 continue;
				 
				 String[] arr = lineForamt(line, suffix);
				 if (arr != null)
					 list.add(arr);
			 }
			 
			 reader.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
		
		logger.info("CSVAnalysis.process("+ csv.getAbsolutePath() +")...end");
	}
	
	private String[] lineForamt(String line, String suffix) {
		Matcher m = Pattern.compile("\\t$").matcher(line);
		line = m.replaceAll("");
		
		String[] arr = null;
		if (suffix.equals("txt")) {
			
			m = Pattern.compile("\\|$").matcher(line.trim());
			line = m.replaceAll("");
			
			m = Pattern.compile("^\\|").matcher(line.trim());
			line = m.replaceAll("");
			
			arr = line.split("\\|");
		} else {
			arr = line.split("\\,");
		}
		
		if (arr.length == 0) 
			return null;
		
		for (int i = 0; i < arr.length; i ++) {
			String tmp = arr[i].trim();
			if (!tmp.equals("")) {
				m = Pattern.compile("^[\\=\"]+").matcher(tmp);
				tmp = m.replaceAll("");
				
				m = Pattern.compile("\"+$").matcher(tmp);
				tmp = m.replaceAll("");
			}
			
			arr[i] = tmp;
		}
		
		return arr;
	}
}
