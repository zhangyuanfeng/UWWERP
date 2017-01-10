package com.bpt.ui.view.company.query;

import com.bpt.entity.Company;
import com.bpt.ui.view.company.edit.info.CompanyInfoView;
import com.vaadin.navigator.Navigator;
import com.vaadin.server.FontAwesome;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;

/**
 * 用于显示客户简要信息的卡片
 * 
 * @author 周昌旭
 * 
 * 备注：内容左右GridLayout 布局外再添加水平布局
 *
 */
@SuppressWarnings("serial")
public class CompanyCard extends CustomComponent {

	private Integer companyId;
	private Panel panel;

	public CompanyCard(Company company) {
		companyId = company.getId();
		initUI(company);
		initEvetn();
		
	}

	private void initUI(Company company) {
		panel = new Panel();
		panel.addStyleName("crm-noborder");
		panel.setWidth("100%");
		panel.setSizeFull();
		// 主布局
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setMargin(false);
		mainLayout.addStyleName("crm-party-box");
		panel.setContent(mainLayout);

		/**
		 *  左边公司名称的网格布局
		 */
		CssLayout left = new CssLayout();
		left.setWidth("100%");
		left.addStyleName("crm-party-company");
		// 公司名称
		Label partyName = new Label(company.getCompanyName());
		partyName.addStyleName("party-company-desc");
		left.addComponent(partyName);

		/**
		 *  右边的布局
		 */
		CssLayout right = new CssLayout();
		right.addStyleName("crm-party-info");
		
		if (company.getCompanyPhone() != null && !company.getCompanyPhone().equals("")) {
			/*Label companyPhone = new Label(company.getCompanyPhone());
//			companyPhone.addStyleName("party-info-phone");
			right.addComponent(companyPhone);*/
			
			HorizontalLayout layout = new HorizontalLayout();
			layout.setWidth("100%");
			layout.setStyleName("party-info-phone");
			right.addComponent(layout);
			
			// 图标
			Label icon = new Label(FontAwesome.PHONE.getHtml(), ContentMode.HTML);
			icon.addStyleName("crm-menu-item-icon");
			layout.addComponent(icon);
			layout.setComponentAlignment(icon, Alignment.MIDDLE_CENTER);
			layout.setExpandRatio(icon, 1.0f);

			// 名称
			Label name = new Label(company.getCompanyPhone(), ContentMode.HTML);
			name.addStyleName("crm-menu-item-name");
			layout.addComponent(name);
			layout.setComponentAlignment(name, Alignment.MIDDLE_LEFT);
			layout.setExpandRatio(name,  4 * 1.0f);
		}
		
		if (company.getCompanyFax() != null && !company.getCompanyFax().equals("")) {
			/*Label companyFax = new Label(company.getCompanyFax());
//			companyPhone.addStyleName("party-info-fax");
			right.addComponent(companyFax);*/
			
			HorizontalLayout layout = new HorizontalLayout();
			layout.setWidth("100%");
			layout.setStyleName("party-info-fax");
			right.addComponent(layout);
			
			// 图标
			Label icon = new Label(FontAwesome.FAX.getHtml(), ContentMode.HTML);
			icon.addStyleName("crm-menu-item-icon");
			layout.addComponent(icon);
			layout.setComponentAlignment(icon, Alignment.MIDDLE_CENTER);
			layout.setExpandRatio(icon, 1.0f);

			// 名称
			Label name = new Label(company.getCompanyFax(), ContentMode.HTML);
			name.addStyleName("crm-menu-item-name");
			layout.addComponent(name);
			layout.setComponentAlignment(name, Alignment.MIDDLE_LEFT);
			layout.setExpandRatio(name, 4 * 1.0f);
		}
		
		if (company.getCompanyEmail() != null && !company.getCompanyEmail().equals("")) {
			/*Label companyEmail = new Label(company.getCompanyEmail());
//			companyPhone.addStyleName("party-info-email");
			right.addComponent(companyEmail);*/
			
			HorizontalLayout layout = new HorizontalLayout();
			layout.setWidth("100%");
			layout.setStyleName("party-info-email");
			right.addComponent(layout);
			
			// 图标
			Label icon = new Label(FontAwesome.ENVELOPE.getHtml(), ContentMode.HTML);
			icon.addStyleName("crm-menu-item-icon");
			layout.addComponent(icon);
			layout.setComponentAlignment(icon, Alignment.MIDDLE_CENTER);
			layout.setExpandRatio(icon, 1.0f);

			// 名称
			Label name = new Label(company.getCompanyEmail(), ContentMode.HTML);
			name.addStyleName("crm-menu-item-name");
			layout.addComponent(name);
			layout.setComponentAlignment(name, Alignment.MIDDLE_LEFT);
			layout.setExpandRatio(name, 4 * 1.0f);
		}
		
		mainLayout.addComponents(left, right);
		setCompositionRoot(panel);
	}
	
	private void initEvetn() {
		// 展开
		panel.addClickListener(e -> {
			Navigator navigator = UI.getCurrent().getNavigator();
			navigator.navigateTo(CompanyInfoView.COMPANY_INFO_VIEW);
			CompanyInfoView companyInfoView = (CompanyInfoView) navigator.getCurrentView();
			companyInfoView.getPresenter().findOne(companyId);
		});

	}

}
