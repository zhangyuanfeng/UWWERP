package com.bpt.ui.view.report;

import com.bpt.entity.User;
import com.bpt.ui.view.BaseView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ReportView.REPORT_VIEW)
public class ReportView extends CustomComponent implements BaseView{
	public final static String REPORT_VIEW = "reportView";

	public ReportView() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block v-scrollable");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		
		//自定义布局
		CssLayout selectLayout = new CssLayout();
		selectLayout.addStyleName("erp-customCardView");
		mainLayout.addComponent(selectLayout);
		mainLayout.setComponentAlignment(selectLayout, Alignment.MIDDLE_CENTER);
		
		User user = getCurrentUser();
		// 添加模块
		ReportCard card = null;
		for (ReportType manageType : ReportType.values()) {
			if(manageType.getModule().equalsIgnoreCase("Resource")||
				manageType.getModule().equalsIgnoreCase("All Resource")||	
				manageType.getModule().equalsIgnoreCase("Index")||
				manageType.getModule().equalsIgnoreCase("Month Index")||		
				(user.getRoleId()==null || user.getRoleId().intValue() > 0 ))
			card = new ReportCard(manageType);
			selectLayout.addComponent(card);
			//selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.Report;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.LIST;
	}

	@Override
	public String getViewName() {
		return REPORT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}
}

