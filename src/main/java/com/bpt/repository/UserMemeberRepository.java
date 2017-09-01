package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;

@Repository
public interface UserMemeberRepository
		extends CrudRepository<UserMemeber, Integer>, JpaSpecificationExecutor<UserMemeber> {

	public UserMemeber findById(Integer id);

	public UserMemeber findByUserAndTeam(User user, CompanyTeam team);

	public Integer countByUserAndRole(User user, Item role);

	public List<UserMemeber> findAll();

	public List<UserMemeber> findByTeam(CompanyTeam team);

	public List<UserMemeber> findByUser(User user);

	public void deleteByUser(User user);

	@Query("select team from UserMemeber t where t.user = ?1")
	public List<CompanyTeam> findTeamByUser(User user);

	@Query("select t.team from UserMemeber t, CompanyDepartment d where t.team.department = d and t.user = ?1 and lower(d.name) = lower(?2)")
	public List<CompanyTeam> findTeamByUserAndDepartmentName(User user, String department);

	@Query("select t.team from UserMemeber t, CompanyDepartment d where t.team.department = d and lower(d.name) = lower(?1)")
	public List<CompanyTeam> findTeamByDepartmentName(String department);

	@Query("SELECT DISTINCT m.user FROM UserMemeber m WHERE m.user.isActived = ?1 AND m.team.department = ?2")
	public List<User> findUserByDepartment(Boolean isActived, CompanyDepartment companyDepartment);
}
