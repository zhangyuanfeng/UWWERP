package com.bpt.ui.view.manage.commodity.commodity.query;

import com.bpt.entity.Commodity;
import com.bpt.ui.view.manage.commodity.commodity.edit.info.CommodityInfoView;
import com.bpt.util.StringUtils;
import com.vaadin.navigator.Navigator;
import com.vaadin.server.ThemeResource;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
public class CommodityCard extends CustomComponent {
	private HorizontalLayout panel;
	private Integer id;

	private Label descriptionLabel;

	public CommodityCard(Commodity commodity) {
		this.id = commodity.getId();
		initUI(commodity);
		initEvent();
	}

	private void initUI(Commodity commodity) {
		addStyleName(" crm-manage-card");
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
		Label modluleLabel = new Label(commodity.getName());
		modluleLabel.addStyleName("crm-manage-card-name");
		lftLayout.addComponent(modluleLabel);

		StringBuffer sb = new StringBuffer();
		if (!StringUtils.isTrimEmpty(commodity.getGrade()))
			sb.append(commodity.getGrade());
		
		if (commodity.getManufactory() != null)
			sb.append(sb.toString().equals("") ? "" : " ")
			.append(commodity.getManufactory().getCompanyName());
		
		if (commodity.getCountry() != null)
			sb.append(sb.toString().equals("") ? "" : "/")
			.append(commodity.getCountry().getName());

		descriptionLabel = new Label(sb.toString());
		descriptionLabel.addStyleName("crm-manage-card-desc");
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
			Navigator navigator = UI.getCurrent().getNavigator();
			navigator.navigateTo(CommodityInfoView.COMMODITY_INFO_VIEW);
			CommodityInfoView view = (CommodityInfoView) navigator.getCurrentView();
			view.getPresenter().findOne(id);
		});
	}

}
