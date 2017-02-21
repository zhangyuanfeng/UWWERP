package com.bpt.ui.view.user.user.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.User;
import com.bpt.service.UserService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditUserPresenterImpl implements EditUserPresenter {

	private User user;
	private EditUserView editUserView;

	@Autowired
	private UserService userService;

	public EditUserPresenterImpl(EditUserView editUserView) {
		this.editUserView = editUserView;
	}

	public void findOne(Integer id) {
		user = userService.findById(id);
		
		editUserView.initUser(user);
	}
	
	public boolean isExist() {
		User temp = userService.findByUserid(user.getUserid());
		
		if (temp != null && temp.getId() != temp.getId()) {
			return false;
		}
		
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			userService.save(user);
			editUserView.showInfo(StringConstants.EDIT_SUCESSFUL);
			
			editUserView.submitAfter();
		} else {
			editUserView.showInfo(StringConstants.USER_ACCOUNT_ALREADY_EXISTS);
			editUserView.submitEnable();
		}
	}

	@Override
	public void delete() {

	}

	@Override
	public User getUser() {
		return user;
	}
}
