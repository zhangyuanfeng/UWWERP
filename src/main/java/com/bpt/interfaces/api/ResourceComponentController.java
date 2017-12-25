package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ResourceComponent;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ResourceComponentModel;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;

@RestController
@RequestMapping(value = "/api/resourceComponent", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")

public class ResourceComponentController {

	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private BillLadingService billLadingService;
	@Autowired
	private PriceIndexService priceIndexService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveResourceComponentModel(@RequestBody ResourceComponentModel resourceComponentModel) {
		try {
			// 省略对属性值的验证

			// 判断是否已经存在
			ResourceComponent resourceComponent = resourceComponentService.findByDatabaseNameAndDatabaseId(
					resourceComponentModel.getDatabaseName(), resourceComponentModel.getDatabaseId());
			if (resourceComponent == null) {
				resourceComponent = new ResourceComponent();
			}
			// 开始赋值
			buildResourceComponent(resourceComponent, resourceComponentModel);

			// save操作
			resourceComponent = resourceComponentService.save(resourceComponent);

			return new SaveResultMessage("1000", "Receive ResourceComponent successfully!", resourceComponent.getId(),
					apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ResourceComponent unsuccessfully!");
		}
	}

	public void sendResourceComponent(ResourceComponent resourceComponent) {
		// 转换成请求对象
		ResourceComponentModel resourceComponentModel = buildResourceComponentModel(resourceComponent);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/resourceComponent/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, resourceComponentModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ResourceComponent Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		resourceComponent = resourceComponentService.findById(resourceComponent.getId());
		resourceComponent.setDatabaseName(saveResultMessage.getDatabaseName());
		resourceComponent.setDatabaseId(saveResultMessage.getDatabaseId());
		resourceComponentService.save(resourceComponent);
	}

	private ResourceComponentModel buildResourceComponentModel(ResourceComponent resourceComponent) {
		ResourceComponentModel resourceComponentModel = new ResourceComponentModel();

		resourceComponentModel.setDatabaseId(resourceComponent.getId());
		resourceComponentModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		resourceComponentModel.setMaxValue(resourceComponent.getMaxValue());
		resourceComponentModel.setComponentValueStage(resourceComponent.getComponentValueStage());
		resourceComponentModel.setMinValue(resourceComponent.getMinValue());
		resourceComponentModel.setValue(resourceComponent.getValue());
		if (resourceComponent.getPriceComponent() != null)
			resourceComponentModel.setPriceComponentId(resourceComponent.getPriceComponent().getId());
		if (resourceComponent.getContractresource() != null)
			resourceComponentModel.setContractresourceId(resourceComponent.getContractresource().getId());
		if (resourceComponent.getEvent() != null)
			resourceComponentModel.setEventId(resourceComponent.getEvent().getId());
		if (resourceComponent.getBl() != null)
			resourceComponentModel.setBlId(resourceComponent.getBl().getId());
		if (resourceComponent.getDisportDeclaration() != null)
			resourceComponentModel.setDisportDeclarationId(resourceComponent.getDisportDeclaration().getId());

		return resourceComponentModel;
	}

	private void buildResourceComponent(ResourceComponent resourceComponent,
			ResourceComponentModel resourceComponentModel) {

		resourceComponent.setDatabaseId(resourceComponentModel.getDatabaseId());
		resourceComponent.setDatabaseName(resourceComponentModel.getDatabaseName());
		resourceComponent.setMaxValue(resourceComponentModel.getMaxValue());
		resourceComponent.setComponentValueStage(resourceComponentModel.getComponentValueStage());
		resourceComponent.setMinValue(resourceComponentModel.getMinValue());
		resourceComponent.setValue(resourceComponentModel.getValue());
		if (resourceComponentModel.getPriceComponentId() != null)
			resourceComponent
					.setPriceComponent(priceIndexService.findById(resourceComponentModel.getPriceComponentId()));
		if (resourceComponentModel.getContractresourceId() != null)
			resourceComponent.setContractresource(contractresourceService.findByDatabaseNameAndDatabaseId(
					resourceComponentModel.getDatabaseName(), resourceComponentModel.getContractresourceId()));
		if (resourceComponentModel.getEventId() != null)
			resourceComponent.setEvent(contractShipmentEventService.findByDatabaseNameAndDatabaseId(
					resourceComponentModel.getDatabaseName(), resourceComponentModel.getEventId()));
		if (resourceComponentModel.getBlId() != null)
			resourceComponent.setBl(billLadingService.findByDatabaseNameAndDatabaseId(
					resourceComponentModel.getDatabaseName(), resourceComponentModel.getBlId()));
		// if (resourceComponentModel.getDisportDeclarationId() != null)
		// resourceComponent.setDisportDeclaration(
		// disportDeclarationService.findById(resourceComponentModel.getDisportDeclarationId()));

	}
}
