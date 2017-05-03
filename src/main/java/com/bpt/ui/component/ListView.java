package com.bpt.ui.component;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractStatus;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.SearchContractWindow;
import com.bpt.util.ListViewAnnotation;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;

public abstract class ListView extends CustomComponent implements BaseView { 

	private MenuBar status;
	private ApplicationContext context;
	private Button searchBtn;
	
	public ListView(@Autowired ApplicationContext context) {
		this.context = context;
		init();
		initEvent();
	}
	
	class SearchCommand implements Command {

		private ContractStatus contractStatus;

		public SearchCommand(ContractStatus contractStatus) {
			this.contractStatus = contractStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			updateData(contractStatus);
		}

	}
	
	public void updateData(ContractStatus contractStatus) {
		// 将被选中的菜单
		MenuItem selectedItem = null;
		List<MenuItem> items = status.getItems();
		// 遍历菜单，设置默认状态，找出要被选择的菜单
		for (MenuItem item : items) {
			if (item.getText().equals(contractStatus.getStatusName())) {
				selectedItem = item;
			}
			item.setChecked(false);
		}
		if (contractStatus.getStatusName().equals(contractRespond.getStatusName())) {
			selectedItem.setChecked(false);
			container.removeAllItems();
			contractRespond.setStatusName(null);
		} else {
			selectedItem.setChecked(true);
			container.removeAllItems();
			contractRespond.setStatusName(contractStatus.getStatusName());
		}
		container.addAll(contractRequest.queryContract(contractRespond));
	}
	
	public void init() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		VerticalLayout table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	public void initEvent() {
		searchBtn.addClickListener(e -> {
			SearchContractWindow window = context.getBean(SearchContractWindow.class);
			window.initData(contractRespond);
			UI.getCurrent().addWindow(window);
		});

	}
	
	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		mainLayout.addComponent(status);
		List<?> statusList = getMenuList();
		
		statusList.forEach((s)->status.addItem(getCaption(s), new SearchCommand((ContractStatus)s)));

		searchBtn = new Button("Set Condition");
		searchBtn.setIcon(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(searchBtn);

		return mainLayout;
	}
	/**
	 * implement the method to add items to menu bar
	 * @param s
	 */
	protected abstract String getCaption(Object s);
	
	protected abstract List<?> getMenuList();	
	
	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getPathName() {
//		Annotation[] a ;
		ListViewAnnotation lva = getClass().getDeclaredAnnotation(ListViewAnnotation.class);
		return lva.pathName();
	}

	@Override
	public abstract FontAwesome getPathIcon() ;

	@Override
	public String getViewName() {
		ListViewAnnotation lva = getClass().getDeclaredAnnotation(ListViewAnnotation.class);
		return lva.viewName();
	}

	@Override
	public String getParentViewName() {
		ListViewAnnotation lva = getClass().getDeclaredAnnotation(ListViewAnnotation.class);
		return lva.parentViewName();
	}
	
}
