package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Ladingbill;
import com.bpt.repository.BLTransferMappingRepository;
import com.constant.ItemEnum;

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

	public BLTransfer findBLTransferByBL(Ladingbill bl){
		List<BLTransfer> blList = blTransferMappingRepository.findBLTransferByBL(bl);
		if(blList.size()>0){
			return blList.get(0);
		}else{
			return null;
		}
	}
	
	
	public BLTransfer findActiveBLTransferByBL(Ladingbill bl){
		List<BLTransfer> blList = blTransferMappingRepository.findBLTransferByBL(bl);

		for(BLTransfer blt:blList) {
			if(blt.getStatus().getId().intValue()!= ItemEnum.getInstance().BL_TRANSFER_STATUS_REJECTED.getId()) {
				return blt;
			}
		}
		
		return null;
	}
}
