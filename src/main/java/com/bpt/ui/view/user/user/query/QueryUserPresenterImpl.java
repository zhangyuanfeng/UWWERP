package com.bpt.ui.view.user.user.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.bpt.entity.User;
import com.bpt.service.UserService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryUserPresenterImpl implements QueryUserPresneter {

	@Autowired
	private UserService userService;

	private QueryUserView userView;

	public QueryUserPresenterImpl() {

	}

	public QueryUserPresenterImpl(QueryUserViewImpl userView) {
		this.userView = userView;
	}

	public void findAll() {
		Page<User> list = userService.findAll(userView.getPageable());
		userView.showPartyList(list);
	}

	public void delete(Integer userId) {
		userService.delete(userId);
		Page<User> list = userService.findAll(userView.getPageable());
		userView.showPartyList(list);
	}

	public void search(String condition) {
		if (condition.isEmpty()) {
			userView.showPartyList(userService.findAll(userView.getPageable()));
		} else {
			Page<User> list = userService.queryByCondition(KeyDecodeUtil.decode(condition), userView.getPageable());
			userView.showPartyList(list);
		}
	}
}
