package com.bpt.ui.view.user.team;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.UserMemeber;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class EditUserMemeberWindow extends Window  {
	public final static String EDIT_USERMEMEBER_VIEW = "EditUserMemeberCompnent";
	
	private Label company;
	private Label department;
	private Label team;
	
	private BeanItemContainer<Item> roleContainer;
	private ComboBox roleComboBox;
	
	// 提交
	private Button submitButton;
	
	private UserMemeber userMemeber;
	
	private UserMemeberService userMemeberService;
	private ItemGroupService itemGroupService;
	private ItemService itemService;
	
	public EditUserMemeberWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption			
		center();
		
		userMemeberService = context.getBean(UserMemeberService.class);
		itemGroupService =  context.getBean(ItemGroupService.class);
		itemService =  context.getBean(ItemService.class);

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		GridLayout gridLayout = new GridLayout(2, 3);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		Label teamLabel = new Label("Team");
		gridLayout.addComponent(teamLabel, 0,0);
		
		HorizontalLayout teamLayout = new HorizontalLayout();
		
		company = new Label();
		department = new Label();
		team = new Label();
		
		teamLayout.addComponents(company, department, team);
		
		gridLayout.addComponent(teamLayout, 1, 0);
		
		Label rolelabel = new Label("Role");
		gridLayout.addComponent(rolelabel, 0,2);
		
		roleComboBox = new ComboBox();
		roleComboBox = new ComboBox(StringConstants.USER_ROLE);
		roleComboBox.setRequired(true);
		roleComboBox.setRequiredError(StringConstants.USER_ROLE_CANNOT_BE_NULL);
		roleContainer = new BeanItemContainer<Item>(Item.class);
		roleComboBox.setContainerDataSource(roleContainer);
		roleComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleComboBox.setItemCaptionPropertyId("name");
		gridLayout.addComponent(roleComboBox, 1, 2);
		
		mainLayout.addComponent(gridLayout);
				
		// 提交
		submitButton = new Button("Submit");
		submitButton.setWidth("100px");
		
		mainLayout.addComponents(submitButton);
		mainLayout.setComponentAlignment(submitButton, Alignment.MIDDLE_CENTER);
		
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}
	
	public void initEvent() {
		roleComboBox.addValueChangeListener(e -> {
			try {
				roleComboBox.validate();
				submitButton.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				roleComboBox.setValidationVisible(true);
				submitButton.setEnabled(false);
			}
		});
		
		submitButton.addClickListener(e -> {
			
			submitButton.setEnabled(false);
			
			Item role = (Item) roleComboBox.getValue();
			userMemeber.setRole(role);
			
			// 被User修改页面调用
			if (userMemeber.getUser() != null 
					&& userMemeber.getUser().getId() != null && userMemeber.getUser().getId().intValue() > 0) {
				userMemeberService.save(userMemeber);
			}
			
			close();
		});
	}
	
	public void initValue(UserMemeber userMemeber){
		this.userMemeber = userMemeber;
		
		if (userMemeber.getTeam() == null) 
			team.setValue(null);
		else {
			if (userMemeber.getTeam().getDepartment() == null) 
				department.setValue(null);
			else {
				if (userMemeber.getTeam().getDepartment().getCompany() == null) 
					company.setValue(null);
				else 
					company.setValue(userMemeber.getTeam().getDepartment().getCompany().getCompanyName());
				
				department.setValue(userMemeber.getTeam().getDepartment().getName());
			}
			
			team.setValue(userMemeber.getTeam().getName());
		}
		
		if (userMemeber.getRole() == null)
			roleComboBox.clear();
		else
			roleComboBox.setValue(userMemeber.getRole());
		
		roleContainer.removeAllItems();
		
		ItemGroup itemGroup = itemGroupService.findByName("User Role");
		roleContainer.addAll(itemService.findByItemGroup(itemGroup));
	}
}
