package com.bpt.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface ContractEventFileRepository extends CrudRepository<ContractEventFile, Integer> {

	public ContractEventFile findById(Integer id);

	// public void deleteByFileLocation(String locationName);

	public ContractEventFile findByFileLocation(String fileLocation);

	public List<ContractEventFile> findByEventLinkTypeAndEventLinkId(String type, Integer id);
	
	public Set<ContractEventFile>  findByContractShipmentEvent(ContractShipmentEvent contractShipmentEvent);
	

}
