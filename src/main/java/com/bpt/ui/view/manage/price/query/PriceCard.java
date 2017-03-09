package com.bpt.ui.view.manage.price.query;

import com.bpt.entity.PriceComponentDetail;
import com.bpt.ui.view.manage.price.edit.EditPriceView;
import com.bpt.ui.view.manage.price.edit.EditPriceViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class PriceCard extends CustomComponent{

	private Integer PriceComponentDetailId;
	
	public PriceCard(PriceComponentDetail priceComponentDetail){
		this.PriceComponentDetailId=priceComponentDetail.getId();
		
		this.addStyleName("erp-manage-card");
		VerticalLayout mainlay=new VerticalLayout();
        mainlay .addStyleName("erp-card erp-bg-white erp-p-10");
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name=new Label(priceComponentDetail.getComponentName());
		name.addStyleName("erp-manage-card-name");
		mainlay.addComponent(name);
		
		Label detail=new Label(priceComponentDetail.getComponentDetail());
		detail.addStyleName("erp-manage-card-desc");
		mainlay.addComponent(detail);
		
		mainlay.addLayoutClickListener(e->{
			UI.getCurrent().getNavigator().navigateTo(EditPriceViewImpl.EDITPRICE_VIEW);
			EditPriceView editPriceView=(EditPriceView) UI.getCurrent().getNavigator().getCurrentView();
			editPriceView.init(PriceComponentDetailId);
		});

		setCompositionRoot(mainlay);
	}
}
