package com.bpt.ui.view.physical.Contract.Payment;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.Payment.search.PaymentPanel;
import com.constant.ItemConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PaymentView.PAYMENT_VIEW)
public class PaymentView extends CustomComponent implements BaseView, PaymentRefresh {

	public final static String PAYMENT_VIEW = "PaymentView";

	@Autowired
	private ApplicationContext context;
	private Button addContract;
	private PaymentPanel creditPaymentPanel;
	private PaymentPanel debetPaymentPanel;

	@PostConstruct
	private void init() {
		initUI();
		initData();
		initEvent();
	}

	private void initEvent() {
		addContract.addClickListener(e -> {
			AddContractPaymentWindow addContractPaymentWindow = new AddContractPaymentWindow(context, this);
			addContractPaymentWindow.initNewEvent(null);
			addContractPaymentWindow.setContract(null);
			addContractPaymentWindow.setWidth("1350px");
			UI.getCurrent().addWindow(addContractPaymentWindow);
		});
	}

	private void initData() {
		creditPaymentPanel.updateData();
		debetPaymentPanel.updateData();
	}

	private void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 按钮
		addContract = new Button("New Payment");
		addContract.setIcon(FontAwesome.PLUS);
		addContract.addStyleName("erp-btn erp-primary erp-pull-right");
		barlayout.addComponent(addContract);

		// 放置两个Panel
		VerticalLayout panelLayout = new VerticalLayout();
		panelLayout.setSpacing(true);
		mainLayout.addComponent(panelLayout);
		mainLayout.setExpandRatio(panelLayout, 1.0f);

		// 收款目录
		Item debetRole = new Item();
		debetRole.setId(ItemConstants.ITEM_PAYMENT_ROLE_DEBET);
		debetPaymentPanel = context.getBean(PaymentPanel.class, debetRole);
		panelLayout.addComponent(debetPaymentPanel);

		// 付款目录
		Item creditRole = new Item();
		creditRole.setId(ItemConstants.ITEM_PAYMENT_ROLE_CREDIT);
		creditPaymentPanel = context.getBean(PaymentPanel.class, creditRole);
		panelLayout.addComponent(creditPaymentPanel);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		initData();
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
		return PhysicalView.PHYSICAL_VIEW;
	}
}
