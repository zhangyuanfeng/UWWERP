package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;

@Repository
public interface BLTransferMappingRepository extends CrudRepository<BLTransferMapping,Integer>{
	
	public List<BLTransferMapping> findByBlTransferId(BLTransfer blTransfer);
	 

}
