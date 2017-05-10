package com.bpt.ui.view.manage.commodity.commodity.edit.info;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.commodity.CommodityManageView;
import com.bpt.ui.view.manage.commodity.commodity.edit.EditCommodityViewImpl;
import com.bpt.ui.view.manage.commodity.commodity.edit.typical.SaveOrUpdateTypicalValueWindow;
import com.bpt.ui.view.manage.commodity.commodity.edit.typical.SaveTypicalValuePresenter;
import com.bpt.util.StringUtils;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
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
public class CommodityInfoView extends CustomComponent implements BaseView {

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
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		/*-------------------------------------------------------*/

		//information
		ERPPanel lft = buildCommodityInfo();
		mainLayout.addComponents(lft);
		mainLayout.setExpandRatio(lft, .4f);
		
		//typical value
		VerticalLayout rgt = buildTypicalValueLayout();
		mainLayout.addComponents(rgt);
		mainLayout.setExpandRatio(rgt, .5f);

		
		
	}
	
	private ERPPanel buildCommodityInfo() {
		ERPPanel panel = new ERPPanel();
		panel.setHeader(StringConstants.COMMODITY_INFO);
		
		// 编辑
		editCommodity = new Button(StringConstants.EDIT_COMMODITY);
		editCommodity.setIcon(FontAwesome.EDIT);
		editCommodity.addStyleName("erp-btn erp-primary");
		panel.addHeaderComponents(editCommodity);
		
		//内容
		parytInfo = new GridLayout(4, 6);
		parytInfo.addStyleName("erp-form-view");
		parytInfo.setSizeFull();
		panel.addBodyContent(parytInfo);	 
		
		Label nameLabel = new Label(StringConstants.COMMODITY_NAME+":");
		nameLabel.addStyleName("erp-control-label");
		name = new Label();
		name.addStyleName("erp-form-control");
		parytInfo.addComponent(nameLabel, 0, 0);
		parytInfo.addComponent(name, 1, 0, 3, 0);

		Label shortNameLabel = new Label(StringConstants.COMMODITY_NAME_SHORT+":");
		shortNameLabel.addStyleName("erp-control-label");
		shortName = new Label();
		shortName.addStyleName("erp-form-control");
		parytInfo.addComponent(shortNameLabel, 0, 1);
		parytInfo.addComponent(shortName, 1, 1);

		Label cnNameLabel = new Label(StringConstants.COMMODITY_NAME_CN+":");
		cnNameLabel.addStyleName("erp-control-label");
		cnName = new Label();
		cnName.addStyleName("erp-form-control");
		parytInfo.addComponent(cnNameLabel, 2, 1);
		parytInfo.addComponent(cnName, 3, 1);
		
		Label groupLabel = new Label(StringConstants.COMMODITY_GROUP+":");
		groupLabel.addStyleName("erp-control-label");
		group = new Label();
		group.addStyleName("erp-form-control");
		parytInfo.addComponent(groupLabel, 0, 2);
		parytInfo.addComponent(group, 1, 2, 3, 2);
		
		Label gradeLabel = new Label(StringConstants.COMMODITY_GRADE+":");
		gradeLabel.addStyleName("erp-control-label");
		grade = new Label();
		grade.addStyleName("erp-form-control");
		parytInfo.addComponent(gradeLabel, 0, 3);
		parytInfo.addComponent(grade, 1, 3, 3, 3);

		Label countryLabel = new Label(StringConstants.COMMODITY_COUNTRY+":");
		countryLabel.addStyleName("erp-control-label");
		country = new Label();
		country.addStyleName("erp-form-control");
		parytInfo.addComponent(countryLabel, 0, 4);
		parytInfo.addComponent(country, 1, 4);

		Label manufactoryLabel = new Label(StringConstants.COMMODITY_MANUFACTORY+":");
		manufactoryLabel.addStyleName("erp-control-label");
		manufactory = new Label();
		manufactory.addStyleName("erp-form-control");
		parytInfo.addComponent(manufactoryLabel, 2, 4);
		parytInfo.addComponent(manufactory, 3, 4);

		Label descLabel = new Label(StringConstants.COMMODITY_DESC+":");
		descLabel.addStyleName("erp-control-label");
		description = new Label();
		description.addStyleName("erp-form-control");
		parytInfo.addComponent(descLabel, 0, 5);
		parytInfo.addComponent(description, 1, 5, 3, 5);

		return panel;
	}
	
	private VerticalLayout buildTypicalValueLayout() {
		VerticalLayout panel = new VerticalLayout();
		
		HorizontalLayout toolbar = new HorizontalLayout();
		toolbar.addStyleName("erp-mb-10");
		toolbar.setWidth("100%");
		panel.addComponent(toolbar);
		//标题
		Label title = new Label(DisplayConstants.typicalValue);
		title.addStyleName("erp-pull-left");
		toolbar.addComponent(title);
		// 新增
		addTypicalValue = new Button(StringConstants.ADD);
		addTypicalValue.setIcon(FontAwesome.PLUS);
		addTypicalValue.addStyleName("erp-btn erp-primary erp-pull-right");
		toolbar.addComponent(addTypicalValue);
		
		// 内容
		// 关联客户
		typicalValueList = new Table();
		typicalValueList.addStyleName("erp-table erp-table-striped");
		panel.addComponent(typicalValueList);
		
		typicalValueList.setColumnHeader("id", StringConstants.Id);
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
				// table的删除按钮
				deleteButton.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteTypicalValueMessageBox(typicalValue));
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
	public MessageBox buildDeleteTypicalValueMessageBox(CommodityTypicalValue typicalValue){
		// TypicalValue删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e ->{
			box.close();
			// 删除
			presenter.deleteTypicalValue(typicalValue);
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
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

	@Override
	public String getPathName() {
		return StringConstants.Commodity_details;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.TRAIN;
	}

	@Override
	public String getViewName() {
		return COMMODITY_INFO_VIEW;
	}

	@Override
	public String getParentViewName() {
		return CommodityManageView.COMMODITY_MANAGE_VIEW;
	}
}
