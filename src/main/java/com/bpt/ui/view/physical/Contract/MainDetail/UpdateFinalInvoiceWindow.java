package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contractresource;
import com.bpt.service.ContractresourceService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.ui.Button;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.TextField;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class UpdateFinalInvoiceWindow extends Window {

	@Autowired
	private ContractresourceService contractresourceService;

	public UpdateFinalInvoiceWindow(List<Contractresource> resourceList) {
		setCaption("Update Final Invoice");
		center();
		setWidth("350px");

		VerticalLayout layout = new VerticalLayout();
		setContent(layout);

		TextField rmbSalesValue = new TextField();
		rmbSalesValue.setCaption("No Final Inovice");
		rmbSalesValue.setValue("No Need Final Inovice");
		rmbSalesValue.setWidth("100%");
		layout.addComponent(rmbSalesValue);

		Button sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		sumbit.setWidth("100%");
		layout.addComponent(sumbit);
		sumbit.addClickListener((e) -> {
			for(Contractresource resource:resourceList){
				String value = rmbSalesValue.getValue().trim();
				resource.setFinalInvoice(value.isEmpty() ? null : value);
				contractresourceService.save(resource);
			}
			close();
			NotificationUtil.success("Update No Final Inovice Success.");
		});
	}
}
