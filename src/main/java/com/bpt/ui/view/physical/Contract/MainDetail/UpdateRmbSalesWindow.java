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
public class UpdateRmbSalesWindow extends Window {

	@Autowired
	private ContractresourceService contractresourceService;

	public UpdateRmbSalesWindow(Contractresource resource) {
		setCaption("Update RMB Salse");
		center();
		setWidth("350px");

		VerticalLayout layout = new VerticalLayout();
		setContent(layout);

		TextField rmbSalesValue = new TextField();
		rmbSalesValue.setCaption(StringConstants.RMB_SALES);
		rmbSalesValue.setWidth("100%");
		layout.addComponent(rmbSalesValue);
		if (resource.getRmbSales() != null)
			rmbSalesValue.setValue(resource.getRmbSales());

		Button sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		sumbit.setWidth("100%");
		layout.addComponent(sumbit);
		sumbit.addClickListener((e) -> {
			String value = rmbSalesValue.getValue().trim();
			resource.setRmbSales(value.isEmpty() ? null : value);
			contractresourceService.save(resource);

			// 对于进口资源，需要同步处理关联的出口资源，如果出口资源没有该值，则同步过去
			if (resource.getContract().getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())
					&& resource.getRmbSales() != null) {
				List<Contractresource> contractresources = contractresourceService.findByCounterpartyResource(resource);
				for (Contractresource contractresource : contractresources) {
					if (contractresource.getRmbSales() == null) {
						contractresource.setRmbSales(resource.getRmbSales());
						contractresourceService.save(contractresource);
					}
				}
			}
			close();
			NotificationUtil.success("Update RMB Sales success.");
		});
	}
}
