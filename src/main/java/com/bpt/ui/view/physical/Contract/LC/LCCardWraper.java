package com.bpt.ui.view.physical.Contract.LC;

import org.springframework.context.ApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.LetterofcreditHist;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LCCardWraper extends CustomComponent {

	private LCCard lCCard;
	private LetterofcreditHist before;
	private LetterofcreditHist after;
	private boolean isVisible;
	private boolean isVisibleStatus;
	private VerticalLayout mainLayout ;
	
	@Autowired
	private ApplicationContext context;
	
	
	public LCCardWraper(){
		mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		setCompositionRoot(mainLayout);
	}

	public void initData(LetterofcreditHist before, LetterofcreditHist after, boolean isVisible,boolean isVisibleStatus) {
		this.before = before;
		this.after = after;
		this.isVisible = isVisible;
		this.isVisibleStatus = isVisibleStatus;
	}

	@Override
	public void attach() {
		super.attach();

		if (lCCard == null) {
			lCCard = context.getBean(LCCard.class);
			lCCard.initData(before, after, isVisible,isVisibleStatus);
			mainLayout.addComponent(lCCard);
		}
	}

}
