package com.bpt.ui.view.physical.Contract.Event;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.configure.FtpSource;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Place;
import com.bpt.entity.Ship;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
import com.bpt.service.PlaceService;
import com.bpt.service.ShipService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.vaadin.data.Validator.InvalidValueException;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.Upload;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;


@SuppressWarnings("serial")
public class AddContractEventWindow extends Window {

	private ComboBox eventTypeValue;
	private TextField eventNameValue;
	private DateField EventDateValue;
	private OptionGroup NeedUpdateValue;
	private ComboBox eventPlaceValue ;
	private ComboBox vesslValue ;
	private TextField detailValue;
	private Button submit;
	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;

	private VerticalLayout tagLayout;

	private ItemService itemService;

	private ShipService shipService;

	private PlaceService placeService;

	private ContractShipmentEventService contractShipmentEventService;
	
	private ContractEventFileService contractEventFileService;

	private ApplicationContext context;

	@SuppressWarnings("unused")
	private Label ResourceRef;

	private Contract contract;

	private ContractShipmentEvent contractShipmentEvent;

	private FtpSource ftpSource;

	private Map<ContractEventFile, FileNameCard> cardMap = new HashMap<ContractEventFile, FileNameCard>();

	public AddContractEventWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption	
		this.context=context;

		center();

		itemService = context.getBean(ItemService.class);

		shipService = context.getBean(ShipService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		contractEventFileService = context.getBean(ContractEventFileService.class);
		
		placeService = context.getBean(PlaceService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 水平布局
		HorizontalLayout contentLayout = new HorizontalLayout();
		mainLayout.addComponent(contentLayout);
		// 左边表单布局
		GridLayout gridLayout = new GridLayout(2, 7);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("400px");

		Label Commodity = new Label("Event Type");
		gridLayout.addComponent(Commodity, 0, 0);

		eventTypeValue = new ComboBox();
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(9);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		eventTypeValue.setContainerDataSource(CommodityValueContainer);
		eventTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		eventTypeValue.setItemCaptionPropertyId("name");
		eventTypeValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(eventTypeValue, 1, 0);


		Label EventName = new Label("Event Name");
		gridLayout.addComponent(EventName, 0, 1);
		gridLayout.setComponentAlignment(EventName, Alignment.MIDDLE_CENTER);
		eventNameValue = new TextField();
		eventNameValue.addValidator(new StringLengthValidator("The Event Name must be 0-50 characters.", 0, 50, true));
		gridLayout.addComponent(eventNameValue, 1, 1);
		eventNameValue.addValueChangeListener(e -> {
			try {
				eventNameValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				eventNameValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});


		Label EventTime = new Label("Event Time");
		gridLayout.addComponent(EventTime, 0, 2);
		gridLayout.setComponentAlignment(EventTime, Alignment.MIDDLE_CENTER);
		EventDateValue = new DateField();
		gridLayout.addComponent(EventDateValue, 1, 2);	

		Label NeedUpdate = new Label("Need Update Parameter");
		gridLayout.addComponent(NeedUpdate, 0, 3);
		gridLayout.setComponentAlignment(NeedUpdate, Alignment.MIDDLE_CENTER);
		NeedUpdateValue = new OptionGroup();
		NeedUpdateValue.addItem("Yes");
		NeedUpdateValue.addItem("No");
		NeedUpdateValue.setValue("No");
		NeedUpdateValue.addStyleName("horizontal");
		gridLayout.addComponent(NeedUpdateValue, 1, 3);	

		Label eventPlace = new Label("Event Place");
		gridLayout.addComponent(eventPlace, 0, 4);

		eventPlaceValue = new ComboBox();
		List<Place> eventPlaceValueList = placeService.findAll();
		BeanItemContainer<Place> eventPlaceValueContainer = new BeanItemContainer<Place>(Place.class);
		eventPlaceValueContainer.addAll(eventPlaceValueList);
		eventPlaceValue.setContainerDataSource(eventPlaceValueContainer);
		eventPlaceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		eventPlaceValue.setItemCaptionPropertyId("name");
		eventPlaceValue.setItemCaptionPropertyId("name");
		eventPlaceValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(eventPlaceValue, 1, 4);

		Label vessel = new Label("Vessel Name");
		gridLayout.addComponent(vessel, 0, 5);

		vesslValue = new ComboBox();
		List<Ship> vesslValueList = shipService.findAll();
		BeanItemContainer<Ship> vesslValueContainer = new BeanItemContainer<Ship>(Ship.class);
		vesslValueContainer.addAll(vesslValueList);
		vesslValue.setContainerDataSource(vesslValueContainer);
		vesslValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		vesslValue.setItemCaptionPropertyId("name");
		vesslValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(vesslValue, 1, 5);

		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 0, 6);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-50 characters.", 0, 50, true));
		gridLayout.addComponent(detailValue, 1, 6);
		
		detailValue.addValueChangeListener(e -> {
			try {
				detailValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				detailValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		// 提交
		// 右边的上传文件文件布局
		VerticalLayout rightlayout = new VerticalLayout();

		Label name = new Label("Attachment upload");

		receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		// 已经选择上传的文件
		tagLayout = new VerticalLayout();
		tagLayout.setSpacing(true);
		rightlayout.addComponents(name,upload,tagLayout);
		// 添加左、右布局
		contentLayout.addComponents(gridLayout,rightlayout);
		// 点击上传
		ftpSource = context.getBean(FtpSource.class,receiver);
		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {

				// create object 
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				if(!contractEventFile.getFileName().equals("") && contractEventFile.getFileName()!=null){
					// Upload to FTP 
					ftpSource.uploadFileFtp();
					// Add card
					FileNameCard fileNameCard = new FileNameCard(contractEventFile);
					fileNameCard.getDownloadBtn().setVisible(false);
					cardMap.put(contractEventFile, fileNameCard);
					tagLayout.addComponent(fileNameCard);
					// Delete click event 
					fileNameCard.getCloseButton().addClickListener(e -> {
						FileNameCard deleCard = cardMap.get(contractEventFile);
						tagLayout.removeComponent(deleCard);
						cardMap.remove(contractEventFile);
						// Delete this file from FTP 
						ftpSource.deleteFileFtp(receiver.getNewName());
						
					});
				}else{
					String aa="Hello";
					String b=aa.substring(0,10);
					System.out.println(b);
					NotificationUtil.error("Please select the correct file upload ");
				}

			}
		});
		// submit
		submit = new Button("Submit");
		submit.addStyleName("crm-btn crm-dark");
		submit.setWidth("100px");
		// save
		submit.addClickListener(e -> {

			submit.setEnabled(false);
			if(contractShipmentEvent == null){
				contractShipmentEvent = new ContractShipmentEvent();
				contractShipmentEvent.setContract(contract);
			}
			contractShipmentEvent.setEventId((Item) eventTypeValue.getValue());
			contractShipmentEvent.setEventName(eventNameValue.getValue());
			contractShipmentEvent.setEventTime(EventDateValue.getValue());
			if(NeedUpdateValue.getValue().equals("Yes")){
				contractShipmentEvent.setParamenterUpdateNeed(1);
			}else{
				contractShipmentEvent.setParamenterUpdateNeed(0);
			}
			contractShipmentEvent.setLocation((Place) eventPlaceValue.getValue());
			contractShipmentEvent.setVessel((Ship) vesslValue.getValue());
			contractShipmentEvent.setDetail(detailValue.getValue());
			// save attachment

			Set<ContractEventFile> contractEventFileLis = cardMap.keySet();

			contractShipmentEventService.save(contractShipmentEvent,contractEventFileLis);

			commitAfter();						
		});

		mainLayout.addComponents(contentLayout,submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}


	public void initNewEvent(Contract contract) {
		this.contract = contract;
	}

	public void initEditData(ContractShipmentEvent contractShipmentEvent){

		this.contractShipmentEvent = contractShipmentEvent;
		this.contract = contractShipmentEvent.getContract();
		eventTypeValue.setValue(contractShipmentEvent.getEventId());
		eventNameValue.setValue(contractShipmentEvent.getEventName());
		EventDateValue.setValue(contractShipmentEvent.getEventTime());
		detailValue.setValue(contractShipmentEvent.getDetail());
		vesslValue.setValue(contractShipmentEvent.getVessel());
		eventPlaceValue.setValue(contractShipmentEvent.getLocation());


		if(contractShipmentEvent.getParamenterUpdateNeed()!=null&&contractShipmentEvent.getParamenterUpdateNeed()==1){	
			NeedUpdateValue.setValue("Yes");
		}else{
			NeedUpdateValue.setValue("No");
		}
        // Init already exists attachment
		if(contractShipmentEvent.getContractEventFileList()!=null){
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				FileNameCard fileNameCard = new FileNameCard(contractEventFile);
				cardMap.put(contractEventFile, fileNameCard);
				tagLayout.addComponent(fileNameCard);
				// delete attachment and card
				fileNameCard.getCloseButton().addClickListener(e -> {
					FileNameCard deleCard = cardMap.get(contractEventFile);
					tagLayout.removeComponent(deleCard);
					cardMap.remove(contractEventFile);
					// Delete this file from FTP 
					ftpSource.deleteFileFtp(fileNameCard.getContractEventFile().getFileLocation());
					// Delete this file from DB table
					contractEventFileService.delete(contractEventFile);
				});
				// download attachment
				fileNameCard.getDownloadBtn().addClickListener(e ->{
					System.out.println("Start download ......");
					String oldname = fileNameCard.getContractEventFile().getFileName();
					String newName = fileNameCard.getContractEventFile().getFileLocation();
					FileDownloader fileDownloader = new FileDownloader(new StreamResource(context.getBean(FtpSource.class,newName),oldname));
					fileDownloader.extend(fileNameCard.getDownloadBtn());
				});
			}
		}
	}

	//提交后关闭
	public void commitAfter() {
		close();	
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getContractDetailEventView().initDate(contract);
	}

}
