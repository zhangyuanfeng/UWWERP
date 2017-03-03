package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceOffset;

/**
 * @author sy
 *
 */
@Repository
public interface ContractInvoiceOffsetRepository extends CrudRepository<ContractInvoiceOffset, Integer> {

	public ContractInvoiceOffset findById(Integer id);

	public List<ContractInvoiceOffset> findByContractInvoice(ContractInvoice contractInvoice);

	@Transactional
	public void deleteByContractInvoice(ContractInvoice contractInvoice);

	public ContractInvoiceOffset findByLinkContractInvoiceAndContractInvoice(ContractInvoice linkContractInvoice,
			ContractInvoice contractInvoice);
}
