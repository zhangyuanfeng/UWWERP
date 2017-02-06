package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface ContractShipmentEventRepository extends CrudRepository<ContractShipmentEvent, Integer> {

	public ContractShipmentEvent findById(Integer id);
	
	public ContractShipmentEvent findByContractAndEventName (Contract contract,String eventName);
	
	public List<ContractShipmentEvent> findByContractOrderByEventTime(Contract contract);
	
	public List<ContractShipmentEvent> findByContractAndParamenterUpdateNeed(Contract contract,Integer need);
	
	public ContractShipmentEvent findByContractAndEventId(Contract type,Item event);

	public List<ContractShipmentEvent> findAll();

}
