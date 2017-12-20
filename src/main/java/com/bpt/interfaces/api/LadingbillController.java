package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Contract;
import com.bpt.entity.Ladingbill;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractModel;
import com.bpt.interfaces.api.model.LadingbillModel;
import com.bpt.service.BillLadingService;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.PortService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/ladingbill", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class LadingbillController {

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
	private BillLadingService billLadingService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveLadingbillModel(@RequestBody LadingbillModel ladingbillModel) {
		// 省略对属性值的验证

		// 判断是否已经存在
		Ladingbill ladingbill = billLadingService.findByDatabaseNameAndDatabaseId(ladingbillModel.getDatabaseName(),
				ladingbillModel.getDatabaseId());
		if (ladingbill == null) {
			ladingbill = new Ladingbill();
		}
		// 开始赋值
		buildContract(ladingbill, ladingbillModel);

		// save操作
		ladingbill = billLadingService.save(ladingbill);

		return new SaveResultMessage("1000", "Save ladingbill successfully!", ladingbill.getId(),
				apiConfiguration.getCurrentDatabaseName());
	}

	public void sendLadingbill(Ladingbill ladingbill) {
		// 转换成请求对象
		LadingbillModel ladingbillModel = buildLadingbillModel(ladingbill);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":8080/erp/api/contract/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, ladingbillModel, SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: billLadingService Send Exception");
		}

		// 调用成功
		ladingbill.setDatabaseName(saveResultMessage.getDatabaseName());
		ladingbill.setDatabaseId(saveResultMessage.getDatabaseId());
		billLadingService.save(ladingbill);
	}

	private LadingbillModel buildLadingbillModel(Ladingbill ladingbill) {
		// TODO Auto-generated method stub
		return null;
	}

	private void buildContract(Ladingbill ladingbill, LadingbillModel ladingbillModel) {
		// TODO Auto-generated method stub

	}
}
