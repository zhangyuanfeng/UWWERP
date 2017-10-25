package com.bpt.ui.view.excel.rmbUSD;

import java.math.BigDecimal;

import javax.persistence.Column;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.RMBUSD;
import com.bpt.service.RMBUSDSearchService;
import com.bpt.service.RMBUSDService;
import com.bpt.service.TsiSwapSearchService;
import com.bpt.ui.component.BigDecimalField;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class RMBUSDEditView extends Window {

	private RMBUSD rmbUSD;
	
	private RMBUSDService rmbUSDService;
	private RMBUSDSearchService rmbUSDSearchService;
	
	private DateField dateValue;
	private BigDecimalField buyingRateValue;
	private BigDecimalField sellingRateValue;
	private BigDecimalField middleRateValue;
	private BigDecimalField safeMiddleRateValue;
	
	private Button save;
	private ConfirmButton submit;
	private Button cancel;
	
	public RMBUSDEditView(@Autowired ApplicationContext context) {
		super();
		
		rmbUSDService = context.getBean(RMBUSDService.class);
		rmbUSDSearchService = context.getBean(RMBUSDSearchService.class);
		
		initUI();
		initEvent();
	}
	
	private void initUI() {
		center();
		setCaption("Edit RMB-USD Value");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setHeight("290px");
		
		GridLayout gridLayout = buildGridLayout();
		mainLayout.addComponent(gridLayout);
		
		HorizontalLayout operationLayout = new HorizontalLayout();
		mainLayout.addComponent(operationLayout);
		operationLayout.addStyleName("erp-pb-20");
		mainLayout.setComponentAlignment(operationLayout, Alignment.MIDDLE_CENTER);
		
		save = new Button(StringConstants.SUBMIT);
		operationLayout.addComponent(save);
		save.addStyleName("erp-btn erp-secondary erp-mr-5");
		
		submit = new ConfirmButton(StringConstants.SUBMIT, StringConstants.CONFIRM_INFO);
		operationLayout.addComponent(submit);
		submit.addStyleName("erp-btn erp-secondary erp-mr-5");
		
		cancel = new Button(StringConstants.CANCEL);
		operationLayout.addComponent(cancel);
		cancel.addStyleName("erp-btn erp-primary");
		
		setContent(mainLayout);
		setModal(true);
	}
	
	private GridLayout buildGridLayout() {
		Label dateLabel = new Label("Date");
		dateValue = new DateField();
		dateValue.setDateFormat("yyyy-MM-dd");
		
		Label buyingRateLabel = new Label("Buying Rate");
		buyingRateValue = new BigDecimalField();
		buyingRateValue.setRequired(true);
		buyingRateValue.setRequiredError("Buying Rate can not be null.");
		
		Label sellingRateLabel = new Label("Selling Rate");
		sellingRateValue = new BigDecimalField();
		sellingRateValue.setRequired(true);
		sellingRateValue.setRequiredError("Selling Rate can not be null.");
		
		Label middleRateLabel = new Label("Middle Rate");
		middleRateValue = new BigDecimalField();
		middleRateValue.setRequired(true);
		middleRateValue.setRequiredError("Middle Rate can not be null.");
		
		Label safeMiddleRateLabel = new Label("SAFE Middle Rate");
		safeMiddleRateValue = new BigDecimalField();
		safeMiddleRateValue.setRequired(true);
		safeMiddleRateValue.setRequiredError("SAFE Middle Rate can not be null.");
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 5);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(dateLabel, 0, 0);
		gridLayout.addComponent(dateValue, 1, 0);
		gridLayout.addComponent(buyingRateLabel, 0, 1);
		gridLayout.addComponent(buyingRateValue, 1, 1);
		gridLayout.addComponent(sellingRateLabel, 0, 2);
		gridLayout.addComponent(sellingRateValue, 1, 2);
		gridLayout.addComponent(middleRateLabel, 0, 3);
		gridLayout.addComponent(middleRateValue, 1, 3);
		gridLayout.addComponent(safeMiddleRateLabel, 0, 4);
		gridLayout.addComponent(safeMiddleRateValue, 1, 4);
		
		return gridLayout;
	}

	private void initEvent() {
		buyingRateValue.addValueChangeListener(e->{
			if (!StringUtils.isTrimEmpty(buyingRateValue.getValue()) 
					&& !StringUtils.isTrimEmpty(sellingRateValue.getValue())) {
				BigDecimal middleRate = buyingRateValue.getBigDecimalValue().add(sellingRateValue.getBigDecimalValue())
						.divide(new BigDecimal(2), 2, BigDecimal.ROUND_UP);
				
				middleRateValue.setBigDecimalValue(NumberUtils.toString(middleRate,2,false));
			}
		});
		
		sellingRateValue.addValueChangeListener(e->{
			if (!StringUtils.isTrimEmpty(buyingRateValue.getValue()) 
					&& !StringUtils.isTrimEmpty(sellingRateValue.getValue())) {
				BigDecimal middleRate = buyingRateValue.getBigDecimalValue().add(sellingRateValue.getBigDecimalValue())
						.divide(new BigDecimal(2), 2, BigDecimal.ROUND_UP);
				
				middleRateValue.setBigDecimalValue(NumberUtils.toString(middleRate,2,false));
			}
		});
		
		save.addClickListener(e -> {
			
			save.setEnabled(false);
			
			if (!checkValue()) {
				save.setEnabled(true);
				
				return;
			}
			
			rmbUSD.setDate(dateValue.getValue());
			
			rmbUSD.setBuyingRate(buyingRateValue.getBigDecimalValue());
			rmbUSD.setSellingRate(sellingRateValue.getBigDecimalValue());
			rmbUSD.setMiddleRate(middleRateValue.getBigDecimalValue());
			rmbUSD.setSafeMiddleRate(safeMiddleRateValue.getBigDecimalValue());
			
			rmbUSDService.save(rmbUSD);
			
			commitAfter();
		});
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (!checkValue()) {
				submit.setEnabled(true);
				
				return;
			}
			
			rmbUSD.setBuyingRate(buyingRateValue.getBigDecimalValue());
			rmbUSD.setSellingRate(sellingRateValue.getBigDecimalValue());
			rmbUSD.setMiddleRate(middleRateValue.getBigDecimalValue());
			rmbUSD.setSafeMiddleRate(safeMiddleRateValue.getBigDecimalValue());
			
			rmbUSDService.save(rmbUSD);
			
			commitAfter();
		});
		
		cancel.addClickListener(e -> {
			commitAfter();
		});
	}
	
	private Boolean checkValue() {
		if (dateValue.getValue() == null) {
			NotificationUtil.error("Date can not be null.");
			return false;
		}
		
		if (StringUtils.isTrimEmpty(buyingRateValue.getValue())) {
			NotificationUtil.error("Buying Rate can not be null.");
			return false;
		}
		
		if (buyingRateValue.getBigDecimalValue().compareTo(new BigDecimal(0)) == 0) {
			NotificationUtil.error("Buying Rate is not equal to 0.");
			return false;
		}
		
		if (StringUtils.isTrimEmpty(sellingRateValue.getValue())) {
			NotificationUtil.error("Selling Rate can not be null.");
			return false;
		}
		
		if (sellingRateValue.getBigDecimalValue().compareTo(new BigDecimal(0)) == 0) {
			NotificationUtil.error("Selling Rate is not equal to 0.");
			return false;
		}
		
		if (StringUtils.isTrimEmpty(middleRateValue.getValue())) {
			NotificationUtil.error("Middle Rate can not be null.");
			return false;
		}
		
		if (middleRateValue.getBigDecimalValue().compareTo(new BigDecimal(0)) == 0) {
			NotificationUtil.error("Middle Rate is not equal to 0.");
			return false;
		}
		
		if (StringUtils.isTrimEmpty(safeMiddleRateValue.getValue())) {
			NotificationUtil.error("SAFE Middle Rate can not be null.");
			return false;
		}
		
		if (safeMiddleRateValue.getBigDecimalValue().compareTo(new BigDecimal(0)) == 0) {
			NotificationUtil.error("SAFE Middle Rate is not equal to 0.");
			return false;
		}
		
		return true;
	}
	
	public void initData(RMBUSD rmbUSD) {
		if (rmbUSD == null)
			rmbUSD = new RMBUSD();
		
		this.rmbUSD = rmbUSD;
		
		if (rmbUSD.getDate() != null)
			dateValue.setValue(rmbUSD.getDate());
		
		dateValue.setEnabled(rmbUSD.getId() == null);
		
		if (rmbUSD.getBuyingRate() != null)
			buyingRateValue.setValue(NumberUtils.toString(rmbUSD.getBuyingRate(),2,false));
		
		if (rmbUSD.getSellingRate() != null)
			sellingRateValue.setValue(NumberUtils.toString(rmbUSD.getSellingRate(),2,false));
		
		if (rmbUSD.getMiddleRate() != null)
			middleRateValue.setValue(NumberUtils.toString(rmbUSD.getMiddleRate(),2,false));
		
		middleRateValue.setEnabled(false);
		
		if (rmbUSD.getSafeMiddleRate() != null)
			safeMiddleRateValue.setValue(NumberUtils.toString(rmbUSD.getSafeMiddleRate(),2,false));
		
		save.setVisible(rmbUSD.getId() == null);
		submit.setVisible(rmbUSD.getId() != null);
	}
	
	private void commitAfter() {
		close();
		RMBUSDManageView view = (RMBUSDManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.updateRMBUSD();
	}
}
