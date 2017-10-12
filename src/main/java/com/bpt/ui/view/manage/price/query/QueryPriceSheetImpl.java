package com.bpt.ui.view.manage.price.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.PriceComponentDetail;
import com.bpt.ui.view.manage.price.PriceRefresh;
import com.bpt.ui.view.manage.price.create.CreatePriceWindow;
import com.constant.StringConstants;
import com.vaadin.v7.event.FieldEvents.TextChangeEvent;
import com.vaadin.v7.event.FieldEvents.TextChangeListener;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@Component
@UIScope
public class QueryPriceSheetImpl extends CustomComponent implements QueryPriceSheet, PriceRefresh{
	
	private QueryPricePresenter presenter;
	private ApplicationContext context;
	private TextField searchText ;
	private GridLayout grid;
	private Button searchBtn;
	private Button add;

	public QueryPriceSheetImpl(@Autowired ApplicationContext context){
		this.context = context;
		this.presenter=context.getBean(QueryPricePresenter.class,this);
		
		initUI();
		
	}
	
	private void initUI(){
		setCaption("价格");
		setSizeFull();
		
		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.addStyleName("erp-box-block");
		mainlayout.setSizeFull();

		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		mainlayout.addComponent(headerLayout);
			
		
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
	
	private CssLayout buildOptionLayout(){
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");
		
		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("name/type");
		searchText.setWidth("100%");
		searchText.addStyleName("erp-form-control");
		//文本框回车查询
		searchText.addValueChangeListener(e->search());
				
		searchBtn = new Button(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-input-addon");
		//搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});

		CssLayout grouplayout = new CssLayout(searchText, searchBtn);
		grouplayout.setWidth("500px");
		grouplayout.setStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		grouplayout.addStyleName("erp-input-group");
		headerLayout.addComponent(grouplayout);
		
		// 添加
		add = new Button(StringConstants.Add_Price_Component_Detail);
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(add);

		return headerLayout;
	}
	
	public void initEvent(){
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		// 添加
		add.addClickListener(e -> {			
	   		Window window = (Window) context.getBean(CreatePriceWindow.class);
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
	
	public void search(){
		presenter.queryByCondition(searchText.getValue());
	}

	@Override
	public void setPriceList(List<PriceComponentDetail> priceComponentDetailList) {
		grid.removeAllComponents();
		for (PriceComponentDetail priceComponentDetail : priceComponentDetailList) {
		  PriceCard priceCard=new PriceCard(priceComponentDetail);
		  grid.addComponent(priceCard);
 
		}		
	}

	@Override
	public void refresh() {
		search();
		
	}

}
