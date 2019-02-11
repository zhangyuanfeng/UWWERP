package com.bpt.ui.view.physical.Contract.Parameter;

import java.math.BigDecimal;
import java.util.List;

import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;

public class ResourceComponentTemplete {
	private List<ResourceComponent> componetList;

	public List<ResourceComponent> getComponetList() {
		return componetList;
	}

	public void setComponetList(List<ResourceComponent> componetList) {
		this.componetList = componetList;
	}
	
	public ResourceComponent getByComponentNameAndPriceComponent(String componentValueStage, PriceIndex priceComponent){
		ResourceComponent resourceComponent = null;
		if(componetList!=null){
			for(ResourceComponent component:componetList){
				if(component.getPriceComponent()!=null&&component.getPriceComponent().getId().intValue()== priceComponent.getId().intValue() &&
						componentValueStage.equalsIgnoreCase(component.getComponentValueStage())){
					resourceComponent = component;
					break;
				}
			}
		}
		return resourceComponent;
	}
	
	public BigDecimal getTotalQuantity(String componentValueStage, PriceIndex priceComponent){
		BigDecimal weghtSum = new BigDecimal("0");
		if(componetList!=null){
			for(ResourceComponent component:componetList){
				if(component.getValue()!=null&&component.getPriceComponent()!=null&&component.getPriceComponent().getId().intValue()== priceComponent.getId().intValue() &&
						component.getComponentValueStage()!=null && component.getComponentValueStage().contains(componentValueStage) ){
					weghtSum = weghtSum.add(component.getValue());
				}
			}
		}
		return weghtSum;
	}
	
}
