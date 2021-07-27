package com.bpt.ui.view.finance.creditusage;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contractresource;
import com.bpt.entity.LCMerginAdj;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCMerginAdjService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.TextField;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class UpdateLCMarginWindow extends Window {

	@Autowired
	private LCMerginAdjService lcMerginAdjService;

	public UpdateLCMarginWindow(LCMerginAdj lcMerginAdj,Button button) {
		setCaption("Update LC Mergin");
		center();
		setWidth("350px");

		VerticalLayout layout = new VerticalLayout();
		setContent(layout);

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		
		TextField rmbSalesValue = new TextField();
		if(lcMerginAdj.getLc()!=null) {
			rmbSalesValue.setCaption("Update LC "+lcMerginAdj.getLc().getLcReference()+" Margin");
		}else if(lcMerginAdj.getWcBank()!=null) {
			rmbSalesValue.setCaption("Update Bank "+lcMerginAdj.getWcBank().getCompanyCode()+" WC Margin");
		}
		
		rmbSalesValue.setValue(decimalFormat.format(lcMerginAdj.getMargin()));
		rmbSalesValue.setWidth("100%");
		layout.addComponent(rmbSalesValue);

		Button sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		sumbit.setWidth("100%");
		layout.addComponent(sumbit);
		sumbit.addClickListener((e) -> {
			
			if(!NumberUtils.isNumber(rmbSalesValue.getValue())){
				NotificationUtil.error("Margin Must be a number!");
				return;
			}
			
			lcMerginAdj.setMargin(new BigDecimal(rmbSalesValue.getValue()));
			
			lcMerginAdj.setUpdateBy(getCurrentUser());
			lcMerginAdj.setUpdateTime(new Date());
			
			lcMerginAdjService.save(lcMerginAdj);
			
			button.setCaption(decimalFormat.format(lcMerginAdj.getMargin()));
			
			close();
			NotificationUtil.success("Update LC Margin Success.");
		});
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
