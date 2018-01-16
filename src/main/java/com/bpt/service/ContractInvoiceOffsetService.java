package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.repository.ContractInvoiceOffsetRepository;

@Service
public class ContractInvoiceOffsetService {

	@Autowired
	private ContractInvoiceOffsetRepository contractInvoiceOffsetRepository;

	public ContractInvoiceOffset findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractInvoiceOffsetRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public ContractInvoiceOffset findById(Integer id) {
		return contractInvoiceOffsetRepository.findById(id);
	}

	public ContractInvoiceOffset findByContractInvoiceAndLinkContractInvoice(ContractInvoice contractInvoice,
			ContractInvoice contractOffsetInvoice) {
		return contractInvoiceOffsetRepository.findByContractInvoiceAndLinkContractInvoice(contractInvoice,
				contractOffsetInvoice);
	}

	public List<ContractInvoiceOffset> findByContractInvoice(ContractInvoice contractInvoice) {
		return contractInvoiceOffsetRepository.findByContractInvoice(contractInvoice);
	}

	public ContractInvoiceOffset save(ContractInvoiceOffset contractInvoiceOffset) {
		return contractInvoiceOffsetRepository.save(contractInvoiceOffset);
	}

	public BigDecimal findTotalOffsetValueByOffsetInvoice(ContractInvoice contractInvoice) {
		return contractInvoiceOffsetRepository.findTotalOffsetValueByOffsetInvoice(contractInvoice);
	}

	public BigDecimal findTotalOffsetValueByInvoice(ContractInvoice contractInvoice) {
		return contractInvoiceOffsetRepository.findTotalOffsetValueByInvoice(contractInvoice);
	}

	public void save(List<ContractInvoiceOffset> contractInvoiceOffsets) {
		contractInvoiceOffsetRepository.save(contractInvoiceOffsets);
	}

	public void delete(ContractInvoiceOffset contractInvoiceOffset) {
		contractInvoiceOffsetRepository.delete(contractInvoiceOffset);
	}

	public void deleteByContractInvoice(ContractInvoice contractInvoice) {
		contractInvoiceOffsetRepository.deleteByContractInvoice(contractInvoice);
	}

	public ContractInvoiceOffset findByLinkContractInvoiceAndContractInvoice(ContractInvoice linkContractInvoice,
			ContractInvoice contractInvoice) {

		if (linkContractInvoice == null || linkContractInvoice.getId() == null || contractInvoice == null
				|| contractInvoice.getId() == null) {
			return null;
		}

		return contractInvoiceOffsetRepository.findByLinkContractInvoiceAndContractInvoice(linkContractInvoice,
				contractInvoice);
	}

	public List<ContractInvoiceOffset> findByLinkContractInvoice(ContractInvoice linkContractInvoice) {
		return contractInvoiceOffsetRepository.findByLinkContractInvoice(linkContractInvoice);
	}
}
