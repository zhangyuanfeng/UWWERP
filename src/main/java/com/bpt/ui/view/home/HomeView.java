package com.bpt.ui.view.home;


import java.util.List;
import java.util.Vector;
import org.activiti.engine.FormService;
import org.activiti.engine.IdentityService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.activiti.engine.task.TaskQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.activiti.view.ComodityCostConfirmView;
import com.bpt.activiti.view.ContractApproveView;
import com.bpt.activiti.view.LCApproveView;
import com.bpt.activiti.view.PaymentApproveView;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.LCService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.activiti.ApprovalView;
import com.bpt.ui.view.finance.LC.EditLCWindow;
import com.bpt.ui.view.finance.LC.LCFinanceRefresh;
import com.bpt.ui.view.finance.LC.LCFinanceView;
import com.bpt.ui.view.physical.Contract.MainDetail.ContractDetailMainView;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailView;
import com.bpt.util.NumberUtils;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.TabSheet.SelectedTabChangeEvent;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = HomeView.HOME_VIEW)
public class HomeView extends TabSheet implements BaseView {

	public final static String HOME_VIEW = "homeView";
	

    private ApplicationContext context;
    
    private PendingApproveView PendingApproveSheet;
    
    private MySubmitTaskView mySubmitTaskView;
    
	public HomeView(@Autowired ApplicationContext context) {
		this.context = context;
		setSizeFull();
		
		
		addStyleName("erp-tabs2");
		PendingApproveSheet = context.getBean(PendingApproveView.class);
		addTab(PendingApproveSheet);
		
		mySubmitTaskView = context.getBean(MySubmitTaskView.class);
		addTab(mySubmitTaskView);
		
		/*
		this.addSelectedTabChangeListener(new TabSheet.SelectedTabChangeListener() {
			public void selectedTabChange(SelectedTabChangeEvent event) {
				TabSheet tabsheet = event.getTabSheet();
				PendingApproveSheet.refresh();
				mySubmitTaskView.refresh();
			}
		});
		*/
		
	}
    
	public void init() {
		setSizeFull();	
		addStyleName("erp-tabs2");
		

	}
	

	@Override
	public String getPathName() {
		return "Home Page";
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
		// TODO Auto-generated method stub
		//PendingApproveSheet.refresh();
	}

	public PendingApproveView getPendingApproveSheet() {
		return PendingApproveSheet;
	}

	public void setPendingApproveSheet(PendingApproveView pendingApproveSheet) {
		PendingApproveSheet = pendingApproveSheet;
	}

}
