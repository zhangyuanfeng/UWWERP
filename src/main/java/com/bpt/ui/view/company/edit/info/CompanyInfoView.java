package com.bpt.ui.view.company.edit.info;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.ui.view.company.edit.EditCompanyWindowImpl;
import com.bpt.ui.view.company.query.QueryCompanyViewImpl;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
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
public class CompanyInfoView extends CustomComponent implements View {

	public final static String COMPANY_INFO_VIEW = "companyInfoView";

	private CompanyInfoViewPresenter presenter;

	private ApplicationContext context;

	private Label companyCode;
	private Label companyName;
	private Label companyNameCn;
	private Label companyType;
	
	private Button editComapny;

	private GridLayout parytInfo;
	

	public CompanyInfoView(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(CompanyInfoViewPresenter.class, this);
		initUI();
		initEvent();
	}

	private void initUI() {
		// 外层再添加一个VerticalLayout
		VerticalLayout outLayout = new VerticalLayout();
		outLayout.setSizeFull();
		
		HorizontalLayout navigationLayout = new HorizontalLayout();
		navigationLayout.setWidth("400px");
		outLayout.addComponent(navigationLayout);
		
		Button fistPage = new Button(DisplayConstants.company);
		navigationLayout.addComponent(fistPage);
		navigationLayout.setExpandRatio(fistPage, 4 * 1.0f);
		
		fistPage.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(QueryCompanyViewImpl.COMPANY_VIEW);
		});
		
		Label spaceLabel = new Label("/");
		navigationLayout.addComponent(spaceLabel);
		navigationLayout.setComponentAlignment(spaceLabel, Alignment.MIDDLE_RIGHT);
		navigationLayout.setExpandRatio(spaceLabel, 1.0f);
		
		Button currentPage = new Button("客户详情");
		navigationLayout.addComponent(currentPage);
		navigationLayout.setExpandRatio(currentPage, 4 * 1.0f);
		
		Label spacesLabel = new Label(); 
		navigationLayout.addComponent(spacesLabel);
		navigationLayout.setExpandRatio(spacesLabel, 11 * 1.0f);
		
		// panel滚动
		Panel panel = new Panel();
		panel.setSizeFull();
		outLayout.addComponent(panel);
		outLayout.setExpandRatio(panel, 15 * 1.0f);
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		panel.setContent(mainLayout);

		// 客户信息布局
		VerticalLayout partyInfoLayout = buildPartyInfo();
		partyInfoLayout.setSpacing(true);
		mainLayout.addComponent(partyInfoLayout);

		setSizeFull();
		setCompositionRoot(outLayout);
	}

	private VerticalLayout buildPartyInfo() {
		VerticalLayout ver = new VerticalLayout();

		HorizontalLayout optionLayout = new HorizontalLayout();
		// 关联客户
		Label partyInfo = new Label(StringConstants.PARTY_INFO);
		partyInfo.addStyleName("crm-fs-16 crm-fb crm-txt-blue");
		// 编辑
		editComapny = new Button(StringConstants.EDIT_PARTY);
		editComapny.addStyleName(ValoTheme.BUTTON_PRIMARY);
		editComapny.addStyleName("crm-btn crm-secondary");

		optionLayout.setWidth("500px");
		optionLayout.addComponents(partyInfo, editComapny);
		optionLayout.setComponentAlignment(editComapny, Alignment.MIDDLE_RIGHT);

		ver.addComponent(optionLayout);

		// 客户基本信息
		parytInfo = new GridLayout(4, 6);
		parytInfo.addStyleName("crm-form-view");
		parytInfo.setWidth("700px");
		parytInfo.setSpacing(false);
		ver.addComponent(partyInfo);

		Label nameLabel = new Label(StringConstants.PARTY_NAME+":");
		nameLabel.addStyleName("crm-control-label");
		companyCode = new Label();
		companyCode.addStyleName("crm-form-control");
		parytInfo.addComponent(nameLabel, 0, 0);
		parytInfo.addComponent(companyCode, 1, 0, 3, 0);

		Label typeLabel = new Label(StringConstants.PARTY_TYPE+":");
		typeLabel.addStyleName("crm-control-label");
		companyName = new Label();
		companyName.addStyleName("crm-form-control");
		parytInfo.addComponent(typeLabel, 0, 1);
		parytInfo.addComponent(companyName, 1, 1);

		// 性质
		Label natureLabel = new Label(StringConstants.PARTY_NATURE+":");
		natureLabel.addStyleName("crm-control-label");
		companyNameCn = new Label();
		companyNameCn.addStyleName("crm-form-control");
		parytInfo.addComponent(natureLabel, 2, 1);
		parytInfo.addComponent(companyNameCn, 3, 1);

		// 种类
		Label kindLabel = new Label(StringConstants.PARTY_KIND+":");
		kindLabel.addStyleName("crm-control-label");
		companyType = new Label();
		companyType.addStyleName("crm-form-control");
		parytInfo.addComponent(kindLabel, 0, 2);
		parytInfo.addComponent(companyType, 1, 2);

		return ver;
	}

	// 用于显示客户基本信息
	public void initCompanyInfo(Company company, Item type) {
		if (company.getCompanyCode() != null)
			companyCode.setValue(company.getCompanyCode());
		
		if (company.getCompanyName() != null)
			companyName.setValue(company.getCompanyName());
		
		if (company.getCompanyNameCn() != null)
			companyNameCn.setValue(company.getCompanyNameCn());
		
		// 类型
		if (company.getCompanyTypeId() != 0 && type != null && type.getName() != null)
			companyType.setValue(type.getName());
		else
			companyType.setValue("");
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
		// TODO Auto-generated method stub
	}
}
