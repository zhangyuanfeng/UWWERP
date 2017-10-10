package com.bpt.ui.view.physical.Contract.transfer;

import java.util.Date;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.Contract;
import com.bpt.entity.User;
import com.bpt.service.BLTransferService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class BLTransferView extends CustomComponent {

	@Autowired
	private BLTransferService bLTransferService;
	@Autowired
	private ApplicationContext context;

	private BeanItemContainer<BLTransfer> container;
	private Contract contract;
	private ERPPanel panel;
	private Button addBLTransfer;

	public void initData(Contract contract) {
		this.contract = contract;
		refresh();
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvetn();
	}

	private void initEvetn() {
		addBLTransfer.addClickListener(e -> {
			AddBLTransferWindow window = context.getBean(AddBLTransferWindow.class);
			BLTransfer bLTransfer = new BLTransfer();
			bLTransfer.setContract(contract);
			bLTransfer.setCreateDate(new Date());
			bLTransfer.setCreateUser(getCurrentUser());
			window.initData(bLTransfer);
			UI.getCurrent().addWindow(window);
		});
	}

	private void initUI() {
		setCaption(StringConstants.BL_Transfer);
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 自定义容器
		panel = new ERPPanel();
		mainLayout.addComponent(panel);
		panel.setHeader("Contract Reference");

		// 按钮
		addBLTransfer = new Button(StringConstants.New_BLTransfer);
		panel.addHeaderBtns(addBLTransfer);
		addBLTransfer.addStyleName("erp-btn erp-primary");

		Table table = buildTable();
		panel.addBodyContent(table);

	}

	private Table buildTable() {
		// 表格
		Table table = new Table();

		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<BLTransfer>(BLTransfer.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("transferRef", StringConstants.BLTRANSFER_REF);
		table.setColumnHeader("contract", StringConstants.CONTRACT_REF);
		table.setColumnHeader("paymentMethod", StringConstants.PAYMEHT_METHOD);
		table.setColumnHeader("paymentStage", StringConstants.PAYMEHT_STAGE);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("sendDate", StringConstants.SEND_DATE);
		table.setColumnHeader("importLetterofcredit", StringConstants.IMPORT_LC_NO);
		table.setColumnHeader("exportLetterofcredit", StringConstants.EXPORT_LC_NO);
		table.setColumnHeader("operationUser", StringConstants.OPERATION_USER);
		table.setColumnHeader("financeUser", StringConstants.FINACE_USER);
		table.setColumnHeader("transferType", StringConstants.TRANSFER_TYPE);
		table.setColumnHeader("dhlNo", StringConstants.DHL_NO);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("paymentMethod", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				if (bLTransfer.getPaymentMethod() == null)
					return null;
				return new Label(bLTransfer.getPaymentMethod().getName());
			}
		});
		table.addGeneratedColumn("contract", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				if (bLTransfer.getContract() == null)
					return null;
				return new Label(bLTransfer.getContract().getContractId());
			}
		});
		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				if (bLTransfer.getStatus() == null)
					return null;
				return new Label(bLTransfer.getStatus().getName());
			}
		});
		table.addGeneratedColumn("paymentStage", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				if (bLTransfer.getPaymentStage() == null)
					return null;
				return new Label(bLTransfer.getPaymentStage().getName());
			}
		});
		table.addGeneratedColumn("transferType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				if (bLTransfer.getTransferType() == null)
					return null;
				return new Label(bLTransfer.getTransferType().getName());
			}
		});
		table.addGeneratedColumn("importLetterofcredit", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				if (bLTransfer.getImportLetterofcredit() == null)
					return null;
				return new Label(bLTransfer.getImportLetterofcredit().getLcReference());
			}
		});
		table.addGeneratedColumn("exportLetterofcredit", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				if (bLTransfer.getExportLetterofcredit() == null)
					return null;
				return new Label(bLTransfer.getExportLetterofcredit().getLcReference());
			}
		});
		table.addGeneratedColumn("financeUser", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				if (bLTransfer.getFinaceUser() == null)
					return null;
				User user = bLTransfer.getFinaceUser();
				return new Label(user.getLastname() + user.getFirstname());
			}
		});
		table.addGeneratedColumn("operationUser", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				if (bLTransfer.getOperationUser() == null)
					return null;
				User user = bLTransfer.getOperationUser();
				return new Label(user.getLastname() + user.getFirstname());
			}
		});

		table.addGeneratedColumn("dhlNo", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;
				TextField dhlNoTextField = new TextField();
				dhlNoTextField.setValue(bLTransfer.getDhlNo() == null ? "" : bLTransfer.getDhlNo());
				dhlNoTextField.addValueChangeListener((e) -> {
					bLTransfer.setDhlNo(dhlNoTextField.getValue());
					NotificationUtil.success("Status has changed.");
				});
				dhlNoTextField.setEnabled(
						bLTransfer.getStatus().equals(ItemEnum.getInstance().BL_TRANSFER_STATUS_APPROVED.getItem()));

				return dhlNoTextField;
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BLTransfer bLTransfer = (BLTransfer) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				Button editButton = new Button(StringConstants.EDIT);
				operationLayout.addComponent(editButton);
				// 屏蔽掉
				editButton.setVisible(false);
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					AddBLTransferWindow window = context.getBean(AddBLTransferWindow.class);
					window.initData(bLTransfer);
					UI.getCurrent().addWindow(window);
				});

				Button BrowseBtn = new Button(StringConstants.Browse);
				BrowseBtn.setStyleName("link");
				operationLayout.addComponents(BrowseBtn);
				BrowseBtn.addClickListener(e -> {
					BrowseBLTransferWindow window = context.getBean(BrowseBLTransferWindow.class);
					window.initData(bLTransfer);
					UI.getCurrent().addWindow(window);
				});

				ConfirmButton sendBtn = new ConfirmButton("Send");
				operationLayout.addComponent(sendBtn);
				sendBtn.setInfo("Do you want to change the status of this transfer to the Send?");
				sendBtn.setStyleName("link");
				sendBtn.setVisible(
						bLTransfer.getStatus().equals(ItemEnum.getInstance().BL_TRANSFER_STATUS_APPROVED.getItem()));
				sendBtn.addClickListener(e -> {
					bLTransfer.setStatus(ItemEnum.getInstance().BL_TRANSFER_STATUS_SEND.getItem());
					bLTransferService.save(bLTransfer);
					table.refreshRowCache();
				});

				ConfirmButton costomerRecivedBtn = new ConfirmButton("Costomer Recived");
				operationLayout.addComponent(costomerRecivedBtn);
				costomerRecivedBtn
						.setInfo("Do you want to change the status of this transfer to the Costomer Recived?");
				costomerRecivedBtn.setStyleName("link");
				costomerRecivedBtn.setVisible(
						bLTransfer.getStatus().equals(ItemEnum.getInstance().BL_TRANSFER_STATUS_SEND.getItem()));
				costomerRecivedBtn.addClickListener(e -> {
					bLTransfer.setStatus(ItemEnum.getInstance().BL_TRANSFER_STATUS_COSTOMER_RECIVED.getItem());
					bLTransferService.save(bLTransfer);
					table.refreshRowCache();
				});

				return operationLayout;
			}
		});

		table.setVisibleColumns("transferRef", "contract", "paymentMethod", "status", "createDate", "dhlNo", "action");
		return table;
	}

	public void refresh() {
		panel.setHeader("Contract Reference: " + contract.getContractId());
		container.removeAllItems();
		container.addAll(bLTransferService.findByContract(this.contract));
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
