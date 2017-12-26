package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.BLResourceMapping;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.BLResourceMappingModel;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractresourceService;

@RestController
@RequestMapping(value = "/api/bLResourceMapping", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class BLResourceMappingController {

	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private BillLadingService billLadingService;
	@Autowired
	private ContractresourceService contractresourceService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveBLResourceMappingModel(@RequestBody BLResourceMappingModel bLResourceMappingModel) {
		try {
			// 省略对属性值的验证

			BLResourceMapping bLResourceMapping = new BLResourceMapping();
			// 判断是否已经存在
			BLResourceMapping entity = bLResourceMappingService.findByDatabaseNameAndDatabaseId(
					bLResourceMappingModel.getDatabaseName(), bLResourceMappingModel.getDatabaseId());
			if (entity != null) {
				bLResourceMapping.setId(entity.getId());
			}
			// 开始赋值
			buildBLResourceMapping(bLResourceMapping, bLResourceMappingModel);

			// save操作
			bLResourceMapping = bLResourceMappingService.save(bLResourceMapping);

			return new SaveResultMessage("1000", "Receive BLResourceMapping successfully!", bLResourceMapping.getId(),
					apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive BLResourceMapping unsuccessfully!");
		}
	}

	public void sendBLResourceMapping(BLResourceMapping bLResourceMapping) {
		// 转换成请求对象
		BLResourceMappingModel bLResourceMappingModel = buildBLResourceMappingModel(bLResourceMapping);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/bLResourceMapping/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, bLResourceMappingModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: BLResourceMapping Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		bLResourceMapping = bLResourceMappingService.findById(bLResourceMapping.getId());
		bLResourceMapping.setDatabaseName(saveResultMessage.getDatabaseName());
		bLResourceMapping.setDatabaseId(saveResultMessage.getDatabaseId());
		bLResourceMappingService.save(bLResourceMapping);
	}

	private BLResourceMappingModel buildBLResourceMappingModel(BLResourceMapping bLResourceMapping) {
		BLResourceMappingModel bLResourceMappingModel = new BLResourceMappingModel();

		bLResourceMappingModel.setDatabaseId(bLResourceMapping.getId());
		bLResourceMappingModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		if (bLResourceMapping.getContractResource() != null)
			bLResourceMappingModel.setContractResourceId(bLResourceMapping.getContractResource().getId());
		if (bLResourceMapping.getBl() != null)
			bLResourceMappingModel.setBlId(bLResourceMapping.getBl().getId());

		return bLResourceMappingModel;
	}

	private void buildBLResourceMapping(BLResourceMapping bLResourceMapping,
			BLResourceMappingModel bLResourceMappingModel) {
		bLResourceMapping.setDatabaseId(bLResourceMappingModel.getDatabaseId());
		bLResourceMapping.setDatabaseName(bLResourceMappingModel.getDatabaseName());
		if (bLResourceMappingModel.getBlId() != null)
			bLResourceMapping.setBl(billLadingService.findByDatabaseNameAndDatabaseId(
					bLResourceMappingModel.getDatabaseName(), bLResourceMappingModel.getBlId()));
		if (bLResourceMappingModel.getContractResourceId() != null)
			bLResourceMapping.setContractResource(contractresourceService.findByDatabaseNameAndDatabaseId(
					bLResourceMappingModel.getDatabaseName(), bLResourceMappingModel.getContractResourceId()));

	}
}
