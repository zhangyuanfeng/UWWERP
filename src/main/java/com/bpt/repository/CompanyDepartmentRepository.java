package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;

@Repository
public interface CompanyDepartmentRepository extends CrudRepository<CompanyDepartment, Integer>, JpaSpecificationExecutor<CompanyDepartment>{

	public List<CompanyDepartment> findAll();

	public List<CompanyDepartment> findByCompany(Company company);
	
	public List<CompanyDepartment> findByCompanyId(int companyId);
	
	public CompanyDepartment findByCompanyAndName(Company company, String name);

	@Query("select t from CompanyDepartment t where lower(t.name)= lower(:name) and t.company.id= :companyId")
    public CompanyDepartment findByNameAndCompany(@Param("name") String name, @Param("companyId") int companyId);
    
    @Query("select count(t.id) from CompanyDepartment t where lower(t.name)= lower(:name) and t.company.id= :companyId")
    public int countByNameAndCompany(@Param("name") String name, @Param("companyId") int companyId);
    
	@Query("select t from CompanyDepartment t where lower(t.departmentCode)= lower(:code)")
    public CompanyDepartment findByCode(@Param("code") String code);
	
	@Query("select count(t.id) from CompanyDepartment t where lower(t.departmentCode)= lower(:code)")
    public int countByCode(@Param("code") String code);
}
