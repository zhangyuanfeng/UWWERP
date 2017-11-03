package com.bpt.ui.view.user.user.edit.info;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.FunctionMenuDef;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.entity.UserMenuAccess;
import com.bpt.service.FunctionMenuDefService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserMenuAccessService;
import com.bpt.service.UserService;

@Component
@Scope("prototype")
public class UserInfoViewPresenter {

	@Autowired
	private UserService userService;
	@Autowired
	private UserMemeberService userMemeberService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private FunctionMenuDefService functionMenuDefService;
	@Autowired
	private UserMenuAccessService userMenuAccessService;

	private UserInfoView userInfoView;

	private User user;

	public UserInfoViewPresenter() {

	}

	public UserInfoViewPresenter(UserInfoView userInfoView) {
		this.userInfoView = userInfoView;
	}

	public void findOne(Integer userId) {
		user = userService.findById(userId);

		Map<FunctionMenuDef, UserMenuAccess> accessSet = new HashMap<>();
		List<UserMenuAccess> accessList = userMenuAccessService.findByUser(user);
		for (UserMenuAccess access : accessList) {
			accessSet.put(access.getFunction(), access);
		}
		
		List<FunctionMenuDef> menuList = functionMenuDefService.findAll();
		List<UserMenuAccess> userMenuist = new ArrayList<>();
		UserMenuAccess userMenuAccess = null;
		for (FunctionMenuDef menu : menuList) {
			if (accessSet.containsKey(menu)) {
				userMenuAccess = accessSet.get(menu);
			} else {
				userMenuAccess = new UserMenuAccess();
				userMenuAccess.setUser(user);
				userMenuAccess.setFunction(menu);
				userMenuAccess.setAccessFlag(0);
			}
			userMenuist.add(userMenuAccess);
		}
		userInfoView.initUserInfo(user, userMemeberService.findByUser(user), userMenuist);
	}

	public User getUser() {
		return user;
	}

	// 2017-02-17 BE-44
	public List<Item> getRoleList() {
		ItemGroup itemGroup = itemGroupService.findByName("User Role");

		return itemService.findByItemGroup(itemGroup);
	}

	// 2017-02-17 BE-44
	public void initUserMemeberList() {
		userInfoView.setUserMemeberList(userMemeberService.findByUser(user));
	}

	// 2017-02-17 BE-44
	public void deleteUserMemeber(UserMemeber userMemeber) {
		userMemeberService.delete(userMemeber);
	}

	// 2017-09-15 ERP-219
	public void updateUserMenuAccess(UserMenuAccess userMenuAccess) {
		userMenuAccessService.save(userMenuAccess);
	}

	// 2017-09-15 ERP-219
	public void initUserMenuList() {

		Map<FunctionMenuDef, UserMenuAccess> accessSet = new HashMap<>();
		List<UserMenuAccess> accessList = userMenuAccessService.findByUser(user);
		for (UserMenuAccess access : accessList) {
			accessSet.put(access.getFunction(), access);
		}
		
		List<FunctionMenuDef> menuList = functionMenuDefService.findAll();
		List<UserMenuAccess> userMenuist = new ArrayList<>();
		UserMenuAccess userMenuAccess = null;
		for (FunctionMenuDef menu : menuList) {
			if (accessSet.containsKey(menu)) {
				userMenuAccess = accessSet.get(menu);
			} else {
				userMenuAccess = new UserMenuAccess();
				userMenuAccess.setUser(user);
				userMenuAccess.setFunction(menu);
				userMenuAccess.setAccessFlag(0);
			}
			userMenuist.add(userMenuAccess);
		}

		userInfoView.setUserMenuList(userMenuist);
	}
}
