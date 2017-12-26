package com.bpt.interfaces.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.bpt.configuration.ApiConfiguration;
import com.bpt.entity.MarketElement;
import com.bpt.interfaces.api.message.SaveResultMessage;
import com.bpt.interfaces.api.model.MarketElementModel;
import com.bpt.service.MarketElementService;
import com.bpt.service.PriceIndexService;

@RestController
@RequestMapping(value = "/api/marketElement", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
public class MarketElementController {

	@Autowired
	private ApiConfiguration apiConfiguration;
	@Autowired
	private MarketElementService marketElementService;
	@Autowired
	private PriceIndexService priceIndexService;

	@RequestMapping(value = "/receive")
	public SaveResultMessage receiveMarketElementModel(@RequestBody MarketElementModel marketElementModel) {
		try {
			// 省略对属性值的验证

			MarketElement marketElement = new MarketElement();
			// 判断是否已经存在
			MarketElement entity = marketElementService.findByDatabaseNameAndDatabaseId(
					marketElementModel.getDatabaseName(), marketElementModel.getDatabaseId());
			if (entity != null) {
				marketElement.setId(entity.getId());
			}
			// 开始赋值
			buildMarketElement(marketElement, marketElementModel);

			// save操作
			marketElement = marketElementService.save(marketElement);

			return new SaveResultMessage("1000", "Receive MarketElement successfully!", marketElement.getId(),
					apiConfiguration.getCurrentDatabaseName());
		} catch (Exception e) {
			e.printStackTrace();
			return new SaveResultMessage("0000", "Receive MarketElement unsuccessfully!");
		}
	}

	public void sendMarketElement(MarketElement marketElement) {
		// 转换成请求对象
		MarketElementModel marketElementModel = buildMarketElementModel(marketElement);

		// 拼接URL
		String url = "http://" + apiConfiguration.getTargetDatabaseIP() + ":" + apiConfiguration.getTargetDatabasePort()
				+ "/erp/api/marketElement/receive";

		RestTemplate restTemplate = new RestTemplate();
		SaveResultMessage saveResultMessage = restTemplate.postForObject(url, marketElementModel,
				SaveResultMessage.class);

		if (!saveResultMessage.getCode().equals("1000")) {
			throw new RuntimeException("api: MarketElement Send Exception");
		}

		// 调用成功后更新数据，需要再查询一遍
		marketElement = marketElementService.findById(marketElement.getId());
		marketElement.setDatabaseName(saveResultMessage.getDatabaseName());
		marketElement.setDatabaseId(saveResultMessage.getDatabaseId());
		marketElementService.save(marketElement);
	}

	private MarketElementModel buildMarketElementModel(MarketElement marketElement) {
		MarketElementModel marketElementModel = new MarketElementModel();

		marketElementModel.setDatabaseId(marketElement.getId());
		marketElementModel.setDatabaseName(apiConfiguration.getCurrentDatabaseName());
		if (marketElement.getElement() != null)
			marketElementModel.setElementId(marketElement.getElement().getId());
		marketElementModel.setValue(marketElement.getValue());
		marketElementModel.setDate(marketElement.getDate());

		return marketElementModel;
	}

	private void buildMarketElement(MarketElement marketElement, MarketElementModel marketElementModel) {
		marketElement.setDatabaseId(marketElementModel.getDatabaseId());
		marketElement.setDatabaseName(marketElementModel.getDatabaseName());
		if (marketElementModel.getElementId() != null)
			marketElement.setElement(priceIndexService.findById(marketElementModel.getElementId()));
		marketElement.setValue(marketElementModel.getValue());
		marketElement.setDate(marketElementModel.getDate());
	}

}
