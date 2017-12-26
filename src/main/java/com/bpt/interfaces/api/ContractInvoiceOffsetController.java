package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractInvoiceOffsetModel;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;

@RestController
@RequestMapping(value = "/api/contractInvoiceOffset", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractInvoiceOffsetController {
	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractInvoiceOffsetModel(
			@RequestBody ContractInvoiceOffsetModel contractInvoiceOffsetModel) {
		try {
			// 省略对属性值的验证

			ContractInvoiceOffset contractInvoiceOffset = new ContractInvoiceOffset();
			// 判断是否已经存在
			ContractInvoiceOffset entity = contractInvoiceOffsetService.findByDatabaseNameAndDatabaseId(
					contractInvoiceOffsetModel.getDatabaseName(), contractInvoiceOffsetModel.getDatabaseId());
			if (entity != null) {
				contractInvoiceOffset.setId(entity.getId());
			}
			// 开始赋值
			buildContractInvoiceOffset(contractInvoiceOffset, contractInvoiceOffsetModel);

			// save操作
			contractInvoiceOffset = contractInvoiceOffsetService.save(contractInvoiceOffset);

			return new SaveResultMessage("1000", "Receive ContractInvoiceOffset successfully!",
					contractInvoiceOffset.getId(), apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ContractInvoiceOffset unsuccessfully!");
		}
	}

	public void sendContractInvoiceOffset(ContractInvoiceOffset contractInvoiceOffset) {
		// 转换成请求对象
		ContractInvoiceOffsetModel contractInvoiceOffsetModel = buildContractInvoiceOffsetModel(contractInvoiceOffset);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/contractInvoiceOffset/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractInvoiceOffsetModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ContractInvoiceOffset Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		contractInvoiceOffset = contractInvoiceOffsetService.findById(contractInvoiceOffset.getId());
		contractInvoiceOffset.setDatabaseName(saveResultMessage.getDatabaseName());
		contractInvoiceOffset.setDatabaseId(saveResultMessage.getDatabaseId());
		contractInvoiceOffsetService.save(contractInvoiceOffset);
	}

	private ContractInvoiceOffsetModel buildContractInvoiceOffsetModel(ContractInvoiceOffset contractInvoiceOffset) {
		ContractInvoiceOffsetModel contractInvoiceOffsetModel = new ContractInvoiceOffsetModel();

		contractInvoiceOffsetModel.setDatabaseId(contractInvoiceOffset.getId());
		contractInvoiceOffsetModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		if (contractInvoiceOffset.getContractInvoice() != null)
			contractInvoiceOffsetModel.setContractInvoiceId(contractInvoiceOffset.getContractInvoice().getId());
		if (contractInvoiceOffset.getLinkContractInvoice() != null)
			contractInvoiceOffsetModel.setLinkContractInvoiceId(contractInvoiceOffset.getLinkContractInvoice().getId());
		contractInvoiceOffsetModel.setAmount(contractInvoiceOffset.getAmount());
		;

		return contractInvoiceOffsetModel;
	}

	private void buildContractInvoiceOffset(ContractInvoiceOffset contractInvoiceOffset,
			ContractInvoiceOffsetModel contractInvoiceOffsetModel) {
		contractInvoiceOffset.setDatabaseId(contractInvoiceOffsetModel.getDatabaseId());
		contractInvoiceOffset.setDatabaseName(contractInvoiceOffsetModel.getDatabaseName());
		if (contractInvoiceOffsetModel.getContractInvoiceId() != null)
			contractInvoiceOffset.setContractInvoice(contractInvoiceService.findByDatabaseNameAndDatabaseId(
					contractInvoiceOffsetModel.getDatabaseName(), contractInvoiceOffsetModel.getContractInvoiceId()));
		if (contractInvoiceOffsetModel.getLinkContractInvoiceId() != null)
			contractInvoiceOffset.setLinkContractInvoice(
					contractInvoiceService.findByDatabaseNameAndDatabaseId(contractInvoiceOffsetModel.getDatabaseName(),
							contractInvoiceOffsetModel.getLinkContractInvoiceId()));
		contractInvoiceOffset.setAmount(contractInvoiceOffsetModel.getAmount());

	}

}
