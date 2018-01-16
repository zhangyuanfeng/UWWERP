package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ResourceComponentPenaltyModel;
import com.bpt.service.ItemService;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.service.ResourceComponentService;

@RestController
@RequestMapping(value = "/api/resourceComponentPenalty", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ResourceComponentPenaltyController {

	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ResourceComponentPenaltyService resourceComponentPenaltyService;
	@Autowired
	private ResourceComponentService resourceComponentService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveResourceComponentPenaltyModel(
			@RequestBody ResourceComponentPenaltyModel resourceComponentPenaltyModel) {
		try {
			// 省略对属性值的验证

			ResourceComponentPenalty resourceComponentPenalty = new ResourceComponentPenalty();
			// 判断是否已经存在
			ResourceComponentPenalty entity = resourceComponentPenaltyService.findByDatabaseNameAndDatabaseId(
					resourceComponentPenaltyModel.getDatabaseName(), resourceComponentPenaltyModel.getDatabaseId());
			if (entity != null) {
				resourceComponentPenalty.setId(entity.getId());
			}
			// 开始赋值
			buildResourceComponentPenalty(resourceComponentPenalty, resourceComponentPenaltyModel);

			// save操作
			resourceComponentPenalty = resourceComponentPenaltyService.save(resourceComponentPenalty);

			return new SaveResultMessage("1000", "Receive ResourceComponentPenalty successfully!",
					resourceComponentPenalty.getId(), apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ResourceComponentPenalty unsuccessfully!");
		}
	}

	public void sendResourceComponentPenalty(ResourceComponentPenalty resourceComponentPenalty) {
		// 转换成请求对象
		ResourceComponentPenaltyModel resourceComponentPenaltyModel = buildResourceComponentPenaltyModel(
				resourceComponentPenalty);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/resourceComponentPenalty/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, resourceComponentPenaltyModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ResourceComponentPenalty Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		resourceComponentPenalty = resourceComponentPenaltyService.findById(resourceComponentPenalty.getId());
		resourceComponentPenalty.setDatabaseName(saveResultMessage.getDatabaseName());
		resourceComponentPenalty.setDatabaseId(saveResultMessage.getDatabaseId());
		resourceComponentPenaltyService.save(resourceComponentPenalty);
	}

	private ResourceComponentPenaltyModel buildResourceComponentPenaltyModel(
			ResourceComponentPenalty resourceComponentPenalty) {
		ResourceComponentPenaltyModel resourceComponentPenaltyModel = new ResourceComponentPenaltyModel();

		resourceComponentPenaltyModel.setDatabaseId(resourceComponentPenalty.getId());
		resourceComponentPenaltyModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		if (resourceComponentPenalty.getResourceComponent() != null)
			resourceComponentPenaltyModel
					.setResourceComponentId(resourceComponentPenalty.getResourceComponent().getId());
		resourceComponentPenaltyModel.setGreaterThan(resourceComponentPenalty.getGreaterThan());
		resourceComponentPenaltyModel.setLessThan(resourceComponentPenalty.getLessThan());
		resourceComponentPenaltyModel.setDetail(resourceComponentPenalty.getDetail());
		resourceComponentPenaltyModel.setAdjustUnit(resourceComponentPenalty.getAdjustUnit());
		resourceComponentPenaltyModel.setAdjustFactorPrice(resourceComponentPenalty.getAdjustFactorPrice());
		if (resourceComponentPenalty.getAdjustFactorUnit() != null)
			resourceComponentPenaltyModel.setAdjustFactorUnitId(resourceComponentPenalty.getAdjustFactorUnit().getId());
		resourceComponentPenaltyModel.setGreaterInclude(resourceComponentPenalty.getGreaterInclude());
		resourceComponentPenaltyModel.setLessInclude(resourceComponentPenalty.getLessInclude());

		return resourceComponentPenaltyModel;
	}

	private void buildResourceComponentPenalty(ResourceComponentPenalty resourceComponentPenalty,
			ResourceComponentPenaltyModel resourceComponentPenaltyModel) {
		resourceComponentPenalty.setDatabaseId(resourceComponentPenaltyModel.getDatabaseId());
		resourceComponentPenalty.setDatabaseName(resourceComponentPenaltyModel.getDatabaseName());
		if (resourceComponentPenaltyModel.getResourceComponentId() != null)
			resourceComponentPenalty.setResourceComponent(resourceComponentService.findByDatabaseNameAndDatabaseId(
					resourceComponentPenaltyModel.getDatabaseName(),
					resourceComponentPenaltyModel.getResourceComponentId()));
		resourceComponentPenalty.setGreaterThan(resourceComponentPenaltyModel.getGreaterThan());
		resourceComponentPenalty.setLessThan(resourceComponentPenaltyModel.getLessThan());
		resourceComponentPenalty.setDetail(resourceComponentPenaltyModel.getDetail());
		resourceComponentPenalty.setAdjustUnit(resourceComponentPenaltyModel.getAdjustUnit());
		resourceComponentPenalty.setAdjustFactorPrice(resourceComponentPenaltyModel.getAdjustFactorPrice());
		if (resourceComponentPenaltyModel.getAdjustFactorUnitId() != null)
			resourceComponentPenalty
					.setAdjustFactorUnit(itemService.findById(resourceComponentPenaltyModel.getAdjustFactorUnitId()));
		resourceComponentPenalty.setGreaterInclude(resourceComponentPenaltyModel.getGreaterInclude());
		resourceComponentPenalty.setLessInclude(resourceComponentPenaltyModel.getLessInclude());

	}
}
