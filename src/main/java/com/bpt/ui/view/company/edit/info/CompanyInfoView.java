package com.bpt.ui.view.company.edit.info;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.company.edit.EditCompanyWindowImpl;
import com.bpt.ui.view.company.query.QueryCompanyViewImpl;
import com.bpt.util.ERPPanel;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = CompanyInfoView.COMPANY_INFO_VIEW)
public class CompanyInfoView extends CustomComponent implements BaseView {

	public final static String COMPANY_INFO_VIEW = "companyInfoView";

	private CompanyInfoViewPresenter presenter;

	private ApplicationContext context;

	private Label companyCode;
	private Label companyType;
	private Label companyName;
	
	private Label companyNameCn;
	private Label companyAddress;
	private Label companyPhone;
	private Label companyFax;
	private Label companyEmail;
	
	private Button editComapny;

	private GridLayout parytInfo;
	

	public CompanyInfoView(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(CompanyInfoViewPresenter.class, this);
		initUI();
		initEvent();
	}

	private void initUI() {
		setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
		
		
		// 客户信息布局
		ERPPanel partyInfoLayout = buildPartyInfo();
		mainLayout.addComponent(partyInfoLayout);

	}

	private ERPPanel buildPartyInfo() {
		// 容器
		ERPPanel infoPanel = new ERPPanel();
		infoPanel.setSizeUndefined();
		infoPanel.setHeader(StringConstants.COMPANY_INFO);


		// 编辑
		editComapny = new Button(StringConstants.EDIT_COMPANY);
		editComapny.addStyleName("erp-btn erp-dark");
		infoPanel.addHeaderBtns(editComapny);

		// 客户基本信息
		parytInfo = new GridLayout(2, 8);
		parytInfo.setSizeUndefined();
		parytInfo.addStyleName("erp-form-view");
		infoPanel.addBodyContent(parytInfo);

		Label codeLabel = new Label(StringConstants.COMPANY_CODE+":");
		codeLabel.addStyleName("erp-control-label");
		companyCode = new Label();
		companyCode.addStyleName("erp-form-control");
		parytInfo.addComponent(codeLabel, 0, 0);
		parytInfo.addComponent(companyCode, 1, 0);
		
		Label typeLabel = new Label(StringConstants.COMPANY_TYPE+":");
		typeLabel.addStyleName("erp-control-label");
		companyType = new Label();
		companyType.addStyleName("erp-form-control");
		parytInfo.addComponent(typeLabel, 0, 1);
		parytInfo.addComponent(companyType, 1, 1);

		Label nameLabel = new Label(StringConstants.COMPANY_NAME+":");
		nameLabel.addStyleName("erp-control-label");
		companyName = new Label();
		companyName.addStyleName("erp-form-control");
		parytInfo.addComponent(nameLabel, 0, 2);
		parytInfo.addComponent(companyName, 1, 2);

		Label nameCnLabel = new Label(StringConstants.COMPANY_NAME_CN+":");
		nameCnLabel.addStyleName("erp-control-label");
		companyNameCn = new Label();
		companyNameCn.addStyleName("erp-form-control");
		parytInfo.addComponent(nameCnLabel, 0, 3);
		parytInfo.addComponent(companyNameCn, 1, 3);
		
		Label addressLabel = new Label(StringConstants.COMPANY_ADDRESS+":");
		addressLabel.addStyleName("erp-control-label");
		companyAddress = new Label();
		companyAddress.addStyleName("erp-form-control");
		parytInfo.addComponent(addressLabel, 0, 4);
		parytInfo.addComponent(companyAddress, 1, 4);

		Label phoneLabel = new Label(StringConstants.COMPANY_PHONE+":");
		phoneLabel.addStyleName("erp-control-label");
		companyPhone = new Label();
		companyPhone.addStyleName("erp-form-control");
		parytInfo.addComponent(phoneLabel, 0, 5);
		parytInfo.addComponent(companyPhone, 1, 5);
		
		Label faxLabel = new Label(StringConstants.COMPANY_FAX+":");
		faxLabel.addStyleName("erp-control-label");
		companyFax = new Label();
		companyFax.addStyleName("erp-form-control");
		parytInfo.addComponent(faxLabel, 0, 6);
		parytInfo.addComponent(companyFax, 1, 6);
		
		Label emailLabel = new Label(StringConstants.COMPANY_EMAIL+":");
		emailLabel.addStyleName("erp-control-label");
		companyEmail = new Label();
		companyEmail.addStyleName("erp-form-control");
		parytInfo.addComponent(emailLabel, 0, 7);
		parytInfo.addComponent(companyEmail, 1, 7);
		
		return infoPanel;
	}

	// 用于显示客户基本信息
	public void initCompanyInfo(Company company) {
		if (company.getCompanyCode() != null)
			companyCode.setValue(company.getCompanyCode());
		
		if (company.getCompanyType() != null)
			companyType.setValue(company.getCompanyType().getName());
		else
			companyType.setValue("");
		
		if (company.getCompanyName() != null)
			companyName.setValue(company.getCompanyName());
		
		if (company.getCompanyNameCn() != null)
			companyNameCn.setValue(company.getCompanyNameCn());
		
		if (company.getCompanyAddress() != null)
			companyAddress.setValue(company.getCompanyAddress());
		
		if (company.getCompanyPhone() != null)
			companyPhone.setValue(company.getCompanyPhone());
		
		if (company.getCompanyFax() != null)
			companyFax.setValue(company.getCompanyFax());
		
		if (company.getCompanyEmail()!= null)
			companyEmail.setValue(company.getCompanyEmail());
		
	}

	private void initEvent() {
		editComapny.addClickListener(e -> {
			EditCompanyWindowImpl window = context.getBean(EditCompanyWindowImpl.class);
			window.getPresenter().initCompany(presenter.getCompany().getId());
			UI.getCurrent().addWindow(window);
		});
	}

	public CompanyInfoViewPresenter getPresenter() {
		return presenter;
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	@Override
	public String getPathName() {
		return StringConstants.Company_details;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return COMPANY_INFO_VIEW;
	}

	@Override
	public String getParentViewName() {
		return QueryCompanyViewImpl.COMPANY_VIEW;
	}
}
