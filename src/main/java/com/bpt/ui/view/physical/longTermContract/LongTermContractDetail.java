package com.bpt.ui.view.physical.longTermContract;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.LongTermContract;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.longTermContract.detail.LongTermContractDetailView;
import com.bpt.ui.view.physical.longTermContract.detail.LongTermContractResourceView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name =LongTermContractDetail.LONGTERMCONTRACT_DETAIL)
public class LongTermContractDetail extends TabSheet implements BaseView {

	public final static String LONGTERMCONTRACT_DETAIL = "longTermContractDetail";
	private LongTermContractDetailView mainTab;
	private LongTermContractResourceView resourceTab;

	public LongTermContractDetail(@Autowired ApplicationContext context) {
		setSizeFull();
		mainTab = context.getBean(LongTermContractDetailView.class);
		resourceTab = context.getBean(LongTermContractResourceView.class);
		addTab(mainTab);
		addTab(resourceTab);
		addStyleName("erp-tabs2");
	}

	public void initData(LongTermContract longTermContract) {
		mainTab.initDate(longTermContract);
		resourceTab.initData(longTermContract);
		this.setSelectedTab(mainTab);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public void setMainSheet(LongTermContractDetailView mainTab) {
		this.mainTab = mainTab;
	}

	public LongTermContractDetailView getMainSheet() {
		return mainTab;
	}

	@Override
	public String getPathName() {
		return StringConstants.LongTermContract_Detail;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return LONGTERMCONTRACT_DETAIL;
	}

	@Override
	public String getParentViewName() {
		return LongTermContractView.LONGTERMCONTRACT_VIEW;
	}
}
