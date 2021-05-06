package com.bpt.ui.view.finance.tr.search;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLPool;
import com.bpt.entity.Company;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.TrustReceipt;
import com.bpt.entity.User;
import com.bpt.service.BLPoolService;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.TrustReceiptService;
import com.bpt.ui.view.finance.blpool.BLPoolRequest;
import com.bpt.ui.view.finance.blpool.BLPoolResponse;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.ListSelect;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings({ "deprecation", "serial" })
@Component
@Scope("prototype")
public class TrustReceiptSettleWindow extends Window {

	private TrustReceiptResponse trustReceiptResponse;

	private Label settleAmountLabel;
	private DateField settleDateDateField;
	private OptionGroup  blselect;
	private BeanItemContainer<BLPoolResponse> blContainer;
	
	@Autowired
	private TrustReceiptService trustReceiptService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractresourceService contractResourceService;
	@Autowired
	private BillLadingService billLandService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private BLPoolService bLPoolService;
	
	private BLPoolRequest bLPoolRequest = new BLPoolRequest();

	public TrustReceiptSettleWindow(TrustReceiptResponse trustReceiptResponse) {

		this.trustReceiptResponse = trustReceiptResponse;
	}

	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	private void initData() {
		DecimalFormat decimalFormat = new DecimalFormat("###,###,##0.###");
		String settlingAmount = decimalFormat.format(trustReceiptResponse.getSettlingAmt());
		settleAmountLabel.setValue(settlingAmount);

		SimpleDateFormat dateFormater = new SimpleDateFormat("yyyy-MM-dd");
		try {
			settleDateDateField.setValue(dateFormater.parse(dateFormater.format(new Date())));
		} catch (Exception e) {
			settleDateDateField.setValue(null);
		}
			
		//按照发票号查找资源
		TrustReceipt tr = trustReceiptService.findById(trustReceiptResponse.getJobNo());
		ContractInvoice ci = tr.getContractInvoice();
		
		//按照资源号查找未结算的BL
		Contractresource resource = contractInvoiceService.findContractresourceByInvoice(ci);
		bLPoolRequest.setResourceRef(resource.getResourceRef());
		List<BLPoolResponse> bllist = bLPoolService.findReadyForCollectionBL(bLPoolRequest);
		blContainer.removeAllItems();		
		blContainer.addAll(bllist);
		// 设置标题
		List<BLPoolResponse> bllists = blContainer.getItemIds();
		for (BLPoolResponse bl : bllists) {
			String caption = bl.getbLRef()+" Qty:"+bl.getWeight();
			blselect.setItemCaption(bl, caption);
		}
	}

	private void initUI() {
		center();
		setModal(true);
		setCaption("Trust Receipt Settle");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setWidth("300px");
		setContent(mainLayout);

		// Settling Amount
		settleAmountLabel = new Label();
		settleAmountLabel.setCaption("Settling Amount");
		settleAmountLabel.setWidth("100%");
		mainLayout.addComponent(settleAmountLabel);
		mainLayout.setComponentAlignment(settleAmountLabel, Alignment.MIDDLE_CENTER);

		// Settle Date
		settleDateDateField = new DateField();
		settleDateDateField.setCaption("Settle Date");
		settleDateDateField.setWidth("100%");
		settleDateDateField.setResolution(Resolution.DAY);
		mainLayout.addComponent(settleDateDateField);
		mainLayout.setComponentAlignment(settleDateDateField, Alignment.MIDDLE_CENTER);

		blselect = new OptionGroup("Settle BL Selection");
		blselect.setWidth("100%");
		blselect.setMultiSelect(true);
		blContainer = new BeanItemContainer<BLPoolResponse>(BLPoolResponse.class);
		blselect.setContainerDataSource(blContainer);
		blselect.setItemCaptionMode(ItemCaptionMode.EXPLICIT);

		mainLayout.addComponent(blselect);
		mainLayout.setComponentAlignment(blselect, Alignment.MIDDLE_CENTER);
		
		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		mainLayout.addComponent(btnLayout);
		mainLayout.setComponentAlignment(btnLayout, Alignment.MIDDLE_CENTER);
		
		// Cancle
		Button cancleButton = new Button("No");
		cancleButton.setWidth("100%");
		cancleButton.addStyleName("erp-btn erp-dark");
		btnLayout.addComponent(cancleButton);
		cancleButton.addClickListener((e) -> {
			close();
		});

		// Yes
		Button settleButton = new Button("Yes");
		settleButton.setWidth("100%");
		settleButton.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(settleButton);
		settleButton.addClickListener((e) -> {
			settleButton.setEnabled(false);
			if (settleDateDateField.isEmpty()) {
				NotificationUtil.error("Please input the settle date.");
				settleButton.setEnabled(true);
				return;
			}

			updateStatus();

			close();
		});
	}

	// 更新状态
	private void updateStatus() {

		// settled, partial settled
		if (trustReceiptResponse.getStatusName().equals(StringConstants.Active)||trustReceiptResponse.getStatusName().equals(ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem().getName())) {
			trustReceiptResponse.setSettledAmt(trustReceiptResponse.getSettledAmt().add(trustReceiptResponse.getSettlingAmt()));
			Item status = ItemEnum.getInstance().TR_STATUS_ACTIVE.getItem();
			if (validate(trustReceiptResponse)) {
				if (trustReceiptResponse.getAmount().subtract(trustReceiptResponse.getSettledAmt()).compareTo(new BigDecimal("0.01")) < 0) {
					status = ItemEnum.getInstance().TR_STATUS_SETTLED.getItem();
				}else {
					if(trustReceiptResponse.getSettledAmt().compareTo(new BigDecimal("0"))>0) {
						status = ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem();
					}
				}
				trustReceiptResponse.setStatusName(status.getName());
				TrustReceipt tr = trustReceiptService.findById(trustReceiptResponse.getJobNo());
				tr.setSettledAmt(trustReceiptResponse.getSettledAmt());
				tr.setStatus(status);
				tr.setSettleDate(settleDateDateField.getValue());
				tr.setUpdateDate(new Date());
				trustReceiptService.save(tr);
				
				Item blstatus = ItemEnum.getInstance().BL_READY_FOR_COLLECTION.getItem();
				
				List<BLPool> bLPools = new ArrayList<>();		
				
				Set<BLPoolResponse> blList = (Set<BLPoolResponse>) blselect.getValue();
				
				for(BLPoolResponse bl:blList){
					BLPool bLPool = new BLPool();
					Ladingbill ladingbill = new Ladingbill();
					ladingbill.setId(bl.getbLId());
					bLPool.setLadingbill(ladingbill);
		
					bLPool.setStatus(blstatus);
					bLPool.setCreateDate(new Date());
					bLPool.setOperator(getCurrentUser());
					bLPool.setLc(tr.getLetterOfCredit());
					bLPools.add(bLPool);
				}
				bLPoolService.save(bLPools);
				
			} else {
				NotificationUtil.errorRedCenter("Settling Amount More Than Remaining Amount");
			}
		}
	}
	
	// 获取当前用户
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}


	private boolean validate(TrustReceiptResponse trustReceiptResponse) {
		boolean valid = false;

		// settled cannot be greater that amount
		if (trustReceiptResponse.getSettledAmt().compareTo(trustReceiptResponse.getAmount()) <= 0) {
			valid = true;
		}

		return valid;
	}
}
