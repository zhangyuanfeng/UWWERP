package com.bpt.ui.view.report.elementvalue;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.service.ElementValueService;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;

@Component
@Scope("prototype")
public class ElementValueWindow extends Window {

	private BeanItemContainer<ElementValue> container;

	@Autowired
	private ElementValueService elementValueService;

	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	private void initData() {
		container.removeAllItems();
		container.addAll(elementValueService.findElementValueListBySQL());
	}

	private void initUI() {
		setCaption("Element Value");
		center();
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("500px");
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		Table table = new Table();
		table.setPageLength(8);
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		mainLayout.addComponent(table);

		container = new BeanItemContainer<>(ElementValue.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("tMonth", "Month");
		table.setColumnHeader("tValue", "TSI 62");
		table.setColumnHeader("lValue", "LP_D");
		table.setColumnHeader("cValue", "C5");
		table.setColumnHeader("nValue", "NB_AU");

		table.setVisibleColumns("tMonth", "tValue", "lValue", "cValue", "nValue");

		Button closeBtn = new Button("Colse");
		closeBtn.setWidth("100%");
		closeBtn.setStyleName("erp-btn erp-primary");
		mainLayout.addComponent(closeBtn);
		mainLayout.setComponentAlignment(closeBtn, Alignment.MIDDLE_CENTER);
		closeBtn.addClickListener((e) -> {
			close();
		});
	}
}
