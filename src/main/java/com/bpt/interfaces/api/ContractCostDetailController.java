package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ContractCostDetail;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractCostDetailModel;
import com.bpt.service.ContractCostDetailService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ItemService;

@RestController
@RequestMapping(value = "/api/contractCostDetail", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractCostDetailController {
	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractCostDetailService contractCostDetailService;
	@Autowired
	private ContractCostService contractCostService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractCostDetailModel(
			@RequestBody ContractCostDetailModel contractCostDetailModel) {
		// 省略对属性值的验证

		// 判断是否已经存在
		ContractCostDetail contractCostDetail = contractCostDetailService.findByDatabaseNameAndDatabaseId(
				contractCostDetailModel.getDatabaseName(), contractCostDetailModel.getDatabaseId());
		if (contractCostDetail == null) {
			contractCostDetail = new ContractCostDetail();
		}
		// 开始赋值
		buildContractCostDetail(contractCostDetail, contractCostDetailModel);

		// save操作
		contractCostDetail = contractCostDetailService.save(contractCostDetail);

		return new SaveResultMessage("1000", "Save ContractCostDetail successfully!", contractCostDetail.getId(),
				apiConfiguration.getCurrentDatabaseName());
	}

	public void sendContractCostDetail(ContractCostDetail contractCostDetail) {
		// 转换成请求对象
		ContractCostDetailModel contractCostDetailModel = buildContractCostDetailModel(contractCostDetail);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
		+ "/erp/api/contractCostDetail/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractCostDetailModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ContractCostDetail Send Exception");
		}

		// 调用成功
		contractCostDetail.setDatabaseName(saveResultMessage.getDatabaseName());
		contractCostDetail.setDatabaseId(saveResultMessage.getDatabaseId());
		contractCostDetailService.save(contractCostDetail);
	}

	private ContractCostDetailModel buildContractCostDetailModel(ContractCostDetail contractCostDetail) {
		ContractCostDetailModel contractCostDetailModel = new ContractCostDetailModel();

		contractCostDetailModel.setDatabaseId(contractCostDetail.getId());
		contractCostDetailModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		contractCostDetailModel.setCostId(contractCostDetail.getCost().getId());
		contractCostDetailModel.setComponentName(contractCostDetail.getComponentName());
		contractCostDetailModel.setComponentDetail(contractCostDetail.getComponentDetail());
		contractCostDetailModel.setCalculateFormula(contractCostDetail.getCalculateFormula());
		contractCostDetailModel.setCalculateUnitValue(contractCostDetail.getCalculateUnitValue());
		contractCostDetailModel.setCalculateTotalValue(contractCostDetail.getCalculateTotalValue());
		contractCostDetailModel.setUomTypeId(contractCostDetail.getUomType().getId());
		contractCostDetailModel.setPrecision(contractCostDetail.getPrecision());
		contractCostDetailModel.setPriceTypeId(contractCostDetail.getPriceType().getId());

		return contractCostDetailModel;
	}

	private void buildContractCostDetail(ContractCostDetail contractCostDetail,
			ContractCostDetailModel contractCostDetailModel) {
		
		contractCostDetail.setDatabaseId(contractCostDetailModel.getDatabaseId());
		contractCostDetail.setDatabaseName(contractCostDetailModel.getDatabaseName());
		contractCostDetail.setCost(contractCostService.findById(contractCostDetailModel.getCostId()));
		contractCostDetail.setComponentName(contractCostDetailModel.getComponentName());
		contractCostDetail.setComponentDetail(contractCostDetailModel.getComponentDetail());
		contractCostDetail.setCalculateFormula(contractCostDetailModel.getCalculateFormula());
		contractCostDetail.setCalculateUnitValue(contractCostDetailModel.getCalculateUnitValue());
		contractCostDetail.setCalculateTotalValue(contractCostDetailModel.getCalculateTotalValue());
		contractCostDetail.setUomType(itemService.findById(contractCostDetailModel.getUomTypeId()));
		contractCostDetail.setPrecision(contractCostDetailModel.getPrecision());
		contractCostDetail.setPriceType(itemService.findById(contractCostDetailModel.getPriceTypeId()));
	}
}
