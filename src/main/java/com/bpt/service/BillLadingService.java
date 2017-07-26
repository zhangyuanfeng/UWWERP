package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.repository.BillLadingRepository;
import com.bpt.util.StringUtils;

@Service
public class BillLadingService {

	@Autowired
	private BillLadingRepository billLadingRepository;

	public Ladingbill findById(Integer id) {
		return billLadingRepository.findById(id);
	};

	public List<Ladingbill> findByResource(Contractresource contractresource) {
		return billLadingRepository.findByResource(contractresource);
	};

	public Ladingbill findByResourceAndBlRef(Contractresource contractresource, String blRef) {
		if (contractresource == null || StringUtils.isTrimEmpty(blRef))
			return null;

		return billLadingRepository.findByResourceAndBlRef(contractresource, blRef);
	}

	public Ladingbill findByResourceCounterpartyResourceAndBlRef(Contractresource contractresource, String blRef) {
		return billLadingRepository.findByResourceCounterpartyResourceAndBlRef(contractresource.getId(), blRef);
	}

	public void save(Ladingbill bl) {
		billLadingRepository.save(bl);
	}

	public void delete(Ladingbill bl) {
		billLadingRepository.delete(bl);
	}

	public BigDecimal getLoadTotalQty(Contractresource contractresource) {
		return billLadingRepository.getLoadTotalQty(contractresource);
	}
}
