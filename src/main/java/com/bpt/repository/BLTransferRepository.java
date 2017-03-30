package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.Contract;

@Repository
public interface BLTransferRepository extends CrudRepository<BLTransfer, Integer> {

	public List<BLTransfer> findByContract(Contract contract);
}
