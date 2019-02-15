package com.bpt.ui.view.report.Resource;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ReportComment;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.TradeRecord;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportCommentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.TradeRecordService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditRMBSellWindows extends Window{
	
	@Autowired
	private ReportCommentService reportCommentService;
	
	@Autowired
	private TradeRecordService tradeRecordService;
	
	@Autowired
	private ContractresourceService contractresourceService;
	
	@Autowired
	private ResourceComponentService resourceCompentService;
	
	//Buyer Name
	private TextField keyCommentValue;
	
	//Price
	private TextField keyValueValue;
	
	//Amount
	private TextField keyAmountValue;
	
	//Date
	private DateField keyDateValue;
	
	private ReportComment reportComment;
	
	@PostConstruct
	private void init() {
		initUI();
	}
	
	private void initUI() {
		center();
		setModal(true);
		setCaption("Sell Record");
		
		// 主布局panel
		Panel panel = new Panel();
		setContent(panel);
		
		// 垂直布局放在Panel中
		VerticalLayout main = new VerticalLayout();
		main.setWidth("500px");
		
		panel.setContent(main);
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 4);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		main.addComponent(gridLayout);
		
		Label keyComment = new Label("Buyer Name:");
		keyComment.addStyleName("erp-control-label");
		gridLayout.addComponent(keyComment,0,0);
		keyCommentValue = new TextField();
		keyCommentValue.addStyleName("erp-form-control");
		keyCommentValue.setRequiredError("Buyer Name can not be null.");
		gridLayout.addComponent(keyCommentValue,1,0);
		
		Label keyDate = new Label("Trade Date:");
		keyDate.addStyleName("erp-control-label");
		gridLayout.addComponent(keyDate,0,1);
		keyDateValue = new DateField();
		keyDateValue.addStyleName("erp-form-control");
		keyDateValue.setRequiredError("Trade Date not be null.");
		keyDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(keyDateValue,1,1);
		
		Label keyValue = new Label("Price:");
		keyValue.addStyleName("erp-control-label");
		gridLayout.addComponent(keyValue,0,2);
		keyValueValue = new TextField();
		keyValueValue.addStyleName("erp-form-control");
		keyValueValue.setRequired(true);
		keyValueValue.setRequiredError("Price can not be null.");
		keyValueValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"The Price is a BigDecimal and has 1-2 decimal places."));
		gridLayout.addComponent(keyValueValue,1,2);
		
		Label keyAmount = new Label("Amount:");
		keyAmount.addStyleName("erp-control-label");
		gridLayout.addComponent(keyAmount,0,3);
		keyAmountValue = new TextField();
		keyAmountValue.addStyleName("erp-form-control");
		keyAmountValue.setRequired(true);
		keyAmountValue.setRequiredError("Amount can not be null.");
		keyAmountValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Amount is a BigDecimal and has 1-3 decimal places."));
		gridLayout.addComponent(keyAmountValue,1,3);
		
		VerticalLayout btnLayout = new VerticalLayout();

		Button btnAdd = new Button("Add TradeRecord");
		btnAdd.setWidth("100px");
		btnAdd.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(btnAdd);
		btnLayout.setComponentAlignment(btnAdd, Alignment.MIDDLE_CENTER);
		btnAdd.addStyleName("crm-btn crm-dark");
		btnAdd.addClickListener(e -> {
			sendToTrade();
		});
		
		btnLayout.setWidth("100%");
		Button btnClose = new Button(StringConstants.SAVE);
		btnClose.setWidth("100px");
		btnClose.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(btnClose);
		btnLayout.setComponentAlignment(btnClose, Alignment.MIDDLE_CENTER);
		btnClose.addStyleName("crm-btn crm-dark");
		btnClose.addClickListener(e -> {
			save();
			close();
		});
		main.addComponents(btnLayout);
		
	}
	
	public void initData(ReportComment reportComment){
		this.reportComment = reportComment;
		
		if(reportComment.getKeyComment()!=null){
			keyCommentValue.setValue(reportComment.getKeyComment());
		}
		
		if(reportComment.getKeyDate()!=null){
			keyDateValue.setValue(reportComment.getKeyDate());
		}
		
		if(reportComment.getKeyVaule()!=null){
			DecimalFormat sf = new DecimalFormat("##.##");
			keyValueValue.setValue(sf.format(reportComment.getKeyVaule()));
		}
		
		if(reportComment.getKeyAmount()!=null){
			DecimalFormat sf = new DecimalFormat("##.###");
			keyAmountValue.setValue(sf.format(reportComment.getKeyAmount()));
		}
	}
	
	private void sendToTrade(){
		if (reportComment.getKeyDate()==null) {
			//提示交易日期必填
			NotificationUtil.error("Trade Date cannot be null");
			return;
		}
		
		Contractresource cr = contractresourceService.findById(new Integer(reportComment.getKeyName()));
		
		if(cr == null){
			//提示找不到资源
			NotificationUtil.error("Resource cannot be null");
			return;
		}
		
		TradeRecord tradeRecord = new TradeRecord();
		tradeRecord.setTradeType(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem());
		tradeRecord.setCommodityId(cr.getCommodityId());
		tradeRecord.setTradeDate(reportComment.getKeyDate());
		tradeRecord.setPrice(new BigDecimal(keyValueValue.getValue()));
		tradeRecord.setQty(keyAmountValue.getValue());
		tradeRecord.setComment(keyCommentValue.getValue());
		
		PriceIndex priceIndex = new PriceIndex();
		priceIndex.setId(ItemConstants.PRICE_INDEX_FE);
		List<ResourceComponent> feComponets = resourceCompentService.findByContractresourceAndPriceIndex(cr, priceIndex);
		for(ResourceComponent componet:feComponets){
			if(componet.getComponentValueStage().contains("Load")){
				tradeRecord.setFe(componet.getValue().toString());
				break;
			}
		}
		
		tradeRecordService.save(tradeRecord);
		
	}
	
	private void save(){
		try{		
			keyValueValue.validate();			
			keyAmountValue.validate();
		} catch (InvalidValueException invalidValueException) {
			NotificationUtil.show(invalidValueException.getMessage());
			return;
		}
		
		reportComment.setKeyComment(keyCommentValue.getValue());
		reportComment.setKeyDate(keyDateValue.getValue());
		reportComment.setKeyVaule(new BigDecimal(keyValueValue.getValue()));
		reportComment.setKeyAmount(new BigDecimal(keyAmountValue.getValue()));
		
		reportCommentService.save(reportComment);
	}
}
