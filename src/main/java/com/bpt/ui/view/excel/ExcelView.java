package com.bpt.ui.view.excel;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserMenuAccessService;
import com.bpt.ui.view.BaseView;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@Scope("prototype")
@SpringView(name = ExcelView.EXCEL_VIEW)
public class ExcelView extends CustomComponent implements BaseView {
	public final static String EXCEL_VIEW = "excelView";

	@Autowired
	private CompanyTeamService companyTeamService;
	
	@Autowired
	private UserMenuAccessService umaSvc;
	
	@Autowired
	private UserMemeberService  userMemberService;
	
	public ExcelView(@Autowired ApplicationContext context) {
		companyTeamService = context.getBean(CompanyTeamService.class);
		userMemberService = context.getBean(UserMemeberService.class);
		umaSvc = context.getBean(UserMenuAccessService.class);
		init();
	}

	private void init() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
		//自定义布局
		CssLayout selectLayout = new CssLayout();
		selectLayout.addStyleName("erp-customCardView");
		mainLayout.addComponent(selectLayout);
		mainLayout.setComponentAlignment(selectLayout, Alignment.MIDDLE_CENTER);
						
		if(ExcelType.values().length > 6){
			selectLayout.setSizeFull();
		}
		// 网格布局
		//GridLayout selectLayout = new GridLayout(3, 1);
		//selectLayout.addStyleName("erp-gridLayout");
		//selectLayout.setWidth("100%");
		//selectLayout.setSpacing(false);
		//selectLayout.setMargin(true);
		//mainLayout.addComponent(selectLayout);

		// 添加模块
		ExcelCard card = null;
		for (ExcelType manageType : ExcelType.values()) {
			//如果没有数据导入和审批的权限就不显示这两个页面
			if(manageType.getModule().equals("市场数据导入")||manageType.getModule().equals("市场数据审批")){
				if(!dataAudit()){
					continue;
				}
			}
			
			if (!umaSvc.isAllowed(getCurrentUser(), manageType.getViewName(), 2)) {
				continue;
			}
			
			card = new ExcelCard(manageType);
			selectLayout.addComponent(card);
			//selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}

	}
	
	private boolean dataAudit(){
		User user = getCurrentUser() ;
		CompanyTeam shipteam = companyTeamService.findByTeamName("PSU综合部航运数据审批");
		UserMemeber editMember = userMemberService.findByUserAndTeam(user, shipteam);
		if(editMember!=null){
			return true;
		}
		CompanyTeam datateam = companyTeamService.findByTeamName("PSU综合部市场数据审批");
		editMember = userMemberService.findByUserAndTeam(user, datateam);
		if(editMember!=null){
			return true;
		}
		return false;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	

	@Override
	public void enter(ViewChangeEvent event) {
	}

	@Override
	public String getPathName() {
		return "Excel Import";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return EXCEL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}
}
