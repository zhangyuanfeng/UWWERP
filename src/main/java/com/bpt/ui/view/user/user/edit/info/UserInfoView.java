package com.bpt.ui.view.user.user.edit.info;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.ui.view.user.user.edit.EditUserViewImpl;
import com.bpt.ui.view.user.user.query.QueryUserViewImpl;
import com.bpt.ui.view.user.user.team.AfterEditUserMemeber;
import com.bpt.ui.view.user.user.team.AfterSelectTeam;
import com.bpt.ui.view.user.user.team.EditUserMemeberWindow;
import com.bpt.ui.view.user.user.team.SelectTreamWindow;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = UserInfoView.USER_INFO_VIEW)
public class UserInfoView extends CustomComponent implements View {

	public final static String USER_INFO_VIEW = "userInfoView";

	private UserInfoViewPresenter presenter;

	private ApplicationContext context;

	private Label userid;
	private Label password;
	private Label firstname;
	private Label lastname;
	private Label mobile;
	private Label email;
	
	private Button editUser;

	private GridLayout parytInfo;
	
	// 2017-02-17 BE-44
	private Table teamsTable;
	private BeanItemContainer<UserMemeber> teamsContainer;
	
	private EditUserMemeberWindow editUserMemeberWindow;

	public UserInfoView(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(UserInfoViewPresenter.class, this);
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
		
		Button fistPage = new Button(DisplayConstants.user);
		navigationLayout.addComponent(fistPage);
		navigationLayout.setExpandRatio(fistPage, 5 * 1.0f);
		
		fistPage.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(QueryUserViewImpl.USER_VIEW);
		});
		
		Label spaceLabel = new Label("/");
		navigationLayout.addComponent(spaceLabel);
		navigationLayout.setComponentAlignment(spaceLabel, Alignment.MIDDLE_RIGHT);
		navigationLayout.setExpandRatio(spaceLabel, 1.0f);
		
		Button currentPage = new Button(StringConstants.COMPANY_INFO);
		navigationLayout.addComponent(currentPage);
		navigationLayout.setExpandRatio(currentPage, 4 * 1.0f);
		
		Label spacesLabel = new Label(); 
		navigationLayout.addComponent(spacesLabel);
		navigationLayout.setExpandRatio(spacesLabel, 11 * 1.0f);
		
		// panel滚动
		Panel panel = new Panel();
		panel.setSizeFull();
		outLayout.addComponent(panel);
		outLayout.setExpandRatio(panel, 14 * 1.0f);
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		panel.setContent(mainLayout);

		VerticalLayout userInfoLayout = buildUserInfo();
		userInfoLayout.setSpacing(true);
		mainLayout.addComponent(userInfoLayout);
		
		VerticalLayout teamsInfoLayout = buildTeamsInfo();
		teamsInfoLayout.setSpacing(true);
		mainLayout.addComponent(teamsInfoLayout);

		setSizeFull();
		setCompositionRoot(outLayout);
	}

	private VerticalLayout buildUserInfo() {
		VerticalLayout ver = new VerticalLayout();

		HorizontalLayout optionLayout = new HorizontalLayout();

		Label partyInfo = new Label(StringConstants.USER_INFO);
		partyInfo.addStyleName("crm-fs-16 crm-fb crm-txt-blue");
		// 编辑
		editUser = new Button(StringConstants.EDIT_USER);
		editUser.addStyleName(ValoTheme.BUTTON_PRIMARY);
		editUser.addStyleName("crm-btn crm-secondary");

		optionLayout.setWidth("500px");
		optionLayout.addComponents(partyInfo, editUser);
		optionLayout.setComponentAlignment(editUser, Alignment.MIDDLE_RIGHT);

		ver.addComponent(optionLayout);

		// 客户基本信息
		parytInfo = new GridLayout(2, 6);
		parytInfo.addStyleName("crm-form-view");
		parytInfo.setWidth("700px");
		parytInfo.setSpacing(false);
		parytInfo.setColumnExpandRatio(0, 1.0f);
		parytInfo.setColumnExpandRatio(1, 4 * 1.0f);
		ver.addComponent(parytInfo);

		Label useridLabel = new Label(StringConstants.USER_ACCOUNT+":");
		useridLabel.addStyleName("crm-control-label");
		userid = new Label();
		userid.addStyleName("crm-form-control");
		parytInfo.addComponent(useridLabel, 0, 0);
		parytInfo.addComponent(userid, 1, 0);
		
		Label passwordLabel = new Label(StringConstants.USER_PWD+":");
		passwordLabel.addStyleName("crm-control-label");
		password = new Label();
		password.addStyleName("crm-form-control");
		parytInfo.addComponent(passwordLabel, 0, 1);
		parytInfo.addComponent(password, 1, 1);

		Label firstnameLabel = new Label(StringConstants.USER_FIRSTNAME+":");
		firstnameLabel.addStyleName("crm-control-label");
		firstname = new Label();
		firstname.addStyleName("crm-form-control");
		parytInfo.addComponent(firstnameLabel, 0, 2);
		parytInfo.addComponent(firstname, 1, 2);

		Label lastnameLabel = new Label(StringConstants.USER_LASTNAME+":");
		lastnameLabel.addStyleName("crm-control-label");
		lastname = new Label();
		lastname.addStyleName("crm-form-control");
		parytInfo.addComponent(lastnameLabel, 0, 3);
		parytInfo.addComponent(lastname, 1, 3);
		
		Label mobileLabel = new Label(StringConstants.USER_MOBILE+":");
		mobileLabel.addStyleName("crm-control-label");
		mobile = new Label();
		mobile.addStyleName("crm-form-control");
		parytInfo.addComponent(mobileLabel, 0, 4);
		parytInfo.addComponent(mobile, 1, 4);

		Label emailLabel = new Label(StringConstants.USER_EMAIL+":");
		emailLabel.addStyleName("crm-control-label");
		email = new Label();
		email.addStyleName("crm-form-control");
		parytInfo.addComponent(emailLabel, 0, 5);
		parytInfo.addComponent(email, 1, 5);
		
		return ver;
	}

	public VerticalLayout buildTeamsInfo() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("700px");
		
		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setSpacing(true);
		mainLayout.setComponentAlignment(btnLayout, Alignment.TOP_RIGHT);

		Button selectTeam = new Button("Select Team");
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
		
		teamsTable = new Table();
		mainLayout.addComponent(teamsTable);
//		teamsTable.setCaption("User Teams");
		teamsTable.setWidth("100%");
		
		teamsContainer = new BeanItemContainer<UserMemeber>(UserMemeber.class);
		teamsTable.setContainerDataSource(teamsContainer);
		
		teamsTable.setColumnHeader("company", "Company");
		teamsTable.setColumnHeader("department", "Department");
		teamsTable.setColumnHeader("team", "Team");
		teamsTable.setColumnHeader("role", "Role");
		teamsTable.setColumnHeader("action", "Action");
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
				
				Button editButton = new Button("Edit");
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

				Button deleteButton = new Button("Delete");
				operationLayout.addComponents(deleteButton);
				deleteButton.setStyleName("link");
				deleteButton.addClickListener(e -> {
					presenter.deleteUserMemeber(elementData);
					
					presenter.initUserMemeberList();
				});

				return operationLayout;
			}
		});
		
		teamsTable.setVisibleColumns("company", "department", "team", "role", "action");

		return mainLayout;
	}
	// 用于显示客户基本信息
	public void initUserInfo(User user, List<UserMemeber> userMemebers) {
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
		
		teamsContainer.removeAllItems();
		teamsContainer.addAll(userMemebers);
		
		teamsTable.setPageLength(teamsTable.getItemIds().size());
	}
	
	public void setUserMemeberList(List<UserMemeber> userMemeberList) {
		teamsContainer.removeAllItems();
		teamsContainer.addAll(userMemeberList);
		
		teamsTable.setPageLength(teamsTable.getItemIds().size());
	}

	private void initEvent() {
		editUser.addClickListener(e -> {
			EditUserViewImpl window = context.getBean(EditUserViewImpl.class);
			window.getPresenter().findOne(presenter.getUser().getId());
			UI.getCurrent().addWindow(window);
		});
	}

	public UserInfoViewPresenter getPresenter() {
		return presenter;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
	}
}
