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
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;
import com.bpt.repository.BLMappingRepository;
import com.bpt.repository.BLResourceMappingRepository;
import com.bpt.repository.BillLadingRepository;
import com.bpt.repository.CityRepository;
import com.bpt.repository.DisportDeclarationRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class DisportDeclarationService {
	
	@Autowired
	private DisportDeclarationRepository disportDeclarationRepository;
	
	public DisportDeclaration findById(Integer id){
		return disportDeclarationRepository.findById(id);
	}

	public List<DisportDeclaration> findByResource(Contractresource contractresource){
		return disportDeclarationRepository.findByResource(contractresource);
	}
	
	public DisportDeclaration findByResourceAndPortName(Contractresource contractresource,String portName){
		return disportDeclarationRepository.findByResourceAndPortName(contractresource, portName);
	}

	public DisportDeclaration findByResourceCounterpartyResourceAndPortName(Contractresource contractresource,String portName){
		return disportDeclarationRepository.findByResourceCounterpartyResourceAndPortName(contractresource, portName);
	}
	
	public void save(DisportDeclaration blm){
		disportDeclarationRepository.save(blm);
	}

	
	public void delete(DisportDeclaration blm){
		disportDeclarationRepository.delete(blm);
	}
}
