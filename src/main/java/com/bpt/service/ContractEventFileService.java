package com.bpt.service;

import java.util.Date;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.repository.ContractEventFileRepository;
import com.constant.ItemEnum;

@Service
public class ContractEventFileService {

	@Autowired
	private ContractEventFileRepository contractEventFileRepository;

	public void delete(ContractEventFile contractEventFile) {
		contractEventFileRepository.delete(contractEventFile);
	}

	public ContractEventFile findByFileLocation(String fileLocation) {
		return contractEventFileRepository.findByFileLocation(fileLocation);
	}

	public List<ContractEventFile> findByEventLinkTypeAndEventLinkId(String type, Integer id) {
		return contractEventFileRepository.findByEventLinkTypeAndEventLinkId(type, id);
	}
	
	public Set<ContractEventFile>  findByContractShipmentEvent(ContractShipmentEvent contractShipmentEvent){
		return contractEventFileRepository.findByContractShipmentEvent(contractShipmentEvent);
		
	}
	
	public List<ContractEventFile>  findByContractShipmentEventAndAttachmentType(ContractShipmentEvent contractShipmentEvent, Item attachmentType){
		return contractEventFileRepository.findByContractShipmentEventAndAttachmentType(contractShipmentEvent, attachmentType);
	}
	
	public void save(ContractEventFile contractEventFile){
		//String fileName = contractEventFile.getFileName();
		if(contractEventFile.getStatus()==null){
			contractEventFile.setStatus(ItemEnum.getInstance().ATTACHMENT_STATUS_VALID.getItem());
		}
		contractEventFileRepository.save(contractEventFile);
	}
	
	public void save(List<ContractEventFile> contractEventFiles) {
		for(ContractEventFile contractEventFile: contractEventFiles) {
			if(contractEventFile.getStatus()==null){
				contractEventFile.setStatus(ItemEnum.getInstance().ATTACHMENT_STATUS_VALID.getItem());
			}
		}
		contractEventFileRepository.save(contractEventFiles);
	}
	
	/**
	 * 最近上传附件时间
	 * @param contract
	 * @return
	 */
	public Date findLastUploadTimeByContract(Contract contract) {
		return contractEventFileRepository.findLastUploadTimeByContract(contract);
	}

	public List<ContractEventFile> findByEventLinkTypeAndEventLinkIdAndAttachmentType(String type, Integer id,Item itemType) {
		return contractEventFileRepository.findByEventLinkTypeAndEventLinkIdAndAttachmentType(type, id,itemType);
	}
}
