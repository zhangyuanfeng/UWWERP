package com.bpt.ui.view.manage.item;

import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.item.ItemView;
import com.constant.StringConstants;
import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class ItemGroupCard extends CustomComponent {

	public ItemGroupCard(ItemGroup itemGroup) {

		// 主布局
		this.addStyleName("erp-manage-card");
		VerticalLayout mainLayout=new VerticalLayout();
		mainLayout .addStyleName("erp-card erp-bg-white erp-p-10");
		mainLayout.setSpacing(true);
		mainLayout.setSizeFull();
		
		mainLayout.addLayoutClickListener(new LayoutClickListener() {

			@Override
			public void layoutClick(LayoutClickEvent event) {
				UI.getCurrent().getNavigator().navigateTo(ItemView.ITEM_VIEW);
				ItemView view = (ItemView) UI.getCurrent().getNavigator().getCurrentView();
				view.setItemGroupId(itemGroup.getId());
			}
		});

		// 模块
		Label modluleLabel = new Label(itemGroup.getGroupName());
		modluleLabel.addStyleName("erp-manage-card-name");
		mainLayout.addComponent(modluleLabel);

		// 描述
		Label descriptionLabel = new Label(itemGroup.getGroupDesc());
		descriptionLabel.addStyleName("erp-manage-card-desc");
		mainLayout.addComponent(descriptionLabel);

		// 按钮
		/*
		 * Button moduleBtn = new Button(StringConstants.click_to_view);
		 * moduleBtn.addStyleName("crm-btn crm-primary");
		 * moduleBtn.addClickListener(new ClickListener(){
		 * 
		 * @Override public void buttonClick(ClickEvent event) {
		 * UI.getCurrent().getNavigator().navigateTo(ItemView.ITEM_VIEW);
		 * ItemView view = (ItemView) UI.getCurrent().getNavigator()
		 * .getCurrentView(); view.setItemGroupId(itemGroup.getId()); } });
		 * content.addComponent(moduleBtn);
		 */

		setCompositionRoot(mainLayout);
	}

}
