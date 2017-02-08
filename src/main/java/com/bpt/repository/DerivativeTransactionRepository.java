package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeTransaction;

@Repository
public interface DerivativeTransactionRepository extends CrudRepository<DerivativeTransaction, Integer> {

	public DerivativeTransaction findById(int id);
	
	public List<DerivativeTransaction> findAll();
}
