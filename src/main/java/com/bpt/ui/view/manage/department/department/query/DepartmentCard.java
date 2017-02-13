package com.bpt.ui.view.manage.department.department.query;

import com.bpt.entity.CompanyDepartment;
import com.bpt.ui.view.manage.department.department.edit.EditDepartmentView;
import com.bpt.ui.view.manage.department.department.edit.EditDepartmentViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class DepartmentCard extends CustomComponent{
	
	private Integer departmentId;
	
	public DepartmentCard(CompanyDepartment department){
		this.departmentId = department.getId();
        Panel panel=new Panel();
        panel.setHeight("150px");
        panel.setWidth("95%");
        panel.addStyleName("default-card");
        
		VerticalLayout mainlay=new VerticalLayout();
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name=new Label(department.getName());
		name.addStyleName(ValoTheme.LABEL_HUGE);
		
		Label desc=new Label(department.getCompany() == null ? "" : department.getCompany().getCompanyName());
		desc.addStyleName(ValoTheme.LABEL_LARGE);
		mainlay.addComponents(name,desc);
				
		panel.setContent(mainlay);
		panel.addClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditDepartmentViewImpl.EDITDEPARTMENT_VIEW);
				EditDepartmentView editView = (EditDepartmentView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editView.init(departmentId);				
			});
		
		setCompositionRoot(panel);
	}
}
