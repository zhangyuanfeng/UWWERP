package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.PriceIndex;
import com.bpt.repository.ContractCostPriceDetailRepository;

@Service
public class ContractCostPriceDetailService {

	@Autowired
	private ContractCostPriceDetailRepository contractCostPriceDetailRepository;
	
	@Autowired
	private ContractresourcePriceService contractResourcePriceService;

	public ContractCostPriceDetail findById(Integer id) {
		return contractCostPriceDetailRepository.findById(id);
	}

	public ContractCostPriceDetail findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractCostPriceDetailRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public ContractCostPriceDetail findByResourcePriceAndPriceIndex(ContractResourcePrice resourcePrice,
			PriceIndex priceIndex) {
		if (resourcePrice == null || resourcePrice.getId() == null || priceIndex == null || priceIndex.getId() == null)
			return null;

		return contractCostPriceDetailRepository.findByResourcePriceAndPriceIndex(resourcePrice, priceIndex);
	}

	public void deleteByResourcePrice(ContractResourcePrice contractid) {
		contractCostPriceDetailRepository.deleteByResourcePrice(contractid);
	}
	
	public void deleteByResource(Contractresource resource) {
		List<ContractResourcePrice> priceList = contractResourcePriceService.findByContractRresource(resource);
		for(ContractResourcePrice price:priceList)
			contractCostPriceDetailRepository.deleteByResourcePrice(price);
	}

	public List<ContractCostPriceDetail> findByResourcePrice(ContractResourcePrice resourcePrice) {
		if (resourcePrice == null || resourcePrice.getId() == null)
			return new ArrayList<ContractCostPriceDetail>();

		return contractCostPriceDetailRepository.findByResourcePrice(resourcePrice);
	}

	public ContractCostPriceDetail save(ContractCostPriceDetail contractCostPriceDetail) {
		if (contractCostPriceDetail == null || contractCostPriceDetail.getResourcePrice() == null
				|| contractCostPriceDetail.getResourcePrice().getId() == null
				|| contractCostPriceDetail.getPriceIndex() == null
				|| contractCostPriceDetail.getPriceIndex().getId() == null)
			return null;

		ContractCostPriceDetail tmp = contractCostPriceDetailRepository.findByResourcePriceAndPriceIndex(
				contractCostPriceDetail.getResourcePrice(), contractCostPriceDetail.getPriceIndex());

		if (tmp != null)
			contractCostPriceDetail.setId(tmp.getId());

		return contractCostPriceDetailRepository.save(contractCostPriceDetail);
	}

	public List<ContractCostPriceDetail> save(List<ContractCostPriceDetail> list) {
		if (ObjectUtils.isEmpty(list))
			return new ArrayList<ContractCostPriceDetail>();

		List<ContractCostPriceDetail> details = new ArrayList<ContractCostPriceDetail>();
		for (ContractCostPriceDetail detail : list) {
			detail = save(detail);
			if (detail != null)
				details.add(save(detail));
		}

		return details;
	}
}
