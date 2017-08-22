package com.bpt.ui.component;

import org.tepi.filtertable.paged.PagedFilterTable;

import com.vaadin.data.Container;

@SuppressWarnings({ "serial", "rawtypes" })
public class ErpPagedFilterTable<IndexedContainer> extends PagedFilterTable {

	public void setContainerDataSource(Container newDataSource) {
		super.setContainerDataSource(newDataSource);
		getContainerDataSource().addItemSetChangeListener((e) -> {
			// resetFilters();
			setCurrentPage(1);
		});
	}

	@Override
	public int getPageLength() {
		if (getContainerDataSource() == null)
			return super.getPageLength();
		return getContainerDataSource().getPageLength();
	}

}
