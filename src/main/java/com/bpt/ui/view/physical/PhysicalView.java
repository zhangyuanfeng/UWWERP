package com.bpt.ui.view.physical;

import com.bpt.ui.view.BaseView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PhysicalView.PHYSICAL_VIEW)
public class PhysicalView extends CustomComponent implements BaseView {

	public final static String PHYSICAL_VIEW = "physicalView";

	public PhysicalView() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block ");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 网格布局
		/*
		GridLayout selectLayout = new GridLayout(3, 1);
		//gridlayout布局样式
		selectLayout.addStyleName("erp-gridLayout");
		selectLayout.setWidth("100%");
		selectLayout.setSpacing(true);
		selectLayout.setMargin(true);
		mainLayout.addComponent(selectLayout);
		 */
		
		//自定义布局
		CssLayout selectLayout = new CssLayout();
		selectLayout.addStyleName("erp-customCardView");
		mainLayout.addComponent(selectLayout);
		mainLayout.setComponentAlignment(selectLayout, Alignment.MIDDLE_CENTER);
		
		if(PhysicalType.values().length > 6){
			selectLayout.setSizeFull();
		}
		
		// 添加模块
		PhysicalCard card = null;
		for (PhysicalType manageType : PhysicalType.values()) {
			card = new PhysicalCard(manageType);
			selectLayout.addComponent(card);
			//selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.Physical_Book;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.LIST;
	}

	@Override
	public String getViewName() {
		return PHYSICAL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

}
