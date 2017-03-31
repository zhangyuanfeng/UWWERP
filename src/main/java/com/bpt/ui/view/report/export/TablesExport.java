package com.bpt.ui.view.report.export;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Iterator;
import java.util.List;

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
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();

		if (ObjectUtils.isEmpty(pagedFilterTables))
			return new ByteArrayInputStream(buffer.toByteArray());

		if (!ObjectUtils.isEmpty(tableNames) && pagedFilterTables.size() != tableNames.size())
			return new ByteArrayInputStream(buffer.toByteArray());

		try {
			@SuppressWarnings("resource")
			Workbook workbook = new XSSFWorkbook();

			int index = 0;
			for (PagedFilterTable<IndexedContainer> pagedFilterTable : pagedFilterTables) {
				if (pagedFilterTable == null)
					continue;
				
				String[] titles = pagedFilterTable.getColumnHeaders();

				if (ObjectUtils.isEmpty(titles))
					continue;
//					return new ByteArrayInputStream(buffer.toByteArray());

				String tableName = "";

				if (!ObjectUtils.isEmpty(tableNames))
					tableName = StringUtils.ObjectToString(tableNames.get(index));

				if (StringUtils.isTrimEmpty(tableName)) {
					int num = index + 1;
					tableName = "Sheet" + num;
				}
				
				Sheet sheet = (Sheet) workbook.createSheet(tableName);
				// 创建行首所在的第一栏,标题栏
				Row headRow = sheet.createRow(0);

				int col = 0;
				for (String title : titles) {
					Cell cell = headRow.createCell(col);
					cell.setCellValue(title);
					col++;
				}

				int r = 1;
				for (Iterator<?> i = pagedFilterTable.getItemIds().iterator(); i.hasNext();) {
					int iid = (Integer) i.next();

					com.vaadin.data.Item item = pagedFilterTable.getItem(iid);

					Row row = sheet.createRow(r);
					col = 0;
					for (String title : titles) {
						Cell cell = row.createCell(col);
						if (item.getItemProperty(title).getValue() != null)
							cell.setCellValue(item.getItemProperty(title).getValue().toString());
						col++;
					}

					r++;
				}
			}
			
			workbook.write(buffer);

		} catch (Exception e) {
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
