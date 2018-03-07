package com.bpt.repository;

import java.util.Date;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;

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
	
	public List<ContractEventFile>  findByContractShipmentEventAndAttachmentType(ContractShipmentEvent contractShipmentEvent, Item attachmentType);
	
	@Query(value = "select max(cf.uploadTime) from ContractEventFile cf where cf.contractShipmentEvent.contract = ?1")
	public Date findLastUploadTimeByContract(Contract contract);
	
	@Transactional
	public void deleteByContractShipmentEvent(ContractShipmentEvent contractShipmentEvent);

	public List<ContractEventFile> findByEventLinkTypeAndEventLinkIdAndAttachmentType(String type, Integer id,Item itemType);
}
