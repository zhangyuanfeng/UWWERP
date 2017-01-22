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
	
	public List<Company> findByCompanyTypeId(int type);

	public List<Company> findAll();
	
	public int countByCompanyName(String companyName);

	public Page<Company> findByCompanyTypeId(int gourpid, Pageable pageable);
}
