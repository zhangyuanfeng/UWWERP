package com.bpt.ui.view.finance.blpool;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLPool;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.User;
import com.bpt.service.BLPoolService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Grid;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddDABLWindow extends Window  {
	@Autowired
	private BLPoolService bLPoolService;
	@Autowired
	private ApplicationContext context;
	
	private DateField DAFixedDueDateValue;
	
	private List<BLPoolResponse> bLPoolResponses;
	
	private Button submit;
	
	@PostConstruct
	private void initUI() {
		setWidth("300px");
		center();
		setModal(true);
		setCaption("Add DA BL");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);
		
		GridLayout typeLayout = new GridLayout(2,1);
		mainLayout.addComponent(typeLayout);
		
		Label DAFixedDueDate = new Label("DA Fixed Due Date");
		DAFixedDueDate.addStyleName("erp-control-label");
		DAFixedDueDate.setWidth("100px");
		DAFixedDueDateValue = new DateField();
		DAFixedDueDateValue.addStyleName("erp-control-control");
		
		typeLayout.addComponent(DAFixedDueDate, 0, 0);
		typeLayout.addComponent(DAFixedDueDateValue, 1, 0);
		
		submit = new Button(StringConstants.SUBMIT);
		
		submit.addClickListener((e) -> {
			
			Item status = ItemEnum.getInstance().BL_DA.getItem();
			
			List<BLPool> bLPools = new ArrayList<>();			
			for (BLPoolResponse bLPoolResponse : bLPoolResponses) {
				if (bLPoolResponse.isSelected()) {
					BLPool bLPool = new BLPool();
					Ladingbill ladingbill = new Ladingbill();
					ladingbill.setId(bLPoolResponse.getbLId());
					bLPool.setLadingbill(ladingbill);
					bLPool.setDpFixedDueDate(DAFixedDueDateValue.getValue());

					bLPool.setStatus(status);
					bLPool.setCreateDate(new Date());
					bLPool.setOperator(getCurrentUser());
					
					bLPool.setUpdateBy(getCurrentUser());
					bLPool.setUpdateTime(new Date());
					
					bLPools.add(bLPool);
				}
			}

			bLPoolService.save(bLPools);
			NotificationUtil.success("Insert success!");
			close();
		});
		
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.BOTTOM_CENTER);
	}
	
	public void initDate(List<BLPoolResponse> bLPoolResponses) {
		this.bLPoolResponses = bLPoolResponses;
	}
	
	// 获取当前用户
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
