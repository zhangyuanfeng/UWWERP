package com.bpt.ui.view.finance.tr.search;

import java.math.BigDecimal;
import java.util.Date;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.TrustReceipt;
import com.bpt.service.ItemService;
import com.bpt.service.TrustReceiptService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ReverseWindow extends Window {
	@Autowired
	private TrustReceiptService trustReceiptService;
	@Autowired
	private ItemService itemService;
	private TrustReceiptResponse trustReceiptResponse;
	private TextField reverseAmountTextField;

	public ReverseWindow(TrustReceiptResponse trustReceiptResponse) {
		this.trustReceiptResponse = trustReceiptResponse;
	}

	@PostConstruct
	private void init() {
		setCaption("Reverse Window");
		setModal(true);
		center();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("300px");
		setContent(mainLayout);

		reverseAmountTextField = new TextField();
		reverseAmountTextField.setWidth("100%");
		reverseAmountTextField.setCaption("Reverse Amount");
		mainLayout.addComponent(reverseAmountTextField);

		Button sumbmitButton = new Button("Submit");
		sumbmitButton.setWidth("100%");
		sumbmitButton.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(sumbmitButton);
		mainLayout.setComponentAlignment(sumbmitButton, Alignment.MIDDLE_CENTER);
		sumbmitButton.addClickListener((e) -> {
			sumbmitButton.setEnabled(false);
			if (reverseAmountTextField.getValue().trim().isEmpty()) {
				NotificationUtil.error("Please input the amount.");
				reverseAmountTextField.focus();
				sumbmitButton.setEnabled(true);
				return;
			}
			updateData();
			close();
		});
	}

	private void updateData() {
		BigDecimal reverseAmount = new BigDecimal(reverseAmountTextField.getValue().trim());
		if (trustReceiptResponse.getStatusName().equals(StringConstants.Settled)||trustReceiptResponse.getStatusName().equals(ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem().getName())) {
			trustReceiptResponse.setSettledAmt(trustReceiptResponse.getSettledAmt().subtract(reverseAmount));

			if (validate(trustReceiptResponse)) {
				TrustReceipt tr = trustReceiptService.findById(trustReceiptResponse.getJobNo());
				tr.setSettledAmt(trustReceiptResponse.getSettledAmt());
				if(trustReceiptResponse.getSettledAmt().compareTo(trustReceiptResponse.getAmount()) == 0){
					tr.setStatus(
						itemService.findByItemName(StringConstants.Active, ItemConstants.GROUP_TRUST_RECEIPT_STATUS));
				}else{
					tr.setStatus(ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem());
				}
				tr.setUpdateDate(new Date());
				trustReceiptService.save(tr);
			} else {
				NotificationUtil.errorRedCenter("Settling Amount More Than Remaining Amount");
			}
		}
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
