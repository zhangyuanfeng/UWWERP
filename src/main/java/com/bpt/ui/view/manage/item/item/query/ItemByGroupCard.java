package com.bpt.ui.view.manage.item.item.query;

import com.bpt.entity.Item;
import com.bpt.ui.view.manage.item.item.edit.EditItemByGroupView;
import com.bpt.ui.view.manage.item.item.edit.EditItemByGroupViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class ItemByGroupCard extends CustomComponent{
	
	private Integer itemId;
	
	public ItemByGroupCard(Item item){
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
		
		Label desc=new Label(item.getDescription());
		desc.addStyleName(ValoTheme.LABEL_LARGE);
		mainlay.addComponents(name,desc);
				
		panel.setContent(mainlay);
		panel.addClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditItemByGroupViewImpl.EDITITEMBYGROUP_VIEW);
				EditItemByGroupView editItemView = (EditItemByGroupView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editItemView.init(itemId);				
			});
		
		setCompositionRoot(panel);
	}

}
