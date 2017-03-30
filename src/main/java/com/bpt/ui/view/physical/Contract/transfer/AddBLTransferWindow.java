package com.bpt.ui.view.physical.Contract.transfer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferDetail;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.BLTransferService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.UserService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddBLTransferWindow extends Window {

	@Autowired
	private ItemService itemService;
	@Autowired
	private BLTransferService bLTransferService;
	@Autowired
	private UserService userService;
	@Autowired
	private LCResourceService lCResourceService;
	@Autowired
	private ContractresourceService contractresourceService;

	private TextField transferRefValue;
	private Label contractRefValue;
	private ComboBox paymentMethodValue;
	private ComboBox paymentStageValue;
	private ComboBox importLCValue;
	private ComboBox exportLCValue;
	private ComboBox operationUserValue;
	private ComboBox finaceUserValue;
	private ComboBox statusValue;
	private ComboBox transferTypeValue;
	private DateField sendDateValue;
	private TextField dhlNoValue;

	private BeanItemContainer<Item> paymentMethodContainer;
	private BeanItemContainer<Item> paymentStageContainer;
	private BeanItemContainer<Letterofcredit> importLCContainer;
	private BeanItemContainer<Letterofcredit> exportLCContainer;
	private BeanItemContainer<User> operationUserContainer;
	private BeanItemContainer<User> finaceUserContainer;
	private BeanItemContainer<Item> statusContainer;
	private BeanItemContainer<Item> transferTypeContainer;

	private Button submit;

	private BLTransfer bLTransfer;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	// 提交后关闭
	private void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getTransferView().refresh();
	}

	private void initEvent() {

		submit.addClickListener(e -> {

			if (transferRefValue.getValue().trim().equals("")) {
				NotificationUtil.error("Ref No. can not be null!");
				return;
			}
			if (paymentMethodValue.getValue() == null) {
				NotificationUtil.error("Payment Method can not be null!");
				return;
			}

			if (importLCValue.getValue() != null)
				bLTransfer.setImportLetterofcredit((Letterofcredit) importLCValue.getValue());

			if (exportLCValue.getValue() != null)
				bLTransfer.setExportLetterofcredit((Letterofcredit) exportLCValue.getValue());

			if (finaceUserValue.getValue() != null)
				bLTransfer.setFinaceUser((User) finaceUserValue.getValue());

			if (operationUserValue.getValue() != null)
				bLTransfer.setOperationUser((User) operationUserValue.getValue());

			if (paymentMethodValue.getValue() != null)
				bLTransfer.setPaymentMethod((Item) paymentMethodValue.getValue());

			if (statusValue.getValue() != null)
				bLTransfer.setStatus((Item) statusValue.getValue());

			if (paymentStageValue.getValue() != null)
				bLTransfer.setPaymentStage((Item) paymentStageValue.getValue());

			if (transferTypeValue.getValue() != null)
				bLTransfer.setTransferType((Item) transferTypeValue.getValue());

			bLTransfer.setDhlNo(dhlNoValue.getValue());
			bLTransfer.setTransferRef(transferRefValue.getValue());
			bLTransfer.setSendDate(sendDateValue.getValue());

			bLTransferService.save(bLTransfer);
			commitAfter();
		});

	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 6);
		gridLayout.setSpacing(true);
		gridLayout.addStyleName("erp-form");

		// 编号
		Label transferRefLabel = new Label(StringConstants.BLTRANSFER_REF);
		gridLayout.addComponent(transferRefLabel, 0, 0);
		transferRefValue = new TextField();
		transferRefValue.setRequired(true);
		gridLayout.addComponent(transferRefValue, 1, 0);

		// 合同号
		Label contractRefLabel = new Label(StringConstants.CONTRACT_REF);
		gridLayout.addComponent(contractRefLabel, 2, 0);
		contractRefValue = new Label();
		gridLayout.addComponent(contractRefValue, 3, 0);

		// 付款方法
		Label paymentMethodLabel = new Label(StringConstants.PAYMEHT_METHOD);
		gridLayout.addComponent(paymentMethodLabel, 0, 1);
		paymentMethodContainer = new BeanItemContainer<Item>(Item.class);
		paymentMethodValue = new ComboBox();
		paymentMethodValue.setRequired(true);
		paymentMethodValue.setContainerDataSource(paymentMethodContainer);
		paymentMethodValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentMethodValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(paymentMethodValue, 1, 1);

		// 付款阶段
		Label paymentStageLabel = new Label(StringConstants.PAYMEHT_STAGE);
		gridLayout.addComponent(paymentStageLabel, 2, 1);
		paymentStageContainer = new BeanItemContainer<Item>(Item.class);
		paymentStageValue = new ComboBox();
		paymentStageValue.setContainerDataSource(paymentStageContainer);
		paymentStageValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentStageValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(paymentStageValue, 3, 1);

		// 进口LC
		Label importLCLabel = new Label(StringConstants.IMPORT_LC_NO);
		gridLayout.addComponent(importLCLabel, 0, 2);
		importLCContainer = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		importLCValue = new ComboBox();
		importLCValue.setContainerDataSource(importLCContainer);
		importLCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importLCValue.setItemCaptionPropertyId("lcReference");
		gridLayout.addComponent(importLCValue, 1, 2);

		// 出口LC
		Label exportLCLabel = new Label(StringConstants.EXPORT_LC_NO);
		gridLayout.addComponent(exportLCLabel, 2, 2);
		exportLCContainer = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		exportLCValue = new ComboBox();
		exportLCValue.setContainerDataSource(exportLCContainer);
		exportLCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		exportLCValue.setItemCaptionPropertyId("lcReference");
		gridLayout.addComponent(exportLCValue, 3, 2);

		// 操作人员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		gridLayout.addComponent(operationUserLabel, 0, 3);
		operationUserContainer = new BeanItemContainer<User>(User.class);
		operationUserValue = new ComboBox();
		operationUserValue.setContainerDataSource(operationUserContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(operationUserValue, 1, 3);

		// 操作人员
		Label finaceUserLabel = new Label(StringConstants.FINACE_USER);
		gridLayout.addComponent(finaceUserLabel, 2, 3);
		finaceUserContainer = new BeanItemContainer<User>(User.class);
		finaceUserValue = new ComboBox();
		finaceUserValue.setContainerDataSource(finaceUserContainer);
		finaceUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(finaceUserValue, 3, 3);

		// 状态
		Label statusLabel = new Label(StringConstants.STATUS);
		gridLayout.addComponent(statusLabel, 0, 4);
		statusContainer = new BeanItemContainer<Item>(Item.class);
		statusValue = new ComboBox();
		statusValue.setContainerDataSource(statusContainer);
		statusValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		statusValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(statusValue, 1, 4);

		// 发送日期
		Label sendDateLabel = new Label(StringConstants.SEND_DATE);
		gridLayout.addComponent(sendDateLabel, 2, 4);
		sendDateValue = new DateField();
		gridLayout.addComponent(sendDateValue, 3, 4);

		// 类型
		Label transferTypeLabel = new Label(StringConstants.TRANSFER_TYPE);
		gridLayout.addComponent(transferTypeLabel, 0, 5);
		transferTypeContainer = new BeanItemContainer<Item>(Item.class);
		transferTypeValue = new ComboBox();
		transferTypeValue.setContainerDataSource(transferTypeContainer);
		transferTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		transferTypeValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(transferTypeValue, 1, 5);

		// dhl_no
		Label dhlNoLabel = new Label(StringConstants.DHL_NO);
		gridLayout.addComponent(dhlNoLabel, 2, 5);
		dhlNoValue = new TextField();
		gridLayout.addComponent(dhlNoValue, 3, 5);
		return gridLayout;
	}

	private void initUI() {
		setModal(true);
		center();

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 输入组件
		GridLayout gridLayout = buildGridLayout();
		mainLayout.addComponent(gridLayout);

		// 提交
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponents(gridLayout, submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	private Table buildTable() {
		Table table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");

		BeanItemContainer<BLTransferDetail> container = new BeanItemContainer<>(BLTransferDetail.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("fileDescription", StringConstants.BLTRANSFER_REF);
		table.setColumnHeader("fileName", StringConstants.CONTRACT_REF);
		table.setColumnHeader("uploadTime", StringConstants.PAYMEHT_METHOD);
		return table;
	}

	private void initData() {
		paymentMethodContainer.addAll(itemService.findByGroup(ItemConstants.GROUP_PAYMENT_TERM));
		paymentStageContainer.addAll(itemService.findByGroup(ItemConstants.ITEM_INVOICE_APPROVED));
		statusContainer.addAll(itemService.findByGroup(ItemConstants.ITEM_INVOICE_COMPLETED));
		transferTypeContainer.addAll(itemService.findByGroup(ItemConstants.ITEM_INVOICE_REJECTED));

		List<User> users = userService.findByIsActived(true);

		operationUserContainer.addAll(users);
		finaceUserContainer.addAll(users);
		for (User user : users) {
			operationUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
			finaceUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
		}

	}

	public void initData(BLTransfer bLTransfer) {
		this.bLTransfer = bLTransfer;

		// 初始化
		Set<Letterofcredit> tempLetterofcredit = new HashSet<>();
		List<Contractresource> contractresources = contractresourceService.findByContract(bLTransfer.getContract());
		for (Contractresource contractresource : contractresources)
			tempLetterofcredit.addAll(lCResourceService.findLCByResource(contractresource));
		importLCContainer.addAll(tempLetterofcredit);
		exportLCContainer.addAll(lCResourceService.findLCByContract(bLTransfer.getContract()));

		// 设置值
		if (bLTransfer.getTransferRef() != null)
			transferRefValue.setValue(bLTransfer.getTransferRef());
		if (bLTransfer.getDhlNo() != null)
			dhlNoValue.setValue(bLTransfer.getDhlNo());

		contractRefValue.setValue(bLTransfer.getContract().getContractId());
		importLCValue.setValue(bLTransfer.getImportLetterofcredit());
		exportLCValue.setValue(bLTransfer.getExportLetterofcredit());
		finaceUserValue.setValue(bLTransfer.getFinaceUser());
		operationUserValue.setValue(bLTransfer.getOperationUser());
		paymentMethodValue.setValue(bLTransfer.getPaymentMethod());
		statusValue.setValue(bLTransfer.getStatus());
		paymentStageValue.setValue(bLTransfer.getPaymentStage());
		transferTypeValue.setValue(bLTransfer.getTransferType());
		sendDateValue.setValue(bLTransfer.getSendDate());
	}
}
