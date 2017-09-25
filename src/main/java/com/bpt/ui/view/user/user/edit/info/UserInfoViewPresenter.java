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
		
		// 2017-09-15 ERP-219
		List<UserMenuAccess> userMenuist = new ArrayList<>();
		
		Map<Integer, UserMenuAccess> accessSet = new HashMap<>();
		List<UserMenuAccess> accessList = userMenuAccessService.findByUser(user);
		for(UserMenuAccess access : accessList) {
			if (access.getAccessFlag() != null && access.getAccessFlag().intValue() != 0) {
				accessSet.put(access.getFunction().getId(), access);
			}
		}
		
		List<FunctionMenuDef> menuList = functionMenuDefService.findAll();
		for(FunctionMenuDef menu : menuList) {
			if (accessSet.containsKey(menu.getId())) {
				userMenuist.add(accessSet.get(menu.getId()));
			} else {
				UserMenuAccess tmp = new UserMenuAccess();
				userMenuist.add(tmp);
				
				tmp.setUser(user);
				tmp.setFunction(menu);
				tmp.setAccessFlag(0);
			}
		}
		
		// 2017-02-17 BE-44
		userInfoView.initUserInfo(user, userMemeberService.findByUser(user), userMenuist);
	}

	public User getUser() {
		return user;
	}
	
	/**
	 * 更新客户信息
	 */
	public void updateUser() {
		user = userService.findById(user.getId());
		
		// 2017-09-15 ERP-219
		List<UserMenuAccess> userMenuist = new ArrayList<>();
		
		Map<Integer, UserMenuAccess> accessSet = new HashMap<>();
		List<UserMenuAccess> accessList = userMenuAccessService.findByUser(user);
		for(UserMenuAccess access : accessList) {
			if (access.getAccessFlag() != null && access.getAccessFlag().intValue() != 0) {
				accessSet.put(access.getFunction().getId(), access);
			}
		}
		
		List<FunctionMenuDef> menuList = functionMenuDefService.findAll();
		for(FunctionMenuDef menu : menuList) {
			if (accessSet.containsKey(menu.getId())) {
				userMenuist.add(accessSet.get(menu.getId()));
			} else {
				UserMenuAccess tmp = new UserMenuAccess();
				userMenuist.add(tmp);
				
				tmp.setUser(user);
				tmp.setFunction(menu);
				tmp.setAccessFlag(0);
			}
		}
		
		userInfoView.initUserInfo(user, userMemeberService.findByUser(user), userMenuist);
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
		List<UserMenuAccess> userMenuist = new ArrayList<>();
		
		Map<Integer, UserMenuAccess> accessSet = new HashMap<>();
		List<UserMenuAccess> accessList = userMenuAccessService.findByUser(user);
		for(UserMenuAccess access : accessList) {
			if (access.getAccessFlag() != null && access.getAccessFlag().intValue() != 0) {
				accessSet.put(access.getFunction().getId(), access);
			}
		}
		
		List<FunctionMenuDef> menuList = functionMenuDefService.findAll();
		for(FunctionMenuDef menu : menuList) {
			if (accessSet.containsKey(menu.getId())) {
				userMenuist.add(accessSet.get(menu.getId()));
			} else {
				UserMenuAccess tmp = new UserMenuAccess();
				userMenuist.add(tmp);
				
				tmp.setUser(user);
				tmp.setFunction(menu);
				tmp.setAccessFlag(0);
			}
		}
		
		userInfoView.setUserMenuList(userMenuist);
	}
}
