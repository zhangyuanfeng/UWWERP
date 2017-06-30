package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractStatus;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.LongTermContractCommodity;
import com.bpt.repository.LongTermContractCommodityRepository;
import com.bpt.repository.LongTermContractRepository;
import com.constant.ItemConstants;

@Service
public class LongTermContractService {

	@Autowired
	private LongTermContractRepository longTermContractRepository;
	@Autowired
	private LongTermContractCommodityRepository longTermContractCommodityRepository;
	@Autowired
	private JdbcTemplate jdbcTemplate;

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
}
