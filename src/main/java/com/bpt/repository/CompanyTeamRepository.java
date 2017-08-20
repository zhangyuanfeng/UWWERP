package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;

@Repository
public interface CompanyTeamRepository extends CrudRepository<CompanyTeam, Integer>, JpaSpecificationExecutor<CompanyTeam>{

	public List<CompanyTeam> findAll();

	public List<CompanyTeam> findByDepartment(CompanyDepartment department);
	
	public CompanyTeam findByCostCenterCode(String costCenter);
	
	public int countByDepartment(CompanyDepartment department);

	@Query("select t from CompanyTeam t where lower(t.name)= lower(:name) and t.department.company.id= :companyId")
    public CompanyTeam findByNameAndCompany(@Param("name") String name, @Param("companyId") int companyId);
    
    @Query("select count(t.id) from CompanyTeam t where lower(t.name)= lower(:name) and t.department.company.id= :companyId")
    public int countByNameAndCompany(@Param("name") String name, @Param("companyId") int companyId);
    
    @Query("select t from CompanyTeam t where lower(t.name)= lower(:name)")
    public CompanyTeam findByTeamName(@Param("name") String name);
    
    @Query("select t from CompanyTeam t where lower(t.name)= lower(?1) and t.department.name = ?2 and t.department.company.companyName = ?3 ")
    public CompanyTeam findByTeamNameAndDepartmentNameAndCompanyName(String teamname, String dptName, String companyName);
    
    @Query("select t from CompanyTeam t where lower(t.name)= lower(?1) and t.department.name = ?2")
    public CompanyTeam findByTeamNameAndDepartmentName(String teamname, String dptName);
    
}
