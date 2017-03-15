package com.bpt.ui.view.manage.place.country.query;

import com.bpt.entity.Country;
import com.bpt.ui.view.manage.place.country.edit.EditCountryView;
import com.bpt.ui.view.manage.place.country.edit.EditCountryViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class CountryCard extends CustomComponent{
	
	private Integer countryId;
		
	public CountryCard(Country country){
		this.countryId=country.getId();
		
		this.addStyleName("erp-manage-card");
		VerticalLayout mainlay=new VerticalLayout();
        mainlay .addStyleName("erp-card erp-bg-white erp-p-10");
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
			
		//国家名称
		Label name=new Label(country.getName());
		name.addStyleName("erp-manage-card-name");
		
		//编号
		Label code=new Label(country.getCode());
		code.addStyleName("erp-manage-card-desc");
		
		mainlay.addComponents(name, code);
		
		mainlay.addLayoutClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditCountryViewImpl.EDITCOUNTRY_VIEW);
				EditCountryView editCountry = (EditCountryView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editCountry.init(countryId);
			});
		setCompositionRoot(mainlay);
	}
		
} 
