package com.bpt.ui.view.manage.place.city.query;

import com.bpt.entity.City;
import com.bpt.ui.view.manage.place.city.edit.EditCityView;
import com.bpt.ui.view.manage.place.city.edit.EditCityViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class CityCard extends CustomComponent {

	private Integer id;

	public CityCard(City city) {
		this.id = city.getId();
		this.addStyleName("erp-manage-card");
		VerticalLayout mainlay=new VerticalLayout();
        mainlay .addStyleName("erp-card erp-bg-white erp-p-10");
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		// 城市名称
		Label name = new Label(city.getName());
		name.addStyleName("erp-manage-card-name");
		
		// 编号
		Label code = new Label(city.getCode());
		code.addStyleName("erp-manage-card-desc");
		
		mainlay.addComponents(name, code);


		mainlay.addLayoutClickListener(e-> {
			UI.getCurrent().getNavigator().navigateTo(EditCityViewImpl.EDITCITY_VIEW);
			EditCityView view = (EditCityView) UI.getCurrent().getNavigator().getCurrentView();
			view.init(id);
		});

		setCompositionRoot(mainlay);
	}

}
