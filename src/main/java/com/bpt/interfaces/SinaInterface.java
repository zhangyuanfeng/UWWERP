package com.bpt.interfaces;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.service.DerivativeProductPriceService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.ScheduleService;
import com.constant.ItemEnum;

/**
 * 新浪接口，用来获取新浪的期货信息
 * 
 * @author 宋永
 */

@Component
public class SinaInterface {

	/**
	 * 新浪接口地址,具体界面可参考http://finance.sina.com.cn/futures/quotes/M0.shtml
	 */
	private static final String URL = "http://hq.sinajs.cn/list=";

	@Autowired
	private DerivativeProductService derivativeProductService;
	@Autowired
	private DerivativeProductPriceService derivativeProductPriceService;
	
	private final Logger logger = LoggerFactory.getLogger(ScheduleService.class);

	// 数据同步逻辑
	public void synchronousData() {

		// 获取需要同步的商品，并不一定所有商品都需要同步。
		List<DerivativeProduct> derivativeProducts = derivativeProductService.findByProductTypeId(ItemEnum.getInstance().DERIVATIVE_PRODUCT_TYPE.getId());
		
		if (derivativeProducts.size() == 0) {
			return;
		}

		// 通过新浪获取商品的价格信息,这里利用DerivativeProduct中的Code
		List<DerivativeProductPrice> derivativeProductPrices = getDerivativeProductPriceFromSina(derivativeProducts);
		if (derivativeProductPrices.size() == 0) {
			return;
		}

		// 保存商品信息
		derivativeProductPriceService.save(derivativeProductPrices);
		
		logger.info("Sina api");
	}

	private List<DerivativeProductPrice> getDerivativeProductPriceFromSina(List<DerivativeProduct> derivativeProducts) {
		List<DerivativeProductPrice> derivativeProductPrices = new ArrayList<>();

		// 用于存放过滤后的商品信息
		List<String> productCodes = new ArrayList<>();
		List<DerivativeProduct> map = new ArrayList<>();

		for (DerivativeProduct derivativeProduct : derivativeProducts) {
			String productCode = derivativeProduct.getProductCode();
			if(derivativeProduct.getExchangeId()==1188){
				productCode = productCode.substring(0, productCode.length()-3)+"1"+productCode.substring(productCode.length()-3);
			}
			
			// 如果商品的编号为空则跳过
			if (productCode == null || productCode.isEmpty()) {
				continue;
			}

			// 接口中的商品编码是大写字符
			productCodes.add(productCode.toUpperCase());
			map.add(derivativeProduct);
		}

		if (productCodes.size() == 0) {
			return derivativeProductPrices;
		}

		// 请求，这里会使用Get请求
		RestTemplate restTemplate = new RestTemplate();

		// 请求消息头
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.parseMediaType("application/json; charset=UTF-8"));
		headers.add("Accept", MediaType.APPLICATION_JSON.toString());

		// 构造URL
		String productCodesString = productCodes.toString();
		
		// 取出中括号中间的数据
		String url = URL + productCodesString.substring(1, productCodesString.length() - 1).replaceAll(" ", "");

		// 发送Get请求，并获取返回结果
		String response = restTemplate.getForObject(url, String.class);

		// 下面是对结果进行解析
		String[] results = response.split(";");
		for (int i = 0; i < results.length - 1; i++) {
			String result = results[i];

			ProductInfo productInfo = getProductInfo(map.get(i), result);
			//
			if (productInfo == null) {
				continue;
			}

			DerivativeProductPrice derivativeProductPrice = new DerivativeProductPrice();
			derivativeProductPrice.setClosePrice(productInfo.getClosePrice());
			derivativeProductPrice.setSettlementPrice(productInfo.getSettlementPrice());
			derivativeProductPrice.setProduct(productInfo.getDerivativeProduct());
			derivativeProductPrice.setTradeDate(productInfo.getTradeDate());
			derivativeProductPrices.add(derivativeProductPrice);
		}

		return derivativeProductPrices;
	}

	private ProductInfo getProductInfo(DerivativeProduct derivativeProduct, String result) {
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

		ProductInfo productInfo = new ProductInfo();

		Pattern productCodePattern = Pattern.compile("hq_str_[A-Za-z0-9_]+=");
		Matcher productCodeMatcher = productCodePattern.matcher(result);
		while (productCodeMatcher.find()) {
			String value = productCodeMatcher.group(0).replace("hq_str_", "").replace("=", "");
			// 这个地方应该是对应的
			
			String productCode = derivativeProduct.getProductCode();
			if(derivativeProduct.getExchangeId()==1188){
				productCode = productCode.substring(0, productCode.length()-3)+"1"+productCode.substring(productCode.length()-3);
			}
			
			if (productCode.equalsIgnoreCase(value)) {
				productInfo.setDerivativeProduct(derivativeProduct);
				break;
			}
		}
		if (productInfo.getDerivativeProduct() == null) {
			return null;
		}

		Pattern varPattern = Pattern.compile("\"[A-Za-z0-9_\u0391-\uFFE5,-.]+\"");
		Matcher varMatcher = varPattern.matcher(result);
		while (varMatcher.find()) {
			String value = varMatcher.group(0).trim().replaceAll("\"", "");
			// 部分商品查询到的值为空
			if (value.equals("")) {
				break;
			}

			// 0:名称；1：不明数字；2：开盘价；3：最高价；4：最低价；5：昨日收盘价；6：买价；7：卖价；8：最新价（收盘价）；9：结算价；
			// 10：昨日结算价；11：买量；12：卖量；13：持仓量；14成交量;15:商品交易所简称；16；品种名称简称；17：日期
			List<String> vars = Arrays.asList(value.split(","));
			productInfo.setClosePrice(new BigDecimal(vars.get(8)));
			productInfo.setSettlementPrice(new BigDecimal(vars.get(9)));
			try {
				productInfo.setTradeDate(format.parse(vars.get(17)));
			} catch (ParseException e) {
				e.printStackTrace();
			}
			break;
		}

		if (productInfo.getTradeDate() == null || productInfo.getClosePrice() == null
				|| productInfo.getDerivativeProduct() == null) {
			return null;
		}

		return productInfo;
	}

	class ProductInfo {

		private DerivativeProduct derivativeProduct;
		private BigDecimal closePrice;
		private BigDecimal settlementPrice;
		private Date tradeDate;

		public DerivativeProduct getDerivativeProduct() {
			return derivativeProduct;
		}

		public void setDerivativeProduct(DerivativeProduct derivativeProduct) {
			this.derivativeProduct = derivativeProduct;
		}

		public BigDecimal getClosePrice() {
			return closePrice;
		}

		public void setClosePrice(BigDecimal closePrice) {
			this.closePrice = closePrice;
		}

		public BigDecimal getSettlementPrice() {
			return settlementPrice;
		}

		public void setSettlementPrice(BigDecimal settlementPrice) {
			this.settlementPrice = settlementPrice;
		}

		public Date getTradeDate() {
			return tradeDate;
		}

		public void setTradeDate(Date tradeDate) {
			this.tradeDate = tradeDate;
		}

	}
}
