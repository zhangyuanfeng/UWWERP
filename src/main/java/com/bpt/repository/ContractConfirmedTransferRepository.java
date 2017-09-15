package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractConfirmedTransfer;
import com.bpt.entity.ContractShipmentEvent;

@Repository
public interface ContractConfirmedTransferRepository extends JpaRepository<ContractConfirmedTransfer, Integer> {
	
	public ContractConfirmedTransfer findById(Integer id);
	
	public ContractConfirmedTransfer findByContractShipmentEvent(ContractShipmentEvent contractShipmentEvent);

	public List<ContractConfirmedTransfer> findByContractOrderByCreateTimeAsc(Contract contract);
}
