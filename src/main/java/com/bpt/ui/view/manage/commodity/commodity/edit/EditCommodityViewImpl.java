package com.bpt.ui.view.manage.commodity.commodity.edit;

import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Country;
import com.bpt.entity.Item;
import com.bpt.ui.component.CustomComboBox;
import com.bpt.ui.component.CustomTextField;
import com.bpt.ui.view.manage.commodity.commodity.edit.info.CommodityInfoView;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Notification;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditCommodityViewImpl extends Window implements EditCommodityView {

	private CustomComboBox groupComboBox;
	private BeanItemContainer<Item> groupContainer;
	private CustomTextField name;
	private CustomTextField shortName;
	private CustomTextField cnName;
	private CustomComboBox countryComboBox;
	private BeanItemContainer<Country> countryContainer;
	private CustomComboBox manufactoryComboBox;
	private BeanItemContainer<Company> manufactoryContainer;
	private CustomTextField grade;
	private CustomTextField description;
	
	private Button submit;
	
	private GridLayout grid;

	private EditCommodityPresenter presenter;
	
	public EditCommodityViewImpl(ApplicationContext context) {
		initUI();
		initEvent();
		this.presenter = context.getBean(EditCommodityPresenter.class, this);
		presenter.initUI();
	}

	private void initUI() {
		setCaption(StringConstants.EDIT_COMMODITY);
		center();
		setModal(true);

		// 总布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		// 替代panel并使垂直布局具有滚动条的效果，
		VerticalLayout replacePanel = buildPanel();
		mainLayout.addComponent(replacePanel);

		//保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("200px");		
		submit.addStyleName("crm-btn crm-primary");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	}
	//放置一个垂直布局，代替Panel，使具有滚动条的效果
	public  VerticalLayout buildPanel(){
		VerticalLayout replacePanel = new VerticalLayout();
		replacePanel.setWidth("400px");
		replacePanel.addStyleName("vertical-layout-scroll-hight");
		//用于放置GridLayout的布局
		VerticalLayout replacePanelItem = buildInfo();
		replacePanel.addComponent(replacePanelItem);		

		return replacePanel;
	}

	//放置表格的布局
	public VerticalLayout buildInfo(){		
		VerticalLayout replacePanelItem = new VerticalLayout();
		replacePanelItem.setWidth("100%");
		// 表格布局
		grid = buildGrid();
		replacePanelItem.addComponent(grid);

		return replacePanelItem;		
	}

	public GridLayout buildGrid(){	
		// 表格布局
		grid = new GridLayout(2, 6);
		grid.setWidth("100%");

		name = new CustomTextField("*"+StringConstants.COMMODITY_NAME);

		shortName = new CustomTextField("*"+StringConstants.COMMODITY_NAME_SHORT);
		
		cnName = new CustomTextField(StringConstants.COMMODITY_NAME_CN);
		
		groupComboBox = new CustomComboBox(StringConstants.COMMODITY_GROUP);
		groupContainer = new BeanItemContainer<Item>(Item.class);
		groupComboBox.getField().setContainerDataSource(groupContainer);
		groupComboBox.getField().setItemCaptionMode(ItemCaptionMode.PROPERTY);
		groupComboBox.getField().setItemCaptionPropertyId("name");
		groupComboBox.getField().setNullSelectionItemId("");
		
		grade = new CustomTextField(StringConstants.COMMODITY_GRADE);
		
		countryComboBox = new CustomComboBox(StringConstants.COMMODITY_COUNTRY);
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.getField().setContainerDataSource(countryContainer);
		countryComboBox.getField().setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.getField().setItemCaptionPropertyId("name");
		countryComboBox.getField().setNullSelectionItemId("");
		
		manufactoryComboBox = new CustomComboBox(StringConstants.COMMODITY_MANUFACTORY);
		manufactoryContainer = new BeanItemContainer<Company>(Company.class);
		manufactoryComboBox.getField().setContainerDataSource(manufactoryContainer);
		manufactoryComboBox.getField().setItemCaptionMode(ItemCaptionMode.PROPERTY);
		manufactoryComboBox.getField().setItemCaptionPropertyId("companyName");
		manufactoryComboBox.getField().setNullSelectionItemId("");

		description = new CustomTextField(StringConstants.COMMODITY_DESC);

		grid.addComponent(name, 0, 0, 1, 0);
		grid.addComponent(shortName,0,1);
		grid.addComponent(cnName, 1, 1);
		grid.addComponent(groupComboBox, 0, 2, 1, 2);
		grid.addComponent(grade, 0, 3, 1, 3); 
		grid.addComponent(countryComboBox, 0, 4);
		grid.addComponent(manufactoryComboBox, 1, 4);
		grid.addComponent(description, 0, 5, 1, 5); 

		return grid;		
	}

	@Override
	public void initCommodity(Commodity commodity) {
		if (commodity.getName() != null)
			name.getField().setValue(commodity.getName());
		else 
			name.getField().clear();
		
		if (commodity.getGroup() != null)
			groupComboBox.getField().setValue(commodity.getGroup());
		else
			groupComboBox.getField().clear();
		
		if (!StringUtils.isTrimEmpty(commodity.getShortName()))
			shortName.getField().setValue(commodity.getShortName());
		else
			shortName.getField().clear();
		
		if (!StringUtils.isTrimEmpty(commodity.getCnName()))
			cnName.getField().setValue(commodity.getCnName());
		else
			cnName.getField().clear();

		if (commodity.getCountry() != null)
			countryComboBox.getField().setValue(commodity.getCountry());
		else
			countryComboBox.getField().clear();
		
		if (commodity.getManufactory()!= null)
			manufactoryComboBox.getField().setValue(commodity.getManufactory());
		else
			manufactoryComboBox.getField().clear();
		
		if (!StringUtils.isTrimEmpty(commodity.getGrade()))
			grade.getField().setValue(commodity.getGrade());
		else
			grade.getField().clear();
		
		if (!StringUtils.isTrimEmpty(commodity.getDescription()))
			description.getField().setValue(commodity.getDescription());
		else
			description.getField().clear();
	}

	private void initEvent() {
		// 提交
		submit.addClickListener(e -> {
			if(!submitBefore()){
				return;				
			}
			Commodity commodity = presenter.getCommodity();
			commodity.setName(name.getField().getValue());
			commodity.setShortName(shortName.getField().getValue());
			commodity.setCnName(cnName.getField().getValue());
			commodity.setGroup((Item) groupComboBox.getField().getValue());
			commodity.setCountry((Country) countryComboBox.getField().getValue());
			commodity.setManufactory((Company) manufactoryComboBox.getField().getValue());
			commodity.setGrade(grade.getField().getValue());
			commodity.setDescription(description.getField().getValue());

			presenter.save();

		});

	}

	public void submitAfter() {
		close();
		// 更新详情界面
		CommodityInfoView view = (CommodityInfoView) UI.getCurrent().getNavigator().getCurrentView();
		view.getPresenter().updateCommodity();
	}

	public void initGroupComboBox(List<Item> groupList) {
		groupContainer.removeAllItems();
		groupContainer.addAll(groupList);
	}

	public void initCountryComboBox(List<Country> countryList) {
		countryContainer.removeAllItems();
		countryContainer.addAll(countryList);
	}
	
	public void initManufactoryComboBox(List<Company> manufactoryList) {
		manufactoryContainer.removeAllItems();
		manufactoryContainer.addAll(manufactoryList);
	}

	@Override
	public void showInfo(String info) {
		Notification.show(info);
	}

	@Override
	public EditCommodityPresenter getPresenter() {
		return presenter;
	}

	//提交前的判断
	public boolean submitBefore(){
		boolean flag=true;
		if (name.getField().getValue().isEmpty()) {
			name.getInfo().setValue(StringConstants.COMMODITY_NAME_CANNOT_BE_NULL);
			name.getField().addStyleName("crm-form-group error");
			flag= false;
		}else{
			Commodity party = presenter.getCommodity();
			Commodity tmp = presenter.findByCommodity(name.getField().getValue());
			if (tmp!= null && tmp.getId().longValue() != party.getId().longValue()) {
				name.getInfo().setValue(StringConstants.COMMODITY_NAME_ALREADY_EXISTS);
				flag= false;
			}else{			
				name.getInfo().setValue("");
				name.getField().removeStyleName("crm-form-group error");
			}
		}
		
		if (shortName.getField().getValue().isEmpty()) {
			shortName.getInfo().setValue(StringConstants.COMMODITY_NAME_SHORT_CANNOT_BE_NULL);
			shortName.getField().addStyleName("crm-form-group error");
			flag= false;
		}else{
			shortName.getInfo().setValue("");
			shortName.getField().removeStyleName("crm-form-group error");
		}
		
		return flag;		
	}
}
