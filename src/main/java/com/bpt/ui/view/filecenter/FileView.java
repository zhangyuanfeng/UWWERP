package com.bpt.ui.view.filecenter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.service.ItemService;
import com.bpt.ui.view.BaseView;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = FileView.FILE_VIEW)
public class FileView extends CustomComponent implements BaseView {

	public final static String FILE_VIEW = "FileView";
	private TabSheet tabSheet;
	
	private FileSheet itemSheet;

	private ItemService itemService;
	
	public FileView(@Autowired ApplicationContext context) {
		
		itemService = context.getBean(ItemService.class);
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");
	
		setCompositionRoot(tabSheet);
		
		itemSheet = context.getBean(FileSheet.class);
		tabSheet.addTab(itemSheet);
	}
	

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public void setItemId(int itemId) {
		itemSheet.initItem(itemId);
		itemSheet.setCaption(itemService.findById(itemId).getName());
	}
	
	public void setCaption(String caption) {
		itemSheet.setCaption(caption);
	}

	@Override
	public String getPathName() {
		return StringConstants.FILE_TEMPLATE_LIST;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return FILE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FileCenterView.FileCenter;
	}
}
