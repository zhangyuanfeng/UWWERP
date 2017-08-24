package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeStockBalance;

@Repository
public interface DerivativeStockBalanceRepository extends CrudRepository<DerivativeStockBalance, Integer> {

}
