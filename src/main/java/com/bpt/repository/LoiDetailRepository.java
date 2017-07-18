package com.bpt.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Loi;
import com.bpt.entity.LoiDetail;
import com.bpt.entity.Port;

@Repository
public interface LoiDetailRepository extends CrudRepository<LoiDetail, Integer> {

	public List<LoiDetail> findAll();
	
	public List<LoiDetail> findByLoi(Loi loi);
	
	public LoiDetail findById(Integer id);
	
	public LoiDetail findByLoiAndResourceAndDisportAndCounterparty(Loi loi, Contractresource resource, Port disport, Company counterparty);
	
	@Transactional
	public void deleteByLoi(Loi loi);
}
