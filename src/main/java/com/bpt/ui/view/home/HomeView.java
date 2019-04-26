package com.bpt.ui.view.home;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = HomeView.HOME_VIEW)
public class HomeView extends TabSheet implements BaseView {

	public final static String HOME_VIEW = "homeView";
    
    private PendingApproveView PendingApproveSheet;
    
    private MySubmitTaskView mySubmitTaskView;
    
    private MyNoticeView myNoticeView;
    
    private MyRejectTaskView myRejectTaskView;
    
    private MyApprovalTaskView myApproveTaskView;
    
    private MyRemindTaskView myRemindTaskView;
    
	public HomeView(@Autowired ApplicationContext context) {
		setSizeFull();
		
		addStyleName("erp-tabs2");
		
		myNoticeView = context.getBean(MyNoticeView.class);
		addTab(myNoticeView);
		
		PendingApproveSheet = context.getBean(PendingApproveView.class);
		addTab(PendingApproveSheet);
		
		mySubmitTaskView = context.getBean(MySubmitTaskView.class);
		addTab(mySubmitTaskView);
		
		myApproveTaskView = context.getBean(MyApprovalTaskView.class);
		addTab(myApproveTaskView);
		
		myRejectTaskView = context.getBean(MyRejectTaskView.class);
		addTab(myRejectTaskView);
		
//		myRemindTaskView = context.getBean(MyRemindTaskView.class);
//		addTab(myRemindTaskView);
		
		this.addSelectedTabChangeListener(new TabSheet.SelectedTabChangeListener() {
			public void selectedTabChange(SelectedTabChangeEvent event) {
				TabSheet tabsheet = event.getTabSheet();
				String caption = tabsheet.getSelectedTab().getCaption();
				if(caption.equalsIgnoreCase(StringConstants.Pending_Task)){
					PendingApproveSheet.refresh();
				}else if(caption.equalsIgnoreCase(StringConstants.My_Submit_Task)){
					mySubmitTaskView.refresh();
				}else if(caption.equalsIgnoreCase(StringConstants.My_Reject_Task)){
					myRejectTaskView.refresh();
				}else if(caption.equalsIgnoreCase(StringConstants.My_Approval_Task)){
					myApproveTaskView.refresh();
				}else if(caption.equalsIgnoreCase(StringConstants.My_Notice_Task)){
					myNoticeView.refresh();
				}
//				else if(caption.equalsIgnoreCase(StringConstants.My_REMIND_Task)){
//					myRemindTaskView.refresh();
//				}
			}
		});		
	}
    
	public void init() {
		setSizeFull();	
		addStyleName("erp-tabs2");
	}
	

	@Override
	public String getPathName() {
		return StringConstants.Home_Page;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.HOME;
	}

	@Override
	public String getViewName() {
		return HOME_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		//myNoticeView.refresh();
		fireSelectedTabChange(false);
	}

	public PendingApproveView getPendingApproveSheet() {
		return PendingApproveSheet;
	}

	public void setPendingApproveSheet(PendingApproveView pendingApproveSheet) {
		PendingApproveSheet = pendingApproveSheet;
	}

}
