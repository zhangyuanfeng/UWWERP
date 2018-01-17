package com.bpt.interfaces.derivative;

import java.io.File;
import java.io.FileFilter;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.BPTSettings;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeFutureGroupBalance;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.Item;
import com.bpt.service.DerivativeAccountService;
import com.bpt.service.DerivativeFutureGroupBalanceService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.ScheduleService;
import com.bpt.util.ERPException;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.analysis.CSVAnalysis;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;

@Component
public class FutureGroupBalanceInterface {
	
	@Autowired
	private DerivativeAccountService derivativeAccountService;
	@Autowired
	BPTSettings bptSettings;
	@Autowired
	private DerivativeProductService derivativeProductService;
	@Autowired
	private ItemService itemService;
    @Autowired
    private ItemGroupService itemGrpSvc;
	@Autowired
	private DerivativeFutureGroupBalanceService derivativeFutureGroupBalanceService;

	private final Logger logger = LoggerFactory.getLogger(FutureGroupBalanceInterface.class);
	
	public void readData(String path) {
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String date = format.format(new Date());
		
		File dir = new File(path+ "\\" + date);
		if (!dir.exists() || !dir.isDirectory()) {
			throw new ERPException(path+ "\\" + date + " 非有效路径.");
		}
				
		Map<String, DerivativeAccount> dirMap = new HashMap<>();
		
		// 获取路径下所有的 文件夹
		dir.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if (file.isDirectory()) {
					File dirNext = new File(path + "\\" + date + "\\" + file.getName());
					if  (!dirNext.exists() || !dirNext.isDirectory())
						return false;
					
					DerivativeAccount account = derivativeAccountService.findByName(file.getName());
					if (account == null)
						return false;
					
					dirMap.put(date + "\\" + file.getName(), account);
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(dirMap))
			throw new ERPException(path + " 没有有效二级目录(格式:\\(账号)\\"+  date +").");
		
		// 所有的字段信息
		HashMap<String, String> title = bptSettings.getExcelTitleConfigByClassName("DerivativeFutureGroupBalance");
		HashMap<String, HashMap<String, String>> property = bptSettings.getExcelColumnPropertyByClassName("DerivativeFutureGroupBalance");
		
		StringBuffer msg = new StringBuffer();
		
		Iterator<Entry<String, DerivativeAccount>> iterator = dirMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, DerivativeAccount> entry = iterator.next();
			
			try {
				String tmp = analyzeFile(path + "\\" + entry.getKey(), entry.getValue(), title, property);
				if (!StringUtils.isTrimEmpty(tmp))
					msg.append(tmp);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		if (msg.length() > 0)
			logger.info(msg.toString());
	}
	
	public void readAccountData(String path, DerivativeAccount initaccount) {
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String date = format.format(new Date());
		
		File dir = new File(path+ "\\" + date);
		if (!dir.exists() || !dir.isDirectory()) {
			throw new ERPException(path+ "\\" + date + " 非有效路径.");
		}
				
		Map<String, DerivativeAccount> dirMap = new HashMap<>();
		
		// 获取路径下所有的 文件夹
		dir.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if (file.isDirectory()) {
					File dirNext = new File(path + "\\" + date + "\\" + file.getName());
					if  (!dirNext.exists() || !dirNext.isDirectory())
						return false;
					
					DerivativeAccount account = derivativeAccountService.findByName(file.getName());
					if (account == null && account.getId().intValue()!=initaccount.getId())
						return false;
					
					dirMap.put(date + "\\" + file.getName(), account);
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(dirMap))
			throw new ERPException(path + " 没有有效二级目录(格式:\\(账号)\\"+  date +").");
		
		// 所有的字段信息
		HashMap<String, String> title = bptSettings.getExcelTitleConfigByClassName("DerivativeFutureGroupBalance");
		HashMap<String, HashMap<String, String>> property = bptSettings.getExcelColumnPropertyByClassName("DerivativeFutureGroupBalance");
		
		StringBuffer msg = new StringBuffer();
		
		Iterator<Entry<String, DerivativeAccount>> iterator = dirMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, DerivativeAccount> entry = iterator.next();
			
			try {
				String tmp = analyzeFile(path + "\\" + entry.getKey(), entry.getValue(), title, property);
				if (!StringUtils.isTrimEmpty(tmp))
					msg.append(tmp);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		if (msg.length() > 0)
			logger.info(msg.toString());
	}
	
	protected String analyzeFile(String path, DerivativeAccount account, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) throws Exception {
		File directory = new File(path);

		// 获取路径下所有的Excel文件
		File[] fileArr = directory.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if (file.getName().endsWith(".csv") 
						&& file.getName().indexOf(StringConstants.Transaction_Future_Group) != -1) {
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(fileArr)) {
			logger.info(path + " 中没有找到扩展名为csv的文件.");
			List<Item> groupList = itemService.findByGroup(itemGrpSvc.findByName(ItemGroupConst.Future_Group).getId());
			for(Item futuregroup:groupList){
				DerivativeFutureGroupBalance lastFutureBalance = 
						derivativeFutureGroupBalanceService.findLastTradeDateByAccountAndFutureGroup
						(account.getId(), futuregroup.getId());
				if(lastFutureBalance!=null){
					DerivativeFutureGroupBalance tempData = new DerivativeFutureGroupBalance();
					tempData.setAccount(account);
					tempData.setTradeDate(new Date());
					tempData.setFutureGroup(futuregroup);
					tempData.setTodaycost(new BigDecimal(0));
					derivativeFutureGroupBalanceService.save(tempData);
				}
			}
			return "文件不存在";
		}else{
			// 获取最近Excel文件
			long lastModified = 0;
			File file = null;
	
			for (int i = 0; i < fileArr.length; i ++) {
				if (lastModified < fileArr[i].lastModified()) {
					lastModified = fileArr[i].lastModified();
					file = fileArr[i];
				}
			}
			
			String prefix = path + "\\" + file.getName() + " ";
			
			String msg = "";
			try {
				if (file.getName().endsWith(".csv")) {
					Date today = new Date();
					msg = analyzeCSV(file, today, title, property,account);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			
			if (StringUtils.isTrimEmpty(msg))
				return "";
			return prefix + msg;
		}
	}
	
	protected String analyzeCSV(File csv, Date tradeDate, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property,DerivativeAccount account) throws Exception {
		List<String[]> list = new ArrayList<>();
		
		try {
			CSVAnalysis analysis = new CSVAnalysis();
			analysis.process(csv);
			
			list = analysis.getList();

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		if (ObjectUtils.isEmpty(list))
			return "解析失败.";
		
		return analyzeList(list, tradeDate, title, property,account);
	}
	
	private String analyzeList(List<String[]> list, Date tradeDate, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property, DerivativeAccount account) throws Exception {
		int row = -1;
		// 所有的列信息,以列编号——列信息的形式保存
		Map<Integer, HashMap<String, String>> columnMap = null;
		
		for (int rowNum = 0; rowNum < list.size(); rowNum ++) {
			// 获取指定数据行
			String[] arr = list.get(rowNum);
			// 允许为空
			if (ObjectUtils.isEmpty(arr))
				continue;
			
			if (columnMap == null) {
				columnMap = buildColumnMap(arr, title, property);
				if (columnMap != null) {
					row = rowNum;
					break;
				}
			}
		}
		
		if (row == -1)
			return "解析数据空.";

		List<DerivativeFutureGroupBalance> tmpList = new ArrayList<>();
		
		// 遍历每一行数据
		for (int i = row + 1; i < list.size(); i++) {
			// 获取指定数据行
			String[] arr = list.get(i);
			// 允许为空
			if (ObjectUtils.isEmpty(arr))
				continue;
			if(arr.length==12){
				continue;
			}

			DerivativeFutureGroupBalance tmp = buildDerivativeFutureGroupBalance(columnMap, arr);
			if (tmp != null) {
				tmpList.add(tmp);
			}
		}
		
		if (ObjectUtils.isEmpty(tmpList))
			return "解析数据空.";

		try {		
			List<Item> groupList = itemService.findByGroup(itemGrpSvc.findByName(ItemGroupConst.Future_Group).getId());
			BigDecimal totalCommission = new BigDecimal("0");
			for(Item futuregroup:groupList){
				DerivativeFutureGroupBalance tempData = derivativeFutureGroupBalanceService.
						findByAccountAndTradeDateAndFutureGroup(account, tradeDate, futuregroup);
				DerivativeFutureGroupBalance lastFutureBalance = 
						derivativeFutureGroupBalanceService.findLastTradeDateByAccountAndFutureGroup
						(account.getId(), futuregroup.getId());

				if(tempData==null){
					BigDecimal cost = new BigDecimal("0");
					tempData = new DerivativeFutureGroupBalance();
					for (DerivativeFutureGroupBalance data : tmpList) {
						if(data.getFutureGroup().getId().intValue() == futuregroup.getId().intValue()){
							cost = cost.add(data.getTodaycost());
						}
					}
					if(cost.compareTo(new BigDecimal("0"))>0 || lastFutureBalance!=null){
						tempData.setAccount(account);
						tempData.setTradeDate(tradeDate);
						tempData.setFutureGroup(futuregroup);
						tempData.setTodaycost(cost);
						derivativeFutureGroupBalanceService.save(tempData);
						totalCommission = totalCommission.add(cost);
					}
				}else{
					BigDecimal cost = new BigDecimal("0");
					for (DerivativeFutureGroupBalance data : tmpList) {
						if(data.getFutureGroup().getId().intValue() == futuregroup.getId().intValue()){
							cost = cost.add(data.getTodaycost());
						}
					}
					tempData.setTotalCost(tempData.getTotalCost().add(cost).subtract(tempData.getTodaycost()));
					tempData.setTodaycost(cost);
					tempData.setTotalNetProfit(tempData.getTotalGrossProfit().subtract(tempData.getTotalCost()));
					derivativeFutureGroupBalanceService.save(tempData);
					totalCommission = totalCommission.add(cost);
				}
			}	
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return "";
	}
	
	private Map<Integer, HashMap<String, String>> buildColumnMap(String[] arr, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) {
		if (ObjectUtils.isEmpty(arr)) {
			return null;
		}
		
		// 存放列信息的Map
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		
		String name = null;
		HashMap<String, String> tmp = null;
		HashSet<String> has = new HashSet<String>();
		
		// 遍历列
		for (int i = 0; i < arr.length; i++) {
			name = arr[i];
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
	
	private DerivativeFutureGroupBalance buildDerivativeFutureGroupBalance( 
			Map<Integer, HashMap<String, String>> columnMap, String[] arr) {
		DerivativeFutureGroupBalance derivativeFutureGroupBalance = new DerivativeFutureGroupBalance();
		
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		map.putAll(columnMap);
		
		for (int j = 0; j < arr.length; j++) {
			// 非解析列
			if (!columnMap.containsKey(j))
				continue;
			
			// 获取单元各以及所在列的信息
			String data = arr[j];
			HashMap<String, String> excelColumn = columnMap.get(j);
			map.remove(j);
			
			String msg = "";
			
			// 根据数据类型分别处理
			switch (excelColumn.get("type")) {
			case "NumberColumn":
				msg = setNumberColumn(derivativeFutureGroupBalance, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "ForeignColumn":
				msg = setForeignColumn(derivativeFutureGroupBalance, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			default:
				break;
			}
		}
			
		for (HashMap<String, String> tmp : map.values()) {
			if (!tmp.get("name").equals("positionType") && tmp.get("isNeed").equals("Y")) {
				return null;
			}
		}
			
		return derivativeFutureGroupBalance;
	}
	
	private String setNumberColumn(DerivativeFutureGroupBalance derivativeFutureGroupBalance, 
			HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		
		switch (excelColumn.get("name")) {
		case "totalCost":
			BigDecimal totalCost = null;
			if(criteria!=null){
				criteria = criteria.replace(",", "");
			}
			System.out.println("Cost:"+criteria);
			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				totalCost = new BigDecimal(criteria);
				System.out.println("totalCost:"+totalCost);
				derivativeFutureGroupBalance.setTodaycost(totalCost);
			}

			if (excelColumn.get("isNeed").equals("Y") && totalCost == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	private String setForeignColumn(DerivativeFutureGroupBalance derivativeFutureGroupBalance, 
			HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		
		switch (excelColumn.get("name")) {
		case "productCode":
			DerivativeProduct product = derivativeProductService.findByCode(criteria);
			
			if (product != null && product.getFutureGroup() != 0){
				derivativeFutureGroupBalance.setFutureGroup(itemService.findById(product.getFutureGroup()));
				derivativeFutureGroupBalance.setTradeDate(new Date());
			}
			if (excelColumn.get("isNeed").equals("Y") && derivativeFutureGroupBalance.getFutureGroup() == null) {
				prompt = excelColumn.get("name") + "[" + criteria + "]'s FutureGroup does not exist.";
			}
			break;
		case "totalCost":
			BigDecimal totalCost = null;
			if(criteria!=null){
				criteria = criteria.replace(",", "");
			}
			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				totalCost = new BigDecimal(criteria);
				derivativeFutureGroupBalance.setTodaycost(totalCost);
			}

			if (excelColumn.get("isNeed").equals("Y") && totalCost == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
}
