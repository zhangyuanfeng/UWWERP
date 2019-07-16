package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Contractresource;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractresourceModel;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;

@RestController
@RequestMapping(value = "/api/contractresource", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractresourceController {

	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private PortService portService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractresourceModel(@RequestBody ContractresourceModel contractresourceModel) {
		try {
			// 省略对属性值的验证

			Contractresource contractresource = new Contractresource();
			// 判断是否已经存在
			Contractresource entity = contractresourceService.findByDatabaseNameAndDatabaseId(
					contractresourceModel.getDatabaseName(), contractresourceModel.getDatabaseId());
			if (entity != null) {
				contractresource.setId(entity.getId());
				contractresource.setResourceRef(entity.getResourceRef());
			}
			// 开始赋值
			buildContractresource(contractresource, contractresourceModel);

			// save操作
			contractresource = contractresourceService.save(contractresource);

			return new SaveResultMessage("1000", "Receive Contractresource successfully!", contractresource.getId(),
					apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive Contractresource unsuccessfully!");
		}

	}

	public void sendContractresource(Contractresource contractresource) {
		try {
			// 转换成请求对象
			ContractresourceModel contractresourceModel = buildContractresourceModel(contractresource);

			// 拼接URL
			String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":"
					+ apiConfiguration.getTargetDatabasePort() + "/erp/api/contractresource/receive";

			RestTemplate restTemplate = new RestTemplate();
			SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractresourceModel,
					SaveResultMessage.class);

			if (!saveResultMessage.getCode().equals("1000")) {
				throw new RuntimeException("api: Contractresource Send Exception");
			}

			// 调用成功后更新数据，需要再查询一遍
			contractresource = contractresourceService.findById(contractresource.getId());
			contractresource.setDatabaseName(saveResultMessage.getDatabaseName());
			contractresource.setDatabaseId(saveResultMessage.getDatabaseId());
			contractresourceService.save(contractresource);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Send Contractresource  Exception");
		}
	}

	private ContractresourceModel buildContractresourceModel(Contractresource contractresource) {
		ContractresourceModel contractresourceModel = new ContractresourceModel();

		contractresourceModel.setDatabaseId(contractresource.getId());
		contractresourceModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		contractresourceModel.setQuantity(contractresource.getQuantity());
		if (contractresource.getUint() != null)
			contractresourceModel.setUintId(contractresource.getUint().getId());
		if (contractresource.getPriceUint() != null)
			contractresourceModel.setPriceUintId(contractresource.getPriceUint().getId());
		contractresourceModel.setBalQty(contractresource.getBalQty());
		if (contractresource.getContract() != null)
			contractresourceModel.setContractId(contractresource.getContract().getId());
		if (contractresource.getCommodityId() != null)
			contractresourceModel.setCommodityId(contractresource.getCommodityId());
		contractresourceModel.setToleranceMinus(contractresource.getToleranceMinus());
		contractresourceModel.setTolerancePlus(contractresource.getTolerancePlus());
		contractresourceModel.setPriceDetail(contractresource.getPriceDetail());
		contractresourceModel.setPriceFormula(contractresource.getPriceFormula());
		contractresourceModel.setCounterpartyResourceId(contractresource.getCounterpartyResourceId());
		if (contractresource.getCurrency() != null)
			contractresourceModel.setCurrencyId(contractresource.getCurrency().getId());
		contractresourceModel.setProvisionalQPRemarks(contractresource.getProvisionalQPRemarks());
		contractresourceModel.setFinalQPRemarks(contractresource.getFinalQPRemarks());
		contractresourceModel.setLaycanStartDate(contractresource.getLaycanStartDate());
		contractresourceModel.setLaycanEndDate(contractresource.getLaycanEndDate());
		contractresourceModel.setLatestShipmentDate(contractresource.getLatestShipmentDate());
		contractresourceModel.setLatestArrivalPeriodDate(contractresource.getLatestArrivalPeriodDate());
		if (contractresource.getLoadPort() != null)
			contractresourceModel.setLoadPortId(contractresource.getLoadPort().getId());
		if (contractresource.getDischargingPort() != null)
			contractresourceModel.setDischargingPortId(contractresource.getDischargingPort().getId());
		if (contractresource.getBasisPort() != null)
			contractresourceModel.setBasisPortId(contractresource.getBasisPort().getId());
		if (contractresource.getIncoterms() != null)
			contractresourceModel.setIncotermsId(contractresource.getIncoterms().getId());
		contractresourceModel.setMemo(contractresource.getMemo());
		if (contractresource.getSettlement() != null)
			contractresourceModel.setSettlementId(contractresource.getSettlement().getId());
		contractresourceModel.setIsFloorPrice(contractresource.getIsFloorPrice());
		contractresourceModel.setFloorPriceDetails(contractresource.getFloorPriceDetails());
		contractresourceModel.setLoadDateStart(contractresource.getLoadDateStart());
		contractresourceModel.setLoadDateEnd(contractresource.getLoadDateEnd());
		contractresourceModel.setUnloadDateEnd(contractresource.getUnloadDateEnd());
		if (contractresource.getFeSettlement() != null)
			contractresourceModel.setFeSettlementId(contractresource.getFeSettlement().getId());
		if (contractresource.getChemicalSettlement() != null)
			contractresourceModel.setChemicalSettlementId(contractresource.getChemicalSettlement().getId());
		contractresourceModel.setTurntime(contractresource.getTurntime());
		contractresourceModel.setDemurrageRate(contractresource.getDemurrageRate());
		contractresourceModel.setLatestLcDate(contractresource.getLatestLcDate());
		contractresourceModel.setLatestLcDateDesc(contractresource.getLatestLcDateDesc());
		contractresourceModel.setLatestCiqDate(contractresource.getLatestCiqDate());
		contractresourceModel.setLatestCiqDateDesc(contractresource.getLatestCiqDateDesc());
		contractresourceModel.setPreInsurance(contractresource.getPreInsurance());
		contractresourceModel.setIsRequestLc(contractresource.getIsRequestLc());
		contractresourceModel.setRequestLCIssueDate(contractresource.getRequestLCIssueDate());

		contractresourceModel.setRmbSales(contractresource.getRmbSales());
		contractresourceModel.setShipName(contractresource.getShipName());
		contractresourceModel.setDisportRate(contractresource.getDisportRate());
		contractresourceModel.setBuyback(contractresource.getBuyback());
		if (contractresource.getNiType() != null)
			contractresourceModel.setNiType(contractresource.getNiType().getId());
		
		return contractresourceModel;
	}

	private void buildContractresource(Contractresource contractresource, ContractresourceModel contractresourceModel) {
		contractresource.setDatabaseId(contractresourceModel.getDatabaseId());
		contractresource.setDatabaseName(contractresourceModel.getDatabaseName());

		contractresource.setQuantity(contractresourceModel.getQuantity());
		if (contractresourceModel.getUintId() != null)
			contractresource.setUint(itemService.findById(contractresourceModel.getUintId()));
		if (contractresourceModel.getPriceUintId() != null)
			contractresource.setPriceUint(itemService.findById(contractresourceModel.getPriceUintId()));
		contractresource.setBalQty(contractresourceModel.getBalQty());
		// 查询出本地的合同
		if (contractresourceModel.getContractId() != null)
			contractresource.setContract(contractService.findByDatabaseNameAndDatabaseId(
					contractresourceModel.getDatabaseName(), contractresourceModel.getContractId()));

		if (contractresourceModel.getCommodityId() != null)
			contractresource.setCommodityId(contractresourceModel.getCommodityId());
		if (contractresource.getResourceRef() == null)
			contractresource.setResourceRef(contractresourceService.findResourceRef(contractresource.getContract(),
					commodityService.findById(contractresource.getCommodityId())));
		contractresource.setToleranceMinus(contractresourceModel.getToleranceMinus());
		contractresource.setTolerancePlus(contractresourceModel.getTolerancePlus());
		contractresource.setPriceDetail(contractresourceModel.getPriceDetail());
		contractresource.setPriceFormula(contractresourceModel.getPriceFormula());
		contractresource.setCounterpartyResourceId(contractresourceModel.getCounterpartyResourceId());
		if (contractresourceModel.getCounterpartyResourceId() != null)
			contractresource.setCounterpartyResource(contractresourceService.findByDatabaseNameAndDatabaseId(
					contractresourceModel.getDatabaseName(), contractresourceModel.getCounterpartyResourceId()));
		if (contractresourceModel.getCurrencyId() != null)
			contractresource.setCurrency(itemService.findById(contractresourceModel.getCurrencyId()));
		contractresource.setProvisionalQPRemarks(contractresourceModel.getProvisionalQPRemarks());
		contractresource.setFinalQPRemarks(contractresourceModel.getFinalQPRemarks());
		contractresource.setLaycanStartDate(contractresourceModel.getLaycanStartDate());
		contractresource.setLaycanEndDate(contractresourceModel.getLaycanEndDate());
		contractresource.setLatestShipmentDate(contractresourceModel.getLatestShipmentDate());
		contractresource.setLatestArrivalPeriodDate(contractresourceModel.getLatestArrivalPeriodDate());
		if (contractresourceModel.getLoadPortId() != null)
			contractresource.setLoadPort(portService.findById(contractresourceModel.getLoadPortId()));
		if (contractresourceModel.getDischargingPortId() != null)
			contractresource.setDischargingPort(portService.findById(contractresourceModel.getDischargingPortId()));
		if (contractresourceModel.getBasisPortId() != null)
			contractresource.setBasisPort(portService.findById(contractresourceModel.getBasisPortId()));
		if (contractresourceModel.getIncotermsId() != null)
			contractresource.setIncoterms(itemService.findById(contractresourceModel.getIncotermsId()));
		contractresource.setMemo(contractresourceModel.getMemo());
		if (contractresourceModel.getSettlementId() != null)
			contractresource.setSettlement(itemService.findById(contractresourceModel.getSettlementId()));
		contractresource.setIsFloorPrice(contractresourceModel.getIsFloorPrice());
		contractresource.setFloorPriceDetails(contractresourceModel.getFloorPriceDetails());
		contractresource.setLoadDateStart(contractresourceModel.getLoadDateStart());
		contractresource.setLoadDateEnd(contractresourceModel.getLoadDateEnd());
		contractresource.setUnloadDateEnd(contractresourceModel.getUnloadDateEnd());
		if (contractresourceModel.getFeSettlementId() != null)
			contractresource.setFeSettlement(itemService.findById(contractresourceModel.getFeSettlementId()));
		if (contractresourceModel.getChemicalSettlementId() != null)
			contractresource
					.setChemicalSettlement(itemService.findById(contractresourceModel.getChemicalSettlementId()));
		contractresource.setTurntime(contractresourceModel.getTurntime());
		contractresource.setDemurrageRate(contractresourceModel.getDemurrageRate());
		contractresource.setLatestLcDate(contractresourceModel.getLatestLcDate());
		contractresource.setLatestLcDateDesc(contractresourceModel.getLatestLcDateDesc());
		contractresource.setLatestCiqDate(contractresourceModel.getLatestCiqDate());
		contractresource.setPreInsurance(contractresourceModel.getPreInsurance());
		contractresource.setIsRequestLc(contractresourceModel.getIsRequestLc());
		contractresource.setRequestLCIssueDate(contractresourceModel.getRequestLCIssueDate());
		contractresource.setLatestCiqDateDesc(contractresourceModel.getLatestCiqDateDesc());

		contractresource.setRmbSales(contractresourceModel.getRmbSales());
		contractresource.setShipName(contractresourceModel.getShipName());
		contractresource.setDisportRate(contractresourceModel.getDisportRate());
		contractresource.setBuyback(contractresourceModel.getBuyback());
		if(contractresourceModel.getNiType()!=null)
			contractresource.setNiType(itemService.findById(contractresourceModel.getNiType()));
		
	}
}
