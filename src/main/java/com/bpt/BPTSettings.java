package com.bpt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.google.gson.Gson;
import com.google.gson.internal.LinkedTreeMap;

@ConfigurationProperties(prefix = "BPT") 
public class BPTSettings {

	private String excelTitle;
	private String exportTitle;
	private String ownCompanyCode;
	private String cronJob;

	public String getExcelTitle() {
		return excelTitle;
	}

	public void setExcelTitle(String excelTitle) {
		this.excelTitle = excelTitle;
	}
	
	
	public String getOwnCompanyCode() {
		return ownCompanyCode;
	}

	public void setOwnCompanyCode(String ownCompanyCode) {
		this.ownCompanyCode = ownCompanyCode;
	}

	
	public String getCronJob() {
		return cronJob;
	}

	public void setCronJob(String cronJob) {
		this.cronJob = cronJob;
	}

	/**
	 * 根据Class Name获取Import Excel每列属性
	 * @param className
	 * @return
	 */
	public HashMap<String, HashMap<String, String>> getExcelTitlePropertyByClassName(String className) {
		Gson gson = new Gson();
		
		@SuppressWarnings("unchecked")
		HashMap<String, List<LinkedTreeMap<String, Object>>> map = gson.fromJson(excelTitle, HashMap.class);
		
		if (!map.containsKey(className)) {
			return new HashMap<String, HashMap<String, String>>();
		}
		
		List<LinkedTreeMap<String, Object>> list = map.get(className);
		
		if (list == null || list.size() == 0) {
			return new HashMap<String, HashMap<String, String>>();
		}
		
		HashMap<String, HashMap<String, String>> propertyMap = new HashMap<String, HashMap<String, String>>();
		
		LinkedTreeMap<String, Object> property = list.get(0);
		Iterator<Entry<String, Object>> iterator = property.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, Object> entry = iterator.next();
			@SuppressWarnings("unchecked")
			
			HashMap<String, String> tmp = gson.fromJson(gson.toJson(entry.getValue()).toString(), HashMap.class);
			
			propertyMap.put(entry.getKey(), tmp);
		}
		
		return propertyMap;
	}
	
	/**
	 * 根据Class Name获取Import Title
	 * @param className
	 * @return
	 */
	public HashMap<String, String> getExcelTitleMapByClassName(String className) {
		Gson gson = new Gson();
		
		@SuppressWarnings("unchecked")
		HashMap<String, List<LinkedTreeMap<String, String>>> map = gson.fromJson(excelTitle, HashMap.class );
		
		if (!map.containsKey(className)) {
			return new HashMap<String, String>();
		}
		
		List<LinkedTreeMap<String, String>> list = map.get(className);
		
		if (list == null || list.size() < 2) {
			return new HashMap<String, String>();
		}
		
		HashMap<String, String> titleMap = new HashMap<String, String>();
		
		LinkedTreeMap<String, String> title = list.get(1);
		Iterator<Entry<String, String>> iterator = title.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, String> entry = iterator.next();
			
			titleMap.put(entry.getKey(), entry.getValue());
		}
		
		return titleMap;
	}

	public String getExportTitle() {
		return exportTitle;
	}

	public void setExportTitle(String exportTitle) {
		this.exportTitle = exportTitle;
	}
	
	/**
	 * 根据Class Name获取Export Title
	 * @param className
	 * @return
	 */
	public List<HashMap<String, String>> getExportTitleByClassName(String className) {
		Gson gson = new Gson();
		
		@SuppressWarnings("unchecked")
		HashMap<String, List<LinkedTreeMap<String, String>>> map = gson.fromJson(exportTitle, HashMap.class );
		
		if (!map.containsKey(className)) {
			return new ArrayList<HashMap<String, String>> ();
		}
		
		List<LinkedTreeMap<String, String>> list = map.get(className);
		
		if (list == null) {
			return new ArrayList<HashMap<String, String>> ();
		}
		
		List<HashMap<String, String>> titleList = new ArrayList<HashMap<String, String>>();
		
		for (LinkedTreeMap<String, String> tmp : list) {
			HashMap<String, String> titleMap = new HashMap<String, String>();
			
			Iterator<Entry<String, String>> iterator = tmp.entrySet().iterator();
			while (iterator.hasNext()) {
				Entry<String, String> entry = iterator.next();
				
				titleMap.put(entry.getKey(), entry.getValue());
			}
			
			titleList.add(titleMap);
		}
		
		return titleList;
	}


	private String excelColumnProperty;
	private String excelTitleConfig;

	public String getExcelColumnProperty() {
		return excelColumnProperty;
	}

	public void setExcelColumnProperty(String excelColumnProperty) {
		this.excelColumnProperty = excelColumnProperty;
	}
	
	public String getExcelTitleConfig() {
		return excelTitleConfig;
	}

	public void setExcelTitleConfig(String excelTitleConfig) {
		this.excelTitleConfig = excelTitleConfig;
	}

	/**
	 * 根据Class Name获取Import Excel每列属性
	 * @param className
	 * @return HashMap<列名称, HashMap<属性名称, 属性值>>
	 */
	public HashMap<String, HashMap<String, String>> getExcelColumnPropertyByClassName(String className) {
		HashMap<String, HashMap<String, String>> propertyMap = new HashMap<String, HashMap<String, String>>();
		
		Gson gson = new Gson();
		
		@SuppressWarnings("unchecked")
		HashMap<String, LinkedTreeMap<String, Object>> map = gson.fromJson(excelColumnProperty, HashMap.class);
		
		if (!map.containsKey(className)) {
			return propertyMap;
		}
		
		LinkedTreeMap<String, Object> property = map.get(className);
		
		
		if (property == null || property.size() == 0) {
			return propertyMap;
		}
		
		Iterator<Entry<String, Object>> iterator = property.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, Object> entry = iterator.next();
			@SuppressWarnings("unchecked")
			
			HashMap<String, String> tmp = gson.fromJson(gson.toJson(entry.getValue()).toString(), HashMap.class);
			
			propertyMap.put(entry.getKey(), tmp);
		}
		
		return propertyMap;
	}
	
	/**
	 * 根据Class Name获取Import Excel标题配置
	 * @param className
	 * @return HashMap<自定义标题, 标准标题>
	 */
	public HashMap<String, String> getExcelTitleConfigByClassName(String className) {
		HashMap<String, String> titleMap = new HashMap<String, String>();
		
		Gson gson = new Gson();
		
		@SuppressWarnings("unchecked")
		HashMap<String, LinkedTreeMap<String, String>> map = gson.fromJson(excelTitleConfig, HashMap.class );
		
		if (!map.containsKey(className)) {
			return titleMap;
		}
		
		LinkedTreeMap<String, String> title = map.get(className);
		
		if (title == null || title.size() == 0) {
			return titleMap;
		}
		
		Iterator<Entry<String, String>> iterator = title.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, String> entry = iterator.next();
			
			titleMap.put(entry.getKey(), entry.getValue());
		}
		
		return titleMap;
	}
}
