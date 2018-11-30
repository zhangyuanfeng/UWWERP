package com.bpt.ui.view.physical.Contract.Cost;

import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.Cost.search.CostSearch;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = CostView.CONTRACTCOST_VIEW)
public class CostView extends ExtendedBaseView implements CostRefresh {
	public final static String CONTRACTCOST_VIEW = "ContractCostView";

	@Autowired
	private ApplicationContext context;

	private CostSearch exportCostSearch;
	private CostSearch importCostSearch;
	
	private Button export;
	
	private TableExport tableExport ;

	@PostConstruct
	private void init() {
		initUI();
		//initDate();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		// 进口费用
		Item importCost = new Item();
		importCost.setId(ItemConstants.ITEM_ROLE_BUYER);
		importCostSearch = context.getBean(CostSearch.class, importCost,CostView.this);
		tabSheet.addTab(importCostSearch, StringConstants.Import_Cost_List);

		// 出口费用
		Item exportCost = new Item();
		exportCost.setId(ItemConstants.ITEM_ROLE_SELLER);
		exportCostSearch = context.getBean(CostSearch.class, exportCost,CostView.this);
		tabSheet.addTab(exportCostSearch, StringConstants.Export_Cost_List);
		
		setSizeFull();
		setCompositionRoot(mainLayout);
		
//		HorizontalLayout ActionLayout = new HorizontalLayout();
//		ActionLayout.addStyleName("erp-mb-15");
//		ActionLayout.setWidth("100%");
//
//		Button export = new Button(StringConstants.Export);
//		ActionLayout.addComponent(export);
//		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
//		export.addStyleName("erp-btn erp-primary erp-mr-5");
//		
//		mainLayout.addComponent(ActionLayout);
			
	}

	public void initDate() {
		importCostSearch.updateData();
		exportCostSearch.updateData();
		
//		ErpPagedFilterTable<IndexedContainer> table = importCostSearch.getTable();
//
//		tableExport = context.getBean(TableExport.class);
//		tableExport.initData("Cost Report", table);
//
//		CustFileDownloader xlsxDownloader = new CustFileDownloader(new StreamResource(tableExport, "Cost_Report.xlsx"));
//		xlsxDownloader.extend(export);
//
//		table.addValueChangeListener(e -> {
//			tableExport.clear();
//			tableExport.initData("Cost Report", table);
//
//			CustFileDownloader downloader = new CustFileDownloader(new StreamResource(tableExport, "Cost_Report.xlsx"));
//			downloader.extend(export);
//		});
		
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if(isAccessible()){
			initDate();
		}else{
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@Override
	public void refresh(Contract contract) {
		initDate();
	}

	@Override
	public String getPathName() {
		return StringConstants.Cost_Book;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return CONTRACTCOST_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
