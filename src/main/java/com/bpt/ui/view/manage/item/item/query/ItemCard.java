package com.bpt.ui.view.manage.item.item.query;

import com.bpt.entity.Item;
import com.bpt.ui.view.manage.item.item.edit.EditItemView;
import com.bpt.ui.view.manage.item.item.edit.EditItemViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class ItemCard extends CustomComponent{
	
	private Integer itemId;
	
	public ItemCard(Item item){
		this.itemId = item.getId();
        Panel panel=new Panel();
        panel.setHeight("150px");
        panel.setWidth("95%");
        panel.addStyleName("default-card");
        
		VerticalLayout mainlay=new VerticalLayout();
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		Label name=new Label(item.getName());
		name.addStyleName(ValoTheme.LABEL_HUGE);
		
		Label code=new Label(item.getDescription());
		code.addStyleName(ValoTheme.LABEL_LARGE);
		mainlay.addComponents(name,code);
				
		panel.setContent(mainlay);
		panel.addClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditItemViewImpl.EDITITEM_VIEW);
				EditItemView editItemView = (EditItemView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editItemView.init(itemId);				
			});
		
		setCompositionRoot(panel);
	}

}
