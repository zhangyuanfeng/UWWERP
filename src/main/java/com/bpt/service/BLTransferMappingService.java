package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.repository.BLTransferMappingRepository;

@Service
public class BLTransferMappingService {
	@Autowired
	private BLTransferMappingRepository blTransferMappingRepository;
	
	public List<BLTransferMapping>  findByBLTransferMapping(BLTransfer blTransfer){
		return blTransferMappingRepository.findByBlTransferId(blTransfer);
		
	}
	
	public  void delete(BLTransferMapping blTransferMapping){
		blTransferMappingRepository.delete(blTransferMapping);
	}
	
	public BLTransferMapping save(BLTransferMapping blTransferMapping){
		return blTransferMappingRepository.save(blTransferMapping);
	}
	
	public BLTransferMapping findById(Integer id){
		return blTransferMappingRepository.findOne(id);
	}

}
