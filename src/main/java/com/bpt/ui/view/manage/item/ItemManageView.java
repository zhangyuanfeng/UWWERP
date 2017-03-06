package com.bpt.ui.view.manage.item;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ItemManageView.MANAGE_ITEM)
public class ItemManageView extends CustomComponent implements BaseView {

	public final static String MANAGE_ITEM = "itemManageView";

	@Autowired
	private ItemGroupPresenter presenter;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		Panel panel = new Panel();
		mainLayout.addComponent(panel);

		panel.setSizeFull();
		panel.addStyleName("erp-box-block erp-noborder erp-p-0");

		// 网格布局
		GridLayout selectLayout = new GridLayout(3, 1);
		panel.setContent(selectLayout);

		selectLayout.setWidth("100%");
		selectLayout.setSpacing(true);
		selectLayout.addStyleName("grid-layout-space-large");

		ItemGroupCard itemGroupCard = null;
		List<ItemGroup> list = presenter.itemGroupList();
		for (ItemGroup tmp : list) {
			itemGroupCard = new ItemGroupCard(tmp);
			// 添加模块样式类
			itemGroupCard.addStyleName("erp-card erp-card-block");
			selectLayout.addComponent(itemGroupCard);
			selectLayout.setComponentAlignment(itemGroupCard, Alignment.MIDDLE_CENTER);
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Item Manage";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return MANAGE_ITEM;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}

}
