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

import com.bpt.entity.BLMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;
import com.bpt.repository.BLMappingRepository;
import com.bpt.repository.BLResourceMappingRepository;
import com.bpt.repository.BillLadingRepository;
import com.bpt.repository.CityRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class BLMappingService {

	@Autowired
	private BLMappingRepository blMappingRepository;

	public BLMapping findById(Integer id) {
		return blMappingRepository.findById(id);
	}

	public List<Ladingbill> findBLByParent(Contractresource contractresource) {
		return blMappingRepository.findBLByParent(contractresource);
	}

	public BLMapping findByChildBL(Ladingbill ladingbill) {
		return blMappingRepository.findByChildBL(ladingbill);
	}

	public Double findParentUsedAmount(Contractresource contractresource) {
		return blMappingRepository.findParentUsedAmount(contractresource);
	}

	public void save(BLMapping blm) {
		blMappingRepository.save(blm);
	}

	public void delete(BLMapping blm) {
		blMappingRepository.delete(blm);
	}

	public List<Ladingbill> findByParentBL(Ladingbill ladingbill) {
		return blMappingRepository.findByParentBL(ladingbill);
	}
	
	public Ladingbill findParentByChildBL(Ladingbill ladingbill){
		return blMappingRepository.findParentByChildBL(ladingbill);
	}
}
