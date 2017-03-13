package com.bpt.ui.view.physical.Contract.Event;

import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
public abstract class AbstractEventView extends CustomComponent {

	// 保存后跳转
	public void submitAfter() {
		UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		ContractDetailEventView eventView = view.getContractDetailEventView();
		view.setSelectedTab(eventView);
		view.refresh();
	}
}
