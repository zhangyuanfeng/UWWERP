package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Ladingbill;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.LadingbillModel;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.PortService;
import com.bpt.service.ShipService;

@RestController
@RequestMapping(value = "/api/ladingbill", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class LadingbillController {

	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private PortService portService;
	@Autowired
	private BillLadingService billLadingService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ShipService shipService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveLadingbillModel(@RequestBody LadingbillModel ladingbillModel) {
		try {
			// 省略对属性值的验证

			Ladingbill ladingbill = new Ladingbill();
			// 判断是否已经存在
			Ladingbill entity = billLadingService.findByDatabaseNameAndDatabaseId(ladingbillModel.getDatabaseName(),
					ladingbillModel.getDatabaseId());
			if (entity != null) {
				ladingbill.setId(entity.getId());
			}
			// 开始赋值
			buildContract(ladingbill, ladingbillModel);

			// save操作
			ladingbill = billLadingService.save(ladingbill);

			return new SaveResultMessage("1000", "Receive ladingbill successfully!", ladingbill.getId(),
					apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive ladingbill unsuccessfully!");
		}
	}

	public void sendLadingbill(Ladingbill ladingbill) {
		// 转换成请求对象
		LadingbillModel ladingbillModel = buildLadingbillModel(ladingbill);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/ladingbill/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, ladingbillModel, SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: adingbill Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		ladingbill = billLadingService.findById(ladingbill.getId());
		ladingbill.setDatabaseName(saveResultMessage.getDatabaseName());
		ladingbill.setDatabaseId(saveResultMessage.getDatabaseId());
		billLadingService.save(ladingbill);
	}

	private LadingbillModel buildLadingbillModel(Ladingbill ladingbill) {
		LadingbillModel ladingbillModel = new LadingbillModel();

		ladingbillModel.setDatabaseId(ladingbill.getId());
		ladingbillModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		ladingbillModel.setWeight(ladingbill.getWeight());
		if (ladingbill.getResource() != null)
			ladingbillModel.setResourceId(ladingbill.getResource().getId());
		ladingbillModel.setBlRef(ladingbill.getBlRef());
		ladingbillModel.setIssueDate(ladingbill.getIssueDate());
		ladingbillModel.setIssuedPlace(ladingbill.getIssuedPlace());
		if (ladingbill.getVessel() != null)
			ladingbillModel.setVesselId(ladingbill.getVessel().getId());
		if (ladingbill.getLoadingPort() != null)
			ladingbillModel.setLoadingPortId(ladingbill.getLoadingPort().getId());
		if (ladingbill.getDischargePort() != null)
			ladingbillModel.setDischargePortId(ladingbill.getDischargePort().getId());
		if (ladingbill.getEvent() != null)
			ladingbillModel.setEventId(ladingbill.getEvent().getId());
		ladingbillModel.setStatus(ladingbill.getStatus());
		ladingbillModel.setDetail(ladingbill.getDetail());

		return ladingbillModel;
	}

	private void buildContract(Ladingbill ladingbill, LadingbillModel ladingbillModel) {
		ladingbill.setDatabaseId(ladingbillModel.getDatabaseId());
		ladingbill.setDatabaseName(ladingbillModel.getDatabaseName());
		ladingbill.setWeight(ladingbillModel.getWeight());
		if (ladingbillModel.getResourceId() != null)
			ladingbill.setResource(contractresourceService.findByDatabaseNameAndDatabaseId(
					ladingbillModel.getDatabaseName(), ladingbillModel.getResourceId()));
		ladingbill.setBlRef(ladingbillModel.getBlRef());
		ladingbill.setIssueDate(ladingbillModel.getIssueDate());
		ladingbill.setIssuedPlace(ladingbillModel.getIssuedPlace());
		if (ladingbillModel.getVesselId() != null)
			ladingbill.setVessel(shipService.findById(ladingbillModel.getVesselId()));
		if (ladingbillModel.getLoadingPortId() != null)
			ladingbill.setLoadingPort(portService.findById(ladingbillModel.getLoadingPortId()));
		if (ladingbillModel.getDischargePortId() != null)
			ladingbill.setDischargePort(portService.findById(ladingbillModel.getDischargePortId()));
		if (ladingbillModel.getEventId() != null)
			ladingbill.setEvent(contractShipmentEventService
					.findByDatabaseNameAndDatabaseId(ladingbillModel.getDatabaseName(), ladingbillModel.getEventId()));
		ladingbill.setStatus(ladingbillModel.getStatus());
		ladingbill.setDetail(ladingbillModel.getDetail());
	}
}
