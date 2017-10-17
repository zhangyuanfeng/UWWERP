package com.bpt.ui.view.manage.group.group.query;

import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.group.group.edit.EditItemGroupView;
import com.bpt.ui.view.manage.group.group.edit.EditItemGroupViewImpl;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class ItemGroupCard extends CustomComponent{
	
	private Integer itemGroupId;
		
	public ItemGroupCard(ItemGroup itemGroup){
		this.itemGroupId = itemGroup.getId();
		
		this.addStyleName("erp-manage-card");
		VerticalLayout mainlay=new VerticalLayout();
        mainlay .addStyleName("erp-card erp-bg-white erp-p-10");
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
			
		Label name=new Label(itemGroup.getGroupName());
		name.addStyleName("erp-manage-card-name");
		
		Label desc=new Label(itemGroup.getGroupDesc());
		desc.addStyleName("erp-manage-card-desc");
		mainlay.addComponents(name,desc);
		
		mainlay.addLayoutClickListener(e-> {
				UI.getCurrent().getNavigator().navigateTo(EditItemGroupViewImpl.EDITITEMGROUP_VIEW);
				EditItemGroupView editItemGroup = (EditItemGroupView) UI.getCurrent().getNavigator()
						.getCurrentView();
				editItemGroup.init(itemGroupId);
			});
		setCompositionRoot(mainlay);
	}
		
} 
