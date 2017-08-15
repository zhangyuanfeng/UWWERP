package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;

@Repository
public interface DerivativeBalanceRepository extends CrudRepository<DerivativeBalance, Integer> {
	public DerivativeBalance findById(Integer id);
	
	@Query("select t from DerivativeBalance t where t.derivativeAccount = ?1")
	public DerivativeBalance findByDerivativeAccount(DerivativeAccount derivativeAccount);

	@Query("select t from DerivativeBalance t where lower(t.derivativeAccount.accountName)= lower(:name)")
	public DerivativeBalance findByName(@Param("name") String name);

	public List<DerivativeBalance> findAll();
}
