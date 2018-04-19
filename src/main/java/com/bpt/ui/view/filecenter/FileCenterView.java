package com.bpt.ui.view.filecenter;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = FileCenterView.FileCenter)
public class FileCenterView extends CustomComponent implements BaseView {

	public final static String FileCenter = "FileCenterView";

	@Autowired
	private ItemService itemService;	
	@Autowired
	private ItemGroupService itemGroupService;	
	
	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setSizeFull();
		
		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.addStyleName("erp-box-block");
		mainlayout.setSizeFull();
		setCompositionRoot(mainlayout);
		
		Panel panel = new Panel();
		panel.setSizeFull();
		panel.addStyleName("erp-nobackground erp-noborder erp-p-0");
		mainlayout.addComponent(panel);
		mainlayout.setExpandRatio(panel, 1.0f);
		
		// 网格布局
		GridLayout selectLayout = new GridLayout(3, 1);
		panel.setContent(selectLayout);
		selectLayout.setWidth("100%");
		selectLayout.setSpacing(true);
		selectLayout.setPrimaryStyleName("erp-gridLayout");

		FileCenterCard fileCenterCard = null;
		
		ItemGroup itemGroup = itemGroupService.findByName(StringConstants.FILE_TEMPLATE_TYPE);
		List<Item> list = itemService.findByItemGroup(itemGroup);
		for (Item tmp : list) {
			fileCenterCard = new FileCenterCard(tmp);
			// 添加模块样式类
			selectLayout.addComponent(fileCenterCard);
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.FILE_TEMPLATE_TYPE;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return FileCenter;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

}
