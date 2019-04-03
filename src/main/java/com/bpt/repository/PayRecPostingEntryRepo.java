package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.PayRecPostingEntry;

@Repository
public interface PayRecPostingEntryRepo extends CrudRepository<PayRecPostingEntry, Integer> {
	public PayRecPostingEntry findById(Integer id);
	
	public List<PayRecPostingEntry> findByPostFlag(Integer x);
	
	public PayRecPostingEntry findByPayRecNo(String payRecNo);
	
	public List<PayRecPostingEntry> findByPayRecNoAndPostFlag(String payRecNo,Integer postFlag);
}
