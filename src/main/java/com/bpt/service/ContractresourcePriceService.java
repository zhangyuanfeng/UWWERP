package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.repository.ContractResourcePriceRepository;
import com.bpt.repository.ResourcePriceQpRepository;

@Service
public class ContractresourcePriceService {

	@Autowired
	private ContractResourcePriceRepository contractResourcePriceRepository;

	@Autowired
	private ResourcePriceQpRepository resourcePriceQPRepository;

	public ContractResourcePrice findById(Integer id) {
		return contractResourcePriceRepository.findById(id);
	}

	public ContractResourcePrice findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractResourcePriceRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public List<ContractResourcePrice> findByContractRresource(Contractresource contractresource) {
		return contractResourcePriceRepository.findByContractResource(contractresource);
	}

	public ContractResourcePrice findByContractResourceAndComponentNameAndPriceType(Contractresource resource,
			String componentName, Item priceType) {
		ContractResourcePrice price = contractResourcePriceRepository
				.findByContractResourceAndComponentNameAndPriceType(resource, componentName, priceType);
		return price;
	}

	public ContractResourcePrice findByContractResourceAndComponentNameAndComponentDetailAndPriceType(
			Contractresource resource, String componentName, String componentDetail, Item priceType) {
		ContractResourcePrice price = contractResourcePriceRepository
				.findByContractResourceAndComponentNameAndComponentDetailAndPriceType(resource, componentName,
						componentDetail, priceType);
		if (price == null)
			return price;

		price.addResourcePriceQp(resourcePriceQPRepository.findByContractResourcePrice(price));

		return price;
	}

	public List<ContractResourcePrice> findByContractResourceAndPriceType(Contractresource resource, Item priceType) {
		List<ContractResourcePrice> list = contractResourcePriceRepository.findByContractResourceAndPriceType(resource,
				priceType);
		// 取资源单价格数据时 直接把对应的qp信息也取出 方便显示
		for (ContractResourcePrice price : list) {
			price.addResourcePriceQp(resourcePriceQPRepository.findByContractResourcePrice(price));
		}
		return list;

	}

	public List<ContractResourcePrice> findAll() {
		return contractResourcePriceRepository.findAll();
	}

	public ContractResourcePrice save(ContractResourcePrice contract) {
		return contractResourcePriceRepository.save(contract);
	}

	public List<ContractResourcePrice> save(List<ContractResourcePrice> contractResourcePrices) {
		return (List<ContractResourcePrice>) contractResourcePriceRepository.save(contractResourcePrices);
	}

	public void delete(ContractResourcePrice contract) {
		contractResourcePriceRepository.delete(contract);
	}

	public void deleteByContractResource(Contractresource contractid) {
		contractResourcePriceRepository.deleteByContractResource(contractid);
	}

	public void copyPrice(Contractresource oldone, Contractresource newone) {
		List<ContractResourcePrice> oldList = contractResourcePriceRepository.findByContractResource(oldone);

		for (ContractResourcePrice item : oldList) {
			ContractResourcePrice newItem = new ContractResourcePrice();
			newItem.setComponentDetail(item.getComponentDetail());
			newItem.setComponentName(item.getComponentName());
			newItem.setContractResource(newone);
			newItem.setPrecision(item.getPrecision());
			newItem.setPriceType(item.getPriceType());
			newItem.setUomType(item.getUomType());

			newItem = contractResourcePriceRepository.save(newItem);

			List<ResourcePriceQp> oldQPList = resourcePriceQPRepository.findByContractResourcePrice(item);

			for (ResourcePriceQp QPItem : oldQPList) {
				ResourcePriceQp newQP = new ResourcePriceQp();
				newQP.setContractResourcePrice(newItem);
				newQP.setDayAfter(QPItem.getDayAfter());
				newQP.setDayBefore(QPItem.getDayBefore());
				newQP.setPeriodTypeId(QPItem.getPeriodTypeId());
				newQP.setPriceIndexName(QPItem.getPriceIndexName());
				newQP.setPriceIndexNameId(QPItem.getPriceIndexNameId());
				newQP.setReferenceEventId(QPItem.getReferenceEventId());

				resourcePriceQPRepository.save(newQP);
			}

		}

	}
}
