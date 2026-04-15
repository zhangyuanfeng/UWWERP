package com.bpt.service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Vector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.repository.ContractInvoiceDetailRepository;
import com.bpt.repository.ContractInvoiceRepository;
import com.bpt.repository.ContractPaymentDetailRepository;
import com.bpt.repository.ContractPaymentRepository;
import com.bpt.repository.LCResourceRepository;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.vaadin.server.VaadinSession;

@Service
public class ContractInvoiceService {

	@Autowired
	private ContractInvoiceRepository contractInvoiceRepository;

	@Autowired
	private ContractInvoiceDetailRepository contractInvoiceDetailRepository;

	@Autowired
	private ContractPaymentDetailRepository contractPaymentDetailRepository;

	@Autowired
	private ContractPaymentRepository contractPaymentRepository;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private LCResourceRepository lcResourceRepository;

	private final Logger logger = LoggerFactory.getLogger(ContractInvoiceService.class);

	public ContractInvoice findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractInvoiceRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public ContractInvoice findById(Integer id) {
		return contractInvoiceRepository.findById(id);
	}

	public ContractInvoice findByApprovedInvoiceRef(String id) {
		return contractInvoiceRepository.findByInvoiceRef(id).stream()
				.filter(x -> (x.getInvoiceStatusId().getId() == ItemEnum.getInstance().INV_STATUS_Approved.getId()
						|| x.getInvoiceStatusId().getId() == ItemEnum.getInstance().INV_STATUS_Completed.getId()))
				.findFirst().get();
	}

	public ContractInvoice findByInvoiceRefAndStatus(String id, Integer... statusIds) {
		if (statusIds != null && statusIds.length > 0) {
			List<Integer> statusList = Arrays.asList(statusIds);
			Optional<ContractInvoice> element = 
			 contractInvoiceRepository.findByInvoiceRef(id).stream()
					.filter(x -> statusList.contains(x.getInvoiceStatusId().getId())).findFirst();
			if(element.isPresent()) {
				return element.get();
			}else {
				return null;
			}
		} else {
			return contractInvoiceRepository.findByInvoiceRef(id).get(0);
		}

	}

	// public ContractInvoice findByInvoiceRefAndStatus(String id, String status){
	// return
	// contractInvoiceRepository.findByInvoiceRef(id).stream().filter(x->x.getInvoiceStatusId().getName().equalsIgnoreCase(status)).findFirst().get();
	// }
	//
	public String findInvoiceRefById(Integer id) {
		// return contractInvoiceRepository.findInvoiceRefById(id);
		ContractInvoice invoice = contractInvoiceRepository.findById(id);
		if (invoice != null)
			return invoice.getInvoiceRef();
		else
			return "";
	}

	public List<ContractInvoice> findByContract(Contract contract) {
		return contractInvoiceRepository.findByContract(contract);
	}
	
	public List<ContractInvoice> findUnCancelByContract(Contract contract) {
		List<ContractInvoice> uncancelinvoiceList = new Vector<>();
		List<ContractInvoice> invoiceList = contractInvoiceRepository.findByContract(contract);
		for (ContractInvoice invoice : invoiceList) {
			if (invoice.getInvoiceStatusId().getId() != ItemConstants.ITEM_INVOICE_CANCEL ) {
					uncancelinvoiceList.add(invoice);
			}
		}
		
		return uncancelinvoiceList;
	}
	
	public void settleIvoice(ContractInvoice invoice) {
		if(invoice.getInvoiceStatusId().getId().intValue()!=ItemConstants.ITEM_INVOICE_COMPLETED) {
			return;
		}
		
		ContractPayment payment = new ContractPayment();
		payment.setContractId(invoice.getContract().getId());
		payment.setCounterparty(invoice.getCounterpartyId());
		payment.setAmount(invoice.getAmount());
		payment.setCreateBy(invoice.getCreateBy());
		payment.setCreateTime(new Date());
		payment.setCurrency(invoice.getCurrency());
		payment.setDetail("System Auto Settle Inovice");
		payment.setPaymentDate(new Date());
		payment.setPaymentRef(invoice.getInvoiceRef());
		payment.setPayRole(invoice.getPaymentRole());
		payment.setUpdateBy(invoice.getCreateBy());
		payment.setUpdateTime(new Date());
		payment.setPaymentStatus(ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getItem());
		
		payment = contractPaymentRepository.save(payment);
		
		ContractPaymentDetail paymentDetail = new ContractPaymentDetail();
		paymentDetail.setAmount(invoice.getAmount());
		paymentDetail.setContractInvoice(invoice);
		paymentDetail.setCurrency(invoice.getCurrency().getId());
		paymentDetail.setPaymentId(payment.getId());
		
		contractPaymentDetailRepository.save(paymentDetail);
	}
	public List<ContractInvoice> findByContractresouce(Contractresource contractresouce)  {
		return contractInvoiceDetailRepository
				.findContractInvoiceByContractresource(contractresouce);
	}

	public List<ContractInvoice> findUnPayInvoiceByContractresouce(Contractresource contractresouce) {
		List<ContractInvoice> invoiceList = contractInvoiceDetailRepository
				.findContractInvoiceByContractresource(contractresouce);
		List<ContractInvoice> unpayinvoiceList = new Vector<>();
		for (ContractInvoice invoice : invoiceList) {
			if (invoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_APPROVED
					|| invoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_COMPLETED) {
				List<ContractPaymentDetail> paymentDetail = contractPaymentDetailRepository
						.findByContractInvoice(invoice);
				if (paymentDetail == null || paymentDetail.size() == 0) {
					unpayinvoiceList.add(invoice);
				}
			}
		}
		return unpayinvoiceList;
	}

	public List<ContractInvoice> findByPaymentStatus(Item status) {
		return contractInvoiceRepository.findByInvoiceStatusId(status);
	}
	
	public ContractInvoice save(ContractInvoice invoice) {
		if(invoice.getContract()==null) {
			List<ContractInvoiceDetail> invoiceDetails = contractInvoiceDetailRepository.findByContractInvoice(invoice);
			if(invoiceDetails.size()>0) {
				ContractInvoiceDetail invoiceDetail = invoiceDetails.get(0);
				invoice.setContract(invoiceDetail.getContractCost().getContract());
			}
		}
		
		if(invoice.getLc() !=null) {
			invoice.setLcId(invoice.getLc().getId());
		}
			
		return contractInvoiceRepository.save(invoice);
	}

	public void delete(ContractInvoice contract) {
		contractInvoiceRepository.delete(contract);
	}

	public List<ContractInvoice> findAll() {
		return (List<ContractInvoice>) contractInvoiceRepository.findAll();
	}

	public List<ContractInvoice> findByInvoiceByCompanyAndContract(String companyCode, String contractId) {
		if (StringUtils.isTrimEmpty(companyCode) && StringUtils.isTrimEmpty(contractId)) {
			return new ArrayList<ContractInvoice>();
		}

		if (StringUtils.isTrimEmpty(companyCode)) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();

			return contractInvoiceRepository.findByInvoiceByContract(contractId);
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			return contractInvoiceRepository.findByInvoiceByCompany(companyCode);
		}

		return contractInvoiceRepository.findByInvoiceByCompanyAndContract(companyCode, contractId);
	}

	public ContractInvoice findByResourceProPaymentMode(Contractresource resource) {
		List<ContractInvoice> invoiceList = contractInvoiceRepository
				.findByInvoiceByresourceRef(resource.getResourceRef());
		for (ContractInvoice invoice : invoiceList) {
			if (invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()) {
				if (invoice.getInvoiceStatusId().getId().intValue() != ItemEnum.getInstance().INV_STATUS_Cancel
						.getId()) {
					if (invoice.getPaymentMode() != null) {
						return invoice;
					}
				}
			}
		}
		return null;
	}

	public List<ContractInvoice> findByStatusId(Item itemstatusId) {
		return contractInvoiceRepository.findByInvoiceStatusId(itemstatusId);
	}

	/**
	 * InvoiceRef自动生成 生成规则如下 进口合同 P/ + 资源号 + - + AD/P/PA/F/DN/CN + 流水号 （例如
	 * P/P1703113NMF01-P01） 出口合同 S/ + 进口资源号 + - + AD/P/PA/F/DN/CN + 流水号 （例如
	 * S/P1703113NMF01-P01） 其中 AD/P/PA/F/DN/CN 由 invoiceTypeId 决定 Advance Invoice-
	 * AD Provision Invoice - P Adjustment Invoice - PA Final Invoice - F Debet Note
	 * - DN Credit Note -CN
	 * 
	 * @param resource
	 * @param contract
	 * @param contractInvoice
	 * @return
	 */
	public String findInvoiceRef(Contractresource resource, Contract contract, ContractInvoice contractInvoice) {
		String prefix = "";
		String resourceRef = "";

		Contract contractTmp = contract;
		if (contractTmp != null) {
			if (contractTmp.getRoleId() != null && contractTmp.getRoleId().getId() != null
					&& contractTmp.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER) {
				prefix = "S/";
				
				if(resource==null) {
					resourceRef = contractTmp.getContractId();
				}else if (resource.getCounterpartyResource() != null)
					resourceRef = resource.getCounterpartyResource().getResourceRef();
				else
					resourceRef = resource.getResourceRef();
			} else {
				prefix = "P/";
				if(resource==null) {
					resourceRef = contractTmp.getContractId();
				}else
					resourceRef = resource.getResourceRef();
			}

		}

		String invoiceType = "";
		if (contractInvoice.getInvoiceType() != null && contractInvoice.getInvoiceType().getId() != null) {
			int typeId = contractInvoice.getInvoiceType().getId().intValue();
			if (typeId == ItemEnum.getInstance().INV_TYPE_ADVANCE.getId()) {
				invoiceType = "AD";
			} else if (typeId == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()) {
				invoiceType = "P";
			} else if (typeId == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId()) {
				invoiceType = "PA";
			} else if (typeId == ItemEnum.getInstance().INV_TYPE_FINAL.getId()) {
				invoiceType = "F";
			} else if (typeId == ItemEnum.getInstance().INV_TYPE_DEBIT_NOTE.getId()) {
				invoiceType = "DN";
			} else if (typeId == ItemEnum.getInstance().INV_TYPE_CREDIT_NOTE.getId()) {
				invoiceType = "CN";
			} else if (typeId == ItemEnum.getInstance().INV_TYPE_FREIGHT_ADJUSTMENT.getId()) {
				invoiceType = "FA";
			} else if (typeId == ItemEnum.getInstance().INV_TYPE_COMMERCIAL_INVOICE.getId()) {
				invoiceType = "CI";
			}else if (typeId == ItemEnum.getInstance().INV_TYPE_FREIGHT_PRO.getId()) {
				invoiceType = "FP";
			}else if (typeId == ItemEnum.getInstance().INV_TYPE_FREIGHT_FINAL.getId()) {
				invoiceType = "FF";
			}else if (typeId == ItemEnum.getInstance().INV_TYPE_2ND_PROV.getId()) {
				invoiceType = "2P";
			}
		}

		DecimalFormat df = new DecimalFormat("00");
		int number = 0;
		
		if (contractTmp.getRoleId() != null && contractTmp.getRoleId().getId() != null && resource != null) {
			number = countByInvoiceRef(prefix + resourceRef + "-", contractInvoice);
		}else if ((resource == null || resource.getId() == null) && (contract == null || contract.getId() == null)) {
			
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

			number += 1;

			return sdf.format(new Date()) + (invoiceType.equals("") ? "" : "-") + invoiceType + df.format(number);
		}

		number += 1;

		return prefix + resourceRef + "-" + invoiceType + df.format(number);
	}
	
	public Integer countByInvoiceRef(String invoiceRef,ContractInvoice contractInvoice) {
		String sql = "select count(distinct ci.id) " + "from contract_invoice ci where ci.invoice_ref like '"+invoiceRef+"%'";
		
		// 添加搜索条件
		if (contractInvoice != null) {

			if (contractInvoice.getInvoiceType() != null && contractInvoice.getInvoiceType().getId() != null)
				sql += " and ci.invoice_type_id=" + contractInvoice.getInvoiceType().getId() + " ";
		}
		
		logger.debug("SQL:" + sql);
		return jdbcTemplate.queryForObject(sql, Integer.class);
	}

	public Integer countByContractresourceAndInvoiceType(Contractresource resource, Contract contract,
			ContractInvoice contractInvoice) {
		String sql = "select count(distinct ci.id) " + "from contract_invoice ci "
				+ "left outer join contract_invoice_detail cid on ci.id = cid.invoice_id "
				+ "left outer join contract_cost cc on cid.cost_id = cc.id "
				+ "left outer join contractresource cr on cc.contractresource_id = cr.id ";

		if (resource != null && resource.getId() != null
				&& contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
			sql += "left outer join contractresource cr2 on cr.counterparty_resource = cr2.id ";
		}

		sql += " where 1=1 ";

		// 添加搜索条件
		if (contractInvoice != null) {

			if (contractInvoice.getInvoiceType() != null && contractInvoice.getInvoiceType().getId() != null)
				sql += " and ci.invoice_type_id=" + contractInvoice.getInvoiceType().getId() + " ";
		}

		boolean has = false;

		if (resource != null && resource.getId() != null) {
			if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER)
				sql += " and cr.id=" + resource.getId() + " ";
			else
				sql += " and cr2.id=" + resource.getCounterpartyResourceId() + " ";
			has = true;
		}

		if (!has)
			sql += " and DATE_FORMAT(ci.create_time, '%Y-%m-%d')=DATE_FORMAT(NOW(), '%Y-%m-%d') ";
		logger.debug("SQL:" + sql);
		return jdbcTemplate.queryForObject(sql, Integer.class);
	}

	public boolean existsByInvoiceRef(String invoiceRef) {
		if (StringUtils.isTrimEmpty(invoiceRef))
			return false;

		invoiceRef = invoiceRef.trim().toLowerCase();

		String sql = "select count(ci.id) " + "from contract_invoice ci " + " where lower(ci.invoice_ref) = '"
				+ invoiceRef + "' AND ci.invoice_status_id NOT IN (67) ";

		logger.debug("SQL:" + sql);
		int count = jdbcTemplate.queryForObject(sql, Integer.class);

		return count > 0;
	}

	public Boolean isLcInovice(ContractInvoice contractInvoice) {
		Boolean flag = false;
		List<ContractInvoiceDetail> costDetailList = contractInvoiceDetailRepository
				.findByContractInvoice(contractInvoice);
		for (ContractInvoiceDetail oldCostDetail : costDetailList) {
			if (oldCostDetail.getContractCost().getPaymentTerm().getId() == ItemConstants.ITEM_PAYMENT_LC) {
				flag = true;
				return flag;
			}
		}
		return flag;
	}
	
	public Contractresource findContractresourceByInvoice(ContractInvoice contractInvoice){
		List<ContractInvoiceDetail> invoiceDetailList = contractInvoiceDetailRepository.findByContractInvoice(contractInvoice);
		for(ContractInvoiceDetail invoiceDetail:invoiceDetailList){
			if(invoiceDetail.getContractCost().getContractresource()!=null){
				return invoiceDetail.getContractCost().getContractresource();
			}
		}
		return null;
	}

	public BigDecimal findContractBLBalance(ContractInvoice contractInvoice) {
		BigDecimal bal = new BigDecimal("0");

		List<ContractInvoiceDetail> costDetailList = contractInvoiceDetailRepository
				.findByContractInvoice(contractInvoice);

		if (costDetailList.size() > 0) {
			ContractInvoiceDetail costDetail = costDetailList.get(0);
			Contract contract = costDetail.getContractCost().getContract();

			Set<Integer> statusIds = new HashSet<>();
			statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
			statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
			statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
			statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);

			List<ContractInvoice> invoiceList = contractInvoiceDetailRepository
					.findByContractAndNotStatus(contract.getContractId(), statusIds);

			List<Item> statusList = new Vector<>();
			Item issued = new Item();
			issued.setId(ItemConstants.ITEM_Bank_Issued);
			statusList.add(issued);
			Item amend = new Item();
			amend.setId(ItemConstants.ITEM_LC_AMEND);
			Item amendSubmit = new Item();
			amendSubmit.setId(ItemConstants.ITEM_LC_AMEND_SUBMIT);
			statusList.add(amend);
			statusList.add(amendSubmit);
			List<Letterofcredit> lcs = lcResourceRepository.findIssuedLCByContractOrderByRequestDate(contract,
					statusList);
			BigDecimal lcAmount = new BigDecimal("0");
			for (Letterofcredit lc : lcs) {
				lcAmount = lcAmount.add(lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal(100))
						.divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP)));
			}
			bal = lcAmount;
			for (ContractInvoice invoice : invoiceList) {
				if (invoice.getCreateTime().before(contractInvoice.getCreateTime())) {
					List<ContractInvoiceDetail> costOldDetailList = contractInvoiceDetailRepository
							.findByContractInvoice(invoice);
					for (ContractInvoiceDetail oldCostDetail : costOldDetailList) {
						if (oldCostDetail.getContractCost().getPaymentTerm().getId() == ItemConstants.ITEM_PAYMENT_LC) {
							bal = bal.subtract(oldCostDetail.getAmount());
						}
					}
				}
			}
			if (bal.compareTo(new BigDecimal("0")) < 0) {
				bal = new BigDecimal("0");
			}
		}

		return bal;
	}

	public ContractInvoice findByResourceAndAmountAndVessel(String resourceRef, BigDecimal amount, Ship vessel) {
		resourceRef = StringUtils.isTrimEmpty(resourceRef) ? null : resourceRef.trim().toLowerCase();

		if (amount == null)
			return null;

		if (resourceRef == null && vessel == null)
			return null;

		String sql = "select distinct ci.id " + "from contract_invoice ci "
				+ "left outer join contract_invoice_detail cid on cid.invoice_id = ci.id "
				+ "left outer join contract_cost cc on cc.id = cid.cost_id "
				+ "left outer join contractresource cr on cr.id = cc.contractresource_id "
				+ "left outer join contract_shipment_event cs on cs.event_id = cr.contract_id "
				+ "left outer join ship s on s.id = cs.vessel_id " + " where ci.amount=" + amount.toString() + " ";

		if (!StringUtils.isTrimEmpty(resourceRef)) {
			sql += "and lower(cr.resource_ref)='" + resourceRef + "' ";
		}

		if (vessel != null) {
			sql += "and cs.event_id=" + ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getId() + " "
					+ "and cs.event_id=" + vessel.getId() + " ";
		}

		logger.debug("SQL:" + sql);

		List<Integer> invoiceIds = jdbcTemplate.queryForList(sql.toString(), Integer.class);

		if (!ObjectUtils.isEmpty(invoiceIds))
			return contractInvoiceRepository.findById(invoiceIds.get(0));

		return null;
	}
	
	
	public List<Map<String, Object>> findNeedCompleteInvoice(){
		String sql = "SELECT id,invoice_ref,create_by FROM contract_invoice WHERE payment_mode_id in (11,354)  "
				+" AND invoice_status_id = 63 AND TO_DAYS(update_time) + 6 < TO_DAYS(NOW()) "
				+" AND id NOT IN (	SELECT notice_data_id	FROM notice	WHERE	notice_type_id = 1 AND STATUS = 1)";
		
		return jdbcTemplate.queryForList(sql);		
	}
	
	public List<Map<String, Object>> findCompletedInvoice(){
		String sql = "SELECT id,invoice_ref,create_by FROM contract_invoice WHERE "
				+" ( invoice_status_id = 64 OR invoice_status_id = 67 )"
				+" AND id IN (	SELECT notice_data_id	FROM notice	WHERE	notice_type_id = 1 AND STATUS = 1)";
		
		return jdbcTemplate.queryForList(sql);		
	}
	
	public Integer getContractIdByInvoiceId(Integer invoiceId) {
		String sql = "SELECT c.contract_id FROM contract_invoice i " + 
				"LEFT JOIN contract_invoice_detail d ON d.invoice_id = i.id " + 
				"LEFT JOIN contract_cost c ON c.id = d.cost_id "
				+ "where i.id = "+ invoiceId+ " LIMIT 1 ";
		return jdbcTemplate.queryForObject(sql, Integer.class);		
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
