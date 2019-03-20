package com.bpt.ui.view.report.export;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRespond;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.Table;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ResourceTableExport implements StreamSource {

	private String tableName;
	private Table pagedFilterTable;
	private ResourceReportRespond resourceReportRespond;

	public void initData(String tableNames, Table pagedFilterTables,ResourceReportRespond resourceReportRespond) {
		this.tableName = tableNames;
		this.pagedFilterTable = pagedFilterTables;
		this.resourceReportRespond = resourceReportRespond;
	}

	@Override
	public InputStream getStream() {
		Workbook workbook = new XSSFWorkbook();

		try {
			ByteArrayOutputStream buffer = new ByteArrayOutputStream();
			Map<String, Integer> nameMap = new HashMap<String, Integer>();

			int index = 0;

			if (pagedFilterTable == null) {
				return returnNull(workbook);
			}

				List<Object> titles = new ArrayList<>();
				
				String SCTRREF = "SCTRREF";
				titles.add(SCTRREF);
				String GRADE = "GRADE";
				titles.add(GRADE);
				String VESSEL_NAME = "VESSEL_NAME";
				titles.add(VESSEL_NAME);
				String SELL_Laycan_Date = "SELL_Laycan_Date";
				titles.add(SELL_Laycan_Date);
				String ISSUE_DATE = "ISSUE_DATE";
				titles.add(ISSUE_DATE);
				String VESSELMOV = "VESSELMOV";
				titles.add(VESSELMOV);
				String DISPORT = "DISPORT";
				titles.add(DISPORT);
				String IMPORT_QTY = "IMPORT_QTY";
				titles.add(IMPORT_QTY);
				String SELLER = "SELLER";
				titles.add(SELLER);
				String BUY_PRICE_SHORT_FORM = "BUY_PRICE_SHORT_FORM";
				titles.add(BUY_PRICE_SHORT_FORM);
				String EXPORT_QTY = "EXPORT_QTY";
				titles.add(EXPORT_QTY);
				String BUYER = "BUYER";
				titles.add(BUYER);
				String SELL_PRICE_SHORT_FORM = "SELL_PRICE_SHORT_FORM";
				titles.add(SELL_PRICE_SHORT_FORM);
				String FE = "FE";
				titles.add(FE);
				String Moisture = "Moisture";
				titles.add(Moisture);
				String SI = "SI";
				titles.add(SI);
				String AL = "AL";
				titles.add(AL);
				String P = "P";
				titles.add(P);
				String S = "S";
				titles.add(S);
				String ELEMENT_STAGE = "ELEMENT_STAGE";
				titles.add(ELEMENT_STAGE);
				
				Font titlefont = workbook.createFont();
				titlefont.setBoldweight(Font.BOLDWEIGHT_BOLD);
				titlefont.setFontHeightInPoints((short) 16);
				CellStyle cellTitleStyle = workbook.createCellStyle();
				cellTitleStyle.setFont(titlefont);

				
				Font font = workbook.createFont();
				font.setBoldweight(Font.BOLDWEIGHT_BOLD);
				CellStyle cellStyle = workbook.createCellStyle();
				cellStyle.setFont(font);
				cellStyle.setBorderBottom(CellStyle.BORDER_THIN); // 下边框
				cellStyle.setBorderLeft(CellStyle.BORDER_THIN);// 左边框
				cellStyle.setBorderTop(CellStyle.BORDER_THIN);// 上边框
				cellStyle.setBorderRight(CellStyle.BORDER_THIN);// 右边框
				cellStyle.setFillPattern(CellStyle.SOLID_FOREGROUND);
				cellStyle.setFillForegroundColor(IndexedColors.ORANGE.getIndex());

				CellStyle cellColoumnStyle = workbook.createCellStyle();
				cellColoumnStyle.setBorderBottom(CellStyle.BORDER_THIN); // 下边框
				cellColoumnStyle.setBorderLeft(CellStyle.BORDER_THIN);// 左边框
				cellColoumnStyle.setBorderTop(CellStyle.BORDER_THIN);// 上边框
				cellColoumnStyle.setBorderRight(CellStyle.BORDER_THIN);// 右边框

				CellStyle numberStyle = workbook.createCellStyle();
				numberStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00###"));
				numberStyle.setBorderBottom(CellStyle.BORDER_THIN); // 下边框
				numberStyle.setBorderLeft(CellStyle.BORDER_THIN);// 左边框
				numberStyle.setBorderTop(CellStyle.BORDER_THIN);// 上边框
				numberStyle.setBorderRight(CellStyle.BORDER_THIN);// 右边框

				Sheet sheet = (Sheet) workbook.createSheet(tableName);
				sheet.autoSizeColumn(1, true);
				
				Row titleRow = sheet.createRow(0);
				Cell titlecell = titleRow.createCell(0);
				
				SimpleDateFormat df = new SimpleDateFormat("yyyy.MM.dd更新");
				String Date = df.format(new Date());
				
				String group = "";
				for (Iterator<?> i = pagedFilterTable.getItemIds().iterator(); i.hasNext();) {
					Object iid = i.next();
					com.vaadin.v7.data.Item item = pagedFilterTable.getItem(iid);
					item.getItemProperty("COMGROUP");
					if (item.getItemProperty("COMGROUP").getValue() != null) {
						group = (String) item.getItemProperty("COMGROUP").getValue();
						break;
					}
				}
				
				String duration = "";
				Date blStart = resourceReportRespond.getResourceMonthStart();
				Date blEnd = resourceReportRespond.getResourceMonthEnd();
				if(blStart!=null&&blEnd!=null){
					SimpleDateFormat dfstart = new SimpleDateFormat("yy年MM月");
					SimpleDateFormat dfend = new SimpleDateFormat("MM月");
					duration = dfstart.format(blStart) + "-" + dfend.format(blEnd);
				}
				
				titlecell.setCellValue(Date+group+"("+duration+")");
				titlecell.setCellStyle(cellTitleStyle);
				
								
				// 创建行首所在的第二栏,标题栏
				Row headRow = sheet.createRow(1);

				int col = 0;
				for (Object property : titles) {
					Cell cell = headRow.createCell(col);
					cell.setCellValue(pagedFilterTable.getColumnHeader(property).toString());
					cell.setCellStyle(cellStyle);
					sheet.autoSizeColumn(col);
					col++;
				}

				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

				int r = 2;
				for (Iterator<?> i = pagedFilterTable.getItemIds().iterator(); i.hasNext();) {
					// int iid = (Integer) i.next();
					Object iid = i.next();
					com.vaadin.v7.data.Item item = pagedFilterTable.getItem(iid);
					Row row = sheet.createRow(r);
					col = 0;
					for (Object property : titles) {
						Cell cell = row.createCell(col);
						if (item.getItemProperty(property).getValue() != null) {
							if (item.getItemProperty(property).getValue().getClass() == String.class) {
								String value = item.getItemProperty(property).getValue().toString();
								Pattern pattern = Pattern.compile("^[+-]?(\\d+[,，\\s]?)*\\d+(\\.\\d*)?$");
								cell.setCellStyle(cellColoumnStyle);
								cell.setCellValue(item.getItemProperty(property).getValue().toString());
							} else if (item.getItemProperty(property).getValue().getClass() == BigDecimal.class
									|| item.getItemProperty(property).getValue().getClass() == BigDecimal.class) {
								BigDecimal data = (BigDecimal) item.getItemProperty(property).getValue();

								cell.setCellStyle(numberStyle);
								cell.setCellValue(data.setScale(4, BigDecimal.ROUND_UP).doubleValue());
							} else if (item.getItemProperty(property).getValue().getClass() == Date.class
									|| item.getItemProperty(property).getValue().getClass() == Timestamp.class) {
								cell.setCellStyle(cellColoumnStyle);

								cell.setCellValue(sdf.format(item.getItemProperty(property).getValue()));
							} else {
								String value = item.getItemProperty(property).getValue().toString();
								Pattern pattern = Pattern.compile("^[+-]?(\\d+[,，\\s]?)*\\d+(\\.\\d*)?$");
								if (pattern.matcher(value).matches()) {
									// 过滤分隔符
									Pattern separatePattern = Pattern.compile("[,，\\s]");
									Matcher separateMatcher = separatePattern.matcher(value);

									value = separateMatcher.replaceAll("");

									BigDecimal data = new BigDecimal(value);

									cell.setCellStyle(numberStyle);
									cell.setCellValue(data.setScale(5, BigDecimal.ROUND_UP).doubleValue());
								} else {
									cell.setCellStyle(cellColoumnStyle);
									cell.setCellValue(item.getItemProperty(property).getValue().toString());
								}
							}
						}else{
							cell.setCellStyle(cellColoumnStyle);
						}
						col++;
					}
					r++;
				}

			workbook.write(buffer);

			return new ByteArrayInputStream(buffer.toByteArray());

		} catch (Exception e) {
			System.out.println("Exception"+e.getMessage());
			e.printStackTrace();
		}
		System.out.println("ExceptionNull");
		return returnNull(workbook);
	}

	private ByteArrayInputStream returnNull(Workbook workbook) {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();

		Sheet sheet = (Sheet) workbook.createSheet("Sheet1");
		Row row = sheet.createRow(0);
		Cell cell = row.createCell(0);

		cell.setCellValue("Report export failed.");

		try {
			workbook.write(buffer);
		} catch (IOException e) {
			e.printStackTrace();
		}

		return new ByteArrayInputStream(buffer.toByteArray());
	}

	public void clear() {
		this.tableName = null;
		this.pagedFilterTable = null;
		this.resourceReportRespond = null;
	}

}
