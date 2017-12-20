package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Contract;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractModel;
import com.bpt.interfaces.api.model.ResourcePriceQpModel;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.PortService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/resourcePriceQp", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ResourcePriceQpController {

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
	private ResourcePriceQPService resourcePriceQPService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractModel(@RequestBody ResourcePriceQpModel resourcePriceQpModel) {
		// 省略对属性值的验证

		// 判断是否已经存在
		ResourcePriceQp resourcePriceQp = resourcePriceQPService.findByDatabaseNameAndDatabaseId(
				resourcePriceQpModel.getDatabaseName(), resourcePriceQpModel.getDatabaseId());
		if (resourcePriceQp == null) {
			resourcePriceQp = new ResourcePriceQp();
		}
		// 开始赋值
		buildResourcePriceQp(resourcePriceQp, resourcePriceQpModel);

		// save操作
		resourcePriceQp = resourcePriceQPService.save(resourcePriceQp);

		return new SaveResultMessage("1000", "Save ResourcePriceQp successfully!", resourcePriceQp.getId(),
				apiConfiguration.getCurrentDatabaseName());
	}

	public void sendResourcePriceQp(ResourcePriceQp resourcePriceQp) {
		// 转换成请求对象
		ResourcePriceQpModel resourcePriceQpModel = buildResourcePriceQpModel(resourcePriceQp);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":8080/erp/api/resourcePriceQp/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, resourcePriceQpModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: Contract Send Exception");
		}

		// 调用成功
		resourcePriceQp.setDatabaseName(saveResultMessage.getDatabaseName());
		resourcePriceQp.setDatabaseId(saveResultMessage.getDatabaseId());
		resourcePriceQPService.save(resourcePriceQp);
	}

	private ResourcePriceQpModel buildResourcePriceQpModel(ResourcePriceQp resourcePriceQp) {
		// TODO Auto-generated method stub
		return null;
	}

	private void buildResourcePriceQp(ResourcePriceQp resourcePriceQp, ResourcePriceQpModel resourcePriceQpModel) {
		// TODO Auto-generated method stub

	}

}
