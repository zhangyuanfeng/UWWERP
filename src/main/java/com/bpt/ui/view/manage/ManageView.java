package com.bpt.ui.view.manage;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ItemGroup;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;

/**
 * 管理总界面
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@UIScope
@SpringView(name = ManageView.MANAGE_VIEW)
public class ManageView extends CustomComponent implements View {

	public final static String MANAGE_VIEW = "manageView";

	private ItemGroupPresenter presenter;
	
	public ManageView(@Autowired ApplicationContext context) {
		presenter = context.getBean(ItemGroupPresenter.class, this);
		init();
	}

	private void init() {
		setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("crm-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
		Panel panel = new Panel();
		mainLayout.addComponent(panel);
		
		panel.setSizeFull();
		panel.addStyleName("crm-box-block crm-noborder crm-p-0");
		
		// 网格布局
		GridLayout selectLayout = new GridLayout(3, 1);
		panel.setContent(selectLayout);
		
		selectLayout.setWidth("100%");
		selectLayout.setSpacing(true);
		selectLayout.addStyleName("grid-layout-space-large");
//		mainLayout.addComponent(selectLayout);

		// 添加模块
		ManageCard card = null;
		for (ManageType manageType : ManageType.values()) {
			card = new ManageCard(manageType);
			//添加模块样式类
			card.addStyleName("crm-card crm-card-block");
			selectLayout.addComponent(card);
			selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}

		ItemGroupCard itemGroupCard = null;
		
		List<ItemGroup> list = presenter.itemGroupList();
		for (ItemGroup tmp : list) {
			itemGroupCard = new ItemGroupCard(tmp);
			//添加模块样式类
			itemGroupCard.addStyleName("crm-card crm-card-block");
			selectLayout.addComponent(itemGroupCard);
			selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {
		setSizeFull();
	}

}
