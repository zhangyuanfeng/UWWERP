package com.bpt.ui.view.manage.place.place.query;

import com.bpt.entity.Place;
import com.bpt.ui.view.manage.place.place.edit.EditPlaceView;
import com.bpt.ui.view.manage.place.place.edit.EditPlaceViewImpl;
import com.bpt.util.StringUtils;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class PlaceCard extends CustomComponent{
	
	private Integer palceId;
	
	public PlaceCard(Place place){
		this.palceId = place.getId();
		
        Panel panel=new Panel();
        panel.setHeight("150px");
        panel.setWidth("95%");
        panel.addStyleName("default-card");
        
		VerticalLayout mainlay=new VerticalLayout();
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name = new Label(place.getName());
		name.addStyleName(ValoTheme.LABEL_HUGE);
		
		StringBuffer tmp = new StringBuffer();
		
		if (place.getCity() != null && !StringUtils.isTrimEmpty(place.getCity().getName())) {
			tmp.append(StringUtils.ObjectToString(place.getCity().getName()));
		}
		
		if (place.getProvince() != null && !StringUtils.isTrimEmpty(place.getProvince().getName())) {
			tmp.append(tmp.equals("") ? "" : " , ")
			.append(StringUtils.ObjectToString(place.getProvince().getName()));
		}
		
		if (place.getCountry() != null && !StringUtils.isTrimEmpty(place.getCountry().getName())) {
			tmp.append(tmp.equals("") ? "" : " , ")
			.append(StringUtils.ObjectToString(place.getCountry().getName()));
		}
		
		Label desc = new Label(StringUtils.isTrimEmpty(tmp.toString()) ? place.getDesc() : tmp.toString());
		desc.addStyleName(ValoTheme.LABEL_LARGE);
		
		mainlay.addComponents(name, desc);
				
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
