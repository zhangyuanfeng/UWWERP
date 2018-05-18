package com.bpt.activiti.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.apache.commons.codec.binary.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Loi;
import com.bpt.entity.LoiDetail;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LoiDetailService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.loi.LoiDetailCard;
import com.bpt.ui.view.physical.Contract.loi.template.BHPLOI;
import com.bpt.ui.view.physical.Contract.loi.template.FMGLOIBL;
import com.bpt.ui.view.physical.Contract.loi.template.FMGLOIBLs;
import com.bpt.ui.view.physical.Contract.loi.template.WordStreamSource;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ConfirmLoiView extends CustomComponent {

	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private LoiDetailService loiDetailService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private FtpService ftpService;
	private VerticalLayout cardsLayout;

	private ComboBox importDeliverValue;
	private ComboBox importIssuerValue;
	private TextField remarkValue;

	private Loi loi;
	private Contract contract;

	private Table attachmentTable;
	private Upload upload;
	private BeanItemContainer<ContractEventFile> loiEventFileContainer;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private Map<ContractEventFile, byte[]> contractEventFileMap = new HashMap<>();

	private ComboBox fileNameValue;
	private VerticalLayout btLayout;

	@Autowired
	private ContractEventFileService contractEventFileService;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ApplicationConfiguration appConfig;
	@PostConstruct
	private void init() {
		initUI();
	}

	public void initData(Loi loi) {
		appConfig = context.getBean(ApplicationConfiguration.class);
		this.loi = loi;
		if (loi.getContract() != null)
			this.contract = loi.getContract();

		Item nominationEvent = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();
		Item movementEvent = ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem();

		Set<Integer> lcStatusSet = new HashSet<>();
		lcStatusSet.add(ItemEnum.getInstance().LC_BANK_CANCEL.getId());
		lcStatusSet.add(ItemEnum.getInstance().LC_BANK_REJECT.getId());

		Map<String, LoiDetail> loiDetailMap = new HashMap<>();

		List<LoiDetail> loiDetailList = loiDetailService.findByLoi(loi);

		for (LoiDetail tmp : loiDetailList) {
			if (tmp.getResource() == null)
				continue;

			Contractresource contractresource = tmp.getResource();

			LoiDetail detailtmp = new LoiDetail();

			detailtmp.setResource(contractresource);

			List<ContractShipmentEvent> shipmentEventList = contractShipmentEventService
					.findByContractresourceAndEventId(contractresource, nominationEvent);
			if (!ObjectUtils.isEmpty(shipmentEventList)) {
				for (ContractShipmentEvent shipmentEvent : shipmentEventList) {
					if (detailtmp.getVessel() == null) {
						detailtmp.setVessel(shipmentEvent.getVessel());
					}
				}
			}

			shipmentEventList = contractShipmentEventService.findByContractresourceAndEventId(contractresource,
					movementEvent);
			if (!ObjectUtils.isEmpty(shipmentEventList)) {
				detailtmp.setMovement(shipmentEventList.get(0));
			}

			String key = contractresource.getId().toString();

			List<DisportDeclaration> ddList = disportDeclarationService
					.findByResourceCounterpartyResource(contractresource);
			if (!ObjectUtils.isEmpty(ddList)) {
				for (DisportDeclaration dd : ddList) {
					LoiDetail detail = new LoiDetail();

					BeanUtils.copyProperties(detailtmp, detail);

					detail.setDisport(dd.getPort());

					if (dd.getDisportAgent() != null) {
						detail.setAgent(dd.getDisportAgent());
					}

					if (dd.getAgentNominator() != null) {
						detail.setAgentNomination(dd.getAgentNominator());
					}

					key = contractresource.getId().toString() + "_"
							+ (dd.getPort() == null ? "" : dd.getPort().getId().toString());

					List<BLDDMapping> blddList = blDDMappingService.findByDisportDeclaration(dd);
					if (!ObjectUtils.isEmpty(ddList)) {
						StringBuffer blAmount = new StringBuffer();
						for (BLDDMapping bldd : blddList) {
							blAmount.append(blAmount.length() == 0 ? "" : "/ ")
									.append(NumberUtils.numberToString(bldd.getAmount()));

							String uint = "WMT";
							if (contractresource.getUint() != null)
								uint = contractresource.getUint().getName();

							blAmount.append(uint);
						}

						detail.setBlAmount(blAmount.toString());

						Set<String> counterpartySet = new HashSet<>();
						for (BLDDMapping bldd : blddList) {
							LoiDetail loiDetail = new LoiDetail();

							BeanUtils.copyProperties(detail, loiDetail);

							if (bldd.getBl() != null) {
								loiDetail.setBlDate(bldd.getBl().getIssueDate());
							}

							Company counterparty = null;

							if (bldd.getDisportDeclaration().getResource() != null
									&& bldd.getDisportDeclaration().getResource().getContract() != null) {
								Contractresource resource = bldd.getDisportDeclaration().getResource();
								counterparty = resource.getContract().getCounterpartyId();

								loiDetail.setCounterparty(counterparty);

								loiDetail.setLcCounterparty(counterparty);

								List<LcResourceMapping> lcResourceMappings = lcResourceService.findByResource(resource);
								for (LcResourceMapping lcMap : lcResourceMappings) {
									if (!lcStatusSet.contains(lcMap.getLetterofcredit().getStatus().getId())) {
										loiDetail.setLcStatus(lcMap.getLetterofcredit().getStatus());
									}
								}

								loiDetail.setIssuer(counterparty);
								loiDetail.setDeliver(counterparty);
							}

							String id = "";
							id = counterparty.getId().toString();
							if (!counterpartySet.contains(id)) {
								counterpartySet.add(id);

								key = contractresource.getId().toString() + "_"
										+ (dd.getPort() == null ? "" : dd.getPort().getId().toString()) + "_" + id;

								loiDetailMap.put(key, loiDetail);
							}
						} // for(BLDDMapping bldd : blddList)
					} else {
						key = contractresource.getId().toString() + "_"
								+ (dd.getPort() == null ? "" : dd.getPort().getId().toString()) + "_";
						loiDetailMap.put(key, detail);
					}
				} // for(DisportDeclaration dd : ddList)
			} else {
				key = contractresource.getId().toString() + "_" + "_";
				loiDetailMap.put(key, detailtmp);
			}
		}

		cardsLayout.removeAllComponents();
		for (LoiDetail detail : loiDetailList) {
			StringBuffer key = new StringBuffer();

			if (detail.getResource() != null) {
				key.append(detail.getResource().getId().toString());
			}

			if (detail.getDisport() != null) {
				key.append("_").append(detail.getDisport().getId().toString());
			} else {
				key.append("_");
			}

			if (detail.getCounterparty() != null) {
				key.append("_").append(detail.getCounterparty().getId().toString());
			} else {
				key.append("_");
			}

			LoiDetail tmp = loiDetailMap.get(key.toString());

			LoiDetail loiDetail = new LoiDetail();

			if (tmp == null) {
				BeanUtils.copyProperties(detail, loiDetail);
			} else {
				BeanUtils.copyProperties(tmp, loiDetail);

				loiDetail.setLoi(detail.getLoi());
				loiDetail.setIssuer(detail.getIssuer());
				loiDetail.setDeliver(detail.getDeliver());
			}

			LoiDetailCard card = context.getBean(LoiDetailCard.class);
			card.initData(loiDetail, null);
			card.getSelect().setVisible(false);
			card.getIssuerValue().setEnabled(false);
			card.getDeliverValue().setEnabled(false);

			cardsLayout.addComponent(card);
		}

		if (loi.getRemark() != null) {
			remarkValue.setValue(loi.getRemark());
		} else {
			remarkValue.setValue("");
		}

		if (loi.getImportIssuer() != null) {
			importIssuerValue.setValue(loi.getImportIssuer());
		} else {
			Company intLE = appConfig.getDefaultIntLE();

			importIssuerValue.setValue(intLE);
		}

		if (loi.getImportDeliver() != null) {
			importDeliverValue.setValue(loi.getImportDeliver());
		} else {
			importDeliverValue.setValue(contract.getCounterpartyId());
		}

		fileNameValue.removeAllItems();
		btLayout.removeAllComponents();

		List<String> nameList = new ArrayList<>();
		nameList.add("BHP_LOI_PSU.docx");
		nameList.add("BHP_LOI_RGL.docx");
		nameList.add("FMG_LOI_OneBL.docx");
		nameList.add("FMG_LOI_MoreBL.docx");

		Button bt = new Button(StringConstants.DOWNLOAD);
		btLayout.addComponents(bt);
		bt.addStyleName("erp-btn erp-primary");
		bt.setVisible(true);

		bt.addClickListener(e -> {
			setDownloadBTHide(btLayout);
			bt.setVisible(true);

			if (fileNameValue.getValue() == null) {
				NotificationUtil.error("Please select file template.");
				return;
			}
		});

		for (String fileNmae : nameList) {
			fileNameValue.addItem(fileNmae);
			fileNameValue.setItemCaption(fileNmae, fileNmae);

			Button downloadFile = new Button(StringConstants.DOWNLOAD);
			btLayout.addComponents(downloadFile);
			downloadFile.addStyleName("erp-btn erp-primary");
			downloadFile.setVisible(false);
			downloadFile.setId(fileNmae);

			download(fileNmae, downloadFile);
		}

		// 显示该payment的附件
		attachmentTable.setPageLength(attachmentTable.getItemIds().size());
		loiEventFileContainer.removeAllItems();
		// 查询该合同的附件
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("LOI", loi.getId());
		contractEventFileList.clear();
		contractEventFileList.addAll(list);
		loiEventFileContainer.addAll(contractEventFileList);
	}

	private void initUI() {
		Panel panel = new Panel();
		setCompositionRoot(panel);
		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		cardsLayout = new VerticalLayout();
		mainLayout.addComponent(cardsLayout);

		cardsLayout.setWidth("100%");
		cardsLayout.setSpacing(true);

		// 输入组件
		ERPPanel basicInfoPanel = new ERPPanel();
		mainLayout.addComponent(basicInfoPanel);

		basicInfoPanel.getPanelHeader().setVisible(false);

		GridLayout gridLayout = buildGridLayout();
		basicInfoPanel.addBodyContent(gridLayout);

		HorizontalLayout horizontalLayout = new HorizontalLayout();
		mainLayout.addComponents(horizontalLayout);

		horizontalLayout.setWidth("100%");

		Label name = new Label(StringConstants.Attachment_upload);
		horizontalLayout.addComponents(name);
		horizontalLayout.setComponentAlignment(name, Alignment.MIDDLE_LEFT);

		// 下载按钮
		HorizontalLayout actionLayout = new HorizontalLayout();
		horizontalLayout.addComponents(actionLayout);
		horizontalLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_RIGHT);

		actionLayout.addStyleName("erp-mr-5");

		actionLayout.addComponent(new Label("File Template　"));
		fileNameValue = new ComboBox();
		actionLayout.addComponents(fileNameValue);
		actionLayout.setComponentAlignment(fileNameValue, Alignment.MIDDLE_CENTER);

		fileNameValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		fileNameValue.setNullSelectionAllowed(false);

		btLayout = new VerticalLayout();
		btLayout.removeAllComponents();
		actionLayout.addComponents(btLayout);

		Button bt = new Button(StringConstants.DOWNLOAD);
		btLayout.addComponents(bt);
		bt.addStyleName("erp-btn erp-primary");
		bt.setVisible(true);

		bt.addClickListener(e -> {
			setDownloadBTHide(btLayout);
			bt.setVisible(true);

			if (fileNameValue.getValue() == null) {
				NotificationUtil.error("Please select file template.");
				return;
			}
		});

		fileNameValue.addValueChangeListener(e -> {
			setDownloadBTHide(btLayout);

			if (fileNameValue.getValue() == null) {
				NotificationUtil.error("Please select file template.");

				bt.setVisible(true);

				return;
			}

			bt.setVisible(false);

			int size = btLayout.getComponentCount();
			for (int i = 0; i < size; i++) {
				com.vaadin.ui.Component component = btLayout.getComponent(i);
				if (StringUtils.equals(component.getId(), (String) fileNameValue.getValue())) {
					component.setVisible(true);
					return;
				}
			}
		});

		// 附件上传主布局
		VerticalLayout attachmentLayout = new VerticalLayout();
		attachmentLayout.setSpacing(true);

		FtpFileReceiver receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		/**
		 * 文件表格展示
		 */
		attachmentTable = new Table();
		attachmentTable.addStyleName("erp-table erp-table-striped");
		attachmentTable.setWidth("100%");
		attachmentTable.setPageLength(3);

		// 配置文件列表
		loiEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		attachmentTable.setContainerDataSource(loiEventFileContainer);
		attachmentTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		attachmentTable.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		attachmentTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		attachmentTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		attachmentTable.setColumnHeader("action", StringConstants.ACTION);

		// 文件列表
		attachmentTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});

		// 附件类型
		attachmentTable.addGeneratedColumn("attachmentType", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				BeanItemContainer<Item> itemContainer = new BeanItemContainer<Item>(Item.class);
				itemContainer.addAll(updateTable());
				// 合同类型的下拉框
				ComboBox typeBox = new ComboBox();
				typeBox.setContainerDataSource(itemContainer);
				typeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				typeBox.setItemCaptionPropertyId("name");
				typeBox.setEnabled(false);
				// 如果数据库该附件类型已存入，则取出
				typeBox.setValue(contractEventFile.getAttachmentType());
				return typeBox;

			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		attachmentTable.addGeneratedColumn("uploadTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUploadTime() == null)
					return null;
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});

		attachmentTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();

				FileDownloader fileDownloader = null;
				// 考虑到暂时可能还没有保存到FTP以及数据库中，所以先判断
				if (contractEventFile.getId() == null) { // 未存到FTP及数据库
					fileDownloader = new FileDownloader(new StreamResource(new StreamResource.StreamSource() {
						@Override
						public InputStream getStream() {
							return new ByteArrayInputStream(contractEventFileMap.get(contractEventFile));
						}
					}, oldname));
				} else { 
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
					// 未存到FTP及数据库
					fileDownloader = new FileDownloader(
							new StreamResource(streamSource, oldname));
				}
				fileDownloader.extend(downloadButton);
				operationLayout.addComponents(downloadButton);

				if (contractEventFile.getFileName().endsWith(".eml")) {
					Button filePreviewBtn = new Button(FontAwesome.SEARCH);
					operationLayout.addComponent(filePreviewBtn);
					filePreviewBtn.addClickListener((e) -> {
						UI.getCurrent().addWindow(context.getBean(FilePreviewWindow.class, contractEventFile));
					});
				}
				return operationLayout;
			}
		});

		attachmentTable.setVisibleColumns("fileName", "attachmentType", "upLoadUser", "uploadTime", "action");

		attachmentLayout.addComponents(name, attachmentTable);

		mainLayout.addComponent(attachmentLayout);
	}

	private void setDownloadBTHide(VerticalLayout btLayout) {
		int size = btLayout.getComponentCount();
		for (int i = 0; i < size; i++) {
			com.vaadin.ui.Component component = btLayout.getComponent(i);
			if (component instanceof Button) {
				component.setVisible(false);
			}
		}
	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 7);
		gridLayout.addStyleName("erp-form");
		gridLayout.setWidth("100%");

		BeanItemContainer<Company> advisingTradeContainer = new BeanItemContainer<Company>(Company.class);
		advisingTradeContainer.removeAllItems();

		List<Company> advisingTradeList = companyService
				.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		advisingTradeContainer.addAll(advisingTradeList);

		// 下家签发
		Label importDeliverLabel = new Label(StringConstants.Import_Deliver);
		importDeliverLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(importDeliverLabel, 0, 5);

		importDeliverValue = new ComboBox();
		importDeliverValue.setEnabled(false);
		importDeliverValue.setContainerDataSource(advisingTradeContainer);
		importDeliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importDeliverValue.setItemCaptionPropertyId("companyCode");
		importDeliverValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(importDeliverValue, 1, 5);

		// 下家接受
		Label importIssuerLabel = new Label(StringConstants.Import_Issuer);
		importIssuerLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(importIssuerLabel, 2, 5);

		importIssuerValue = new ComboBox();
		importIssuerValue.setEnabled(false);
		importIssuerValue.setContainerDataSource(advisingTradeContainer);
		importIssuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importIssuerValue.setItemCaptionPropertyId("companyCode");
		importIssuerValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(importIssuerValue, 3, 5);

		// 状态
		Label remarkLabel = new Label(StringConstants.Remark);
		importIssuerLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(remarkLabel, 0, 6);

		remarkValue = new TextField();
		remarkValue.setWidth("80%");
		remarkValue.setEnabled(false);
		gridLayout.addComponent(remarkValue, 1, 6, 5, 6);

		return gridLayout;
	}

	private List<Item> updateTable() {
		List<Item> typeList = new ArrayList<Item>();
		List<Item> list = itemService.findByGroup(ItemConstants.GROUP_ATTACHMENT_TYPE);
		for (Item item : list) {
			if (item.getId() == ItemConstants.ITWM_Export_LOI || item.getId() == ItemConstants.ITWM_Import_LOI
					|| item.getId() == ItemConstants.ITWM_Import_LOI_Draft) {
				typeList.add(item);
			}
		}
		return typeList;
	}

	private void download(String fileName, Button downloadFile) {
		// 模版
		WordStreamSource wordTemplate = (WordStreamSource) context.getBean(WordStreamSource.class);

		if (fileName.indexOf("BHP_LOI_PSU") != -1) {
			// 模版名称
			String templateName = "BHP_LOI_PSU.docx";

			BHPLOI bhpLOI = context.getBean(BHPLOI.class);
			wordTemplate.initData(bhpLOI.getConfig(loi), templateName);
			// 下载源
			StreamResource streamResource = new StreamResource(wordTemplate, templateName);
			FileDownloader downloader = new FileDownloader(streamResource);
			downloader.extend(downloadFile);
		} else if (fileName.indexOf("BHP_LOI_RGL") != -1) {
			// 模版名称
			String templateName = "BHP_LOI_RGL.docx";

			BHPLOI bhpLOI = context.getBean(BHPLOI.class);
			wordTemplate.initData(bhpLOI.getConfig(loi), templateName);
			// 下载源
			StreamResource streamResource = new StreamResource(wordTemplate, templateName);
			FileDownloader downloader = new FileDownloader(streamResource);
			downloader.extend(downloadFile);
		} else if (fileName.indexOf("FMG_LOI_OneBL") != -1) {
			// 模版名称
			String templateName = "FMG_LOI_OneBL.docx";

			FMGLOIBL fmgLOIBL = context.getBean(FMGLOIBL.class);
			wordTemplate.initData(fmgLOIBL.getConfig(loi), templateName);
			// 下载源
			StreamResource streamResource = new StreamResource(wordTemplate, templateName);
			FileDownloader downloader = new FileDownloader(streamResource);
			downloader.extend(downloadFile);
		} else if (fileName.indexOf("FMG_LOI_MoreBL") != -1) {
			// 模版名称
			String templateName = "FMG_LOI_MoreBL.docx";

			FMGLOIBLs fmgLOIBLs = context.getBean(FMGLOIBLs.class);
			wordTemplate.initData(fmgLOIBLs.getConfig(loi), templateName);
			// 下载源
			StreamResource streamResource = new StreamResource(wordTemplate, templateName);
			FileDownloader downloader = new FileDownloader(streamResource);
			downloader.extend(downloadFile);
		}
	}
}