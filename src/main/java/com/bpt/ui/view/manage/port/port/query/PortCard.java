package com.bpt.ui.view.manage.port.port.query;

import com.bpt.entity.Port;
import com.bpt.ui.view.manage.port.port.PlaceVo;
import com.bpt.ui.view.manage.port.port.edit.EditPortView;
import com.bpt.ui.view.manage.port.port.edit.EditPortViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class PortCard extends CustomComponent{
	
	private Integer portId;
	
	public PortCard(Port port){
		this.portId = port.getId();
        Panel panel=new Panel();
        panel.setHeight("150px");
        panel.setWidth("95%");
        panel.addStyleName("default-card");
        
		VerticalLayout mainlay=new VerticalLayout();
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name=new Label(port.getName());
		name.addStyleName(ValoTheme.LABEL_HUGE);
		
		PlaceVo placeVo = new PlaceVo(port.getPlace());
		
		String indication = placeVo.getIndication();
		
		Label desc=new Label(indication.isEmpty() ? port.getDesc() : indication);
		desc.addStyleName(ValoTheme.LABEL_LARGE);
		mainlay.addComponents(name,desc);
				
		panel.setContent(mainlay);
		panel.addClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditPortViewImpl.EDITPORT_VIEW);
				EditPortView editPortView = (EditPortView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editPortView.init(portId);				
			});
		
		setCompositionRoot(panel);
	}

}
