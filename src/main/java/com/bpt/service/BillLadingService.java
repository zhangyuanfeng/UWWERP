package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;
import com.bpt.repository.BillLadingRepository;
import com.bpt.repository.CityRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class BillLadingService {
	
	@Autowired
	private BillLadingRepository billLadingRepository;
	
	public Ladingbill findById(Integer id){
		return billLadingRepository.findById(id);
	};

	public List<Ladingbill> findByResource(Contractresource contractresource){
		return billLadingRepository.findByResource(contractresource);
	};
	
	public Ladingbill findByResourceAndBlRef(Contractresource contractresource,String blRef){
		return billLadingRepository.findByResourceAndBlRef(contractresource, blRef);
	}
	
	public Ladingbill findByResourceCounterpartyResourceAndBlRef(Contractresource contractresource,String blRef){
		return billLadingRepository.findByResourceCounterpartyResourceAndBlRef(contractresource, blRef);
	}
    
	public void save(Ladingbill bl){
		billLadingRepository.save(bl);
	}

	
	public void delete(Ladingbill bl){
		billLadingRepository.delete(bl);
	}
	
	public Double getLoadTotalQty(Contractresource contractresource) {
		return billLadingRepository.getLoadTotalQty(contractresource);
	}
}
