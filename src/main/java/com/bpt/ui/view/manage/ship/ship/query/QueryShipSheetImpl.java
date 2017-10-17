package com.bpt.ui.view.manage.ship.ship.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.ui.view.manage.ship.ShipRefresh;
import com.bpt.ui.view.manage.ship.ship.create.CreateShipWindow;
import com.bpt.ui.view.manage.ship.ship.create.ShipSubmitAfter;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.v7.event.FieldEvents.TextChangeEvent;
import com.vaadin.v7.event.FieldEvents.TextChangeListener;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@UIScope
public class QueryShipSheetImpl extends CustomComponent implements QueryShipSheet, ShipRefresh, ShipSubmitAfter {

	private QueryShipPresenter queryShipPresenter;
	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	private Button searchBtn;
	private Button add;

	public QueryShipSheetImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.queryShipPresenter = context.getBean(QueryShipPresenter.class, this);
		init();
	}

	private void init() {
		setCaption(DisplayConstants.ship);
		setSizeFull();

		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.addStyleName("erp-box-block");
		mainlayout.setSizeFull();

		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		mainlayout.addComponent(headerLayout);

		// 下方卡片布局
		Panel panel = new Panel();
		panel.setSizeFull();
		panel.addStyleName("erp-nobackground erp-noborder erp-p-0");

		grid = new GridLayout(3, 1);
		grid.setWidth("100%");
		grid.setSpacing(true);
		grid.setPrimaryStyleName("erp-gridLayout");

		panel.setContent(grid);

		mainlayout.addComponent(panel);
		mainlayout.setExpandRatio(panel, 1.0f);

		setCompositionRoot(mainlayout);
		initEvent();
	}

	private CssLayout buildOptionLayout() {
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");

		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("name/type/owner");
		searchText.setWidth("100%");
		searchText.addStyleName("erp-form-control");
		// 文本框回车查询
		searchText.addValueChangeListener(e -> search());

		searchBtn = new Button(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-input-addon");
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		CssLayout grouplayout = new CssLayout(searchText, searchBtn);
		grouplayout.setWidth("500px");
		grouplayout.addStyleName("erp-input-group");
		headerLayout.addComponent(grouplayout);

		// 添加
		add = new Button(StringConstants.Add_Ship);
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(add);

		return headerLayout;
	}

	public void initEvent() {
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		// 添加
		add.addClickListener(e -> {
			Window window = (Window) context.getBean(CreateShipWindow.class, QueryShipSheetImpl.this);
			UI.getCurrent().addWindow(window);
		});

		// 搜索框的值改变事件
		searchText.addTextChangeListener(new TextChangeListener() {

			@Override
			public void textChange(TextChangeEvent event) {
				String str = event.getText();
				queryShipPresenter.queryByCondition(str);
			}
		});
	}

	@Override
	public void setShipList(List<Object[]> shipList) {
		grid.removeAllComponents();
		for (Object[] objs : shipList) {
			ShipCard shipCard = new ShipCard((Ship) objs[0], (Item) objs[1], (Company) objs[2]);
			grid.addComponent(shipCard);
		}
	}

	@Override
	public void refresh() {
		search();
	}

	public void search() {
		queryShipPresenter.queryByCondition(searchText.getValue());
	}

	@Override
	public void sumbit(Ship ship) {
		refresh();
	}
}
