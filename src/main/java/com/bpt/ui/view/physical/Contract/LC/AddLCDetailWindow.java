package com.bpt.ui.view.physical.Contract.LC;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddLCDetailWindow extends Window implements ResourceCardRefresh {

	private Button submit;

	private ContractresourceService contractResourceService;

	private ApplicationContext context;

	private VerticalLayout cardLayout;
	private List<ResourceCard> cards = new ArrayList<>();

	private List<LcResourceMapping> LCDetailList;
	
	private Letterofcredit lc;

	// 2017-02-21 BE-49
	private Contract contract;

	public AddLCDetailWindow(@Autowired ApplicationContext context, AddLC window) {
		super(); // Set window caption
		center();

		this.context = context;
		
		contractResourceService = context.getBean(ContractresourceService.class);

		LCDetailList = new Vector<>();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);

		Button add = new Button(StringConstants.Add_New_Resource);
		add.addStyleName("erp-btn erp-primary");
		add.addClickListener(e -> {
			Set<Integer> existSet = new HashSet<Integer>();

			int count = 0;
			for (ResourceCard card : cards) {
				Contractresource resource = card.getResource();
				existSet.add(resource.getId());

				if ((contract == null || contract.getId() == null) && count == 0) {
					contract = resource.getContract();
				}

				count++;
			}

			AddLCResourceWindow addLCResourceWindow = new AddLCResourceWindow(context, contract, this);
			addLCResourceWindow.setData(lc, existSet);
			addLCResourceWindow.setWidth("800px");
			UI.getCurrent().addWindow(addLCResourceWindow);
		});

		mainLayout.addComponent(add);

		cardLayout = new VerticalLayout();
		mainLayout.addComponent(cardLayout);
		cardLayout.addStyleName("erp-componentAutoHeight erp-scrollable-y");
		cardLayout.setWidth("100%");
		cardLayout.setSpacing(true);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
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
                        NotificationUtil.show("Please select the same Contract, error in line "+count+".");
                        return;
                    }
                }
                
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
		setCaption(StringConstants.Select_Resource);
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
				card.initEdit(lcResourceMapping, AddLCDetailWindow.this);

				cards.add(card);
				cardLayout.addComponent(card);
			}
			
			if (cards.size() == 1) {
				cardLayout.setHeight("245px");
			} else {
				cardLayout.setHeight("495px");
			}
		}
	}
	
	public void addOneRow(String resourceRef) {
		Contractresource contractResource = contractResourceService.findByResourceRef(resourceRef);

		if (contractResource == null) {
			NotificationUtil.error("The Resource does not exist.");

			return;
		}
		
		if (cards.size() == 0) {
			cardLayout.setHeight("245px");
		} else {
			cardLayout.setHeight("495px");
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
