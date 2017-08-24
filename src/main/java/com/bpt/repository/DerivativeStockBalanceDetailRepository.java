package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeStockBalanceDetail;

@Repository
public interface DerivativeStockBalanceDetailRepository extends CrudRepository<DerivativeStockBalanceDetail, Integer> {

}
