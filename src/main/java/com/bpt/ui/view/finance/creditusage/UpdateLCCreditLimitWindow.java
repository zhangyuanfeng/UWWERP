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
import com.bpt.entity.LcCredit;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCMerginAdjService;
import com.bpt.service.LcCreditService;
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
public class UpdateLCCreditLimitWindow extends Window {

	@Autowired
	private LcCreditService lcCreditService;

	public UpdateLCCreditLimitWindow(LcCredit lcCredit,String update,Button button) {
		setCaption("Update LC Credit Limit");
		center();
		setWidth("350px");

		VerticalLayout layout = new VerticalLayout();
		setContent(layout);

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		
		TextField creditLimitValue = new TextField();
		creditLimitValue.setCaption("Update Bank "+lcCredit.getBank().getCompanyCode()+" "+update+" Limit (million)");
		
		BigDecimal value = new BigDecimal("0");
		
		switch(update){
			case "Total Credit":
				value = lcCredit.getTotalCredit();
				break;
			case "FTB":
				value = lcCredit.getFtbCredit();
				break;
			case "BTB":
				value = lcCredit.getBtbCredit();
				break;
			case "DA":
				value = lcCredit.getDaCredit();
				break;
			case "DP":
				value = lcCredit.getDpCredit();
				break;
			case "UnSold":
				value = lcCredit.getUsCredit();
				break;
			case "WC":
				value = lcCredit.getWcCredit();
				break;
			case "FTB 3rd":
				value = lcCredit.getFtb3rdCredit();
				break;
			case "FTB RGL":
				value = lcCredit.getFtbRGLCredit();
				break;
			default:		
		}
		
		creditLimitValue.setValue(decimalFormat.format(value.divide(new BigDecimal("1000000"), 2, BigDecimal.ROUND_HALF_UP)));
		creditLimitValue.setWidth("100%");
		layout.addComponent(creditLimitValue);

		Button sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		sumbit.setWidth("100%");
		layout.addComponent(sumbit);
		sumbit.addClickListener((e) -> {
			
			if(!NumberUtils.isNumber(creditLimitValue.getValue())){
				NotificationUtil.error("Margin Must be a number!");
				return;
			}
			
			switch(update){
			case "Total Credit":
				lcCredit.setTotalCredit(new BigDecimal(creditLimitValue.getValue()).multiply(new BigDecimal("1000000")));
				break;
			case "FTB":
				lcCredit.setFtbCredit(new BigDecimal(creditLimitValue.getValue()).multiply(new BigDecimal("1000000")));
				break;
			case "BTB":
				lcCredit.setBtbCredit(new BigDecimal(creditLimitValue.getValue()).multiply(new BigDecimal("1000000")));
				break;
			case "DA":
				lcCredit.setDaCredit(new BigDecimal(creditLimitValue.getValue()).multiply(new BigDecimal("1000000")));
				break;
			case "DP":
				lcCredit.setDpCredit(new BigDecimal(creditLimitValue.getValue()).multiply(new BigDecimal("1000000")));
				break;
			case "UnSold":
				lcCredit.setUsCredit(new BigDecimal(creditLimitValue.getValue()).multiply(new BigDecimal("1000000")));
				break;
			case "WC":
				lcCredit.setWcCredit(new BigDecimal(creditLimitValue.getValue()).multiply(new BigDecimal("1000000")));
				break;
			case "FTB 3rd":
				lcCredit.setFtb3rdCredit(new BigDecimal(creditLimitValue.getValue()).multiply(new BigDecimal("1000000")));
				break;
			case "FTB RGL":
				lcCredit.setFtbRGLCredit(new BigDecimal(creditLimitValue.getValue()).multiply(new BigDecimal("1000000")));
				break;
			default:		
		}
			
			lcCreditService.save(lcCredit);
			
			button.setCaption(decimalFormat.format(new BigDecimal(creditLimitValue.getValue())));
			
			close();
			NotificationUtil.success("Update LC Credit Limit Success.");
		});
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
