package com.bpt.ui.view.physical.Contract.transfer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferDetail;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BLTransferDetailService;
import com.bpt.service.BLTransferMappingService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.ui.view.physical.Contract.transfer.template.ConfirmationReceipt;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseBLTransferWindow extends Window {
	@Autowired
	private BLTransferDetailService bLTransferDetailService;
	@Autowired
	private BLTransferMappingService blTransferMappingService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	
	private Label transferRefValue;
	private Label contractRefValue;
	private Label operationUserValue;
	private Label finaceUserValue;
	private Label statusValue;
	private Label sendDateValue;
	private Label transferTypeValue;
	private Label dhlNoValue;
	private Label notesValue;

	private SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");
	private BeanItemContainer<BLTransferDetail> container;
	private BeanItemContainer<BLTransferMapping> blTransferMappingContainer;

	private Button downloadBtn;
	
	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;

	public void initData(BLTransfer bLTransfer) {
		transferRefValue.setValue(bLTransfer.getTransferRef());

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

		notesValue.setValue(StringUtils.ObjectToString(bLTransfer.getNotes()));

		Item vnEvent = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

		blTransferMappingContainer.removeAllItems();
		List<BLTransferMapping> maps = blTransferMappingService.findByBLTransferMapping(bLTransfer);
		for (BLTransferMapping map : maps) {
			BLResourceMapping bl = blResourceMappingService.findByLadingbill(map.getLadingBillId());
			if (bl != null && bl.getContractResource() != null) {
				map.setCommodity(commodityService.findById(bl.getContractResource().getCommodityId()));
				map.setVessel(bl.getContractResource().getShipName());
			}

			blTransferMappingContainer.addItem(map);
		}

		container.addAll(bLTransferDetailService.findByBLTransfer(bLTransfer));

		StreamSourceAsWordTemplate wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
		ConfirmationReceipt confirmationReceipt = context.getBean(ConfirmationReceipt.class);

		// 根据合同数据以及模板文件，进行初始化
		if(bLTransfer.getContract()!=null&&bLTransfer.getContract().getProfitCenter()!=null&&bLTransfer.getContract().getProfitCenter().getId().intValue()==40) {
			wordTemplate.initData(confirmationReceipt.getConfig(bLTransfer), "Confirmation_Receipt.docx");
		}else {
			wordTemplate.initData(confirmationReceipt.getConfig(bLTransfer), "Confirmation_Receipt_SK.docx");
		}
		
		DownloaderUtil confirmationReceiptDownloader = new DownloaderUtil(wordTemplate,
				bLTransfer.getTransferRef() + "_Confirmation_Receipt.docx");
		confirmationReceiptDownloader.extend(downloadBtn);
		
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {

				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setEventLinkType("BLTransfer");
				contractEventFile.setEventLinkId(bLTransfer.getId());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setAttachmentType(ItemEnum.getInstance().ATTACHMENT_TYPE_BL_CONFIRM.getItem());
				contractEventFile.setUpLoadUser(getCurrentUser());
				
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						
						contractEventFileService.save(contractEventFile);
						
						BLTransferDetail blTransferDetail = new BLTransferDetail();
						blTransferDetail.setbLTransfer(bLTransfer);
						blTransferDetail.setContractEventFile(contractEventFile);
						
						bLTransferDetailService.save(blTransferDetail);
						
						container.addBean(blTransferDetail);
						
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
					}

				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}

			}

			private User getCurrentUser() {
				return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
			}
		});
	}

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setModal(true);
		center();
		setCaption(StringConstants.Browse_BLTransfer);

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("1000px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 输入组件
		GridLayout gridLayout = buildGridLayout();
		mainLayout.addComponent(gridLayout);
		
		Table laindTable = buildLaindTable();
		mainLayout.addComponents(laindTable);

		// 下载按钮
		downloadBtn = new Button("Download : Generate Letter");
		downloadBtn.addStyleName("erp-btn erp-primary");
		downloadBtn.setIcon(FontAwesome.DOWNLOAD);
		mainLayout.addComponents(downloadBtn);
		mainLayout.setComponentAlignment(downloadBtn, Alignment.MIDDLE_RIGHT);
		//downloadBtn.setVisible(false);

		//上传附件
		mainLayout.addComponent(buildUploadLayout());
		
		Table table = buildTable();
		mainLayout.addComponents(table);
	}
	
	private VerticalLayout buildUploadLayout() {
		VerticalLayout uploadlayout = new VerticalLayout();
		uploadlayout.setSpacing(true);
		
		Label name = new Label("Upload BL Transfer Confirm File");

		receiver = new FtpFileReceiver();

		// 点击上传
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");
			
		uploadlayout.addComponents(name, upload);
		
		return uploadlayout;
	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 8);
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

		// 操作人员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		operationUserLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(operationUserLabel, 0, 1);

		operationUserValue = new Label();
		operationUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(operationUserValue, 1, 1);

		// 操作人员
		Label finaceUserLabel = new Label(StringConstants.FINACE_USER);
		finaceUserLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(finaceUserLabel, 2, 1);

		finaceUserValue = new Label();
		finaceUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(finaceUserValue, 3, 1);

		// 状态
		Label statusLabel = new Label(StringConstants.STATUS);
		statusLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(statusLabel, 0, 2);

		statusValue = new Label();
		statusValue.addStyleName("erp-form-control");
		gridLayout.addComponent(statusValue, 1, 2);

		// 发送日期
		Label sendDateLabel = new Label(StringConstants.SEND_DATE);
		sendDateLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(sendDateLabel, 2, 2);

		sendDateValue = new Label();
		sendDateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(sendDateValue, 3, 2);

		// 类型
		Label transferTypeLabel = new Label(StringConstants.TRANSFER_TYPE);
		transferTypeLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(transferTypeLabel, 0, 3);

		transferTypeValue = new Label();
		transferTypeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(transferTypeValue, 1, 3);

		// dhl_no
		Label dhlNoLabel = new Label(StringConstants.DHL_NO);
		dhlNoLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(dhlNoLabel, 2, 3);

		dhlNoValue = new Label();
		dhlNoValue.addStyleName("erp-form-control");
		gridLayout.addComponent(dhlNoValue, 3, 3);

		// notes
		Label notesLabel = new Label(StringConstants.Notes);
		notesLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(notesLabel, 0, 4);

		notesValue = new Label();
		notesValue.addStyleName("erp-form-control");
		gridLayout.addComponent(notesValue, 1, 4, 3, 4);

		return gridLayout;
	}

	private Table buildTable() {
		Table table = new Table();
		table.setWidth("100%");
		table.setPageLength(3);
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<>(BLTransferDetail.class);
		table.setContainerDataSource(container);
		
		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;

				Button download = new Button(StringConstants.DOWNLOAD);
				download.addStyleName("link");

				ContractEventFile contractEventFile = bLTransferDetail.getContractEventFile();
				// 为组件绑定下载事件
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();

				StreamSource streamSource = new StreamSource() {

					@Override
					public InputStream getStream() {
						ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
						try {
							ftpService.retrieveFile("EventFile", newName, outputStream);
							return new ByteArrayInputStream(outputStream.toByteArray());
						} catch (Exception e) {
							NotificationUtil.error(e.getMessage());
							return null;
						}						
					}
				};
				
				FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				fileDownloader.extend(download);
				return download;
			}
		});
		
		table.addGeneratedColumn("fileName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getFileName() == null)
					return null;
				return new Label(bLTransferDetail.getContractEventFile().getFileName());
			}
		});
		
		table.addGeneratedColumn("fileType", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getAttachmentType() == null)
					return null;
				return new Label(bLTransferDetail.getContractEventFile().getAttachmentType().getName());
			}
		});
		
		table.addGeneratedColumn("fileDescription", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getFileDescription() == null)
					return null;
				return new Label(bLTransferDetail.getContractEventFile().getFileDescription());
			}
		});
		table.addGeneratedColumn("uploadTime", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getUploadTime() == null)
					return null;
				return new Label(formater.format(bLTransferDetail.getContractEventFile().getUploadTime()));
			}
		});

		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.DESCRIPTION);
		table.setColumnHeader("uploadTime", StringConstants.DATE);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setVisibleColumns("fileName", "fileType","fileDescription", "uploadTime", "action");
		return table;
	}

	private Table buildLaindTable() {
		Table lbTable = new Table();
		lbTable.setWidth("100%");
		lbTable.setPageLength(3);
		lbTable.addStyleName("erp-table erp-table-striped");

		blTransferMappingContainer = new BeanItemContainer<>(BLTransferMapping.class);
		lbTable.setContainerDataSource(blTransferMappingContainer);

		lbTable.addGeneratedColumn("ladingBillRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				return new Label(blTransferMapping.getLadingBillId().getBlRef());
			}
		});

		lbTable.addGeneratedColumn("commodity", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getCommodity() == null)
					return null;
				else
					return new Label(blTransferMapping.getCommodity().getName());
			}
		});

		lbTable.addGeneratedColumn("vessel", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getVessel() == null)
					return null;
				else
					return new Label(blTransferMapping.getVessel());
			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		lbTable.addGeneratedColumn("issueDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getIssueDate() == null)
					return null;
				else
					return new Label(sdf.format(blTransferMapping.getLadingBillId().getIssueDate()));
			}
		});

		lbTable.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getWeight() == null)
					return null;
				else
					return new Label(NumberUtils.toString(blTransferMapping.getLadingBillId().getWeight(), true));
			}
		});

		lbTable.addGeneratedColumn("dischargePort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getDischargePort() == null)
					return null;
				else
					return new Label(blTransferMapping.getLadingBillId().getDischargePort().getName());
			}
		});

		lbTable.addGeneratedColumn("loadingPort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getLoadingPort() == null)
					return null;
				else
					return new Label(blTransferMapping.getLadingBillId().getLoadingPort().getName());
			}
		});

		lbTable.setColumnHeader("ladingBillRef", StringConstants.LADING_BILL_REF);
		lbTable.setColumnHeader("commodity", StringConstants.COMMODITY);
		lbTable.setColumnHeader("vessel", StringConstants.Vessel);
		lbTable.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		lbTable.setColumnHeader("weight", StringConstants.BL_WEIGHT);
		lbTable.setColumnHeader("dischargePort", StringConstants.BL_DISCHARGE_PORT);
		lbTable.setColumnHeader("loadingPort", StringConstants.LOADING_PORT);
		lbTable.setColumnHeader("action", StringConstants.ACTION);

		lbTable.setVisibleColumns("ladingBillRef", "commodity", "vessel", "issueDate", "weight", "dischargePort",
				"loadingPort");

		return lbTable;

	}

}
