package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;

@Repository
public interface BLTransferRepository extends CrudRepository<BLTransfer, Integer> {

	@Query("select distinct m.blTransferId from BLTransferMapping m, BLResourceMapping r where r.contractResource.contract = ?1 and m.ladingBillId = r.bl ")
	public List<BLTransfer> findBLTransferByContract(Contract contract);
	
	@Query("select distinct r.contractResource from BLTransferMapping m, BLResourceMapping r where m.blTransferId = ?1 and m.ladingBillId = r.bl")
	public List<Contractresource> findContractresourceByBLTransfer(BLTransfer blTransfer);
}
