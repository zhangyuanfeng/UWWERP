package com.bpt.ui.view.manage.commodity.commodity.query;

import com.bpt.entity.Commodity;
import com.bpt.ui.view.manage.commodity.commodity.edit.info.CommodityInfoView;
import com.bpt.util.StringUtils;
import com.vaadin.navigator.Navigator;
import com.vaadin.server.ThemeResource;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class CommodityCard extends CustomComponent {
	private HorizontalLayout panel;
	private Integer id;

	private Label descriptionLabel;

	private VerticalLayout mainlay;
	
	public CommodityCard(Commodity commodity) {
		this.id = commodity.getId();
		initUI(commodity);
		initEvent();
	}

	private void initUI(Commodity commodity) {
		this.addStyleName("erp-manage-card");
		mainlay=new VerticalLayout();
        mainlay .addStyleName("erp-card erp-bg-white erp-p-10");
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		// 模块
		Label modluleLabel = new Label(commodity.getName());
		modluleLabel.addStyleName("erp-manage-card-name");
		mainlay.addComponent(modluleLabel);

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
		descriptionLabel.addStyleName("erp-manage-card-desc");
		mainlay.addComponent(descriptionLabel);
		
		//图片
		// 左布局
		/*CssLayout rgtLayout = new CssLayout();
		rgtLayout.setWidth("");
		rgtLayout.addStyleName("crm-pull-right crm-manage-card-imgbox");
		panel.addComponent(rgtLayout);
		Image img = new Image(null,new ThemeResource("img/product-t.png"));
		img.addStyleName("crm-manage-card-img");
		rgtLayout.addComponent(img);
*/
		setCompositionRoot(mainlay);
	}

	private void initEvent() {
		mainlay.addLayoutClickListener(e -> {
			Navigator navigator = UI.getCurrent().getNavigator();
			navigator.navigateTo(CommodityInfoView.COMMODITY_INFO_VIEW);
			CommodityInfoView view = (CommodityInfoView) navigator.getCurrentView();
			view.getPresenter().findOne(id);
		});
	}

}
