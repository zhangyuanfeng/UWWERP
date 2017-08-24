package com.bpt.ui.component;

import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.User;
import com.vaadin.data.Container;
import com.vaadin.server.VaadinSession;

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

	/**
	 * 重写该方法，为了在界面显示的时候根据用户的配置信息来调整Table的效果
	 */
	@Override
	public void attach() {
		// TODO Auto-generated method stub
		super.attach();
		
		init();
	}
	
	
	private void init(){
		User user = getCurrentUser();
		
	}
	
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
