package com.bpt.service;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.DisportDeclaration;
import com.bpt.repository.BLDDMappingRepository;
import com.bpt.repository.DisportDeclarationRepository;

@Service
public class DisportDeclarationService {

	@Autowired
	private DisportDeclarationRepository disportDeclarationRepository;

	@Autowired
	private BLDDMappingRepository blDDMappingRepository;
	
	public DisportDeclaration save(DisportDeclaration disportDeclaration, Set<BLDDMapping> blDDMappingSet) {
		if (!ObjectUtils.isEmpty(blDDMappingSet)) {
			for (BLDDMapping tmp : blDDMappingSet) {
				tmp.setDisportDeclaration(disportDeclaration);
			}
		}

		disportDeclarationRepository.save(disportDeclaration);

		blDDMappingRepository.save(blDDMappingSet);

		return disportDeclaration;
	}
}
