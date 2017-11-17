package com.bpt.ui.view.report.export;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.vaadin.v7.data.util.IndexedContainer;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TableExport extends TablesExport {

	public TableExport() {
		super();
	}
	
	public void initData(List<String> tableNames, List<ErpPagedFilterTable<IndexedContainer>> pagedFilterTables) {
		super.initData(tableNames, pagedFilterTables);
	}

	public void initData(String tableName, ErpPagedFilterTable<IndexedContainer> pagedFilterTable) {

		List<String> tableNames = new ArrayList<>();
		tableNames.add(tableName);

		List<ErpPagedFilterTable<IndexedContainer>> pagedFilterTables = new ArrayList<>();
		pagedFilterTables.add(pagedFilterTable);

		super.initData(tableNames, pagedFilterTables);

	}
}
