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

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.server.StreamResource.StreamSource;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TablesExport implements StreamSource {
	
	private List<String> tableNames;
	
	private List<PagedFilterTable<IndexedContainer>> pagedFilterTables;
	
	public void initData(List<String> tableNames, List<PagedFilterTable<IndexedContainer>> pagedFilterTables) {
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
				
				Sheet sheet = (Sheet) workbook.createSheet(tableName);
				// 创建行首所在的第一栏,标题栏
				Row headRow = sheet.createRow(0);

				int col = 0;
				for(Object property:titlesProperty){
					Cell cell = headRow.createCell(col);
					cell.setCellValue(pagedFilterTable.getColumnHeader(property).toString());
					col++;
				}

				int r = 1;
				for (Iterator<?> i = pagedFilterTable.getItemIds().iterator(); i.hasNext();) {
					//int iid = (Integer) i.next();
					Object iid = i.next();
					com.vaadin.data.Item item = pagedFilterTable.getItem(iid);
					Row row = sheet.createRow(r);
					col = 0;
					for(Object property:titlesProperty){
						Cell cell = row.createCell(col);
						if (item.getItemProperty(property).getValue() != null){
							if(item.getItemProperty(property).getValue().getClass()==String.class){
								cell.setCellValue(item.getItemProperty(property).getValue().toString());
							}else if(item.getItemProperty(property).getValue().getClass()==Double.class || item.getItemProperty(property).getValue().getClass()==double.class){
								BigDecimal data = new BigDecimal((Double)item.getItemProperty(property).getValue());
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

	public List<PagedFilterTable<IndexedContainer>> getPagedFilterTables() {
		return pagedFilterTables;
	}

	public void setPagedFilterTables(List<PagedFilterTable<IndexedContainer>> pagedFilterTables) {
		this.pagedFilterTables = pagedFilterTables;
	}
}
