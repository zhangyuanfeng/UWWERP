package com.bpt.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeFutureGroupBalance;
import com.bpt.entity.Item;

@Repository
public interface DerivativeFutureGroupBalanceRepository extends CrudRepository<DerivativeFutureGroupBalance, Integer> {

	@Query("SELECT p FROM DerivativeFutureGroupBalance p where DATE_FORMAT(p.tradeDate, '%Y-%m-%d') = ?1 AND p.futureGroup = ?2")
	public DerivativeFutureGroupBalance findByTradeDateAndFutureGroup(String tradeDate, Item futureGroup);
}
