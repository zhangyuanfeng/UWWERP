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
import com.bpt.entity.Item;

@Repository
public interface CompanyRepository extends CrudRepository<Company, Integer>, JpaSpecificationExecutor<Company> {

	public Company findById(Integer id);

	@Query("select t from Company t where lower(t.companyName)= lower(:companyName)")
	public Company findByCompanyName(@Param("companyName") String companyName);

	@Query("select t from Company t where t.companyType.id = ?1 order by companyCode")
	public List<Company> findByCompanyTypeOrderByCompanyCode(int type);

	@Query("select distinct c.bankaccount.bank from BankCreditLimit c order by amount desc ")
	public List<Company> findLCIssueBank();

	@Query("select t from Company t where t.companyStatus = ?1 order by companyCode")
	public List<Company> findAllActiveOrderByCompanyCode(Item Status);

	@Query("select t from Company t where t.companyStatus = ?1 and t.companyType.id = ?2 order by companyCode")
	public List<Company> findActiveByCompanyTypeId(Item Status, int type);
	
	@Query("select t from Company t where t.companyStatus = ?1 and t.companyType.id != ?2 order by companyCode")
	public List<Company> findActiveExcludeCompanyTypeId(Item Status, int type);

	@Query("select t from Company t order by companyCode")
	public List<Company> findAllOrderByCompanyCode();

	public int countByCompanyName(String companyName);

	@Query("select count(t.id) from Company t where lower(t.companyName)= lower(:name)")
	public int countByName(@Param("name") String name);
	
	public int countByCompanyNameAndCompanyType(String companyName,Item companyType);

	@Query("select t from Company t where t.companyType.id = ?1 order by companyCode")
	public Page<Company> findByCompanyTypeOrderByCompanyCode(int gourpid, Pageable pageable);

	@Query("select t from Company t where lower(t.companyCode)= lower(:code)")
	public Company findByCode(@Param("code") String code);
	/*编辑公司时查看某种类型公司code是否相同*/
	
	public Company findByCompanyTypeAndCompanyCode(Item companyType, String companyCode);
	/*编辑公司时查看某种类型公司name是否相同*/
	public Company findByCompanyTypeAndCompanyName(Item companyType, String companyName);

	@Query("select count(t.id) from Company t where lower(t.companyCode)= lower(:code)")
	public int countByCode(@Param("code") String code);

	public int countByCompanyCodeAndCompanyType(String companyCode, Item companyType);
	
	public Company findByCompanyNameCn(String companyNameCn);
	@Query("select t from Company t where t.id not in (2,409) order by companyCode")
	public List<Company> findAllByCompanyCode();
}
