package com.bpt.service;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;
import com.bpt.repository.BLDDMappingRepository;
import com.bpt.repository.DisportDeclarationRepository;
import com.bpt.util.ObjectUtils;

@Service
public class DisportDeclarationService {

	@Autowired
	private DisportDeclarationRepository disportDeclarationRepository;

	@Autowired
	private BLDDMappingRepository blDDMappingRepository;
	

	public DisportDeclaration findById(Integer id) {
		return disportDeclarationRepository.findById(id);
	}

	public List<DisportDeclaration> findByResource(Contractresource contractresource) {
		return disportDeclarationRepository.findByResource(contractresource);
	}

	public List<DisportDeclaration> findByResourceAndPortName(Contractresource contractresource, String portName) {
		return disportDeclarationRepository.findByResourceAndPortName(contractresource, portName);
	}

	public List<DisportDeclaration> findByResourceCounterpartyResourceAndPortName(Contractresource contractresource,
			String portName) {
		return disportDeclarationRepository.findByResourceCounterpartyResourceIdAndPortName(contractresource.getId(), portName);
	}
	
	public List<DisportDeclaration> findByResourceCounterpartyResource(Contractresource contractresource) {
		return disportDeclarationRepository.findByResourceCounterpartyResourceId(contractresource.getId());
	}
	
	public DisportDeclaration findByLadingAndPortName(Ladingbill bl,
			String portName) {
		List<BLDDMapping> blddList = blDDMappingRepository.findByBl(bl);
		for(BLDDMapping bldd:blddList){
			if(bldd.getDisportDeclaration()!=null&&bldd.getDisportDeclaration().getPort()!=null&&bldd.getDisportDeclaration().getPort().getName().equals(portName)){
				return bldd.getDisportDeclaration();
			}
		}
		return null;
	}

	public void save(DisportDeclaration blm) {
		disportDeclarationRepository.save(blm);
	}

	public void delete(DisportDeclaration blm) {
		disportDeclarationRepository.delete(blm);
	}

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
	
	public void deleteByResource(Contractresource resource) {
		disportDeclarationRepository.deleteByResource(resource);	
	}
}
