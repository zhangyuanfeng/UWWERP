package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.Contract;
import com.bpt.entity.ResourceComponent;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.ContractModel;
import com.bpt.interfaces.api.model.ResourceComponentModel;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.PortService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.UserService;

@RestController
@RequestMapping(value = "/api/resourceComponent", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")

public class ResourceComponentController {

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
	private ResourceComponentService resourceComponentService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveResourceComponentModel(@RequestBody ResourceComponentModel resourceComponentModel) {
		// 省略对属性值的验证

		// 判断是否已经存在
		ResourceComponent resourceComponent = resourceComponentService.findByDatabaseNameAndDatabaseId(resourceComponentModel.getDatabaseName(),
				resourceComponentModel.getDatabaseId());
		if (resourceComponent == null) {
			resourceComponent = new ResourceComponent();
		}
		// 开始赋值
		buildResourceComponent(resourceComponent, resourceComponentModel);

		// save操作
		resourceComponent = resourceComponentService.save(resourceComponent);

		return new SaveResultMessage("1000", "Save ResourceComponent successfully!", resourceComponent.getId(),
				apiConfiguration.getCurrentDatabaseName());
	}

	

	public void sendResourceComponent(ResourceComponent resourceComponent) {
		// 转换成请求对象
		ResourceComponentModel resourceComponentModel = buildResourceComponentModel(resourceComponent);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":8080/erp/api/resourceComponent/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, resourceComponentModel, SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: ResourceComponent Send Exception");
		}

		// 调用成功
		resourceComponent.setDatabaseName(saveResultMessage.getDatabaseName());
		resourceComponent.setDatabaseId(saveResultMessage.getDatabaseId());
		resourceComponentService.save(resourceComponent);
	}
	
	private ResourceComponentModel buildResourceComponentModel(ResourceComponent resourceComponent) {
		// TODO Auto-generated method stub
		return null;
	}



	private void buildResourceComponent(ResourceComponent resourceComponent,
			ResourceComponentModel resourceComponentModel) {
		// TODO Auto-generated method stub
		
	}
}
