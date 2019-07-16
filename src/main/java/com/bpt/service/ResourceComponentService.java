package com.bpt.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.repository.ResourceComponentRepository;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;

@Service
public class ResourceComponentService {

	@Autowired
	private ResourceComponentRepository resourceComponentRepository;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private BLMappingService blMappingService;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private CommodityTypicalValueService commodityTypicalValueService;
	
	// 更新资源的合同指标
    // 不要@Transactional
    public void updateContractValueResourceComponentByContractresource(Contractresource contractresource) {
        // 合同指标阶段
        String componentValueStage = "Contract Value";
 
        // 先删除指定资源原有的合同指标值
        resourceComponentRepository.deleteByContractresourceAndComponentValueStage(contractresource,
                componentValueStage);
        
        initContractParament(contractresource);
    }
    
    public void initContractParament(Contractresource contractresource) {
        // 合同指标阶段
        String componentValueStage = "Contract Value";
        
        // 再为指定资源新增指定指标值
        List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService
                .findByCommodityId(contractresource.getCommodityId());
 
        // 合同创建事件
        ContractShipmentEvent contractShipEvent = contractShipmentEventService.findByContractAndEventId(
                contractresource.getContract(), ItemEnum.getInstance().CONTRACT_CREATE.getItem());
 
        BigDecimal waterValue = new BigDecimal("0");
        // 设置一些基本资源指标
        for (CommodityTypicalValue typicalValue : typicalValueList) {
            ResourceComponent resourcecomponent = new ResourceComponent();
            resourcecomponent.setContractresource(contractresource);
            resourcecomponent.setEvent(contractShipEvent);
            resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
            if (typicalValue.getStandardValue() != null && NumberUtils.isFloatNumber(typicalValue.getStandardValue()))
                resourcecomponent.setValue(new BigDecimal(typicalValue.getStandardValue()));
            if (typicalValue.getMaxValue() != null && NumberUtils.isFloatNumber(typicalValue.getMaxValue()))
                resourcecomponent.setMaxValue(new BigDecimal(typicalValue.getMaxValue()));
            if (typicalValue.getMinValue() != null && NumberUtils.isFloatNumber(typicalValue.getMinValue()))
                resourcecomponent.setMinValue(new BigDecimal(typicalValue.getMinValue()));
            resourcecomponent.setComponentValueStage(componentValueStage);
            save(resourcecomponent);
            if (typicalValue.getPriceComponent().getId() == ItemConstants.PRICE_INDEX_Moisture && typicalValue.getStandardValue()!=null) {
                waterValue = new BigDecimal(typicalValue.getStandardValue());
            }
        }
 
        BigDecimal dmtValue = new BigDecimal("0");
        BigDecimal wmtValue = new BigDecimal("0");
        // 根据unit确定输入的量是干吨还是湿吨量
        if (contractresource.getUint().getName().equals("DMT")) {
            // 干吨
            dmtValue = contractresource.getQuantity();
            // 反算湿吨
            wmtValue = dmtValue.multiply(new BigDecimal("100")).divide((new BigDecimal("100").subtract(waterValue)), 3,
                    RoundingMode.HALF_UP);
        } else {
            // 湿吨
            wmtValue = contractresource.getQuantity();
            // 干吨
            dmtValue = wmtValue.multiply(new BigDecimal("100").subtract(waterValue)).divide(new BigDecimal("100"), 3,
                    RoundingMode.HALF_UP);
        }
 
        PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
        PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
 
        // 独立设置资源的干吨指标
        ResourceComponent resourcecomponentDMT = new ResourceComponent();
        resourcecomponentDMT.setContractresource(contractresource);
        resourcecomponentDMT.setEvent(contractShipEvent);
        resourcecomponentDMT.setPriceComponent(DMT);
        resourcecomponentDMT.setValue(dmtValue);
        resourcecomponentDMT
                .setMaxValue(dmtValue.multiply(new BigDecimal("100").add(contractresource.getTolerancePlus()))
                        .divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
        resourcecomponentDMT
                .setMinValue(dmtValue.multiply(new BigDecimal("100").subtract(contractresource.getToleranceMinus()))
                        .divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
        resourcecomponentDMT.setComponentValueStage(componentValueStage);
        save(resourcecomponentDMT);
 
        // 独立设置资源的湿吨指标
        ResourceComponent resourcecomponentWMT = new ResourceComponent();
        resourcecomponentWMT.setContractresource(contractresource);
        resourcecomponentWMT.setEvent(contractShipEvent);
        resourcecomponentWMT.setPriceComponent(WMT);
        resourcecomponentWMT.setValue(wmtValue);
        resourcecomponentWMT.setComponentValueStage(componentValueStage);
        resourcecomponentWMT
                .setMaxValue(wmtValue.multiply(new BigDecimal("100").add(contractresource.getTolerancePlus()))
                        .divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
        resourcecomponentWMT
                .setMinValue(wmtValue.multiply(new BigDecimal("100").subtract(contractresource.getToleranceMinus()))
                        .divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
        save(resourcecomponentWMT);
    }

	public ResourceComponent findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return resourceComponentRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public ResourceComponent findById(int id) {
		return resourceComponentRepository.findById(id);
	}

	public List<ResourceComponent> findByContractresourceAndEvent(Contractresource contractresource,
			ContractShipmentEvent event) {
		return resourceComponentRepository.findByContractresourceAndEvent(contractresource, event);
	}
	
	public List<ResourceComponent> findNonZeroByContractresourceAndEvent(Contractresource contractresource,
			ContractShipmentEvent event) {
		return resourceComponentRepository
				.findByContractresourceAndEventOrderByPriceComponent_ComponentType_Id(contractresource, event);
	}

	public List<ResourceComponent> findByContractresourceAndPriceIndex(Contractresource contractresource,
			PriceIndex priceComponent) {
		return resourceComponentRepository.findByContractresourceAndPriceComponent(contractresource, priceComponent);
	}
	
	public List<ResourceComponent> findByContractresourceAndComponentValueStage(Contractresource contractresource,
            String componentValueStage) {
		return resourceComponentRepository.findByContractresourceAndComponentValueStage(contractresource,componentValueStage);
	}

	public List<ResourceComponent> findByContractresourceAndEventAndBlAndDisportDeclaration(
			Contractresource contractresource, ContractShipmentEvent event, Ladingbill bl,
			DisportDeclaration disportDeclaration) {
		return resourceComponentRepository.findByContractresourceAndEventAndBlAndDisportDeclaration(contractresource,
				event, bl, disportDeclaration);
	}

	public ResourceComponent findByContractresourceAndEventAndPriceComponent(Contractresource contractresource,
			ContractShipmentEvent event, PriceIndex priceComponent) {
		return resourceComponentRepository.findByContractresourceAndEventAndPriceComponent(contractresource.getId(), event.getId(),
				priceComponent.getId());
	}

	public ResourceComponent findByContractresourceAndComponentNameAndPriceComponent(Contractresource contractresource,
			String componentValueStage, PriceIndex priceComponent) {
		List<ResourceComponent> result = resourceComponentRepository
				.findByContractresourceAndComponentValueStageAndPriceComponent(contractresource, componentValueStage,
						priceComponent);
		if (result.size() > 0) {
			return result.get(0);
		} else {
			return null;
		}
	}

	public ResourceComponent findByContractresourceAndBlAndEventAndPriceComponent(Contractresource contractresource,
			Ladingbill bl, ContractShipmentEvent event, PriceIndex priceComponent) {
		return findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource, bl, null,
				priceComponent, null);
	}

	public ResourceComponent findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(
			Contractresource contractresource, Ladingbill bl, DisportDeclaration disportDeclaration,
			PriceIndex priceComponent) {
		return findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource, bl,
				disportDeclaration, priceComponent, null);
	}

	public ResourceComponent findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
			Contractresource contractresource, Ladingbill bl, DisportDeclaration disportDeclaration,
			PriceIndex priceComponent, ContractShipmentEvent event) {
		List<ResourceComponent> result = resourceComponentRepository
				.findByContractresourceAndEventAndBlAndDisportDeclarationAndPriceComponent(contractresource, event, bl,
						disportDeclaration, priceComponent);
		if (result.size() > 0) {
			return result.get(0);
		} else {
			return null;
		}
	}

	public List<String> QueryDistinctComponetNameByContractresource(Contractresource contractresource) {

		return resourceComponentRepository.QueryDistinctComponetNameByContractresource(contractresource);
	}

	public ResourceComponent save(ResourceComponent contract) {
		if(contract.getContractresource()==null){
			return null;
		}
		return resourceComponentRepository.save(contract);
	}
	
	public void save(List<ResourceComponent> resourceComponents) {
		for(ResourceComponent resourceComponent:resourceComponents) {
			resourceComponentRepository.save(resourceComponent);
		}
	}

	public void delete(ResourceComponent contract) {
		resourceComponentRepository.delete(contract);
	}

	public void deleteByContractresource(Contractresource contractresource) {
		resourceComponentRepository.deleteByContractresource(contractresource);
	}
	
	public void deleteByDisportDeclaration(DisportDeclaration dd) {
		resourceComponentRepository.deleteByDisportDeclaration(dd);
	}

	public List<PriceIndex> QueryDistinctCompontByContractresource(Contractresource contractresource,
			Commodity commodity) {
		return resourceComponentRepository.QueryDistinctCompontByContractresource(contractresource, commodity.getId());
	}

	public List<ResourceComponent> findByBlAndNullDd(Ladingbill bl) {
		return resourceComponentRepository.findByBlAndNullDd(bl);
	}

	public List<ResourceComponent> findByBlAndComponentType(Ladingbill bl, Item componentType) {
		return resourceComponentRepository.findByBlAndComponentType(bl, componentType);
	}

	public ResourceComponent findByBlAndPriceComponentAndComponentName(Ladingbill bl, PriceIndex priceComponent,
			String componentValueStage) {
		if (bl == null || priceComponent == null || StringUtils.isTrimEmpty(componentValueStage)) {
			return null;
		}

		componentValueStage = componentValueStage == null ? "" : componentValueStage.toLowerCase();

		List<ResourceComponent> result = resourceComponentRepository
				.findByContractresourceAndComponentValueStageAndPriceComponent(bl.getResource(), componentValueStage,
						priceComponent);
		if (result.size() > 0) {
			return result.get(0);
		} else {
			return null;
		}
	}

	public ResourceComponent findByContractresourceAndPriceComponentAndComponentName(Contractresource contractresource,
			PriceIndex priceComponent, String componentValueStage) {
		if (contractresource == null || priceComponent == null || StringUtils.isTrimEmpty(componentValueStage)) {
			return null;
		}

		componentValueStage = componentValueStage == null ? "" : componentValueStage.toLowerCase();

		List<ResourceComponent> result = resourceComponentRepository
				.findByContractresourceAndPriceComponentAndComponentValueStage(contractresource, priceComponent,
						componentValueStage);

		if (result.size() > 0) {
			return result.get(0);
		} else {
			return null;
		}
	}

	public List<ResourceComponent> findByContractresourceAndComponentTypeAndComponentName(
			Contractresource contractresource, Item componentType, String componentName) {
		componentName = componentName == null ? "" : componentName.toLowerCase();
		return resourceComponentRepository.findByContractresourceAndComponentTypeAndComponentValueStage(
				contractresource, componentType, componentName);
	}

	public void deleteByBl(Ladingbill bl) {
		resourceComponentRepository.deleteByBl(bl);
	}

	public List<ResourceComponent> findByContractresource(Contractresource contractresource) {
		return resourceComponentRepository.findByContractresource(contractresource);
	}

	public List<ResourceComponent> findByBl(Ladingbill bl) {
		return resourceComponentRepository.findByBl(bl);
	}

	public List<ResourceComponent> findByContractresourceAndComponentType(Contractresource contractresource,
			Item componentType) {
		return resourceComponentRepository.findByContractresourceAndComponentType(contractresource, componentType);
	}

	public List<ResourceComponent> findByContractresourceAndComponentValueStageAndComponentType(Contractresource contractresource,String stage, Item componentType){
		return resourceComponentRepository.findByContractresourceAndComponentValueStageAndComponentType(contractresource, stage, componentType);
	}
	
	public List<ResourceComponent> findByDisportDeclaration(DisportDeclaration dd) {
		return resourceComponentRepository.findByDisportDeclaration(dd);
	}

	public List<String> buildComponentList(Contractresource resourceItem) {
		List<String> componentNameList = new ArrayList<>();
		componentNameList.add(StringConstants.CONTRACT_CREATE);

		List<Ladingbill> bllist = blResourceMappingService.findBLByResource(resourceItem);
		List<ContractShipmentEvent> actualEvents = new ArrayList<>();
		List<ContractShipmentEvent> ftzEvents = new ArrayList<>();

		Item SGSItem = itemService.findById(ItemConstants.ITEM_SGS_RESULTS);
		actualEvents.addAll(contractShipmentEventService.findByContractresourceAndEventId(resourceItem, SGSItem));
		Item actualItem = itemService.findById(ItemConstants.ITEM_ACTUAL_RESULTS);
		actualEvents.addAll(contractShipmentEventService.findByContractresourceAndEventId(resourceItem, actualItem));
		ftzEvents.addAll(contractShipmentEventService.findByContractresourceAndEventId(resourceItem,
				ItemEnum.getInstance().CONTRACT_EVENT_FTZ_PORT.getItem()));

		for (Ladingbill ladingbill : bllist) {
			String propertyName = ladingbill.getBlRef() + "|Load|" + ladingbill.getLoadingPort().getName();
			componentNameList.add(propertyName);

			// 合同类型：买盘、卖盘
			Boolean isSell = resourceItem.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
			if (isSell) {// 卖盘
				List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(ladingbill);

				for (BLDDMapping bLDDMapping : bLDDMappings) {
					String DDpropertyName = ladingbill.getBlRef() + "|Disport|"
							+ bLDDMapping.getDisportDeclaration().getPort().getName();
					// 卸港CIQ
					componentNameList.add(DDpropertyName);

					// 卸港SGS和结算
					for (ContractShipmentEvent actualEvent : actualEvents) {
						String EventpropertyName = ladingbill.getBlRef() + "|" + actualEvent.getEventName() + "|"
								+ bLDDMapping.getDisportDeclaration().getPort().getName();

						componentNameList.add(EventpropertyName);
					}
				}
			} else {// 买盘
				// 获取买盘提单对应的出口提单
				List<Ladingbill> ladingbills = blMappingService.findByParentBL(ladingbill);
				for (ContractShipmentEvent ftzEvent : ftzEvents) {
					String ftzpropertyName = ladingbill.getBlRef() + "|FTZPort|"
							+ ftzEvent.getUnloadingPort().getName();
					componentNameList.add(ftzpropertyName);
					// 卸港SGS和结算
					for (ContractShipmentEvent actualEvent : actualEvents) {
						String EventpropertyName = ladingbill.getBlRef() + "|FTZ" + actualEvent.getEventName() + "|"
								+ ftzEvent.getUnloadingPort().getName();
						componentNameList.add(EventpropertyName);
					}
				}
				for (Ladingbill templadingbill : ladingbills) {
					List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(templadingbill);

					for (BLDDMapping bLDDMapping : bLDDMappings) {
						String DDpropertyName = templadingbill.getBlRef() + "|Disport|"
								+ bLDDMapping.getDisportDeclaration().getPort().getName();
						// 卸港CIQ
						componentNameList.add(DDpropertyName);

						// 卸港SGS和结算
						for (ContractShipmentEvent actualEvent : actualEvents) {
							String EventpropertyName = templadingbill.getBlRef() + "|" + actualEvent.getEventName()
									+ "|" + bLDDMapping.getDisportDeclaration().getPort().getName();
							componentNameList.add(EventpropertyName);
						}
					}
				}
			}

		}

		return componentNameList;
	}

	public List<String> buildDeclearComponentList(Contractresource resourceItem) {
		List<String> componentNameList = new ArrayList<>();

		List<Ladingbill> bllist = blResourceMappingService.findBLByResource(resourceItem);

		for (Ladingbill ladingbill : bllist) {
			// 合同类型：买盘、卖盘
			Boolean isSell = resourceItem.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
			if (isSell) {// 卖盘
				List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(ladingbill);
				for (BLDDMapping bLDDMapping : bLDDMappings) {
					String DDpropertyName = ladingbill.getBlRef() + "|Declare|"
							+ bLDDMapping.getDisportDeclaration().getPort().getName();
					// 卸港宣港
					componentNameList.add(DDpropertyName);
				}
			} else {// 买盘
				// 获取买盘提单对应的出口提单
				List<Ladingbill> ladingbills = blMappingService.findByParentBL(ladingbill);
				for (Ladingbill templadingbill : ladingbills) {
					List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(templadingbill);

					for (BLDDMapping bLDDMapping : bLDDMappings) {
						String DDpropertyName = templadingbill.getBlRef() + "|Declare|"
								+ bLDDMapping.getDisportDeclaration().getPort().getName();
						// 卸港宣港
						componentNameList.add(DDpropertyName);
					}
				}
			}

		}

		return componentNameList;
	}

	public String getSeparatorByQuantityPeriod(String quantityPeriod) {
		switch (quantityPeriod) {
		case StringConstants.ALL_LOAD:
			return StringConstants.ALL_LOAD_SEPARATOR;

		case StringConstants.ALL_DISPORT_CIQ:
			return StringConstants.ALL_DISPORT_CIQ_SEPARATOR;

		case StringConstants.ALL_ACTUAL:
			return StringConstants.ALL_ACTUAL_SEPARATOR;

		case StringConstants.ALL_DISPORT_SGS:
			return StringConstants.ALL_DISPORT_SGS_SEPARATOR;
		}
		return "";
	}
	
	public List<ResourceComponent> findNonZeroByContractresourceAndStage(Contractresource contractresource, String stage){
	    return resourceComponentRepository.findByContractresourceAndStageOrderByPriceComponent_ComponentType_Id(contractresource, '%' + stage + '%');
	}
	
	
	public List<ResourceComponent> findPriceCountByContractresourceAndStage(Contractresource contractresource, String stage){
		List<PriceIndex> indexs = new Vector();
		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		PriceIndex priceDMTIndex = priceComponentService.findByComponentCode("DMT");
		PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
		indexs.add(priceIndex);
		indexs.add(priceDMTIndex);
		indexs.add(unitIndex);
	    return resourceComponentRepository.findPriceCountByContractresourceAndStage(contractresource, '%' + stage + '%',indexs);
	}
}
