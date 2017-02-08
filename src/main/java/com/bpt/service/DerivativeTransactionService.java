package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeTransaction;
import com.bpt.repository.DerivativeTransactionRepository;

@Service
public class DerivativeTransactionService {

	@Autowired
	private DerivativeTransactionRepository derivativeTransactionRepository;

	public DerivativeTransaction findById(int id) {
		return derivativeTransactionRepository.findById(id);
	}
	
	public DerivativeTransaction save(DerivativeTransaction derivativeTransaction) {
		return derivativeTransactionRepository.save(derivativeTransaction);
	}
	
	public List<DerivativeTransaction> save(List<DerivativeTransaction> derivativeTransactionList) {
		return (List<DerivativeTransaction>) derivativeTransactionRepository.save(derivativeTransactionList);
	}

	public void delete(DerivativeTransaction derivativeTransaction) {
		derivativeTransactionRepository.delete(derivativeTransaction);
	}

	public List<DerivativeTransaction> findAll() {
		return derivativeTransactionRepository.findAll();
	}
}
