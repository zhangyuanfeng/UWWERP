package com.bpt.interfaces;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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
import com.bpt.util.FileUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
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
	
	public void readData() {
		Item directory = ItemEnum.getInstance().STOCK_FOLDER.getItem();
		String path = directory.getDescription();
		
		File dir = new File(path);
		if (!dir.isDirectory()) {
			throw new ERPException("模版路径解析失败");
		}
		
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String date = format.format(new Date());
				
		Map<String, DerivativeAccount> dirMap = new HashMap<>();
		
		// 获取路径下所有的 文件夹
		dir.listFiles(new FileFilter() {
			public boolean accept(File file) {
				if (file.isDirectory()) {
					File dirNext = new File(path + "/" + file.getName() + "/" + date);
					if  (!dirNext.exists() || !dirNext.isDirectory())
						return false;
					
					DerivativeAccount account = derivativeAccountService.findByName(file.getName());
					if (account == null)
						return false;
					
					dirMap.put(file.getName() + "/" + date, account);
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(dirMap))
			throw new ERPException(path + " 所有二级目录(/账号/当前日期<格式：yyyyMMdd>)中没有找到有效Excel文件.");
		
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
				String tmp = analyzeFile(path + "/" + entry.getKey(), entry.getValue(), 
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
				if (file.getName().endsWith(".xls") 
//						|| file.getName().endsWith(".xlsx") 
//						|| file.getName().endsWith(".xlsm")
						|| file.getName().indexOf(StringConstants.Stock_File_Name) != -1) {
					return true;
				}
				return false;
			}
		});
		
		if (ObjectUtils.isEmpty(fileArr)) {
			throw new ERPException(path + " 中没有找到有效Excel文件.");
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
		
		// 转化成csv文件
		file.renameTo(new File(fileName.substring(0, fileName.indexOf("xls")) + "csv"));
		
		String prefix = path + "/" + file.getName() + " ";
		
		String msg = analyzeCSV(file, account, balanceTitle, balanceProperty, balanceDetailTitle, balanceDetailProperty);
/*		
		// 创建文档对象
		Workbook book = null;
		try {
			FileInputStream fileInputStream = new FileInputStream(file);
			
			if (FileUtil.getExtensionName(file.getName()).equals("xls")) {
				// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
				book = new HSSFWorkbook(new BufferedInputStream(fileInputStream));
			} else if (FileUtil.getExtensionName(file.getName()).equals("xlsx")
					|| FileUtil.getExtensionName(file.getName()).equals("xlsm")) {
				// 针对2007格式文件
				book = new XSSFWorkbook(new BufferedInputStream(fileInputStream));
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		if (book == null)
			throw new ERPException(prefix + "Excel文件解析错误");
		
		// 获取文档的第一个工作表
		Sheet sheet = book.getSheetAt(0);
		
		String msg = analyzeWorkbook(sheet, account, balanceTitle, balanceProperty, balanceDetailTitle, balanceDetailProperty);
		
		// 关闭文档资源
		book.close();
*/		
		return prefix + msg;
	}
	
	private String analyzeCSV(File csv, DerivativeAccount account, 
			HashMap<String, String> balanceTitle, HashMap<String, HashMap<String, String>> balanceProperty, 
			HashMap<String, String> balanceDetailTitle, HashMap<String, HashMap<String, String>> balanceDetailProperty) {
		
		return "";
	}
	
	private String analyzeWorkbook(Sheet sheet, DerivativeAccount account, 
			HashMap<String, String> balanceTitle, HashMap<String, HashMap<String, String>> balanceProperty, 
			HashMap<String, String> balanceDetailTitle, HashMap<String, HashMap<String, String>> balanceDetailProperty) {
		int rowB = -1;
		int rowBD = -1;
		// 所有的列信息,以列编号——列信息的形式保存
		Map<Integer, HashMap<String, String>> columnMapB = null;
		Map<Integer, HashMap<String, String>> columnMapBD = null;
		// 获取列头所在的行
		for (int rowNum = 0; rowNum <= sheet.getLastRowNum(); rowNum ++) {
			// 获取指定数据行
			Row row = sheet.getRow(rowNum);
			// 允许为空
			if (null == row)
				continue;
			
			if (columnMapB == null) {
				columnMapB = buildColumnMap(row, balanceTitle, balanceProperty);
				if (columnMapB != null) {
					rowB = rowNum;
					continue ;
				}
			}
			
			if (columnMapBD == null) {
				columnMapBD = buildColumnMap(row, balanceDetailTitle, balanceDetailProperty);
				if (columnMapBD != null) {
					rowBD = rowNum;
					continue ;
				}
			}
			
			if (rowB != -1 && rowBD != -1)
				break;
		}
		
		Item currency = null;
		
		// 可用的最后一行
		int lastRowNum = sheet.getLastRowNum();
		
		DerivativeStockBalance stockBalance = null;
		int rowEnd = rowBD > rowB ? rowBD : lastRowNum;
		// 遍历每一行数据
		for (int i = rowB + 1; i <= rowEnd; i++) {
			// 获取指定数据行
			Row row = sheet.getRow(i);
			// 允许为空
			if (null == row)
				continue;
			
			DerivativeStockBalance tmp = buildDerivativeStockBalance(account, currency, columnMapB, row);
			if (tmp != null) {
				stockBalance = tmp;
			}
		}
		
		if (stockBalance != null) {
			stockBalanceService.save(stockBalance);
		}
		
		StringBuffer msg = new StringBuffer();
		if (currency == null)
			msg.append("币种 is empty. ");
		
		rowEnd = rowB > rowBD ? rowB : lastRowNum;
		// 遍历每一行数据
		for (int i = rowBD + 1; i <= rowEnd; i++) {
			// 获取指定数据行
			Row row = sheet.getRow(i);
			// 允许为空
			if (null == row)
				continue;

			DerivativeStockBalanceDetail tmp = buildDerivativeStockBalanceDetail(account, columnMapBD, row);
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
						msg.append("Row " + i + ":证券代码 is empty. ");
						continue;
					}
					
					Company exchange = companyService.findByNameCn(tmp.getExchangeName());
					
					if (exchange == null) {
						msg.append("Row " + i + ":交易市场 [" + tmp.getExchangeName() + "] does not exist. ");
						continue;
					}
					
					DerivativeProduct product = new DerivativeProduct();
					
					product.setProductTypeId(ItemEnum.getInstance().DERIVATIVE_TYPE_STOCK.getId());
					
					product.setProductCode(tmp.getProductCode());
					product.setProductName(tmp.getProductName());
					
					product.setCurrencyId(currency.getId());
					product.setExchangeId(exchange.getId());
					product.setLotVolume(1);
					
					product = derivativeProductService.save(product);
					
					tmp.setProduct(product);
					
					stockBalanceDetailService.save(tmp);
				}
			}
		}
		
		return msg.toString();
	}
	
	private Map<Integer, HashMap<String, String>> buildColumnMap(Row row, HashMap<String, String> title, HashMap<String, HashMap<String, String>> property) {
		if (row == null) {
			return null;
		}
		
		// 存放列信息的Map
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		
		int firstColumnNum = row.getFirstCellNum();
		int lastColumnNum = row.getLastCellNum();
		
		Cell cell = null;
		String name = null;
		HashMap<String, String> tmp = null;
		HashSet<String> has = new HashSet<String>();
		
		// 遍历列
		for (int i = firstColumnNum; i < lastColumnNum; i++) {
			// 获取每一个列头
			cell = row.getCell(i);
			name = cell.getStringCellValue().toLowerCase();
			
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

	private DerivativeStockBalance buildDerivativeStockBalance(DerivativeAccount account, Item currency, 
			Map<Integer, HashMap<String, String>> columnMap, Row row) {
		DerivativeStockBalance stockBalance = new DerivativeStockBalance();
		stockBalance.setTradeDate(new Date());
		stockBalance.setAccount(account);
		
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		map.putAll(columnMap);
		
		// 可用的第一个单元格的序号
		int firstDataNum = row.getFirstCellNum();
		// 可用的最后一个单元格的序号
		int lastDataNum = row.getLastCellNum();
		// 遍历当前行中的每一个（可用）的单元格
		for (int j = firstDataNum; j < lastDataNum; j++) {
			// 非解析列
			if (!columnMap.containsKey(j))
				continue;
			
			// 获取单元各以及所在列的信息
			Cell cell = row.getCell(j);
			HashMap<String, String> excelColumn = columnMap.get(j);
			map.remove(j);
			
			String msg = "";
			
			// 根据数据类型分别处理
			switch (excelColumn.get("type")) {
			case "NumberColumn":
				msg = setNumberColumn(stockBalance, excelColumn, cell);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "ForeignColumn":
				msg = setForeignColumn(currency, excelColumn, cell);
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
	
	@SuppressWarnings("deprecation")
	private String setNumberColumn(DerivativeStockBalance stockBalance, HashMap<String, String> excelColumn, Cell dataCell) {
		String prompt = "";
		String criteria = "";

		if (dataCell == null) {
			if (excelColumn.get("isNeed").equals("Y"))
				prompt = excelColumn.get("name") + " can not be empty.";

			return prompt;
		}
		
		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC: // 数字
			criteria = dataCell.getNumericCellValue() + "";
			break;
		case Cell.CELL_TYPE_STRING: // 字符串
			criteria = StringUtils.formatSpaces(dataCell.getStringCellValue());
			break;
		default:
			dataCell.setCellType(Cell.CELL_TYPE_STRING);
			criteria = StringUtils.formatSpaces(dataCell.toString());
			break;
		}
		
		switch (excelColumn.get("name")) {
		case "totalAmount":
			BigDecimal totalAmount = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				totalAmount = new BigDecimal(criteria);

				stockBalance.setTotalAmount(totalAmount);
			}

			if (excelColumn.get("isNeed").equals("Y") && totalAmount == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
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
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	@SuppressWarnings("deprecation")
	private String setForeignColumn(Item currency, HashMap<String, String> excelColumn, Cell dataCell) {
		String prompt = "";
		String criteria = "";

		if (dataCell == null) {
			if (excelColumn.get("isNeed").equals("Y"))
				prompt = excelColumn.get("name") + " can not be empty.";

			return prompt;
		}
		
		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC: // 数字
			criteria = dataCell.getNumericCellValue() + "";
			break;
		case Cell.CELL_TYPE_STRING: // 字符串
			criteria = StringUtils.formatSpaces(dataCell.getStringCellValue());
			break;
		default:
			dataCell.setCellType(Cell.CELL_TYPE_STRING);
			criteria = StringUtils.formatSpaces(dataCell.toString());
			break;
		}
		
		switch (excelColumn.get("name")) {
		case "currency":
			currency = getItem(criteria);
			if (currency == null) {
				ItemGroup tradeTypeGroup = itemGroupService.findByName(ItemGroupConst.Currency_Type);
				currency = itemService.findByItemGroupAndName(tradeTypeGroup,criteria);
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	private DerivativeStockBalanceDetail buildDerivativeStockBalanceDetail(DerivativeAccount account, Map<Integer, HashMap<String, String>> columnMap, Row row) {
		DerivativeStockBalanceDetail stockBalanceDetail = new DerivativeStockBalanceDetail();
		stockBalanceDetail.setTradeDate(new Date());
		stockBalanceDetail.setAccount(account);
		
		Map<Integer, HashMap<String, String>> map = new HashMap<Integer, HashMap<String, String>>();
		map.putAll(columnMap);
		
		// 可用的第一个单元格的序号
		int firstDataNum = row.getFirstCellNum();
		// 可用的最后一个单元格的序号
		int lastDataNum = row.getLastCellNum();
		// 遍历当前行中的每一个（可用）的单元格
		for (int j = firstDataNum; j < lastDataNum; j++) {
			// 非解析列
			if (!columnMap.containsKey(j))
				continue;
			
			// 获取单元各以及所在列的信息
			Cell cell = row.getCell(j);
			HashMap<String, String> excelColumn = columnMap.get(j);
			map.remove(j);
			
			String msg = "";
			
			// 根据数据类型分别处理
			switch (excelColumn.get("type")) {
			case "NumberColumn":
				msg = setNumberColumn(stockBalanceDetail, excelColumn, cell);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "ForeignColumn":
				msg = setForeignColumn(stockBalanceDetail, excelColumn, cell);
				if (!StringUtils.isTrimEmpty(msg))
					return null;
				break;
			case "BasicColumn":
				msg = setBasicColumn(stockBalanceDetail, excelColumn, cell);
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
	
	@SuppressWarnings("deprecation")
	private String setNumberColumn(DerivativeStockBalanceDetail stockBalanceDetail, HashMap<String, String> excelColumn, Cell dataCell) {
		String prompt = "";
		String criteria = "";

		if (dataCell == null) {
			if (excelColumn.get("isNeed").equals("Y"))
				prompt = excelColumn.get("name") + " can not be empty.";

			return prompt;
		}
		
		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC: // 数字
			criteria = dataCell.getNumericCellValue() + "";
			break;
		case Cell.CELL_TYPE_STRING: // 字符串
			criteria = StringUtils.formatSpaces(dataCell.getStringCellValue());
			break;
		default:
			dataCell.setCellType(Cell.CELL_TYPE_STRING);
			criteria = StringUtils.formatSpaces(dataCell.toString());
			break;
		}
		
		switch (excelColumn.get("name")) {
		case "lot":
			Integer lot = null;

			if (criteria.matches("^[-+]?\\d+$")) {
				lot = new Integer(criteria);

				stockBalanceDetail.setLot(lot);
			}

			if (excelColumn.get("isNeed").equals("Y") && lot == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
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
			}
			break;
		case "costPrice":
			BigDecimal costPrice = null;

			if (criteria.matches("^[-+]?\\d+(.\\d*)?$")) {
				marketPrice = new BigDecimal(criteria);

				stockBalanceDetail.setCostPrice(costPrice);
			}

			if (excelColumn.get("isNeed").equals("Y") && costPrice == null) {
				prompt = excelColumn.get("name") + " can not be empty.";
			}
			break;
		default:
			break;
		}
		
		return prompt;
	}
	
	@SuppressWarnings("deprecation")
	private String setForeignColumn(DerivativeStockBalanceDetail stockBalanceDetail, HashMap<String, String> excelColumn, Cell dataCell) {
		String prompt = "";
		String criteria = "";

		if (dataCell == null) {
			if (excelColumn.get("isNeed").equals("Y"))
				prompt = excelColumn.get("name") + " can not be empty.";

			return prompt;
		}
		
		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC: // 数字
			criteria = dataCell.getNumericCellValue() + "";
			break;
		case Cell.CELL_TYPE_STRING: // 字符串
			criteria = StringUtils.formatSpaces(dataCell.getStringCellValue());
			break;
		default:
			dataCell.setCellType(Cell.CELL_TYPE_STRING);
			criteria = StringUtils.formatSpaces(dataCell.toString());
			break;
		}
		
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
	
	@SuppressWarnings("deprecation")
	private String setBasicColumn(DerivativeStockBalanceDetail stockBalanceDetail, HashMap<String, String> excelColumn, Cell dataCell) {
		String prompt = "";

		String criteria = "";

		if (dataCell == null) {
			if (excelColumn.get("isNeed").equals("Y"))
				prompt = excelColumn.get("name") + " can not be empty.";

			return prompt;
		}

		switch (dataCell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC: // 数字
			criteria = dataCell.getNumericCellValue() + "";
			break;
		case Cell.CELL_TYPE_STRING: // 字符串
			criteria = StringUtils.formatSpaces(dataCell.getStringCellValue());
			break;
		default:
			dataCell.setCellType(Cell.CELL_TYPE_STRING);
			criteria = StringUtils.formatSpaces(dataCell.toString());
			break;
		}

		switch (excelColumn.get("name")) {
		case "productName":
			Matcher mP = Pattern.compile("\\s+").matcher(criteria);
			String productName = mP.replaceAll(" ");
			stockBalanceDetail.setProductName(productName);
			break;
		case "exchangeName":
			Matcher mE = Pattern.compile("\\s+").matcher(criteria);
			String exchangeName = mE.replaceAll(" ");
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
