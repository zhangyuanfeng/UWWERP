package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractAmend;
import com.bpt.repository.ContractAmendRepository;

/**
 * amend 合同结果处理页面
 * @author zhangxiuzhi
 *
 */
@Service
public class ContractAmendService {

	@Autowired
	private ContractAmendRepository contractAmendRepository;

	public ContractAmend save(ContractAmend contractAmend){
		ContractAmend tmp = contractAmendRepository.findOne(contractAmend.getId());
		return contractAmendRepository.save(contractAmend);
	}
	
	public ContractAmend findOne(int id){
		return contractAmendRepository.findOne(id);
	}

	public void delete(int id){
		contractAmendRepository.delete(id);
	}
}
