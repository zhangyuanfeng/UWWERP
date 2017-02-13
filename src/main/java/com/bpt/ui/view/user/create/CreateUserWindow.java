package com.bpt.ui.view.user.create;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.User;

public interface CreateUserWindow {
	public void setRole(List<Item> roleList);
	
	public void setCompanyList(List<Company> companyList);
	
	public void setDepartmentList(List<CompanyDepartment> departmentList);
	
	public void setTeamList(List<CompanyTeam> teamList);

	public void showInfo(String info);

	public void setUser(User item);
	
	public void submitAfter();
	
	public void submitEnable();
}
