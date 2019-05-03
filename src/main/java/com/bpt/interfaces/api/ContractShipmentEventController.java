package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ship;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractShipmentEventModel;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PlaceService;
import com.bpt.service.PortService;
import com.bpt.service.ShipService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/contractShipmentEvent", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ContractShipmentEventController {
	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private PortService portService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private UserService userService;
	@Autowired
	private ShipService shipService;
	@Autowired
	private PlaceService placeService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractresourceService contractresourceService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractShipmentEventModel(
			@RequestBody ContractShipmentEventModel contractShipmentEventModel) {
		try {
			// 省略对属性值的验证

			ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
			// 判断是否已经存在
			ContractShipmentEvent entity = contractShipmentEventService.findByDatabaseNameAndDatabaseId(
					contractShipmentEventModel.getDatabaseName(), contractShipmentEventModel.getDatabaseId());
			if (entity != null) {
				contractShipmentEvent.setId(entity.getId());
			}
			// 开始赋值
			buildContractShipmentEvent(contractShipmentEvent, contractShipmentEventModel);

			// save操作
			contractShipmentEvent = contractShipmentEventService.save(contractShipmentEvent);

			return new SaveResultMessage("1000", "Receive ContractShipmentEvent successfully!",
					contractShipmentEvent.getId(), apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ContractShipmentEvent unsuccessfully!");
		}
	}

	public void sendContractShipmentEvent(ContractShipmentEvent contractShipmentEvent) {
		// 转换成请求对象
		ContractShipmentEventModel contractShipmentEventModel = buildContractShipmentEventModel(contractShipmentEvent);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/contractShipmentEvent/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, contractShipmentEventModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ContractShipmentEvent Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		contractShipmentEvent = contractShipmentEventService.findById(contractShipmentEvent.getId());
		contractShipmentEvent.setDatabaseName(saveResultMessage.getDatabaseName());
		contractShipmentEvent.setDatabaseId(saveResultMessage.getDatabaseId());
		contractShipmentEventService.save(contractShipmentEvent);
	}

	private ContractShipmentEventModel buildContractShipmentEventModel(ContractShipmentEvent contractShipmentEvent) {
		ContractShipmentEventModel contractShipmentEventModel = new ContractShipmentEventModel();

		contractShipmentEventModel.setDatabaseId(contractShipmentEvent.getId());
		contractShipmentEventModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		contractShipmentEventModel.setDetail(contractShipmentEvent.getDetail());
		contractShipmentEventModel.setEventName(contractShipmentEvent.getEventName());
		if (contractShipmentEvent.getEventId() != null)
			contractShipmentEventModel.setEventId(contractShipmentEvent.getEventId().getId());
		contractShipmentEventModel.setEventTime(contractShipmentEvent.getEventTime());
		if (contractShipmentEvent.getUpdatedBy() != null)
			contractShipmentEventModel.setUpdatedById(contractShipmentEvent.getUpdatedBy().getId());
		contractShipmentEventModel.setUpdatedTime(contractShipmentEvent.getUpdatedTime());
		if (contractShipmentEvent.getContract() != null)
			contractShipmentEventModel.setContractId(contractShipmentEvent.getContract().getId());
		contractShipmentEventModel.setContractresourceId(contractShipmentEvent.getContractresourceId());
		if (contractShipmentEvent.getVessel() != null)
			contractShipmentEventModel.setVesselName(contractShipmentEvent.getVessel().getName());
		if (contractShipmentEvent.getLocation() != null)
			contractShipmentEventModel.setLocationId(contractShipmentEvent.getLocation().getId());
		contractShipmentEventModel.setParamenterUpdateNeed(contractShipmentEvent.getParamenterUpdateNeed());
		contractShipmentEventModel.setDemurrageRate(contractShipmentEvent.getDemurrageRate());
		contractShipmentEventModel.setDischargeRate(contractShipmentEvent.getDischargeRate());
		contractShipmentEventModel.setInsuredAmount(contractShipmentEvent.getInsuredAmount());
		if (contractShipmentEvent.getInsuranceCover() != null)
			contractShipmentEventModel.setInsuranceCoverId(contractShipmentEvent.getInsuranceCover().getId());
		contractShipmentEventModel.setUponObl(contractShipmentEvent.getUponObl());
		if (contractShipmentEvent.getAngetNominator() != null)
			contractShipmentEventModel.setAngetNominatorId(contractShipmentEvent.getAngetNominator().getId());
		if (contractShipmentEvent.getDisportAgent() != null)
			contractShipmentEventModel.setDisportAgentId(contractShipmentEvent.getDisportAgent().getId());
		if (contractShipmentEvent.getLoadingPort() != null)
			contractShipmentEventModel.setLoadingPortId(contractShipmentEvent.getLoadingPort().getId());
		if (contractShipmentEvent.getUnloadingPort() != null)
			contractShipmentEventModel.setUnloadingPortId(contractShipmentEvent.getUnloadingPort().getId());
		if (contractShipmentEvent.getSubeventType() != null)
			contractShipmentEventModel.setSubeventTypeId(contractShipmentEvent.getSubeventType().getId());
		if (contractShipmentEvent.getCreateBy() != null)
			contractShipmentEventModel.setCreateById(contractShipmentEvent.getCreateBy().getId());
		contractShipmentEventModel.setDischargeStart(contractShipmentEvent.getDischargeStart());
		contractShipmentEventModel.setDischargeEnd(contractShipmentEvent.getDischargeEnd());
		contractShipmentEventModel.setDhl(contractShipmentEvent.getDhl());
		if (contractShipmentEvent.getConfirmLcBank() != null)
			contractShipmentEventModel.setConfirmLcBankId(contractShipmentEvent.getConfirmLcBank().getId());

		return contractShipmentEventModel;
	}

	private void buildContractShipmentEvent(ContractShipmentEvent contractShipmentEvent,
			ContractShipmentEventModel contractShipmentEventModel) {
		contractShipmentEvent.setDatabaseId(contractShipmentEventModel.getDatabaseId());
		contractShipmentEvent.setDatabaseName(contractShipmentEventModel.getDatabaseName());
		contractShipmentEvent.setDetail(contractShipmentEventModel.getDetail());
		contractShipmentEvent.setEventName(contractShipmentEventModel.getEventName());
		if (contractShipmentEventModel.getEventId() != null)
			contractShipmentEvent.setEventId(itemService.findById(contractShipmentEventModel.getEventId()));
		contractShipmentEvent.setEventTime(contractShipmentEventModel.getEventTime());
		if (contractShipmentEventModel.getUpdatedById() != null)
			contractShipmentEvent.setUpdatedBy(userService.findById(contractShipmentEventModel.getUpdatedById()));
		contractShipmentEvent.setUpdatedTime(contractShipmentEventModel.getUpdatedTime());
		if (contractShipmentEventModel.getContractId() != null)
			contractShipmentEvent.setContract(contractService.findByDatabaseNameAndDatabaseId(
					contractShipmentEventModel.getDatabaseName(), contractShipmentEventModel.getContractId()));

		if (contractShipmentEventModel.getContractresourceId() != null) {
			Contractresource resource = contractresourceService.findByDatabaseNameAndDatabaseId(
					contractShipmentEventModel.getDatabaseName(), contractShipmentEventModel.getContractresourceId());
			if (resource != null)
				contractShipmentEvent.setContractresourceId(resource.getId());
			
			if (contractShipmentEventModel.getVesselName() != null){
				
				Ship vessel = shipService.findByName(contractShipmentEventModel.getVesselName());
				if(vessel!=null){
					contractShipmentEvent.setVessel(vessel);
				}else{
					Ship newvessel = new Ship();
					newvessel.setOwnerId(1398);
					newvessel.setShipTypeId(41);
					newvessel.setName(contractShipmentEventModel.getVesselName());
					newvessel = shipService.save(newvessel);
					contractShipmentEvent.setVessel(newvessel);
				}
				
				resource.setShipName(contractShipmentEventModel.getVesselName());
				contractresourceService.save(resource);
			}
		}

		if (contractShipmentEventModel.getLocationId() != null)
			contractShipmentEvent.setLocation(placeService.findById(contractShipmentEventModel.getLocationId()));
		contractShipmentEvent.setParamenterUpdateNeed(contractShipmentEventModel.getParamenterUpdateNeed());
		contractShipmentEvent.setDemurrageRate(contractShipmentEventModel.getDemurrageRate());
		contractShipmentEvent.setDischargeRate(contractShipmentEventModel.getDischargeRate());
		contractShipmentEvent.setInsuredAmount(contractShipmentEventModel.getInsuredAmount());
		if (contractShipmentEventModel.getInsuranceCoverId() != null)
			contractShipmentEvent
					.setInsuranceCover(itemService.findById(contractShipmentEventModel.getInsuranceCoverId()));
		contractShipmentEvent.setUponObl(contractShipmentEventModel.getUponObl());
		if (contractShipmentEventModel.getAngetNominatorId() != null)
			contractShipmentEvent
					.setAngetNominator(companyService.findById(contractShipmentEventModel.getAngetNominatorId()));
		if (contractShipmentEventModel.getDisportAgentId() != null)
			contractShipmentEvent
					.setDisportAgent(companyService.findById(contractShipmentEventModel.getDisportAgentId()));
		if (contractShipmentEventModel.getLoadingPortId() != null)
			contractShipmentEvent.setLoadingPort(portService.findById(contractShipmentEventModel.getLoadingPortId()));
		if (contractShipmentEventModel.getUnloadingPortId() != null)
			contractShipmentEvent
					.setUnloadingPort(portService.findById(contractShipmentEventModel.getUnloadingPortId()));
		if (contractShipmentEventModel.getSubeventTypeId() != null)
			contractShipmentEvent.setSubeventType(itemService.findById(contractShipmentEventModel.getSubeventTypeId()));
		if (contractShipmentEventModel.getCreateById() != null)
			contractShipmentEvent.setCreateBy(userService.findById(contractShipmentEventModel.getCreateById()));
		contractShipmentEvent.setDischargeStart(contractShipmentEventModel.getDischargeStart());

		contractShipmentEvent.setDischargeEnd(contractShipmentEventModel.getDischargeEnd());
		contractShipmentEvent.setDhl(contractShipmentEventModel.getDhl());
		if (contractShipmentEventModel.getConfirmLcBankId() != null)
			contractShipmentEvent
					.setConfirmLcBank(companyService.findById(contractShipmentEventModel.getConfirmLcBankId()));

	}
}
