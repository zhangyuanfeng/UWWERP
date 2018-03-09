package com.bpt.ui.view.physical.Contract.LC;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.LC.search.LCPanel;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = LCView.LC_VIEW)
public class LCView extends ExtendedBaseView implements LCRefresh {
	public final static String LC_VIEW = "LCView";

	@Autowired
	private ApplicationContext context;
	private LCPanel importLCPanel;
	private LCPanel exportLCPanel;
	private TabSheet tabSheet;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initData() {
		if (tabSheet.getSelectedTab() == importLCPanel) {
			importLCPanel.updateData();
		} else if (tabSheet.getSelectedTab() == exportLCPanel) {
			exportLCPanel.updateData();
		}
	}

	private void initUI() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		tabSheet = new TabSheet();
		mainLayout.addComponent(tabSheet);
		tabSheet.addStyleName("erp-tabs2");
		tabSheet.setSizeFull();

		// 进口信用证
		Item importLC = new Item();
		importLC.setId(ItemConstants.ITEM_LC_IMPORT);
		importLCPanel = context.getBean(LCPanel.class, importLC, LCView.this);
		tabSheet.addTab(importLCPanel, StringConstants.LC_IMPORT);

		// 出口信用证
		Item exportLC = new Item();
		exportLC.setId(ItemConstants.ITEM_LC_EXPORT);
		exportLCPanel = context.getBean(LCPanel.class, exportLC, LCView.this);
		tabSheet.addTab(exportLCPanel, StringConstants.LC_EXPORT);

		tabSheet.addSelectedTabChangeListener((e) -> {
			initData();
		});

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if(isAccessible()){
			initData();
		}else{
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	@Override
	public void refresh(Contract contract) {
		initData();
	}

	@Override
	public String getPathName() {
		return "LC Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return LC_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

}
