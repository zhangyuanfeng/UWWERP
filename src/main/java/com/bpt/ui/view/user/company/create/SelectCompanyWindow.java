package com.bpt.ui.view.user.company.create;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.UserCompany;
import com.bpt.service.CompanyService;
import com.bpt.util.KeyDecodeUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectCompanyWindow extends Window {

	private TextField searchTextField;
	private Button searchBtn;
	private Button submit;
	private Table table;
	private List<Company> companyList;
	private Map<Integer, Company> companyMap;
	private Set<Integer> existsMap;
	
	private AfterSelectCompany after;
	
	@Autowired
	private CompanyService companyService;
	
	public SelectCompanyWindow(List<UserCompany> companyList, AfterSelectCompany after) {
		this.after = after;
		
		existsMap = new HashSet<>();
		if (!ObjectUtils.isEmpty(companyList)) {
			for (UserCompany tmp : companyList) {
				existsMap.add(tmp.getCompany().getId());
			}
		}
	}
	
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("750px");
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);

		HorizontalLayout searchLayout = buildSearch();
		mainLayout.addComponent(searchLayout);

		Table table = buildTable();
		mainLayout.addComponent(table);

		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		setCaption(StringConstants.TEAM_COMPANY);
		center();
		setModal(true);
		setContent(mainLayout);
	}

	@SuppressWarnings("rawtypes")
	private void initEvent() {
		searchBtn.addClickListener(e -> {
			companyList = companyService.findByAndCondition(KeyDecodeUtil.decode(searchTextField.getValue()), null).getContent();
			
			initTableData(companyList);
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			try {
				List<UserCompany> userCompanys = new ArrayList<>();
				
				for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
					int iid = (Integer) ids.next();
					
				    com.vaadin.v7.data.Item item = table.getItem(iid);
				    
				    CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				    Label companyIdLabel = (Label) (item.getItemProperty("id").getValue());
				    
				    if (select.getValue()) {
				    	
				    	UserCompany tmp = new UserCompany();
						
						Company company = companyMap.get(new Integer(companyIdLabel.getValue()).intValue());
						tmp.setCompany(company);
						tmp.setCompanyCode(company.getCompanyCode());
						
						userCompanys.add(tmp);
				    }
				}
				
				after.afterSelected(userCompanys);
			} catch (Exception se) {
				NotificationUtil.show("Something is wrong!");
				submit.setEnabled(true);
//				se.printStackTrace();
			}
			
			close();
		});
	}
	
	private Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		table.setColumnHeader("select", "");
		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("companyName", StringConstants.COMPANY_NAME);
		table.setColumnHeader("companyCode", StringConstants.COMPANY_CODE);
		table.setColumnHeader("companyType", StringConstants.COMPANY_TYPE);
		table.setColumnHeader("companyNameCn",StringConstants.COMPANY_NAME_CN);
		table.setPageLength(3);

		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("id", Label.class, null);
		table.addContainerProperty("companyName", Label.class, null);
		table.addContainerProperty("companyCode", Label.class, null);
		table.addContainerProperty("companyType", Label.class, null);
		table.addContainerProperty("companyNameCn", Label.class, null);
		
		table.setColumnExpandRatio("select", 0.5F);
		table.setColumnExpandRatio("id", 0.4F);
		table.setColumnExpandRatio("companyName", 2.5F);
		table.setColumnExpandRatio("companyCode", 1.0F);
		table.setColumnExpandRatio("companyType", 1.0F);
		table.setColumnExpandRatio("companyNameCn",1.6F);

		table.setVisibleColumns("select", "id", "companyName", "companyCode", "companyType", "companyNameCn");
		
		return table;
	}

	private HorizontalLayout buildSearch() {
		HorizontalLayout searchLayout = new HorizontalLayout();
		searchLayout.addStyleName("epr-form");
		searchLayout.setSpacing(true);

		Label title = new Label("Name/Code:");
		title.addStyleName("erp-form-label");
		searchLayout.addComponent(title);
		searchLayout.setComponentAlignment(title, Alignment.MIDDLE_LEFT);

		searchTextField = new TextField();
		searchTextField.addStyleName("erp-form-control");
		searchLayout.addComponent(searchTextField);

		searchBtn = new Button(StringConstants.Search);
		searchBtn.addStyleName("erp-btn erp-primary");
		searchLayout.addComponent(searchBtn);
		return searchLayout;
	}

	public void initTableData(List<Company> companyList) {
		int j = 1;
		
		table.removeAllItems();
		companyMap = new HashMap<>();
		
		for (Company tmp : companyList) {
			if (existsMap.contains(tmp.getId())) {
				continue;
			}
			
			CheckBox select = new CheckBox();
            select.addStyleName("erp-checkbox");

			Label id = new Label(tmp.getId().toString());
			
			Label name = new Label(tmp.getCompanyName());
			
			Label code = new Label(tmp.getCompanyCode());
			
			Label type = new Label(tmp.getCompanyType().getName());
			
			Label nameCn = new Label(tmp.getCompanyNameCn());

			Object[] linesTypical = new Object[6];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = name;
			linesTypical[3] = code;
			linesTypical[4] = type;
			linesTypical[5] = nameCn;
			
			table.addItem(linesTypical, new Integer(j));
			j++;
			
			companyMap.put(tmp.getId(), tmp);
		}
		
		if (table.getItemIds().size() > 7) {
			table.setPageLength(7);
		} else {
			table.setPageLength(table.getItemIds().size());
		}
	}
}
