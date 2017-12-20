package com.bpt.interfaces.api;

import java.math.BigDecimal;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractInvoiceModel;
import com.bpt.interfaces.api.model.ContractModel;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LCService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.PortService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/contractInvoice", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractInvoiceController {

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
	private ContractStatusService contractStatusService;
	@Autowired
	private PortService portService;
	@Autowired
	private CompanyTeamService companyTeamService;
	@Autowired
	private LongTermContractService longTermContractService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private LCService lCService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractInvoiceModel(@RequestBody ContractInvoiceModel contractInvoiceModel) {
		// 省略对属性值的验证

		// 判断是否已经存在
		ContractInvoice contractInvoice = contractInvoiceService.findByDatabaseNameAndDatabaseId(
				contractInvoiceModel.getDatabaseName(), contractInvoiceModel.getDatabaseId());
		if (contractInvoice == null) {
			contractInvoice = new ContractInvoice();
		}
		// 开始赋值
		buildContractInvoice(contractInvoice, contractInvoiceModel);

		// save操作
		contractInvoice = contractInvoiceService.save(contractInvoice);

		return new SaveResultMessage("1000", "Save ContractInvoice successfully!", contractInvoice.getId(),
				apiConfiguration.getCurrentDatabaseName());
	}

	public void sendContractInvoice(ContractInvoice contractInvoice) {
		// 转换成请求对象
		ContractInvoiceModel contractInvoiceModel = buildContractInvoiceModel(contractInvoice);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":8080/erp/api/contractInvoice/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractInvoiceModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ContractInvoice Send Exception");
		}

		// 调用成功
		contractInvoice.setDatabaseName(saveResultMessage.getDatabaseName());
		contractInvoice.setDatabaseId(saveResultMessage.getDatabaseId());
		contractInvoiceService.save(contractInvoice);
	}

	private ContractInvoiceModel buildContractInvoiceModel(ContractInvoice contractInvoice) {
		ContractInvoiceModel contractInvoiceModel = new ContractInvoiceModel();
		contractInvoiceModel.setDatabaseId(contractInvoice.getId());
		contractInvoiceModel.setDatabaseName(contractInvoice.getDatabaseName());
		contractInvoiceModel.setAmount(contractInvoice.getAmount());
		contractInvoiceModel.setInvoiceRef(contractInvoice.getInvoiceRef());
		contractInvoiceModel.setCounterpartyId(contractInvoice.getCounterpartyId().getId());
		contractInvoiceModel.setCreateDate(contractInvoice.getCreateDate());
		contractInvoiceModel.setDetail(contractInvoice.getDetail());
		contractInvoiceModel.setInvoiceStatusId(contractInvoice.getInvoiceStatusId().getId());
		contractInvoiceModel.setCurrencyId(contractInvoice.getCurrency().getId());
		contractInvoiceModel.setInvoiceTypeId(contractInvoice.getInvoiceType().getId());
		contractInvoiceModel.setCreateById(contractInvoice.getCreateBy().getId());
		contractInvoiceModel.setCreateTime(contractInvoice.getCreateTime());
		contractInvoiceModel.setUpdateById(contractInvoice.getUpdateBy().getId());
		contractInvoiceModel.setLcId(contractInvoice.getLc().getId());
		contractInvoiceModel.setUpdateTime(contractInvoice.getUpdateTime());
		contractInvoiceModel.setCounterpartyRef(contractInvoice.getCounterpartyRef());
		contractInvoiceModel.setPaymentRoleId(contractInvoice.getPaymentRole().getId());
		contractInvoiceModel.setNoNeedFd(contractInvoice.getNoNeedFd());
		contractInvoiceModel.setPercentage(contractInvoice.getPercentage());
		contractInvoiceModel.setSupplierInvoiceNumber(contractInvoice.getSupplierInvoiceNumber());
		contractInvoiceModel.setPaymentModeId(contractInvoice.getPaymentMode().getId());

		return contractInvoiceModel;
	}

	private void buildContractInvoice(ContractInvoice contractInvoice, ContractInvoiceModel contractInvoiceModel) {
		contractInvoice.setDatabaseId(contractInvoiceModel.getDatabaseId());
		contractInvoice.setDatabaseName(contractInvoiceModel.getDatabaseName());
		contractInvoice.setAmount(contractInvoiceModel.getAmount());
		contractInvoice.setInvoiceRef(contractInvoiceModel.getInvoiceRef());
		contractInvoice.setCounterpartyId(companyService.findById(contractInvoiceModel.getCounterpartyId()));
		contractInvoice.setCreateDate(contractInvoiceModel.getCreateDate());
		contractInvoice.setDetail(contractInvoiceModel.getDetail());
		contractInvoice.setInvoiceStatusId(itemService.findById(contractInvoiceModel.getInvoiceStatusId()));
		contractInvoice.setCurrency(itemService.findById(contractInvoiceModel.getCurrencyId()));
		contractInvoice.setInvoiceType(itemService.findById(contractInvoiceModel.getInvoiceTypeId()));
		contractInvoice.setCreateBy(userService.findById(contractInvoiceModel.getCreateById()));
		contractInvoice.setCreateTime(contractInvoiceModel.getCreateTime());
		contractInvoice.setUpdateBy(userService.findById(contractInvoiceModel.getUpdateById()));
		contractInvoice.setLc(lCService.findById(contractInvoiceModel.getLcId()));
		contractInvoice.setUpdateTime(contractInvoiceModel.getUpdateTime());
		contractInvoice.setCounterpartyRef(contractInvoiceModel.getCounterpartyRef());
		contractInvoice.setPaymentRole(itemService.findById(contractInvoiceModel.getPaymentRoleId()));
		contractInvoice.setNoNeedFd(contractInvoiceModel.getNoNeedFd());
		contractInvoice.setPercentage(contractInvoiceModel.getPercentage());
		contractInvoice.setSupplierInvoiceNumber(contractInvoiceModel.getSupplierInvoiceNumber());
		contractInvoice.setPaymentMode(itemService.findById(contractInvoiceModel.getPaymentModeId()));

	}
}
