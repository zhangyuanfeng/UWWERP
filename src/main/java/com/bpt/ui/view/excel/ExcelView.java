package com.bpt.ui.view.excel;

import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ExcelView.EXCEL_VIEW)
public class ExcelView extends CustomComponent implements View {
	public final static String EXCEL_VIEW = "excelView";

	public ExcelView() {
		init();
	}

	private void init() {
		setSizeFull();

		// 主布局
		Panel mainLayout = new Panel();
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 网格布局
		GridLayout selectLayout = new GridLayout(3, 1);
		selectLayout.setWidth("100%");
		selectLayout.setSpacing(true);
		selectLayout.setMargin(true);
		mainLayout.setContent(selectLayout);

		// 添加模块
		ExcelCard card = null;
		for (ExcelType manageType : ExcelType.values()) {
			card = new ExcelCard(manageType);
			selectLayout.addComponent(card);
			selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub

	}
}
