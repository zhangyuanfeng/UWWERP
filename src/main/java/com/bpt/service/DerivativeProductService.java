package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Company;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.repository.DerivativeProductRepository;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;

@Service
public class DerivativeProductService {

	@Autowired
	private ItemService itemService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private CompanyService companyService;

	@Autowired
	private DerivativeProductRepository derivativeProductRepository;

	public DerivativeProduct findById(int id) {
		return derivativeProductRepository.findById(id);
	}

	public DerivativeProduct findByCode(String productCode) {
		if (StringUtils.isEmpty(productCode)) {
			return null;
		}

		return derivativeProductRepository.findByCode(productCode);
	}

	public DerivativeProduct findByDateAndFutureGroup(String date, Integer futureGroup) {
		if (StringUtils.isTrimEmpty(date) || futureGroup == null) {
			return null;
		}

		if (!date.matches("^\\d{2}((0[1-9])|(1[012]))$")) {
			return null;
		}

		List<DerivativeProduct> list = derivativeProductRepository.findByDateAndFutureGroup(date, futureGroup);

		if (ObjectUtils.isEmpty(list)) {
			return null;
		}

		return list.get(0);
	}

	public DerivativeProduct save(DerivativeProduct derivativeProduct) {
		return derivativeProductRepository.save(derivativeProduct);
	}

	public List<DerivativeProduct> save(List<DerivativeProduct> derivativeProductList) {
		return (List<DerivativeProduct>) derivativeProductRepository.save(derivativeProductList);
	}

	public void delete(DerivativeProduct derivativeProduct) {
		derivativeProductRepository.delete(derivativeProduct);
	}

	public List<DerivativeProduct> findAll() {
		return derivativeProductRepository.findAll();
	}

	public List<DerivativeProduct> findByProductTypeId(Integer productType) {
		return derivativeProductRepository.findByProductTypeId(productType);
	}
	
	public List<DerivativeProduct> findByFutureGroup(Integer futureGroup) {
		return derivativeProductRepository.findByFutureGroup(futureGroup);
	}

	/**
	 * 生成期货商品
	 */
	@Transactional
	public void buildDerivativeProduct(Date date) {
		List<DerivativeProductModel> derivativeProductModels = new ArrayList<>();

		// 上海期货交易所
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "铜", "cu", 5));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "铝", "al", 5));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "锌", "zn", 5));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "铅", "pb", 5));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "镍", "ni", 1));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "锡", "sn", 1));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "黄金", "au", 1000));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "白银", "ag", 15));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "螺纹", "rb", 10));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "线材", "wr", 10));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "热卷", "hc", 10));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "燃料油", "fu", 50));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "石油沥青", "bu", 10));
		derivativeProductModels.add(new DerivativeProductModel("SHFE", "橡胶", "ru", 10));

		// 大连商品交易所
		derivativeProductModels.add(new DerivativeProductModel("DCE", "玉米", "c", 10));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "玉米淀粉", "cs", 10));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "黄大豆1号", "a", 10));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "黄大豆2号", "b", 10));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "豆粕", "m", 10));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "豆油", "y", 10));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "棕榈油", "p", 10));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "鸡蛋", "jd", 5));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "纤维板", "fb", 500));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "胶合板", "bb", 500));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "聚乙烯", "l", 5));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "聚氯乙烯", "v", 5));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "聚丙烯", "pp", 5));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "焦炭", "j", 100));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "焦煤", "jm", 60));
		derivativeProductModels.add(new DerivativeProductModel("DCE", "铁矿", "i", 100));

		// 郑州商品交易所
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "普麦", "PM", 50));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "强麦", "WH", 20));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "早籼稻", "RI", 20));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "晚籼稻", "LR", 20));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "粳稻", "JR", 20));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "棉花", "CF", 5));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "油菜籽", "RS", 10));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "菜籽油", "OI", 10));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "菜籽粕", "RM", 10));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "白糖", "SR", 10));
		// derivativeProductModels.add(new DerivativeProductModel("CZCE", "棉纱", "", ));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "苹果", "AP",10 ));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "动煤", "ZC", 100));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "甲醇", "MA", 10));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "PTA", "TA", 5));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "玻璃", "FG", 20));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "硅铁", "SF", 5));
		derivativeProductModels.add(new DerivativeProductModel("CZCE", "锰硅", "SM", 5));

		SimpleDateFormat formater = new SimpleDateFormat("yyMM");

		ItemGroup itemGroup = itemGroupService.findByName("Future Group");
		for (DerivativeProductModel derivativeProductModel : derivativeProductModels) {
			// 处理item
			String productName = derivativeProductModel.getProductName();
			Item item = itemService.findByItemGroupAndName(itemGroup, productName);
			if (item == null) {
				item = new Item(itemGroup, productName, productName);
				item = itemService.save(item);
			}

			//
			Company company = companyService.findByCodeAndCompanyType(derivativeProductModel.getCompany(),ItemEnum.getInstance().COMPANY_TYPE_EXCHANGE.getItem());

			// 拼接code
			String productCode = derivativeProductModel.getProductCode();
			// 为每个品种生成下一年同月份的商品信息
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.YEAR, 1);
			// 郑商所producteCode取三位
			if (company.getCompanyCode().equals("CZCE")) {
				productCode += formater.format(calendar.getTime()).substring(1);
			} else {
				productCode += formater.format(calendar.getTime());
			}

			DerivativeProduct derivativeProduct = findByCode(productCode);
			if (derivativeProduct == null) {
				derivativeProduct = new DerivativeProduct();
				derivativeProduct.setProductCode(productCode);
				derivativeProduct.setProductName(productName + formater.format(calendar.getTime()));
				derivativeProduct.setExchangeId(company.getId());
				derivativeProduct.setCurrencyId(ItemEnum.getInstance().CURRENCY_TYPE_CNY.getId());
				derivativeProduct.setLotVolume(derivativeProductModel.getLotVolume());
				derivativeProduct.setFutureGroup(item.getId());
				derivativeProduct.setProductTypeId(ItemEnum.getInstance().DERIVATIVE_PRODUCT_TYPE.getId());
				save(derivativeProduct);
			}

		}
	}

	class DerivativeProductModel {

		// 品种名称
		private String productName;
		// 品种编码
		private String productCode;
		// 公司代码
		private String company;
		// 交易单位量
		private Integer lotVolume;

		public DerivativeProductModel(String company, String productName, String productCode, Integer lotVolume) {
			super();
			this.productName = productName;
			this.productCode = productCode;
			this.company = company;
			this.lotVolume = lotVolume;
		}

		public String getProductName() {
			return productName;
		}

		public void setProductName(String productName) {
			this.productName = productName;
		}

		public String getProductCode() {
			return productCode;
		}

		public void setProductCode(String productCode) {
			this.productCode = productCode;
		}

		public String getCompany() {
			return company;
		}

		public void setCompany(String company) {
			this.company = company;
		}

		public Integer getLotVolume() {
			return lotVolume;
		}

		public void setLotVolume(Integer lotVolume) {
			this.lotVolume = lotVolume;
		}

	}
}
