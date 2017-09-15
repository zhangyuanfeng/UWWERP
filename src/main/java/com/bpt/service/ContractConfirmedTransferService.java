package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractConfirmedTransfer;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.repository.ContractConfirmedTransferRepository;

@Service
public class ContractConfirmedTransferService {

	@Autowired
	private ContractConfirmedTransferRepository contractConfirmedTransferRepository;
	
	public ContractConfirmedTransfer findById(int id) {
		return contractConfirmedTransferRepository.findById(id);
	}
	
	public ContractConfirmedTransfer findByContractShipmentEvent(ContractShipmentEvent contractShipmentEvent) {
		return contractConfirmedTransferRepository.findByContractShipmentEvent(contractShipmentEvent);
	}
	
	public List<ContractConfirmedTransfer> findByContract(Contract contract) {
		return contractConfirmedTransferRepository.findByContractOrderByCreateTimeAsc(contract);
	}
}
