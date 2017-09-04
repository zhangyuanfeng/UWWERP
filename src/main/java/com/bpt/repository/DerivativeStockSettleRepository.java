package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeStockBalance;
import com.bpt.entity.DerivativeStockSettle;

@Repository
public interface DerivativeStockSettleRepository extends CrudRepository<DerivativeStockSettle, Integer> {

	@Query(value="SELECT * FROM derivative_stock_settle p where p.account_id = ?1 and p.product_id = ?2 order by settle_date desc limit 1", nativeQuery = true)
	public DerivativeStockSettle findLastTradeDateByProductAndAccount(Integer account, Integer product);

}
