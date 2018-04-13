package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeProductPrice;

@Repository
public interface DerivativeProductPriceRepository extends CrudRepository<DerivativeProductPrice, Integer> {

	public List<DerivativeProductPrice> findAll();

	@Query("select distinct t from DerivativeProductPrice t where product = ?1 AND tradeDate = ?2")
	public DerivativeProductPrice findByProductAndTradeDate(DerivativeProduct product, Date tradeDate);

}
