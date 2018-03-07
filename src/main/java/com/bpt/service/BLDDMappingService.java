package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;
import com.bpt.repository.BLDDMappingRepository;

@Service
public class BLDDMappingService {

	@Autowired
	private BLDDMappingRepository blDDMappingRepository;

	public BLDDMapping findById(Integer id) {
		return blDDMappingRepository.findById(id);
	}
	
	public BLDDMapping findByBlAndDisportDeclaration(Ladingbill bl,DisportDeclaration disportDeclaration) {
		return blDDMappingRepository.findByBlAndDisportDeclaration(bl, disportDeclaration);
	}

	public List<BLDDMapping> findByBl(Ladingbill bl) {
		return blDDMappingRepository.findByBl(bl);
	}

	public void save(BLDDMapping blm) {
		blDDMappingRepository.save(blm);
	}

	public void delete(BLDDMapping blm) {
		blDDMappingRepository.delete(blm);
	}

	public List<BLDDMapping> findByDisportDeclaration(DisportDeclaration disportDeclaration) {
		return blDDMappingRepository.findByDisportDeclaration(disportDeclaration);
	}

	public void delete(List<BLDDMapping> blmList) {
		blDDMappingRepository.delete(blmList);
	}

	public BigDecimal getAssignedQty(Ladingbill bl) {
		return blDDMappingRepository.getAssignedQty(bl);
	}
	
	public void deleteByDisportDeclarationResource(Contractresource resource) {
		blDDMappingRepository.deleteByDisportDeclarationResource(resource);
	}

}
