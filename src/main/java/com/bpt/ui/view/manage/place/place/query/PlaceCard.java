package com.bpt.ui.view.manage.place.place.query;

import com.bpt.entity.Place;
import com.bpt.ui.view.manage.place.place.edit.EditPlaceView;
import com.bpt.ui.view.manage.place.place.edit.EditPlaceViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class PlaceCard extends CustomComponent{
	
	private Integer palceId;
	
	public PlaceCard(Place palce){
		this.palceId = palce.getId();
		
        Panel panel=new Panel();
        panel.setHeight("150px");
        panel.setWidth("95%");
        panel.addStyleName("default-card");
        
		VerticalLayout mainlay=new VerticalLayout();
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label city = new Label(palce.getCity());
		city.addStyleName(ValoTheme.LABEL_HUGE);
		
		Label province = new Label(palce.get__province() + " , " + palce.getCountry());
		province.addStyleName(ValoTheme.LABEL_LARGE);
		
		mainlay.addComponents(city, province);
				
		panel.setContent(mainlay);
		panel.addClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditPlaceViewImpl.EDITPLACE_VIEW);
				EditPlaceView editPlaceView = (EditPlaceView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editPlaceView.init(palceId);				
			});
		
		setCompositionRoot(panel);
	}

}
