package com.bpt.ui.view.user.user.create;

import java.util.List;

import javax.print.DocFlavor.STRING;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.user.user.query.QueryUserViewImpl;
import com.bpt.ui.view.user.user.team.AfterEditUserMemeber;
import com.bpt.ui.view.user.user.team.AfterSelectTeam;
import com.bpt.ui.view.user.user.team.EditUserMemeberWindow;
import com.bpt.ui.view.user.user.team.SelectTreamWindow;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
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
	
	private Button submit;
	private CheckBox isActived;
	
	private GridLayout grid;
	
	// 2017-02-17 BE-44
	private Table teamsTable;
	private BeanItemContainer<UserMemeber> teamsContainer;
	
	private EditUserMemeberWindow editUserMemeberWindow;
	
	private ApplicationContext context;
	
	public CreateUserWindowImpl(@Autowired ApplicationContext context) {
		this.context = context;
		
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
				NotificationUtil.show(invalidValueException.getMessage());
				userid.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		password.addValueChangeListener(e -> {
			try {
				password.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				password.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		firstname.addValueChangeListener(e -> {
			try {
				firstname.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				firstname.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		lastname.addValueChangeListener(e -> {
			try {
				lastname.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				lastname.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		mobile.addValueChangeListener(e -> {
			try {
				mobile.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				mobile.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		email.addValueChangeListener(e -> {
			try {
				email.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				email.setValidationVisible(true);
				submit.setEnabled(false);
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
			user.setIsActived(isActived.getValue());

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
			
			if (StringUtils.isTrimEmpty(firstname.getValue())) {
				showInfo(StringConstants.USER_FIRST_NAME_CAN_NOT_BE_NULL);
				submitEnable();
				return;
			}

			if (StringUtils.isTrimEmpty(lastname.getValue())) {
				showInfo(StringConstants.USER_LAST_NAME_CAN_NOT_BE_NULL);
				submitEnable();
				return;
			}
			
			List<UserMemeber> userMemebers = teamsContainer.getItemIds();
			if (ObjectUtils.isEmpty(userMemebers)) {
				if (StringUtils.isTrimEmpty(password.getValue())) {
					showInfo(StringConstants.USER_TEAM_CANNOT_BE_NULL);
					submitEnable();
					return;
				}
			}
			
			presenter.submit(userMemebers);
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
		replacePanel.setWidth("550px");
		replacePanel.addStyleName("vertical-layout-scroll-hight");

		//用于放置GridLayout的布局
		VerticalLayout userContent = buildUser();
		replacePanel.addComponent(userContent);
		
		//用于放置Table的布局
		VerticalLayout teamsContent = buildTeams();
		replacePanel.addComponent(teamsContent);

		return replacePanel;
	}

	// 客户信息
	public VerticalLayout buildUser() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		
		grid = buildUserGrid();
		mainLayout.addComponent(grid);

		return mainLayout;
	}
	
	public VerticalLayout buildTeams() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		
		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setSpacing(true);
		mainLayout.setComponentAlignment(btnLayout, Alignment.TOP_RIGHT);

		Button selectTeam = new Button(StringConstants.Select_Team);
		selectTeam.setIcon(FontAwesome.PLUS);
		btnLayout.addComponent(selectTeam);
		selectTeam.addClickListener(e -> {
			AfterSelectTeam prvAfter = new AfterSelectTeam() {
				@Override
				public void afterSelected(List<UserMemeber> userMemebers) {
					teamsContainer.addAll(userMemebers);
					teamsTable.setPageLength(teamsContainer.size());
				}
			};
			
			SelectTreamWindow window = context.getBean(SelectTreamWindow.class, 
					presenter.getUser(), teamsContainer.getItemIds(), presenter.getRoleList(), prvAfter);
			UI.getCurrent().addWindow(window);
		});
		
		teamsTable = bulidTeamsTable();
		mainLayout.addComponent(teamsTable);

		return mainLayout;
	}

	// 放置客户信息的GridLayout
	public GridLayout buildUserGrid() {
		
		grid = new GridLayout(2, 7);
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
		firstname.setRequired(true);
		firstname.setRequiredError(StringConstants.USER_FIRST_NAME_CAN_NOT_BE_NULL);
		firstname.addValidator(new StringLengthValidator("The First Name must be 0-50 characters.", 0, 50, true));
		
		lastname = new TextField(StringConstants.USER_LASTNAME);
		lastname.setRequired(true);
		lastname.setRequiredError(StringConstants.USER_LAST_NAME_CAN_NOT_BE_NULL);
		lastname.addValidator(new StringLengthValidator("The Last Name must be 0-50 characters.", 0, 50, true));
		
		mobile = new TextField(StringConstants.USER_MOBILE); 
		mobile.addValidator(new RegexpValidator("(^1\\d{10}$)|(^[1-9]\\d{7}$)","The Mobile number is not in the correct format."));
        
		email = new TextField(StringConstants.USER_EMAIL);
		email.addValidator(new RegexpValidator("\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*","The E-Mail is not in the correct format."));
		email.setWidth("250px");
		
		//用户是否处于活动状态 isActive
		HorizontalLayout isactivelayout=new HorizontalLayout();
		isactivelayout.setSpacing(true);
		isactivelayout.addComponent(new Label("isActived"));
		isActived=new CheckBox();
		isActived.setValue(true);
		isactivelayout.addComponent(isActived);
		
		grid.addComponent(userid, 0, 0); 
		grid.addComponent(password, 0, 1); 
		grid.addComponent(firstname, 0, 2);
		grid.addComponent(lastname, 0, 3);
		grid.addComponent(mobile, 0, 4);
		grid.addComponent(email, 0, 5);
		grid.addComponent(isactivelayout, 0, 6);
		
		return grid;
	}

	
	public Table bulidTeamsTable() {
		teamsTable = new Table();
		teamsTable.addStyleName("erp-table erp-table-striped");
		teamsTable.setWidth("100%");
		
		teamsContainer = new BeanItemContainer<UserMemeber>(UserMemeber.class);
		teamsTable.setContainerDataSource(teamsContainer);
		
		teamsTable.setColumnHeader("company", StringConstants.DEPARTMENT_COMPANY);
		teamsTable.setColumnHeader("department",  StringConstants.TEAM_DEPARTMENT);
		teamsTable.setColumnHeader("team",  StringConstants.TEAM);
		teamsTable.setColumnHeader("role",  StringConstants.USER_ROLE);
		teamsTable.setColumnHeader("action",  StringConstants.ACTION);
		teamsTable.setPageLength(3);
		
		teamsTable.setColumnExpandRatio("company", 2.5F);
		teamsTable.setColumnExpandRatio("department", 1.0F);
		teamsTable.setColumnExpandRatio("team", 1.0F);
		teamsTable.setColumnExpandRatio("role", 1.0F);
		teamsTable.setColumnExpandRatio("action", 1.5F);
		
		teamsTable.addGeneratedColumn("company", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserMemeber elementData = (UserMemeber) itemId;
				if (elementData.getTeam() == null
						|| elementData.getTeam().getDepartment() == null
						|| elementData.getTeam().getDepartment().getCompany() == null)
					return new Label("");
				return new Label(elementData.getTeam().getDepartment().getCompany().getCompanyName());
			}
		});
		
		teamsTable.addGeneratedColumn("department", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserMemeber elementData = (UserMemeber) itemId;
				if (elementData.getTeam() == null
						|| elementData.getTeam().getDepartment() == null)
					return new Label("");
				return new Label(elementData.getTeam().getDepartment().getName());
			}
		});
		
		teamsTable.addGeneratedColumn("team", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserMemeber elementData = (UserMemeber) itemId;
				if (elementData.getTeam() == null)
					return new Label("");
				return new Label(elementData.getTeam().getName());
			}
		});
		
		teamsTable.addGeneratedColumn("role", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserMemeber elementData = (UserMemeber) itemId;
				if (elementData.getRole() == null)
					return new Label("");
				return new Label(elementData.getRole().getName());
			}
		});

		teamsTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserMemeber elementData = (UserMemeber) itemId;
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				
				Button editButton = new Button( StringConstants.EDIT);
				operationLayout.addComponents(editButton);
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					AfterEditUserMemeber prvAfter = new AfterEditUserMemeber() {
						@Override
						public void afterEdited(UserMemeber userMemeber) {
							teamsContainer.removeItem(userMemeber);
							teamsContainer.addItem(userMemeber);
						}
					};
					
					editUserMemeberWindow = new EditUserMemeberWindow(context);
					editUserMemeberWindow.initValue(elementData, prvAfter);
					editUserMemeberWindow.setWidth("1000");
					UI.getCurrent().addWindow(editUserMemeberWindow);
				});

				ConfirmButton deleteButton = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				operationLayout.addComponents(deleteButton);
				deleteButton.setStyleName("link");
				deleteButton.addClickListener(e -> {
					teamsContainer.removeItem(elementData);
				});

				return operationLayout;
			}
		});
		
		teamsTable.setVisibleColumns("company", "department", "team", "role", "action");

		return teamsTable;
	}
	
	@Override
	public void setUserMemeberList(List<UserMemeber> userMemeberList) {
		teamsContainer.removeAllItems();
		teamsContainer.addAll(userMemeberList);
		
		teamsTable.setPageLength(teamsTable.getItemIds().size());
	}

	@Override
	public void showInfo(String info) {
		NotificationUtil.show(info);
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
		
		if (user.getIsActived()!=null)
		isActived.setValue(user.getIsActived());
	}
	
	@Override
	public void submitAfter() {
		close();
		QueryUserViewImpl view = (QueryUserViewImpl) UI.getCurrent().getNavigator().getCurrentView();
		view.buttonSearch();
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
