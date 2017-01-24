package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Item;

/**
 * @author zyf
 *
 */
@Repository

public interface ContractInvoiceRepository extends CrudRepository<ContractInvoice, Integer> {

	public ContractInvoice findById(Integer id);

	public List<ContractInvoice> findByInvoiceStatusId(Item status);

	public List<ContractInvoice> findByContract(Contract contract);

}
