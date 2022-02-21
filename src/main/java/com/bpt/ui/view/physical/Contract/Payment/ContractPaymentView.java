package com.bpt.ui.view.physical.Contract.Payment;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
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
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractPaymentView extends CustomComponent implements PaymentRefresh {

	// private ApplicationContext context;

	private Contract contract;

	private Table table;

	private ContractPaymentService contractPaymentService;
	private ItemService itemService;

	private BeanItemContainer<ContractPayment> container;

	private ERPPanel panel;
	private ContractPaymentDetailService contractPaymentDetailService;
	private ContractInvoiceService contractInvoiceService;

	private AddContractPaymentWindow addContractPaymentWindow;

	private List<ContractInvoice> contractInvoices = new ArrayList<>();

	public ContractPaymentView(@Autowired ApplicationContext context) {
		// this.context = context;
		contract = new Contract();
		setCaption("Payment");
		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		itemService = context.getBean(ItemService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		//
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 自定义容器
		panel = new ERPPanel();
		panel.setHeader(StringConstants.CONTRACT_REFERENCE);
		mainLayout.addComponent(panel);

		// 表格
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		panel.addBodyContent(table);

		// 按钮
		Button addContract = new Button(StringConstants.New_Payment);
		addContract.addStyleName("erp-btn erp-primary");
		addContract.addClickListener(e -> {
			addContractPaymentWindow = new AddContractPaymentWindow(context, this);
			addContractPaymentWindow.initNewEvent(contract);
			addContractPaymentWindow.setContract(contract);
			addContractPaymentWindow.setWidth("1350px");
			UI.getCurrent().addWindow(addContractPaymentWindow);
		});
		panel.addHeaderComponents(addContract);

		//
		container = new BeanItemContainer<ContractPayment>(ContractPayment.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("paymentRef", StringConstants.Payment_Ref);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("payRole", StringConstants.Payment_Role);
		table.setColumnHeader("paymentTerm", StringConstants.Payment_Terms);
		table.setColumnHeader("paymentDueDate", StringConstants.Payment_Due_Date);
		table.setColumnHeader("paymentDate", StringConstants.Payment_Date);
		table.setColumnHeader("createTime", StringConstants.Creat_Date);
		table.setColumnHeader("requester", StringConstants.Requestor);
		table.setColumnHeader("detail", StringConstants.Detail);
		table.setColumnHeader("Action", StringConstants.ACTION);

		table.addGeneratedColumn("counterParty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getCounterparty() != null)
					return new Label(elementData.getCounterparty().getCompanyName());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPaymentStatus().getName());

			}
		});

		// 这里显示的金额并不是付款本身的总额，而是付款中，涉及到本合同相关发票的金额。
		table.addGeneratedColumn("amount", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractPayment contractPayment = (ContractPayment) itemId;
				return new Label(getAmountAboutContractByPayment(contractPayment));
			}
		});

		table.addGeneratedColumn("payRole", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(getRoleAboutContractByPayment(elementData));

			}
		});

		table.addGeneratedColumn("paymentTerm", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPaymentTerm() == null ? "" : elementData.getPaymentTerm().getName());

			}
		});
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("paymentDueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getPaymentDueDate() == null)
					return new Label();
				return new Label(sdf.format(elementData.getPaymentDueDate()));

			}
		});

		table.addGeneratedColumn("paymentDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getPaymentDate() == null)
					return new Label();
				return new Label(sdf.format(elementData.getPaymentDate()));

			}
		});

		table.addGeneratedColumn("createTime", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getCreateTime() == null)
					return new Label();
				return new Label(sdf.format(elementData.getCreateTime()));

			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getCurrency() == null)
					return new Label("");
				return new Label(elementData.getCurrency().getName());

			}
		});

		table.addGeneratedColumn("requester", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getRequester() != null)
					return new Label(
							elementData.getRequester().getFirstname() + elementData.getRequester().getLastname());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				if (elementData.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_DRAFT
						|| elementData.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_REJECT) {
					Button editButton = new Button("Edit");
					editButton.addClickListener(e -> {
						addContractPaymentWindow = new AddContractPaymentWindow(context, ContractPaymentView.this);
						addContractPaymentWindow.initEditData(elementData);
						addContractPaymentWindow.setContract(contract);
						addContractPaymentWindow.setWidth("1350px");
						UI.getCurrent().addWindow(addContractPaymentWindow);
					});
					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);
				}
				Button browseButton = new Button("Browse");
				operationLayout.addComponent(browseButton);
				browseButton.addClickListener(e -> {
					BrowsePaymentWindow browsePaymentWindow = context.getBean(BrowsePaymentWindow.class);
					browsePaymentWindow.initData(elementData);
					browsePaymentWindow.setWidth("1500px");
					UI.getCurrent().addWindow(browsePaymentWindow);
				});
				browseButton.setStyleName("link");
				if (elementData.getPaymentStatus() != null
						&& elementData.getPaymentStatus().getId() != ItemConstants.ITEM_PAYMENT_COMPLETED
						&& elementData.getPaymentStatus().getId() != ItemConstants.ITEM_PAYMENT_CANCEL
						&& elementData.getPaymentStatus().getId() != ItemConstants.ITEM_PAYMENT_REQUEST) {
					ConfirmButton cancelButton = new ConfirmButton(StringConstants.Cancel,
							StringConstants.CONFIRM_CANCEL);
					cancelButton.addClickListener(e -> {

						if (elementData.getId() == null) {
							NotificationUtil.error("PaymentId is null.");
							return;
						}
						ContractPayment payment = contractPaymentService.findById(elementData.getId());
						if (payment == null) {
							NotificationUtil.error("The Payment is null or not find.");
							return;
						} else {
							Item item = itemService.findById(ItemConstants.ITEM_PAYMENT_CANCEL);
							ContractPayment p = contractPaymentService.findById(elementData.getId());
							p.setPaymentStatus(item);
							p.setUpdateTime(new Date());
							p.setUpdateBy(getCurrentUser());
							contractPaymentService.save(p);

							refresh();
						}

					});
					cancelButton.setStyleName("link erp-txt-blue");
					operationLayout.addComponents(cancelButton);
				}

				// 目前只针对付款
				if (elementData.getPayRole().equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem()) &&  elementData.getPaymentStatus()
								.equals(ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getItem())) {
					ConfirmButton pendingCancelButton = new ConfirmButton(StringConstants.CANCEL);
					pendingCancelButton.setInfo("Do you want to pending cancel this payment?");
					pendingCancelButton.setStyleName("link erp-txt-blue");
					operationLayout.addComponents(pendingCancelButton);
					pendingCancelButton.addClickListener(e -> {
						// 开启审批流程
						contractPaymentService.pendingCancelPayment(elementData);
						// 刷新数据
						refresh();
					});
				}

				return operationLayout;
			}
		});

		table.setVisibleColumns("paymentRef", "counterParty", "amount", "currency", "status", "payRole","paymentTerm", 
				"paymentDueDate", "paymentDate", "createTime", "requester", "detail", "Action");
		table.setWidth("100%");

	}

	protected String getAmountAboutContractByPayment(ContractPayment contractPayment) {
		DecimalFormat decimalFormater = new DecimalFormat(",##0.00");

		List<ContractPaymentDetail> contractPaymentDetails = contractPaymentDetailService
				.findByPayment(contractPayment);
		// 如果当前Payment没有发票明细，则使用Payment的金额
		if (contractPaymentDetails.size() == 0) {
			return decimalFormater
					.format(contractPayment.getAmount() == null ? new BigDecimal("0") : contractPayment.getAmount());
		}


		// 遍历当前Payment的Invoice，找出其中属于当前合同的发票。
		// 根据发票的类型来计算金额
		BigDecimal amount = new BigDecimal("0");
		
		for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
			ContractInvoice contractInvoice = contractPaymentDetail.getContractInvoice();
			if (contractInvoices.contains(contractInvoice)) {
				if (contractInvoice.getPaymentRole().equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem())) {
					amount = amount.add(contractPaymentDetail.getAmount());
				} else {
					amount = amount.subtract(contractPaymentDetail.getAmount());
				}
			}
		}

		// 取绝对值
		amount = amount.abs();

		return decimalFormater.format(amount);
	}
	
	protected String getRoleAboutContractByPayment(ContractPayment contractPayment) {
		DecimalFormat decimalFormater = new DecimalFormat(",##0.00");

		List<ContractPaymentDetail> contractPaymentDetails = contractPaymentDetailService
				.findByPayment(contractPayment);
		// 如果当前Payment没有发票明细，则使用Payment的金额
		if (contractPaymentDetails.size() == 0) {
			return decimalFormater
					.format(contractPayment.getAmount() == null ? new BigDecimal("0") : contractPayment.getAmount());
		}


		// 遍历当前Payment的Invoice，找出其中属于当前合同的发票。
		// 根据发票的类型来计算金额
		BigDecimal amount = new BigDecimal("0");
		
		for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
			ContractInvoice contractInvoice = contractPaymentDetail.getContractInvoice();
			if (contractInvoices.contains(contractInvoice)) {
				if (contractInvoice.getPaymentRole().equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem())) {
					amount = amount.add(contractPaymentDetail.getAmount());
				} else {
					amount = amount.subtract(contractPaymentDetail.getAmount());
				}
			}
		}

		// 取绝对值
		if(amount.compareTo(new BigDecimal(0))>=0) {
			return "AP";
		}else {
			return "AR";
		}
	}

	public void initDate(Contract contract) {
		this.contract = contract;
		panel.setHeader("Contract Reference: " + contract.getContractId());

		// 先获取当前合同的发票
		contractInvoices.clear();
		contractInvoices.addAll(contractInvoiceService.findByContract(contract));

		container.removeAllItems();
		container.addAll(contractPaymentService.findByContract(contract));
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public AddContractPaymentWindow getAddContractPaymentWindow() {
		return addContractPaymentWindow;
	}

	public void setAddContractPaymentWindow(AddContractPaymentWindow addContractPaymentWindow) {
		this.addContractPaymentWindow = addContractPaymentWindow;
	}

	@Override
	public void refresh() {
		initDate(this.contract);
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
