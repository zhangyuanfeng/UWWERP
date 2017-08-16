package com.bpt.ui.component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.BPTSettings;
import com.vaadin.server.StreamResource.StreamSource;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ExcelBuilder implements StreamSource {

	private String name;

	@Autowired  
	private BPTSettings bptSettings;
	
	private final Logger logger = LoggerFactory.getLogger(ExcelBuilder.class);

	public void build(String name) {
		this.name = name;
	}

	@SuppressWarnings("deprecation")
	@Override
	public InputStream getStream() {

		ByteArrayOutputStream buffer = null;

		List<HashMap<String, String>> columnList = bptSettings.getExportTitleByClassName(name);
		try {

			buffer = new ByteArrayOutputStream();

			@SuppressWarnings("resource")
			Workbook workbook = new XSSFWorkbook();
			
			Sheet sheet = (Sheet) workbook.createSheet(name);
			// 创建行首所在的第一栏(这里默认为第三行)
			Row headRow = sheet.createRow(2);

			int clumnIndex = 1;
			// 遍历出ExcelColnmn中该表的所有字段
			for (HashMap<String, String> excelColumn : columnList) {
				// 创建列首所在的第一栏(这里默认为第三列)
				clumnIndex += 1;
				// 创建列
				Cell cell = headRow.createCell(clumnIndex);
				cell.setCellType(Cell.CELL_TYPE_STRING);
				((org.apache.poi.ss.usermodel.Sheet) sheet).setColumnWidth(clumnIndex, 4000);
				CellStyle style = workbook.createCellStyle();
				// 设置背景色
				style.setFillForegroundColor((short) 5);
				style.setFillPattern(CellStyle.SOLID_FOREGROUND);
				// 添加边框,上、下、左、右
				style.setBorderBottom(CellStyle.BORDER_THIN);
				style.setBorderLeft(CellStyle.BORDER_THIN);
				style.setBorderTop(CellStyle.BORDER_THIN);
				style.setBorderRight(CellStyle.BORDER_THIN);
				// 列头文本居中
				style.setAlignment(HSSFCellStyle.ALIGN_CENTER);
				Font font = workbook.createFont();
				// 设置字体大小
				font.setFontHeightInPoints((short) 18);
				// 设置字体，是什么类型例如：宋体  
				font.setFontName("Courier New");
				font.setBoldweight(Font.BOLDWEIGHT_BOLD);
				short color = HSSFColor.RED.index;
				font.setColor(color);
				style.setFont(font);
				// 填写数据
				cell.setCellStyle(style);
				// 循环从表中读取字段添加到Excel中
				cell.setCellValue(excelColumn.get("name"));
			}
			workbook.write(buffer);
		} catch (Exception e) {
			logger.warn(e.getMessage());
		}
		return new ByteArrayInputStream(buffer.toByteArray());
	}

	
	
}
