package com.bpt.ui.view.excel.market.approval;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.excel.market.search.MarketElementTmpSearch;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.themes.Reindeer;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = MarketElementTmpApproval.MARK_ETELEMENT_TMP_APPROVAL)
public class MarketElementTmpApproval extends ExtendedBaseView {

	public final static String MARK_ETELEMENT_TMP_APPROVAL = "marketElementTmpApproval";

	@Autowired
	private ApplicationContext context;

	private MarketElementTmpSearch marketElementTmpSearch;

	public MarketElementTmpApproval() {

	}

	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	public void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		TabSheet tabSheet = new TabSheet();
		// tabSheet.addStyleName("erp-tabs2");
		tabSheet.setStyleName(Reindeer.TABSHEET_MINIMAL);
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		marketElementTmpSearch = context.getBean(MarketElementTmpSearch.class);
		tabSheet.addTab(marketElementTmpSearch, "Approval Market Element Book");

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	public void initData() {
		marketElementTmpSearch.updateData();
	}

	public void refresh() {
		initData();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if(isAccessible()){
			refresh();
		}else{
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@Override
	public String getPathName() {
		return "Approval Market Element Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return MARK_ETELEMENT_TMP_APPROVAL;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}
}
