package com.bpt.ui.view.finance.tr.search;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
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
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.DateField;

@SuppressWarnings({ "deprecation", "serial" })
@Component
@Scope("prototype")
public class TrustReceiptSettleWindow extends Window {

	private TrustReceiptResponse trustReceiptResponse;

	private Label settleAmountLabel;
	private DateField settleDateDateField;

	@Autowired
	private TrustReceiptService trustReceiptService;
	@Autowired
	private ItemService itemService;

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
		if (trustReceiptResponse.getStatusName().equals(StringConstants.Active)) {
			trustReceiptResponse
					.setSettledAmt(trustReceiptResponse.getSettledAmt().add(trustReceiptResponse.getSettlingAmt()));

			if (validate(trustReceiptResponse)) {
				if (trustReceiptResponse.getAmount().equals(trustReceiptResponse.getSettledAmt())) {
					trustReceiptResponse.setStatusName(StringConstants.Settled);
				}
				TrustReceipt tr = trustReceiptService.findById(trustReceiptResponse.getJobNo());
				tr.setSettledAmt(trustReceiptResponse.getSettledAmt());
				tr.setStatus(itemService.findByItemName(trustReceiptResponse.getStatusName(),
						ItemConstants.GROUP_TRUST_RECEIPT_STATUS));
				tr.setSettleDate(settleDateDateField.getValue());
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
