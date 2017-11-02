package com.bpt.ui.view.excel.tsiSwap.analyze;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellValue;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.bpt.entity.TSISwap;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;

public class TsiSwapLocalExcel {

	private String templateName;
	
	public TsiSwapLocalExcel() {}
	
	public TsiSwapLocalExcel(String templateName) {
		this.templateName = templateName;
	}
	
	public List<TSISwap> readData(int colStart, int colEnd) {
		// 创建文档对象
		Workbook book = null;
		
		File directory = new File(templateName);//设定为当前文件夹 
		if (!directory.isDirectory()) {
			NotificationUtil.error("模版路径解析失败");
			throw new RuntimeException("模版路径解析失败");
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
			NotificationUtil.error("模版路径解析失败");
			throw new RuntimeException("模版路径解析失败");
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
		
		// 读取超出1M文件
		if (file.length() > 1024 * 1024) {
			TsiSwapBigExcel bigExcel = new TsiSwapBigExcel();
			try {
				bigExcel.processOneSheet(file.getPath() , "市场价格");
			} catch (Exception e) {
				e.printStackTrace();
				NotificationUtil.error("模版解析失败");
			}
			
			return getTSISwapList(bigExcel.getList(), colStart, colEnd);
		}
			
		try {
			FileInputStream fileInputStream = new FileInputStream(file);
			
			if (FileUtil.getExtensionName(file.getName()).equals("xls")) {
				// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
				book = new HSSFWorkbook(new BufferedInputStream(fileInputStream));
			} else if (FileUtil.getExtensionName(file.getName()).equals("xlsx")
					|| FileUtil.getExtensionName(file.getName()).equals("xlsm")) {
				// 针对2007格式文件
				book = new XSSFWorkbook(new BufferedInputStream(fileInputStream));
			} else {
				NotificationUtil.error("文件格式不支持");
				throw new RuntimeException("文件格式不支持");
			}
			
			fileInputStream.close();
			
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			NotificationUtil.error("模版解析失败");
		} catch (IOException e) {
			e.printStackTrace();
			NotificationUtil.error("模版解析失败");
		} catch (Exception e){
			e.printStackTrace();
		}
		
		

		return analyzeWorkbook(book, colStart, colEnd);
	}

	@SuppressWarnings("deprecation")
	public List<TSISwap> analyzeWorkbook(Workbook book, int colStart, int colEnd) {
		List<TSISwap> list = new ArrayList<TSISwap>();
		
		if (book == null)
			return list;
		
		List<Date> dateList = new ArrayList<>();
		List<BigDecimal> valueList = new ArrayList<>();

		// 遍历每个一个工作表
		for (int s = 0; s < book.getNumberOfSheets(); s++) {
			Sheet sheet = book.getSheetAt(s);

			if (sheet.getSheetName().equals("市场价格")) {
				// 可用的最后一行
				int lastRowNum = sheet.getLastRowNum();
				// 遍历每一行数据
				for (int r = 0; r <= lastRowNum; r++) {
					// 获取指定数据行
					Row row = sheet.getRow(r);
					// 允许为空
					if (null == row)
						continue;

					Cell cell = row.getCell(0);
					if (cell == null)
						continue;
					
					if (cell.getCellType() == Cell.CELL_TYPE_STRING) {
						if (StringUtils.equals(cell.getStringCellValue(), "掉期合约")) {
							FormulaEvaluator evaluator = book.getCreationHelper().createFormulaEvaluator();
							
							// 遍历当前行中的每一个（可用）的单元格
							for (int c = colStart; c <= colEnd; c++) {
								if (c >= row.getLastCellNum()) {
									dateList.add(null);
									break;
								}
									
								// 获取单元各以及所在列的信息
								cell = row.getCell(c);
								// 允许为空
								if (cell == null)
									continue;
								
								CellValue cellValue = evaluator.evaluate(cell);
								
								switch (cellValue.getCellType()) {
								case Cell.CELL_TYPE_NUMERIC: // 数值型
									dateList.add(cell.getDateCellValue());
									break;
								default:
									dateList.add(null);
									break;
								}
							}
						} else if (StringUtils.equals(cell.getStringCellValue(), "报价")) {
							// 遍历当前行中的每一个（可用）的单元格
							for (int c = colStart; c <= colEnd; c++) {
								if (c >= row.getLastCellNum()) {
									dateList.add(null);
									break;
								}
								
								// 获取单元各以及所在列的信息
								cell = row.getCell(c);
								// 允许为空
								if (cell == null)
									continue;
								
								switch (cell.getCellType()) {
								case Cell.CELL_TYPE_NUMERIC: // 数值型
									valueList.add(new BigDecimal(cell.getNumericCellValue()));
									break;
								default:
									valueList.add(null);
									break;
								}
							}
						}
					}
					
					if (!ObjectUtils.isEmpty(dateList) && !ObjectUtils.isEmpty(valueList))
						break;
				}

				break;
			}
		}
		
		if (dateList.size() != valueList.size())
			return list;
		
		for (int i = 0; i < dateList.size(); i ++) {
			if (dateList.get(i) != null && valueList.get(i) != null) {
				TSISwap tmp = new TSISwap();
				list.add(tmp);
				
				tmp.setDate(dateList.get(i));
				tmp.setValue(valueList.get(i));
			}
		}
		
		return list;
	}

	public List<TSISwap> getTSISwapList(List<List<String>> listList, int colStart, int colEnd) {
		List<TSISwap> list = new ArrayList<TSISwap>();
		
		if (ObjectUtils.isEmpty(listList))
			return list;
		
		List<Date> dateList = new ArrayList<>();
		List<BigDecimal> valueList = new ArrayList<>();
		
		SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy",Locale.ENGLISH); 
		for (List<String> rowlist : listList) {
			if (ObjectUtils.isEmpty(rowlist))
				continue;
			
			if (StringUtils.equals(rowlist.get(0), "掉期合约")) {
				for (int i = colStart; i <= colEnd; i ++) {
					if (i < rowlist.size() && !StringUtils.isTrimEmpty(rowlist.get(i))) {
						Date date = new Date();
						try {
							System.out.println("Date2:"+"01-"+rowlist.get(i));
							date = df.parse("01-"+rowlist.get(i));
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
							break;
						} 
						dateList.add(date);
					} else {
						dateList.add(null);
					}
				}
			} else if (StringUtils.equals(rowlist.get(0), "报价")) {
				for (int i = colStart; i <= colEnd; i ++) {
					if (i < rowlist.size() && !StringUtils.isTrimEmpty(rowlist.get(i))) {
						BigDecimal num = NumberUtils.toBigDecimal(rowlist.get(i)).setScale(3, BigDecimal.ROUND_HALF_UP);
						valueList.add(num);
					} else {
						dateList.add(null);
					}
				}
			}
		}
		
		if (dateList.size() != valueList.size())
			return list;
		
		for (int i = 0; i < dateList.size(); i ++) {
			if (dateList.get(i) != null && valueList.get(i) != null) {
				TSISwap tmp = new TSISwap();
				list.add(tmp);
				
				tmp.setDate(dateList.get(i));
				tmp.setValue(valueList.get(i));
			}
		}
		
		return list;
	}
}
