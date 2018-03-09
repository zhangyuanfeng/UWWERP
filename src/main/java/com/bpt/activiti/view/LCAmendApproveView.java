package com.bpt.activiti.view;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.service.LetterofcreditHistoryService;
import com.bpt.ui.view.physical.Contract.LC.LCCardWraper;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class LCAmendApproveView extends CustomComponent {

	@Autowired
	private LetterofcreditHistoryService letterofcreditHistoryService;
	@Autowired
	private ApplicationContext context;

	private VerticalLayout mainLayout;

	@PostConstruct
	private void initUI() {
		Panel panel = new Panel();
		setCompositionRoot(panel);

		mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
	}

	public void initBrowseData(Letterofcredit letterofcredit) {

		mainLayout.removeAllComponents();

		LetterofcreditHist current = new LetterofcreditHist();
		current.paste(letterofcredit);

		LetterofcreditHist before = letterofcreditHistoryService.findByLcAndMaxVersion(letterofcredit);

		LCCardWraper lcCardWraper = context.getBean(LCCardWraper.class);
		lcCardWraper.initData(before, current, false, true, true);
		mainLayout.addComponent(lcCardWraper);
	}

}
