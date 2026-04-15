package com.bpt.ui.view.physical.Contract.Invoice;

import java.math.BigDecimal;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.stream.Collectors;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.NoticeType;
import com.bpt.entity.User;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.ItemService;
import com.bpt.service.NoticeService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.Event.template.DownloadFile;
import com.bpt.ui.view.physical.Contract.Event.template.DownloaderCertFile;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractExcelTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractWordTemplate;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.downloader.WaterRemarkContract;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.Extension;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractInvoiceView extends CustomComponent implements InvoiceRefresh {

	private Contract contract;

	private Table table;

	@Autowired
	private ContractInvoiceService contractInvoiceService;

	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;

	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;

	@Autowired
	private ContractPaymentService contractPaymentService;

	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private TaskService taskService;
	
	@Autowired
	private NoticeService noticeService;

	private FileTemplateService fileTemplateService;
	private ApplicationContext context;
	private BeanItemContainer<FileTemplate> fileTemplateContainer;

	private BeanItemContainer<ContractInvoice> container;

	private Label ContractReference;

	private AddContractInvoiceWindow addContractInvoiceWindow;

	private ERPPanel panel;

	private DecimalFormat decimalFormater = new DecimalFormat(",##0.00#");

	public ContractInvoiceView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		setCaption(StringConstants.Invoice);
		fileTemplateService = context.getBean(FileTemplateService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);

		// 主框架
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 自定义容器
		panel = new ERPPanel();
		panel.setHiddenEnable(false);
		panel.setHeader(StringConstants.CONTRACT_REFERENCE);
		mainLayout.addComponent(panel);

		// 按钮
		Button addContract = new Button(StringConstants.New_Invoice);
		addContract.addStyleName("erp-btn erp-primary");
		addContract.addClickListener(e -> {
			addContractInvoiceWindow = new AddContractInvoiceWindow(context, ContractInvoiceView.this);
			addContractInvoiceWindow.initNewEvent(contract);
			addContractInvoiceWindow.setContract(contract);
			UI.getCurrent().addWindow(addContractInvoiceWindow);
		});
		panel.addHeaderComponents(addContract);

		// 三证下载
		panel.addHeaderComponents(buildDownloadLayout());

		// 表格
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		panel.addBodyContent(table);
		container = new BeanItemContainer<ContractInvoice>(ContractInvoice.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		table.setColumnHeader("invoiceTypeValue", StringConstants.Invoice_Type);
		table.setColumnHeader("counterPartyValue", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		table.setColumnHeader("percentage", StringConstants.Percentage);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("paymentMode", StringConstants.PAYMENT_MODE);
		table.setColumnHeader("PaymentStatus", "Payment" + StringConstants.STATUS);
		table.setColumnHeader("createDate", StringConstants.INVOICE_DATE);
		table.setColumnHeader("supplierInvoiceNumber", StringConstants.SUPPLIER_INVOICE_NUMBER);
		table.setColumnHeader("linkdedInvoice", StringConstants.LINKED_INVOICE_NUMBER);
		table.setColumnHeader("detail", StringConstants.Detail);
		table.setColumnHeader("Action", StringConstants.ACTION);


		table.addGeneratedColumn("invoiceTypeValue", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getInvoiceType() != null) {
					return elementData.getInvoiceType().getName();
				} else {
					return "";
				}

			}
		});

		table.addGeneratedColumn("paymentRole", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getPaymentRole() != null) {
					return new Label(elementData.getPaymentRole().getName());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("percentage", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getAmount() != null) {
					return new Label(NumberUtils.toString(elementData.getPercentage(), 2, true));
				} else {
					return new Label();
				}
			}
		});
		
		table.addGeneratedColumn("amount", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				DecimalFormat df = new DecimalFormat("####,##0.00");
				if (elementData.getAmount() != null) {
					return new Label(df.format(elementData.getAmount()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("counterPartyValue", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getCounterpartyId() != null) {
					return elementData.getCounterpartyId().getCompanyName();
				} else {
					return "";
				}

			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getCurrency() != null) {
					return new Label(elementData.getCurrency().getName());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getInvoiceStatusId() != null)
					return new Label(elementData.getInvoiceStatusId().getName());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("linkdedInvoice", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source,final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;

				List<ContractInvoiceOffset> offsetList = contractInvoiceOffsetService.findByContractInvoice(elementData);
				
				StringJoiner sj = new StringJoiner("/");
				
				for(ContractInvoiceOffset offset:offsetList) {
					ContractInvoice offsetInvoice = offset.getLinkContractInvoice();
					String invoiceRef = offsetInvoice.getInvoiceRef();
					//Linked Invoice Ref after "-"
					if(invoiceRef.lastIndexOf("-")>0 && invoiceRef.lastIndexOf("-")+1 < invoiceRef.length()) {
						sj.add(invoiceRef.subSequence(invoiceRef.lastIndexOf("-")+1, invoiceRef.length()));
					}
				}
				
				return new Label(sj.toString());
			}
		});
		
		table.addGeneratedColumn("paymentMode", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source,final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getPaymentMode() != null)
					return new Label(elementData.getPaymentMode().getName());
				return new Label();
			}
		});

		
		table.addGeneratedColumn("PaymentStatus", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice contractInvoice = (ContractInvoice) itemId;
				List<ContractPaymentDetail> contractPaymentDetails = contractPaymentDetailService
						.findActiveByContractInvoice(contractInvoice);
				if (contractPaymentDetails.size() == 0)
					return null;

				// 汇总付款
				BigDecimal allPaymentAmount = new BigDecimal("0");
				Map<Integer, BigDecimal> paymentMap = new HashMap<>();
				Boolean pendingPayment = true;
				for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
					// 计算每个付款总额
					Integer paymentId = contractPaymentDetail.getPaymentId();
					if (paymentMap.containsKey(paymentId)) {
						BigDecimal paymentAmount = paymentMap.get(paymentId);
						paymentAmount = paymentAmount.add(contractPaymentDetail.getAmount());
						paymentMap.put(paymentId, paymentAmount);
					} else {
						paymentMap.put(paymentId, contractPaymentDetail.getAmount());
					}
					ContractPayment payment = contractPaymentService.findById(contractPaymentDetail.getPaymentId());
					if(payment.getPaymentStatus().getId().intValue()!= ItemConstants.ITEM_PAYMENT_COMPLETED){
						pendingPayment = false ;
					}
					// 计算所有付款总额
					allPaymentAmount = allPaymentAmount.add(contractPaymentDetail.getAmount());
				}

				StringBuffer buffer = new StringBuffer();
				if(!pendingPayment){
					buffer.append("PendingPayment ");
				}else{
					buffer.append(allPaymentAmount.subtract(contractInvoice.getAmount()).compareTo(new BigDecimal("-0.01")) > 0 ? "AllSettled " : "PartialSettled ");
				}

				for (Entry<Integer, BigDecimal> entry : paymentMap.entrySet()) {
					BigDecimal paymentAmount = entry.getValue();
					ContractPayment payment = contractPaymentService.findById(entry.getKey());
					if (payment.getPaymentRef() == null || payment.getPaymentRef().isEmpty()) {
						buffer.append("未知编号");
					} else {
						buffer.append(payment.getPaymentRef());
					}
					if(!pendingPayment){
						buffer.append(":待结算").append(decimalFormater.format(paymentAmount)).append("金额");
					}else {
						buffer.append(":已结算").append(decimalFormater.format(paymentAmount)).append("金额");
					}
					buffer.append(" ").append(payment.getPaymentStatus().getName());
					buffer.append("/ ");
				}

				String result = buffer.toString();
				// 去掉最后面的斜杠
				if (result.lastIndexOf("/") == result.length() - 2) {
					result = result.subSequence(0, buffer.length() - 3).toString();
				}
				return new Label(result);
			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		table.addGeneratedColumn("createDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getCreateDate() != null)
					return new Label(sdf.format(elementData.getCreateDate()));
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// 浏览按钮
				Button browseButton = new Button(StringConstants.Browse);
				browseButton.setStyleName("link");
				browseButton.addClickListener(e -> {
					ViewContractInvoiceWindow viewContractInvoiceWindow = new ViewContractInvoiceWindow(context,
							ContractInvoiceView.this);
					viewContractInvoiceWindow.initEditData(elementData);
					viewContractInvoiceWindow.setWidth("1500");
					UI.getCurrent().addWindow(viewContractInvoiceWindow);
				});
				operationLayout.addComponents(browseButton);

				// 判断当前发票是否可以Cancel
				List<ContractPayment> contractPayments = contractPaymentDetailService
						.findActivePaymentByContractInvoice(elementData,
								ItemEnum.getInstance().PAYMENT_STATUS_CANCEL.getItem());
				boolean isCanceled = contractPayments.size() == 0;

				// 编辑按钮
				Button editButton = new Button(StringConstants.EDIT);
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					addContractInvoiceWindow = new AddContractInvoiceWindow(context, ContractInvoiceView.this);
					addContractInvoiceWindow.initEditData(elementData);
					addContractInvoiceWindow.setContract(contract);
					addContractInvoiceWindow.setWidth("1500");
					UI.getCurrent().addWindow(addContractInvoiceWindow);
				});
				operationLayout.addComponents(editButton);

				if (elementData.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_DRAFT
						|| elementData.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_REJECTED) {

					// cancle按钮
					ConfirmButton cancelButton = new ConfirmButton(StringConstants.Cancel,
							StringConstants.CONFIRM_CANCEL);
					cancelButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(cancelButton);
					cancelButton.setVisible(isCanceled);
					cancelButton.addClickListener(e -> {
						CancelOperation(elementData);
					});
					operationLayout.addComponents(cancelButton);
				}

				/**
				 * ZCX 1.当处于approved,completed,rejected状态下添加Cancel按钮。
				 * 2.添加Cancel按钮，Cancel前需确认，该发票没有关联任何非Cancel状态的Payment
				 */
				// Complete按钮及Cancel按钮
				if (elementData.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_APPROVED) {
					ConfirmButton completeButton = new ConfirmButton(StringConstants.Complete,
							StringConstants.CONFIRM_COMPLETE);
					completeButton.addStyleName("link erp-txt-blue");
					completeButton.addClickListener(e -> {
						CompleteInvoiceWindow viewContractInvoiceWindow = new CompleteInvoiceWindow(context,
								ContractInvoiceView.this);
						viewContractInvoiceWindow.initEditData(elementData);
						viewContractInvoiceWindow.setWidth("1500");
						UI.getCurrent().addWindow(viewContractInvoiceWindow);
					});
					// cancel按钮
					ConfirmButton cancelButton = new ConfirmButton(StringConstants.Cancel,
							StringConstants.CONFIRM_CANCEL);
					cancelButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(cancelButton);
					cancelButton.setVisible(isCanceled);
					cancelButton.addClickListener(e -> {
						CancelOperation(elementData);
					});
					operationLayout.addComponents(completeButton, cancelButton);
				}

				if (elementData.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_COMPLETED) {
					// cancel按钮
					ConfirmButton cancelButton = new ConfirmButton(StringConstants.Cancel,
							StringConstants.CONFIRM_CANCEL);
					cancelButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(cancelButton);
					cancelButton.setVisible(isCanceled);
					cancelButton.addClickListener(e -> {
						CancelOperation(elementData);
					});
					operationLayout.addComponents(cancelButton);
				}
				
				//RMB Contract Settle Invoice
				if(elementData.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_COMPLETED&&
						elementData.getContract().getProfitCenter().getName().contains("RMB")) {
					
					ContractInvoice contractInvoice = (ContractInvoice) itemId;
					List<ContractPaymentDetail> contractPaymentDetails = contractPaymentDetailService
							.findActiveByContractInvoice(contractInvoice);
					
					if (contractPaymentDetails.size() == 0) {
					
						ConfirmButton settleButton = new ConfirmButton(StringConstants.Settle_Invoice,
								StringConstants.CONFIRM_Settle_Invoice); 
						operationLayout.addComponents(settleButton);
						settleButton.addClickListener(e -> {
							contractInvoiceService.settleIvoice(contractInvoice);
							
							refresh();
						});
						operationLayout.addComponents(settleButton);
					}
				}
				return operationLayout;
			}
		});

		table.setVisibleColumns("invoiceRef", "invoiceTypeValue", "counterPartyValue", "paymentRole", "percentage", "amount",
				"currency", "status", "paymentMode", "PaymentStatus","linkdedInvoice", "createDate", "detail", "Action");
		table.setWidth("100%");

	}

	private com.vaadin.ui.Component buildDownloadLayout() {
		HorizontalLayout mainLayout = new HorizontalLayout();

		fileTemplateContainer = new BeanItemContainer<>(FileTemplate.class);

		ComboBox fileTemplateComboBox = new ComboBox();
		mainLayout.addComponent(fileTemplateComboBox);
		fileTemplateComboBox.setContainerDataSource(fileTemplateContainer);
		fileTemplateComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		fileTemplateComboBox.setItemCaptionPropertyId("name");

		Button downloadBtn = new Button(StringConstants.Generate_Template_File);
		downloadBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(downloadBtn);

		List<FileDownloader> fileDownloaders = new ArrayList<>();
		fileTemplateComboBox.addValueChangeListener((e) -> {
			// 先移除该按钮之前绑定的下载功能
			for (FileDownloader fileDownloader : fileDownloaders)
				downloadBtn.removeExtension(fileDownloader);
			fileDownloaders.clear();

			// 根据当前所选的模版绑定新的下载功能
			FileTemplate template = (FileTemplate) fileTemplateComboBox.getValue();
			if (template == null) {
				NotificationUtil.error("Plase select a file template to create a file");
				return;
			}

			DownloaderCertFile downloaderCertFile = context.getBean(DownloaderCertFile.class);
			List<DownloadFile> downloadFiles = downloaderCertFile.downloadCertFile(contract, template);
			for (DownloadFile downloadFile : downloadFiles) {
				FileDownloader fileDownloader = new FileDownloader(
						new StreamResource(new StreamResource.StreamSource() {

							@Override
							public InputStream getStream() {
								return downloadFile.getInputStream();
							}
						}, downloadFile.getFilename()));
				fileDownloader.extend(downloadBtn);
				fileDownloaders.add(fileDownloader);

			}

		});

		return mainLayout;

	}

	/*
	 * 操作Cancel的方法
	 */
	public void CancelOperation(ContractInvoice elementData) {

		List<ContractPaymentDetail> contractPaymentDetailList = contractPaymentDetailService
				.findByContractInvoice(elementData);
		// 定义set集合用来存放payment是cancel状态的ContractPaymentDetail
		Set<ContractPaymentDetail> conList = new HashSet<>();
		for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetailList) {
			// 如果该付款的状态不是Cancel
			ContractPayment payment = contractPaymentService.findById(contractPaymentDetail.getPaymentId());
			if (payment != null && payment.getPaymentStatus().getId() != ItemConstants.ITEM_PAYMENT_CANCEL) {
				conList.add(contractPaymentDetail);
			}
		}
		if (conList.size() > 0) { // 该发票有关联 非Cancel状态的Payment 不能修改
			NotificationUtil.error("Payment has not been canceled, can not be canceled.");
			return;

		}

		// 校验offset
		List<ContractInvoiceOffset> contractInvoiceOffsets = contractInvoiceOffsetService
				.findByLinkContractInvoice(elementData);
		for (ContractInvoiceOffset contractInvoiceOffset : contractInvoiceOffsets) {
			if (!contractInvoiceOffset.getContractInvoice().getInvoiceStatusId()
					.equals(ItemEnum.getInstance().INV_STATUS_Cancel.getItem())) {
				NotificationUtil.error("Offset Invoice has not been canceled, can not be canceled.");
				return;
			}
		}

		// 没有关联非Cancel的payment
		elementData.setInvoiceStatusId(itemService.findById(ItemConstants.ITEM_INVOICE_CANCEL));
		elementData.setUpdateTime(new Date());
		elementData.setUpdateBy(getCurrentUser());
		contractInvoiceService.save(elementData);
		// 修改完成之后需刷新Table
		updateData();
		
		//撤销通知
		NoticeType noticeType = new NoticeType();
		noticeType.setId(1);
		noticeService.revokeByNoticeTypeAndNoticeDataId(noticeType, elementData.getId());

	}

	// 刷新数据
	private void updateData() {
		container.removeAllItems();
		container.addAll(sortInvoice(contractInvoiceService.findByContract(contract)));
	}

	public void initDate(Contract contract) {
		this.contract = contract;
		String statusinfo = "";
		if(contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_TERMINATE ){
			statusinfo = " <font style=\"color:red;\">"+"this Contract has been terminated!"+"</font>";
		}
		panel.setHeader("Contract Reference: " + contract.getContractId()+ statusinfo);
		container.removeAllItems();
		container.addAll(sortInvoice(contractInvoiceService.findByContract(contract)));

		if (contract.getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
			table.setVisibleColumns("invoiceRef", "invoiceTypeValue", "counterPartyValue", "paymentRole", "percentage", "amount",
					"currency", "status",  "paymentMode","PaymentStatus", "createDate", "supplierInvoiceNumber","linkdedInvoice", "detail", "Action");
		} else {
			table.setVisibleColumns("invoiceRef", "invoiceTypeValue", "counterPartyValue", "paymentRole", "percentage", "amount",
					"currency", "status",  "paymentMode","PaymentStatus", "createDate","linkdedInvoice", "detail", "Action");
		}

		//
		fileTemplateContainer.removeAllItems();
		List<FileTemplate> templateList = new ArrayList<>();
		List<FileTemplate> fileTemplateList = fileTemplateService.findAll();
		for (FileTemplate template : fileTemplateList) {
			if (template.getPath().startsWith("Cert")) {
				FileTemplate orginal = new FileTemplate();
				orginal.setId(template.getId());
				orginal.setName(WaterRemarkContract.OrginalWaterRemark + " " + template.getName());
				orginal.setPath(template.getPath());
				templateList.add(orginal);

				FileTemplate copy = new FileTemplate();
				copy.setId(template.getId() + 10000);
				copy.setName(WaterRemarkContract.CopyWaterRemark + " " + template.getName());
				copy.setPath(template.getPath());
				templateList.add(copy);
			}
		}
		fileTemplateContainer.addAll(templateList);
	}

	// 利用java8Stream排序Invoice，Cancel放在最后,杀鸡焉用宰牛刀
	private List<ContractInvoice> sortInvoice(List<ContractInvoice> invoices) {
		List<ContractInvoice> newInvoices = new ArrayList<>();

		newInvoices.addAll(invoices.stream()
				.filter((e) -> !e.getInvoiceStatusId().getId().equals(ItemEnum.getInstance().INV_STATUS_Cancel.getId()))
				.sorted(new Comparator<ContractInvoice>() {
					@Override
					public int compare(ContractInvoice o1, ContractInvoice o2) {
						return o1.getInvoiceStatusId().getId().compareTo(o2.getInvoiceStatusId().getId());
					}
				}).collect(Collectors.toList()));

		newInvoices.addAll(invoices.stream()
				.filter((e) -> e.getInvoiceStatusId().getId().equals(ItemEnum.getInstance().INV_STATUS_Cancel.getId()))
				.collect(Collectors.toList()));
		return newInvoices;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public AddContractInvoiceWindow getAddContractInvoiceWindow() {
		return addContractInvoiceWindow;
	}

	public void setAddContractInvoiceWindow(AddContractInvoiceWindow addContractInvoiceWindow) {
		this.addContractInvoiceWindow = addContractInvoiceWindow;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	@Override
	public void refresh() {
		// TODO Auto-generated method stub
		initDate(contract);
	}

}
