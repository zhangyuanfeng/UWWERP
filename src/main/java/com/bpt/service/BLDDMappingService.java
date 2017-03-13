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

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.BLMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;
import com.bpt.repository.BLDDMappingRepository;
import com.bpt.repository.BLMappingRepository;
import com.bpt.repository.BLResourceMappingRepository;
import com.bpt.repository.BillLadingRepository;
import com.bpt.repository.CityRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class BLDDMappingService {
	
	@Autowired
	private BLDDMappingRepository blDDMappingRepository;
	
	public BLDDMapping findById(Integer id){
		return blDDMappingRepository.findById(id);
	}

	public List<BLDDMapping> findByBl(Ladingbill bl){
		return blDDMappingRepository.findByBl(bl);
	}
    
	public void save(BLDDMapping blm){
		blDDMappingRepository.save(blm);
	}

	
	public void delete(BLDDMapping blm){
		blDDMappingRepository.delete(blm);
	}
	
	public List<BLDDMapping> findByDisportDeclaration(DisportDeclaration disportDeclaration) {
		return blDDMappingRepository.findByDisportDeclaration(disportDeclaration);
	}
}
