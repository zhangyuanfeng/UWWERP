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
import com.bpt.util.StringUtils;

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
		return findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource,bl, null, priceComponent,null);
	}
	
	public ResourceComponent findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(Contractresource contractresource,
			Ladingbill bl, DisportDeclaration disportDeclaration, PriceIndex priceComponent){
		return findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource,bl, disportDeclaration, priceComponent,null);
	}
	
	public ResourceComponent findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(Contractresource contractresource,
			Ladingbill bl, DisportDeclaration disportDeclaration, PriceIndex priceComponent,ContractShipmentEvent event){
		List<ResourceComponent> result = resourceComponentRepository.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent
				(contractresource,event, bl, disportDeclaration, priceComponent);
		if(result.size() > 0){
			return result.get(0);
		}else{
			return null;
		}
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
	
	public ResourceComponent findByBlAndPriceComponentAndComponentName(Ladingbill bl, PriceIndex priceComponent, String componentName) {
		if (bl == null || priceComponent == null || StringUtils.isTrimEmpty(componentName)) {
			return null;
		}
		
		componentName = componentName == null ? "" : componentName.toLowerCase();
		
		List<ResourceComponent> result = 
				resourceComponentRepository.findByContractresourceAndComponentNameAndPriceComponent(bl.getResource(), componentName, priceComponent);
		if(result.size() > 0){
			return result.get(0);
		}else{
			return null;
		} 
	}
	
	public ResourceComponent findByContractresourceAndPriceComponentAndComponentName(Contractresource contractresource, PriceIndex priceComponent, String componentName) {
		if (contractresource == null || priceComponent == null || StringUtils.isTrimEmpty(componentName)) {
			return null;
		}
		
		componentName = componentName == null ? "" : componentName.toLowerCase();
		
		List<ResourceComponent> result = 
				resourceComponentRepository.findByContractresourceAndPriceComponentAndComponentName(contractresource, priceComponent, componentName);
		
		if(result.size() > 0){
			return result.get(0);
		}else{
			return null;
		} 
	}
	
	public List<ResourceComponent> findByContractresourceAndComponentTypeAndComponentName(Contractresource contractresource, Item componentType,
			String componentName) {
		componentName = componentName == null ? "" : componentName.toLowerCase();
		return resourceComponentRepository.findByContractresourceAndComponentTypeAndComponentName(contractresource, componentType, componentName);
	}
	
	public void deleteByBl(Ladingbill bl){
		resourceComponentRepository.deleteByBl(bl);
	}
	
	public List<ResourceComponent> findByContractresource(Contractresource contractresource) {
		return resourceComponentRepository.findByContractresource(contractresource);
	}
	
	public List<ResourceComponent> findByBl(Ladingbill bl) {
		return resourceComponentRepository.findByBl(bl);
	}
	
	public List<ResourceComponent> findByContractresourceAndComponentType(Contractresource contractresource, Item componentType) {
		return resourceComponentRepository.findByContractresourceAndComponentType(contractresource, componentType);
	}
}
