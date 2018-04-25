package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.DerivativeAccount;

@Repository
public interface DerivativeAccountRepository extends CrudRepository<DerivativeAccount, Integer> {

	public DerivativeAccount findById(Integer id);
	
	@Query("select t from DerivativeAccount t where lower(t.accountName)= lower(:name)")
    public DerivativeAccount findByName(@Param("name") String name);
	
	public DerivativeAccount findByTeam(CompanyTeam team);
	
	@Query("select t from DerivativeAccount t where t.active = 1 ")
	public List<DerivativeAccount> findAllActive();
	
	public List<DerivativeAccount> findAll();
}
