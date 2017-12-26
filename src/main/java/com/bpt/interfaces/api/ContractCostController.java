package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ContractCost;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractCostModel;
import com.bpt.service.BillLadingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/contractCost", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractCostController {

	@Autowired
	private ContractService contractService;
	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private UserService userService;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private BillLadingService billLadingService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractCostModel(@RequestBody ContractCostModel contractCostModel) {
		try {
			// 省略对属性值的验证

			ContractCost contractCost = new ContractCost();
			// 判断是否已经存在
			ContractCost entity = contractCostService.findByDatabaseNameAndDatabaseId(
					contractCostModel.getDatabaseName(), contractCostModel.getDatabaseId());
			if (entity != null) {
				contractCost.setId(entity.getId());
			}
			// 开始赋值
			buildContractCost(contractCost, contractCostModel);

			// save操作
			contractCost = contractCostService.save(contractCost);

			return new SaveResultMessage("1000", "Receive ContractCost successfully!", contractCost.getId(),
					apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ContractCost unsuccessfully!");
		}
	}

	public void sendContractCost(ContractCost contractCost) {
		// 转换成请求对象
		ContractCostModel contractCostModel = buildContractCostModel(contractCost);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/contractCost/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractCostModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ContractCost Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		contractCost = contractCostService.findById(contractCost.getId());
		contractCost.setDatabaseName(saveResultMessage.getDatabaseName());
		contractCost.setDatabaseId(saveResultMessage.getDatabaseId());
		contractCostService.save(contractCost);
	}

	private ContractCostModel buildContractCostModel(ContractCost contractCost) {
		ContractCostModel contractCostModel = new ContractCostModel();
		contractCostModel.setDatabaseId(contractCost.getId());
		contractCostModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		contractCostModel.setAmount(contractCost.getAmount());
		contractCostModel.setQuantity(contractCost.getQuantity());
		contractCostModel.setUnit_price(contractCost.getUnit_price());
		contractCostModel.setPayedAmount(contractCost.getPayedAmount());
		contractCostModel.setRequestedAmount(contractCost.getRequestedAmount());
		if (contractCost.getCostType() != null)
			contractCostModel.setCostTypeId(contractCost.getCostType().getId());
		if (contractCost.getCurrency() != null)
			contractCostModel.setCurrencyId(contractCost.getCurrency().getId());
		if (contractCost.getStatus() != null)
			contractCostModel.setStatusId(contractCost.getStatus().getId());
		contractCostModel.setDate(contractCost.getDate());
		contractCostModel.setDetail(contractCost.getDetail());
		contractCostModel.setQuantityPeriodName(contractCost.getQuantityPeriodName());
		contractCostModel.setParameterPeriodName(contractCost.getParameterPeriodName());
		if (contractCost.getCompany() != null)
			contractCostModel.setCompanyId(contractCost.getCompany().getId());
		if (contractCost.getContract() != null)
			contractCostModel.setContractId(contractCost.getContract().getId());
		if (contractCost.getContractresource() != null)
			contractCostModel.setContractresourceId(contractCost.getContractresource().getId());
		if (contractCost.getCreateBy() != null)
			contractCostModel.setCreateById(contractCost.getCreateBy().getId());
		contractCostModel.setCreateTime(contractCost.getCreateTime());
		if (contractCost.getUpdateBy() != null)
			contractCostModel.setUpdateById(contractCost.getUpdateBy().getId());
		contractCostModel.setUpdateTime(contractCost.getUpdateTime());
		contractCostModel.setQuantityPeriod(contractCost.getQuantityPeriod());
		contractCostModel.setParameterPeriod(contractCost.getParameterPeriod());
		if (contractCost.getPaymentTerm() != null)
			contractCostModel.setPaymentTermId(contractCost.getPaymentTerm().getId());
		if (contractCost.getBl() != null)
			contractCostModel.setBlId(contractCost.getBl().getId());
		if (contractCost.getPaymentRole() != null)
			contractCostModel.setPaymentRoleId(contractCost.getPaymentRole().getId());
		if (contractCost.getCostStage() != null)
			contractCostModel.setCostStageId(contractCost.getCostStage().getId());

		return contractCostModel;
	}

	private void buildContractCost(ContractCost contractCost, ContractCostModel contractCostModel) {
		contractCost.setDatabaseId(contractCostModel.getDatabaseId());
		contractCost.setDatabaseName(contractCostModel.getDatabaseName());
		contractCost.setAmount(contractCostModel.getAmount());
		contractCost.setQuantity(contractCostModel.getQuantity());
		contractCost.setUnit_price(contractCostModel.getUnit_price());
		contractCost.setPayedAmount(contractCostModel.getPayedAmount());
		contractCost.setRequestedAmount(contractCostModel.getRequestedAmount());
		if (contractCostModel.getCostTypeId() != null)
			contractCost.setCostType(itemService.findById(contractCostModel.getCostTypeId()));
		if (contractCostModel.getCurrencyId() != null)
			contractCost.setCurrency(itemService.findById(contractCostModel.getCurrencyId()));
		if (contractCostModel.getStatusId() != null)
			contractCost.setStatus(itemService.findById(contractCostModel.getStatusId()));
		contractCost.setDate(contractCostModel.getDate());
		contractCost.setDetail(contractCostModel.getDetail());
		contractCost.setQuantityPeriodName(contractCostModel.getQuantityPeriodName());
		contractCost.setParameterPeriodName(contractCostModel.getParameterPeriodName());
		if (contractCostModel.getCompanyId() != null)
			contractCost.setCompany(companyService.findById(contractCostModel.getCompanyId()));
		if (contractCostModel.getContractId() != null)
			contractCost.setContract(contractService.findByDatabaseNameAndDatabaseId(
					contractCostModel.getDatabaseName(), contractCostModel.getContractId()));
		if (contractCostModel.getContractresourceId() != null)
			contractCost.setContractresource(contractresourceService.findByDatabaseNameAndDatabaseId(
					contractCostModel.getDatabaseName(), contractCostModel.getContractresourceId()));
		if (contractCostModel.getCreateById() != null)
			contractCost.setCreateBy(userService.findById(contractCostModel.getCreateById()));
		contractCost.setCreateTime(contractCostModel.getCreateTime());
		if (contractCostModel.getUpdateById() != null)
			contractCost.setUpdateBy(userService.findById(contractCostModel.getUpdateById()));
		contractCost.setUpdateTime(contractCostModel.getUpdateTime());
		contractCost.setQuantityPeriod(contractCostModel.getQuantityPeriod());
		contractCost.setParameterPeriod(contractCostModel.getParameterPeriod());
		if (contractCostModel.getPaymentTermId() != null)
			contractCost.setPaymentTerm(itemService.findById(contractCostModel.getPaymentTermId()));
		if (contractCostModel.getBlId() != null)
			contractCost.setBl(billLadingService.findByDatabaseNameAndDatabaseId(contractCostModel.getDatabaseName(),
					contractCostModel.getBlId()));
		if (contractCostModel.getPaymentRoleId() != null)
			contractCost.setPaymentRole(itemService.findById(contractCostModel.getPaymentRoleId()));
		if (contractCostModel.getCostStageId() != null)
			contractCost.setCostStage(itemService.findById(contractCostModel.getCostStageId()));

	}
}
