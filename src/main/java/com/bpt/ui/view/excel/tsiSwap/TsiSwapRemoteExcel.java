package com.bpt.ui.view.excel.tsiSwap;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellValue;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.TSISwap;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.server.StreamResource.StreamSource;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TsiSwapRemoteExcel implements StreamSource {
	private String templateName;
	
	public TsiSwapRemoteExcel(String templateName) {
		this.templateName = templateName;
	}
	
	@Override
	public InputStream getStream() {
		ByteArrayOutputStream source = new ByteArrayOutputStream();
		
		try {
			// 从FTP服务器读取模板文件
			FtpHelper ftpHelper = new FtpHelper("/ERP/Template/");
			ftpHelper.retrieveFile(templateName, source);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return new ByteArrayInputStream(source.toByteArray());
	}
	
	@SuppressWarnings("deprecation")
	public List<TSISwap> readData(ByteArrayInputStream source, int colStart, int colEnd) {
		List<TSISwap> list = new ArrayList<TSISwap>();

		// 创建文档对象
		Workbook book = null;

		try {
			if (source == null) {
				NotificationUtil.error("模版解析失败");
				throw new RuntimeException("模版解析失败");
			}

			if (FileUtil.getExtensionName(templateName).equals("xls")) {
				// 针对2003格式文件，需要先创建POI文件系统，然后在读取文档
				POIFSFileSystem poifsFileSystem = new POIFSFileSystem(source);
				book = new HSSFWorkbook(poifsFileSystem);
			} else if (FileUtil.getExtensionName(templateName).equals("xlsx")
					|| FileUtil.getExtensionName("").equals("xlsm")) {
				// 针对2007格式文件
				book = new XSSFWorkbook(new BufferedInputStream(source));
			} else {
				NotificationUtil.error("文件格式不支持");
				throw new RuntimeException("文件格式不支持");
			}

		} catch (IOException e) {
			e.printStackTrace();
			NotificationUtil.error("模版解析失败");
		}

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
							for (int c = colStart; c < colEnd; c++) {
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
							for (int c = colStart; c < colEnd; c++) {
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
}
