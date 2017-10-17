package com.bpt.ui.view.excel;

import com.bpt.ui.view.BaseView;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ExcelView.EXCEL_VIEW)
public class ExcelView extends CustomComponent implements BaseView {
	public final static String EXCEL_VIEW = "excelView";

	public ExcelView() {
		init();
	}

	private void init() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
		//自定义布局
		CssLayout selectLayout = new CssLayout();
		selectLayout.addStyleName("erp-customCardView");
		mainLayout.addComponent(selectLayout);
		mainLayout.setComponentAlignment(selectLayout, Alignment.MIDDLE_CENTER);
						
		if(ExcelType.values().length > 6){
			selectLayout.setSizeFull();
		}
		// 网格布局
		//GridLayout selectLayout = new GridLayout(3, 1);
		//selectLayout.addStyleName("erp-gridLayout");
		//selectLayout.setWidth("100%");
		//selectLayout.setSpacing(false);
		//selectLayout.setMargin(true);
		//mainLayout.addComponent(selectLayout);

		// 添加模块
		ExcelCard card = null;
		for (ExcelType manageType : ExcelType.values()) {
			card = new ExcelCard(manageType);
			selectLayout.addComponent(card);
			//selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	@Override
	public String getPathName() {
		return "Excel Import";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return EXCEL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}
}
