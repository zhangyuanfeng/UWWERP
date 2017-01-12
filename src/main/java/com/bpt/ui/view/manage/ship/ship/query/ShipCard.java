package com.bpt.ui.view.manage.ship.ship.query;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.ui.view.manage.ship.ship.edit.EditShipView;
import com.bpt.ui.view.manage.ship.ship.edit.EditShipViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class ShipCard extends CustomComponent{
	
	private Integer shipId;
	
	public ShipCard(Ship ship, Item type, Company owner){
		this.shipId = ship.getId();
        Panel panel=new Panel();
        panel.setHeight("150px");
        panel.setWidth("95%");
        panel.addStyleName("default-card");
        
		VerticalLayout mainlay=new VerticalLayout();
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name=new Label(ship.getName());
		name.addStyleName(ValoTheme.LABEL_HUGE);
		
		StringBuffer description = new StringBuffer();
		description.append(type == null ? "" : type.getName());
		description.append(description.equals("") ? "" : " / ")
			.append(owner == null ? "" : owner.getCompanyName());
		
		Label desc=new Label(description.toString());
		desc.addStyleName(ValoTheme.LABEL_LARGE);
		mainlay.addComponents(name,desc);
				
		panel.setContent(mainlay);
		panel.addClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditShipViewImpl.EDITSHIP_VIEW);
				EditShipView editShipView = (EditShipView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editShipView.init(shipId);				
			});
		
		setCompositionRoot(panel);
	}

}
