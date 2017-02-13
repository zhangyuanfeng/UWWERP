package com.bpt.ui.view.user.edit;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.User;

public interface EditUserView {
	
	public void init(Integer id);
	
	public void initUser(User user);
	
	public void initRole(List<Item> roleList);
	
	public void initCompanyList(List<Company> companyList);
	
	public void initDepartmentList(List<CompanyDepartment> departmentList);
	
	public void initTeamList(List<CompanyTeam> teamList);
	
	public void submitAfter();
	
	public void showInfo(String info);
	
	public void submitEnable();
}
