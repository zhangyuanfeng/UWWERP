package com.bpt.ui.view.manage.pricetemplate.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.PriceTemplate;
import com.bpt.ui.view.manage.pricetemplate.PriceTemplateRefresh;
import com.bpt.ui.view.manage.pricetemplate.create.CreatePriceTemplateWindowImpl;
import com.bpt.ui.view.manage.pricetemplate.edit.EditPriceTemplateViewImpl;
import com.vaadin.data.util.BeanItemContainer;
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
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.themes.ValoTheme;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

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
		setCaption("Price Template");
		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.setSizeFull();
		setCompositionRoot(mainlayout);
		
		GridLayout operationLayout = new GridLayout(2, 1);
		operationLayout.setWidth("100%");
		operationLayout.setHeight("80px");
		mainlayout.addComponent(operationLayout);

		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("templateName/priceType/componentName/componentDetail");
		searchText.setWidth("100%");
		searchText.addStyleName("crm-form-control");
		// 文本框回车查询
		searchText.addValueChangeListener(e->search());
		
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
		operationLayout.addComponent(btnLayout, 1, 0);
		operationLayout.setComponentAlignment(btnLayout, Alignment.MIDDLE_RIGHT);
		
		add = new Button("Add Price Template");
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("crm-btn crm-dark");

		btnLayout.addComponent(add);
		btnLayout.setComponentAlignment(add, Alignment.MIDDLE_RIGHT);

		Panel panel = new Panel();
		panel.setSizeFull();
		panel.addStyleName("crm-box-block crm-noborder crm-p-0");
		mainlayout.addComponent(panel);
		mainlayout.setExpandRatio(panel, 1.0f);
		
		table=new Table();
		table.addStyleName("erp-table erp-table-striped");
		panel.setContent(table);
		priceTemplateContainer=new BeanItemContainer<PriceTemplate>(PriceTemplate.class);
		table.setContainerDataSource(priceTemplateContainer);
		table.setColumnHeader("templateName","Template Name");
		table.setColumnHeader("priceType","Price Type");
		table.setColumnHeader("componentName","Component Name");
		table.setColumnHeader("componentDetail","Component Detail");
		table.setColumnHeader("uomType","Uom Type");
		table.setColumnHeader("precision","Precision");
		table.setColumnHeader("action","Action");
		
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
				Button editButton = new Button("Edit");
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
