package com.bpt.interfaces;

import java.io.File;
import java.io.FileFilter;
import java.math.BigDecimal;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;

import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.BPTSettings;
import com.bpt.entity.RMBUSD;
import com.bpt.service.RMBUSDService;
import com.bpt.util.ERPException;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.analysis.BigExcelOrXMLAnalysis;

@Component
public class RMBUSDInterface {
	
	@Autowired
    BPTSettings bptSettings;
	@Autowired
	private RMBUSDService  rmbUSDService;
	
	public void readData(String templateName, int rowHeader) {
		File directory = new File(templateName);//设定为当前文件夹 
		if (!directory.isDirectory()) {
			throw new ERPException(templateName + " 非有效路径.");
		}
		
		// 获取路径下所有的Excel文件
		File[] fileArr = directory.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if (file.getName().endsWith(".xls") 
						|| file.getName().endsWith(".xlsx") 
						|| file.getName().endsWith(".xlsm")) {
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(fileArr)) {
			throw new ERPException(templateName + " 中没有找到扩展名为xls、xlsx、xlsm的文件.");
		}
		
		// 获取最近Excel文件
		long lastModified = 0;
		File file = null;
		
		for (int i = 0; i < fileArr.length; i ++) {
			if (lastModified < fileArr[i].lastModified()) {
				lastModified = fileArr[i].lastModified();
				file = fileArr[i];
			}
		}
		
		BigExcelOrXMLAnalysis bigExcel = new BigExcelOrXMLAnalysis();
		try {
			bigExcel.processOneSheet(file.getPath() , "RMB-USD");
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		analyzeList(bigExcel.getList(), rowHeader);
	}

	public void analyzeList(List<List<String>> listList, int rowHeader) {
		if (ObjectUtils.isEmpty(listList))
			throw new RuntimeException("解析数据空.");
		
		// 所有的字段信息
        HashMap<String, String> title = bptSettings.getExcelTitleConfigByClassName("RMBUSD");
        HashMap<String, HashMap<String, String>> property = bptSettings.getExcelColumnPropertyByClassName("RMBUSD");
        
        // 所有的列信息,以列编号——列信息的形式保存
        Map<Integer, HashMap<String, String>> columnMap = buildColumnMap(listList.get(rowHeader), title, property);;
		if (ObjectUtils.isEmpty(columnMap))
			throw new RuntimeException("解析标题空.");
		
		for (int i = rowHeader + 1; i < listList.size(); i ++) {
			// 获取指定数据行
			List<String> data = listList.get(i);
			// 允许为空
			if (ObjectUtils.isEmpty(data))
				continue;
			
			RMBUSD tmp = buildRMBUSD(columnMap, data);
			if (tmp == null)
				continue;
			
			rmbUSDService.save(tmp);
		}
	}
	
	private Map<Integer, HashMap<String, String>> buildColumnMap(List<String> list, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) {
		if (ObjectUtils.isEmpty(list)) {
			return null;
		}
		
		// 存放列信息的Map
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		
		String name = null;
		HashMap<String, String> tmp = null;
		HashSet<String> has = new HashSet<String>();
		
		// 遍历列
		for (int i = 0; i < list.size(); i++) {
			name = list.get(i);
			
			if (!title.containsKey(name)) {
				continue;
			}
				
			// 将每一列的字段存起来
			tmp = new HashMap<String, String>();
			tmp.put("name", title.get(name));
			tmp.putAll(property.get(title.get(name)));
			
			map.put(i, tmp);
			
			// 记录获得列
			has.add(title.get(name));
		}
		
		// 判断数据是否齐全
		Iterator<Entry<String, HashMap<String, String>>> iterator = property.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, HashMap<String, String>> entry = iterator.next();
			
			tmp = entry.getValue();
			
			if (tmp.get("isNeed").equals("Y") && !has.contains(entry.getKey())) {
				return null;
			}
		}
		
		return map;
	}
	
	private RMBUSD buildRMBUSD(Map<Integer, HashMap<String, String>> columnMap, List<String> list) {
		RMBUSD rmbUSD = new RMBUSD();
		
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		map.putAll(columnMap);
		
		for (int j = 0; j < list.size(); j++) {
			// 非解析列
			if (!columnMap.containsKey(j))
				continue;
			
			// 获取单元各以及所在列的信息
			String data = list.get(j);
			HashMap<String, String> excelColumn = columnMap.get(j);
			map.remove(j);
			
			String msg = "";
			
			// 根据数据类型分别处理
			switch (excelColumn.get("type")) {
			case "NumberColumn":
				msg = setNumberColumn(rmbUSD, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "TimeColumn":
				msg = setTimeColumn(rmbUSD, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			default:
				break;
			}
		}
			
		for (HashMap<String, String> tmp : map.values()) {
			if (tmp.get("isNeed").equals("Y")) {
				return null;
			}
		}
			
		return rmbUSD;
	}
	
	private String setNumberColumn(RMBUSD rmbUSD, HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = StringUtils.ObjectToString(data);
		
		switch (excelColumn.get("name")) {
		case "buyingRate":
			BigDecimal buyingRate = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				buyingRate = new BigDecimal(criteria).setScale(2, BigDecimal.ROUND_HALF_UP);

				rmbUSD.setBuyingRate(buyingRate);
			}

			if (excelColumn.get("isNeed").equals("Y") && buyingRate == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "sellingRate":
			BigDecimal sellingRate = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				sellingRate = new BigDecimal(criteria).setScale(2, BigDecimal.ROUND_HALF_UP);

				rmbUSD.setSellingRate(sellingRate);
			}

			if (excelColumn.get("isNeed").equals("Y") && sellingRate == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "middleRate":
			BigDecimal middleRate = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				middleRate = new BigDecimal(criteria).setScale(2, BigDecimal.ROUND_HALF_UP);

				rmbUSD.setMiddleRate(middleRate);
			}

			if (excelColumn.get("isNeed").equals("Y") && middleRate == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
/*		case "variety":
			BigDecimal variety = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				variety = new BigDecimal(criteria).setScale(2, BigDecimal.ROUND_HALF_UP);

				rmbUSD.setVariety(variety);
			}

			if (excelColumn.get("isNeed").equals("Y") && variety == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
*/		case "safeMiddleRate":
			BigDecimal safeMiddleRate = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				safeMiddleRate = new BigDecimal(criteria).setScale(2, BigDecimal.ROUND_HALF_UP);

				rmbUSD.setSafeMiddleRate(safeMiddleRate);
			}

			if (excelColumn.get("isNeed").equals("Y") && safeMiddleRate == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
/*		case "safeVariety":
			BigDecimal safeVariety = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				safeVariety = new BigDecimal(criteria).setScale(2, BigDecimal.ROUND_HALF_UP);

				rmbUSD.setSafeVariety(safeVariety);
			}

			if (excelColumn.get("isNeed").equals("Y") && safeVariety == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
*/		default:
			break;
		}
		
		return prompt;
	}
	
	private String setTimeColumn(RMBUSD rmbUSD, HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = StringUtils.ObjectToString(data);
		Date date = null;

		if (criteria.matches("^\\d+(.\\d*)?$")) {
			Calendar c = new GregorianCalendar(1900, 0, -1);
			Date d = c.getTime();
			// criteria是距离1900年1月1日的天数
			date = DateUtils.addDays(d, new BigDecimal(criteria).setScale(0, BigDecimal.ROUND_HALF_UP).intValue());
		} else {
			String value = formatTime(criteria);
			if (!StringUtils.isTrimEmpty(value)) {
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				ParsePosition pos = new ParsePosition(0);
				date = format.parse(value, pos);
			}
		}

		switch (excelColumn.get("name")) {
		case "date":
			if (date != null) {
				rmbUSD.setDate(date);
			}

			if (excelColumn.get("isNeed").equals("Y") && date == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
			}
			break;
		default:
			break;
		}

		return prompt;
	}
	
	private String formatTime(String value) {
		value = value.replaceAll("(日|秒)", " ");
		value = value.replaceAll("(点\\s*)|(时\\s*)|(分\\s*)", ":");
		value = value.replaceAll("\\s+", " ").trim();

		if (value.endsWith(":")) {
			value += "00";
		}

		String ragex = "^(1[0-9]|2[0-3]|0?[0-9])(:([1-5][0-9]|0?[0-9])(:([1-5][0-9]|0?[0-9]))?)?$";

		if (Pattern.matches(ragex, value)) {
			String ragex_hh24 = "^1[0-9]|2[0-3]|0?[0-9]$";
			String ragex_mi = "^(1[0-9]|2[0-3]|0?[0-9]):([1-5][0-9]|0?[0-9])$";

			if (Pattern.matches(ragex_hh24, value)) {
				value = value + ":00:00";
			} else if (Pattern.matches(ragex_mi, value)) {
				value = value + ":00";
			}
		}

		if (Pattern.matches(ragex, value)) {
			return value;
		}

		return "";
	}
}
