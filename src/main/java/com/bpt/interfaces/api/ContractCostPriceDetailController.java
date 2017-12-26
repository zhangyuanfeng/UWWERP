package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractCostPriceDetailModel;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.PriceIndexService;

@RestController
@RequestMapping(value = "/api/contractCostPriceDetail", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractCostPriceDetailController {
	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ContractCostPriceDetailService contractCostPriceDetailService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private PriceIndexService priceIndexService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractCostPriceDetailModel(
			@RequestBody ContractCostPriceDetailModel contractCostPriceDetailModel) {
		try {
			// 省略对属性值的验证

			ContractCostPriceDetail contractCostPriceDetail = new ContractCostPriceDetail();
			// 判断是否已经存在
			ContractCostPriceDetail entity = contractCostPriceDetailService.findByDatabaseNameAndDatabaseId(
					contractCostPriceDetailModel.getDatabaseName(), contractCostPriceDetailModel.getDatabaseId());
			if (entity != null) {
				contractCostPriceDetail.setId(entity.getId());
			}
			// 开始赋值
			buildContractresource(contractCostPriceDetail, contractCostPriceDetailModel);

			// save操作
			contractCostPriceDetail = contractCostPriceDetailService.save(contractCostPriceDetail);

			return new SaveResultMessage("1000", "Receive ContractCostPriceDetail successfully!",
					contractCostPriceDetail.getId(), apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ContractCostPriceDetail unsuccessfully!");
		}
	}

	public void sendContractCostPriceDetail(ContractCostPriceDetail contractCostPriceDetail) {
		// 转换成请求对象
		ContractCostPriceDetailModel contractCostPriceDetailModel = buildContractCostPriceDetailModel(
				contractCostPriceDetail);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/contractCostPriceDetail/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractCostPriceDetailModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ContractCostPriceDetail Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		contractCostPriceDetail = contractCostPriceDetailService.findById(contractCostPriceDetail.getId());
		contractCostPriceDetail.setDatabaseName(saveResultMessage.getDatabaseName());
		contractCostPriceDetail.setDatabaseId(saveResultMessage.getDatabaseId());
		contractCostPriceDetailService.save(contractCostPriceDetail);
	}

	private ContractCostPriceDetailModel buildContractCostPriceDetailModel(
			ContractCostPriceDetail contractCostPriceDetail) {

		ContractCostPriceDetailModel contractCostPriceDetailModel = new ContractCostPriceDetailModel();
		contractCostPriceDetailModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		contractCostPriceDetailModel.setDatabaseId(contractCostPriceDetail.getId());
		if (contractCostPriceDetail.getResourcePrice() != null)
			contractCostPriceDetailModel.setResourcePriceId(contractCostPriceDetail.getResourcePrice().getId());
		if (contractCostPriceDetail.getPriceIndex() != null)
			contractCostPriceDetailModel.setPriceIndexId(contractCostPriceDetail.getPriceIndex().getId());
		contractCostPriceDetailModel.setPriceIndexCalValue(contractCostPriceDetail.getPriceIndexCalValue());
		contractCostPriceDetailModel.setPriceIndexValue(contractCostPriceDetail.getPriceIndexValue());
		return contractCostPriceDetailModel;
	}

	private void buildContractresource(ContractCostPriceDetail contractCostPriceDetail,
			ContractCostPriceDetailModel contractCostPriceDetailModel) {

		contractCostPriceDetail.setDatabaseId(contractCostPriceDetailModel.getDatabaseId());
		contractCostPriceDetail.setDatabaseName(contractCostPriceDetailModel.getDatabaseName());
		if (contractCostPriceDetailModel.getResourcePriceId() != null)
			contractCostPriceDetail.setResourcePrice(contractresourcePriceService.findByDatabaseNameAndDatabaseId(
					contractCostPriceDetailModel.getDatabaseName(), contractCostPriceDetailModel.getResourcePriceId()));
		if (contractCostPriceDetailModel.getPriceIndexId() != null)
			contractCostPriceDetail
					.setPriceIndex(priceIndexService.findById(contractCostPriceDetailModel.getPriceIndexId()));
		contractCostPriceDetail.setPriceIndexCalValue(contractCostPriceDetailModel.getPriceIndexCalValue());
		contractCostPriceDetail.setPriceIndexValue(contractCostPriceDetailModel.getPriceIndexValue());

	}
}
