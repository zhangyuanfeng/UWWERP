package com.bpt.ui.view.manage.place.country.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Country;
import com.bpt.ui.view.manage.place.PlaceRefresh;
import com.bpt.ui.view.manage.place.country.create.CreateCountryWindow;
import com.constant.DisplayConstants;
import com.vaadin.event.FieldEvents.TextChangeEvent;
import com.vaadin.event.FieldEvents.TextChangeListener;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@Component
@UIScope
public class QueryCountrySheetImpl extends CustomComponent implements QueryCountrySheet, PlaceRefresh {

	private QueryCountryPresenter presenter;
	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	private Button searchBtn;
	private Button add;

	public QueryCountrySheetImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.presenter = context.getBean(QueryCountryPresenter.class, this);
		init();
	}

	private void init() {
		setCaption(DisplayConstants.country);

		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.setSizeFull();

		GridLayout operationLayout = new GridLayout(2, 1);
		operationLayout.setWidth("100%");
		operationLayout.setHeight("80px");
		mainlayout.addComponent(operationLayout);
		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("country/code/description");
		searchText.setWidth("100%");
		searchText.addStyleName("crm-form-control");

		searchBtn = new Button(FontAwesome.SEARCH);
		searchBtn.addStyleName("crm-input-addon");

		CssLayout grouplayout = new CssLayout(searchText, searchBtn);
		grouplayout.setWidth("500px");
		grouplayout.setStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		grouplayout.addStyleName("crm-input-group");
		operationLayout.addComponent(grouplayout, 0, 0);
		operationLayout.setComponentAlignment(grouplayout, Alignment.MIDDLE_LEFT);
		// 添加
		HorizontalLayout btnLayout = new HorizontalLayout();
		operationLayout.setWidth("100%");
		operationLayout.addComponent(btnLayout,1, 0);
		operationLayout.setComponentAlignment(btnLayout, Alignment.MIDDLE_RIGHT);

		add = new Button("Add Country");
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("crm-btn crm-dark");
		btnLayout.addComponent(add);
		btnLayout.setComponentAlignment(add, Alignment.MIDDLE_RIGHT);

		Panel panel = new Panel();
		panel.setSizeFull();
		panel.addStyleName("crm-box-block crm-noborder crm-p-0");

		grid = new GridLayout(3, 1);
		grid.setWidth("100%");
		grid.setPrimaryStyleName("crm-gridLayout");

		panel.setContent(grid);

		// 下方显示卡片布局
		mainlayout.addComponent(panel);
		mainlayout.setExpandRatio(panel, 1.0f);

		setSizeFull();
		setCompositionRoot(mainlayout);
		initEvent();
	}

	public void initEvent() {
		// 文本框回车查询
		searchText.addValueChangeListener(e -> search());
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		add.addClickListener(e -> {
			Window window = (Window) context.getBean(CreateCountryWindow.class);
			UI.getCurrent().addWindow(window);
		});

		// 搜索框的值改变事件
		searchText.addTextChangeListener( new TextChangeListener() {

			@Override
			public void textChange(TextChangeEvent event) {
				String str = event.getText();
				presenter.queryByCondition(str);
			}
		});
	}
	@Override
	public void setCountryList(List<Country> countryList) {
		grid.removeAllComponents();
		for (Country country : countryList) {
			CountryCard countryCard = new CountryCard(country);
			grid.addComponent(countryCard);
		}

	}

	@Override
	public void refresh() {
		search();
	}

	public void search() {
		presenter.queryByCondition(searchText.getValue());
	}
}
