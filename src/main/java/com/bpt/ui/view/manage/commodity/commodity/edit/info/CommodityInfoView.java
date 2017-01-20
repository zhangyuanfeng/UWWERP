package com.bpt.ui.view.manage.commodity.commodity.edit.info;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.ui.component.BPTPanel;
import com.bpt.ui.view.manage.commodity.commodity.edit.EditCommodityViewImpl;
import com.bpt.ui.view.manage.commodity.commodity.edit.typical.SaveOrUpdateTypicalValueWindow;
import com.bpt.ui.view.manage.commodity.commodity.edit.typical.SaveTypicalValuePresenter;
import com.bpt.ui.view.manage.commodity.commodity.query.QueryCommodityViewImpl;
import com.bpt.util.StringUtils;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = CommodityInfoView.COMMODITY_INFO_VIEW)
public class CommodityInfoView extends CustomComponent implements View {

	public final static String COMMODITY_INFO_VIEW = "commodityInfoView";

	private CommodityViewPresenter presenter;

	private ApplicationContext context;

	private Label group;
	private Label name;
	private Label shortName;
	private Label cnName;
	private Label country;
	private Label manufactory;
	private Label grade;
	private Label description;
	
	private GridLayout parytInfo;
	
	private Table typicalValueList;
	private BeanItemContainer<CommodityTypicalValue> typicalValueContainer;
	
	private Button editCommodity;
	private Button addTypicalValue;

	public CommodityInfoView(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(CommodityViewPresenter.class, this);
		initUI();
		initEvent();
	}

	private void initUI() {
		// 外层再添加一个CssLayout
		VerticalLayout outLayout = new VerticalLayout();
		outLayout.setSizeFull();
		/*-------------------------------------------------------*/
		// 地址栏
		CssLayout navigationLayout = new CssLayout();
		navigationLayout.addStyleName("crm-navigation");
		navigationLayout.setWidth("400px");
		outLayout.addComponent(navigationLayout);

		Button fistPage = new Button(DisplayConstants.commodity);
		fistPage.addStyleName("crm-navigation-link");
		navigationLayout.addComponent(fistPage);
		fistPage.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(QueryCommodityViewImpl.COMMODITY_VIEW);
		});

		Button currentPage = new Button(StringConstants.COMMODITY_INFO);
		currentPage.addStyleName("crm-navigation-link crm-navigation-link-current");
		navigationLayout.addComponent(currentPage);

		HorizontalLayout mainlayout = new HorizontalLayout();
		mainlayout.setSpacing(true);
		mainlayout.setSizeFull();
		mainlayout.addStyleName("crm-noborder crm-nobackground");
		outLayout.addComponent(mainlayout);
		outLayout.setExpandRatio(mainlayout, 1.0f);
		//左侧布局
		VerticalLayout lft = new VerticalLayout();
		lft.setSpacing(true);
		mainlayout.addComponents(lft);
		//右侧布局
		VerticalLayout rgt = new VerticalLayout();
		rgt.setSpacing(true);
		mainlayout.addComponents(rgt);
		
		// Commodity布局
		BPTPanel partyInfoLayout = buildCommodityInfo();
		//mainLayout.addComponent(partyInfoLayout,0,0);
		lft.addComponent(partyInfoLayout);
		
		// TypicalValue布局
		BPTPanel typicalValueLayout = buildTypicalValueLayout();
		//mainLayout.addComponent(shipPartyLayout,1,0);
		rgt.addComponent(typicalValueLayout);

		setSizeFull();
		setCompositionRoot(outLayout);
	}
	
	private BPTPanel buildCommodityInfo() {
		BPTPanel panel = new BPTPanel();
		panel.setHeader(StringConstants.COMMODITY_INFO);
		
		// 编辑
		editCommodity = new Button(StringConstants.EDIT_COMMODITY);
		editCommodity.setIcon(FontAwesome.EDIT);
		editCommodity.addStyleName("crm-btn crm-primary crm-btn-xs crm-pull-right");
		panel.addHeaderBtns(editCommodity);
		
		//内容
		parytInfo = new GridLayout(4, 6);
		parytInfo.addStyleName("crm-form-view");
		parytInfo.setSizeFull();
		parytInfo.setHeight("100%");
		panel.addBodyContent(parytInfo);	 
		
		Label nameLabel = new Label(StringConstants.COMMODITY_NAME+":");
		nameLabel.addStyleName("crm-control-label");
		name = new Label();
		name.addStyleName("crm-form-control");
		parytInfo.addComponent(nameLabel, 0, 0);
		parytInfo.addComponent(name, 1, 0, 3, 0);

		Label shortNameLabel = new Label(StringConstants.COMMODITY_NAME_SHORT+":");
		shortNameLabel.addStyleName("crm-control-label");
		shortName = new Label();
		shortName.addStyleName("crm-form-control");
		parytInfo.addComponent(shortNameLabel, 0, 1);
		parytInfo.addComponent(shortName, 1, 1);

		Label cnNameLabel = new Label(StringConstants.COMMODITY_NAME_CN+":");
		cnNameLabel.addStyleName("crm-control-label");
		cnName = new Label();
		cnName.addStyleName("crm-form-control");
		parytInfo.addComponent(cnNameLabel, 2, 1);
		parytInfo.addComponent(cnName, 3, 1);
		
		Label groupLabel = new Label(StringConstants.COMMODITY_GROUP+":");
		groupLabel.addStyleName("crm-control-label");
		group = new Label();
		group.addStyleName("crm-form-control");
		parytInfo.addComponent(groupLabel, 0, 2);
		parytInfo.addComponent(group, 1, 2, 3, 2);
		
		Label gradeLabel = new Label(StringConstants.COMMODITY_GRADE+":");
		gradeLabel.addStyleName("crm-control-label");
		grade = new Label();
		grade.addStyleName("crm-form-control");
		parytInfo.addComponent(gradeLabel, 0, 3);
		parytInfo.addComponent(grade, 1, 3, 3, 3);

		Label countryLabel = new Label(StringConstants.COMMODITY_COUNTRY+":");
		countryLabel.addStyleName("crm-control-label");
		country = new Label();
		country.addStyleName("crm-form-control");
		parytInfo.addComponent(countryLabel, 0, 4);
		parytInfo.addComponent(country, 1, 4);

		Label manufactoryLabel = new Label(StringConstants.COMMODITY_MANUFACTORY+":");
		manufactoryLabel.addStyleName("crm-control-label");
		manufactory = new Label();
		manufactory.addStyleName("crm-form-control");
		parytInfo.addComponent(manufactoryLabel, 2, 4);
		parytInfo.addComponent(manufactory, 3, 4);

		Label descLabel = new Label(StringConstants.COMMODITY_DESC+":");
		descLabel.addStyleName("crm-control-label");
		description = new Label();
		description.addStyleName("crm-form-control");
		parytInfo.addComponent(descLabel, 0, 5);
		parytInfo.addComponent(description, 1, 5, 3, 5);

		return panel;
	}
	
	private BPTPanel buildTypicalValueLayout() {
		BPTPanel panel = new BPTPanel();
		panel.setHeader(DisplayConstants.typicalValue);
		
		// 新增
		addTypicalValue = new Button(StringConstants.ADD);
		addTypicalValue.setIcon(FontAwesome.PLUS);
		addTypicalValue.addStyleName("crm-btn crm-dark crm-btn-xs crm-pull-right");
		panel.addHeaderBtns(addTypicalValue);

		//内容
		// 关联客户
		typicalValueList = new Table();
		typicalValueList.addStyleName("crm-table crm-table-striped crm-table-hover");
		panel.addBodyContent(typicalValueList);
		
		typicalValueList.setColumnHeader("id", "ID");
		typicalValueList.setColumnHeader("commodity", StringConstants.TYPICALVALUE_COMMODITY);
		typicalValueList.setColumnHeader("priceComponent", StringConstants.TYPICALVALUE_PARAMETERCODE);
		typicalValueList.setColumnHeader("standardValue", StringConstants.TYPICALVALUE_STANDARDVALUE);
		typicalValueList.setColumnHeader("operation", StringConstants.OPERATION);

		typicalValueList.addGeneratedColumn("commodity", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CommodityTypicalValue typicalValue = (CommodityTypicalValue) itemId;
				return new Label(typicalValue.getCommodity().getName());
			}
		});
		
		typicalValueList.addGeneratedColumn("priceComponent", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CommodityTypicalValue typicalValue = (CommodityTypicalValue) itemId;
				return new Label(typicalValue.getPriceComponent().getComponentCode());
			}
		});
		
		typicalValueList.addGeneratedColumn("standardValue", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CommodityTypicalValue typicalValue = (CommodityTypicalValue) itemId;
				return new Label(typicalValue.getStandardValue().toString());
			}
		});
		
		// 编辑、删除
		typicalValueList.addGeneratedColumn("operation", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CommodityTypicalValue typicalValue = (CommodityTypicalValue) itemId;

				Button editButton = new Button(FontAwesome.PENCIL);
				editButton.addClickListener(e -> {
					SaveOrUpdateTypicalValueWindow typicalValueWindow = new SaveOrUpdateTypicalValueWindow();
					SaveTypicalValuePresenter typicalValuePresenter = context.getBean(SaveTypicalValuePresenter.class, typicalValueWindow);
					
					typicalValuePresenter.open(typicalValue);
					
					UI.getCurrent().addWindow(typicalValueWindow);
				});

				Button deleteButton = new Button(FontAwesome.TRASH_O);
				deleteButton.addClickListener(e -> {
					presenter.deleteTypicalValue(typicalValue);
				});
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				operationLayout.addComponents(editButton, deleteButton);
				return operationLayout;
			}
		});
		
		List<String> visibleColumns = new ArrayList<String>();
		visibleColumns.add("priceComponent");
		visibleColumns.add("standardValue");
		visibleColumns.add("operation");
		
		typicalValueList.setVisibleColumns(visibleColumns.toArray());

		typicalValueList.setPageLength(8);
		typicalValueList.setWidth("100%");
		typicalValueContainer = new BeanItemContainer<CommodityTypicalValue>(CommodityTypicalValue.class);
		typicalValueList.setContainerDataSource(typicalValueContainer);

		return panel;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public void initCommodityInfo(Commodity commodity) {
		if (commodity.getName() != null)
			name.setValue(commodity.getName());
		
		if (commodity.getGroup() != null && !StringUtils.isTrimEmpty(commodity.getGroup().getName()))
			group.setValue(commodity.getGroup().getName());
		else
			group.setValue("");
		
		if (!StringUtils.isTrimEmpty(commodity.getShortName()))
			shortName.setValue(commodity.getShortName());
		else
			shortName.setValue("");
		
		if (!StringUtils.isTrimEmpty(commodity.getCnName()))
			cnName.setValue(commodity.getCnName());
		else
			cnName.setValue("");

		if (commodity.getCountry() != null && !StringUtils.isTrimEmpty(commodity.getCountry().getName()))
			country.setValue(commodity.getCountry().getName());
		else
			country.setValue("");
		
		if (commodity.getManufactory()!= null && !StringUtils.isTrimEmpty(commodity.getManufactory().getCompanyName()))
			manufactory.setValue(commodity.getManufactory().getCompanyName());
		else
			manufactory.setValue("");
		
		if (!StringUtils.isTrimEmpty(commodity.getGrade()))
			grade.setValue(commodity.getGrade());
		else
			grade.setValue("");
		
		if (!StringUtils.isTrimEmpty(commodity.getDescription()))
			description.setValue(commodity.getDescription());
		else
			description.setValue("");
	}

	public void initTypicalValueList(List<CommodityTypicalValue> typicalValueList) {
		typicalValueContainer.removeAllItems();
		typicalValueContainer.addAll(typicalValueList);

	}
	private void initEvent() {
		// 打开新增关联客户子窗体
		addTypicalValue.addClickListener(new ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				SaveOrUpdateTypicalValueWindow typicalValueWindow = new SaveOrUpdateTypicalValueWindow();
				SaveTypicalValuePresenter typicalValuePresenter = context.getBean(SaveTypicalValuePresenter.class, typicalValueWindow);
				
				CommodityTypicalValue typicalValue = new CommodityTypicalValue();
				typicalValue.setCommodity(presenter.getCommodity());
				
				typicalValuePresenter.open(typicalValue);
				UI.getCurrent().addWindow(typicalValueWindow);
			}
		});

		editCommodity.addClickListener(e -> {
			EditCommodityViewImpl window = context.getBean(EditCommodityViewImpl.class);
			window.getPresenter().initCommodity(presenter.getCommodity().getId());
			UI.getCurrent().addWindow(window);
		});
	}

	public CommodityViewPresenter getPresenter() {
		return presenter;
	}
}
