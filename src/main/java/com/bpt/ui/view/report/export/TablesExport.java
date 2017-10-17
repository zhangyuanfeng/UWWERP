package com.bpt.ui.view.report.export;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.StreamResource.StreamSource;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TablesExport implements StreamSource {
	
	private List<String> tableNames;
	
	private List<ErpPagedFilterTable<IndexedContainer>> pagedFilterTables;
	
	public void initData(List<String> tableNames, List<ErpPagedFilterTable<IndexedContainer>> pagedFilterTables) {
		this.tableNames = tableNames;
		this.pagedFilterTables = pagedFilterTables;
	}

	@Override
	public InputStream getStream() {
		Workbook workbook = new XSSFWorkbook();

		if (ObjectUtils.isEmpty(pagedFilterTables))
			return returnNull(workbook);

		if (!ObjectUtils.isEmpty(tableNames) && pagedFilterTables.size() != tableNames.size())
			return returnNull(workbook);

		try {
			ByteArrayOutputStream buffer = new ByteArrayOutputStream();
			Map<String, Integer> nameMap = new HashMap<String, Integer>();

			int index = 0;
			for (PagedFilterTable<IndexedContainer> pagedFilterTable : pagedFilterTables) {
				if (pagedFilterTable == null)
					continue;
				
				String[] titles = pagedFilterTable.getColumnHeaders();
				Collection<?> titlesProperty = pagedFilterTable.getContainerPropertyIds();
				

				if (ObjectUtils.isEmpty(titles))
					continue;
//					return new ByteArrayInputStream(buffer.toByteArray());

				String tableName = "";

				if (!ObjectUtils.isEmpty(tableNames))
					tableName = StringUtils.ObjectToString(tableNames.get(index));
				
				if (nameMap.containsKey(tableName)) {
					int count = nameMap.get(tableName);
					
					nameMap.put(tableName, count + 1);
					
					tableName = tableName + count;
				} else 
					nameMap.put(tableName, 1);

				index ++;
				if (StringUtils.isTrimEmpty(tableName)) {
					tableName = "Sheet" + index;
				}
				
				Font font = workbook.createFont();  
				font.setBoldweight(Font.BOLDWEIGHT_BOLD);  
				CellStyle cellStyle= workbook.createCellStyle(); 
				cellStyle.setFont(font);
				cellStyle.setBorderBottom(CellStyle.BORDER_THIN); //下边框
				cellStyle.setBorderLeft(CellStyle.BORDER_THIN);//左边框
				cellStyle.setBorderTop(CellStyle.BORDER_THIN);//上边框
				cellStyle.setBorderRight(CellStyle.BORDER_THIN);//右边框
				
				CellStyle cellColoumnStyle= workbook.createCellStyle(); 
				cellColoumnStyle.setBorderBottom(CellStyle.BORDER_THIN); //下边框
				cellColoumnStyle.setBorderLeft(CellStyle.BORDER_THIN);//左边框
				cellColoumnStyle.setBorderTop(CellStyle.BORDER_THIN);//上边框
				cellColoumnStyle.setBorderRight(CellStyle.BORDER_THIN);//右边框
			
			       
				Sheet sheet = (Sheet) workbook.createSheet(tableName);
				sheet.autoSizeColumn(1,true); 
				// 创建行首所在的第一栏,标题栏
				Row headRow = sheet.createRow(0);

				int col = 0;
				for(Object property:titlesProperty){
					Cell cell = headRow.createCell(col);
					cell.setCellValue(pagedFilterTable.getColumnHeader(property).toString());							
					cell.setCellStyle(cellStyle);
					col++;
				}

				int r = 1;
				for (Iterator<?> i = pagedFilterTable.getItemIds().iterator(); i.hasNext();) {
					//int iid = (Integer) i.next();
					Object iid = i.next();
					com.vaadin.v7.data.Item item = pagedFilterTable.getItem(iid);
					Row row = sheet.createRow(r);
					col = 0;
					for(Object property:titlesProperty){
						Cell cell = row.createCell(col);
						cell.setCellStyle(cellColoumnStyle);
						if (item.getItemProperty(property).getValue() != null){
							if(item.getItemProperty(property).getValue().getClass()==String.class){
								cell.setCellValue(item.getItemProperty(property).getValue().toString());
							}else if(item.getItemProperty(property).getValue().getClass()==BigDecimal.class || item.getItemProperty(property).getValue().getClass()==BigDecimal.class){
								BigDecimal data = (BigDecimal)item.getItemProperty(property).getValue();
								cell.setCellValue(data.setScale(2, BigDecimal.ROUND_UP).toString());
							}else if(item.getItemProperty(property).getValue().getClass()==Date.class || item.getItemProperty(property).getValue().getClass() == Timestamp.class ){
								SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
								cell.setCellValue(sdf.format(item.getItemProperty(property).getValue()));
							}else{
								cell.setCellValue(item.getItemProperty(property).getValue().toString());
							}
						}
						col++;
					}

					r++;
				}
			}
			
			if (index == 0)
				return returnNull(workbook);
			
			workbook.write(buffer);
			
			return new ByteArrayInputStream(buffer.toByteArray());

		} catch (Exception e) {
			e.printStackTrace();
		}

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
		this.tableNames = null;
		this.pagedFilterTables = null;
	}

	public List<String> getTableNames() {
		return tableNames;
	}

	public void setTableNames(List<String> tableNames) {
		this.tableNames = tableNames;
	}

	public List<ErpPagedFilterTable<IndexedContainer>> getPagedFilterTables() {
		return pagedFilterTables;
	}

	public void setPagedFilterTables(List<ErpPagedFilterTable<IndexedContainer>> pagedFilterTables) {
		this.pagedFilterTables = pagedFilterTables;
	}
}
