package com.bpt.service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.ContractPaymentDetailRepository;
import com.bpt.repository.ContractPaymentRepository;

@Service
public class ContractPaymentService {

	@Autowired
	private ContractPaymentRepository contractPaymentRepository;

	@Autowired
	private ContractPaymentDetailRepository contractPaymentDetailRepository;

	public ContractPayment findById(Integer id) {
		return contractPaymentRepository.findById(id);
	}

	public String findPaymentRefById(Integer id) {
		ContractPayment contractPayment = contractPaymentRepository.findById(id);
		if(contractPayment!=null){
			return contractPayment.getPaymentRef();
		}else{
			return "";
		}
	}

	public List<ContractPayment> findByContract(Contract contract) {
		List<ContractPayment> list = contractPaymentDetailRepository.findContractPaymentByContract(contract);
		list.addAll(contractPaymentRepository.findByContractId(contract.getId()));
		return list;
	}

	public List<ContractPayment> findByPaymentStatus(Item status) {
		return contractPaymentRepository.findByPaymentStatus(status);
	}

	public List<ContractPayment> findAll() {
		return (List<ContractPayment>) contractPaymentRepository.findAll();
	}

	public BigDecimal findTotalAmountByLC(Letterofcredit lc) {
		return contractPaymentRepository.findTotalAmountByLC(lc);
	}

	public ContractPayment save(ContractPayment contractPayment) {
		if(contractPayment.getAmount()==null)
			contractPayment.setAmount(new BigDecimal("0"));
		return contractPaymentRepository.save(contractPayment);
	}

	public void delete(ContractPayment contract) {
		contractPaymentRepository.delete(contract);
	}

	public ContractPayment findByPaymentRef(String paymentRef){
		return contractPaymentRepository.findByPaymentRef(paymentRef);
	}

	/**
	 * PaymentRef自动生成
	 * 生成规则如下
		日期+流水号
	 * @return
	 */
	public String findPaymentRef() {
		int number = contractPaymentRepository.findforPaymentRef();
		number += 1;

		DecimalFormat df = new DecimalFormat("000");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

		return sdf.format(new Date()) + df.format(number);
	}

	public List<ContractPayment> findByPaymentDateRangeStatus(Date startDate, Date endDate, Item ... status){
		return contractPaymentRepository.findByPaymentDateRangeStatus(startDate, endDate, status);
	}
}
