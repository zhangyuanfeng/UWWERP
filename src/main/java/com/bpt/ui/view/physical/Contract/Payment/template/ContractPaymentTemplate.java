package com.bpt.ui.view.physical.Contract.Payment.template;

import com.bpt.entity.ContractPayment;
import com.vaadin.server.StreamResource.StreamSource;

public interface ContractPaymentTemplate extends StreamSource {

	public void initData(ContractPayment contractPayment, String templateName);

}
