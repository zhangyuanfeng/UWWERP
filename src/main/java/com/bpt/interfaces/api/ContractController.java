package com.bpt.interfaces.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.BPTSettings;
import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractModel;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/contract", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractController {

	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractresourceService contractresourceService;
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
	BPTSettings bptSettings;
	
	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractModel(@RequestBody ContractModel contractModel) {
		try {
			// 省略对属性值的验证

			Contract contract = new Contract();

			// 判断是否已经存在
			Contract entity = contractService.findByDatabaseNameAndDatabaseId(contractModel.getDatabaseName(),
					contractModel.getDatabaseId());
			if (entity != null) {
				contract.setId(entity.getId());
				contract.setContractId(entity.getContractId());
			}
			// 开始赋值
			buildContract(contract, contractModel);

			// save操作
			contract = contractService.save(contract);
			return new SaveResultMessage("1000", "Receive Contract successfully!", contract.getId(),
					apiConfiguration.getCurrentDatabaseName());

		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive Contract unsuccessfully!");
		}

	}

	public void sendContract(Contract contract) {
		ContractModel contractModel = null;
		try {
			// 转换成请求对象
			contractModel = buildContractModel(contract);

			// 拼接URL
			String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":"
					+ apiConfiguration.getTargetDatabasePort() + "/erp/api/contract/receive";

			RestTemplate restTemplate = new RestTemplate();
			SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractModel,
					SaveResultMessage.class);
			if (!saveResultMessage.getCode().equals("1000")) {
				throw new RuntimeException("api: Contract Send Exception");
			}

			// 调用成功后更新数据，需要再查询一遍
			contract = contractService.findById(contract.getId());
			contract.setDatabaseName(saveResultMessage.getDatabaseName());
			contract.setDatabaseId(saveResultMessage.getDatabaseId());
			contractService.save(contract);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Send Contract  Exception");
		}

	}

	private ContractModel buildContractModel(Contract contract) {
		ContractModel contractModel = new ContractModel();

		contractModel.setContractDate(contract.getContractDate());
		//拿到对应的进口资源号并
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		if(resourceList.size()>0){
			Contractresource resource = resourceList.get(0);
			if(resource.getCounterpartyResource()!=null){
				String contractId = resource.getCounterpartyResource().getContract().getContractId();
				if(contractId!=null){
					contractId = contractId.replace(bptSettings.getOwnCompanyCode(), "");
					contractModel.setContractId(contractId);
				}
			}
		}
		if (contract.getContractTypeId() != null)
			contractModel.setContractTypeId(contract.getContractTypeId().getId());
		if (contract.getCounterpartyId() != null)
			contractModel.setCounterpartyId(contract.getCounterpartyId().getId());
		if (contract.getRegardCounterpartyId() != null)
			contractModel.setRegardCounterpartyId(contract.getRegardCounterpartyId().getId());
		contractModel.setPaymentDueDate(contract.getPaymentDueDate());
		if (contract.getCurrencyId() != null)
			contractModel.setCurrencyId(contract.getCurrencyId().getId());
		if (contract.getInvoiceCounterpartyId() != null)
			contractModel.setInvoiceCounterpartyId(contract.getInvoiceCounterpartyId().getId());
		contractModel.setLastUpdateTime(contract.getLastUpdateTime());
		if (contract.getOperationUserId() != null)
			contractModel.setOperationUserId(contract.getOperationUserId().getId());
		if (contract.getPaymentTermId() != null)
			contractModel.setPaymentTermId(contract.getPaymentTermId().getId());
		contractModel.setPaymentTermsRemarks(contract.getPaymentTermsRemarks());
		if (contract.getRoleId() != null)
			contractModel.setRoleId(contract.getRoleId().getId());
		if (contract.getShipCounterpartyId() != null)
			contractModel.setShipCounterpartyId(contract.getShipCounterpartyId().getId());
		if (contract.getStatusId() != null)
			contractModel.setStatusId(contract.getStatusId().getId());
		if (contract.getBroker() != null)
			contractModel.setBrokerId(contract.getBroker().getId());
		if (contract.getTraderId() != null)
			contractModel.setTraderId(contract.getTraderId().getId());
		contractModel.setIoNumber(contract.getIoNumber());
		contractModel.setCounterpartyRef(contract.getCounterpartyRef());
		if (contract.getLoadLocation() != null)
			contractModel.setLoadLocationId(contract.getLoadLocation().getId());
		if (contract.getUnloadLocation() != null)
			contractModel.setUnloadLocationId(contract.getUnloadLocation().getId());
		contractModel.setLatestUnloadDate(contract.getLatestUnloadDate());
		contractModel.setLoadEndDate(contract.getLoadEndDate());
		contractModel.setLoadStartDate(contract.getLoadStartDate());
		if (contract.getIncorterms() != null)
			contractModel.setIncortermsTypeId(contract.getIncorterms().getId());
		if (contract.getCreateBy() != null)
			contractModel.setCreateBy(contract.getCreateBy().getId());
		contractModel.setCreateTime(contract.getCreateTime());
		if (contract.getUpdateBy() != null)
			contractModel.setUpdateBy(contract.getUpdateBy().getId());
		contractModel.setUpdateTime(contract.getUpdateTime());
		if (contract.getCostCenter() != null)
			contractModel.setCostCenter(contract.getCostCenter().getId());
		if (contract.getOfferType() != null)
			contractModel.setOfferTypeId(contract.getOfferType().getId());
		contractModel.setOfferDate(contract.getOfferDate());
		if (contract.getOfferCounterparty() != null)
			contractModel.setOfferCounterpartyId(contract.getOfferCounterparty().getId());
		contractModel.setStrategy(contract.getStrategy());
		contractModel.setCiqDueDate(contract.getCiqDueDate());
		contractModel.setTurntime(contract.getTurntime());
		contractModel.setDemurrageRate(contract.getDemurrageRate());
		contractModel.setAdditionalRemarks(contract.getAdditionalRemarks());
		contractModel.setOfferConfirmationDate(contract.getOfferConfirmationDate());
		contractModel.setLongTermAmount(contract.getLongTermAmount());
		if (contract.getLongTermContract() != null)
			contractModel.setLongTermContractId(contract.getLongTermContract().getId());
		if (contract.getProfitCenter() != null)
			contractModel.setProfitCenterId(contract.getProfitCenter().getId());
		contractModel.setSignedDate(contract.getSignedDate());
		contractModel.setDatabaseId(contract.getId());
		contractModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		
		contractModel.setSigner(contract.getSigner());
		contractModel.setContractLanguage(contract.getContractLanguage());
		contractModel.setApplicableLaw(contract.getApplicableLaw());
		contractModel.setArbitrationPlace(contract.getArbitrationPlace());
		contractModel.setContractSignDeadline(contract.getContractSignDeadline());
		contractModel.setCommissionRate(contract.getCommissionRate());
		contractModel.setOblReturnDate(contract.getOblReturnDate());
		
		return contractModel;
	}

	private void buildContract(Contract contract, ContractModel contractModel) {
		contract.setDatabaseId(contractModel.getDatabaseId());
		contract.setDatabaseName(contractModel.getDatabaseName());
		contract.setContractDate(contractModel.getContractDate());
		if (contract.getContractId() == null && contractModel.getRoleId() != null&&contractModel.getContractId()==null){
			contract.setContractId(
					contractService.findContractSequeue(itemService.findById(contractModel.getRoleId())));
		}else if(contract.getContractId() == null && contractModel.getContractId()!=null){
			contract.setContractId(bptSettings.getOwnCompanyCode()+contractModel.getContractId());
		}
		if (contractModel.getContractTypeId() != null)
			contract.setContractTypeId(itemService.findById(contractModel.getContractTypeId()));
		if (contractModel.getCounterpartyId() != null)
			contract.setCounterpartyId(companyService.findById(contractModel.getCounterpartyId()));
		if (contractModel.getRegardCounterpartyId() != null)
			contract.setRegardCounterpartyId(companyService.findById(contractModel.getRegardCounterpartyId()));
		contract.setPaymentDueDate(contractModel.getPaymentDueDate());
		if (contractModel.getCurrencyId() != null)
			contract.setCurrencyId(itemService.findById(contractModel.getCurrencyId()));
		if (contractModel.getInvoiceCounterpartyId() != null)
			contract.setInvoiceCounterpartyId(companyService.findById(contractModel.getInvoiceCounterpartyId()));
		contract.setLastUpdateTime(contractModel.getLastUpdateTime());
		if (contractModel.getOperationUserId() != null)
			contract.setOperationUserId(userService.findById(contractModel.getOperationUserId()));
		if (contractModel.getPaymentTermId() != null)
			contract.setPaymentTermId(itemService.findById(contractModel.getPaymentTermId()));
		contract.setPaymentTermsRemarks(contractModel.getPaymentTermsRemarks());
		if (contractModel.getRoleId() != null)
			contract.setRoleId(itemService.findById(contractModel.getRoleId()));
		if (contractModel.getShipCounterpartyId() != null)
			contract.setShipCounterpartyId(companyService.findById(contractModel.getShipCounterpartyId()));
		if (contractModel.getStatusId() != null)
			contract.setStatusId(contractStatusService.findById(contractModel.getStatusId()));
		if (contractModel.getBrokerId() != null)
			contract.setBroker(companyService.findById(contractModel.getBrokerId()));
		if (contractModel.getTraderId() != null)
			contract.setTraderId(userService.findById(contractModel.getTraderId()));
		contract.setIoNumber(contractModel.getIoNumber());
		contract.setCounterpartyRef(contractModel.getCounterpartyRef());
		if (contractModel.getLoadLocationId() != null)
			contract.setLoadLocation(portService.findById(contractModel.getLoadLocationId()));
		if (contractModel.getUnloadLocationId() != null)
			contract.setUnloadLocation(portService.findById(contractModel.getUnloadLocationId()));
		contract.setLatestUnloadDate(contractModel.getLatestUnloadDate());
		contract.setLoadEndDate(contractModel.getLoadEndDate());
		contract.setLoadStartDate(contractModel.getLoadStartDate());
		if (contractModel.getIncortermsTypeId() != null)
			contract.setIncorterms(itemService.findById(contractModel.getIncortermsTypeId()));
		if (contractModel.getCreateBy() != null)
			contract.setCreateBy(userService.findById(contractModel.getCreateBy()));
		contract.setCreateTime(contractModel.getCreateTime());
		contract.setUpdateTime(contractModel.getUpdateTime());
		if (contractModel.getUpdateBy() != null)
			contract.setUpdateBy(userService.findById(contractModel.getUpdateBy()));
		if (contractModel.getCostCenter() != null)
			contract.setCostCenter(companyTeamService.findById(contractModel.getCostCenter()));
		if (contractModel.getOfferTypeId() != null)
			contract.setOfferType(itemService.findById(contractModel.getOfferTypeId()));
		contract.setOfferDate(contractModel.getOfferDate());
		if (contractModel.getOfferCounterpartyId() != null)
			contract.setOfferCounterparty(companyService.findById(contractModel.getOfferCounterpartyId()));
		contract.setStrategy(contractModel.getStrategy());
		contract.setCiqDueDate(contractModel.getCiqDueDate());
		contract.setTurntime(contractModel.getTurntime());
		contract.setDemurrageRate(contractModel.getDemurrageRate());
		contract.setAdditionalRemarks(contractModel.getAdditionalRemarks());
		contract.setOfferConfirmationDate(contractModel.getOfferConfirmationDate());
		contract.setLongTermAmount(contractModel.getLongTermAmount());
		if (contractModel.getProfitCenterId() != null)
			contract.setProfitCenter(companyTeamService.findById(contractModel.getProfitCenterId()));
		// if (contractModel.getLongTermContractId() != null)
		// contract.setLongTermContract(longTermContractService.findById(contractModel.getLongTermContractId()));
		
		contract.setSignedDate(contractModel.getSignedDate());
		contract.setSigner(contractModel.getSigner());
		contract.setContractLanguage(contractModel.getContractLanguage());
		contract.setApplicableLaw(contractModel.getApplicableLaw());
		contract.setArbitrationPlace(contractModel.getArbitrationPlace());
		contract.setContractSignDeadline(contractModel.getContractSignDeadline());
		contract.setCommissionRate(contractModel.getCommissionRate());
		contract.setOblReturnDate(contractModel.getOblReturnDate());
	}
}
