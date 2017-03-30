package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferDetail;

@Repository
public interface BLTransferDetailRepository extends CrudRepository<BLTransferDetail, Integer> {

	public List<BLTransferDetail> findByBLTransfer(BLTransfer bLTransfer);
}
