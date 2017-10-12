package com.bpt.ui.view.physical.Contract.LC;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.LetterofcreditHist;
import com.constant.StringConstants;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseAmendLCWindow extends Window {

	private ApplicationContext context;
	private AmendLcInfoCard amendLcInfoCard;

	public BrowseAmendLCWindow(@Autowired ApplicationContext context) {
		super();

		this.context = context;
		initUI();
	}

	private void initUI() {
		center();
		setModal(true);
		setCaption(StringConstants.Browse);
		setHeight("600px");
		setWidth("1200px");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		setContent(mainLayout);

		amendLcInfoCard = context.getBean(AmendLcInfoCard.class);
		mainLayout.addComponent(amendLcInfoCard);
	}

	public void initData(LetterofcreditHist letterofcreditHist) {
		amendLcInfoCard.initData(letterofcreditHist);
	}

	
}
