package com.bpt.ui.view.manage.commodity.typical.query;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.ui.view.manage.commodity.typical.edit.EditTypicalValueView;
import com.bpt.ui.view.manage.commodity.typical.edit.EditTypicalValueViewImpl;
import com.vaadin.server.ThemeResource;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class TypicalValueCard extends CustomComponent {
	private HorizontalLayout panel;
	private Integer id;

	public TypicalValueCard(CommodityTypicalValue typicalValue) {
		this.id = typicalValue.getId();
		initUI(typicalValue);
		initEvent();
	}

	private void initUI(CommodityTypicalValue typicalValue) {
		setWidth("100%");
		setHeight("150px");

		panel = new HorizontalLayout();
		panel.setSizeFull();
		panel.addStyleName("crm-card crm-card-block");

		// 左布局
		CssLayout lftLayout = new CssLayout();
		lftLayout.addStyleName("crm-pull-left");
		panel.addComponent(lftLayout);
		panel.setExpandRatio(lftLayout, 0.8f);

		// 模块
		Label modluleLabel = new Label(typicalValue.getPriceComponent().getComponentCode() + " " + typicalValue.getStandardValue().toString());
		modluleLabel.addStyleName(ValoTheme.LABEL_HUGE);
		lftLayout.addComponent(modluleLabel);
		
		// 描述
		Label descriptionLabel = new Label(typicalValue.getCommodity().getName());
		lftLayout.addComponent(descriptionLabel);
		
		//图片
		// 左布局
		CssLayout rgtLayout = new CssLayout();
		rgtLayout.setWidth("");
		rgtLayout.addStyleName("crm-pull-right crm-manage-card-imgbox");
		panel.addComponent(rgtLayout);
		Image img = new Image(null,new ThemeResource("img/product-t.png"));
		img.addStyleName("crm-manage-card-img");
		rgtLayout.addComponent(img);

		setCompositionRoot(panel);
	}

	private void initEvent() {
		panel.addLayoutClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(EditTypicalValueViewImpl.EDIT_TYPICALVALUE_VIEW);
			EditTypicalValueView view = (EditTypicalValueView) UI.getCurrent().getNavigator().getCurrentView();
			view.getPresenter().init(id);

		});
	}

}