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

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;
import com.bpt.repository.BLResourceMappingRepository;
import com.bpt.repository.BillLadingRepository;
import com.bpt.repository.CityRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class BLResourceMappingService {
	
	@Autowired
	private BLResourceMappingRepository blResourceMappingRepository;
	
	public BLResourceMapping findById(Integer id){
		return blResourceMappingRepository.findById(id);
	};

	public List<Ladingbill> findBLByResource(Contractresource contractresource){
		return blResourceMappingRepository.findBLByResource(contractresource);
	};
    
	public void save(BLResourceMapping blm){
		blResourceMappingRepository.save(blm);
	}

	
	public void delete(BLResourceMapping blm){
		blResourceMappingRepository.delete(blm);
	}
	
	public Double getLoadTotalQty(Contractresource contractresource) {
		return blResourceMappingRepository.getLoadTotalQty(contractresource);
	}
}
