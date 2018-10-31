package com.bpt.interfaces.derivative;

import java.io.File;
import java.io.FileFilter;
import java.math.BigDecimal;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.BPTSettings;
import com.bpt.entity.Company;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.CompanyService;
import com.bpt.service.DerivativeAccountService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.DerivativeTransactionService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.ScheduleService;
import com.bpt.util.ERPException;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.analysis.CSVAnalysis;
import com.constant.ItemEnum;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;

@Component
public class TransactionInterface {
	
	@Autowired
	private DerivativeAccountService derivativeAccountService;
	@Autowired
	BPTSettings bptSettings;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private DerivativeProductService derivativeProductService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private DerivativeTransactionService derivativeTransactionService;
	
	private final Logger logger = LoggerFactory.getLogger(ScheduleService.class);
	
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
		HashMap<String, String> title = bptSettings.getExcelTitleConfigByClassName("DerivativeTransaction");
		HashMap<String, HashMap<String, String>> property = bptSettings.getExcelColumnPropertyByClassName("DerivativeTransaction");
		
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
			throw new ERPException(msg.toString());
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
		HashMap<String, String> title = bptSettings.getExcelTitleConfigByClassName("DerivativeTransaction");
		HashMap<String, HashMap<String, String>> property = bptSettings.getExcelColumnPropertyByClassName("DerivativeTransaction");
		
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
			throw new ERPException(msg.toString());
	}
	
	private String analyzeFile(String path, DerivativeAccount account, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) throws Exception {
		File directory = new File(path);
		// 获取路径下所有的Excel文件
		File[] fileArr = directory.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if ((file.getName().endsWith(".xls")
						|| file.getName().endsWith(".csv")
//						|| file.getName().endsWith(".xlsx") 
//						|| file.getName().endsWith(".xlsm")
						) && file.getName().indexOf(StringConstants.Transaction_File_Name) != -1) {
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(fileArr)) {
			logger.info(path + " 中没有找到扩展名为xls的Excel文件.");
			return ""; 
		}
		
		// 获取最近Excel文件
		long lastModified = 0;
		File file = null;
		
		long lastModifiedHK = 0;
		File fileHK = null;
		
		for (int i = 0; i < fileArr.length; i ++) {
			if (fileArr[i].getName().indexOf(StringConstants.Transaction_Hong_Kong) == -1) {
				if (lastModified < fileArr[i].lastModified()) {
					lastModified = fileArr[i].lastModified();
					file = fileArr[i];
				}
			} else {
				if (lastModifiedHK < fileArr[i].lastModified()) {
					lastModifiedHK = fileArr[i].lastModified();
					fileHK = fileArr[i];
				}
			}
		}
		String msg = "";
		if(file!=null){
			String fileName = file.getName();
			String prefix = path + "\\" + fileName + " ";
			
			File csv = null;
			if (fileName.endsWith(".xls")) {
				String csvName = fileName.substring(0, fileName.lastIndexOf("xls")) + "csv";
				csv = new File(path + "\\" + csvName);
				if (csv.exists())
					csv.delete(); 
				
				// 转化成csv文件
				if (!file.renameTo(csv)) 
					throw new ERPException(prefix + "转csv文件失败.");
			} else {
				csv = file;
			}
			
			try {
				msg = analyzeCSV(csv, account, title, property);
			} catch (Exception e) {
				e.printStackTrace();
			}
			
			if (!StringUtils.isTrimEmpty(msg))
				msg = prefix + msg;
		}
		String msgHK = "";
		
		if(fileHK!=null){
			String fileNameHK = fileHK.getName();
			String prefixHK = path + "\\" + fileNameHK + " ";
		
			File csvHK = null;
			if (fileNameHK.endsWith(".xls")) {
				String csvName = fileNameHK.substring(0, fileNameHK.lastIndexOf("xls")) + "csv";
				csvHK = new File(path + "\\" + csvName);
				if (csvHK.exists())
					csvHK.delete(); 
				
				// 转化成csv文件
				if (!fileHK.renameTo(csvHK)) 
					throw new ERPException(prefixHK + "转csv文件失败.");
			} else {
				csvHK = fileHK;
			}
			

			try {
				msgHK = analyzeCSV(csvHK, account, title, property);
			} catch (Exception e) {
				e.printStackTrace();
			}
			
			if (!StringUtils.isTrimEmpty(msgHK))
				msgHK = prefixHK + msgHK;

		}
		
		return msg + msgHK;
	}
	
	private String analyzeCSV(File csv, DerivativeAccount account, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) throws Exception  {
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
		
		return analyzeList(list, account, title, property);
	}
	
	private String analyzeList(List<String[]> list, DerivativeAccount account, 
			HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) {
		boolean isCNY = true;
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
					for (int i = 0; i < arr.length; i++) {
						if (!StringUtils.isTrimEmpty(arr[i])) {
							if (arr[i].indexOf("港币") != -1) {
								isCNY = false;
								break;
							}
							
						}
					}
					
					row = rowNum;
					break;
				}
			}
		}
		
		if (row == -1)
			return "解析数据空.";

		Item currency = ItemEnum.getInstance().CURRENCY_TYPE_CNY.getItem();
		
		StringBuffer msg = new StringBuffer();
		
		// 遍历每一行数据
		for (int i = row + 1; i < list.size(); i++) {
			// 获取指定数据行
			String[] arr = list.get(i);
			// 允许为空
			if (ObjectUtils.isEmpty(arr))
				continue;

			DerivativeTransaction tmp = buildDerivativeTransaction(account, columnMap, arr);
			if (tmp != null) {
				// GC开头的数据不用录入
				if (!StringUtils.isTrimEmpty(tmp.getExchangeName()) && tmp.getExchangeName().trim().startsWith("GC"))
					continue;
				
				if (!isCNY) {
					if (tmp.getExchangeRate() == null) {
						//msg.append("Row " + i + ":参考汇率 is empty. ");
						//continue;
						tmp.setExchangeRate(new BigDecimal(1));
					}
					
					BigDecimal price = tmp.getPrice().multiply(tmp.getExchangeRate()).setScale(3, BigDecimal.ROUND_HALF_UP);
				
					tmp.setPrice(price);
				}
				
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				SimpleDateFormat toDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				
				tmp.setTradeDate(
						toDate.parse(dateFormat.format(new Date()) + " " + tmp.getFormatTime(), new ParsePosition(0)));
				
				if (tmp.getProduct() != null)
					derivativeTransactionService.save(tmp);
				else {
					String exchangeName = tmp.getExchangeName();
					if (StringUtils.isTrimEmpty(tmp.getProductCode())) {
						msg.append("Row " + i + ":证券代码 is empty. ");
						continue;
					}
					if (StringUtils.isTrimEmpty(tmp.getProductName())) {
						msg.append("Row " + i + ":证券名称 is empty. ");
						continue;
					}
					if(StringUtils.isTrimEmpty(tmp.getExchangeName())){
						if (!isCNY){
							exchangeName = "深港通";
						}else if(tmp.getProductCode().startsWith("6")||tmp.getProductCode().startsWith("5")||tmp.getProductCode().startsWith("7")||tmp.getProductCode().startsWith("2")){
							exchangeName = "上海A股";
						}else{
							exchangeName = "深圳A股";
						}
					}
					
					Company exchange = companyService.findByNameCn(exchangeName);
					
					DerivativeProduct product = new DerivativeProduct();
					
					product.setProductTypeId(ItemEnum.getInstance().DERIVATIVE_TYPE_STOCK.getId());
					
					product.setProductCode(tmp.getProductCode());
					product.setProductName(tmp.getProductName());
					
					product.setCurrencyId(currency.getId());
					product.setExchangeId(exchange.getId());
					product.setLotVolume(1);
					
					product.setFutureGroup(ItemEnum.getInstance().DERIVATIVE_TYPE_STOCK.getId());
					
					product = derivativeProductService.save(product);
					
					tmp.setProduct(product);
					
					derivativeTransactionService.save(tmp);
				}
			}
		}
		
		return msg.toString();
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
			
			if (entry.getKey().equals("positionType")) 
				continue;
			
			tmp = entry.getValue();
			
			if (tmp.get("isNeed").equals("Y") && !has.contains(entry.getKey())) {
				return null;
			}
		}
		
		return map;
	}
	
	private DerivativeTransaction buildDerivativeTransaction(DerivativeAccount account, 
			Map<Integer, HashMap<String, String>> columnMap, String[] arr) {
		DerivativeTransaction derivativeTransaction = new DerivativeTransaction();
		derivativeTransaction.setDerivativeAccount(account);
		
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
				msg = setNumberColumn(derivativeTransaction, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "ForeignColumn":
				msg = setForeignColumn(derivativeTransaction, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "TimeColumn":
				msg = setTimeColumn(derivativeTransaction, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "BasicColumn":
				msg = setBasicColumn(derivativeTransaction, excelColumn, data);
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
			
		return derivativeTransaction;
	}
	
	private String setNumberColumn(DerivativeTransaction derivativeTransaction, 
			HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		
		switch (excelColumn.get("name")) {
		case "lot":
			Integer lot = null;

			if (criteria.matches("^[-+]?\\d+$")) {
				lot = new Integer(criteria);

				derivativeTransaction.setLot(lot);
			}

			if (excelColumn.get("isNeed").equals("Y") && lot == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+$"))
					prompt = excelColumn.get("name") + " [" + criteria + "] format is not supported.";
			}
			break;
		case "price":
			BigDecimal price = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				price = new BigDecimal(criteria);

				derivativeTransaction.setPrice(price);
			}

			if (excelColumn.get("isNeed").equals("Y") && price == null) {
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
	
	private String setForeignColumn(DerivativeTransaction derivativeTransaction, 
			HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		
		switch (excelColumn.get("name")) {
		case "productCode":
			DerivativeProduct product = derivativeProductService.findByCode(criteria);
			if (product == null) {
				derivativeTransaction.setProductCode(criteria);
			}
			derivativeTransaction.setProduct(product);
			break;
		case "tradeType":
			Item tradeType = null;
			if (!StringUtils.isTrimEmpty(criteria)) {
				if (criteria.indexOf("买") != -1)
					tradeType = ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_BUY.getItem();
				
				if (criteria.indexOf("卖") != -1)
					tradeType = ItemEnum.getInstance().DERIVATIVE_TRADING_TYPE_SELL.getItem();
			}
			
			if (tradeType == null) {
				ItemGroup tradeTypeGroup = itemGroupService.findByName(ItemGroupConst.Derivative_Trading_Type);
				tradeType = itemService.findByItemGroupAndName(tradeTypeGroup,criteria);
			}
			
			derivativeTransaction.setTradeType(tradeType);
			
			if (excelColumn.get("isNeed").equals("Y") && tradeType == null) {
				prompt = excelColumn.get("name") + "[" + criteria + "] does not exist.";
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	private String setTimeColumn(DerivativeTransaction derivativeTransaction, HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		String date = null;

		String value = formatTime(criteria);
		if (StringUtils.isTrimEmpty(value)) {
			date = null;
		} else {
			date = value;
		}
		
		switch (excelColumn.get("name")) {
		case "formatTime":
			derivativeTransaction.setFormatTime(date);;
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
	
	private String setBasicColumn(DerivativeTransaction derivativeTransaction, 
			HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;

		switch (excelColumn.get("name")) {
		case "productName":
			Matcher mP = Pattern.compile("\\s+").matcher(criteria);
			String productName = mP.replaceAll("");
			derivativeTransaction.setProductName(productName);
			break;
		case "exchangeName":
			Matcher mE = Pattern.compile("\\s+").matcher(criteria);
			String exchangeName = mE.replaceAll("");
			derivativeTransaction.setExchangeName(exchangeName);
			break;
		case "exchangeRate":
			BigDecimal exchangeRate = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				exchangeRate = new BigDecimal(criteria);

				derivativeTransaction.setExchangeRate(exchangeRate);
			}
			break;
		default:
			break;
		}

		return prompt;
	}
}
