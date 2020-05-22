package com.bpt.ui.view.physical.Contract.MainDetail;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LCRequest;
import com.bpt.entity.ReportComment;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceForecastService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCRequestService;
import com.bpt.service.ReportCommentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.queryrespond.OfferResponse;
import com.bpt.util.NotificationUtil;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBoxGroup;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class RequestLCView extends Window {
	
	private Contractresource resourceItem;

	private ContractresourceService contractresourceService;
	private LCRequestService lcRequestService;
	private ContractShipmentEventService contractShipmentEventService;
	private BLResourceMappingService blResourceMappingService;
	private ContractresourcePriceForecastService contractresourcePriceForecastService;
	
	private CheckBoxGroup<String> intentionRefField;
	private DateField lcRequestDueDateField;
	private Label lcDueDateField;
	private Label beneficiaryField;
	private VerticalLayout priceLayoutField;
	private Map<String,TextField> priceSet;
	private Label vesselMovField;
	private Label vesselNameField;
	private Label qtyField;
	private TextField commentField;
	
	private ReportCommentService reportCommentService;
	
	private List<Contractresource> resourceList;
	
	private Button submit;
	private Button cancel;
	
	public RequestLCView(@Autowired ApplicationContext context) {
		super();
		
		contractresourceService = context.getBean(ContractresourceService.class);
		lcRequestService = context.getBean(LCRequestService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		contractresourcePriceForecastService = context.getBean(ContractresourcePriceForecastService.class);
		reportCommentService = context.getBean(ReportCommentService.class);
		
		initUI();
		initEvent();
	}
	
	private void initUI() {
		center();
		setCaption("Confirm Request LC Information");
		
		priceSet = new HashMap<String,TextField>();
		
		Label intentionRefLabel = new Label(StringConstants.CONTRACT_RESOURCE_REF);
		intentionRefField =  new CheckBoxGroup<>("");
		
		Label lcRequestDueDateLabel = new Label(StringConstants.Request_LC_ISSUE_Date);
		lcRequestDueDateField = new DateField();
		lcRequestDueDateField.setResolution(Resolution.DAY);
		lcRequestDueDateField.setRequired(true);
		lcRequestDueDateField.setRequiredError(StringConstants.Request_Date + " can not be null.");
		lcRequestDueDateField.setValue(new Date());
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 9);
		mainLayout.addComponent(gridLayout);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(intentionRefLabel, 0, 0);
		gridLayout.addComponent(intentionRefField, 1, 0);
		
		Label lcDueDateLabel = new Label(StringConstants.LC_DUE_DATE);
		lcDueDateField = new Label();
		
		gridLayout.addComponent(lcDueDateLabel, 0, 1);
		gridLayout.addComponent(lcDueDateField, 1, 1);
		
		gridLayout.addComponent(lcRequestDueDateLabel, 0, 2);
		gridLayout.addComponent(lcRequestDueDateField, 1, 2);
		
		Label beneficiaryLabel = new Label(StringConstants.LC_BENEFICIARY);
		beneficiaryField = new Label();
		
		gridLayout.addComponent(beneficiaryLabel, 0, 3);
		gridLayout.addComponent(beneficiaryField, 1, 3);
		
		Label vesselMovLabel = new Label(StringConstants.Vessel_Movement);
		vesselMovField = new Label();
		
		gridLayout.addComponent(vesselMovLabel, 0, 4);
		gridLayout.addComponent(vesselMovField, 1, 4);
		

		Label vesselNameLabel = new Label(StringConstants.Vessel_Name);
		vesselNameField = new Label();
		
		gridLayout.addComponent(vesselNameLabel, 0, 5);
		gridLayout.addComponent(vesselNameField, 1, 5);
		
		Label qtyLabel = new Label(StringConstants.QUANTITY);
		qtyField = new Label();
		
		gridLayout.addComponent(qtyLabel, 0, 6);
		gridLayout.addComponent(qtyField, 1, 6);
		
		Label priceLabel = new Label(StringConstants.PRICE);
		priceLayoutField = new VerticalLayout();
		
		gridLayout.addComponent(priceLabel, 0, 7);
		gridLayout.addComponent(priceLayoutField, 1, 7);
		
		Label commentLabel = new Label(StringConstants.Comment);
		commentField = new TextField();
		gridLayout.addComponent(commentLabel, 0, 8);
		gridLayout.addComponent(commentField, 1, 8);
		
		HorizontalLayout operationLayout = new HorizontalLayout();
		mainLayout.addComponent(operationLayout);
		operationLayout.addStyleName("erp-pb-20");
		mainLayout.setComponentAlignment(operationLayout, Alignment.MIDDLE_CENTER);
		
		submit = new Button(StringConstants.SUBMIT);
		operationLayout.addComponent(submit);
		submit.addStyleName("erp-btn erp-secondary erp-mr-5");
		
		cancel = new Button(StringConstants.CANCEL);
		operationLayout.addComponent(cancel);
		cancel.addStyleName("erp-btn erp-primary");
		
		setContent(mainLayout);
		setModal(true);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	
	private void initEvent() {
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			
			
			Set<String> selectedRefList =  intentionRefField.getSelectedItems();
			
			for(Contractresource resource:resourceList) {
				if(selectedRefList.contains(resource.getResourceRef())) {
					resource.setIsRequestLc(true);
					resource.setRequestLCIssueDate(lcRequestDueDateField.getValue());		
					contractresourceService.save(resource);
		
					
					LCRequest lcRequest = new LCRequest();
					lcRequest.setResource(resource);
					lcRequest.setLatestIssueDate(lcRequestDueDateField.getValue());
					lcRequest.setEditStatus(0);
					lcRequest.setRequestDate(new Date());
					lcRequest.setRequestUser(getCurrentUser());
					lcRequest.setUpdateDate(new Date());
					lcRequest.setVersion(0);
					lcRequest.setUpdateUser(getCurrentUser());
					if(priceSet.get(resource.getResourceRef()).getValue()!=null)
						lcRequest.setLcPrice(new BigDecimal(priceSet.get(resource.getResourceRef()).getValue()));
					lcRequest.setComment(commentField.getValue());
					
					lcRequestService.save(lcRequest);
					
					String reportName = "LC Need";
					String key_Name = "ctr"+resource.getResourceRef();
					ReportComment reportComment = new ReportComment();
					List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, key_Name);
					if(reportComments.size()>0){
						reportComment = reportComments.get(0);
					}
					if(reportComment.getId() ==null){
						reportComment = new ReportComment(); 
						reportComment.setKeyName(key_Name);
						reportComment.setReportName(reportName);
					}
					
					reportComment.setKeyComment(commentField.getValue());
					reportComment.setKeyDate(new Date());
					reportCommentService.save(reportComment);
				}
			}
			commitAfter();
		});
		
		cancel.addClickListener(e -> {
			commitAfter();
		});
	}
	
	public void initData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		
		resourceList = contractresourceService.findByContract(resourceItem.getContract());
		Set<String> resourceRefList = new HashSet<String>();
		String qtyValue = "";
		for(Contractresource resource:resourceList) {
			resourceRefList.add(resource.getResourceRef());
			
			TextField priceField = new TextField(resource.getResourceRef());
			

			priceField.setValue(contractresourceService.getLCEstPrice(resource).toString());
			
			
			priceField.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,8})?$",
					"The Quantity is a BigDecimal and has 1-8 decimal places."));
			priceSet.put(resource.getResourceRef(), priceField);
			priceLayoutField.addComponent(priceField);
			
			BigDecimal blAmount = blResourceMappingService.getLoadTotalQty(resourceItem);
			if(blAmount!=null&&blAmount.compareTo(new BigDecimal(0))>0){
				qtyValue = qtyValue + blAmount.toString()+ " ";
			}else{
				qtyValue = qtyValue + resourceItem.getQuantity().toString()+ " ";
			}
		}
		
		qtyField.setValue(qtyValue);
		
		intentionRefField.setItems(resourceRefList);
		intentionRefField.setValue(resourceRefList);
		
		intentionRefField.addSelectionListener(e->{
			Set<String> selectedRefList = e.getAllSelectedItems();
			for(Contractresource resource:resourceList) {
				if(selectedRefList.contains(resource.getResourceRef())) {
					priceSet.get(resource.getResourceRef()).setVisible(true);
				}else {
					priceSet.get(resource.getResourceRef()).setVisible(false);
				}
			}
		});
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
			Contract contract = resourceItem.getContract();
			String paymentDueDatevalue = contract.getPaymentDueDate();
			if (paymentDueDatevalue == null || paymentDueDatevalue.equals(""))
				lcDueDateField.setValue("Unfilled");
			else {
				String preName = paymentDueDatevalue.substring(0, 2);
				String lastName = paymentDueDatevalue.substring(2, paymentDueDatevalue.length());
				String txt = "";
				if (preName.startsWith("LD")) {
					// after B/L Issue，取最早提单事件日期后几天

					if (!lastName.equals("")) {
						Integer lastDay = 0;
						try {
							lastDay = Integer.valueOf(lastName);
						} catch (NumberFormatException e) {
							e.printStackTrace();
						}
						if (lastDay >= 0) {
							Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								txt = dateFormat.format(lastTime.getTime());
							}
						}
					} else {
						Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndEventIdOrderByEventTime(contract, eventType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, 0);
							txt = dateFormat.format(lastTime.getTime());
						}
					}
				} else if (preName.startsWith("CD")) {
					// after Contract，取合同签订日期后几天
					if (!lastName.equals("")) {
						Integer lastDay = 0;
						try {
							lastDay = Integer.valueOf(lastName);
						} catch (NumberFormatException e) {
							e.printStackTrace();
						}
						if (lastDay >= 0) {
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(contract.getContractDate());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							txt = dateFormat.format(lastTime.getTime());
						}
					} else {
						Calendar lastTime = Calendar.getInstance();
						lastTime.setTime(contract.getContractDate());
						lastTime.add(Calendar.DAY_OF_YEAR, 0);
						txt = dateFormat.format(lastTime.getTime());
					}
				} else if (preName.startsWith("DD")) {
					txt = lastName;
				} else if (preName.startsWith("BD")) {
					// days before Laycan Start
					Integer lastDay = 0;
					if (!lastName.equals("")) {
						try {
							lastDay = Integer.valueOf(lastName);
						} catch (NumberFormatException e) {
							e.printStackTrace();
						}
						if (lastDay >= 0) {
							Calendar date = Calendar.getInstance();
							date.setTime(resourceItem.getLaycanEndDate());
							date.set(Calendar.DATE, date.get(Calendar.DATE) - lastDay);
							txt = dateFormat.format(date.getTime());
						}
					} else {
						Calendar date = Calendar.getInstance();
						date.setTime(resourceItem.getLaycanStartDate());
						date.set(Calendar.DATE, date.get(Calendar.DATE) - 0);
						txt = dateFormat.format(date.getTime());
					}
				} else if (preName.startsWith("VN")) {
					// after B/L Issue，取最早提单事件日期后几天
					Integer lastDay = 0;
					lastDay = Integer.valueOf(lastName);
					if (lastDay >= 0) {
						Item eventType = new Item(ItemConstants.ITEM_VESSEL_NOMINATION);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndEventIdOrderByEventTime(contract, eventType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							txt = dateFormat.format(lastTime.getTime());
						}
					}
				}  else if (preName.startsWith("SD")) {
					// after Vessel Pass SG，取经过新加坡的船移动事件后几天
					if (!lastName.equals("")) {
						Integer lastDay = 0;
						try {
							lastDay = Integer.valueOf(lastName);
						} catch (NumberFormatException e) {
							e.printStackTrace();
						}
						if (lastDay >= 0) {
							Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								txt = dateFormat.format(lastTime.getTime());
							}
						}
					} else {
						Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, 0);
							txt = dateFormat.format(lastTime.getTime());
						}
					}
				} else if (preName.startsWith("DC")) {
					// after Custom Declaration，取报关事件后几天
					if (!lastName.equals("")) {
						Integer lastDay = 0;
						try {
							lastDay = Integer.valueOf(lastName);
						} catch (NumberFormatException e) {
							e.printStackTrace();
						}
						if (lastDay >= 0) {
							Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								txt = dateFormat.format(lastTime.getTime());
							}
						}
					} else {
						Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndEventIdOrderByEventTime(contract, eventType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, 0);
							txt = dateFormat.format(lastTime.getTime());
						}

					}
				}
				lcDueDateField.setValue(txt);
		}
			
		if(resourceItem.getContract().getShipCounterpartyId()!=null){
			beneficiaryField.setValue(resourceItem.getContract().getShipCounterpartyId().getCompanyName());
		}
		
		List<ContractShipmentEvent> vesselNom = contractShipmentEventService
				.findByContractresourceAndEventId(resourceItem,
						ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
		if (vesselNom.size() > 0 && vesselNom.get(0).getVessel() != null) {
			vesselNameField.setValue(vesselNom.get(0).getVessel().getName());
		}
		
		List<ContractShipmentEvent> vesselMov = contractShipmentEventService
				.findByContractresourceAndEventId(resourceItem,
						ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem());
		if (vesselMov.size() > 0 && vesselMov.get(0).getVessel() != null) {
			vesselMovField.setValue(vesselMov.get(0).getSubeventType().getName()+" "+dateFormat.format(vesselMov.get(0).getEventTime()));
		}else if(resourceItem.getLaycanStartDate()!=null&&resourceItem.getLaycanEndDate()!=null){
			vesselMovField.setValue("Laycan Start "+dateFormat.format(resourceItem.getLaycanStartDate())+" TO"+dateFormat.format(resourceItem.getLaycanEndDate()));
		}else if(resourceItem.getLatestShipmentDate()!=null){
			vesselMovField.setValue("Latest ShipmentDate "+dateFormat.format(resourceItem.getLatestShipmentDate()));
		}
		
	}
	
	private void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getMainSheet().refreshCommodity();
	}
}
