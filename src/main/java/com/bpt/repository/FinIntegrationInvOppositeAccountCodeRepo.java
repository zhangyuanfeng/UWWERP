package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.FinIntegrationInvOppositeAccountCode;

@Repository
public interface FinIntegrationInvOppositeAccountCodeRepo extends CrudRepository<FinIntegrationInvOppositeAccountCode, Integer> {
	public List<FinIntegrationInvOppositeAccountCode> findByBuySellAndCostType(String buySell, String costType);
}
