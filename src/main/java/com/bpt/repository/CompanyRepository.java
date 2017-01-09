package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;

@Repository
public interface CompanyRepository extends CrudRepository<Company, Integer>, JpaSpecificationExecutor<Company> {

	public Company findById(Integer id);
	
	public Company findByCompanyName(String companyName);
	
	public List<Company> findByCompanyTypeId(int type);

	public List<Company> findAll();
	
	public int countByCompanyName(String companyName);

}
