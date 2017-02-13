package com.bpt.ui.view.physical.Contract.Payment;

import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PaymentView.PAYMENT_VIEW)
public class PaymentView extends CustomComponent implements View {
	public final static String PAYMENT_VIEW = "PaymentView";

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
	}
}
