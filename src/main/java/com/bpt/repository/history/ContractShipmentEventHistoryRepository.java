package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractShipmentEventHistory;

@Repository
public interface ContractShipmentEventHistoryRepository
		extends BaseHistoryRepository<ContractShipmentEventHistory, Integer> {

	@Query(" SELECT count(c.id) from ContractShipmentEventHistory c where c.contractShipmentEventId = ?1 ")
	public Integer countBySourceId(Integer id);

	@Query(" SELECT count(c.id) from ContractShipmentEventHistory c where c.contractShipmentEventId = ?1 AND c.operationType = ?2")
	public Integer countBySourceIdAndType(Integer id, Integer type);
}
