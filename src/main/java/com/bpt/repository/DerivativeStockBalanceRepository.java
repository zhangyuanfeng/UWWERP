package com.bpt.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeStockBalance;

@Repository
public interface DerivativeStockBalanceRepository extends CrudRepository<DerivativeStockBalance, Integer> {

	@Query("SELECT p FROM DerivativeStockBalance p where DATE_FORMAT(p.tradeDate, '%Y-%m-%d') = ?1 AND p.account = ?2")
	public DerivativeStockBalance findByTradeDateAndAccount(String tradeDate, DerivativeAccount account);
}
