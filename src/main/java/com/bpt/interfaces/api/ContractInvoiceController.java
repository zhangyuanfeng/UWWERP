package com.bpt.interfaces.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Contractresource;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractInvoiceModel;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/contractInvoice", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractInvoiceController {

	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private UserService userService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractresourceService contractresourceService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractInvoiceModel(@RequestBody ContractInvoiceModel contractInvoiceModel) {
		try {
			// 省略对属性值的验证

			ContractInvoice contractInvoice = new ContractInvoice();
			// 判断是否已经存在
			ContractInvoice entity = contractInvoiceService.findByDatabaseNameAndDatabaseId(
					contractInvoiceModel.getDatabaseName(), contractInvoiceModel.getDatabaseId());
			if (entity != null) {
				contractInvoice.setId(entity.getId());
				contractInvoice.setInvoiceRef(entity.getInvoiceRef());
			}
			// 开始赋值
			buildContractInvoice(contractInvoice, contractInvoiceModel);

			// save操作
			contractInvoice = contractInvoiceService.save(contractInvoice);

			return new SaveResultMessage("1000", "Receive ContractInvoice successfully!", contractInvoice.getId(),
					apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ContractInvoice unsuccessfully!");
		}
	}

	public void sendContractInvoice(ContractInvoice contractInvoice) {
		// 转换成请求对象
		ContractInvoiceModel contractInvoiceModel = buildContractInvoiceModel(contractInvoice);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/contractInvoice/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractInvoiceModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ContractInvoice Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		contractInvoice = contractInvoiceService.findById(contractInvoice.getId());
		contractInvoice.setDatabaseName(saveResultMessage.getDatabaseName());
		contractInvoice.setDatabaseId(saveResultMessage.getDatabaseId());
		contractInvoiceService.save(contractInvoice);
	}

	private ContractInvoiceModel buildContractInvoiceModel(ContractInvoice contractInvoice) {
		ContractInvoiceModel contractInvoiceModel = new ContractInvoiceModel();
		contractInvoiceModel.setDatabaseId(contractInvoice.getId());
		contractInvoiceModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		contractInvoiceModel.setAmount(contractInvoice.getAmount());

		if (contractInvoice.getCounterpartyId() != null)
			contractInvoiceModel.setCounterpartyId(contractInvoice.getCounterpartyId().getId());
		contractInvoiceModel.setCreateDate(contractInvoice.getCreateDate());
		contractInvoiceModel.setDetail(contractInvoice.getDetail());
		if (contractInvoice.getInvoiceStatusId() != null)
			contractInvoiceModel.setInvoiceStatusId(contractInvoice.getInvoiceStatusId().getId());
		if (contractInvoice.getCurrency() != null)
			contractInvoiceModel.setCurrencyId(contractInvoice.getCurrency().getId());
		if (contractInvoice.getInvoiceType() != null)
			contractInvoiceModel.setInvoiceTypeId(contractInvoice.getInvoiceType().getId());
		if (contractInvoice.getCreateBy() != null)
			contractInvoiceModel.setCreateById(contractInvoice.getCreateBy().getId());
		contractInvoiceModel.setCreateTime(contractInvoice.getCreateTime());
		if (contractInvoice.getUpdateBy() != null)
			contractInvoiceModel.setUpdateById(contractInvoice.getUpdateBy().getId());
		if (contractInvoice.getLc() != null)
			contractInvoiceModel.setLcId(contractInvoice.getLc().getId());
		contractInvoiceModel.setUpdateTime(contractInvoice.getUpdateTime());
		contractInvoiceModel.setCounterpartyRef(contractInvoice.getCounterpartyRef());
		if (contractInvoice.getPaymentRole() != null)
			contractInvoiceModel.setPaymentRoleId(contractInvoice.getPaymentRole().getId());
		contractInvoiceModel.setNoNeedFd(contractInvoice.getNoNeedFd());
		contractInvoiceModel.setPercentage(contractInvoice.getPercentage());
		contractInvoiceModel.setSupplierInvoiceNumber(contractInvoice.getSupplierInvoiceNumber());
		if (contractInvoice.getPaymentMode() != null)
			contractInvoiceModel.setPaymentModeId(contractInvoice.getPaymentMode().getId());

		// ContractId、 ResourceId
		List<ContractInvoiceDetail> contractInvoiceDetails = contractInvoiceDetailService
				.findByContractInvoice(contractInvoice);
		for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
			ContractCost contractCost = contractInvoiceDetail.getContractCost();
			if (contractCost.getContractresource() != null) {
				contractInvoiceModel.setContractId(contractCost.getContractresource().getContract().getId());
				contractInvoiceModel.setResourceId(contractCost.getContractresource().getId());
				break;
			}
		}

		return contractInvoiceModel;
	}

	private void buildContractInvoice(ContractInvoice contractInvoice, ContractInvoiceModel contractInvoiceModel) {
		contractInvoice.setDatabaseId(contractInvoiceModel.getDatabaseId());
		contractInvoice.setDatabaseName(contractInvoiceModel.getDatabaseName());
		contractInvoice.setAmount(contractInvoiceModel.getAmount());
		if (contractInvoiceModel.getInvoiceTypeId() != null)
			contractInvoice.setInvoiceType(itemService.findById(contractInvoiceModel.getInvoiceTypeId()));
		//
		if (contractInvoice.getInvoiceRef() == null && contractInvoiceModel.getResourceId() != null) {
			Contract contract = contractService.findById(contractInvoiceModel.getContractId());
			Contractresource resource = contractresourceService.findById(contractInvoiceModel.getResourceId());
			contractInvoice.setInvoiceRef(contractInvoiceService.findInvoiceRef(resource, contract, contractInvoice));
		}

		if (contractInvoiceModel.getCounterpartyId() != null)
			contractInvoice.setCounterpartyId(companyService.findById(contractInvoiceModel.getCounterpartyId()));
		contractInvoice.setCreateDate(contractInvoiceModel.getCreateDate());
		contractInvoice.setDetail(contractInvoiceModel.getDetail());
		if (contractInvoiceModel.getInvoiceStatusId() != null)
			contractInvoice.setInvoiceStatusId(itemService.findById(contractInvoiceModel.getInvoiceStatusId()));
		if (contractInvoiceModel.getCurrencyId() != null)
			contractInvoice.setCurrency(itemService.findById(contractInvoiceModel.getCurrencyId()));

		if (contractInvoiceModel.getCreateById() != null)
			contractInvoice.setCreateBy(userService.findById(contractInvoiceModel.getCreateById()));
		contractInvoice.setCreateTime(contractInvoiceModel.getCreateTime());
		if (contractInvoiceModel.getUpdateById() != null)
			contractInvoice.setUpdateBy(userService.findById(contractInvoiceModel.getUpdateById()));
		// if (contractInvoiceModel.getLcId() != null)
		// contractInvoice.setLc(lCService.findById(contractInvoiceModel.getLcId()));
		contractInvoice.setUpdateTime(contractInvoiceModel.getUpdateTime());
		contractInvoice.setCounterpartyRef(contractInvoiceModel.getCounterpartyRef());
		if (contractInvoiceModel.getPaymentRoleId() != null)
			contractInvoice.setPaymentRole(itemService.findById(contractInvoiceModel.getPaymentRoleId()));
		contractInvoice.setNoNeedFd(contractInvoiceModel.getNoNeedFd());
		contractInvoice.setPercentage(contractInvoiceModel.getPercentage());
		contractInvoice.setSupplierInvoiceNumber(contractInvoiceModel.getSupplierInvoiceNumber());
		if (contractInvoiceModel.getPaymentModeId() != null)
			contractInvoice.setPaymentMode(itemService.findById(contractInvoiceModel.getPaymentModeId()));

	}
}
