package com.bpt.service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.LongTermContractCommodity;
import com.bpt.repository.LongTermContractCommodityRepository;
import com.bpt.repository.LongTermContractRepository;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;

@Service
public class LongTermContractService {

	@Autowired
	private LongTermContractRepository longTermContractRepository;
	@Autowired
	private LongTermContractCommodityRepository longTermContractCommodityRepository;
	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private BillLadingService billLadingService;
	
	public LongTermContract findById(Integer id) {
		return longTermContractRepository.findById(id);
	}
	
	public List<LongTermContract> findAll() {
		return longTermContractRepository.findAll();
	}
	
	public List<LongTermContract> findByConfirmStatus() {
		ContractStatus status = new ContractStatus();
		status.setId(ItemConstants.LONG_TERM_CONTRACT_STATUS_CONFIRM);
		
		return longTermContractRepository.findByStatus(status);
	}
	
	public LongTermContract save(LongTermContract longTermContract) {
		return longTermContractRepository.save(longTermContract);
	}
	
	public void delete(LongTermContract longTermContract) {
		List<LongTermContractCommodity> longTermContractCommodityList = 
				longTermContractCommodityRepository.findByLongTermContract(longTermContract);
		
		longTermContractCommodityRepository.delete(longTermContractCommodityList);
		
		longTermContractRepository.delete(longTermContract);
	}
	
	public BigDecimal findLongTermResourceBalance(LongTermContractCommodity commodity){
		BigDecimal balance = new BigDecimal(0);
		if(commodity.getQuantity() != null){
			balance = commodity.getQuantity();
			
			List<Contract> contractList = contractService.findByLongTermContract(commodity.getLongTermContract());
			for(Contract contract:contractList){
				//取消，中止的合同不算
				if(contract.getStatusId().getId().intValue()==ItemConstants.CONTRACT_STATUS_ContractCancel||
						contract.getStatusId().getId().intValue()==ItemConstants.CONTRACT_STATUS_TERMINATE	){
					continue;
				}
				BigDecimal usedQty = new BigDecimal(0);
				List<Contractresource> contractresourceList = contractresourceService.findByContract(contract);
				for(Contractresource resource:contractresourceList){
					if(resource.getCommodityId().intValue()== commodity.getCommodityId().intValue()){
						usedQty = billLadingService.getLoadTotalQty(resource);
						if(usedQty.compareTo(new BigDecimal(0))<=0){
							usedQty = resource.getQuantity();
						}
					}
					balance = balance.subtract(usedQty);
				}
			}
		}
		
		
		return balance;
	}
	
	public String findLongTermContractSequeue() {

		String contract_ref = new String("P");
		Date current = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yy");
		contract_ref = contract_ref + sdf.format(current);
		String number = jdbcTemplate.queryForObject("select nextval3('L')", String.class);
		if (number.length() == 1) {
			number = "000" + number;
		} else if (number.length() == 2) {
			number = "00" + number;
		}else if (number.length() == 3) {
			number = "0" + number;
		}
		contract_ref = contract_ref + number+"-L";
		return contract_ref;
	}
	
	public List<LongTermContract> findByContractAndConfirmStatus(Contract contract) {
		List<LongTermContract> contracts = new ArrayList<LongTermContract>();
		
		StringBuffer sql = new StringBuffer("SELECT t.id ");
		
		sql.append("FROM long_term_contract t ")
		.append("WHERE t.status_id=").append(ContractStatusEnum.getInstance().Long_Term_Confirm.getId()).append(" ");

		if (contract != null) {
			if (contract.getCounterpartyId() != null && contract.getInvoiceCounterpartyId() != null) {
				if (contract.getCounterpartyId() != null)
					sql.append(" AND (t.counterparty =").append(contract.getCounterpartyId().getId());
				
				if (contract.getInvoiceCounterpartyId() != null)
					sql.append(" OR t.counterparty =").append(contract.getInvoiceCounterpartyId().getId()).append(") ");
			} else {
				if (contract.getCounterpartyId() != null)
					sql.append(" AND t.counterparty =").append(contract.getCounterpartyId().getId()).append(" ");
				
				if (contract.getInvoiceCounterpartyId() != null)
					sql.append(" AND t.counterparty =").append(contract.getInvoiceCounterpartyId().getId()).append(" ");
			}
		}
		
		List<Integer> ids = jdbcTemplate.queryForList(sql.toString(), Integer.class);
		
		if (ids.size() > 0)
			contracts.addAll(longTermContractRepository.findAll(ids));
		
		return contracts;
	}
}
