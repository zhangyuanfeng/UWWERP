package com.bpt.ui.view.physical.Contract.Payment;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.TrustReceiptService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.finance.payment.PaymentSearchView;
import com.bpt.ui.view.finance.payment.search.FinancePaymentSearch;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

/**
 * Payment 上传附件界面
 * 
 * @author 周昌旭
 *
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class UploadAttachmentWindow extends Window {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;

	private Button closeBtn;
	private Button submit;
	private ContractPayment contractPayment;
	private Upload upload;
	private Table fileTable;
	private FtpFileReceiver receiver;
	private ComboBox type;

	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private ContractPaymentService contractPaymentService;
	private ContractEventFileService contractEventFileService;
	private ItemService itemService;
	private ItemGroupService itemGroupService;
	public UploadAttachmentWindow(@Autowired ApplicationContext context) {
		super();
		center();
		setCaption(StringConstants.Attachment_upload);
		context.getBean(ItemService.class);
		context.getBean(BankAccountService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		itemService = context.getBean(ItemService.class);
		itemGroupService = context.getBean(ItemGroupService.class);
		context.getBean(TrustReceiptService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		ftpService = context.getBean(FtpService.class);
		receiver = new FtpFileReceiver();
		initUI();
		initEvent();
		setModal(true);

	}

	public void initUI() {
		Panel panel = new Panel();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		// 附件上传布局
		VerticalLayout fileLayout = buildFileLayout();
		mainLayout.addComponent(fileLayout);

		// 按钮
		closeBtn = new Button(StringConstants.Close);
		closeBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(closeBtn);
		mainLayout.setComponentAlignment(closeBtn, Alignment.MIDDLE_CENTER);
		setContent(panel);
	}

	// 附件布局
	private VerticalLayout buildFileLayout() {
		VerticalLayout main = new VerticalLayout();
		main.setSpacing(true);

		HorizontalLayout cssLayout = new HorizontalLayout();
		cssLayout.setWidth("1000");
		cssLayout.setSpacing(true);

		// 附件类型
		type = new ComboBox();
		ItemGroup group = itemGroupService.findByName(StringConstants.Attachment_Type);
		List<Item> itemList = itemService.findByItemGroup(group);
		BeanItemContainer<Item> itemContainer = new BeanItemContainer<Item>(Item.class);
		itemContainer.addAll(itemList);
		type.setContainerDataSource(itemContainer);
		type.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		type.setItemCaptionPropertyId("name");
		type.setNullSelectionItemId("");
		// 附件类型默认为MT
		Item itemType= ItemEnum.getInstance().CONTRACTEVENTFILE_TYPE_MT.getItem();
		type.setValue(itemType);
		cssLayout.addComponent(type);
		
		// 文档上传
		upload = new Upload(null, receiver);
		upload.setStyleName("upload-button");
		cssLayout.addComponent(upload);

		submit = new Button("Upload");
		submit.addStyleName("erp-btn erp-danger erp-btn-xs");
		submit.setWidth("100px");
		cssLayout.addComponent(submit);
		// 附件表格
		fileTable = new Table();
		fileTable.addStyleName("erp-table erp-table-striped");
		fileTable.setPageLength(5);
		fileTable.setWidth("100%");
		// 配置文件列表
		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		fileTable.setContainerDataSource(contractEventFileContainer);
		fileTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		fileTable.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		fileTable.setColumnHeader("status", StringConstants.STATUS);
		fileTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		fileTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		fileTable.setColumnHeader("action", StringConstants.ACTION);
		fileTable.addGeneratedColumn("attachmentType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getAttachmentType() != null) {
					return new Label(contractEventFile.getAttachmentType().getName());
				} else {
					return null;
				}

			}
		});
		fileTable.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getStatus() != null) {
					return new Label(contractEventFile.getStatus().getName());
				} else {
					return null;
				}
			}
		});
		fileTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() != null) {
					return new Label(contractEventFile.getUpLoadUser().getName());
				} else {
					return null;
				}
			}
		});
		fileTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;

				HorizontalLayout btnLayout = new HorizontalLayout();
				// 下载按钮
				Button downloadBtn = new Button();
				downloadBtn.setIcon(FontAwesome.DOWNLOAD);
				downloadBtn.addStyleName("erp-txt-blue");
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
				fileDownloader.extend(downloadBtn);

				// 删除按钮
				Button deleteBtn = new Button();
				deleteBtn.setIcon(FontAwesome.TRASH_O);
				deleteBtn.addStyleName("erp-txt-red");
				deleteBtn.addClickListener((e) -> {
					UI.getCurrent().addWindow(buildDeleteFile(contractEventFile));
				});
				btnLayout.addComponents(downloadBtn, deleteBtn);
				return btnLayout;
			}
		});

		fileTable.setVisibleColumns("fileName", "attachmentType", "status", "upLoadUser", "uploadTime", "action");
		main.addComponents(cssLayout, fileTable);
		return main;
	}
	public void initEvent() {
		
		this.addCloseListener((e)->{
			View currentView = UI.getCurrent().getNavigator().getCurrentView();
			
			if(currentView.getClass() == PaymentSearchView.class) {
				PaymentSearchView view = (PaymentSearchView) currentView;
				view.initData();
			}else if(currentView.getClass() == PaymentView.class) {
				PaymentView view = (PaymentView) currentView;
				view.initData();
			}
			
		});
		
		submit.addClickListener((e)->{
			upload.submitUpload();
		});
		
		// 文件上传按钮
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("Payment");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setEventLinkId(contractPayment.getId());
				// 附件类型
				Item itemType= (Item) type.getValue();
				contractEventFile.setAttachmentType(itemType);
				// 附件状态

				Item itemStatus= ItemEnum.getInstance().ATTACHMENT_STATUS_VALID.getItem();

				contractEventFile.setStatus(itemStatus);

				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						
						contractEventFileService.save(contractEventFile);

						
						// 提示信息
						NotificationUtil.success(StringConstants.UPLOAD_SUCCESS);
						// 刷新附件表格
						initFileTable();
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
					}

				}else{
					NotificationUtil.error(StringConstants.UPLOAD_ERR);
				}
			}
		});

		closeBtn.addClickListener(e -> {
			submitAfter();
		});
	}

	private void initFileTable() {
		List<ContractEventFile> contractEventFileList = contractEventFileService
				.findByEventLinkTypeAndEventLinkId("Payment", contractPayment.getId());
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
	}

	public MessageBox buildDeleteFile(ContractEventFile contractEventFile) {
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete this file ？");
		box.setYesBtnEvent(e -> {// 删除

			try {
				ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
				// 从数据库删除
				contractEventFileService.delete(contractEventFile);
				// 刷新
				initFileTable();
				box.close();
				NotificationUtil.error("Delete successfully !");
			} catch (Exception e1) {
				NotificationUtil.error(e1.getMessage());
				return;
			}

			
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;

	}

	// 初始化信(上方显示基本信息，下面显示要修改的信息)
	public void initData(ContractPayment contractPayment) {
		this.contractPayment = contractPaymentService.findById(contractPayment.getId());

		// 初始化文件表格
		initFileTable();
	}

	public ContractPayment getContractPayment() {
		return this.contractPayment;

	}

	// 获取当前用户
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void submitAfter() {
		close();
	
	}

}
