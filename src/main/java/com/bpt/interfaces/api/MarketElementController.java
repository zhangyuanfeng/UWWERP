package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Contract;
import com.bpt.entity.MarketElement;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractModel;
import com.bpt.interfaces.api.model.MarketElementModel;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.MarketElementService;
import com.bpt.service.PortService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/narketElement", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class MarketElementController {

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
	private MarketElementService marketElementService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveMarketElementModel(@RequestBody MarketElementModel marketElementModel) {
		// 省略对属性值的验证

		// 判断是否已经存在
		MarketElement marketElement = marketElementService.findByDatabaseNameAndDatabaseId(
				marketElementModel.getDatabaseName(), marketElementModel.getDatabaseId());
		if (marketElement == null) {
			marketElement = new MarketElement();
		}
		// 开始赋值
		buildMarketElement(marketElement, marketElementModel);

		// save操作
		marketElement = marketElementService.save(marketElement);

		return new SaveResultMessage("1000", "Save MarketElement successfully!", marketElement.getId(),
				apiConfiguration.getCurrentDatabaseName());
	}

	private void buildMarketElement(MarketElement marketElement, MarketElementModel marketElementModel) {
		// TODO Auto-generated method stub

	}

	public void sendMarketElement(MarketElement marketElement) {
		// 转换成请求对象
		MarketElementModel marketElementModel = buildMarketElementModel(marketElement);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":8080/erp/api/contract/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, marketElementModel, SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: marketElementService Send Exception");
		}

		// 调用成功
		marketElement.setDatabaseName(saveResultMessage.getDatabaseName());
		marketElement.setDatabaseId(saveResultMessage.getDatabaseId());
		marketElementService.save(marketElement);
	}

	private MarketElementModel buildMarketElementModel(MarketElement marketElement) {
		// TODO Auto-generated method stub
		return null;
	}
}
