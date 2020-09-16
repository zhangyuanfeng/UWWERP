package com.bpt.ui.view.physical.Contract.LandBilling;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BLPool;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.BLPoolService;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class UpdateDHLNoWindow extends Window{
	
	@Autowired
	private ApplicationContext context;
	
	private BLPoolService blPoolService;
	
	private TextField dhlNoValue;
	
	private Ladingbill importBL;
	
	private Label blNoValue;
	
	private BLPool blpool;
	
	private Item blStatus;
	
	public UpdateDHLNoWindow(@Autowired ApplicationContext context){
		super(); // Set window caption
		center();
		
		blPoolService = context.getBean(BLPoolService.class);
		
		this.context = context;
		
		setCaption(StringConstants.Browse_view);
		setModal(true);
		setWidth("600px");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15  erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		// mainLayout.setMargin(true);
		setContent(mainLayout);
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 2);
		gridLayout.addStyleName("erp-form");
		mainLayout.addComponents(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		Label blNo = new Label("BL No.");
		blNo.addStyleName("erp-form-label");
		gridLayout.addComponent(blNo,0,0);
		
		blNoValue = new Label();
		blNoValue.addStyleName("erp-control-label");
		gridLayout.addComponent(blNoValue,1,0);
		
		Label dhlNo = new Label("DHL No.");
		dhlNo.addStyleName("erp-form-label");
		gridLayout.addComponent(dhlNo,0,1);
		
		dhlNoValue = new TextField();
		dhlNoValue.addStyleName("erp-control-label");
		gridLayout.addComponent(dhlNoValue,1,1);
		
		// 提交
		Button submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		
		// 操作Layout
		HorizontalLayout actionLayout = new HorizontalLayout();
		actionLayout.addStyleName("erp-mb-15");
		
		actionLayout.addComponents(submit);
		
		submit.addClickListener(e -> {
			if(blpool==null) {
				BLPool newblpool = new BLPool();
				newblpool.setLadingbill(importBL);
				newblpool.setOperator(getCurrentUser());
				newblpool.setStatus(blStatus);
				newblpool.setDhlNo(dhlNoValue.getValue());
				newblpool.setCreateDate(new Date());
				blPoolService.save(newblpool);
			}else {
				blpool.setDhlNo(dhlNoValue.getValue());
				blpool.setStatus(blStatus);
				blPoolService.save(blpool);
			}
			
			close();
		});
		
		
		mainLayout.addComponents(gridLayout);
		mainLayout.addComponents(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);

		setModal(true);
	}
	
	public void initDate(Ladingbill bl,Item blStatus){
		this.importBL = bl;
		this.blStatus = blStatus;
		
		blNoValue.setValue(bl.getBlRef());
		
		BLPool blpool = blPoolService.findByLadingbill(importBL);
		if(blpool!=null) {
			this.blpool = blpool;

			if(blpool.getDhlNo()!=null) {
				dhlNoValue.setValue(blpool.getDhlNo());
			}
		}
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
