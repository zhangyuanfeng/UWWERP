package com.bpt.ui.view.finance.receivepayment;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractPayment;
import com.constant.StringConstants;
import com.vaadin.data.ValueProvider;
import com.vaadin.ui.Button;
import com.vaadin.ui.Grid;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SameAmountConfirmWindow extends Window {

	private Grid<ContractPayment> saveAmountPaymentGrid;
	private ReceivePayMentWindow receivePayMentWindow;
	private List<ContractPayment> payments;

	public SameAmountConfirmWindow(ReceivePayMentWindow receivePayMentWindow, List<ContractPayment> payments) {
		this.receivePayMentWindow = receivePayMentWindow;
		this.payments = payments;
	}

	@PostConstruct
	private void init() {
		setCaption("Same Amount Receive Payment Confirm");
		center();
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		setContent(mainLayout);
		mainLayout.setWidth("500px");

		SimpleDateFormat dateFormater = new SimpleDateFormat("yyyy-MM-dd");

		saveAmountPaymentGrid = new Grid<>();
		saveAmountPaymentGrid.setWidth("100%");
		mainLayout.addComponent(saveAmountPaymentGrid);
		saveAmountPaymentGrid.addColumn(new ValueProvider<ContractPayment, String>() {
			@Override
			public String apply(ContractPayment source) {
				if (source.getCounterparty() == null)
					return null;
				return source.getCounterparty().getCompanyCode();
			}
		}).setCaption(StringConstants.COUNTER_PARTY);
		saveAmountPaymentGrid.addColumn(new ValueProvider<ContractPayment, String>() {
			@Override
			public String apply(ContractPayment source) {
				if (source.getBankAccount() == null)
					return null;
				return source.getBankAccount().getBank().getCompanyCode();
			}
		}).setCaption(StringConstants.Bank);
		saveAmountPaymentGrid.addColumn(new ValueProvider<ContractPayment, String>() {
			@Override
			public String apply(ContractPayment source) {
				if (source.getPaymentDate() == null)
					return null;
				return dateFormater.format(source.getPaymentDate());
			}
		}).setCaption(StringConstants.Payment_Date);

		// 设置数据
		saveAmountPaymentGrid.setItems(payments);

		Button submitBtn = new Button("Confirm");
		submitBtn.addStyleName("erp-btn erp-primary");
		submitBtn.setWidth("100%");
		submitBtn.addClickListener((e) -> {
			receivePayMentWindow.receivePaymentSubmit();
			close();
		});
		mainLayout.addComponent(submitBtn);
	}

}
