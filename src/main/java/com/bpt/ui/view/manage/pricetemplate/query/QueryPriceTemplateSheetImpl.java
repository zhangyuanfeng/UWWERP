package com.bpt.ui.view.manage.pricetemplate.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.PriceTemplate;
import com.bpt.ui.view.manage.pricetemplate.PriceTemplateRefresh;
import com.bpt.ui.view.manage.pricetemplate.create.CreatePriceTemplateWindowImpl;
import com.bpt.ui.view.manage.pricetemplate.edit.EditPriceTemplateViewImpl;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.event.FieldEvents.TextChangeEvent;
import com.vaadin.v7.event.FieldEvents.TextChangeListener;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class QueryPriceTemplateSheetImpl extends CustomComponent implements QueryPriceTemplateSheet,PriceTemplateRefresh{
	
	private QueryPriceTemplatePresenterImpl presenter;
	private ApplicationContext context;
	private TextField searchText;
	private Button searchBtn;
	private Button add;
	private Table table;
	private BeanItemContainer<PriceTemplate>  priceTemplateContainer;
	private CreatePriceTemplateWindowImpl createPriceTemplateWindowImpl;
	
	public QueryPriceTemplateSheetImpl(@Autowired ApplicationContext context){
		this.context = context;
		presenter=context.getBean(QueryPriceTemplatePresenterImpl.class,this);
		
		initUI();
		initEvent();		
	}
	
	private void initUI(){
		setCaption(StringConstants.Price_Template);
		setSizeFull();
		
		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.addStyleName("erp-box-block");
		mainlayout.setSizeFull();
		setCompositionRoot(mainlayout);

		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		mainlayout.addComponent(headerLayout);
		
		
		table=new Table();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		mainlayout.addComponent(table);
		mainlayout.setExpandRatio(table, 1f);
		
		priceTemplateContainer=new BeanItemContainer<PriceTemplate>(PriceTemplate.class);
		table.setContainerDataSource(priceTemplateContainer);
		table.setColumnHeader("templateName",StringConstants.TEMPLATE_NAME);
		table.setColumnHeader("priceType",StringConstants.PRICE_TYPE);
		table.setColumnHeader("componentName",StringConstants.COMPONENT_NAME);
		table.setColumnHeader("componentDetail",StringConstants.COMPONENT_DETAIL);
		table.setColumnHeader("uomType",StringConstants.UOM_TYPE);
		table.setColumnHeader("precision",StringConstants.PRECISION);
		table.setColumnHeader("action",StringConstants.ACTION);
		
		table.addGeneratedColumn("templateName", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate=(PriceTemplate) itemId;
				return new Label(priceTemplate.getTemplateName());
			}
		});
		
		table.addGeneratedColumn("priceType", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate=(PriceTemplate) itemId;
				return new Label(priceTemplate.getPriceType().getName());
			}
		});
		
		
		table.addGeneratedColumn("componentName", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate=(PriceTemplate) itemId;
				return new Label(priceTemplate.getComponentName());
			}
		});

		table.addGeneratedColumn("componentDetail", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate=(PriceTemplate) itemId;
				return new Label(priceTemplate.getComponentDetail());
			}
		});

		table.addGeneratedColumn("uomType", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate=(PriceTemplate) itemId;
				if(priceTemplate.getUomType()!=null){
					return new Label(priceTemplate.getUomType().getName());	
				}else
					return new Label("");									
			}
		});

		table.addGeneratedColumn("precision", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate=(PriceTemplate) itemId;
				if(priceTemplate.getAccuracy()!=null){
				return new Label(priceTemplate.getAccuracy().toString());}
				else
				return new Label("");
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceTemplate priceTemplate=(PriceTemplate) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(StringConstants.EDIT);
				editButton.addClickListener(e->{
					UI.getCurrent().getNavigator().navigateTo(EditPriceTemplateViewImpl.EDITPRICETEMPLATE_VIEW);
					EditPriceTemplateViewImpl view = (EditPriceTemplateViewImpl) UI.getCurrent().getNavigator().getCurrentView();
					view.initId(priceTemplate.getId());

				});
				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);

				return operationLayout;
			}
		});

		table.setVisibleColumns("templateName","priceType","componentName","componentDetail","uomType","precision","action");
		
	}
	
	private CssLayout buildOptionLayout(){
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");
		
		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("templateName/priceType/componentName/componentDetail");
		searchText.setWidth("100%");
		searchText.addStyleName("erp-form-control");
		// 文本框回车查询
		searchText.addValueChangeListener(e->search());
				
		searchBtn = new Button(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-input-addon");
				
		CssLayout grouplayout = new CssLayout(searchText, searchBtn);
		grouplayout.setWidth("500px");
		grouplayout.addStyleName("erp-input-group");
		headerLayout.addComponent(grouplayout);
		
		// 添加
		add = new Button(StringConstants.ADD_PRICE_TEMPLATE);
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(add);
				
		return headerLayout;

	}
	
	@Override
	public void setPriceTemplate(List<PriceTemplate> priceTemplateList) {
		priceTemplateContainer.removeAllItems();
		priceTemplateContainer.addAll(priceTemplateList);
		
	}
	
	private void initEvent(){
		searchBtn.addClickListener(e->{
			search();
		});
		add.addClickListener(e->{
			createPriceTemplateWindowImpl = context.getBean(CreatePriceTemplateWindowImpl.class);
			UI.getCurrent().addWindow(createPriceTemplateWindowImpl);

		});
		
		searchText.addTextChangeListener(new TextChangeListener() {
			
			@Override
			public void textChange(TextChangeEvent event) {
				String str = event.getText();
				presenter.queryByCondition(str);
			}
		});

	}

	@Override
	public void refresh() {
		search();
	}

	@Override
	public void search(){
		presenter.queryByCondition(searchText.getValue());
	}
	
	public CreatePriceTemplateWindowImpl getCreatePriceTemplateWindow(){
		return createPriceTemplateWindowImpl;		
	}
	
	public void setCreatePriceTemplateWindowImpl(CreatePriceTemplateWindowImpl createPriceTemplateWindowImpl){
		this.createPriceTemplateWindowImpl=createPriceTemplateWindowImpl;
		
	}
}
