package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.repository.ResourceComponentRepository;

@Service
public class ResourceComponentService {

	@Autowired
	private ResourceComponentRepository resourceComponentRepository;

	public ResourceComponent findById(int id) {
		return resourceComponentRepository.findById(id);
	}

	public List<ResourceComponent> findByContractresourceAndEvent(Contractresource contractresource,
			ContractShipmentEvent event) {
		return resourceComponentRepository.findByContractresourceAndEventOrderByPriceComponent_ComponentType_Id(contractresource, event);
	}

	
	public List<ResourceComponent> findByContractresourceAndEventAndBlAndDisportDeclaration(Contractresource contractresource,
			ContractShipmentEvent event,Ladingbill bl, DisportDeclaration disportDeclaration){
		return resourceComponentRepository.findByContractresourceAndEventAndBlAndDisportDeclaration(contractresource, event, bl, disportDeclaration);
	}
	
	
	public ResourceComponent findByContractresourceAndEventAndPriceComponent(Contractresource contractresource,
			ContractShipmentEvent event, PriceIndex priceComponent) {
		return resourceComponentRepository.findByContractresourceAndEventAndPriceComponent(contractresource, event,
				priceComponent);
	}
	
	public ResourceComponent findByContractresourceAndComponentNameAndPriceComponent(Contractresource contractresource,String componentName, PriceIndex priceComponent)
	{
		List<ResourceComponent> result = resourceComponentRepository.findByContractresourceAndComponentNameAndPriceComponent(contractresource, componentName, priceComponent);
		if(result.size() > 0){
			return result.get(0);
		}else{
			return null;
		}
	}
	
	public ResourceComponent findByContractresourceAndBlAndEventAndPriceComponent(Contractresource contractresource,
			Ladingbill bl, ContractShipmentEvent event, PriceIndex priceComponent){
		return resourceComponentRepository.findByContractresourceAndBlAndEventAndPriceComponent(contractresource, bl, event, priceComponent);
	}
	
	public ResourceComponent findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(Contractresource contractresource,
			Ladingbill bl, DisportDeclaration disportDeclaration, PriceIndex priceComponent){
		return resourceComponentRepository.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(contractresource,null, bl, disportDeclaration, priceComponent);
	}
	
	public ResourceComponent findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(Contractresource contractresource,
			Ladingbill bl, DisportDeclaration disportDeclaration, PriceIndex priceComponent,ContractShipmentEvent event){
		return resourceComponentRepository.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent
				(contractresource,event, bl, disportDeclaration, priceComponent);
	}

	public List<String> QueryDistinctComponetNameByContractresource(Contractresource contractresource){
		
		return resourceComponentRepository.QueryDistinctComponetNameByContractresource(contractresource);
	}
	
	public ResourceComponent save(ResourceComponent contract) {
		return resourceComponentRepository.save(contract);
	}

	public void delete(ResourceComponent contract) {
		resourceComponentRepository.delete(contract);
	}

	public void deleteByContractresource(Contractresource contractresource) {
		resourceComponentRepository.deleteByContractresource(contractresource);
	}

	public List<PriceIndex> QueryDistinctCompontByContractresource(Contractresource contractresource,
			Commodity commodity) {
		return resourceComponentRepository.QueryDistinctCompontByContractresource(contractresource, commodity);
	}
	
	public List<ResourceComponent> findByBlAndNullDd(Ladingbill bl) {
		return resourceComponentRepository.findByBlAndNullDd(bl);
	}
	
	public List<ResourceComponent> findByBlAndComponentType(Ladingbill bl, Item componentType) {
		return resourceComponentRepository.findByBlAndComponentType(bl, componentType);
	}
	
	public List<ResourceComponent> findByContractresourceAndComponentType(Contractresource contractresource, Item componentType) {
		return resourceComponentRepository.findByContractresourceAndComponentType(contractresource, componentType);
	}
	
	public void deleteByBl(Ladingbill bl){
		resourceComponentRepository.deleteByBl(bl);
	}
	
	public List<ResourceComponent> findByContractresource(Contractresource contractresource) {
		return resourceComponentRepository.findByContractresource(contractresource);
	}
}
