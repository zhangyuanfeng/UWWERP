package com.bpt.ui.view.physical.Contract.loi;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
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
import com.bpt.entity.User;
import com.bpt.service.ActivityControlService;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LoiDetailService;
import com.bpt.service.LoiService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.ContractDetail;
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
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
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
@Component
@Scope("prototype")
public class AddLoiWindow extends Window {

	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private LoiService loiService;
	@Autowired
	private LoiDetailService loiDetailService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;
	@Autowired
	private ActivityControlService activityControlService;

	private VerticalLayout cardsLayout;

	private ComboBox importDeliverValue;
	private ComboBox importIssuerValue;
	private TextField remarkValue;
	private Button submit;
	private Button save;
	private Button send;

	private Loi loi;
	private Contract contract;
	private List<LoiDetailCard> cards = new ArrayList<>();

	private Table attachmentTable;
	private Upload upload;
	private BeanItemContainer<ContractEventFile> loiEventFileContainer;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private Map<ContractEventFile, byte[]> contractEventFileMap = new HashMap<>();

	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	public void initData(Loi loi) {
		this.loi = loi;
		if (loi.getContract() != null)
			this.contract = loi.getContract();

		Map<String, LoiDetail> loiDetailMap = new HashMap<>();

		List<Contractresource> contractresourceList = contractresourceService.findByContract(contract);
		if (!ObjectUtils.isEmpty(contractresourceList)) {
			Item nominationEvent = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();
			Item movementEvent = ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem();

			Set<Integer> lcStatusSet = new HashSet<>();
			lcStatusSet.add(ItemEnum.getInstance().LC_BANK_CANCEL.getId());
			lcStatusSet.add(ItemEnum.getInstance().LC_BANK_REJECT.getId());

			// 收集数据
			for (Contractresource contractresource : contractresourceList) {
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
										.append(NumberUtils.numberToString(bldd.getAmount(), true));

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

									List<LcResourceMapping> lcResourceMappings = lcResourceService
											.findByResource(resource);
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
		}

		Map<String, LoiDetail> selectedMap = new HashMap<>();
		if (loi.getId() != null) {
			List<LoiDetail> loiDetails = loiDetailService.findByLoi(loi);
			for (LoiDetail loiDetail : loiDetails) {
				StringBuffer key = new StringBuffer();

				if (loiDetail.getResource() != null) {
					key.append(loiDetail.getResource().getId().toString());
				}

				if (loiDetail.getDisport() != null) {
					key.append("_").append(loiDetail.getDisport().getId().toString());
				} else {
					key.append("_");
				}

				if (loiDetail.getCounterparty() != null) {
					key.append("_").append(loiDetail.getCounterparty().getId().toString());
				} else {
					key.append("_");
				}

				selectedMap.put(key.toString(), loiDetail);
			}
		}

		cards.clear();
		cardsLayout.removeAllComponents();

		Set<Entry<String, LoiDetail>> entrys = loiDetailMap.entrySet();
		for (Entry<String, LoiDetail> entry : entrys) {
			LoiDetailCard card = context.getBean(LoiDetailCard.class);
			card.initData(entry.getValue(), selectedMap);

			cards.add(card);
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
			importIssuerValue.setValue(applicationConfiguration.getDefaultIntLE());
		}

		if (loi.getImportDeliver() != null) {
			importDeliverValue.setValue(loi.getImportDeliver());
		} else {
			importDeliverValue.setValue(contract.getCounterpartyId());
		}

		Integer id = new Integer(0);
		if (loi.getId() != null)
			id = loi.getId();

		// 查询该LOI的附件
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("LOI", id);

		contractEventFileList.addAll(list);

		loiEventFileContainer.removeAllItems();
		loiEventFileContainer.addAll(contractEventFileList);
		attachmentTable.setPageLength(attachmentTable.getItemIds().size());

		if (loi.getStatus() != null && loi.getStatus().getId() == ItemConstants.LOI_STATUS_CONFIRM) {
			save.setVisible(false);
			submit.setVisible(false);
			send.setVisible(true);
			importDeliverValue.setEnabled(false);
			importIssuerValue.setEnabled(false);
			remarkValue.setEnabled(false);
		} else {
			save.setVisible(true);
			submit.setVisible(true);
			send.setVisible(false);
			importDeliverValue.setEnabled(true);
			importIssuerValue.setEnabled(true);
			remarkValue.setEnabled(true);
		}
	}

	private void initEvent() {
		submit.addClickListener(e -> {
			int ImportLOIDraftcount = 0;
			int ExportLOIcount = 0;
			if (loi.getStatus() == null || loi.getStatus().getId() == ItemConstants.LOI_STATUS_DRAFT) {
				if (contractEventFileList.size() < 1) {
					// 提示
					NotificationUtil.error("Please upload attachment.");
					return;
				}
				for (ContractEventFile contractEventFile : contractEventFileList) {
					if (contractEventFile.getAttachmentType() != null
							&& contractEventFile.getAttachmentType().getId() == ItemConstants.ITWM_Import_LOI_Draft) {
						ImportLOIDraftcount = ImportLOIDraftcount + 1;
					}
					if (contractEventFile.getAttachmentType() != null
							&& contractEventFile.getAttachmentType().getId() == ItemConstants.ITWM_Export_LOI) {
						ExportLOIcount = ExportLOIcount + 1;
					}
				}
				if (ExportLOIcount < 1) {
					NotificationUtil.error("Upload attachments must have a Export LOI type.");
					return;
				}
				if (ImportLOIDraftcount < 1) {
					NotificationUtil.error("Upload attachments must have a Import LOI Drfat type.");
					return;
				}
			}

			List<LoiDetail> detailList = new ArrayList<>();
			for (LoiDetailCard card : cards) {
				LoiDetail detail = card.getSumbitLoiDetail();
				if (detail != null) {
					detailList.add(detail);
				}
			}

			if (detailList.size() == 0) {
				NotificationUtil.error("Please select Loi Detail.");
				return;
			}

			loi.setContract(contract);
			loi.setImportDeliver((Company) importDeliverValue.getValue());
			loi.setImportIssuer((Company) importIssuerValue.getValue());
			loi.setRemark(remarkValue.getValue());

			Item loiStatus = new Item();
			loiStatus.setId(ItemConstants.LOI_STATUS_PENDING);
			loi.setStatus(loiStatus);

			if (loi.getId() == null) {
				loi.setCreateDate(new Date());
				loi.setCreateUser(getCurrentUser());
			}

			loi.setUpdateDate(new Date());
			loi.setUpdateUser(getCurrentUser());

			loi = loiService.save(loi);

			for (LoiDetail detail : detailList) {
				detail.setId(null);
				detail.setLoi(loi);
			}

			loiDetailService.deleteByLoi(loi);
			loiDetailService.save(detailList);

			String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
					"LOIConfirm");
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey(flowName).latestVersion().singleResult();

			Map<String, String> variables = new HashMap<String, String>();
			variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
			variables.put("eventType", "LOI");
			variables.put("eventAction", "Submit");
			variables.put("eventUser", getCurrentUser().getUserid());
			variables.put("eventId", new Integer(loi.getId()).toString());

			formService.submitStartFormData(processDefintition.getId(), variables);

			Item item = ItemEnum.getInstance().LOI.getItem();

			ContractShipmentEvent contractShipmentEvent = contractShipmentEventService
					.findByContractAndEventId(contract, item);

			if (contractShipmentEvent == null) {
				contractShipmentEvent = new ContractShipmentEvent();

				contractShipmentEvent.setEventId(item);
				contractShipmentEvent.setEventName("LOI");
				contractShipmentEvent.setEventTime(new Date());
				contractShipmentEvent.setContract(contract);

				contractShipmentEventService.save(contractShipmentEvent);
			}

			// 3.保存付款及Event之后保存附件
			for (ContractEventFile contractEventFile : contractEventFileList) {
				contractEventFile.setEventLinkId(loi.getId());
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);

				byte[] contractMap = contractEventFileMap.get(contractEventFile);

				if (contractMap != null) {
					// 上传到FTP
					try {
						ftpService.storeFile("EventFile", contractEventFile.getFileLocation(),
								new ByteArrayInputStream(contractMap));
						contractEventFileService.save(contractEventFile);
					} catch (Exception e1) {
						NotificationUtil.error(e1.getMessage());
					}
				}
			}

			commitAfter();
		});

		save.addClickListener(e -> {
			List<LoiDetail> detailList = new ArrayList<>();
			for (LoiDetailCard card : cards) {
				LoiDetail detail = card.getLoiDetail();
				if (detail != null) {
					detailList.add(detail);
				}
			}

			loi.setContract(contract);
			loi.setImportDeliver((Company) importDeliverValue.getValue());
			loi.setImportIssuer((Company) importIssuerValue.getValue());
			loi.setRemark(remarkValue.getValue());

			if (loi.getStatus() == null) {
				Item loiStatus = ItemEnum.getInstance().LOI_STATUS_DRAFT.getItem();

				loi.setStatus(loiStatus);
			}

			if (loi.getId() == null) {
				loi.setCreateDate(new Date());
				loi.setCreateUser(getCurrentUser());
			}

			loi.setUpdateDate(new Date());
			loi.setUpdateUser(getCurrentUser());

			loi = loiService.save(loi);

			if (detailList.size() > 0) {
				for (LoiDetail detail : detailList) {
					detail.setId(null);
					detail.setLoi(loi);
				}

				loiDetailService.deleteByLoi(loi);
				loiDetailService.save(detailList);
			}

			Item item = ItemEnum.getInstance().LOI.getItem();

			ContractShipmentEvent contractShipmentEvent = contractShipmentEventService
					.findByContractAndEventId(contract, item);

			if (contractShipmentEvent == null) {
				contractShipmentEvent = new ContractShipmentEvent();

				contractShipmentEvent.setEventId(item);
				contractShipmentEvent.setEventName("LOI");
				contractShipmentEvent.setEventTime(new Date());
				contractShipmentEvent.setContract(contract);

				contractShipmentEventService.save(contractShipmentEvent);
			}

			// 3.保存付款及Event之后保存附件
			for (ContractEventFile contractEventFile : contractEventFileList) {
				contractEventFile.setEventLinkId(loi.getId());
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);

				byte[] contractMap = contractEventFileMap.get(contractEventFile);

				if (contractMap != null) {
					// 上传到FTP

					try {
						ftpService.storeFile("EventFile", contractEventFile.getFileLocation(),
								new ByteArrayInputStream(contractMap));
						contractEventFileService.save(contractEventFile);
					} catch (Exception e1) {
						NotificationUtil.error(e1.getMessage());
					}

				}
			}

			commitAfter();
		});

		send.addClickListener(e -> {
			int importLOIcount = 0;

			for (ContractEventFile contractEventFile : contractEventFileList) {
				if (contractEventFile.getAttachmentType() != null
						&& contractEventFile.getAttachmentType().getId() == ItemConstants.ITWM_Import_LOI) {
					importLOIcount = importLOIcount + 1;
				}
			}

			if (importLOIcount < 1) {
				NotificationUtil.error("Upload attachments must have a Import LOI type.");
				return;
			}

			Item loiStatus = new Item();
			loiStatus.setId(ItemConstants.LOI_STATUS_SEND);
			loi.setStatus(loiStatus);

			loi.setUpdateDate(new Date());
			loi.setUpdateUser(getCurrentUser());

			loiService.save(loi);

			Item item = ItemEnum.getInstance().LOI.getItem();

			ContractShipmentEvent contractShipmentEvent = contractShipmentEventService
					.findByContractAndEventId(contract, item);

			if (contractShipmentEvent == null) {
				contractShipmentEvent = new ContractShipmentEvent();

				contractShipmentEvent.setEventId(item);
				contractShipmentEvent.setEventName("LOI");
				contractShipmentEvent.setEventTime(new Date());
				contractShipmentEvent.setContract(contract);

				contractShipmentEventService.save(contractShipmentEvent);
			}

			// 3.保存付款及Event之后保存附件
			for (ContractEventFile contractEventFile : contractEventFileList) {
				contractEventFile.setEventLinkId(loi.getId());
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);

				byte[] contractMap = contractEventFileMap.get(contractEventFile);

				if (contractMap != null) {
					// 上传到FTP
					try {
						ftpService.storeFile("EventFile", contractEventFile.getFileLocation(),
								new ByteArrayInputStream(contractMap));
						contractEventFileService.save(contractEventFile);
					} catch (Exception e1) {
						NotificationUtil.error(e1.getMessage());
					}

				}
			}

			commitAfter();
		});

		send.setVisible(true);
		save.setVisible(true);
		submit.setVisible(true);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	// 提交后关闭
	private void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getLoiView().refresh();
	}

	private void initUI() {
		setModal(true);
		center();

		Panel panel = new Panel();
		setContent(panel);
		setCaption(StringConstants.LOI_INFO);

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

		// 附件上传主布局
		VerticalLayout attachmentLayout = new VerticalLayout();
		attachmentLayout.setSpacing(true);

		Label name = new Label(StringConstants.Attachment_upload);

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
				// 如果数据库该附件类型已存入，则取出
				typeBox.setValue(contractEventFile.getAttachmentType());
				// ComboBox的值改变时间
				typeBox.addValueChangeListener(e -> {
					contractEventFile.setAttachmentType((Item) typeBox.getValue());
					contractEventFileService.save(contractEventFile);
				});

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
				// Download Button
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
				} else { // 未存到FTP及数据库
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
					fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				}

				fileDownloader.extend(downloadButton);

				// Delete Button
				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					deleteFile(contractEventFile);
				});
				operationLayout.addComponents(downloadButton, deleteBtn);

				// 只有草稿或者拒绝的合同状态能够删除附件，其他时候只能下载
				if (loi.getStatus() == null || loi.getStatus().getId() == ItemConstants.LOI_STATUS_DRAFT
						|| loi.getStatus().getId() == ItemConstants.LOI_STATUS_REJECTED) {
					deleteBtn.setVisible(true);
				} else {
					deleteBtn.setVisible(false);
				}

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

		attachmentLayout.addComponents(name, upload, attachmentTable);

		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("LOI");
				contractEventFile.setUpLoadUser(getCurrentUser());
				// 添加到set中
				contractEventFileList.add(contractEventFile);
				// 添加到Map中
				contractEventFileMap.put(contractEventFile, receiver.getFos().toByteArray());

				loiEventFileContainer.removeAllItems();
				loiEventFileContainer.addAll(contractEventFileList);
			}
		});

		mainLayout.addComponent(attachmentLayout);

		// 操作Layout
		HorizontalLayout actionLayout = new HorizontalLayout();
		mainLayout.addComponents(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);
		actionLayout.addStyleName("erp-mb-15 erp-mr-5");

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");

		save = new Button(StringConstants.Save_Draft);
		save.addStyleName("erp-btn erp-dark");

		send = new Button(StringConstants.Send);
		send.addStyleName("erp-btn erp-dark");

		actionLayout.addComponents(save, submit, send);

		save.setEnabled(true);
		submit.setEnabled(true);
	}

	private void deleteFile(ContractEventFile contractEventFile) {
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
			if (contractEventFile.getId() != null) {
				contractEventFileService.delete(contractEventFile);
			}
			// 从set中删除
			contractEventFileList.remove(contractEventFile);
			// 从Map中删除
			contractEventFileMap.remove(contractEventFile);
			loiEventFileContainer.removeAllItems();
			loiEventFileContainer.addAll(contractEventFileList);
			attachmentTable.setPageLength(attachmentTable.getItemIds().size());
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
		}

		
	}

	// 刷新附件表格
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

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 2);
		gridLayout.addStyleName("erp-form");
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(true);

		BeanItemContainer<Company> issuerContainer = new BeanItemContainer<Company>(Company.class);
		issuerContainer.removeAllItems();

		BeanItemContainer<Company> deliverContainer = new BeanItemContainer<Company>(Company.class);
		deliverContainer.removeAllItems();

		List<Company> advisingTradeList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		issuerContainer.addAll(advisingTradeList);
		deliverContainer.addAll(advisingTradeList);

		// 下家签发
		Label importDeliverLabel = new Label(StringConstants.Import_Deliver);
		importDeliverLabel.addStyleName("erp-form-label");

		importDeliverValue = new ComboBox();
		importDeliverValue.setContainerDataSource(issuerContainer);
		importDeliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importDeliverValue.setItemCaptionPropertyId("companyCode");

		// 下家接受
		Label importIssuerLabel = new Label(StringConstants.Import_Issuer);
		importIssuerLabel.addStyleName("erp-form-label");

		importIssuerValue = new ComboBox();
		importIssuerValue.setContainerDataSource(deliverContainer);
		importIssuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importIssuerValue.setItemCaptionPropertyId("companyCode");

		// 状态
		Label remarkLabel = new Label(StringConstants.Remark);
		importIssuerLabel.addStyleName("erp-form-label");

		remarkValue = new TextField();
		remarkValue.setWidth("80%");

		gridLayout.addComponent(importDeliverLabel, 0, 0);
		gridLayout.addComponent(importDeliverValue, 1, 0);
		gridLayout.addComponent(importIssuerLabel, 2, 0);
		gridLayout.addComponent(importIssuerValue, 3, 0);
		gridLayout.addComponent(remarkLabel, 0, 1);
		gridLayout.addComponent(remarkValue, 1, 1, 5, 1);

		return gridLayout;
	}
}
