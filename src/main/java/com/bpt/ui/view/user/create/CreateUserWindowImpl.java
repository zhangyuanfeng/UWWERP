package com.bpt.ui.view.user.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.ui.view.user.query.QueryUserViewImpl;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreateUserWindowImpl extends Window implements CreateUserWindow {

	private CreateUserPresenter presenter;
	
	private TextField userid;
	private TextField password;
	private TextField firstname;
	private TextField lastname;
	private TextField mobile;
	private TextField email;
	private BeanItemContainer<Item> roleContainer;
	private ComboBox roleComboBox;
	private BeanItemContainer<Company> companyContainer;
	private ComboBox companyComboBox;
	private BeanItemContainer<CompanyDepartment> departmentContainer;
	private ComboBox departmentComboBox;
	private BeanItemContainer<CompanyTeam> teamContainer;
	private ComboBox teamComboBox;
	
	private Button submit;
	
	private GridLayout grid;
	
	public CreateUserWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreateUserPresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		userid.addValueChangeListener(e -> {
			try {
				userid.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				userid.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		password.addValueChangeListener(e -> {
			try {
				password.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				password.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		firstname.addValueChangeListener(e -> {
			try {
				firstname.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				firstname.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		lastname.addValueChangeListener(e -> {
			try {
				lastname.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				lastname.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		mobile.addValueChangeListener(e -> {
			try {
				mobile.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				mobile.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		email.addValueChangeListener(e -> {
			try {
				email.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				email.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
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
		
		companyComboBox.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				Company company = (Company) event.getProperty().getValue();
				presenter.initDepartmentList(company);
				teamContainer.removeAllItems();
			}
		});
		
		departmentComboBox.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				CompanyDepartment department = (CompanyDepartment) event.getProperty().getValue();
				presenter.initTeamList(department);
			}
		});
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			User user = presenter.getUser();
			
			user.setUserid(StringUtils.trimSpaces(userid.getValue()));
			user.setPassword(password.getValue());
			user.setFirstname(StringUtils.formatSpaces(firstname.getValue()));
			user.setLastname(StringUtils.formatSpaces(lastname.getValue()));
			user.setMobile(StringUtils.trimSpaces(mobile.getValue()));
			user.setEmail(StringUtils.trimSpaces(email.getValue()));

			if (roleComboBox.getValue() != null) {
				Item role = (Item) roleComboBox.getValue();
				user.setRole(role);
			} else {
				showInfo(StringConstants.USER_ROLE_CANNOT_BE_NULL);
				submitEnable();
				return;
			}

			if (teamComboBox.getValue() != null) {
				CompanyTeam team = (CompanyTeam) teamComboBox.getValue();
				user.setTeam(team);
			} else {
				user.setTeam(null);
			}

			if (StringUtils.isTrimEmpty(userid.getValue())) {
				showInfo(StringConstants.USER_ACCOUNT_CANNOT_BE_NULL);
				submitEnable();
				return;
			}

			if (StringUtils.isTrimEmpty(password.getValue())) {
				showInfo(StringConstants.USER_PWD_CANNOT_BE_NULL);
				submitEnable();
				return;
			}
			
			presenter.submit();
		});

	}

	public void initUI() {
		setCaption(StringConstants.ADD);
		center();
		setModal(true);

		// 总布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		//放置客户与主要联系人的信息布局
		VerticalLayout replacePanel = buildPanel();
		mainLayout.addComponent(replacePanel);

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("300px");
		submit.addStyleName("crm-btn crm-primary");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	public VerticalLayout buildPanel() {
	   //替代panel并使垂直布局具有滚动条的效果，
		VerticalLayout replacePanel = new VerticalLayout();
		replacePanel.setWidth("500px");
		replacePanel.addStyleName("vertical-layout-scroll-hight");

		//用于放置GridLayout的布局
		VerticalLayout maincontent = buildCompany();
		replacePanel.addComponent(maincontent);

		return replacePanel;
	}

	// 客户信息
	public VerticalLayout buildCompany() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		
		grid = buildCompanyGrid();
		mainLayout.addComponent(grid);

		return mainLayout;
	}

	// 放置客户信息的GridLayout
	public GridLayout buildCompanyGrid() {
		
		grid = new GridLayout(2, 8);
		grid.setWidth("100%");
		grid.setColumnExpandRatio(0, 4 * 1.0f);
		grid.setColumnExpandRatio(1, 1.0f);
		
		userid = new TextField(StringConstants.USER_ACCOUNT);
		userid.setRequired(true);
		userid.setRequiredError(StringConstants.USER_ACCOUNT_CANNOT_BE_NULL);
		userid.addValidator(new RegexpValidator("^[a-zA-Z0-9_]{3,20}$","The Account by characters, numbers and '_' composition, and must be 3-20 characters."));
		
		password = new TextField(StringConstants.USER_PWD);
		password.setRequired(true);
		password.setRequiredError(StringConstants.USER_PWD_CANNOT_BE_NULL);
		password.addValidator(new StringLengthValidator("The Password must be 3-20 characters.", 3, 20, false));
		
		firstname = new TextField(StringConstants.USER_FIRSTNAME);
		firstname.addValidator(new StringLengthValidator("The First Name must be 0-50 characters.", 0, 50, true));
		
		lastname = new TextField(StringConstants.USER_LASTNAME);
		lastname.addValidator(new StringLengthValidator("The Last Name must be 0-50 characters.", 0, 50, true));
		
		mobile = new TextField(StringConstants.USER_MOBILE);
		mobile.addValidator(new RegexpValidator("^1\\d{10}$","The Mobile number is not in the correct format."));
        
		email = new TextField(StringConstants.USER_EMAIL);
		email.addValidator(new RegexpValidator("\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*","The E-Mail is not in the correct format."));
		email.setWidth("250px");
		
		roleComboBox = new ComboBox(StringConstants.USER_ROLE);
		roleComboBox.setWidth("150px");
		roleComboBox.setRequired(true);
		roleComboBox.setRequiredError(StringConstants.USER_ROLE_CANNOT_BE_NULL);
		roleContainer = new BeanItemContainer<Item>(Item.class);
		roleComboBox.setContainerDataSource(roleContainer);
		roleComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleComboBox.setItemCaptionPropertyId("name");
		
		HorizontalLayout teamLayout = new HorizontalLayout();
		
		companyComboBox = new ComboBox(StringConstants.TEAM_COMPANY);
		companyContainer = new BeanItemContainer<Company>(Company.class);
		companyComboBox.setContainerDataSource(companyContainer);
		companyComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyComboBox.setItemCaptionPropertyId("companyName");
		
		departmentComboBox = new ComboBox(StringConstants.TEAM_DEPARTMENT);
		departmentComboBox.setWidth("150px");
		departmentContainer = new BeanItemContainer<CompanyDepartment>(CompanyDepartment.class);
		departmentComboBox.setContainerDataSource(departmentContainer);
		departmentComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		departmentComboBox.setItemCaptionPropertyId("name");
		
		teamComboBox = new ComboBox(StringConstants.USER_TEAM);
		teamComboBox.setWidth("150px");
		teamContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		teamComboBox.setContainerDataSource(teamContainer);
		teamComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		teamComboBox.setItemCaptionPropertyId("name");
		
		teamLayout.addComponents(companyComboBox, departmentComboBox, teamComboBox);
		
		grid.addComponent(userid, 0, 0); 
		grid.addComponent(password, 0, 1); 
		grid.addComponent(firstname, 0, 2);
		grid.addComponent(lastname, 0, 3);
		grid.addComponent(mobile, 0, 4);
		grid.addComponent(email, 0, 5);
		grid.addComponent(roleComboBox, 0, 6);
		grid.addComponent(teamLayout, 0, 7);
		
		return grid;
	}

	@Override
	public void setRole(List<Item> roleList) {
		roleContainer.removeAllItems();
		roleContainer.addAll(roleList);
	}
	
	@Override
	public void setCompanyList(List<Company> companyList) {
		companyContainer.removeAllItems();
		companyContainer.addAll(companyList);
	}
	
	@Override
	public void setDepartmentList(List<CompanyDepartment> departmentList){
		departmentContainer.removeAllItems();
		departmentContainer.addAll(departmentList);
	}
	
	@Override
	public void setTeamList(List<CompanyTeam> teamList){
		teamContainer.removeAllItems();
		teamContainer.addAll(teamList);
	}

	@Override
	public void showInfo(String info) {
		Notification.show(info);
	}

	@Override
	public void setUser(User user) {
		if (user.getUserid()!=null)
			userid.setValue(user.getUserid());
		
		if (user.getPassword()!=null)
			password.setValue(user.getPassword());
		
		if (user.getFirstname()!=null)
			firstname.setValue(user.getFirstname());
		
		if (user.getLastname()!=null)
			lastname.setValue(user.getLastname());
		
		if (user.getMobile()!=null)
			mobile.setValue(user.getMobile());
		
		if (user.getEmail()!=null)
			email.setValue(user.getEmail());
		
		if (user.getRole() != null)
			roleComboBox.setValue(user.getRole());
		
		if (user.getTeam()!=null)
			teamComboBox.setValue(user.getTeam());
	}
	
	@Override
	public void submitAfter() {
		close();
		QueryUserViewImpl partyView = (QueryUserViewImpl) UI.getCurrent().getNavigator().getCurrentView();
		partyView.search();;
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
