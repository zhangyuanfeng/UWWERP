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

@Repository
public interface CompanyRepository extends CrudRepository<Company, Integer>, JpaSpecificationExecutor<Company> {

	public Company findById(Integer id);
	
	@Query("select t from Company t where lower(t.companyName)= lower(:companyName)")
	public Company findByCompanyName(@Param("companyName") String companyName);
	
	@Query("select t from Company t where t.companyTypeId = ?1 order by companyCode")
	public List<Company> findByCompanyTypeIdOrderByCompanyCode(int type);

	@Query("select t from Company t order by companyCode")
	public List<Company> findAllOrderByCompanyCode();
	
	public int countByCompanyName(String companyName);
	
	@Query("select count(t.id) from Company t where lower(t.companyName)= lower(:name)")
    public int countByName(@Param("name") String name);

	@Query("select t from Company t where t.companyTypeId = ?1 order by companyCode")
	public Page<Company> findByCompanyTypeIdOrderByCompanyCode(int gourpid, Pageable pageable);
	
	@Query("select t from Company t where lower(t.companyCode)= lower(:code)")
    public Company findByCode(@Param("code") String code);
	
	@Query("select count(t.id) from Company t where lower(t.companyCode)= lower(:code)")
    public int countByCode(@Param("code") String code);
}
