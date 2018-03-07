package com.bpt.ui.view.report.Position;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.Cost.search.CostSearch;
import com.bpt.ui.view.report.ReportView;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PositionView.POSITION_VIEW)
public class PositionView extends ExtendedBaseView {
	public final static String POSITION_VIEW = "PositionView";

	@Autowired
	private ApplicationContext context;

	private PositionSearch floatingSearch;
	private PositionSearch fixedSearch;

	@PostConstruct
	private void init() {
		initUI();
		initDate();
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

		// 浮动价
//		Item floatingPosition = new Item();
//		floatingPosition.setId(ItemConstants.ITEM_ROLE_BUYER);
		floatingSearch = context.getBean(PositionSearch.class, StringConstants.POSITION_QP_REPORT,PositionView.this);
		tabSheet.addTab(floatingSearch, "Floating Price");

		// 固定价
//		Item fixedPosition = new Item();
//		fixedPosition.setId(ItemConstants.ITEM_ROLE_SELLER);
		fixedSearch = context.getBean(PositionSearch.class, StringConstants.POSITION_FIXED_REPORT,PositionView.this);
		tabSheet.addTab(fixedSearch, "Fixed Price");
		
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	public void initDate() {
//		floatingSearch.updateData();
//		fixedSearch.updateData();
	}

	public void enter(ViewChangeEvent event) {
//		if(isAccessible()){
			initDate();
//		}else{
//			setCompositionRoot(new Label("You have no access to this view."));
//		}
	}

	public void refresh(Contract contract) {
		initDate();
	}

	public String getPathName() {
		return POSITION_VIEW;
	}

	public FontAwesome getPathIcon() {
		return null;
	}

	public String getViewName() {
		return POSITION_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
