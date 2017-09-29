package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeStockBalanceDetail;

@Repository
public interface DerivativeStockBalanceDetailRepository extends CrudRepository<DerivativeStockBalanceDetail, Integer> {

	@Query("SELECT p FROM DerivativeStockBalanceDetail p where DATE_FORMAT(p.tradeDate, '%Y-%m-%d') = ?1 AND p.account = ?2 AND p.product = ?3")
	public DerivativeStockBalanceDetail findByTradeDateAndAccountAndProduct(String tradeDate, DerivativeAccount account, DerivativeProduct product);
	
	public List<DerivativeStockBalanceDetail> findByTradeDateAndAccount(Date tradeDate, DerivativeAccount account);
}
