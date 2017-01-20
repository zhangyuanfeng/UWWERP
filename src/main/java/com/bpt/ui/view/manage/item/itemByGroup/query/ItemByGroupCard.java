package com.bpt.ui.view.manage.item.itemByGroup.query;

import com.bpt.entity.Item;
import com.bpt.ui.view.manage.item.itemByGroup.edit.EditItemByGroupView;
import com.bpt.ui.view.manage.item.itemByGroup.edit.EditItemByGroupViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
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
