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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.BPTSettings;
import com.bpt.entity.Company;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeStockBalance;
import com.bpt.entity.DerivativeStockBalanceDetail;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.CompanyService;
import com.bpt.service.DerivativeAccountService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.DerivativeStockBalanceDetailService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.util.ERPException;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.analysis.CSVAnalysis;
import com.constant.ItemEnum;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;

@Component
public class StockInterface {
	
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
	private DerivativeStockBalanceService stockBalanceService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private DerivativeStockBalanceDetailService stockBalanceDetailService;
	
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
		HashMap<String, String> balanceTitle = bptSettings.getExcelTitleConfigByClassName("DerivativeStockBalance");
		HashMap<String, HashMap<String, String>> balanceProperty = bptSettings.getExcelColumnPropertyByClassName("DerivativeStockBalance");
		
		HashMap<String, String> balanceDetailTitle = bptSettings.getExcelTitleConfigByClassName("DerivativeStockBalanceDetail");
		HashMap<String, HashMap<String, String>> balanceDetailProperty = bptSettings.getExcelColumnPropertyByClassName("DerivativeStockBalanceDetail");
		
		StringBuffer msg = new StringBuffer();
		
		Iterator<Entry<String, DerivativeAccount>> iterator = dirMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, DerivativeAccount> entry = iterator.next();
			
			try {
				String tmp = analyzeFile(path + "\\" + entry.getKey(), entry.getValue(), 
						balanceTitle, balanceProperty, balanceDetailTitle, balanceDetailProperty);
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
		HashMap<String, String> balanceTitle = bptSettings.getExcelTitleConfigByClassName("DerivativeStockBalance");
		HashMap<String, HashMap<String, String>> balanceProperty = bptSettings.getExcelColumnPropertyByClassName("DerivativeStockBalance");
		
		HashMap<String, String> balanceDetailTitle = bptSettings.getExcelTitleConfigByClassName("DerivativeStockBalanceDetail");
		HashMap<String, HashMap<String, String>> balanceDetailProperty = bptSettings.getExcelColumnPropertyByClassName("DerivativeStockBalanceDetail");
		
		StringBuffer msg = new StringBuffer();
		
		Iterator<Entry<String, DerivativeAccount>> iterator = dirMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, DerivativeAccount> entry = iterator.next();
			
			try {
				String tmp = analyzeFile(path + "\\" + entry.getKey(), entry.getValue(), 
						balanceTitle, balanceProperty, balanceDetailTitle, balanceDetailProperty);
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
			HashMap<String, String> balanceTitle, HashMap<String, HashMap<String, String>> balanceProperty, 
			HashMap<String, String> balanceDetailTitle, HashMap<String, HashMap<String, String>> balanceDetailProperty) throws Exception {
		File directory = new File(path);
		// 获取路径下所有的Excel文件
		File[] fileArr = directory.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if ((file.getName().endsWith(".xls")
						||file.getName().endsWith(".csv")
						) && file.getName().indexOf(StringConstants.Stock_File_Name) != -1) {
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(fileArr)) {
			throw new ERPException(path + " 中没有找到扩展名为xls的Excel文件.");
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

		String msg = "";
		
		try {
			msg = analyzeCSV(csv, account, balanceTitle, balanceProperty, balanceDetailTitle, balanceDetailProperty);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		if (StringUtils.isTrimEmpty(msg))
			return "";

		return prefix + msg;
	}
	
	private String analyzeCSV(File csv, DerivativeAccount account, 
			HashMap<String, String> balanceTitle, HashMap<String, HashMap<String, String>> balanceProperty, 
			HashMap<String, String> balanceDetailTitle, HashMap<String, HashMap<String, String>> balanceDetailProperty) 
					throws Exception  {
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
		
		return analyzeList(list, account, balanceTitle, balanceProperty, balanceDetailTitle, balanceDetailProperty);
	}
	
	private String analyzeList(List<String[]> list, DerivativeAccount account, 
			HashMap<String, String> balanceTitle, HashMap<String, HashMap<String, String>> balanceProperty, 
			HashMap<String, String> balanceDetailTitle, HashMap<String, HashMap<String, String>> balanceDetailProperty) {
		int rowB = -1;
		int rowBD = -1;
		// 所有的列信息,以列编号——列信息的形式保存
		Map<Integer, HashMap<String, String>> columnMapB = null;
		Map<Integer, HashMap<String, String>> columnMapBD = null;
		
		for (int rowNum = 0; rowNum < list.size(); rowNum ++) {
			// 获取指定数据行
			String[] arr = list.get(rowNum);
			// 允许为空
			if (ObjectUtils.isEmpty(arr))
				continue;
			
			if (columnMapB == null) {
				columnMapB = buildColumnMap(arr, balanceTitle, balanceProperty);
				if (columnMapB != null && columnMapB.size() > 1) {
					rowB = rowNum;
					continue ;
				}
			}
			
			if (columnMapBD == null) {
				columnMapBD = buildColumnMap(arr, balanceDetailTitle, balanceDetailProperty);
				if (columnMapBD != null && columnMapBD.size() > 1) {
					rowBD = rowNum;
					continue ;
				}
			}
			
			if (rowB != -1 && rowBD != -1)
				break;
		}
		
		if (rowB == -1 && rowBD == -1)
			return "解析数据空.";

		// 可用的最后一行
		int lastRowNum = list.size();
		
		DerivativeStockBalance stockBalance = null;
		int rowEnd = rowBD > rowB ? rowBD : lastRowNum;
		// 遍历每一行数据
		for (int i = rowB + 1; i < rowEnd; i++) {
			// 获取指定数据行
			String[] arr = list.get(i);
			// 允许为空
			if (ObjectUtils.isEmpty(arr))
				continue;
			
			DerivativeStockBalance tmp = buildDerivativeStockBalance(account, columnMapB, arr);
			if (tmp != null) {
				stockBalance = tmp;
			}
		}
		
		Item currency = null;
		
		if (stockBalance != null) {
			currency = stockBalance.getCurrency();
			
			stockBalanceService.save(stockBalance);
		}
		
		StringBuffer msg = new StringBuffer();
		if (currency == null)
			msg.append("币种 is empty. ");
		
		rowEnd = rowB > rowBD ? rowB : lastRowNum;
		// 遍历每一行数据
		for (int i = rowBD + 1; i < rowEnd; i++) {
			// 获取指定数据行
			String[] arr = list.get(i);
			// 允许为空
			if (ObjectUtils.isEmpty(arr))
				continue;

			DerivativeStockBalanceDetail tmp = buildDerivativeStockBalanceDetail(account, columnMapBD, arr);
			if (tmp != null) {
				if (tmp.getProduct() != null)
					stockBalanceDetailService.save(tmp);
				else {
					if (currency == null) {
						continue;
					}
					if (StringUtils.isTrimEmpty(tmp.getProductCode())) {
						msg.append("Row " + i + ":证券代码 is empty. ");
						continue;
					}
					if (StringUtils.isTrimEmpty(tmp.getProductName())) {
						msg.append("Row " + i + ":证券名称 is empty. ");
						continue;
					}
					String exchangeName = tmp.getExchangeName();
					if(StringUtils.isTrimEmpty(tmp.getExchangeName())){
						if (tmp.getProductCode().length()<6){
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
					
					stockBalanceDetailService.save(tmp);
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

			tmp = entry.getValue();
			
			if (tmp.get("isNeed").equals("Y") && !has.contains(entry.getKey())) {
				return null;
			}
		}
		
		return map;
	}
	
	private DerivativeStockBalance buildDerivativeStockBalance(DerivativeAccount account, 
			Map<Integer, HashMap<String, String>> columnMap, String[] arr) {
		DerivativeStockBalance stockBalance = new DerivativeStockBalance();
		stockBalance.setTradeDate(new Date());
		stockBalance.setAccount(account);
		
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		map.putAll(columnMap);
		
		// 遍历当前行中的每一个（可用）的单元格
		for (int j = 0; j < arr.length; j++) {
			// 非解析列
			if (!columnMap.containsKey(j))
				continue;
			
			String data = arr[j];
			HashMap<String, String> excelColumn = columnMap.get(j);
			map.remove(j);
			
			String msg = "";
			
			// 根据数据类型分别处理
			switch (excelColumn.get("type")) {
			case "NumberColumn":
				msg = setNumberColumn(stockBalance, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "ForeignColumn":
				msg = setForeignColumn(stockBalance, excelColumn, data);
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
			
		return stockBalance;
	}
	
	private String setNumberColumn(DerivativeStockBalance stockBalance, HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;

		switch (excelColumn.get("name")) {
		case "totalAmount":
			BigDecimal totalAmount = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				totalAmount = new BigDecimal(criteria);

				stockBalance.setTotalAmount(totalAmount);
			}

			if (excelColumn.get("isNeed").equals("Y") && totalAmount == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "cashAmount":
			BigDecimal cashAmount = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				cashAmount = new BigDecimal(criteria);

				stockBalance.setCashAmount(cashAmount);
			}

			if (excelColumn.get("isNeed").equals("Y") && cashAmount == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "stockAmount":
			BigDecimal stockAmount = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				stockAmount = new BigDecimal(criteria);

				stockBalance.setStockAmount(stockAmount);
			}

			if (excelColumn.get("isNeed").equals("Y") && stockAmount == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "unrealProfitAmount":
			BigDecimal unrealProfitAmount = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				unrealProfitAmount = new BigDecimal(criteria);

				stockBalance.setUnrealProfitAmount(unrealProfitAmount);
			}

			if (excelColumn.get("isNeed").equals("Y") && unrealProfitAmount == null) {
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
	
	private String setForeignColumn(DerivativeStockBalance stockBalance, HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;

		switch (excelColumn.get("name")) {
		case "currency":
			Item currency = getItem(criteria);
			if (currency == null) {
				ItemGroup tradeTypeGroup = itemGroupService.findByName(ItemGroupConst.Currency_Type);
				currency = itemService.findByItemGroupAndName(tradeTypeGroup,criteria);
			}
			
			stockBalance.setCurrency(currency);
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	private DerivativeStockBalanceDetail buildDerivativeStockBalanceDetail(DerivativeAccount account, 
			Map<Integer, HashMap<String, String>> columnMap, String[] arr) {
		DerivativeStockBalanceDetail stockBalanceDetail = new DerivativeStockBalanceDetail();
		stockBalanceDetail.setTradeDate(new Date());
		stockBalanceDetail.setAccount(account);
		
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
				msg = setNumberColumn(stockBalanceDetail, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "ForeignColumn":
				msg = setForeignColumn(stockBalanceDetail, excelColumn, data);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "BasicColumn":
				msg = setBasicColumn(stockBalanceDetail, excelColumn, data);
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
			
		return stockBalanceDetail;
	}
	
	private String setNumberColumn(DerivativeStockBalanceDetail stockBalanceDetail, 
			HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		
		switch (excelColumn.get("name")) {
		case "lot":
			Integer lot = null;

			if (criteria.matches("^[-+]?\\d+$")) {
				lot = new Integer(criteria);

				stockBalanceDetail.setLot(lot);
			}

			if (excelColumn.get("isNeed").equals("Y") && lot == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "profitAmount":
			BigDecimal profitAmount = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				profitAmount = new BigDecimal(criteria);

				stockBalanceDetail.setProfitAmount(profitAmount);
			}

			if (excelColumn.get("isNeed").equals("Y") && profitAmount == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "profitPercent":
			BigDecimal profitPercent = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				profitPercent = new BigDecimal(criteria);

				stockBalanceDetail.setProfitPercent(profitPercent);
			}

			if (excelColumn.get("isNeed").equals("Y") && profitPercent == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "marketAmount":
			BigDecimal marketAmount = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				marketAmount = new BigDecimal(criteria);

				stockBalanceDetail.setMarketAmount(marketAmount);
			}

			if (excelColumn.get("isNeed").equals("Y") && marketAmount == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "marketPrice":
			BigDecimal marketPrice = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				marketPrice = new BigDecimal(criteria);

				stockBalanceDetail.setMarketPrice(marketPrice);
			}

			if (excelColumn.get("isNeed").equals("Y") && marketPrice == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
				if (!StringUtils.isTrimEmpty(criteria) && !criteria.matches("^[-+]?\\d+(.\\d*)?$"))
					prompt = excelColumn.get("name") + "[" + criteria + "] format is not supported.";
			}
			break;
		case "costPrice":
			BigDecimal costPrice = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				costPrice = new BigDecimal(criteria);

				stockBalanceDetail.setCostPrice(costPrice);
			}

			if (excelColumn.get("isNeed").equals("Y") && costPrice == null) {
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
	
	private String setForeignColumn(DerivativeStockBalanceDetail stockBalanceDetail, 
			HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;
		
		switch (excelColumn.get("name")) {
		case "productCode":
			DerivativeProduct product = derivativeProductService.findByCode(criteria);
			if (product == null) {
				stockBalanceDetail.setProductCode(criteria);
			}
			stockBalanceDetail.setProduct(product);
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	private String setBasicColumn(DerivativeStockBalanceDetail stockBalanceDetail, 
			HashMap<String, String> excelColumn, String data) {
		String prompt = "";
		String criteria = data;

		switch (excelColumn.get("name")) {
		case "productName":
			Matcher mP = Pattern.compile("\\s+").matcher(criteria);
			String productName = mP.replaceAll("");
			stockBalanceDetail.setProductName(productName);
			break;
		case "exchangeName":
			Matcher mE = Pattern.compile("\\s+").matcher(criteria);
			String exchangeName = mE.replaceAll("");
			stockBalanceDetail.setExchangeName(exchangeName);
			break;
		default:
			break;
		}

		return prompt;
	}
	
	private Item getItem(String criteria) {
		Map<String, Item> map = new HashMap<>();
		
		map.put("美元", ItemEnum.getInstance().CURRENCY_TYPE_USD.getItem());
		map.put("人民币", ItemEnum.getInstance().CURRENCY_TYPE_CNY.getItem());
		
		return map.get(criteria);
	}
}
