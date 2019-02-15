package com.bpt.ui.view.finance.payment;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.finance.payment.search.MakePaymentSearch;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = MakePaymentView.PAYMENT_VIEW)
public class MakePaymentView extends CustomComponent implements BaseView {
	public final static String PAYMENT_VIEW = "payMentView";

	@Autowired
	private ApplicationContext context;

	private MakePaymentSearch makePaymentSearch;

	@PostConstruct
	private void init() {
		initUI();
		initData();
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


		makePaymentSearch = context.getBean(MakePaymentSearch.class,MakePaymentView.this);
		tabSheet.addTab(makePaymentSearch, StringConstants.Make_Payment);
		

		setSizeFull();
		setCompositionRoot(mainLayout);
		
	}


	private void initData() {
		makePaymentSearch.updateData();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		initData();
	}

	@Override
	public String getPathName() {
		return StringConstants.Make_Payment;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return PAYMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}

	public void refresh() {
		initData();
	}

}
