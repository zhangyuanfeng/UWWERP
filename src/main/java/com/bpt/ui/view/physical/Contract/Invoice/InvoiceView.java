package com.bpt.ui.view.physical.Contract.Invoice;

import java.util.Date;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.Invoice.search.InvoiceSearch;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.TabSheet.SelectedTabChangeEvent;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = InvoiceView.INVOICE_VIEW)
public class InvoiceView extends ExtendedBaseView implements InvoiceRefresh {

	public final static String INVOICE_VIEW = "InvoiceView";

	@Autowired
	private ApplicationContext context;

	private InvoiceSearch importInvoiceSearch;
	private InvoiceSearch exportInvoiceSearch;

	private void initData() {
		importInvoiceSearch.updateData();
//		exportInvoiceSearch.updateData();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if(isAccessible()){
			refresh();
		}else{
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		Item buyRole = new Item();
		buyRole.setId(ItemConstants.ITEM_ROLE_BUYER);
		importInvoiceSearch = context.getBean(InvoiceSearch.class, buyRole,InvoiceView.this);
		tabSheet.addTab(importInvoiceSearch, StringConstants.IMPORT_INVOICE_LIST);
		
		Item selleRole = new Item();
		selleRole.setId(ItemConstants.ITEM_ROLE_SELLER);
		exportInvoiceSearch = context.getBean(InvoiceSearch.class, selleRole,InvoiceView.this);
		tabSheet.addTab(exportInvoiceSearch, StringConstants.EXPORT_INVOICE_LIST);
		
		tabSheet.addSelectedTabChangeListener(new TabSheet.SelectedTabChangeListener() {
			public void selectedTabChange(SelectedTabChangeEvent event) {
				TabSheet tabsheet = event.getTabSheet();
				String caption = tabsheet.getSelectedTab().getCaption();
				if (caption.equals(StringConstants.IMPORT_INVOICE_LIST)) {
					importInvoiceSearch.updateData();
				}
				if (caption.equals(StringConstants.EXPORT_INVOICE_LIST)) {
					exportInvoiceSearch.updateData();
				}
			}
		});
	}

	@Override
	public void refresh() {
		System.out.println("Start Import Invoice Date"+new Date());
		initData();
		System.out.println("Completed Import Invoice Date"+new Date());
	}

	@Override
	public String getPathName() {
		return "Invoice Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return INVOICE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
