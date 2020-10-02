package com.bpt.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Item;
import com.bpt.repository.ContractInvoiceDetailRepository;
import com.bpt.repository.ContractInvoiceRepository;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

@Service
public class ContractInvoiceDetailService {

	@Autowired
	private ContractInvoiceDetailRepository contractInvoiceDetailRepository;
	@Autowired
	private ContractInvoiceRepository contractInvoiceRepository;
	@Autowired
	private ContractCostService contractCostService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	private final Logger logger = LoggerFactory.getLogger(ContractRemindServiceDelegate.class);

	public ContractInvoiceDetail findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractInvoiceDetailRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public ContractInvoiceDetail findById(Integer id) {
		return contractInvoiceDetailRepository.findById(id);
	}

	public ContractInvoiceDetail findByContractCostAndContractInvoice(ContractCost contractCost,
			ContractInvoice contractInvoice) {
		if (contractCost == null || contractCost.getId() == null || contractInvoice == null
				|| contractInvoice.getId() == null) {
			return null;
		}

		return contractInvoiceDetailRepository.findByContractCostAndContractInvoice(contractCost, contractInvoice);
	}

	public List<ContractInvoiceDetail> findByContractCostContract(Contract type) {
		return contractInvoiceDetailRepository.findByContractCostContract(type);
	}

	public List<ContractInvoiceDetail> findByContractInvoice(ContractInvoice contractInvoice) {
		return contractInvoiceDetailRepository.findByContractInvoice(contractInvoice);
	}

	public BigDecimal findTotalAmountByContractInvoice(ContractInvoice contractInvoice) {
		return contractInvoiceDetailRepository.findTotalAmountByContractInvoice(contractInvoice);
	}

	public BigDecimal findTotalAmountByContractCostAndInvoiceStatus(ContractCost type, Item Status) {
		return contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type, Status);
	}

	public BigDecimal findTotalInvoiceAmountByContractCost(ContractCost type) {
		BigDecimal invoiced = new BigDecimal("0.0");
		Item InvoiceStatusRequest = new Item();
		InvoiceStatusRequest.setId(ItemConstants.ITEM_INVOICE_REQUEST);
		Item InvoiceStatusApprove = new Item();
		InvoiceStatusApprove.setId(ItemConstants.ITEM_INVOICE_APPROVED);
		Item InvoiceStatusCompleted = new Item();
		InvoiceStatusCompleted.setId(ItemConstants.ITEM_INVOICE_COMPLETED);

		BigDecimal requestAmount = contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type,
				InvoiceStatusRequest);
		BigDecimal approveAmount = contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type,
				InvoiceStatusApprove);
		BigDecimal completeAmount = contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type,
				InvoiceStatusCompleted);

		invoiced = requestAmount != null ? invoiced.add(requestAmount) : invoiced;
		invoiced = approveAmount != null ? invoiced.add(approveAmount) : invoiced;
		invoiced = completeAmount != null ? invoiced.add(completeAmount) : invoiced;
		return invoiced;
	}

	public ContractInvoiceDetail save(ContractInvoiceDetail contractInvoice) {
		return contractInvoiceDetailRepository.save(contractInvoice);
	}

	public void delete(ContractInvoiceDetail contractInvoice) {
		contractInvoiceDetailRepository.delete(contractInvoice);
	}

	public void deleteByContractInvoice(ContractInvoice contractInvoice) {
		contractInvoiceDetailRepository.deleteByContractInvoice(contractInvoice);
	}

	public List<ContractInvoice> findByCompanyAndContract(Integer companyId, String contractId) {
		if (companyId == null && StringUtils.isTrimEmpty(contractId)) {
			return new ArrayList<ContractInvoice>();
		}

		if (companyId == null) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();

			return contractInvoiceDetailRepository.findByContract(contractId);
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			return contractInvoiceDetailRepository.findByCounterpartyId(companyId);
		}

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();

		return contractInvoiceDetailRepository.findByCounterpartyAndContract(companyId, contractId);
	}

	public List<ContractInvoiceDetail> save(List<ContractInvoiceDetail> contractInvoiceDetails) {
		return (List<ContractInvoiceDetail>) contractInvoiceDetailRepository.save(contractInvoiceDetails);
	}

	public List<ContractInvoice> findByCompanyAndContractAndInvoiceAndNotStatus(Integer companyId, String contractId,
			String invoiceRef) {
		if (companyId == null && StringUtils.isTrimEmpty(contractId) && StringUtils.isTrimEmpty(invoiceRef)) {
			return new ArrayList<ContractInvoice>();
		}

		if (companyId == null) {
			return findByContractAndInvoiceAndNotStatus(contractId, invoiceRef);
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			return findByCompanyAndInvoiceAndNotStatus(companyId, invoiceRef);
		}

		if (StringUtils.isTrimEmpty(invoiceRef)) {
			return findByCompanyAndContractAndNotStatus(companyId, contractId);
		}

		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();
		invoiceRef = StringUtils.trimSpaces(invoiceRef).toLowerCase();

		return contractInvoiceDetailRepository.findByCounterpartyAndContractAndInvoiceAndNotStatus(companyId,
				contractId, invoiceRef, statusIds);
	}

	public List<ContractInvoice> findByCompanyAndContractAndNotStatus(Integer companyId, String contractId) {
		if (companyId == null && StringUtils.isTrimEmpty(contractId)) {
			return new ArrayList<ContractInvoice>();
		}

		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);

		if (companyId == null) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();

			return contractInvoiceDetailRepository.findByContractAndNotStatus(contractId, statusIds);
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			return contractInvoiceDetailRepository.findByCounterpartyAndNotStatus(companyId, statusIds);
		}

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();

		return contractInvoiceDetailRepository.findByCounterpartyAndContractAndNotStatus(companyId, contractId,
				statusIds);
	}

	private List<ContractInvoice> findByCompanyAndInvoiceAndNotStatus(Integer companyId, String invoiceRef) {
		if (companyId == null && StringUtils.isTrimEmpty(invoiceRef)) {
			return new ArrayList<ContractInvoice>();
		}

		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);

		if (companyId == null) {
			invoiceRef = StringUtils.trimSpaces(invoiceRef).toLowerCase();

			return contractInvoiceDetailRepository.findByInvoiceAndNotStatus(invoiceRef, statusIds);
		}

		if (StringUtils.isTrimEmpty(invoiceRef)) {
			return contractInvoiceDetailRepository.findByCounterpartyAndNotStatus(companyId, statusIds);
		}

		invoiceRef = StringUtils.trimSpaces(invoiceRef).toLowerCase();

		return contractInvoiceDetailRepository.findByCounterpartyAndInvoiceAndNotStatus(companyId, invoiceRef,
				statusIds);
	}

	public List<ContractInvoice> findByContractAndInvoiceAndNotStatus(String contractId, String invoiceRef) {
		if (StringUtils.isTrimEmpty(contractId) && StringUtils.isTrimEmpty(invoiceRef)) {
			return new ArrayList<ContractInvoice>();
		}

		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);

		if (StringUtils.isTrimEmpty(invoiceRef)) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();

			return contractInvoiceDetailRepository.findByContractAndNotStatus(contractId, statusIds);
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			invoiceRef = StringUtils.trimSpaces(invoiceRef).toLowerCase();

			return contractInvoiceDetailRepository.findByInvoiceAndNotStatus(invoiceRef, statusIds);
		}

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();
		invoiceRef = StringUtils.trimSpaces(invoiceRef).toLowerCase();

		return contractInvoiceDetailRepository.findByContractAndInvoiceAndNotStatus(contractId, invoiceRef, statusIds);
	}
	
	public List<ContractInvoice> findByContractAndNotStatus(String contractId, Set<Integer> statusIds){
		return contractInvoiceDetailRepository.findByContractAndNotStatus(contractId, statusIds);
	}

	public List<ContractInvoice> findByContractAndNoticeDebetAndNotStatus(String contractId, String noticeDebetRef) {
		if (StringUtils.isTrimEmpty(contractId) && StringUtils.isTrimEmpty(noticeDebetRef)) {
			return new ArrayList<ContractInvoice>();
		}

		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);

		if (StringUtils.isTrimEmpty(noticeDebetRef)) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();

			return contractInvoiceDetailRepository.findByContractAndNotStatus(contractId, statusIds);
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			noticeDebetRef = StringUtils.trimSpaces(noticeDebetRef).toLowerCase();

			return contractInvoiceDetailRepository.findByInvoiceAndNotStatus(noticeDebetRef, statusIds);
		}

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();
		noticeDebetRef = StringUtils.trimSpaces(noticeDebetRef).toLowerCase();

		return contractInvoiceDetailRepository.findByContractAndInvoiceAndNotStatus(contractId, noticeDebetRef,
				statusIds);
	}

	//
	public List<ContractInvoice> findByCompanyAndInvoiceAndNoticeDebetAndResourceAndNotStatus(Integer companyId,
			String invoiceRef, String noticeDebetRef, String resourceRef) {

		// 定义集合
		List<ContractInvoice> contractInvoices = new ArrayList<ContractInvoice>();

		//RowMapper<Integer> rowMapper = new BeanPropertyRowMapper<Integer>(Integer.class);
		StringBuffer sql = new StringBuffer("SELECT DISTINCT id.invoice_id FROM contract_invoice_detail id "
				+ " LEFT JOIN notice_debet_detail nd ON id.invoice_id = nd.invoice_id "
				+ " LEFT JOIN contract_invoice i ON i.id = id.invoice_id"
				+ " LEFT JOIN notice_debet n ON n.id = nd.dn_id" + " LEFT JOIN contract_cost co ON co.id = id.cost_id"
				+ " LEFT JOIN contractresource r ON r.id = co.contractresource_id "
				+ " LEFT JOIN contractresource cr ON cr.id = r.counterparty_resource "
				+ " LEFT JOIN contract c ON c.id = r.contract_id" + " WHERE 1=1");

		if (companyId != null) {
			sql.append(" AND i.counterparty_id =").append(companyId);
		}

		if (invoiceRef != null && !invoiceRef.trim().equals("")) {
			sql.append(" AND i.invoice_ref LIKE '%").append(invoiceRef.trim()).append("%'");
		}

		if (noticeDebetRef != null && !noticeDebetRef.trim().equals("")) {
			sql.append(" AND n.debet_notice_ref LIKE '%").append(noticeDebetRef.trim()).append("%'");
		}

		if (resourceRef != null && !resourceRef.trim().equals("")) {
			sql.append(" AND CASE WHEN c.role_id = ").append(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getId())
					.append(" THEN r.resource_ref LIKE '%").append(resourceRef.trim()).append("%' ")
					.append(" ELSE cr.resource_ref LIKE '%").append(resourceRef.trim()).append("%' END");
		}

		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);
		String status = statusIds.toString();
		sql.append(" AND i.invoice_status_id NOT IN (").append(status.substring(1, status.length() - 1)).append(")");

		// 根据条件查询出发票id集合
		logger.info(sql.toString());
		List<Integer> invoiceIds = jdbcTemplate.queryForList(sql.toString(), Integer.class);

		// 根据发票id集合获取发票
		if (invoiceIds.size() > 0)
			contractInvoices.addAll(contractInvoiceRepository.findAll(invoiceIds));

		// 返回集合
		return contractInvoices;
	}

	public List<ContractInvoice> findByCounterpartyAndNotStatus(Integer companyId) {
		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);
		return contractInvoiceDetailRepository.findByCounterpartyAndNotStatus(companyId, statusIds);
	}

	public List<ContractInvoice> findByCounterpartyAndNotStatusAndType(Integer companyId) {
		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);

		Set<Integer> typeIds = new HashSet<>();
		typeIds.add(ItemConstants.ITEM_INVOICE_DEBET_NOTE);
		typeIds.add(ItemConstants.ITEM_INVOICE_CREDIT_NOTE);
		return contractInvoiceDetailRepository.findByCounterpartyAndNotStatusAndType(companyId, statusIds, typeIds);

	}

	public List<ContractInvoiceDetail> findByContractCost(ContractCost contractCost) {
		if(contractCost!=null)
			return contractInvoiceDetailRepository.findByContractCost(contractCost);
		else
			return new Vector();
	}

	public List<ContractInvoice> findContractInvoiceByContractCost(ContractCost contractCost) {
		return contractInvoiceDetailRepository.findContractInvoiceByContractCost(contractCost);
	}

}
