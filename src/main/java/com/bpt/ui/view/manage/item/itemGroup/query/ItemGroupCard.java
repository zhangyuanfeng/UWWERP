package com.bpt.ui.view.manage.item.itemGroup.query;

import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.itemGroup.edit.EditItemGroupView;
import com.bpt.ui.view.manage.item.itemGroup.edit.EditItemGroupViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class ItemGroupCard extends CustomComponent{
	
	private Integer itemGroupId;
		
	public ItemGroupCard(ItemGroup itemGroup){
		this.itemGroupId = itemGroup.getId();
		
		Panel panel=new Panel();		
		panel.setHeight("150px");
		panel.setWidth("95%");
		panel.addStyleName("default-card");
		
		VerticalLayout mainlay=new VerticalLayout();
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
			
		Label name=new Label(itemGroup.getGroupName());
		name.addStyleName(ValoTheme.LABEL_HUGE);
		
		Label desc=new Label(itemGroup.getGroupDesc());
		desc.addStyleName(ValoTheme.LABEL_LARGE);
		mainlay.addComponents(name,desc);
		panel.setContent(mainlay);
		
		panel.addClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditItemGroupViewImpl.EDITITEMGROUP_VIEW);
				EditItemGroupView editItemGroup = (EditItemGroupView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editItemGroup.init(itemGroupId);
			});
		setCompositionRoot(panel);
	}
		
} 
