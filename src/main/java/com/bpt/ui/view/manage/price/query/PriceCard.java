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
		
        Panel panel=new Panel();
        panel.setHeight("150px");
        panel.setWidth("95%");
        panel.addStyleName("default-card");
        
		VerticalLayout mainlay=new VerticalLayout();
		panel.setContent(mainlay);
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name=new Label(priceComponentDetail.getComponentName());
		name.addStyleName(ValoTheme.LABEL_HUGE);
		mainlay.addComponent(name);
		
		Label detail=new Label(priceComponentDetail.getComponentDetail());
		mainlay.addComponent(detail);
		
		panel.addClickListener(e->{
			UI.getCurrent().getNavigator().navigateTo(EditPriceViewImpl.EDITPRICE_VIEW);
			EditPriceView editPriceView=(EditPriceView) UI.getCurrent().getNavigator().getCurrentView();
			editPriceView.init(PriceComponentDetailId);
		});

		setCompositionRoot(panel);
	}
}
