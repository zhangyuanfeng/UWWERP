package com.bpt.ui.view.physical.Contract.transfer;

import java.text.SimpleDateFormat;

import javax.annotation.PostConstruct;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseBLTransferWindow extends Window {

	private Label transferRefValue;
	private Label contractRefValue;
	private Label paymentMethodValue;
	private Label paymentStageValue;
	private Label importLCValue;
	private Label exportLCValue;
	private Label operationUserValue;
	private Label finaceUserValue;
	private Label statusValue;
	private Label sendDateValue;
	private Label transferTypeValue;
	private Label dhlNoValue;

	public void initData(BLTransfer bLTransfer) {
		transferRefValue.setValue(bLTransfer.getTransferRef());
		paymentMethodValue.setValue(bLTransfer.getPaymentMethod().getName());
		contractRefValue.setValue(bLTransfer.getContract().getContractId());
		if (bLTransfer.getPaymentStage() != null)
			paymentStageValue.setValue(bLTransfer.getPaymentStage().getName());

		if (bLTransfer.getImportLetterofcredit() != null)
			importLCValue.setValue(bLTransfer.getImportLetterofcredit().getLcReference());

		if (bLTransfer.getExportLetterofcredit() != null)
			exportLCValue.setValue(bLTransfer.getExportLetterofcredit().getLcReference());

		if (bLTransfer.getOperationUser() != null) {
			User user = bLTransfer.getOperationUser();
			operationUserValue.setValue(user.getLastname() + user.getFirstname());
		}
		if (bLTransfer.getFinaceUser() != null) {
			User user = bLTransfer.getFinaceUser();
			finaceUserValue.setValue(user.getLastname() + user.getFirstname());
		}
		if (bLTransfer.getStatus() != null)
			statusValue.setValue(bLTransfer.getStatus().getName());
		if (bLTransfer.getSendDate() != null) {
			SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");
			sendDateValue.setValue(formater.format(bLTransfer.getSendDate()));
		}
		if (bLTransfer.getTransferType() != null)
			transferTypeValue.setValue(bLTransfer.getTransferType().getName());
		if (bLTransfer.getDhlNo() != null)
			dhlNoValue.setValue(bLTransfer.getDhlNo());
	}

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setModal(true);
		center();

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("600px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 输入组件
		GridLayout gridLayout = buildGridLayout();
		mainLayout.addComponents(gridLayout);
	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 6);
		gridLayout.setWidth("100%");
		gridLayout.addStyleName("erp-form-view");

		// 编号
		Label transferRefLabel = new Label(StringConstants.BLTRANSFER_REF);
		transferRefLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(transferRefLabel, 0, 0);

		transferRefValue = new Label();
		transferRefValue.addStyleName("erp-form-control");
		gridLayout.addComponent(transferRefValue, 1, 0);

		// 合同号
		Label contractRefLabel = new Label(StringConstants.CONTRACT_REF);
		contractRefLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(contractRefLabel, 2, 0);

		contractRefValue = new Label();
		contractRefValue.addStyleName("erp-form-control");
		gridLayout.addComponent(contractRefValue, 3, 0);

		// 付款方法
		Label paymentMethodLabel = new Label(StringConstants.PAYMEHT_METHOD);
		paymentMethodLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentMethodLabel, 0, 1);

		paymentMethodValue = new Label();
		paymentMethodValue.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentMethodValue, 1, 1);

		// 付款阶段
		Label paymentStageLabel = new Label(StringConstants.PAYMEHT_STAGE);
		paymentStageLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentStageLabel, 2, 1);

		paymentStageValue = new Label();
		paymentStageValue.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentStageValue, 3, 1);

		// 进口LC
		Label importLCLabel = new Label(StringConstants.IMPORT_LC_NO);
		importLCLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(importLCLabel, 0, 2);

		importLCValue = new Label();
		importLCValue.addStyleName("erp-form-control");
		gridLayout.addComponent(importLCValue, 1, 2);

		// 出口LC
		Label exportLCLabel = new Label(StringConstants.EXPORT_LC_NO);
		exportLCLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(exportLCLabel, 2, 2);

		exportLCValue = new Label();
		exportLCValue.addStyleName("erp-form-control");
		gridLayout.addComponent(exportLCValue, 3, 2);

		// 操作人员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		operationUserLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(operationUserLabel, 0, 3);

		operationUserValue = new Label();
		operationUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(operationUserValue, 1, 3);

		// 操作人员
		Label finaceUserLabel = new Label(StringConstants.FINACE_USER);
		finaceUserLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(finaceUserLabel, 2, 3);

		finaceUserValue = new Label();
		finaceUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(finaceUserValue, 3, 3);

		// 状态
		Label statusLabel = new Label(StringConstants.STATUS);
		statusLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(statusLabel, 0, 4);

		statusValue = new Label();
		statusValue.addStyleName("erp-form-control");
		gridLayout.addComponent(statusValue, 1, 4);

		// 发送日期
		Label sendDateLabel = new Label(StringConstants.SEND_DATE);
		sendDateLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(sendDateLabel, 2, 4);

		sendDateValue = new Label();
		sendDateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(sendDateValue, 3, 4);

		// 类型
		Label transferTypeLabel = new Label(StringConstants.TRANSFER_TYPE);
		transferTypeLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(transferTypeLabel, 0, 5);

		transferTypeValue = new Label();
		transferTypeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(transferTypeValue, 1, 5);

		// dhl_no
		Label dhlNoLabel = new Label(StringConstants.DHL_NO);
		dhlNoLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(dhlNoLabel, 2, 5);

		dhlNoValue = new Label();
		dhlNoValue.addStyleName("erp-form-control");
		gridLayout.addComponent(dhlNoValue, 3, 5);

		return gridLayout;
	}
}
