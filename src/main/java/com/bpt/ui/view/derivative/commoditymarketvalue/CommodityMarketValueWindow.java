package com.bpt.ui.view.derivative.commoditymarketvalue;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.service.CommodityMarketValueService;
import com.bpt.service.CommodityService;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;

@Component
@Scope("prototype")
public class CommodityMarketValueWindow extends Window {

	@Autowired
	private CommodityService commodityService;
	@Autowired
	private CommodityMarketValueService commodityMarketValueService;

	private CommodityMarketValue commodityMarketValue;

	private ComboBox commodityValue;
	private TextField priceFormuleValue;
	private TextField premiumValue;
	private TextField discountValue;
	private TextField lpDiscountValue;
	private TextField rmbValue;
	private ComboBox mainQPValue;
	private ComboBox lpQPValue;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		center();
		setModal(true);
		setCaption("Commodity Market Value Edit");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		setContent(mainLayout);

		GridLayout gridLayout = new GridLayout(2, 8);
		gridLayout.setSpacing(true);
		mainLayout.addComponent(gridLayout);
		mainLayout.setComponentAlignment(gridLayout, Alignment.MIDDLE_CENTER);

		// Commodity
		Label commodityLabel = new Label("Commodity");
		commodityLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(commodityLabel, 0, 0);

		BeanItemContainer<Commodity> commodityContainer = new BeanItemContainer<>(Commodity.class);
		commodityContainer.addAll(commodityService.findAll());

		commodityValue = new ComboBox();
		commodityValue.addStyleName("erp-form-control");
		commodityValue.setWidth("300px");
		commodityValue.setImmediate(true);
		commodityValue.setContainerDataSource(commodityContainer);
		commodityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityValue.setItemCaptionPropertyId("name");
		commodityValue.setEnabled(false);
		gridLayout.addComponent(commodityValue, 1, 0);

		// price formule
		Label priceFormuleLabel = new Label("Price Formule");
		priceFormuleLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(priceFormuleLabel, 0, 1);

		priceFormuleValue = new TextField();
		priceFormuleValue.addStyleName("erp-form-control");
		priceFormuleValue.setWidth("300px");
		gridLayout.addComponent(priceFormuleValue, 1, 1);

		// premium
		Label premiumLabel = new Label("Premium");
		premiumLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(premiumLabel, 0, 2);

		premiumValue = new TextField();
		premiumValue.addStyleName("erp-form-control");
		premiumValue.setWidth("300px");
		gridLayout.addComponent(premiumValue, 1, 2);

		// discount
		Label discountLabel = new Label("Discount");
		discountLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(discountLabel, 0, 3);

		discountValue = new TextField();
		discountValue.addStyleName("erp-form-control");
		discountValue.setWidth("300px");
		gridLayout.addComponent(discountValue, 1, 3);

		// lp discount
		Label lpDiscountLabel = new Label("LP Discount");
		lpDiscountLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(lpDiscountLabel, 0, 4);

		lpDiscountValue = new TextField();
		lpDiscountValue.addStyleName("erp-form-control");
		lpDiscountValue.setWidth("300px");
		gridLayout.addComponent(lpDiscountValue, 1, 4);

		// main qp
		Label mainQPLabel = new Label("Main QP");
		mainQPLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(mainQPLabel, 0, 5);

		List<String> qpType = new ArrayList<>();
		qpType.add("NOR月");
		qpType.add("(M+2)月");

		BeanItemContainer<String> mainQPContainer = new BeanItemContainer<>(String.class);
		mainQPContainer.addAll(qpType);
		mainQPValue = new ComboBox();
		mainQPValue.addStyleName("erp-form-control");
		mainQPValue.setImmediate(true);
		mainQPValue.setContainerDataSource(mainQPContainer);
		mainQPValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT_DEFAULTS_ID);
		mainQPValue.setWidth("300px");
		gridLayout.addComponent(mainQPValue, 1, 5);

		// lp qp
		Label lpQPLabel = new Label("LP QP");
		lpQPLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(lpQPLabel, 0, 6);

		BeanItemContainer<String> lpQPContainer = new BeanItemContainer<>(String.class);
		lpQPContainer.addAll(qpType);

		lpQPValue = new ComboBox();
		lpQPValue.addStyleName("erp-form-control");
		lpQPValue.setImmediate(true);
		lpQPValue.setContainerDataSource(lpQPContainer);
		lpQPValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT_DEFAULTS_ID);
		lpQPValue.addStyleName("erp-form-control");
		lpQPValue.setWidth("300px");
		gridLayout.addComponent(lpQPValue, 1, 6);
		
		// rmbValue
		Label rmbLabel = new Label("人民币市值");
		rmbLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(rmbLabel, 0, 7);

		rmbValue = new TextField();
		rmbValue.addStyleName("erp-form-control");
		rmbValue.setWidth("300px");
		rmbValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Quantity is a BigDecimal and has 1-3 decimal places."));
		gridLayout.addComponent(rmbValue, 1, 7);

		Button sumbitBtn = new Button(StringConstants.SUBMIT);
		sumbitBtn.setWidth("100%");
		sumbitBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(sumbitBtn);
		mainLayout.setComponentAlignment(sumbitBtn, Alignment.MIDDLE_CENTER);
		sumbitBtn.addClickListener((e) -> {
			if (commodityValue.getValue() == null) {
				NotificationUtil.error("Commmodity can not be null!");
				return;
			}

			if (priceFormuleValue.getValue().isEmpty()) {
				NotificationUtil.error("Price Formule can not be null!");
				return;
			}

			commodityMarketValue.setCommodityId(((Commodity) commodityValue.getValue()).getId());
			commodityMarketValue.setPriceFormule(priceFormuleValue.getValue());
			//
			if (premiumValue.getValue().isEmpty())
				commodityMarketValue.setPremium(new BigDecimal("0"));
			else
				commodityMarketValue.setPremium(new BigDecimal(premiumValue.getValue()));
			//
			if (discountValue.getValue().isEmpty())
				commodityMarketValue.setDiscount(null);
			else
				commodityMarketValue.setDiscount(new BigDecimal(discountValue.getValue()));
			//
			if (lpDiscountValue.getValue().isEmpty())
				commodityMarketValue.setLpDiscount(null);
			else
				commodityMarketValue.setLpDiscount(new BigDecimal(lpDiscountValue.getValue()));
			//
			if (mainQPValue.getValue() == null)
				commodityMarketValue.setMainQP(null);
			else
				commodityMarketValue.setMainQP(mainQPValue.getValue().toString());
			//
			if (lpQPValue.getValue() == null)
				commodityMarketValue.setLpQP(null);
			else
				commodityMarketValue.setLpQP(lpQPValue.getValue().toString());

			if(rmbValue.getValue() !=null)
				commodityMarketValue.setRmbPrice(new BigDecimal(rmbValue.getValue()));
			else
				commodityMarketValue.setRmbPrice(null);
			
			// save
			commodityMarketValueService.save(commodityMarketValue);
			NotificationUtil.success("Commodity Market Value save success!");
			close();
		});
	}

	public void initData(CommodityMarketValue commodityMarketValue) {
		this.commodityMarketValue = commodityMarketValue;

		commodityValue.setValue(commodityService.findById(commodityMarketValue.getCommodityId()));
		if (commodityMarketValue.getPriceFormule() != null)
			priceFormuleValue.setValue(commodityMarketValue.getPriceFormule());
		if (commodityMarketValue.getPremium() != null)
			premiumValue.setValue(commodityMarketValue.getPremium().toString());
		if (commodityMarketValue.getDiscount() != null)
			discountValue.setValue(commodityMarketValue.getDiscount().toString());
		if (commodityMarketValue.getLpDiscount() != null)
			lpDiscountValue.setValue(commodityMarketValue.getLpDiscount().toString());
		if(commodityMarketValue.getRmbPrice()!=null)
			rmbValue.setValue(commodityMarketValue.getRmbPrice().toString());

		mainQPValue.setValue(commodityMarketValue.getMainQP());
		lpQPValue.setValue(commodityMarketValue.getLpQP());

	}

}
