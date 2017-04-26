package com.bpt.ui.view.physical.Contract.LC;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.Event.disportDeclaration.DisportDeclarationCard;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Component;
import com.vaadin.ui.DateField;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddLCDetailWindow extends Window implements ResourceCardRefresh {

	private Button submit;

	private ContractresourceService contractResourceService;

	private LCResourceService lcResourceService;
	private ItemService itemService;
	private ContractresourcePriceService contractresourcePriceService;
	private ExpressionCalculateService expressionCalculateService;
	private PriceComponentService priceComponentService;
	private ResourceComponentService resourceComponentService;
	
	private ApplicationContext context;

	private Label ResourceRef;

//	private Table table;
	private VerticalLayout cardLayout;
	private List<ResourceCard> cards = new ArrayList<>();

	private int tableIds;

	private List<LcResourceMapping> LCDetailList;

	private Letterofcredit lc; 

	// 2017-02-21 BE-49
	private Contract contract;

	private AddLCWindow window ;

	public AddLCDetailWindow(@Autowired ApplicationContext context,AddLCWindow window )  {  
		super(); // Set window caption			
		center();

		this.window = window;
		this.context = context;
		contractResourceService = context.getBean(ContractresourceService.class);
		lcResourceService = context.getBean(LCResourceService.class);

		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		priceComponentService = context.getBean(PriceComponentService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		itemService = context.getBean(ItemService.class);

		LCDetailList = new Vector();

		VerticalLayout mainLayout = new VerticalLayout();
//		mainLayout.setSpacing(true);
//		mainLayout.setMargin(true);
//		mainLayout.setHeight("600px");
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);

		Button add = new Button("Add New Resource");
		add.addStyleName("erp-btn erp-primary");
		add.addClickListener(e ->{
			Set<Integer> existSet = new HashSet<Integer>();

			int count = 0;
			for (ResourceCard card :cards) {
				Contractresource resource = card.getResource();
				existSet.add(resource.getId());

				if ((contract == null || contract.getId() == null) && count == 0) {
					contract = resource.getContract();
				}

				count ++;
			}

			AddLCResourceWindow addLCResourceWindow = new AddLCResourceWindow(context, contract,this);
			addLCResourceWindow.setData(lc, existSet);
			addLCResourceWindow.setWidth("800px");
			UI.getCurrent().addWindow(addLCResourceWindow);
		});

		mainLayout.addComponent(add);

		cardLayout = new VerticalLayout();
        mainLayout.addComponent(cardLayout);
        cardLayout.setWidth("100%");
        cardLayout.setSpacing(true);
        
		// 提交
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-primary");
		submit.setWidth("100px");

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			LCDetailList.clear();

			if (cards.size() < 1) {
				NotificationUtil.error("Please select a resource at least");
				submit.setEnabled(true);
				return;
			}
			
			for (ResourceCard card :cards) {
				if (!card.checkCard()) {
					submit.setEnabled(true);
					return ;
				}
			}

			int count = 0;
			String contract = "";
			
			for (ResourceCard card : cards) {
				if (count == 0) {
					contract = card.getResource().getContract().getContractId();
				} else {
					String tmp = card.getResource().getContract().getContractId();

					if (!StringUtils.equals(contract, tmp)) {
						count += 1;
						Notification.show("Please select the same Contract, error in line "+count+".");
						return;
					}
				}

				Label resourceRef = (Label) (item.getItemProperty("resourceRef").getValue());

				HorizontalLayout quantityLayout = (HorizontalLayout) (item.getItemProperty("allquantity").getValue());

				Double quantity = 0D;
				Double negative = 0D;
				Double positive = 0D;

				Iterator<Component> iterator = quantityLayout.getComponentIterator();
				while (iterator.hasNext()) {
					Component component = iterator.next();
					if (component instanceof TextField) {
						TextField tmp = (TextField) component;

						Double d = StringUtils.isEmpty(tmp.getValue()) ? 0D : new Double(tmp.getValue());

						switch (component.getId()) {
						case "quantity":
							if(tmp.getValue().equals("")){
								NotificationUtil.error("quantity can  not be null!"); 
								return;
							}
							tmp.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,5})?$", "Quantity must be a decimal up to five places precision"));
							quantity = d;
							break;
						case "negative":
							if(tmp.getValue().equals("")){
								NotificationUtil.error("Negative of quantity can  not be null!"); 
								return;
							}
							negative = d;
							break;
						case "positive":
							if(tmp.getValue().equals("")){
								NotificationUtil.error("Positive of quantity can not be null!"); 
								return;
							}
							positive = d;
							break;
						default:
							break;
						}
					}
				}
				
				
				TextField price = (TextField) (item.getItemProperty("price").getValue());

				TextField ppCalculation = (TextField) (item.getItemProperty("ppCalculation").getValue());
				
				

				if(ppCalculation.getValue().equals("")){
					NotificationUtil.error("Provisional Price Calculation can not be null");
					return;
				}

				//DateField latestShipmentDate = (DateField) (item.getItemProperty("latestShipmentDate").getValue());

				LcResourceMapping LCDetail = new LcResourceMapping();
				LCDetail.setAmount(new Double(price.getValue()));
				
		
				LCDetail.setQunatity(quantity);
				LCDetail.setPositiveTolerance(positive);
				LCDetail.setNegativeTolerance(negative);
				LCDetail.setResource(contractResourceService.findByResourceRef(resourceRef.getValue()));
				LCDetail.setProvisionalPriceCalculation(ppCalculation.getValue());
				//LCDetail.setLatestShipmentDate(latestShipmentDate.getValue());

				//LCDetail.setLatestShipmentDate(LCDetail.getResource().getLatestShipmentDate());
				LCDetailList.add(LCDetail);
				
				LCDetailList.add(card.getLcResourceMapping());
				
				count ++;
			}

			if (window != null) {
				window.setLcResourceMappingList(LCDetailList);
				window.refreshEditData();
			}

			close();
		});

		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
/*		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
*/		
		setCaption("Select Resource");
		setContent(mainLayout);
		setModal(true);
	}

	public void initData(List<LcResourceMapping> LCDetailList) {
		cards.clear();
		cardLayout.removeAllComponents();
		
		if (!ObjectUtils.isEmpty(LCDetailList)) {
            for (LcResourceMapping lcResourceMapping : LCDetailList) {
            	if (lcResourceMapping.getResource() == null) {
            		continue;
            	}
            	
            	lcResourceMapping.setLetterofcredit(lc);
            	
            	ResourceCard card = context.getBean(ResourceCard.class);
                card.init(lcResourceMapping, AddLCDetailWindow.this);
                
                cards.add(card);
                cardLayout.addComponent(card);
            }
        }
	}
	
	public void addOneRow(String resourceRef){
		Contractresource contractResource = contractResourceService.findByResourceRef(resourceRef);
		
		if (contractResource == null) {
			NotificationUtil.error("The Resource does not exist.");
			
    		return ;
    	}
		
		LcResourceMapping LCDetail = new LcResourceMapping();
		LCDetail.setResource(contractResource);
		LCDetail.setLetterofcredit(lc);
		
		ResourceCard card = context.getBean(ResourceCard.class);
        card.init(LCDetail, AddLCDetailWindow.this);
        
        cards.add(card);
        cardLayout.addComponent(card);

		if (contract == null) {
			contract = contractResource.getContract();
		}
	}

	public List<LcResourceMapping> getLCDetailList() {
		return LCDetailList;
	}


	public void setLCDetailList(List<LcResourceMapping> lCDetailList) {
		LCDetailList = lCDetailList;
	}

	public Letterofcredit getLc() {
		return lc;
	}


	public void setLc(Letterofcredit lc, Contract contract) {
		this.lc = lc;
		this.contract = contract;
	}

	@Override
	public void refreshCards(ResourceCard card) {
		cards.remove(card);
		cardLayout.removeComponent(card);
	}
}

