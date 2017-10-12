package com.bpt.ui.view.user.user.edit.info;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.entity.UserMenuAccess;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.user.edit.EditUserViewImpl;
import com.bpt.ui.view.user.user.query.QueryUserViewImpl;
import com.bpt.ui.view.user.user.team.AfterEditUserMemeber;
import com.bpt.ui.view.user.user.team.AfterSelectTeam;
import com.bpt.ui.view.user.user.team.EditUserMemeberWindow;
import com.bpt.ui.view.user.user.team.SelectTreamWindow;
import com.bpt.util.ERPPanel;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = UserInfoView.USER_INFO_VIEW)
public class UserInfoView extends CustomComponent implements BaseView {

	public final static String USER_INFO_VIEW = "userInfoView";

	private UserInfoViewPresenter presenter;

	private ApplicationContext context;

	private Label userid;
	private Label password;
	private Label firstname;
	private Label lastname;
	private Label mobile;
	private Label email;
	private Label isActived;

	private Button editUser;

	private GridLayout parytInfo;

	// 2017-02-17 BE-44
	private Table teamsTable;
	private BeanItemContainer<UserMemeber> teamsContainer;
	private Table menusTable;
	private BeanItemContainer<UserMenuAccess> menusContainer;

	private EditUserMemeberWindow editUserMemeberWindow;
	
	public UserInfoView(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(UserInfoViewPresenter.class, this);
		initUI();
		initEvent();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		// 用户信息布局
		ERPPanel userInfoLayout = buildUserInfo();
		mainLayout.addComponent(userInfoLayout);

		// 团队信息
		ERPPanel teamsInfoLayout = buildTeamsInfo();
		teamsInfoLayout.setSpacing(true);
		mainLayout.addComponent(teamsInfoLayout);
		
		// 菜单信息
		ERPPanel functionMenuLayout = buildFunctionMenu();
		functionMenuLayout.setSpacing(true);
		mainLayout.addComponent(functionMenuLayout);
	}

	// 基本信息
	private ERPPanel buildUserInfo() {
		ERPPanel panel = new ERPPanel();
		panel.setSizeUndefined();
		panel.setHeader(StringConstants.USER_INFO);

		// 编辑
		editUser = new Button(StringConstants.EDIT_USER);
		editUser.addStyleName("erp-btn erp-dark");
		panel.addHeaderBtns(editUser);

		// 客户基本信息
		parytInfo = new GridLayout(2, 7);
		parytInfo.setWidth("400px");
		parytInfo.addStyleName("erp-form-view");
		// parytInfo.setSizeUndefined();
		panel.addBodyContent(parytInfo);

		Label useridLabel = new Label(StringConstants.USER_ACCOUNT + ":");
		useridLabel.addStyleName("erp-control-label");
		userid = new Label();
		userid.addStyleName("erp-form-control");
		parytInfo.addComponent(useridLabel, 0, 0);
		parytInfo.addComponent(userid, 1, 0);

		Label passwordLabel = new Label(StringConstants.USER_PWD + ":");
		passwordLabel.addStyleName("erp-control-label");
		password = new Label();
		password.addStyleName("erp-form-control");
		parytInfo.addComponent(passwordLabel, 0, 1);
		parytInfo.addComponent(password, 1, 1);

		Label firstnameLabel = new Label(StringConstants.USER_FIRSTNAME + ":");
		firstnameLabel.addStyleName("erp-control-label");
		firstname = new Label();
		firstname.addStyleName("erp-form-control");
		parytInfo.addComponent(firstnameLabel, 0, 2);
		parytInfo.addComponent(firstname, 1, 2);

		Label lastnameLabel = new Label(StringConstants.USER_LASTNAME + ":");
		lastnameLabel.addStyleName("erp-control-label");
		lastname = new Label();
		lastname.addStyleName("erp-form-control");
		parytInfo.addComponent(lastnameLabel, 0, 3);
		parytInfo.addComponent(lastname, 1, 3);

		Label mobileLabel = new Label(StringConstants.USER_MOBILE + ":");
		mobileLabel.addStyleName("erp-control-label");
		mobile = new Label();
		mobile.addStyleName("erp-form-control");
		parytInfo.addComponent(mobileLabel, 0, 4);
		parytInfo.addComponent(mobile, 1, 4);

		Label emailLabel = new Label(StringConstants.USER_EMAIL + ":");
		emailLabel.addStyleName("erp-control-label");
		email = new Label();
		email.addStyleName("erp-form-control");
		parytInfo.addComponent(emailLabel, 0, 5);
		parytInfo.addComponent(email, 1, 5);

		Label isActivedLabel = new Label("isActived");
		isActivedLabel.addStyleName("erp-control-label");
		isActived = new Label();
		isActived.addStyleName("erp-form-control");
		parytInfo.addComponent(isActivedLabel, 0, 6);
		parytInfo.addComponent(isActived, 1, 6);

		return panel;
	}

	// 团队信息
	public ERPPanel buildTeamsInfo() {
		ERPPanel panel = new ERPPanel();
		panel.setHeader(StringConstants.USER_TEAM);
		panel.setPanelHeight("550");

		// 添加团队信息
		Button selectTeam = new Button(StringConstants.Select_Team);
		selectTeam.addStyleName("erp-btn erp-primary");
		selectTeam.setIcon(FontAwesome.PLUS);
		panel.addHeaderBtns(selectTeam);
		selectTeam.addClickListener(e -> {
			AfterSelectTeam prvAfter = new AfterSelectTeam() {
				@Override
				public void afterSelected(List<UserMemeber> userMemebers) {
					teamsContainer.addAll(userMemebers);
					teamsTable.setPageLength(teamsContainer.size());
				}
			};

			SelectTreamWindow window = context.getBean(SelectTreamWindow.class, presenter.getUser(),
					teamsContainer.getItemIds(), presenter.getRoleList(), prvAfter);
			UI.getCurrent().addWindow(window);
		});

		// 表格
		teamsTable = new Table();
		teamsTable.addStyleName("erp-table erp-table-striped");
		teamsTable.setWidth("100%");
		panel.addBodyContent(teamsTable);
		// teamsTable.setCaption("User Teams");

		teamsContainer = new BeanItemContainer<UserMemeber>(UserMemeber.class);
		teamsTable.setContainerDataSource(teamsContainer);

		teamsTable.setColumnHeader("company", StringConstants.DEPARTMENT_COMPANY);
		teamsTable.setColumnHeader("department", StringConstants.TEAM_DEPARTMENT);
		teamsTable.setColumnHeader("team", StringConstants.TEAM);
		teamsTable.setColumnHeader("role", StringConstants.USER_ROLE);
		teamsTable.setColumnHeader("action", StringConstants.ACTION);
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
				if (elementData.getTeam() == null || elementData.getTeam().getDepartment() == null
						|| elementData.getTeam().getDepartment().getCompany() == null)
					return new Label("");
				return new Label(elementData.getTeam().getDepartment().getCompany().getCompanyName());
			}
		});

		teamsTable.addGeneratedColumn("department", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserMemeber elementData = (UserMemeber) itemId;
				if (elementData.getTeam() == null || elementData.getTeam().getDepartment() == null)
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

				Button editButton = new Button(StringConstants.EDIT);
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
				// 删除所属的Team
				ConfirmButton deleteButton = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				operationLayout.addComponents(deleteButton);
				deleteButton.setStyleName("link");
				deleteButton.addClickListener(e -> {
					deleteTeam(elementData);
				});

				return operationLayout;
			}
		});

		teamsTable.setVisibleColumns("company", "department", "team", "role", "action");

		return panel;
	}

	public void deleteTeam(UserMemeber elementData) {
		presenter.deleteUserMemeber(elementData);
		presenter.initUserMemeberList();
	}
	
	// 菜单信息
	public ERPPanel buildFunctionMenu() {
		ERPPanel panel = new ERPPanel();
		panel.setHeader(StringConstants.USER_MENU);
		panel.setPanelHeight("450");

		// 表格
		menusTable = new Table();
		menusTable.addStyleName("erp-table erp-table-striped");
		menusTable.setWidth("100%");
		panel.addBodyContent(menusTable);

		menusContainer = new BeanItemContainer<UserMenuAccess>(UserMenuAccess.class);
		menusTable.setContainerDataSource(menusContainer);

		menusTable.setColumnHeader("function", "Function Menu");
		menusTable.setColumnHeader("accessFlag", "Allow Access");
		menusTable.setColumnHeader("action", StringConstants.ACTION);
		menusTable.setPageLength(3);

		menusTable.addGeneratedColumn("function", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserMenuAccess elementData = (UserMenuAccess) itemId;
				if (elementData.getFunction() == null)
					return new Label("");
				return new Label(StringUtils.ObjectToString(elementData.getFunction().getMenuViewName()));
			}
		});

		menusTable.addGeneratedColumn("accessFlag", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserMenuAccess elementData = (UserMenuAccess) itemId;
				if (elementData.getAccessFlag() == null || elementData.getAccessFlag().intValue() == 0)
					return new Label("N");
				return new Label("Y");
			}
		});

		menusTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserMenuAccess elementData = (UserMenuAccess) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				
				String caption = "Turn off";
				if (elementData.getAccessFlag() == null || elementData.getAccessFlag().intValue() == 0)
					caption = "Open";
				
				String confirmInfo = "Turn off access.";
				if (elementData.getAccessFlag() == null || elementData.getAccessFlag().intValue() == 0)
					confirmInfo = "Open access.";
				
				// 删除所属的Team
				ConfirmButton deleteButton = new ConfirmButton(caption, confirmInfo);
				operationLayout.addComponents(deleteButton);
				deleteButton.setStyleName("link");
				deleteButton.addClickListener(e -> {
					if (elementData.getAccessFlag() == null || elementData.getAccessFlag().intValue() == 0)
						elementData.setAccessFlag(1);
					else
						elementData.setAccessFlag(0);
					
					updateUserMenuAccess(elementData);
				});

				return operationLayout;
			}
		});

		menusTable.setVisibleColumns("function", "accessFlag", "action");

		return panel;
	}
	
	public void updateUserMenuAccess(UserMenuAccess elementData) {
		presenter.updateUserMenuAccess(elementData);
		presenter.initUserMenuList();
	}
	
	// 用于显示客户基本信息
	public void initUserInfo(User user, List<UserMemeber> userMemebers, List<UserMenuAccess> userMenuist) {
		if (user.getUserid() != null)
			userid.setValue(user.getUserid());

		if (user.getPassword() != null)
			password.setValue(user.getPassword());

		if (user.getFirstname() != null)
			firstname.setValue(user.getFirstname());

		if (user.getLastname() != null)
			lastname.setValue(user.getLastname());

		if (user.getMobile() != null)
			mobile.setValue(user.getMobile());

		if (user.getEmail() != null)
			email.setValue(user.getEmail());

		if (user.getIsActived() != null)
			isActived.setValue(user.getIsActived() == true ? "Active" : "DeActive");

		teamsContainer.removeAllItems();
		teamsContainer.addAll(userMemebers);

		teamsTable.setPageLength(teamsTable.getItemIds().size());
		
		menusContainer.removeAllItems();
		menusContainer.addAll(userMenuist);
		
		menusTable.setPageLength(menusContainer.getItemIds().size());
	}

	public void setUserMemeberList(List<UserMemeber> userMemeberList) {
		teamsContainer.removeAllItems();
		teamsContainer.addAll(userMemeberList);

		teamsTable.setPageLength(teamsTable.getItemIds().size());
	}
	
	public void setUserMenuList(List<UserMenuAccess> userMenuList) {
		menusContainer.removeAllItems();
		menusContainer.addAll(userMenuList);
		
		menusTable.setPageLength(menusContainer.getItemIds().size());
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
	}

	@Override
	public String getPathName() {
		return "User details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USER;
	}

	@Override
	public String getViewName() {
		return USER_INFO_VIEW;
	}

	@Override
	public String getParentViewName() {
		return QueryUserViewImpl.USER_VIEW;
	}
}
