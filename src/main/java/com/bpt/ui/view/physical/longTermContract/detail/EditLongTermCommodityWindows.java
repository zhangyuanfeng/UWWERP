package com.bpt.ui.view.physical.longTermContract.detail;

import java.math.BigDecimal;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.LongTermContractCommodity;
import com.bpt.service.LongTermContractCommodityService;
import com.bpt.ui.view.physical.longTermContract.LongTermContractDetail;
import com.constant.StringConstants;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Button;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditLongTermCommodityWindows extends Window  {
	@Autowired
	private LongTermContractCommodityService longTermContractCommodityService;
	
	private TextField editText;
	private LongTermContractCommodity longTermContractCommodity;
	
	@PostConstruct
	private void init() {
		initUI();
	}
	
	private void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("500px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		// 搜索框
		editText = new TextField();
		editText.setCaption("Qty: ");
		mainLayout.addComponent(editText);
		editText.setWidth("300px");
		editText.addStyleName("erp-form-control");
		
		// 搜索按钮
		Button saveButton = new Button(StringConstants.SAVE);
		mainLayout.addComponent(saveButton);
		saveButton.addStyleName("erp-btn erp-primary");
		
		saveButton.addClickListener(e -> {
			saveButton.setEnabled(false);
			longTermContractCommodity.setQuantity(new BigDecimal(editText.getValue()));
			longTermContractCommodityService.save(longTermContractCommodity);
			commitAfter();
		});
			
		center();
		setModal(true);
		setContent(mainLayout);
	}
	
	public void commitAfter() {
		close();
		LongTermContractDetail view = (LongTermContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getMainSheet().refreshCommodity();
	}
	
	public void initData(LongTermContractCommodity longTermContractCommodity) {
		this.longTermContractCommodity = longTermContractCommodity;
		if(longTermContractCommodity.getQuantity()!=null) {
			editText.setValue(longTermContractCommodity.getQuantity().toString());
		}else {
			editText.setValue("0");
		}
	}
}
