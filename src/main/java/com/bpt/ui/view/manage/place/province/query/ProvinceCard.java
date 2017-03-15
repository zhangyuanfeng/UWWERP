package com.bpt.ui.view.manage.place.province.query;

import com.bpt.entity.Province;
import com.bpt.ui.view.manage.place.province.edit.EditProvinceView;
import com.bpt.ui.view.manage.place.province.edit.EditProvinceViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class ProvinceCard extends CustomComponent{
	
	private Integer provinceId;
	
	public ProvinceCard(Province province){
		this.provinceId=province.getId();
		
		this.addStyleName("erp-manage-card");
		VerticalLayout mainlay=new VerticalLayout();
        mainlay .addStyleName("erp-card erp-bg-white erp-p-10");
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		//国家名称
		Label name=new Label(province.getName());
		name.addStyleName("erp-manage-card-name");
		
		//编号
		Label code=new Label(province.getCode());
		code.addStyleName("erp-manage-card-desc");
		
		mainlay.addComponents(name, code);
				
		mainlay.addLayoutClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditProvinceViewImpl.EDITPROVINCE_VIEW);
				EditProvinceView editProvince = (EditProvinceView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editProvince.init(provinceId);				
			});
		
		setCompositionRoot(mainlay);
	}

}
