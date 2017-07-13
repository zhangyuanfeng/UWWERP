package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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

	public ContractShipmentEvent findById(Integer id);
	
	public ContractShipmentEvent findByContractAndEventName (Contract contract,String eventName);
	
	public List<ContractShipmentEvent> findByContractOrderByEventTime(Contract contract);
	public List<ContractShipmentEvent> findByContractOrderById(Contract contract);
	
	public List<ContractShipmentEvent> findByContract(Contract contract);
	
	public List<ContractShipmentEvent> findByContractresourceAndEventIdOrderByEventTimeDesc(Contractresource resource,Item eventType);
	
	public List<ContractShipmentEvent> findByContractAndParamenterUpdateNeed(Contract contract,Integer need);
	
	@Query ("select o from ContractShipmentEvent o where o.contract = ?1  and (o.contractresource = ?2 or o.contractresource is null) and o.paramenterUpdateNeed = ?3")
	public List<ContractShipmentEvent> findByContractResourcAndParamenterUpdateNeed(Contract contract,Contractresource resource,Integer need);
	
	public ContractShipmentEvent findByContractAndEventId(Contract type,Item event);
	
	public List<ContractShipmentEvent> findByContractAndEventIdOrderByEventTime(Contract type,Item event);
	
	public List<ContractShipmentEvent> findByContractAndEventIdAndEventTimeBefore(Contract contract, Item event, Date eventTime);

	@Query ("select o from ContractShipmentEvent o where o.contract = ?1  and (o.contractresource = ?2 or o.contractresource is null) and o.eventName = ?3")
	public ContractShipmentEvent findByContractresourceAndEventName(Contract type,Contractresource resource,String eventName);
	
	@Query ("select o from ContractShipmentEvent o where o.contract = ?1  and (o.contractresource = ?2 or o.contractresource is null) and o.eventId = ?3")
	public ContractShipmentEvent findByContractresourceAndEventId(Contract type,Contractresource resource,Item eventId);
	
	public List<ContractShipmentEvent>  findByContractresourceAndSubeventType(Contractresource resource,Item subeventType);
	
	public List<ContractShipmentEvent>  findByContractresourceAndSubeventTypeOrderByEventTime(Contractresource resource,Item subeventType);
	
	public List<ContractShipmentEvent>  findByContractAndSubeventTypeOrderByEventTime(Contract contract,Item subeventType);
	
	@Transactional
	public void deleteByContractresource(Contractresource resource);
	
	public List<ContractShipmentEvent> findAll();

}
