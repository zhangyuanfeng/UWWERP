package com.bpt.ui.view.physical.Contract.MainDetail.template;

import com.bpt.entity.Contract;
import com.vaadin.server.StreamResource.StreamSource;

public interface ContractTemplate extends StreamSource {

	public void initData(Contract contract, String templateName);

}
