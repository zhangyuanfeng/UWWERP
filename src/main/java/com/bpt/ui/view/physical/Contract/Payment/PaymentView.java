package com.bpt.ui.view.physical.Contract.Payment;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.Item;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.Payment.search.PaymentSearch;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.TabSheet.SelectedTabChangeEvent;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PaymentView.PAYMENT_VIEW)
public class PaymentView extends ExtendedBaseView implements PaymentRefresh {

	public final static String PAYMENT_VIEW = "PaymentView";

	@Autowired
	private ApplicationContext context;

	private PaymentSearch creditPaymentPanel;
	private PaymentSearch debetPaymentPanel;
	private TabSheet tabSheet;
	

	public TabSheet getTabSheet() {
		return tabSheet;
	}

	@PostConstruct
	private void init() {
		initUI();
	}

	public void initData() {
//		creditPaymentPanel.updateData();
		debetPaymentPanel.updateData();
	}
	public void updateReceived() {
		debetPaymentPanel.updateData();
	}	
	public void updatePayment() {
		creditPaymentPanel.updateData();
	}
	
	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		// 收款目录
		Item debetRole = new Item();
		debetRole.setId(ItemConstants.ITEM_PAYMENT_ROLE_DEBET);
		debetPaymentPanel = context.getBean(PaymentSearch.class, debetRole, PaymentView.this);
		tabSheet.addTab(debetPaymentPanel, StringConstants.RECEIVING_LIST);

		// 付款目录
		Item creditRole = new Item();
		creditRole.setId(ItemConstants.ITEM_PAYMENT_ROLE_CREDIT);
		creditPaymentPanel = context.getBean(PaymentSearch.class, creditRole, PaymentView.this);
		tabSheet.addTab(creditPaymentPanel, StringConstants.PAYMENT_LIST);
		
		tabSheet.addSelectedTabChangeListener(new TabSheet.SelectedTabChangeListener() {
			public void selectedTabChange(SelectedTabChangeEvent event) {
				TabSheet tabsheet = event.getTabSheet();
				String caption = tabsheet.getSelectedTab().getCaption();
				if(caption==null) {
					creditPaymentPanel.updateData();
				}if (caption.equals(StringConstants.RECEIVING_LIST)) {
					System.out.println("Caption:"+caption);
					debetPaymentPanel.updateData();
				}else if (caption.equals(StringConstants.PAYMENT_LIST)) {
					System.out.println("Caption:"+caption);
					creditPaymentPanel.updateData();
				}
			}
		});

		setSizeFull();
		setCompositionRoot(mainLayout);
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
	public void refresh() {
		initData();
	}

	@Override
	public String getPathName() {
		return "Payment Book";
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
}
