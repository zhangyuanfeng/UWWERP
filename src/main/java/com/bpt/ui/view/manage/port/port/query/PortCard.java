package com.bpt.ui.view.manage.port.port.query;

import com.bpt.entity.Port;
import com.bpt.ui.view.manage.port.port.edit.EditPortView;
import com.bpt.ui.view.manage.port.port.edit.EditPortViewImpl;
import com.bpt.util.StringUtils;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class PortCard extends CustomComponent{
	
	private Integer portId;
	
	public PortCard(Port port){
		this.portId = port.getId();
		
		this.addStyleName("erp-manage-card");
		VerticalLayout mainlay=new VerticalLayout();
        mainlay .addStyleName("erp-card erp-bg-white erp-p-10");
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name=new Label(port.getName());
		name.addStyleName("erp-manage-card-name");
		
		String str = port.getCountry() == null ? "" : port.getCountry().getName();
		
		Label desc=new Label(StringUtils.isTrimEmpty(str) ? port.getDesc() : str);
		desc.addStyleName("erp-manage-card-desc");
		mainlay.addComponents(name, desc);
				
		mainlay.addLayoutClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditPortViewImpl.EDITPORT_VIEW);
				EditPortView editPortView = (EditPortView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editPortView.init(portId);				
			});
		
		setCompositionRoot(mainlay);
	}

}
