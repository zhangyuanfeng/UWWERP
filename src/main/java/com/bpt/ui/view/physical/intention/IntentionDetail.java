package com.bpt.ui.view.physical.intention;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailView;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name =IntentionDetail.INTENTION_DETAIL)
public class IntentionDetail extends TabSheet  implements View{
	
	public final static String INTENTION_DETAIL = "intentionDetail";
	private IntentionDetailView mainTab;
	
	public IntentionDetail(@Autowired ApplicationContext context){
		setSizeFull();
		setCaption("Intention Book");
		mainTab=context.getBean(IntentionDetailView.class);
	    addTab(mainTab);
		
	}
	
   public void initData(Contract contract){
	   mainTab.initDate(contract);
   }
	
	
	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
	}
	
	public void setMainSheet(IntentionDetailView mainTab) {
		this.mainTab = mainTab;
	}
	public IntentionDetailView getMainSheet() {
		return mainTab;
	}


}
