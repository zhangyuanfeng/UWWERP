package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.repository.BLTransferRepository;

@Service
public class BLTransferService {

	@Autowired
	private BLTransferRepository bLTransferRepository;

	public List<BLTransfer> findByContract(Contract contract) {
		return bLTransferRepository.findByContract(contract);
	}

	public void save(BLTransfer bLTransfer) {
		bLTransferRepository.save(bLTransfer);
	}

	public void delete(BLTransfer bLTransfer) {
		bLTransferRepository.delete(bLTransfer);
	}
	
	public BLTransfer findById(Integer id){
		return bLTransferRepository.findOne(id);
	}

	List<Contractresource> findContractresourceByBLTransfer(BLTransfer blTransfer) {
		return bLTransferRepository.findContractresourceByBLTransfer(blTransfer);
	}
}
