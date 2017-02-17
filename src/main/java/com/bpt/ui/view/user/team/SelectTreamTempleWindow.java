package com.bpt.ui.view.user.team;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.annotation.PostConstruct;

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
import com.constant.StringConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectTreamTempleWindow extends Window {

	private TextField searchTextField;
	private Button searchBtn;
	private Button submit;
	private Table table;
	private BeanItemContainer<CompanyTeam> teamContainer;
	private BeanItemContainer<Item> roleContainer;
	
	private Map<Integer, CompanyTeam> teamMap = new HashMap<>();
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
	
	public SelectTreamTempleWindow(User user, List<Item> roleList, AfterSelectTeam after) {
		this.user = user;
		this.after = after;
		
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

		submit = new Button("Submit");
		mainLayout.addComponent(submit);

		setCaption("Select Team");
		center();
		setModal(true);
		setContent(mainLayout);
	}

	@SuppressWarnings("rawtypes")
	private void initEvent() {
		searchBtn.addClickListener(e -> {
			teamContainer.removeAllItems();
			
			List<CompanyTeam> list = teamService.queryByCondition(KeyDecodeUtil.decode(searchTextField.getValue()));
			teamContainer.addAll(list);
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			try {
				Map<Integer, Item> roleMap = new HashMap<>();
				
				for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				    int iid = (Integer) ids.next();
				    
				    com.vaadin.data.Item item = table.getItem(iid);
				    
				    CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				    ComboBox roleComboBox = (ComboBox) (item.getItemProperty("role").getValue());
				    
				    if (select.getValue()) {
				    	CompanyTeam team = (CompanyTeam) item;
				    	roleMap.put(team.getId(), (Item) roleComboBox.getValue());
				    }
				}
				
				Set<Entry<Integer, CompanyTeam>> list = teamMap.entrySet();
				List<UserMemeber> userMemebers = new ArrayList<>();
				for (Entry<Integer, CompanyTeam> entry : list) {
					UserMemeber tmp = new UserMemeber();
					
					tmp.setUser(user);
					
					tmp.setTeam(entry.getValue());
					tmp.setRole(roleMap.get(entry.getValue().getId()));
					
					userMemebers.add(tmp);
				}
				
				// 被User修改页面调用
				if (user.getId() != null && user.getId().intValue() > 0) {
					userMemeberService.save(userMemebers);
				}
				
				after.afterSelected(userMemebers);
			} catch (Exception se) {
				Notification.show("Something is wrong!");
				// System.out.println(se.getMessage());
				submit.setEnabled(true);
			}
			close();
		});
	}
	
	private Table buildTable() {
		table = new Table();
		table.setWidth("100%");
		teamContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		table.setContainerDataSource(teamContainer);

		table.setColumnHeader("select", "");
		table.setColumnHeader("id", "Id");
		table.setColumnHeader("company", "Company");
		table.setColumnHeader("department", "Department");
		table.setColumnHeader("team", "Team");
		table.setColumnHeader("role", "Role");
		table.setPageLength(3);
		
		table.setColumnExpandRatio("select", 0.5F);
		table.setColumnExpandRatio("id", 0.4F);
		table.setColumnExpandRatio("company", 2.5F);
		table.setColumnExpandRatio("department", 1.0F);
		table.setColumnExpandRatio("team", 1.0F);
		table.setColumnExpandRatio("role",1.6F);

		table.addGeneratedColumn("select", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CompanyTeam team = (CompanyTeam) itemId;

				CheckBox checkBox = new CheckBox();
				checkBox.addValueChangeListener(new ValueChangeListener() {

					@Override
					public void valueChange(ValueChangeEvent event) {
						if (checkBox.getValue()) {
							teamMap.put(team.getId(), team);
						} else {
							teamMap.remove(team.getId());
						}
					}
				});
				return checkBox;
			}
		});
		table.addGeneratedColumn("company", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Label label = new Label("");
				label.setWidth("200px");
				CompanyTeam team = (CompanyTeam) itemId;
				if (team.getDepartment() == null
						|| team.getDepartment().getCompany() == null)
					return label;
				
				label.setValue(team.getDepartment().getCompany().getCompanyName());
				
				return label;
			}
		});
		table.addGeneratedColumn("department", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CompanyTeam team = (CompanyTeam) itemId;
				if (team.getDepartment() == null)
					return new Label("");
				return new Label(team.getDepartment().getName());
			}
		});
		table.addGeneratedColumn("team", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CompanyTeam team = (CompanyTeam) itemId;
				return new Label(team.getName());
			}
		});
		table.addGeneratedColumn("role", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ComboBox roleComboBox = new ComboBox(StringConstants.USER_ROLE);
				roleComboBox.setWidth("150px");
				roleComboBox.setRequired(true);
				roleComboBox.setRequiredError(StringConstants.USER_ROLE_CANNOT_BE_NULL);
				roleComboBox.setContainerDataSource(roleContainer);
				roleComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				roleComboBox.setItemCaptionPropertyId("name");
				
				roleComboBox.addValueChangeListener(e -> {
					try {
						roleComboBox.validate();
						submit.setEnabled(true);
					} catch (InvalidValueException invalidValueException) {
						Notification.show(invalidValueException.getMessage());
						roleComboBox.setValidationVisible(true);
						submit.setEnabled(false);
					}
				});
				
				return roleComboBox;
			}
		});
		table.setVisibleColumns("select", "id", "company", "department", "team", "role");
		return table;
	}

	private HorizontalLayout buildSearch() {
		HorizontalLayout searchLayout = new HorizontalLayout();
		searchLayout.setSpacing(true);

		Label title = new Label("Company/Department/Team Name:");
		searchLayout.addComponent(title);
		searchLayout.setComponentAlignment(title, Alignment.MIDDLE_LEFT);

		searchTextField = new TextField();
		searchLayout.addComponent(searchTextField);

		searchBtn = new Button("Search");
		searchLayout.addComponent(searchBtn);
		return searchLayout;
	}

}
