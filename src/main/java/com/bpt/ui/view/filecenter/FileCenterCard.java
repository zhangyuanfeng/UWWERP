package com.bpt.ui.view.filecenter;

import com.bpt.entity.Item;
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
public class FileCenterCard extends CustomComponent {

	public FileCenterCard(Item fileType) {

		// 主布局
		this.addStyleName("erp-manage-card");
		VerticalLayout mainLayout=new VerticalLayout();
		mainLayout .addStyleName("erp-card erp-bg-white erp-p-10");
		mainLayout.setSpacing(true);
		mainLayout.setSizeFull();
		
		mainLayout.addLayoutClickListener(new LayoutClickListener() {

			@Override
			public void layoutClick(LayoutClickEvent event) {
				UI.getCurrent().getNavigator().navigateTo(FileView.FILE_VIEW);
				FileView view = (FileView) UI.getCurrent().getNavigator().getCurrentView();
				view.setCaption(fileType.getName());
				view.setItemId(fileType.getId());
			}
		});

		// 模块
		Label modluleLabel = new Label(fileType.getName());
		modluleLabel.addStyleName("erp-manage-card-name");
		mainLayout.addComponent(modluleLabel);

		// 描述
		Label descriptionLabel = new Label(fileType.getDescription());
		descriptionLabel.addStyleName("erp-manage-card-desc");
		mainLayout.addComponent(descriptionLabel);

		setCompositionRoot(mainLayout);
	}

}
