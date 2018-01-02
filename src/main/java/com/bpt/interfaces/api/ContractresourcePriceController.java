package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractresourcePriceModel;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;

@RestController
@RequestMapping(value = "/api/contractresourcePrice", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractresourcePriceController {
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractresourcePriceModel(
			@RequestBody ContractresourcePriceModel contractresourcePriceModel) {
		try {
			// 省略对属性值的验证

			ContractResourcePrice contractResourcePrice = new ContractResourcePrice();
			// 判断是否已经存在
			ContractResourcePrice entity = contractresourcePriceService.findByDatabaseNameAndDatabaseId(
					contractresourcePriceModel.getDatabaseName(), contractresourcePriceModel.getDatabaseId());
			if (entity != null) {
				contractResourcePrice.setId(entity.getId());
			}
			// 开始赋值
			buildContractResourcePrice(contractResourcePrice, contractresourcePriceModel);

			// save操作
			contractResourcePrice = contractresourcePriceService.save(contractResourcePrice);

			return new SaveResultMessage("1000", "Receive ContractresourcePrice successfully!",
					contractResourcePrice.getId(), apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ContractresourcePrice unsuccessfully!");
		}
	}

	public void sendContractResourcePrice(ContractResourcePrice contractResourcePrice) {
		// 转换成请求对象
		ContractresourcePriceModel contractresourcePriceModel = buildContractresourcePriceModel(contractResourcePrice);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/contractresourcePrice/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractresourcePriceModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ContractresourcePrice Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		contractResourcePrice = contractresourcePriceService.findById(contractResourcePrice.getId());
		contractResourcePrice.setDatabaseName(saveResultMessage.getDatabaseName());
		contractResourcePrice.setDatabaseId(saveResultMessage.getDatabaseId());
		contractresourcePriceService.save(contractResourcePrice);
	}

	private ContractresourcePriceModel buildContractresourcePriceModel(ContractResourcePrice contractResourcePrice) {
		ContractresourcePriceModel contractresourcePriceModel = new ContractresourcePriceModel();

		contractresourcePriceModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		contractresourcePriceModel.setDatabaseId(contractResourcePrice.getId());
		if (contractResourcePrice.getContractResource() != null)
			contractresourcePriceModel.setContractResourceId(contractResourcePrice.getContractResource().getId());
		contractresourcePriceModel.setComponentDetail(contractResourcePrice.getComponentDetail());
		contractresourcePriceModel.setComponentName(contractResourcePrice.getComponentName());
		if (contractResourcePrice.getPriceType() != null)
			contractresourcePriceModel.setPriceTypeId(contractResourcePrice.getPriceType().getId());
		if (contractResourcePrice.getUomType() != null)
			contractresourcePriceModel.setUomTypeId(contractResourcePrice.getUomType().getId());
		contractresourcePriceModel.setPrecision(contractResourcePrice.getPrecision());
		contractresourcePriceModel.setIsFloorPrice(contractResourcePrice.getIsFloorPrice());

		return contractresourcePriceModel;
	}

	private void buildContractResourcePrice(ContractResourcePrice contractResourcePrice,
			ContractresourcePriceModel contractresourcePriceModel) {
		contractResourcePrice.setDatabaseId(contractresourcePriceModel.getDatabaseId());
		contractResourcePrice.setDatabaseName(contractresourcePriceModel.getDatabaseName());
		if (contractresourcePriceModel.getContractResourceId() != null)
			contractResourcePrice.setContractResource(contractresourceService.findByDatabaseNameAndDatabaseId(
					contractresourcePriceModel.getDatabaseName(), contractresourcePriceModel.getContractResourceId()));
		contractResourcePrice.setComponentDetail(contractresourcePriceModel.getComponentDetail());
		contractResourcePrice.setComponentName(contractresourcePriceModel.getComponentName());
		if (contractresourcePriceModel.getPriceTypeId() != null)
			contractResourcePrice.setPriceType(itemService.findById(contractresourcePriceModel.getPriceTypeId()));
		if (contractresourcePriceModel.getUomTypeId() != null)
			contractResourcePrice.setUomType(itemService.findById(contractresourcePriceModel.getUomTypeId()));
		contractResourcePrice.setPrecision(contractresourcePriceModel.getPrecision());
		contractResourcePrice.setIsFloorPrice(contractresourcePriceModel.getIsFloorPrice());
	}
}
