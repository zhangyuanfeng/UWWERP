package com.bpt.ui.view.message;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contractresource;
import com.bpt.entity.EmailLog;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.EmailLogService;
import com.bpt.service.email.Email;
import com.bpt.service.email.EmailService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.physical.Contract.Event.ContractDetailEventView;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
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
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.RichTextArea;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SendEmailWindow extends Window {

	private TextField emailSubject;
	private TextField emailAddresses;
	private TextField emailCCAddresses;
	private RichTextArea emailContent;
	private Table attachmentTable;
	private VerticalLayout emailLogLayout;

	private BeanItemContainer<Attachment> container;

	private Button sendBtn;
	private ConfirmButton cancleBtn;

	@Autowired
	private EmailService emailService;
	@Autowired
	private EmailLogService emailLogService;
	@Autowired
	private ContractresourceService contractresourceService;

	private EmailDataSource emailDataSource;
	private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	private final Logger logger = LoggerFactory.getLogger(SendEmailWindow.class);

	// 控制是否显示
	private HorizontalLayout btnLayout;
	private Upload upload;

	public SendEmailWindow() {

	}

	public SendEmailWindow(EmailDataSource emailDataSource) {
		this.emailDataSource = emailDataSource;
	}

	@PostConstruct
	private void init() {
		center();
		setModal(true);
		setCaption("<b>" + StringConstants.SEND_EMAIL + "</b>");
		setCaptionAsHtml(true);

		setWidth("1000px");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		Panel panel = new Panel();
		panel.setHeight("580px");
		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");
		mainLayout.addComponent(panel);
		mainLayout.setExpandRatio(panel, 1.0f);

		VerticalLayout emailLayout = buildEmailLayout();
		panel.setContent(emailLayout);

		btnLayout = buildBtn();
		mainLayout.addComponent(btnLayout);

		initData();
	}

	private void initData() {
		if (emailDataSource == null)
			return;

		emailSubject.setValue(emailDataSource.getSubjetct());

		emailAddresses.setValue(ItemEnum.getInstance().EMAIL_RECEIVER_DEFAULT_RECEIVER.getItem().getDescription());

		StringBuffer contentBuffer = new StringBuffer();

		List<String> content = emailDataSource.getContent();
		for (String line : content) {
			contentBuffer.append(line);
			contentBuffer.append("<br>");
		}

		contentBuffer.append("------------------").append("<br>");
		contentBuffer.append(getCurrentUser().getUserid()).append("<br>").append("<br>");

		if (emailDataSource.getLinkId() != null) {
			List<EmailLog> emailLogs = emailLogService.findByLinkId(emailDataSource.getLinkId());
			for (EmailLog emailLog : emailLogs) {
				contentBuffer.append(emailLog.getContent());
			}
		}

		emailContent.setValue(contentBuffer.toString());

		// 附件
		container.addAll(emailDataSource.getAttachments());
	}

	private HorizontalLayout buildBtn() {
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);

		String width = "300px";
		// 发送按钮
		sendBtn = new Button(StringConstants.SEND);
		sendBtn.setWidth(width);
		// sendBtn.setImmediate(true);
		mainLayout.addComponent(sendBtn);
		mainLayout.setComponentAlignment(sendBtn, Alignment.MIDDLE_CENTER);
		sendBtn.setIcon(FontAwesome.SEND_O);
		sendBtn.addStyleName("erp-btn erp-primary erp-mr-10");
		sendBtn.addClickListener((e) -> {
			sendEmail();
		});

		cancleBtn = new ConfirmButton(StringConstants.Cancel);
		cancleBtn.setInfo("Do you want to cancle this operation?");
		cancleBtn.setWidth(width);
		mainLayout.addComponent(cancleBtn);
		mainLayout.setComponentAlignment(cancleBtn, Alignment.MIDDLE_CENTER);
		cancleBtn.setIcon(FontAwesome.ERASER);
		cancleBtn.addStyleName("erp-btn erp-dark erp-mr-10");
		cancleBtn.addClickListener((e) -> {
			close();
		});
		return mainLayout;
	}

	private VerticalLayout buildEmailLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		// 主题
		emailSubject = new TextField(StringConstants.SUBJECT);
		emailSubject.setInputPrompt(StringConstants.SUBJECT);
		emailSubject.setWidth("100%");
		mainLayout.addComponent(emailSubject);

		emailAddresses = new TextField(StringConstants.EMAIL_ADDRESSES);
		emailAddresses.setSizeFull();
		emailAddresses.setInputPrompt(StringConstants.EMAIL_ADDRESSES_INPUT_PROMPT);
		emailAddresses.setWidth("100%");
		mainLayout.addComponent(emailAddresses);
		
		emailCCAddresses = new TextField(StringConstants.EMAIL_CC_ADDRESSES);
		emailCCAddresses.setSizeFull();
		emailCCAddresses.setInputPrompt(StringConstants.EMAIL_ADDRESSES_INPUT_PROMPT);
		emailCCAddresses.setWidth("100%");
		mainLayout.addComponent(emailCCAddresses);

		// 邮件内容
		emailContent = new RichTextArea(StringConstants.CONTENT);
		emailContent.setWidth("100%");
		emailContent.setHeight("450px");
		mainLayout.addComponent(emailContent);

		upload = buildUpload();
		mainLayout.addComponent(upload);

		buildAttachmentTable();
		attachmentTable.setWidth("100%");
		mainLayout.addComponent(attachmentTable);

		emailLogLayout = new VerticalLayout();
		emailLogLayout.setSpacing(true);
		mainLayout.addComponent(emailLogLayout);

		return mainLayout;
	}

	private Upload buildUpload() {
		FtpFileReceiver receiver = new FtpFileReceiver();
		Upload upload = new Upload("Add a Attachment", receiver);
		upload.addStyleName("erp-primary");
		upload.addSucceededListener((e) -> {
			Attachment attachment = new Attachment();
			attachment.setFileName(receiver.getOldName());
			attachment.setData(receiver.getFos().toByteArray());
			container.addItem(attachment);
			NotificationUtil.success("Lucky, upload succeeded!");
		});
		upload.addFailedListener((e) -> {
			NotificationUtil.error("UnLucky, upload failed!");
		});
		return upload;
	}

	private void buildAttachmentTable() {
		attachmentTable = new Table();
		attachmentTable.addStyleName("erp-table");

		attachmentTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		attachmentTable.setColumnHeader("action", StringConstants.ACTION);

		container = new BeanItemContainer<>(Attachment.class);
		attachmentTable.setContainerDataSource(container);

		attachmentTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Attachment attachment = (Attachment) itemId;

				HorizontalLayout layout = new HorizontalLayout();

				Button downloadBtn = new Button(FontAwesome.DOWNLOAD);
				layout.addComponent(downloadBtn);
				FileDownloader downloader = new FileDownloader(new StreamResource(new StreamSource() {
					@Override
					public InputStream getStream() {
						return new ByteArrayInputStream(attachment.getData());
					}
				}, attachment.getFileName()));
				downloader.extend(downloadBtn);

				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				layout.addComponent(deleteBtn);
				deleteBtn.addClickListener((e) -> {
					container.removeItem(attachment);
				});

				return layout;
			}
		});
		attachmentTable.setVisibleColumns("fileName", "action");
		attachmentTable.setPageLength(2);
	}

	public void setAddress(String address) {
		emailAddresses.setValue(address);
	}
	
	public void setCCAddress(String address) {
		emailCCAddresses.setValue(address);
	}

	private void sendEmail() {
		sendBtn.setEnabled(false);

		String subject = emailSubject.getValue();
		String addresses = emailAddresses.getValue();
		String ccaddresses = emailCCAddresses.getValue();
		String content = emailContent.getValue();

		if (subject.isEmpty()) {
			NotificationUtil.error("Please input the subject!");
			sendBtn.setEnabled(true);
			return;
		}
		if (addresses.isEmpty()) {
			NotificationUtil.error("Please input the addresses!");
			sendBtn.setEnabled(true);
			return;
		}

		if (content.isEmpty()) {
			NotificationUtil.error("Please input the content!");
			sendBtn.setEnabled(true);
			return;
		}

		String[] addressesArray = addresses.split(";");
		if (addressesArray.length == 0) {
			NotificationUtil.error("Please input the right addresses!");
			sendBtn.setEnabled(true);
			return;
		}
		List<String> addressesList = Arrays.asList(addressesArray);
		
		String[] addressesCCArray = ccaddresses.split(";");
		List<String> addressesCCList = Arrays.asList(addressesCCArray);

		try {
			// 发送附件
			Email email = new Email();
			email.setSubject(subject);
			email.setContent(content);
			email.addAttachments(container.getItemIds());
			emailService.sendEmail(email, addressesList,addressesCCList);

			// 生成日志
			Date sendDate = new Date();
			User sendUser = getCurrentUser();
			String linkType = emailDataSource.getLinkType();

			List<Integer> linkIds = new ArrayList<>();
			if (linkType.equals("Resource")) {
				// 对于Resource，将该邮件存储到关联的每一个资源上
				Contractresource resource = contractresourceService.findById(emailDataSource.getLinkId());
				List<Contractresource> contractresources = contractresourceService
						.findSameVesselResourceByResource(resource);
				for (Contractresource contractresource : contractresources)
					linkIds.add(contractresource.getId());
			} else {
				linkIds.add(emailDataSource.getLinkId());
			}

			for (Integer linkId : linkIds) {
				EmailLog emailLog = new EmailLog();
				emailLog.setContent(content);
				emailLog.setSubject(subject);
				emailLog.setSendTime(sendDate);
				emailLog.setSendUser(sendUser);
				emailLog.setLinkType(linkType);
				emailLog.setLinkId(linkId);
				emailLogService.save(emailLog);
			}
			NotificationUtil.success("Send success!");
			close();
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
			NotificationUtil.error("Send Failed!");
			sendBtn.setEnabled(true);
		}
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public interface EmailDataSource {
		// 获取主题
		public String getSubjetct();

		// 获取内容，每个字符串代表一段文本内容
		public List<String> getContent();

		// 附件
		public default List<Attachment> getAttachments() {
			return new ArrayList<>();
		}

		public default Integer getLinkId() {
			return null;
		}

		public default String getLinkType() {
			return null;
		}
	}

	public void setReadOnly(boolean isReadOnly) {
		if (isReadOnly) {
			btnLayout.setVisible(false);
			upload.setVisible(false);
			attachmentTable.setVisible(false);
		}
	}
}
