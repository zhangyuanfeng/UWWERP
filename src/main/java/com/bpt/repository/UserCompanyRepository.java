package com.bpt.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;
import com.bpt.entity.UserCompany;

@Repository
public interface UserCompanyRepository extends CrudRepository<UserCompany, Integer>, JpaSpecificationExecutor<UserCompany> {

	public UserCompany findById(Integer id);
	
	public UserCompany findByCompany(Company company);
	
	@Query("select t from UserCompany t where t.company.companyType.id = ?1 order by t.company.companyCode")
	public List<UserCompany> findByCompanyTypeOrderByCompanyCode(int type);

	@Query("select t from UserCompany t order by t.company.companyCode")
	public List<UserCompany> findAllOrderByCompanyCode();
	
    public int countByCompany(Company company);

	@Query("select t from UserCompany t where t.company.companyType.id = ?1 order by t.company.companyCode")
	public Page<UserCompany> findByCompanyTypeOrderByCompanyCode(int gourpid, Pageable pageable);
	
	@Query("select t from UserCompany t where lower(t.company.companyName)= lower(:companyName)")
	public UserCompany findByName(@Param("companyName") String companyName);
	
	@Query("select t from UserCompany t where lower(t.company.companyCode)= lower(:code)")
    public UserCompany findByCode(@Param("code") String code);
	
	@Query("select t.company from UserCompany t")
	public List<Company> findCompany();
}
