package com.bpt.ui.view.user.user.team;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.UserMemeber;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class EditUserMemeberWindow extends Window {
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
		userMemeberService = context.getBean(UserMemeberService.class);
		itemGroupService = context.getBean(ItemGroupService.class);
		itemService = context.getBean(ItemService.class);

		setCaption(StringConstants.Edit_User_Member);
		center();
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		setContent(mainLayout);
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		VerticalLayout infoLayout = new VerticalLayout();
		mainLayout.addComponent(infoLayout);
		infoLayout.setWidth("400px");
		infoLayout.setSizeFull();

		GridLayout gridLayout = new GridLayout(2, 4);
		infoLayout.addComponent(gridLayout);
		gridLayout.setWidth("100%");
		// gridLayout.setColumnExpandRatio(0, 1.0F);
		// gridLayout.setColumnExpandRatio(1, 3.0F);

		Label companyLabel = new Label(StringConstants.DEPARTMENT_COMPANY);
		gridLayout.addComponent(companyLabel, 0, 0);
		company = new Label();
		gridLayout.addComponent(company, 1, 0);

		Label departmentLabel = new Label(StringConstants.TEAM_DEPARTMENT);
		gridLayout.addComponent(departmentLabel, 0, 1);
		department = new Label();
		gridLayout.addComponent(department, 1, 1);

		Label teamLabel = new Label(StringConstants.USER_TEAM);
		gridLayout.addComponent(teamLabel, 0, 2);
		team = new Label();
		gridLayout.addComponent(team, 1, 2);

		Label rolelabel = new Label(StringConstants.Select_Role);
		gridLayout.addComponent(rolelabel, 0, 3);
		roleComboBox = new ComboBox();
		gridLayout.addComponent(roleComboBox, 1, 3);
		roleContainer = new BeanItemContainer<Item>(Item.class);
		roleComboBox.setContainerDataSource(roleContainer);
		roleComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleComboBox.setItemCaptionPropertyId("name");

		// 提交
		submitButton = new Button(StringConstants.SUBMIT);
		// submitButton.setWidth("100px");
		submitButton.addStyleName("erp-btn erp-dark");
		submitButton.addClickListener(e -> {

			submitButton.setEnabled(false);

			Item role = (Item) roleComboBox.getValue();
			userMemeber.setRole(role);

			// 被User修改页面调用
			if (userMemeber.getUser() != null && userMemeber.getUser().getId() != null
					&& userMemeber.getUser().getId().intValue() > 0) {
				userMemeberService.save(userMemeber);
			}

			after.afterEdited(userMemeber);

			close();
		});

		mainLayout.addComponents(submitButton);
		mainLayout.setComponentAlignment(submitButton, Alignment.MIDDLE_CENTER);
	}

	public void initValue(UserMemeber userMemeber, AfterEditUserMemeber after) {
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

		ItemGroup itemGroup = itemGroupService.findByName("User Role");
		roleContainer.removeAllItems();
		roleContainer.addAll(itemService.findByItemGroup(itemGroup));

		if (userMemeber.getRole() == null)
			roleComboBox.clear();
		else
			roleComboBox.setValue(userMemeber.getRole());
	}
}
