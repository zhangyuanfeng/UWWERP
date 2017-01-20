package com.bpt.ui.view.manage;

import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.ItemManageView;
import com.bpt.ui.view.manage.item.item.edit.EditItemView;
import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class ItemGroupCard extends CustomComponent {

	public ItemGroupCard(ItemGroup itemGroup) {

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addLayoutClickListener(new LayoutClickListener() {
			
			@Override
			public void layoutClick(LayoutClickEvent event) {
				//UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
			}
		});

		// 模块
		Label modluleLabel = new Label(itemGroup.getGroupName());
		modluleLabel.addStyleName(ValoTheme.LABEL_HUGE);
		//添加样式类
		modluleLabel.addStyleName("crm-card-header");
		mainLayout.addComponent(modluleLabel);

		//内容布局
		VerticalLayout content = new VerticalLayout();
		content.addStyleName("crm-card-body");
		mainLayout.addComponent(content);
		
		// 描述
		Label descriptionLabel = new Label(itemGroup.getGroupDesc());
		descriptionLabel.addStyleName(ValoTheme.LABEL_LARGE);
		//添加样式类
		descriptionLabel.addStyleName("crm-card-content");
		content.addComponent(descriptionLabel);
		
		//按钮
		Button moduleBtn = new Button("点击查看");
		moduleBtn.addStyleName("crm-btn crm-primary");
		moduleBtn.addClickListener(new ClickListener(){
			@Override
			public void buttonClick(ClickEvent event) {
				UI.getCurrent().getNavigator().navigateTo(ItemManageView.ITEM_MANAGE_VIEW);
				ItemManageView view = (ItemManageView) UI.getCurrent().getNavigator()
						.getCurrentView();
				view.setItemGroupId(itemGroup.getId());
			}
		});
		content.addComponent(moduleBtn);
		
		setCompositionRoot(mainLayout);
	}

}
