package com.bpt.ui.view.filecenter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.UUID;
import java.util.Vector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractConfirmedTransfer;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Port;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.User;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Event.Laytime.LayTimeView;
import com.bpt.ui.view.physical.Contract.Event.LoadingQuantity.LoadingQuantityView;
import com.bpt.ui.view.physical.Contract.Event.VesselMovement.VesselMovementView;
import com.bpt.ui.view.physical.Contract.Event.VesselNomination.VesselNominationView;
import com.bpt.ui.view.physical.Contract.Event.dischargePortNor.DischargePortNorCard;
import com.bpt.ui.view.physical.Contract.Event.disportDeclaration.DisportDeclarationEventView;
import com.bpt.ui.view.physical.Contract.Event.template.DownloaderCertFile;
import com.bpt.ui.view.physical.Contract.Event.transfer.TransferCard;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractExcelTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractWordTemplate;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.WaterRemarkContract;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddFileWindow extends Window {


	private Button submit;
	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;

	private ContractEventFileService contractEventFileService;

	private FileTemplateService fileTemplateService;

	private ApplicationContext context;
	private FtpService ftpService;
	
	private Integer fileTypeId;
	
	private TextField fileDesc;
	
	private FileSheet view; 

	private final Logger logger = LoggerFactory.getLogger(AddFileWindow.class);

	public AddFileWindow(@Autowired ApplicationContext context) {
		super();
		this.context = context;

		center();
		ftpService = context.getBean(FtpService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		fileTemplateService = context.getBean(FileTemplateService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		fileDesc = new TextField();
		fileDesc.setCaption(StringConstants.File_Description);
		
		
		mainLayout.addComponents(fileDesc);
		
		Label name = new Label(StringConstants.FILE_TEMPLATE_UPLOAD);

		receiver = new FtpFileReceiver();
		
		// 点击上传
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		mainLayout.addComponents(name, upload);
		
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
		initEvent();
	}


	private void initEvent() {
	
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				if(fileDesc.getValue()==null || fileDesc.getValue().isEmpty()){
					NotificationUtil.error("Please enter file description. ");
					return;
				}
				
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setEventLinkType(StringConstants.FILE_TEMPLATE_TYPE);
				contractEventFile.setEventLinkId(fileTypeId);
				contractEventFile.setFileDescription(fileDesc.getValue());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setUpLoadUser(getCurrentUser());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {
	
					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
						return;
					}

					contractEventFileService.save(contractEventFile);
					close();
					view.refresh();
					logger.debug(contractEventFile.getFileName() + "上传成功！更名为:->" + contractEventFile.getFileLocation());
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}
			}
			private User getCurrentUser() {
				return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
			}
		});

	}

	public void initData(Integer fileTypeId,FileSheet view) {
		this.fileTypeId = fileTypeId;
		this.view = view;
	}





}
