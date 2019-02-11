package com.bpt.ui.view.manage.commodity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.manage.commodity.commodity.query.QueryCommodityViewImpl;
import com.bpt.ui.view.manage.commodity.typical.query.QueryTypicalValueViewImpl;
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
@SpringView(name = CommodityManageView.COMMODITY_MANAGE_VIEW)
public class CommodityManageView extends CustomComponent implements BaseView {

	public final static String COMMODITY_MANAGE_VIEW = "commodityManageView";
	private TabSheet tabSheet;

	public CommodityManageView(@Autowired ApplicationContext context) {
		setSizeFull();
		tabSheet=new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");
		setCompositionRoot(tabSheet);

		// 商品
		QueryCommodityViewImpl queryCommodityViewImpl = context.getBean(QueryCommodityViewImpl.class);
		tabSheet.addComponent(queryCommodityViewImpl);

//		// 指标
//		QueryTypicalValueViewImpl queryTypicalValueViewImpl = context.getBean(QueryTypicalValueViewImpl.class);
//		tabSheet.addComponent(queryTypicalValueViewImpl);
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	public void refresh() {
		CommodityManageRefresh commodityManageRefresh = (CommodityManageRefresh) tabSheet.getSelectedTab();
		commodityManageRefresh.refresh();

	}

	@Override
	public String getPathName() {
		return StringConstants.COMMODITY;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.TRAIN;
	}

	@Override
	public String getViewName() {
		return COMMODITY_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}
}
