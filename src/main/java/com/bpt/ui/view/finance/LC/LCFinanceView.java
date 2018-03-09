package com.bpt.ui.view.finance.LC;

import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.finance.LC.search.LCSearch;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = LCFinanceView.FINANCE_LC_VIEW)
public class LCFinanceView extends CustomComponent implements BaseView {

	public final static String FINANCE_LC_VIEW = "finance_LCView";

	@Autowired
	private ApplicationContext context;

	private LCSearch importLcSearch;
	private LCSearch exportLcSearch;

	@PostConstruct
	private void init() {
		initUI();
		initData();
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

		importLcSearch = context.getBean(LCSearch.class, LCFinanceView.this, "Import");
		tabSheet.addTab(importLcSearch, StringConstants.IMPORT_LC_Pending_Update);

		exportLcSearch = context.getBean(LCSearch.class, LCFinanceView.this, "Export");
		tabSheet.addTab(exportLcSearch, StringConstants.EXPORT_LC_Pending_Update);

		setSizeFull();
		setCompositionRoot(mainLayout);

	}

	private void initData() {
		importLcSearch.refresh();
		exportLcSearch.refresh();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		initData();
	}

	@Override
	public String getPathName() {
		return StringConstants.LC_Pending_Update;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return FINANCE_LC_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}

}
