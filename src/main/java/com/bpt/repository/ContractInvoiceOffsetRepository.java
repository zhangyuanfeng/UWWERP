package com.bpt.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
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
	
	public ContractInvoiceOffset findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public ContractInvoiceOffset findByContractInvoiceAndLinkContractInvoice(ContractInvoice contractInvoice,
			ContractInvoice contractOffsetInvoice);

	public List<ContractInvoiceOffset> findByContractInvoice(ContractInvoice contractInvoice);

	@Query("select SUM(amount) from ContractInvoiceOffset t where t.linkContractInvoice = ?1")
	public BigDecimal findTotalOffsetValueByOffsetInvoice(ContractInvoice contractInvoice);

	@Query("select SUM(amount) from ContractInvoiceOffset t where t.contractInvoice = ?1")
	public BigDecimal findTotalOffsetValueByInvoice(ContractInvoice contractInvoice);

	@Transactional
	public void deleteByContractInvoice(ContractInvoice contractInvoice);

	public ContractInvoiceOffset findByLinkContractInvoiceAndContractInvoice(ContractInvoice linkContractInvoice,
			ContractInvoice contractInvoice);

	public List<ContractInvoiceOffset> findByLinkContractInvoice(ContractInvoice linkContractInvoice);
}
