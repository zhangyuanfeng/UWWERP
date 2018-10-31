package com.bpt.ui.view.manage.commodity.typical.query;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.service.CommodityService;
import com.bpt.ui.view.manage.commodity.typical.edit.EditTypicalValueView;
import com.bpt.ui.view.manage.commodity.typical.edit.EditTypicalValueViewImpl;
import com.vaadin.server.ThemeResource;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class TypicalValueCard extends CustomComponent {
	private HorizontalLayout panel;
	private Integer id;
	private VerticalLayout mainlay;
	@Autowired
	private CommodityService commodityService;
	
	public TypicalValueCard(CommodityTypicalValue typicalValue) {
		this.id = typicalValue.getId();
		initUI(typicalValue);
		initEvent();
	}

	private void initUI(CommodityTypicalValue typicalValue) {
		this.addStyleName("erp-manage-card");
		mainlay=new VerticalLayout();
        mainlay .addStyleName("erp-card erp-bg-white erp-p-10");
		mainlay.setSpacing(true);
		mainlay.setSizeFull();
		
		// 模块
		Label modluleLabel = new Label(typicalValue.getPriceComponent().getComponentCode() + " : " + typicalValue.getStandardValue().toString());
		modluleLabel.addStyleName("erp-manage-card-name");
		mainlay.addComponent(modluleLabel);
		
		// 描述
		Commodity commodity = commodityService.findById(typicalValue.getCommodityId());
		Label descriptionLabel = new Label(commodity!=null?commodity.getName():"");
		descriptionLabel.addStyleName("erp-manage-card-desc");
		mainlay.addComponent(descriptionLabel);
		
	
		setCompositionRoot(mainlay);
	}

	private void initEvent() {
		mainlay.addLayoutClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(EditTypicalValueViewImpl.EDIT_TYPICALVALUE_VIEW);
			EditTypicalValueView view = (EditTypicalValueView) UI.getCurrent().getNavigator().getCurrentView();
			view.init(id);
		});
	}

}