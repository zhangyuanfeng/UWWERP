package com.bpt.ui.view.company.edit;

import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.ui.component.CustomTextField;
import com.bpt.ui.view.company.edit.info.CompanyInfoView;
import com.constant.StringConstants;
import com.vaadin.server.Page;
import com.vaadin.shared.Position;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditCompanyWindowImpl extends Window implements EditCompanyWindow {

	private Button submit;
	
	private CustomTextField companyCode;
//	private CustomComboBox companyTypeComboBox;
//	private BeanItemContainer<Item> companyTypeContainer;
	private Label companyType;
	private CustomTextField companyName;
	
	private CustomTextField companyNameCn;
	private CustomTextField companyAddress;
	private CustomTextField companyPhone;
	private CustomTextField companyFax;
	private CustomTextField companyEmail;

	private GridLayout grid;

	private EditCompanyWindowPresenter presenter;

	public EditCompanyWindowImpl(ApplicationContext context) {
		initUI();
		initEvent();
		this.presenter = context.getBean(EditCompanyWindowPresenter.class, this);
		presenter.initUI();
	}

	private void initUI() {
		setCaption(StringConstants.EDIT);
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
	
	public  VerticalLayout buildPanel(){
		//放置一个垂直布局，代替Panel，使具有滚动条的效果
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
		grid = new GridLayout(2, 8);
		grid.setWidth("100%");
		grid.setColumnExpandRatio(0, 4 * 1.0f);
		grid.setColumnExpandRatio(1, 1.0f);

		companyType = new Label();
		companyType.setCaption(StringConstants.COMPANY_TYPE);
		
		companyCode = new CustomTextField("*" + StringConstants.COMPANY_CODE);

/*		companyTypeComboBox = new CustomComboBox("*" + StringConstants.COMPANY_TYPE);
		companyTypeContainer = new BeanItemContainer<Item>(Item.class);
		companyTypeComboBox.getField().setContainerDataSource(companyTypeContainer);
		companyTypeComboBox.getField().setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyTypeComboBox.getField().setItemCaptionPropertyId("name");
		companyTypeComboBox.getField().setNullSelectionItemId("");
*/		
		companyName = new CustomTextField("*" + StringConstants.COMPANY_NAME);
		
		companyNameCn = new CustomTextField(StringConstants.COMPANY_NAME_CN);
		companyAddress = new CustomTextField(StringConstants.COMPANY_ADDRESS);
		companyPhone = new CustomTextField(StringConstants.COMPANY_PHONE);
		companyFax = new CustomTextField(StringConstants.COMPANY_FAX);
		companyEmail = new CustomTextField(StringConstants.COMPANY_EMAIL);

//		grid.addComponent(companyCode, 0, 0); 
//		grid.addComponent(companyTypeComboBox, 0, 1); 
		grid.addComponent(companyType, 0, 0); 
		grid.addComponent(companyCode, 0, 1); 
		grid.addComponent(companyName, 0, 2);
		grid.addComponent(companyNameCn, 0, 3);
		grid.addComponent(companyAddress, 0, 4);
		grid.addComponent(companyPhone, 0, 5);
		grid.addComponent(companyFax, 0, 6);
		grid.addComponent(companyEmail, 0, 7);

		return grid;		
	}

	private void initEvent() {
		// 提交
		submit.addClickListener(e -> {

			if(!submitBefore()){
				return;				
			}
			
			Company company = presenter.getCompany();
			
			company.setCompanyCode(companyCode.getField().getValue());
			
//			Item item = (Item) companyTypeComboBox.getField().getValue();
//			company.setCompanyTypeId(item.getId().intValue());
			
			company.setCompanyName(companyName.getField().getValue());
			company.setCompanyNameCn(companyNameCn.getField().getValue());
			company.setCompanyAddress(companyAddress.getField().getValue());
			company.setCompanyPhone(companyPhone.getField().getValue());
			company.setCompanyFax(companyFax.getField().getValue());
			company.setCompanyEmail(companyEmail.getField().getValue());

			presenter.save();

		});

	}

	public void submitAfter() {
		close();
		// 更新详情界面
		CompanyInfoView view = (CompanyInfoView) UI.getCurrent().getNavigator().getCurrentView();
		view.getPresenter().updateCompany();
	}

	/**
	 * 初始化客户类型
	 * 
	 * @param companyTypeList
	 */
	public void initCompanyTypeComboBox(List<Item> companyTypeList) {
//		companyTypeContainer.removeAllItems();
//		companyTypeContainer.addAll(companyTypeList);
	};
	
	@Override
	public void initCompany(Company company, Item type) {
		companyType.setValue(type.getName());
		if (company.getCompanyCode() == null)
			companyCode.getField().clear();
		else
			companyCode.getField().setValue(company.getCompanyCode());
		
/*		if (company.getCompanyTypeId() > 0 && companyType != null && companyType.getName() != null)
			companyTypeComboBox.getField().setValue(companyType);
		else
			companyTypeComboBox.getField().clear();
*/		
		if (company.getCompanyName() == null)
			companyName.getField().clear();
		else
			companyName.getField().setValue(company.getCompanyName());
		
		if (company.getCompanyNameCn() == null)
			companyNameCn.getField().clear();
		else
			companyNameCn.getField().setValue(company.getCompanyNameCn());
		
		if (company.getCompanyAddress() == null)
			companyAddress.getField().clear();
		else
			companyAddress.getField().setValue(company.getCompanyAddress());
		
		if (company.getCompanyPhone() == null)
			companyPhone.getField().clear();
		else
			companyPhone.getField().setValue(company.getCompanyPhone());
		
		if (company.getCompanyFax() == null)
			companyFax.getField().clear();
		else
			companyFax.getField().setValue(company.getCompanyFax());
		
		if (company.getCompanyEmail() == null)
			companyEmail.getField().clear();
		else
			companyEmail.getField().setValue(company.getCompanyEmail());
	}


	@Override
	public void showInfo(String info) {
//		Notification.show(info);
		Notification note = new Notification(info);
		note.setDelayMsec(800);
		note.setPosition(Position.MIDDLE_CENTER);
		note.show(Page.getCurrent());
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}

	@Override
	public EditCompanyWindowPresenter getPresenter() {
		return presenter;
	}

	//提交前的判断
	public boolean submitBefore(){
		boolean flag=true;
		if (companyCode.getField().getValue().isEmpty()) {
			companyCode.getInfo().setValue(StringConstants.COMPANY_CODE_CANNOT_BE_NULL);
			companyCode.addStyleName("crm-form-group error");
			flag= false;
		}else{
			companyCode.getInfo().setValue("");
			companyCode.removeStyleName("crm-form-group error");
		}
		/*if (companyTypeComboBox.getField().getValue() == null) {
			companyTypeComboBox.getInfo().setValue(StringConstants.COMPANY_TYPE_CANNOT_BE_NULL);
			companyTypeComboBox.addStyleName("crm-form-group error");
			flag= false;
		}else{
			companyTypeComboBox.getInfo().setValue("");
			companyTypeComboBox.removeStyleName("crm-form-group error");
		}*/
		if (companyName.getField().getValue().isEmpty()) {
			companyName.getInfo().setValue(StringConstants.COMPANY_NAME_CANNOT_BE_NULL);
			companyName.addStyleName("crm-form-group error");
			flag= false;
		}else{
			Company company = presenter.getCompany();
			Company tempCompany= presenter.findByCompanyName(companyName.getField().getValue());
			if (tempCompany!= null && tempCompany.getId().longValue() != company.getId().longValue()) {
				companyName.getInfo().setValue(StringConstants.COMPANY_NAME_ALREADY_EXISTS);
				flag= false;
			}else{			
				companyName.getInfo().setValue("");
				companyName.getField().removeStyleName("crm-form-group error");
			}
		}		

		return flag;		
	}

}
