package com.bpt.ui.view.manage.place.place.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Place;
import com.bpt.ui.view.manage.place.PlaceRefresh;
import com.bpt.ui.view.manage.place.place.create.CreatePlaceWindow;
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
public class QueryPlaceSheetImpl extends CustomComponent implements QueryPlaceSheet, PlaceRefresh {

	private QueryPlacePresenter queryPlacePresenter;
	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	private Button searchBtn;
	private Button add;

	public QueryPlaceSheetImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.queryPlacePresenter = context.getBean(QueryPlacePresenter.class, this);
		init();
	}

	private void init() {
		setCaption(DisplayConstants.place);

		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.setSizeFull();

		GridLayout operationLayout = new GridLayout(2, 1);
		operationLayout.setWidth("100%");
		operationLayout.setHeight("80px");
		mainlayout.addComponent(operationLayout);

		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("city/province/country/description");
		searchText.setWidth("100%");
		searchText.addStyleName("crm-form-control");
		// 文本框回车查询
		searchText.addValueChangeListener(e -> search());
		
		searchBtn = new Button(FontAwesome.SEARCH);
		searchBtn.addStyleName("crm-input-addon");
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		
		CssLayout grouplayout = new CssLayout(searchText, searchBtn);
		grouplayout.setWidth("500px");
		grouplayout.setStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		grouplayout.addStyleName("crm-input-group");
		operationLayout.addComponent(grouplayout, 0, 0);
		operationLayout.setComponentAlignment(grouplayout, Alignment.MIDDLE_LEFT);

		// 添加
		HorizontalLayout btnLayout = new HorizontalLayout();
		operationLayout.setWidth("100%");
		operationLayout.addComponent(btnLayout, 1, 0);
		operationLayout.setComponentAlignment(btnLayout, Alignment.MIDDLE_RIGHT);

		add = new Button("Add Place");
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("crm-btn crm-dark");
		btnLayout.addComponent(add);
		add.addClickListener(e -> {
			Window window = (Window) context.getBean(CreatePlaceWindow.class);
			UI.getCurrent().addWindow(window);
		});

		// 下方卡片布局
		Panel panel = new Panel();
		panel.setSizeFull();
		panel.addStyleName("crm-box-block crm-noborder crm-p-0");
		
		grid = new GridLayout(3, 1);
		grid.setWidth("100%");
		grid.setPrimaryStyleName("crm-gridLayout");
		
		panel.setContent(grid);

		mainlayout.addComponent(panel);
		mainlayout.setExpandRatio(panel, 1.0f);
		
		setCompositionRoot(mainlayout);
		initEvent();
	}
	
	public void initEvent() {
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		// 添加
		add.addClickListener(e -> {			
			Window window = (Window) context.getBean(CreatePlaceWindow.class);
			UI.getCurrent().addWindow(window);
		});

		// 搜索框的值改变事件
		searchText.addTextChangeListener( new TextChangeListener() {
			
			@Override
			public void textChange(TextChangeEvent event) {
				String str = event.getText();
				queryPlacePresenter.queryByCondition(str);
			}
		});
	}
	
	@Override
	public void setPlaceList(List<Place> placeList) {
		grid.removeAllComponents();
		for (Place place : placeList) {
			PlaceCard PlaceCard = new PlaceCard(place);
			grid.addComponent(PlaceCard);
		}
	}

	@Override
	public void refresh() {
		search();
	}

	public void search() {
		queryPlacePresenter.queryByCondition(searchText.getValue());
	}
}
