package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ResourcePriceQpModel;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourcePriceQPService;

@RestController
@RequestMapping(value = "/api/resourcePriceQp", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ResourcePriceQpController {

	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private PriceIndexService priceIndexService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveResourcePriceQpModel(@RequestBody ResourcePriceQpModel resourcePriceQpModel) {
		// 省略对属性值的验证

		// 判断是否已经存在
		ResourcePriceQp resourcePriceQp = resourcePriceQPService.findByDatabaseNameAndDatabaseId(
				resourcePriceQpModel.getDatabaseName(), resourcePriceQpModel.getDatabaseId());
		if (resourcePriceQp == null) {
			resourcePriceQp = new ResourcePriceQp();
		}
		// 开始赋值
		buildResourcePriceQp(resourcePriceQp, resourcePriceQpModel);

		// save操作
		resourcePriceQp = resourcePriceQPService.save(resourcePriceQp);

		return new SaveResultMessage("1000", "Save ResourcePriceQp successfully!", resourcePriceQp.getId(),
				apiConfiguration.getCurrentDatabaseName());
	}

	public void sendResourcePriceQp(ResourcePriceQp resourcePriceQp) {
		// 转换成请求对象
		ResourcePriceQpModel resourcePriceQpModel = buildResourcePriceQpModel(resourcePriceQp);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/resourcePriceQp/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, resourcePriceQpModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ResourcePriceQp Send Exception");
		}

		// 调用成功
		resourcePriceQp.setDatabaseName(saveResultMessage.getDatabaseName());
		resourcePriceQp.setDatabaseId(saveResultMessage.getDatabaseId());
		resourcePriceQPService.save(resourcePriceQp);
	}

	private ResourcePriceQpModel buildResourcePriceQpModel(ResourcePriceQp resourcePriceQp) {
		ResourcePriceQpModel resourcePriceQpModel = new ResourcePriceQpModel();

		resourcePriceQpModel.setDatabaseId(resourcePriceQp.getDatabaseId());
		resourcePriceQpModel.setDatabaseName(resourcePriceQp.getDatabaseName());
		resourcePriceQpModel.setPrecisionValue(resourcePriceQp.getPrecisionValue());
		resourcePriceQpModel.setDayAfter(resourcePriceQp.getDayAfter());
		resourcePriceQpModel.setDayBefore(resourcePriceQp.getDayBefore());
		resourcePriceQpModel.setStartDay(resourcePriceQp.getStartDay());
		resourcePriceQpModel.setEndDay(resourcePriceQp.getEndDay());
		resourcePriceQpModel.setPeriodTypeId(resourcePriceQp.getPeriodTypeId().getId());
		resourcePriceQpModel.setPriceIndexNameId(resourcePriceQp.getPriceIndexNameId().getId());
		resourcePriceQpModel.setPriceIndexName(resourcePriceQp.getPriceIndexName());
		resourcePriceQpModel.setReferenceEventId(resourcePriceQp.getReferenceEventId().getId());
		resourcePriceQpModel.setContractResourcePriceId(resourcePriceQp.getContractResourcePrice().getId());

		return resourcePriceQpModel;
	}

	private void buildResourcePriceQp(ResourcePriceQp resourcePriceQp, ResourcePriceQpModel resourcePriceQpModel) {
		resourcePriceQp.setDatabaseId(resourcePriceQpModel.getDatabaseId());
		resourcePriceQp.setDatabaseName(resourcePriceQpModel.getDatabaseName());
		resourcePriceQp.setPrecisionValue(resourcePriceQpModel.getPrecisionValue());
		resourcePriceQp.setDayAfter(resourcePriceQpModel.getDayAfter());
		resourcePriceQp.setDayBefore(resourcePriceQpModel.getDayBefore());
		resourcePriceQp.setStartDay(resourcePriceQpModel.getStartDay());
		resourcePriceQp.setEndDay(resourcePriceQpModel.getEndDay());
		resourcePriceQp.setPeriodTypeId(itemService.findById(resourcePriceQpModel.getPeriodTypeId()));
		resourcePriceQp.setPriceIndexNameId(priceIndexService.findById(resourcePriceQpModel.getPriceIndexNameId()));
		resourcePriceQp.setPriceIndexName(resourcePriceQpModel.getPriceIndexName());
		resourcePriceQp.setReferenceEventId(itemService.findById(resourcePriceQpModel.getReferenceEventId()));
		resourcePriceQp.setContractResourcePrice(
				contractresourcePriceService.findById(resourcePriceQpModel.getContractResourcePriceId()));
	}

}
