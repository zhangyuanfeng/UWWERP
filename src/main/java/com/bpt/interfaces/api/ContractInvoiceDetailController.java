package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractInvoiceDetailModel;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ItemService;

@RestController
@RequestMapping(value = "/api/contractInvoiceDetail", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")

public class ContractInvoiceDetailController {
	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractCostService contractCostService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractInvoiceDetailModel(
			@RequestBody ContractInvoiceDetailModel contractInvoiceDetailModel) {
		try {
			// 省略对属性值的验证

			ContractInvoiceDetail contractInvoiceDetail = new ContractInvoiceDetail();
			// 判断是否已经存在
			ContractInvoiceDetail entity = contractInvoiceDetailService.findByDatabaseNameAndDatabaseId(
					contractInvoiceDetailModel.getDatabaseName(), contractInvoiceDetailModel.getDatabaseId());
			if (entity != null) {
				contractInvoiceDetail.setId(entity.getId());
			}
			// 开始赋值
			buildContractInvoiceDetail(contractInvoiceDetail, contractInvoiceDetailModel);

			// save操作
			contractInvoiceDetail = contractInvoiceDetailService.save(contractInvoiceDetail);

			return new SaveResultMessage("1000", "Receive ContractInvoiceDetail successfully!",
					contractInvoiceDetail.getId(), apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ContractInvoiceDetail unsuccessfully!");
		}
	}

	public void sendContractInvoiceDetail(ContractInvoiceDetail contractInvoiceDetail) {
		// 转换成请求对象
		ContractInvoiceDetailModel contractInvoiceDetailModel = buildContractInvoiceDetailModel(contractInvoiceDetail);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/contractInvoiceDetail/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractInvoiceDetailModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ContractInvoiceDetail Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		contractInvoiceDetail = contractInvoiceDetailService.findById(contractInvoiceDetail.getId());
		contractInvoiceDetail.setDatabaseName(saveResultMessage.getDatabaseName());
		contractInvoiceDetail.setDatabaseId(saveResultMessage.getDatabaseId());
		contractInvoiceDetailService.save(contractInvoiceDetail);
	}

	private ContractInvoiceDetailModel buildContractInvoiceDetailModel(ContractInvoiceDetail contractInvoiceDetail) {
		ContractInvoiceDetailModel contractInvoiceDetailModel = new ContractInvoiceDetailModel();

		contractInvoiceDetailModel.setDatabaseId(contractInvoiceDetail.getId());
		contractInvoiceDetailModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		if (contractInvoiceDetail.getContractInvoice() != null)
			contractInvoiceDetailModel.setContractInvoiceId(contractInvoiceDetail.getContractInvoice().getId());
		if (contractInvoiceDetail.getContractCost() != null)
			contractInvoiceDetailModel.setContractCostId(contractInvoiceDetail.getContractCost().getId());
		contractInvoiceDetailModel.setAmount(contractInvoiceDetail.getAmount());
		if (contractInvoiceDetail.getCurrency() != null)
			contractInvoiceDetailModel.setCurrencyId(contractInvoiceDetail.getCurrency().getId());
		contractInvoiceDetailModel.setPercentage(contractInvoiceDetail.getPercentage());

		return contractInvoiceDetailModel;
	}

	private void buildContractInvoiceDetail(ContractInvoiceDetail contractInvoiceDetail,
			ContractInvoiceDetailModel contractInvoiceDetailModel) {
		contractInvoiceDetail.setDatabaseId(contractInvoiceDetailModel.getDatabaseId());
		contractInvoiceDetail.setDatabaseName(contractInvoiceDetailModel.getDatabaseName());
		if (contractInvoiceDetailModel.getContractInvoiceId() != null)
			contractInvoiceDetail.setContractInvoice(contractInvoiceService.findByDatabaseNameAndDatabaseId(
					contractInvoiceDetailModel.getDatabaseName(), contractInvoiceDetailModel.getContractInvoiceId()));
		if (contractInvoiceDetailModel.getContractCostId() != null)
			contractInvoiceDetail.setContractCost(contractCostService.findByDatabaseNameAndDatabaseId(
					contractInvoiceDetailModel.getDatabaseName(), contractInvoiceDetailModel.getContractCostId()));
		contractInvoiceDetail.setAmount(contractInvoiceDetailModel.getAmount());
		if (contractInvoiceDetailModel.getCurrencyId() != null)
			contractInvoiceDetail.setCurrency(itemService.findById(contractInvoiceDetailModel.getCurrencyId()));
		contractInvoiceDetail.setPercentage(contractInvoiceDetailModel.getPercentage());

	}
}
