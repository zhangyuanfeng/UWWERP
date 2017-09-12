package com.bpt.ui.view.physical.Contract.confirmpayment;


import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.confirmpayment.search.ConfirmPaymentSearch;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ConfirmPaymentView.CONFIRMPAYMENT_VIEW)
public class ConfirmPaymentView extends ExtendedBaseView {

	public final static String CONFIRMPAYMENT_VIEW = "confirmPaymentView";


	@Autowired
	private ApplicationContext context;

	private ConfirmPaymentSearch confirmPaymentSearch;

	public ConfirmPaymentView() {

	}

	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	public void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		TabSheet tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		confirmPaymentSearch = context.getBean(ConfirmPaymentSearch.class,ConfirmPaymentView.this);
		tabSheet.addTab(confirmPaymentSearch, StringConstants.Fund_Received);
		
		setSizeFull();
		setCompositionRoot(mainLayout);

	}

	public void initData() {
		confirmPaymentSearch.updateData();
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
		return "Fund Received Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return CONFIRMPAYMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

}
