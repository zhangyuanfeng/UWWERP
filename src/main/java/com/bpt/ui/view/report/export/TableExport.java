package com.bpt.ui.view.report.export;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.Table;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TableExport extends TablesExport {

	public TableExport() {
		super();
	}
	
	public void initData(List<String> tableNames, List<Table> tables) {
		super.initData(tableNames, tables);
	}

	public void initData(String tableName, Table table) {

		List<String> tableNames = new ArrayList<>();
		tableNames.add(tableName);

		List<Table> pagedFilterTables = new ArrayList<>();
		pagedFilterTables.add(table);

		super.initData(tableNames, pagedFilterTables);

	}
}
