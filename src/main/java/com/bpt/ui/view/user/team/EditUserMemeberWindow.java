package com.bpt.ui.view.user.team;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.UserMemeber;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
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
	private AfterEditUserMemeber after;
	
	private UserMemeberService userMemeberService;
	private ItemGroupService itemGroupService;
	private ItemService itemService;
	
	public EditUserMemeberWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption			
		center();
		
		userMemeberService = context.getBean(UserMemeberService.class);
		itemGroupService =  context.getBean(ItemGroupService.class);
		itemService =  context.getBean(ItemService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		GridLayout gridLayout = new GridLayout(2, 2);
		mainLayout.addComponent(gridLayout);
		gridLayout.setWidth("300px");
		gridLayout.setColumnExpandRatio(0, 1.0F);
		gridLayout.setColumnExpandRatio(1, 4.0F);
		
		Label teamLabel = new Label();
		gridLayout.addComponent(teamLabel, 0,0);
		
		HorizontalLayout teamLayout = new HorizontalLayout();
		gridLayout.addComponent(teamLayout, 1, 0);
		
		company = new Label();
		teamLayout.addComponents(company, new Label("  "));
		department = new Label();
		teamLayout.addComponents(department, new Label("  "));
		team = new Label();
		teamLayout.addComponents(team);
		
		Label rolelabel = new Label("Select Role");
		gridLayout.addComponent(rolelabel, 0,1);
		
		roleComboBox = new ComboBox();
		gridLayout.addComponent(roleComboBox, 1, 1);
		roleContainer = new BeanItemContainer<Item>(Item.class);
		roleComboBox.setContainerDataSource(roleContainer);
		roleComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleComboBox.setItemCaptionPropertyId("name");
				
		// 提交
		submitButton = new Button("Submit");
		submitButton.setWidth("100px");
		submitButton.addClickListener(e -> {
			
			submitButton.setEnabled(false);
			
			Item role = (Item) roleComboBox.getValue();
			userMemeber.setRole(role);
			
			// 被User修改页面调用
			if (userMemeber.getUser() != null 
					&& userMemeber.getUser().getId() != null && userMemeber.getUser().getId().intValue() > 0) {
				userMemeberService.save(userMemeber);
			}
			
			after.afterEdited(userMemeber);
			
			close();
		});
		
		mainLayout.addComponents(submitButton);
		mainLayout.setComponentAlignment(submitButton, Alignment.MIDDLE_CENTER);
		
		setContent(mainLayout);
		setModal(true);
	}
	
	public void initValue(UserMemeber userMemeber, AfterEditUserMemeber after){
		this.userMemeber = userMemeber;
		this.after = after;
		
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
