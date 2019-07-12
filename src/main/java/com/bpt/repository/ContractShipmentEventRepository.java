package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface ContractShipmentEventRepository extends CrudRepository<ContractShipmentEvent, Integer> {

	public ContractShipmentEvent findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public ContractShipmentEvent findById(Integer id);

	public List<ContractShipmentEvent> findByContractAndEventName(Contract contract, String eventName);

	public List<ContractShipmentEvent> findByContractOrderByEventTime(Contract contract);

	public List<ContractShipmentEvent> findByContractOrderById(Contract contract);

	public List<ContractShipmentEvent> findByContractCounterpartyIdOrderById(Company counterpartyId);

	public List<ContractShipmentEvent> findByContract(Contract contract);

	public List<ContractShipmentEvent> findByContractresourceId(Integer contractresourceId);

	public List<ContractShipmentEvent> findByContractresourceIdAndEventIdOrderByEventTimeDesc(
			Integer contractresourceId, Item eventType);

	public List<ContractShipmentEvent> findByContractAndParamenterUpdateNeed(Contract contract, Integer need);

	@Query("select o from ContractShipmentEvent o where o.contract = ?1  and (o.contractresourceId = ?2 or o.contractresourceId is null) and o.paramenterUpdateNeed = ?3")
	public List<ContractShipmentEvent> findByContractResourceIdAndParamenterUpdateNeed(Contract contract,
			Integer contractresourceId, Integer need);

	public ContractShipmentEvent findByContractAndEventId(Contract type, Item event);

	public List<ContractShipmentEvent> findByContractAndEventIdOrderByEventTime(Contract type, Item event);

	public List<ContractShipmentEvent> findByContractAndEventIdAndEventTimeBefore(Contract contract, Item event,
			Date eventTime);

	@Query("select o from ContractShipmentEvent o where o.contract = ?1  and (o.contractresourceId = ?2 or o.contractresourceId is null) and o.eventName = ?3")
	public List<ContractShipmentEvent> findByContractresourceIdAndEventName(Contract type, Integer contractresourceId,
			String eventName);

	@Query("select o from ContractShipmentEvent o where o.contract = ?1  and (o.contractresourceId = ?2 or o.contractresourceId is null) and o.eventId = ?3")
	public ContractShipmentEvent findByContractresourceIdAndEventId(Contract type, Integer contractresourceId,
			Item eventId);

	public List<ContractShipmentEvent> findByContractresourceIdAndSubeventType(Integer contractresourceId,
			Item subeventType);

	public List<ContractShipmentEvent> findByContractresourceIdAndSubeventTypeOrderByEventTime(
			Integer contractresourceId, Item subeventType);

	public List<ContractShipmentEvent> findByContractAndSubeventTypeOrderByEventTime(Contract contract,
			Item subeventType);

	@Transactional
	public void deleteByContractresourceId(Integer contractresourceId);

	@Transactional
	public void deleteByContractresourceIdAndEventId(Integer contractresourceId, Item type);

	public List<ContractShipmentEvent> findAll();

	public List<ContractShipmentEvent> findByContractresourceIdAndBdmId(Integer contractresourceId, Integer bdmId);
	
	public List<ContractShipmentEvent> findByBdmId(Integer bdmId);

}
