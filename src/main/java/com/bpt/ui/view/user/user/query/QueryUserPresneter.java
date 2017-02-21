package com.bpt.ui.view.user.user.query;

public interface QueryUserPresneter {
	
	public void findAll() ;
	
	public void delete(Integer userId);
	
	public void search(String condition);
}
