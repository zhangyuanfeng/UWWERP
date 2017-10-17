package com.bpt.ui.view.user.user.team;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.bpt.util.KeyDecodeUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectTreamWindow extends Window {

	private TextField searchTextField;
	private Button searchBtn;
	private Button submit;
	private Table table;
	private List<CompanyTeam> teamList;
	private Map<Integer, CompanyTeam> teamMap;
	private Set<Integer> existsMap;
	private BeanItemContainer<Item> roleContainer;
	
	private User user;
	private AfterSelectTeam after;
	
	@Autowired
	private UserMemeberService userMemeberService;
	@Autowired
	private CompanyTeamService teamService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	private final Logger logger = LoggerFactory.getLogger(SelectTreamWindow.class);
	
	public SelectTreamWindow(User user, List<UserMemeber> teamList, List<Item> roleList, AfterSelectTeam after) {
		this.user = user;
		this.after = after;
		
		existsMap = new HashSet<>();
		if (!ObjectUtils.isEmpty(teamList)) {
			for (UserMemeber tmp : teamList) {
				existsMap.add(tmp.getTeam().getId());
			}
		}
		
		roleContainer = new BeanItemContainer<Item>(Item.class);
		roleContainer.addAll(roleList);
	}
	
	public void initRoleContainer() {
		ItemGroup itemGroup = itemGroupService.findByName("User Role");
		roleContainer.addAll(itemService.findByItemGroup(itemGroup));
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

		setCaption(StringConstants.Select_Team);
		center();
		setModal(true);
		setContent(mainLayout);
	}

	@SuppressWarnings("rawtypes")
	private void initEvent() {
		searchBtn.addClickListener(e -> {
			teamList = teamService.queryByCondition(KeyDecodeUtil.decode(searchTextField.getValue()));
			
			initTableData(teamList);
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			try {
				List<UserMemeber> userMemebers = new ArrayList<>();
				
				for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
					int iid = (Integer) ids.next();
					
				    com.vaadin.v7.data.Item item = table.getItem(iid);
				    
				    CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				    Label teamIdLabel = (Label) (item.getItemProperty("id").getValue());
				    ComboBox roleComboBox = (ComboBox) (item.getItemProperty("role").getValue());
				    
				    if (select.getValue()) {
				    	
				    	UserMemeber tmp = new UserMemeber();
						
						tmp.setUser(user);
						
						CompanyTeam team = teamMap.get(new Integer(teamIdLabel.getValue()).intValue());
						tmp.setTeam(team);
						
						if (roleComboBox.getValue() == null) {
							tmp.setRole(null);
						} else {
							tmp.setRole((Item) roleComboBox.getValue());
						}
						
						userMemebers.add(tmp);
				    }
				}
				
				// 被User修改页面调用
				if (user.getId() != null && user.getId().intValue() > 0) {
					userMemeberService.save(userMemebers);
				}
				
				after.afterSelected(userMemebers);
			} catch (Exception se) {
				NotificationUtil.show("Something is wrong!");
				logger.warn(se.getMessage());
				submit.setEnabled(true);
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
		table.setColumnHeader("company", StringConstants.DEPARTMENT_COMPANY);
		table.setColumnHeader("department", StringConstants.TEAM_DEPARTMENT);
		table.setColumnHeader("team", StringConstants.TEAM);
		table.setColumnHeader("role", StringConstants.USER_ROLE);
		table.setPageLength(3);
		
		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("id", Label.class, null);
		table.addContainerProperty("company", Label.class, null);
		table.addContainerProperty("department", Label.class, null);
		table.addContainerProperty("team", Label.class, null);
		table.addContainerProperty("role", ComboBox.class, null);
		
		table.setColumnExpandRatio("select", 0.5F);
		table.setColumnExpandRatio("id", 0.4F);
		table.setColumnExpandRatio("company", 2.5F);
		table.setColumnExpandRatio("department", 1.0F);
		table.setColumnExpandRatio("team", 1.0F);
		table.setColumnExpandRatio("role",1.6F);

		table.setVisibleColumns("select", "id", "company", "department", "team", "role");
		
		return table;
	}

	private HorizontalLayout buildSearch() {
		HorizontalLayout searchLayout = new HorizontalLayout();
		searchLayout.addStyleName("erp-form");
		searchLayout.setSpacing(true);

		Label title = new Label("Company/Department/Team Code/Name:");
		title.addStyleName("erp-form-label");
		searchLayout.addComponent(title);

		searchTextField = new TextField();
		searchTextField.addStyleName("erp-form-control");
		searchLayout.addComponent(searchTextField);

		searchBtn = new Button(StringConstants.Search);
		searchBtn.addStyleName("erp-btn erp-primary");
		searchLayout.addComponent(searchBtn);
		return searchLayout;
	}

	public void initTableData(List<CompanyTeam> teamList) {
		int j = 1;
		
		table.removeAllItems();
		teamMap = new HashMap<>();
		
		for (CompanyTeam tmp : teamList) {
			if (existsMap.contains(tmp.getId())) {
				continue;
			}
			
			CheckBox select = new CheckBox();
            select.addStyleName("erp-checkbox");

			Label id = new Label(tmp.getId().toString());
			
			Label company = new Label();
			if (tmp.getDepartment() != null && tmp.getDepartment().getCompany() != null) 
				company.setValue(tmp.getDepartment().getCompany() .getCompanyName());
			
			Label department = new Label();
			if (tmp.getDepartment() != null) 
				department.setValue(tmp.getDepartment().getName());
			
			Label team = new Label(tmp.getName());
			
			ComboBox roleComboBox = new ComboBox(StringConstants.USER_ROLE);
			roleComboBox.setWidth("150px");
			roleComboBox.setContainerDataSource(roleContainer);
			roleComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			roleComboBox.setItemCaptionPropertyId("name");

			Object[] linesTypical = new Object[6];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = company;
			linesTypical[3] = department;
			linesTypical[4] = team;
			linesTypical[5] = roleComboBox;
			
			table.addItem(linesTypical, new Integer(j));
			j++;
			
			teamMap.put(tmp.getId(), tmp);
		}
		
		if (table.getItemIds().size() > 7) {
			table.setPageLength(7);
		} else {
			table.setPageLength(table.getItemIds().size());
		}
	}
}
