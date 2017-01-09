package com.bpt.ui.view.company.create;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.ui.component.CustomComboBox;
import com.bpt.ui.component.CustomTextField;
import com.bpt.ui.view.company.query.QueryCompanyViewImpl;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class CreateCompanyWindowImpl extends Window implements CreateCompanyWindow {

	private BeanItemContainer<Item> companyTypeContainer;
	
	private Button submit;
	
	private CustomTextField companyCode;
	private CustomTextField companyName;
	private CustomTextField companyNameCn;
	
	private CustomComboBox companyTypeComboBox;

	private GridLayout grid;

	private CreateCompanyWindowPresenterImpl presenter;

	public CreateCompanyWindowImpl() {
		initUI();
		initEvent();

	}

	public void initUI() {
		setCaption(StringConstants.ADD);
		center();
		setModal(true);

		// 总布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		//放置客户与主要联系人的信息布局
		VerticalLayout replacePanel = buildPanel();
		mainLayout.addComponent(replacePanel);

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("200px");
		submit.addStyleName("crm-btn crm-primary");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	//用于放置客户与主要联系人的信息布局
	public VerticalLayout buildPanel() {
		
	   //替代panel并使垂直布局具有滚动条的效果，
		VerticalLayout replacePanel = new VerticalLayout();
		replacePanel.setWidth("620px");
		replacePanel.addStyleName("vertical-layout-scroll-hight");

		HorizontalLayout infoLayout = new HorizontalLayout();
		infoLayout.setSpacing(true);
		replacePanel.addComponent(infoLayout);
		
		// 客户信息布局
		VerticalLayout maincontent = buildParty();
		infoLayout.addComponent(maincontent);

		return replacePanel;
	}

	// 客户信息
	public VerticalLayout buildParty() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("380px");
		mainLayout.setSpacing(true);
		mainLayout.addComponent(new Label(StringConstants.PARTY_INFO));
		//客户信息的GridLayout
		grid = buildPartyGrid();
		mainLayout.addComponent(grid);
		// 表格布局
		return mainLayout;
	}

	// 放置客户信息的GridLayout
	public GridLayout buildPartyGrid() {
		
		grid = new GridLayout(2, 5);
		grid.setWidth("100%");
		
		companyCode = new CustomTextField("*" + StringConstants.PARTY_NAME);
		companyName = new CustomTextField("*" + StringConstants.PARTY_NAME);
		companyNameCn = new CustomTextField("*" + StringConstants.PARTY_NAME);

		// 类型
		companyTypeComboBox = new CustomComboBox("*" + StringConstants.PARTY_TYPE);
		companyTypeContainer = new BeanItemContainer<Item>(Item.class);
		companyTypeComboBox.getField().setContainerDataSource(companyTypeContainer);
		companyTypeComboBox.getField().setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyTypeComboBox.getField().setItemCaptionPropertyId("name");
		companyTypeComboBox.getField().setNullSelectionItemId("");

		grid.addComponent(companyCode, 0, 0); 
		grid.addComponent(companyName, 0, 1);
		grid.addComponent(companyNameCn, 0, 2);
		grid.addComponent(companyTypeComboBox, 0, 3); 
		
		return grid;
	}
	
	private void initEvent() {
		// 提交
		submit.addClickListener(e -> {

			if (!submitBefore()) {
				return;
			}

			Company company = presenter.getCompany();
			
			company.setCompanyCode(companyCode.getField().getValue());
			company.setCompanyName(companyName.getField().getValue());
			company.setCompanyNameCn(companyNameCn.getField().getValue());
			
			Item item = (Item) companyTypeComboBox.getField().getValue();
			company.setCompanyTypeId(item.getId().intValue());

			presenter.newCompany(company);

		});

	}

	public void submitAfter() {
		close();
		QueryCompanyViewImpl companyView = (QueryCompanyViewImpl) UI.getCurrent().getNavigator().getCurrentView();
		companyView.buttonSearch();
	}

	public void setPresenter(CreateCompanyWindowPresenterImpl presenter) {
		this.presenter = presenter;
		presenter.initNewCompanyWindow();
	}


	/**
	 * 初始化客户类型
	 * 
	 * @param companyTypeList
	 */
	public void initCompanyTypeComboBox(List<Item> companyTypeList) {
		companyTypeContainer.removeAllItems();
		companyTypeContainer.addAll(companyTypeList);
	};

	public void showError(String info) {
		Notification.show(info);
	}

	public void submitEnable() {
		submit.setEnabled(true);
	}

	//提交前的判断
	public boolean submitBefore() {
		boolean flag = true;
		if (companyName.getField().getValue().isEmpty()) {
			companyName.getInfo().setValue(StringConstants.PARTY_NAME_CANNOT_BE_NULL);
			companyName.addStyleName("crm-form-group error");
			flag= false;
		}else{
			if (presenter.countByCompanyName(companyName.getField().getValue()) > 0) {
				companyName.getInfo().setValue(StringConstants.PARTY_NAME_ALREADY_EXISTS);
				flag= false;
			}else{			
				companyName.getInfo().setValue("");
				companyName.removeStyleName("crm-form-group error");
			    //"crm-form-control"
			}
		}		
		if (companyTypeComboBox.getField().getValue() == null) {
			companyTypeComboBox.getInfo().setValue(StringConstants.PARTY_NATURE_CANNOT_BE_NULL);
			companyTypeComboBox.addStyleName("crm-form-group error");
			flag= false;
		}else{
			companyTypeComboBox.getInfo().setValue("");
			companyTypeComboBox.removeStyleName("crm-form-group error");
		}
		
		return flag;
	}
}
