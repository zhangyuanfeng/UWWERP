package com.bpt.ui.view.physical.intention;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.log.ContractLogView;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.TabSheet.SelectedTabChangeEvent;

@SuppressWarnings("serial")
@UIScope
@SpringView(name =IntentionDetail.INTENTION_DETAIL)
public class IntentionDetail extends TabSheet  implements BaseView{
	
	public final static String INTENTION_DETAIL = "intentionDetail";
	private IntentionDetailView mainTab;
	
	private IntentionLogView logView;
	
	public IntentionDetail(@Autowired ApplicationContext context){
		setSizeFull();
		mainTab=context.getBean(IntentionDetailView.class);
	    addTab(mainTab);
		logView = context.getBean(IntentionLogView.class);
		addTab(logView);
		
		addStyleName("erp-tabs2");
	}
	
   public void initData(Contract contract){
	   mainTab.initDate(contract);
	   this.setSelectedTab(mainTab);
	   
		this.addSelectedTabChangeListener(new TabSheet.SelectedTabChangeListener() {
			public void selectedTabChange(SelectedTabChangeEvent event) {
				TabSheet tabsheet = event.getTabSheet();
				String caption = tabsheet.getSelectedTab().getCaption();
				if (caption.equals("Log")) {
					logView.initData(contract);
				}
			}
		});
   }
	
	
	@Override
	public void enter(ViewChangeEvent event) {
		
	}
	
	public void setMainSheet(IntentionDetailView mainTab) {
		this.mainTab = mainTab;
	}
	public IntentionDetailView getMainSheet() {
		return mainTab;
	}

	@Override
	public String getPathName() {
		return StringConstants.Offer_Detail;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return INTENTION_DETAIL;
	}

	@Override
	public String getParentViewName() {
		return IntentionView.INTENTION_VIEW;
	}


}
