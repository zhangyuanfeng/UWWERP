package com.bpt.ui.view.user.user.query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bpt.entity.User;

public interface QueryUserView {

	public void setPresenter(QueryUserPresenterImpl presenter);

	public void delete(Integer userId);

	public QueryUserPresenterImpl getPresenter();

	public void search();

	public void showPartyList(Page<User> list);

	public Pageable getPageable();
}
