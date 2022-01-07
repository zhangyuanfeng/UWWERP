package com.bpt.service;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractConfirmedTransfer;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.repository.ContractConfirmedTransferRepository;
import com.bpt.repository.ContractEventFileRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ContractShipmentEventRepository;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;

@Service
public class ContractShipmentEventService {

	@Autowired
	private ContractShipmentEventRepository contractShipmentEventRepository;
	@Autowired
	private ContractEventFileRepository contractEventFileRepository;
	@Autowired
	private ContractRepository contractRepository;
	@Autowired
	private ContractConfirmedTransferRepository contractConfirmedTransferRepository;
	@Autowired
	private ContractService contractService;

	public ContractShipmentEvent findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractShipmentEventRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);

	}

	public ContractShipmentEvent findById(int id) {
		return contractShipmentEventRepository.findById(id);
	}

	public List<ContractShipmentEvent> findByContract(Contract type) {
		return contractShipmentEventRepository.findByContractOrderByEventTime(type);
	}

	public List<ContractShipmentEvent> findByContractOrderById(Contract type) {
		return contractShipmentEventRepository.findByContractOrderById(type);
	}

	public List<ContractShipmentEvent> findByContractCounterpartyOrderById(Company counterpartyId) {
		return contractShipmentEventRepository.findByContractCounterpartyIdOrderById(counterpartyId);
	}

	public void deleteByContractresource(Contractresource resource){
		List<ContractShipmentEvent> list = contractShipmentEventRepository.findByContractresourceId(resource.getId());
		for(ContractShipmentEvent event:list){
			contractEventFileRepository.deleteByContractShipmentEvent(event);
			contractShipmentEventRepository.delete(event);
		}
	}

	public List<ContractShipmentEvent> findEventByContract(Contract contract) {
		return contractShipmentEventRepository.findByContract(contract);
	}

	public List<ContractShipmentEvent> findByContractAndParamenterUpdateNeed(Contract type, Integer need) {
		return contractShipmentEventRepository.findByContractAndParamenterUpdateNeed(type, need);
	}

	public List<ContractShipmentEvent> findByContractResouceAndParamenterUpdateNeed(Contractresource resource,
			Integer need) {
		return contractShipmentEventRepository.findByContractResourceIdAndParamenterUpdateNeed(resource.getContract(),
				resource.getId(), need);
	}

	public ContractShipmentEvent findByContractAndEventId(Contract type, Item event) {
		return contractShipmentEventRepository.findByContractAndEventId(type, event);
	}

	public List<ContractShipmentEvent> findByContractAndEventIdOrderByEventTime(Contract type, Item event) {
		return contractShipmentEventRepository.findByContractAndEventIdOrderByEventTime(type, event);
	}

	public List<ContractShipmentEvent> findByContractAndEventIdAndEventTimeBefore(Contract contract, Item event,
			Date eventTime) {
		return contractShipmentEventRepository.findByContractAndEventIdAndEventTimeBefore(contract, event, eventTime);
	}

	public List<ContractShipmentEvent> findByContractresourceAndEventId(Contractresource resource, Item eventType) {
		if(resource==null)
			return new Vector();
		return contractShipmentEventRepository.findByContractresourceIdAndEventIdOrderByEventTimeDesc(resource.getId(),
				eventType);
	}

	public ContractShipmentEvent save(ContractShipmentEvent contractShipmentEvent,
			Set<ContractEventFile> contractEventFileLis) {

		Set<ContractEventFile> NewcontractEventFileLis = new HashSet<>();
		if (!ObjectUtils.isEmpty(contractEventFileLis)) {
			for (ContractEventFile textInfoField : contractEventFileLis) {
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setId(textInfoField.getId());
				contractEventFile.setFileDescription(textInfoField.getFileDescription());
				contractEventFile.setAttachmentType(textInfoField.getAttachmentType());
				contractEventFile.setFileLocation(textInfoField.getFileLocation());
				contractEventFile.setFileName(textInfoField.getFileName());
				contractEventFile.setEventLinkType(textInfoField.getEventLinkType());
				contractEventFile.setEventLinkId(textInfoField.getEventLinkId());
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);
				contractEventFile.setUploadTime(textInfoField.getUploadTime());
				contractEventFile.setUpLoadUser(textInfoField.getUpLoadUser());
				if (textInfoField.getStatus() == null) {
					contractEventFile.setStatus(ItemEnum.getInstance().ATTACHMENT_STATUS_VALID.getItem());
				} else {
					contractEventFile.setStatus(textInfoField.getStatus());
				}

				NewcontractEventFileLis.add(contractEventFile);
			}

			contractShipmentEvent.setUpdatedTime(new Date());
			contractShipmentEvent.setContractEventFileList(NewcontractEventFileLis);
		}

		contractShipmentEvent = save(contractShipmentEvent);

		contractEventFileRepository.save(NewcontractEventFileLis);

		return contractShipmentEvent;

	}

	public ContractShipmentEvent saveForTransfer(ContractShipmentEvent contractShipmentEvent,
			ContractConfirmedTransfer contractConfirmedTransfer, Set<ContractEventFile> contractEventFileLis) {
		if (contractConfirmedTransfer.getContract() == null)
			return null;

		if (contractConfirmedTransfer.getTrader() == null && contractConfirmedTransfer.getProfitCenter() == null)
			return null;

		Set<ContractEventFile> NewcontractEventFileLis = new HashSet<>();
		if (!ObjectUtils.isEmpty(contractEventFileLis)) {
			for (ContractEventFile textInfoField : contractEventFileLis) {
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setId(textInfoField.getId());
				contractEventFile.setFileDescription(textInfoField.getFileDescription());
				contractEventFile.setFileLocation(textInfoField.getFileLocation());
				contractEventFile.setFileName(textInfoField.getFileName());
				contractEventFile.setEventLinkType(textInfoField.getEventLinkType());
				contractEventFile.setEventLinkId(textInfoField.getEventLinkId());
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);
				contractEventFile.setUploadTime(textInfoField.getUploadTime());
				contractEventFile.setUpLoadUser(textInfoField.getUpLoadUser());
				if (textInfoField.getStatus() == null) {
					contractEventFile.setStatus(ItemEnum.getInstance().ATTACHMENT_STATUS_VALID.getItem());
				} else {
					contractEventFile.setStatus(textInfoField.getStatus());
				}

				NewcontractEventFileLis.add(contractEventFile);
			}

			contractShipmentEvent.setContractEventFileList(NewcontractEventFileLis);
		}

		Contract contract = contractRepository.findById(contractConfirmedTransfer.getContract().getId());

		if (contractConfirmedTransfer.getTrader() == null)
			contractConfirmedTransfer.setTrader(contract.getTraderId());
		else
			contract.setTraderId(contractConfirmedTransfer.getTrader());

		if (contractConfirmedTransfer.getProfitCenter() == null)
			contractConfirmedTransfer.setProfitCenter(contract.getProfitCenter());
		else
			contract.setProfitCenter(contractConfirmedTransfer.getProfitCenter());

		contractConfirmedTransfer.setContractShipmentEvent(contractShipmentEvent);

		// 记录转让前信息
		contractConfirmedTransfer.setLatestTrader(contract.getTraderId());
		contractConfirmedTransfer.setLatestProfitCenter(contract.getProfitCenter());

		contractShipmentEvent = save(contractShipmentEvent);

		contractConfirmedTransferRepository.save(contractConfirmedTransfer);

		contractRepository.save(contract);

		contractEventFileRepository.save(NewcontractEventFileLis);

		return contractShipmentEvent;
	}

	public void delete(ContractShipmentEvent contract) {
		contractShipmentEventRepository.delete(contract);
	}

	public ContractShipmentEvent save(ContractShipmentEvent contractShipmentEvent) {
		contractShipmentEventRepository.save(contractShipmentEvent);
		
		//如果一个Signed状态的合同上传了一个子类型为Discharge Nor的Vessel Movement事件，将合同的状态调整为Delivered
		if(ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getItem().equals(contractShipmentEvent.getSubeventType())) {
			Contract contract = contractShipmentEvent.getContract();
			if(contract.getStatusId().equals(ContractStatusEnum.getInstance().Contract_Signed.getStatus())) {			
				contract.setStatusId(ContractStatusEnum.getInstance().Contract_Delivered.getStatus());
				contractService.save(contract);
			}
		}
		
		return contractShipmentEventRepository.findById(contractShipmentEvent.getId());
	}

	public ContractShipmentEvent findByContractAndEventName(Contract contract, String string) {
		List<ContractShipmentEvent> list =  contractShipmentEventRepository.findByContractAndEventName(contract, string);
		if (list.size() > 0) {
			return list.get(0);
		} else
			return null;
	}

	public ContractShipmentEvent findByContractresourceAndEventName(Contractresource contractresource, String string) {
		// TODO Auto-generated method stub
		if (contractresource == null) {
			return null;
		}
		List<ContractShipmentEvent> list = contractShipmentEventRepository
				.findByContractresourceIdAndEventName(contractresource.getContract(), contractresource.getId(), string);
		if (list.size() > 0) {
			return list.get(0);
		} else
			return null;
	}

	public Ship findVesselByContractresource(Contractresource resource){
		ContractShipmentEvent event =  findByContractresourceAndEventName(resource,StringConstants.Vessel_Nomination);
		if(event!=null)
			return event.getVessel();
		else 
			return null;
	}
	
	public List<ContractShipmentEvent> findByContractresourceAndSubeventType(Contractresource resource,
			Item subeventType) {
		if (resource == null) {
			return new Vector<>();
		}
		return contractShipmentEventRepository.findByContractresourceIdAndSubeventTypeOrderByEventTime(resource.getId(), subeventType);
	}

	public List<ContractShipmentEvent> findByContractAndSubeventTypeOrderByEventTime(Contract contract,
			Item subeventType) {
		return contractShipmentEventRepository.findByContractAndSubeventTypeOrderByEventTime(contract, subeventType);
	}

	public List<ContractShipmentEvent> findByContractresourceAndSubeventTypeOrderByEventTime(Contractresource resource,
			Item subeventType) {
		if (resource == null) {
			return new Vector<>();
		}
		return contractShipmentEventRepository.findByContractresourceIdAndSubeventTypeOrderByEventTime(resource.getId(),
				subeventType);
	}

	public void deleteByContractresourceIdAndEventId(Integer contractresourceId, Item type) {
		contractShipmentEventRepository.deleteByContractresourceIdAndEventId(contractresourceId, type);
	}
	
	public ContractShipmentEvent findByContractresourceIdAndBdmId(Integer contractresourceId, Integer bdmId) {
		List<ContractShipmentEvent> list = contractShipmentEventRepository.findByContractresourceIdAndBdmId(contractresourceId, bdmId);
		if(list.size()>0){
			return list.get(0);
		}else{
			return null;
		}
	}
	
	public ContractShipmentEvent findByBdmId(Integer bdmId) {
		List<ContractShipmentEvent> list = contractShipmentEventRepository.findByBdmId(bdmId);
		if(list.size()>0){
			return list.get(0);
		}else{
			return null;
		}
	}
}
