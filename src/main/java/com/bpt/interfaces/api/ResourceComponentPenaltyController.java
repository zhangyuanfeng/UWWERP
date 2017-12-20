package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Contract;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractModel;
import com.bpt.interfaces.api.model.ResourceComponentPenaltyModel;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.PortService;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/resourceComponentPenalty", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class ResourceComponentPenaltyController {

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
	private ResourceComponentPenaltyService resourceComponentPenaltyService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveContractModel(
			@RequestBody ResourceComponentPenaltyModel resourceComponentPenaltyModel) {
		// 省略对属性值的验证

		// 判断是否已经存在
		ResourceComponentPenalty resourceComponentPenalty = resourceComponentPenaltyService
				.findByDatabaseNameAndDatabaseId(resourceComponentPenaltyModel.getDatabaseName(),
						resourceComponentPenaltyModel.getDatabaseId());
		if (resourceComponentPenalty == null) {
			resourceComponentPenalty = new ResourceComponentPenalty();
		}
		// 开始赋值
		buildResourceComponentPenalty(resourceComponentPenalty, resourceComponentPenaltyModel);

		// save操作
		resourceComponentPenalty = resourceComponentPenaltyService.save(resourceComponentPenalty);

		return new SaveResultMessage("1000", "Save ResourceComponentPenalty successfully!",
				resourceComponentPenalty.getId(), apiConfiguration.getCurrentDatabaseName());
	}

	public void sendResourceComponentPenalty(ResourceComponentPenalty resourceComponentPenalty) {
		// 转换成请求对象
		ResourceComponentPenaltyModel resourceComponentPenaltyModel = buildResourceComponentPenaltyModel(
				resourceComponentPenalty);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":8080/erp/api/resourceComponentPenalty/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, resourceComponentPenaltyModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ResourceComponentPenaltyModel Send Exception");
		}

		// 调用成功
		resourceComponentPenalty.setDatabaseName(saveResultMessage.getDatabaseName());
		resourceComponentPenalty.setDatabaseId(saveResultMessage.getDatabaseId());
		resourceComponentPenaltyService.save(resourceComponentPenalty);
	}

	private ResourceComponentPenaltyModel buildResourceComponentPenaltyModel(
			ResourceComponentPenalty resourceComponentPenalty) {
		// TODO Auto-generated method stub
		return null;
	}

	private void buildResourceComponentPenalty(ResourceComponentPenalty resourceComponentPenalty,
			ResourceComponentPenaltyModel resourceComponentPenaltyModel) {
		// TODO Auto-generated method stub

	}
}
