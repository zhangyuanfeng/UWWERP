package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Ladingbill;

@Repository
public interface BLTransferMappingRepository extends CrudRepository<BLTransferMapping,Integer>{
	
	public List<BLTransferMapping> findByBlTransferId(BLTransfer blTransfer);
	 
	@Query("select blm.blTransferId from BLTransferMapping blm where blm.ladingBillId = ?1 ")
	public List<BLTransfer> findBLTransferByBL(Ladingbill bl);
}
