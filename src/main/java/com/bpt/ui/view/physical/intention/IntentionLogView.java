package com.bpt.ui.view.physical.intention;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.ui.view.physical.Contract.amend.AmendContractWindow;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class IntentionLogView extends CustomComponent {
	private ApplicationContext context;

	private OfferLogView contractLogView;
	
	public IntentionLogView(@Autowired ApplicationContext context) {
		this.context = context;
		
		initUI();
	}

	private void initUI() {
		setCaption("Log");
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		// Log
		contractLogView = context.getBean(OfferLogView.class);
		tabSheet.addTab(contractLogView, "Offer Log");
		
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	public void initData(Contract contract) {
		contractLogView.initData(contract);
	}
}
