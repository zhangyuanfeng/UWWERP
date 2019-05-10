package com.bpt.ui.menu;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.configuration.FtpConfiguration;
import com.bpt.entity.CommodityGroup;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.service.CommodityGroupService;
import com.bpt.service.CommodityGroupTeamMappingService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserMenuAccessService;
import com.bpt.ui.MainUI;
import com.bpt.ui.event.LogoutEvent;
import com.bpt.ui.event.UpdateUserEvent;
import com.bpt.ui.menu.user.UpdateUserWindow;
import com.bpt.ui.view.ViewType;
import com.bpt.ui.view.physical.PhysicalType;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.google.common.eventbus.Subscribe;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.ThemeResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Image;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.ui.themes.ValoTheme;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;

/**
 * 菜单页，根据用户的选择来导航视图
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@org.springframework.stereotype.Component
@Scope("prototype")
public final class MainMenu extends CustomComponent {

	// private MenuItem menuItem;
	private Label userName;
	private Image picture;
	private Button action;
	private VerticalLayout left;
	private CssLayout mainLayout;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private CommodityGroupService commodityGroupService;
	@Autowired
	private CommodityGroupTeamMappingService commodityGroupTeamMappingService;
	@Autowired
	private FtpConfiguration ftpConfiguration;
	@Autowired
	private UserMenuAccessService umaSvc;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;
	@Autowired
	private UserMemeberService userMemeberService;

	// 当前选中菜单
	private MenuItemButton selectedButton;
	// 当前选中二级菜单
	private ChildMenuItemButton selectedChildMenuItem;

	private List<UserMemeber> userMemebers;

	private static final Logger logger = LoggerFactory.getLogger(MainMenu.class);

	@PostConstruct
	private void init() {
		// 获取当前登录人员的团队信息，用于生成相关菜单
		userMemebers = userMemeberService.findByUser(getCurrentUser());

		// 设置菜单样式
		setPrimaryStyleName("valo-menu");
		// 添加样式
		if (ftpConfiguration.getStage() != null
				&& ftpConfiguration.getStage().equalsIgnoreCase(StringConstants.SERVER_UAT)) {
			setStyleName("erp-sidebar2");
		}
		if (ftpConfiguration.getStage() != null
				&& ftpConfiguration.getStage().equalsIgnoreCase(StringConstants.SERVER_BP)) {
			setStyleName("erp-sidebar2");
		} else {
			setStyleName("erp-sidebar");
		}

		setSizeUndefined();
		// 为菜单页添加内容
		setCompositionRoot(buildMenuContent());

		initUser();

		MainUI.getEventBus().register(this);

		// 存到到UI中，部分界面查询数据可以将它作为条件。
		UI.getCurrent().setData(this);
	}

	@Subscribe
	public void userUpdateEvent(final UpdateUserEvent event) {
		initUser();
	}

	/**
	 * 构建菜单的内容
	 * 
	 * @return
	 */
	private Component buildMenuContent() {
		mainLayout = new CssLayout();

		mainLayout.addStyleName("erp-sidebar-show");
		mainLayout.setHeight("100%");
		// 添加样式
		if (ftpConfiguration.getStage() != null
				&& ftpConfiguration.getStage().equalsIgnoreCase(StringConstants.SERVER_UAT)) {
			setStyleName("erp-sidebar2");
		}
		if (ftpConfiguration.getStage() != null
				&& ftpConfiguration.getStage().equalsIgnoreCase(StringConstants.SERVER_BP)) {
			setStyleName("erp-sidebar2");
		} else if (ftpConfiguration.getStage() != null
				&& ftpConfiguration.getStage().equalsIgnoreCase(StringConstants.SERVER_BPT)) {
			setStyleName("erp-sidebar3");
		} else {
			setStyleName("erp-sidebar");
		}
		left = buildMenuLeft();
		mainLayout.addComponent(left);

		Button right = buildMenuRight();
		mainLayout.addComponent(right);

		return mainLayout;
	}

	// 主菜单右侧的开关按钮
	private Button buildMenuRight() {

		action = new Button();
		action.setWidth("");
		action.setHeight("");
		action.setIcon(FontAwesome.ANGLE_DOUBLE_LEFT);
		action.addStyleName("erp-btn erp-dark erp-sidebar-toggle");
		action.addClickListener(e -> {
			if (mainLayout.getStyleName().equals("erp-sidebar-show")) {
				mainLayout.removeStyleName("erp-sidebar-show");
				mainLayout.addStyleName("erp-sidebar-hide");

				action.setIcon(FontAwesome.ANGLE_DOUBLE_RIGHT);
			} else if (mainLayout.getStyleName().equals("erp-sidebar-hide")) {
				mainLayout.removeStyleName("erp-sidebar-hide");
				mainLayout.addStyleName("erp-sidebar-show");
				action.setIcon(FontAwesome.ANGLE_DOUBLE_LEFT);
			}

		});
		return action;

	}

	// 左侧的菜单栏
	private VerticalLayout buildMenuLeft() {
		VerticalLayout menuContent = new VerticalLayout();
		menuContent.addStyleName(ValoTheme.MENU_PART);
		// menuContent.addStyleName("no-vertical-drag-hints");
		// menuContent.addStyleName("no-horizontal-drag-hints");
		menuContent.setWidth("200px");
		menuContent.setHeight("100%");

		// 添加系统logo
		menuContent.addComponent(buildSidebarHeader());
		// 用户信息
		menuContent.addComponent(buildUserMenu());

		// 资源搜索框
		ComboBox cb = buildresourceComboBox();
		menuContent.addComponent(cb);

		// 系统菜单
		Component menus = buildMenuItems();
		menuContent.addComponent(menus);
		menuContent.setExpandRatio(menus, 1.0f);
		// 退出菜单
		ViewType view = ViewType.getByViewName("signout");
		MenuItemButton menuItemComponent = new MenuItemButton(view);
		menuItemComponent.addStyleName("erp-menu-signout ");
		menuContent.addComponent(menuItemComponent);

		return menuContent;
	}

	private ComboBox buildresourceComboBox() {
		BeanItemContainer<ResourceMapper> container = new BeanItemContainer<>(ResourceMapper.class);

		ComboBox comboBox = new ComboBox();
		comboBox.setWidth("100%");
		comboBox.addStyleName("erp-form-control");
		comboBox.setInputPrompt("ResourceRef");
		comboBox.setContainerDataSource(container);
		comboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		comboBox.setItemCaptionPropertyId("resourceRef");
		comboBox.setNullSelectionAllowed(false);
		// 开启新增功能，但是并不新增记录，而是利用它对Enter按键的监听功能
		comboBox.setNewItemsAllowed(true);
		comboBox.setNewItemHandler((resourceRef) -> {
			container.removeAllItems();
			if (resourceRef == null || resourceRef.isEmpty())
				return;

			// 它会把输入的字符串传递过来
			container.addAll(contractresourceService.queryByResourceRefAndCounterPartyRef(resourceRef));

		});

		comboBox.addValueChangeListener((e) -> {
			if (comboBox.isEmpty())
				return;

			// 跳转的合同界面
			ResourceMapper resourceMapper = (ResourceMapper) comboBox.getValue();

			UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.initData(contractService.findById(resourceMapper.getContractId()));
		});

		return comboBox;
	}

	/**
	 * 创建系统标题 logo栏,展示当前系统名称logo
	 */
	private Component buildSidebarHeader() {
		final Label title = new Label();
		if (ftpConfiguration.getStage() != null
				&& ftpConfiguration.getStage().equalsIgnoreCase(StringConstants.SERVER_UAT)) {
			title.setValue("ERP-UAT");
		} else {
			title.setValue(applicationConfiguration.getDefaultIntLE().getCompanyCode() + " ERP");
		}
		title.addStyleName("erp-sidebar-header");
		return title;
	}

	/**
	 * 创建用户信息，展示当前登录的用户
	 * 
	 * @return
	 */
	private Component buildUserMenu() {

		CssLayout bar = new CssLayout();
		bar.addStyleName("erp-user-menu");

		// 头像
		picture = new Image(null, new ThemeResource("img/profile-pie-300px.jpg"));
		picture.addStyleName("erp-user-menu-img");
		bar.addComponent(picture);

		// 获取当前用户
		User user = getCurrentUser();
		VaadinSession.getCurrent().setAttribute(User.class.getName(), user);
		userName = new Label(user.getLastname() + user.getFirstname());
		userName.addStyleName("erp-user-menu-label");
		bar.addComponent(userName);

		// 头像编辑
		Button edit = new Button();
		edit.setIcon(FontAwesome.COG);
		edit.addStyleName("erp-btn erp-user-menu-btn");
		bar.addComponent(edit);
		edit.addClickListener(e -> {

			UpdateUserWindow window = context.getBean(UpdateUserWindow.class);
			UI.getCurrent().addWindow(window);
			window.addCloseListener(new CloseListener() {
				@Override
				public void windowClose(CloseEvent e) {
					initUser();
				}
			});
		});

		return bar;
	}

	public void initUser() {
		User user = getCurrentUser();
		// 姓名
		if (user.getFirstname() != null)
			userName.setValue(user.getLastname() + user.getFirstname());
		// 图片
		if (user.getPicture() != null) {
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			try {
				ftpService.retrieveFile("user", user.getPicture(), outputStream);
				StreamResource.StreamSource source = new StreamResource.StreamSource() {
					@Override
					public InputStream getStream() {

						return new ByteArrayInputStream(outputStream.toByteArray());
					}
				};
				picture.setSource(new StreamResource(source, user.getPicture()));
			} catch (Exception e) {
				NotificationUtil.error(e.getMessage());
			}
		} else {
			picture.setSource(new ThemeResource("img/profile-pic-300px.jpg"));
		}
	}

	/**
	 * 创建菜单项
	 * 
	 * @return
	 */
	private Component buildMenuItems() {

		VerticalLayout menuItems = new VerticalLayout();
		menuItems.setSizeFull();
		menuItems.addStyleName("valo-menuitems");
		menuItems.addStyleName("erp-menu");

		// boolean displayFinance = false;
		// boolean displayOrganization=false;
		// boolean displayCompany=false;
		// 左侧Finance栏只有在 PSU财务部 Team的人登陆以后才可以看到
		// List<UserMemeber> list =
		// userMemeberService.findByUser(getCurrentUser());
		// if (!ObjectUtils.isEmpty(list)) {
		// for (UserMemeber tmp : list) {
		// if (tmp.getTeam() != null) {
		// CompanyTeam team = tmp.getTeam();
		// if (!StringUtils.isTrimEmpty(team.getName()) &&
		// team.getName().indexOf(StringConstants.FINANCE_TEAM) != -1) {
		// displayFinance = true;
		// }
		// //只有team中系统管理员才可以看单到organization栏
		// if(!StringUtils.isTrimEmpty(team.getName()) &&
		// team.getName().startsWith("系统管理")){
		// displayOrganization=true;
		// }
		// if (!StringUtils.isTrimEmpty(team.getName()) &&
		// team.getName().indexOf(StringConstants.COMPANY_EDIT_TEAM) != -1) {
		// displayCompany = true;
		// }
		// }
		// }
		// }

		// 原有的菜单（除之前的physical）
		for (final ViewType view : ViewType.values()) {
			if (!view.getViewName().equals("signout")) {
				// 左侧Finance栏只有在 PSU财务部 Team的人登陆以后才可以看到
				// if (view.getViewName().equals(FinanceView.FINANCE_VIEW) &&
				// !displayFinance) {
				// continue;
				// }
				// //只有team中系统管理员才可以看单到organization栏
				// if (view.getViewName().equals(UserMemberView.USERMEMBER_VIEW)
				// && !displayOrganization) {
				// continue;
				// }
				//
				// if
				// (view.getViewName().equals(CompanyTypeView.COMPANYTYPE_VIEW)
				// && !displayCompany) {
				// continue;
				// }

				if (umaSvc.isAllowed(getCurrentUser(), view.getViewName(), 1)) {
					MenuItemButton menuItemComponent = new MenuItemButton(view);
					menuItems.addComponent(menuItemComponent);
					if (view == ViewType.HOME) {
						selectedButton = menuItemComponent;
						selectedButton.addStyleName("erp-menu-item-selected");
					}
				}

			}
		}

		// 新增的菜单（physial替换的品种）
		List<CommodityGroup> commodityGroups = findCommodityGroup();
		int i = 1;
		for (CommodityGroup commodityGroup : commodityGroups) {
			MenuItemButton menuItemComponent = new MenuItemButton(commodityGroup);
			menuItems.addComponent(menuItemComponent, i);
			i++;
		}

		return menuItems;

	}

	/**
	 * 获取品种超类列表
	 * 
	 * @return
	 */
	private List<CommodityGroup> findCommodityGroup() {
		List<CommodityGroup> commodityGroups = commodityGroupService.findAll();
		if (isSpecialDepartment()) {
			return commodityGroups;
		}

		List<CommodityGroup> tempCommodityGroups = new ArrayList<>();
		// 如不属于特殊部门则加载相关的品种
		for (UserMemeber userMemeberm : userMemebers) {
			tempCommodityGroups
					.addAll(commodityGroupTeamMappingService.findCommodityGroupByCompanyTeam(userMemeberm.getTeam()));
		}

		List<CommodityGroup> targetCommodityGroups = new ArrayList<>();
		for (CommodityGroup commodityGroup : commodityGroups) {
			if (tempCommodityGroups.contains(commodityGroup)) {
				targetCommodityGroups.add(commodityGroup);
			}
		}

		return targetCommodityGroups;
	}

	private List<CompanyTeam> findCompanyTeam(CommodityGroup commodityGroup) {
		List<CompanyTeam> companyTeams = commodityGroupTeamMappingService
				.findCompanyTeamByCommodityGroup(commodityGroup);
		if (isSpecialDepartment()) {
			return companyTeams;
		}

		// 不是特殊部门需要过滤
		List<CompanyTeam> tempCompanyTeams = new ArrayList<>();
		for (CompanyTeam companyTeam : companyTeams) {
			// 假设不存在
			boolean flag = false;
			for (UserMemeber userMemeberm : userMemebers) {
				if (companyTeam.equals(userMemeberm.getTeam())) {
					flag = true;
					break;
				}
			}
			if (!flag) {
				tempCompanyTeams.add(companyTeam);
			}
		}
		companyTeams.removeAll(tempCompanyTeams);
		return companyTeams;
	}

	/**
	 * 判断是否为特殊的部门
	 */
	private boolean isSpecialDepartment() {
		for (UserMemeber userMemeberm : userMemebers) {
			if (userMemeberm.getTeam().getDepartment().getIsSpecial()) {
				return true;
			}
		}
		return false;
	}

	// 一级菜单数据：品种超类
	private CommodityGroup commodityGroup;

	// 二级菜单数据：团队
	private CompanyTeam companyTeam;

	private void openPhysicalView(CommodityGroup commodityGroup, CompanyTeam companyTeam) {
		this.commodityGroup = commodityGroup;
		this.companyTeam = companyTeam;
		UI.getCurrent().getNavigator().navigateTo(PhysicalView.PHYSICAL_VIEW);
	}

	public Integer getCompanyTeamId() {
		if (companyTeam != null)
			return companyTeam.getId();
		else
			return null;
	}

	public String getCompanyTeamName() {
		if (companyTeam != null)
			return companyTeam.getName();
		return "";
	}

	public String getCommodityGroupName() {
		if (commodityGroup != null)
			return commodityGroup.getName();
		return "";
	}

	public Integer getCommodityGroupId() {
		return commodityGroup.getId();
	}

	/**
	 * 菜单子项
	 * 
	 * @author dell9010
	 *
	 */
	public final class MenuItemButton extends CustomComponent {

		private boolean isOpen = false;

		private CommodityGroup commodityGroup;
		private List<CompanyTeam> companyTeams;

		public MenuItemButton(CommodityGroup commodityGroup) {
			this.commodityGroup = commodityGroup;
			setStyleName("erp-menu-item");
			CssLayout layout = new CssLayout();
			// 含有子级菜单
			layout.addStyleName("erp-menu-item-hasChild");
			layout.setWidth("100%");
			setCompositionRoot(layout);

			// 图标
			Label icon = new Label((FontAwesome.LIST).getHtml(), ContentMode.HTML);
			icon.setWidth("30px");
			icon.addStyleName("erp-menu-item-icon");
			layout.addComponent(icon);

			// 名称
			// Label name = new Label(view.getCaption(), ContentMode.HTML);
			Button name = new Button(commodityGroup.getName());
			name.setWidth("");
			name.addStyleName("erp-menu-item-name");
			layout.addComponent(name);

			CssLayout childListlayout = new CssLayout();
			childListlayout.addStyleName("erp-menu-item-children");
			layout.addComponent(childListlayout);

			companyTeams = findCompanyTeam(commodityGroup);
			for (CompanyTeam companyTeam : companyTeams) {
				ChildMenuItemButton childItem = new ChildMenuItemButton(commodityGroup, companyTeam);
				childListlayout.addComponent(childItem);
			}

			name.addClickListener(e -> {

				if (this != selectedButton) {
					selectedButton.removeStyleName("erp-menu-item-selected");
					selectedButton = this;
					addStyleName("erp-menu-item-selected");
				}
				// 如有子级，点击展开

				if (isOpen) {
					layout.removeStyleName("toggled");
					isOpen = false;
				} else {
					layout.addStyleName("toggled");
					isOpen = true;
				}

				// 如果只有一个团队直接打开界面
				if (companyTeams.size() == 1) {
					openPhysicalView(commodityGroup, companyTeams.get(0));
				}
			});
		}

		public MenuItemButton(final ViewType view) {
			setStyleName("erp-menu-item");

			CssLayout layout = new CssLayout();
			// 含有子级菜单
			if (view.getViewName().equals("physicalView")) {
				layout.addStyleName("erp-menu-item-hasChild");
			}
			layout.setWidth("100%");
			setCompositionRoot(layout);

			// 图标
			Label icon = new Label(((FontAwesome) view.getIcon()).getHtml(), ContentMode.HTML);
			icon.setWidth("30px");
			icon.addStyleName("erp-menu-item-icon");
			layout.addComponent(icon);

			// 名称
			// Label name = new Label(view.getCaption(), ContentMode.HTML);
			Button name = new Button(view.getCaption());
			name.setWidth("");
			name.addStyleName("erp-menu-item-name");
			layout.addComponent(name);

			// 提示
			// layout.addLayoutClickListener(e -> {
			name.addClickListener(e -> {
				if (view.getViewName().equals("signout")) {
					MainUI.getEventBus().post(new LogoutEvent());
				} else {
					if (this != selectedButton) {
						selectedButton.removeStyleName("erp-menu-item-selected");
						selectedButton = this;
						addStyleName("erp-menu-item-selected");
					}
					// 如有子级，点击展开
					if (view.getViewName().equals("physicalView")) {
						if (isOpen) {
							layout.removeStyleName("toggled");
							isOpen = false;
						} else {
							layout.addStyleName("toggled");
							isOpen = true;
						}
					}
					commodityGroup = null;
					companyTeam = null;
					UI.getCurrent().getNavigator().navigateTo(view.getViewName());

				}
			});

			// 生成子级菜单
			if (view.getViewName().equals("physicalView")) {
				CssLayout childListlayout = new CssLayout();
				childListlayout.addStyleName("erp-menu-item-children");
				layout.addComponent(childListlayout);

				for (PhysicalType manageType : PhysicalType.values()) {
					if (umaSvc.isAllowed(getCurrentUser(), manageType.getViewName(), 2)) {
						ChildMenuItemButton childItem = new ChildMenuItemButton(manageType);
						childListlayout.addComponent(childItem);
					}
				}
			}

		}

	}

	// 二级菜单子项
	public final class ChildMenuItemButton extends CustomComponent {
		private CommodityGroup commodityGroup;
		private CompanyTeam companyTeam;

		public ChildMenuItemButton(CommodityGroup commodityGroup, CompanyTeam companyTeam) {
			this.commodityGroup = commodityGroup;
			this.companyTeam = companyTeam;

			CssLayout childlayout = new CssLayout();
			childlayout.addStyleName("erp-menu-item");
			childlayout.setWidth("100%");
			setCompositionRoot(childlayout);

			// 名称
			Label modluleLabel = new Label(companyTeam.getName(), ContentMode.HTML);
			modluleLabel.addStyleName("erp-menu-item-name");
			childlayout.addComponent(modluleLabel);
			// 点击切换页面
			childlayout.addLayoutClickListener(e -> {
				if (this != selectedChildMenuItem && selectedChildMenuItem != null) {
					selectedChildMenuItem.removeStyleName("erp-menu-item-selected");
					selectedChildMenuItem = this;
					addStyleName("erp-menu-item-selected");
				} else {
					selectedChildMenuItem = this;
					addStyleName("erp-menu-item-selected");
				}

				openPhysicalView(commodityGroup, companyTeam);
			});
		}

		public ChildMenuItemButton(final PhysicalType manageType) {

			CssLayout childlayout = new CssLayout();
			childlayout.addStyleName("erp-menu-item");
			childlayout.setWidth("100%");
			setCompositionRoot(childlayout);

			// 名称
			Label modluleLabel = new Label(manageType.getModule(), ContentMode.HTML);
			modluleLabel.addStyleName("erp-menu-item-name");
			childlayout.addComponent(modluleLabel);
			// 点击切换页面
			childlayout.addLayoutClickListener(e -> {
				if (this != selectedChildMenuItem && selectedChildMenuItem != null) {
					selectedChildMenuItem.removeStyleName("erp-menu-item-selected");
					selectedChildMenuItem = this;
					addStyleName("erp-menu-item-selected");
				} else {
					selectedChildMenuItem = this;
					addStyleName("erp-menu-item-selected");
				}
				UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
			});
		}
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
