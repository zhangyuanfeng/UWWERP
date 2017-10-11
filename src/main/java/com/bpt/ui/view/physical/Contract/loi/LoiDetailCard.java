package com.bpt.ui.view.physical.Contract.loi;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Company;
import com.bpt.entity.LoiDetail;
import com.bpt.service.CompanyService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.event.MouseEvents.ClickEvent;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LoiDetailCard extends CustomComponent {
	
	private LoiDetail loiDetail;
	
	private ERPPanel cardStyle;
	private CheckBox select;
	
	private Label resourceValue;
	private Label brandValue;
	private Label vesselValue;
	private Label vesselMovementValue;
	
	private Label disportValue;
	private Label blDateValue;
	private Label blAmountValue;
	private Label agentValue;
	private Label agentNominationValue;
	
	private Label counterpartyValue;
	private Label lcCounterPartyValue;
	private Label lcStatusValue;
	
	private ComboBox deliverValue;
	private ComboBox issuerValue;
	
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;
	
	public LoiDetailCard() {

	}

	@PostConstruct
	private void init() {
		initUI();
	}
	
	public void initUI() {
		cardStyle = new ERPPanel();
		setCompositionRoot(cardStyle);
		setSizeFull();
		
		CssLayout panelHeader = cardStyle.getPanelHeader();
		
		Collection<?> listeners = panelHeader.getListeners(ClickEvent.class);
		if (!ObjectUtils.isEmpty(listeners)) {
			for (Object listener : listeners) {
				panelHeader.removeLayoutClickListener((LayoutClickListener) listener);
			}
		}
		
		select = new CheckBox();
		cardStyle.addHeaderComponents(select);
		
		GridLayout info = buildInfoLayout();
		cardStyle.addBodyContent(info);
		
		GridLayout gridLayout = buildGridLayout();
		cardStyle.addBodyContent(gridLayout);
		
		cardStyle.addLayoutClickListener(new LayoutClickListener() {
			@Override
			public void layoutClick(LayoutClickEvent event) {
				if(event.isDoubleClick()) {
					select.setValue(!select.getValue());
				}
			}
		});
		
		panelHeader.addLayoutClickListener(e -> {
			select.setValue(!select.getValue());
		});
	}
	
	private GridLayout buildInfoLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(8, 4);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		
		gridLayout.setColumnExpandRatio(0, 1f);
		gridLayout.setColumnExpandRatio(1, 1.5f);
		gridLayout.setColumnExpandRatio(2, 1f);
		gridLayout.setColumnExpandRatio(3, 1.5f);
		gridLayout.setColumnExpandRatio(4, 1f);
		gridLayout.setColumnExpandRatio(5, 1.5f);
		gridLayout.setColumnExpandRatio(6, 1f);
		gridLayout.setColumnExpandRatio(7, 1.5f);
		
		// 资源
		Label resourceLabel = new Label(StringConstants.RESOURCE_REF);
		resourceLabel.addStyleName("erp-control-label");
		resourceValue = new Label();
		resourceValue.addStyleName("erp-form-control");
		
		//品名
		Label brandLabel = new Label(StringConstants.Brand);
		brandLabel.addStyleName("erp-control-label");
		
		brandValue = new Label();
		brandValue.addStyleName("erp-form-control");
		
		// 船名
		Label vesselLabel = new Label(StringConstants.Vessel);
		vesselLabel.addStyleName("erp-control-label");
		
		vesselValue = new Label();	
		vesselValue.addStyleName("erp-form-control");
		
		//船动态
		Label vesselMovementLabel = new Label(StringConstants.Vessel_Movement);
		vesselMovementLabel.addStyleName("erp-control-label");
		
		vesselMovementValue = new Label();
		vesselMovementValue.addStyleName("erp-form-control");
		
		// 卸港
		Label disportLabel = new Label(StringConstants.Port_of_Discharge);
		disportLabel.addStyleName("erp-control-label");
		disportLabel.setHeight("66px");
		disportValue = new Label();
		disportValue.addStyleName("erp-form-control");
		
		// 提单日
		Label blDateLabel = new Label(StringConstants.BL_Date);
		blDateLabel.addStyleName("erp-control-label");
		
		blDateValue = new Label();
		blDateValue.addStyleName("erp-form-control");
		
		// 提单量
		Label blAmountLabel = new Label(StringConstants.BL_Amount);
		blAmountLabel.addStyleName("erp-control-label");
		
		blAmountValue = new Label();
		blAmountValue.addStyleName("erp-form-control");
		
		// 代理
		Label agentLabel = new Label(StringConstants.Agent);
		agentLabel.addStyleName("erp-control-label");
		
		agentValue = new Label();
		agentValue.addStyleName("erp-form-control");

		//代理提名
		Label agentNominationLabel = new Label(StringConstants.Agent_Nominator);
		agentNominationLabel.addStyleName("erp-control-label");
		
		agentNominationValue = new Label();
		agentNominationValue.addStyleName("erp-form-control");
		
		// 合同方
		Label counterpartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterpartyLabel.addStyleName("erp-control-label");
		counterpartyValue = new Label();
		counterpartyValue.addStyleName("erp-form-control");
		
		//开证方
		Label lcCounterPartyLabel = new Label(StringConstants.LC_ISSUER);
		lcCounterPartyLabel.addStyleName("erp-control-label");
		
		lcCounterPartyValue = new Label();	
		lcCounterPartyValue.addStyleName("erp-form-control");
		
		//开证状态
		Label lcStatusLabel = new Label(StringConstants.LC_Status);
		lcStatusLabel.addStyleName("erp-control-label");
		
		lcStatusValue = new Label();
		lcStatusValue.addStyleName("erp-form-control");
		
		gridLayout.addComponent(resourceLabel, 0, 0);
		gridLayout.addComponent(resourceValue, 1, 0);
		gridLayout.addComponent(brandLabel, 2, 0);
		gridLayout.addComponent(brandValue, 3, 0);
		gridLayout.addComponent(vesselLabel, 4, 0);
		gridLayout.addComponent(vesselValue, 5, 0);
		gridLayout.addComponent(vesselMovementLabel, 6, 0);
		gridLayout.addComponent(vesselMovementValue, 7, 0);
		
		gridLayout.addComponent(disportLabel, 0, 1, 0, 2);
		gridLayout.addComponent(disportValue, 1, 1, 1, 2);
		gridLayout.addComponent(blDateLabel, 2, 1);
		gridLayout.addComponent(blDateValue, 3, 1);
		gridLayout.addComponent(blAmountLabel, 4, 1);
		gridLayout.addComponent(blAmountValue, 5, 1, 7, 1);
		
		gridLayout.addComponent(agentLabel, 2, 2);
		gridLayout.addComponent(agentValue, 3, 2, 5, 2);
		gridLayout.addComponent(agentNominationLabel, 6, 2);
		gridLayout.addComponent(agentNominationValue, 7, 2);
		
		gridLayout.addComponent(counterpartyLabel, 0, 3);
		gridLayout.addComponent(counterpartyValue, 1, 3);
		gridLayout.addComponent(lcCounterPartyLabel, 2, 3);
		gridLayout.addComponent(lcCounterPartyValue, 3, 3);
		gridLayout.addComponent(lcStatusLabel, 4, 3);
		gridLayout.addComponent(lcStatusValue, 5, 3);
		
		Label label3 = new Label();
		gridLayout.addComponent(label3, 6, 3);
		label3.addStyleName("erp-form-control");
		
		Label value3 = new Label();
		gridLayout.addComponent(value3, 7, 3);
		value3.addStyleName("erp-form-control");
		
		return gridLayout;
	}
	
	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 1);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		
		gridLayout.setColumnExpandRatio(0, 1f);
		gridLayout.setColumnExpandRatio(1, 1.5f);
		gridLayout.setColumnExpandRatio(2, 1f);
		gridLayout.setColumnExpandRatio(3, 1.5f);
		gridLayout.setColumnExpandRatio(4, 1f);
		gridLayout.setColumnExpandRatio(5, 1.5f);
		
		BeanItemContainer<Company> issuerContainer = new BeanItemContainer<Company>(Company.class);
		issuerContainer.removeAllItems();
		
		BeanItemContainer<Company> deliverContainer = new BeanItemContainer<Company>(Company.class);
		deliverContainer.removeAllItems();
		
		List<Company> advisingTradeList = companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		issuerContainer.addAll(advisingTradeList);
		deliverContainer.addAll(advisingTradeList);
		
		// 下家接受
		Label issuerLabel = new Label(StringConstants.Export_Issuer);
		issuerLabel.addStyleName("erp-form-label");
		
		issuerValue = new ComboBox();
		issuerValue.setRequired(true);
		issuerValue.setRequiredError("Export Issuer can not be null.");
		issuerValue.setContainerDataSource(issuerContainer);
		issuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		issuerValue.setItemCaptionPropertyId("companyCode");
		
		issuerValue.addValueChangeListener(e -> {
			try {
				issuerValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				issuerValue.setValidationVisible(true);
			}
		});
		
		// 下家签发
		Label deliverLabel = new Label(StringConstants.Export_Deliver);
		deliverLabel.addStyleName("erp-form-label");
		
		deliverValue = new ComboBox();
		deliverValue.setRequired(true);
		deliverValue.setRequiredError("Export Deliver can not be null.");
		deliverValue.setContainerDataSource(deliverContainer);
		deliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		deliverValue.setItemCaptionPropertyId("companyCode");
		
		deliverValue.addValueChangeListener(e -> {
			try {
				deliverValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				deliverValue.setValidationVisible(true);
			}
		});
		
		gridLayout.addComponent(issuerLabel, 0, 0);
		gridLayout.addComponent(issuerValue, 1, 0);
		gridLayout.addComponent(deliverLabel, 2, 0);
		gridLayout.addComponent(deliverValue, 3, 0);
		
		Label label4 = new Label();
		gridLayout.addComponent(label4, 4, 0);
		label4.addStyleName("erp-form-label");
		
		gridLayout.addComponent(new Label(), 5, 0);
		
		return gridLayout;
	}

	public void initData(LoiDetail loiDetail, Map<String, LoiDetail> selectedMap) {
		StringBuffer key = new StringBuffer();
		StringBuffer caption = new StringBuffer();
		
		if (loiDetail.getResource() != null) {
			resourceValue.setValue(loiDetail.getResource().getResourceRef());
			
			key.append(loiDetail.getResource().getId().toString());
			caption.append(loiDetail.getResource().getResourceRef());
		}
		
		if (loiDetail.getDisport() != null) {
			disportValue.setValue(loiDetail.getDisport().getName());
			
			key.append("_")
			.append(loiDetail.getDisport().getId().toString());
			caption.append("_")
			.append(loiDetail.getDisport().getName());
		} else {
			key.append("_");
		}
		
		if (loiDetail.getCounterparty() != null) {
			counterpartyValue.setValue(loiDetail.getCounterparty().getCompanyCode());
			
			key.append("_")
			.append(loiDetail.getCounterparty().getId().toString());
			caption.append("_")
			.append(loiDetail.getCounterparty().getCompanyCode());
		} else {
			key.append("_");
		}
		
		cardStyle.setHeader(caption.toString());
		
		SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
		
		if (loiDetail.getResource() != null && loiDetail.getResource().getCommodity() != null)
			brandValue.setValue(loiDetail.getResource().getCommodity().getName());
		if (loiDetail.getVessel() != null)
			vesselValue.setValue(loiDetail.getVessel().getName());
		if (loiDetail.getMovement() != null) {
			String vesselMovement = loiDetail.getMovement().getDetail();
			if (loiDetail.getMovement().getEventTime() != null) 
				vesselMovement += " "+sdf.format(loiDetail.getMovement().getEventTime());
			
			vesselMovementValue.setValue(vesselMovement);
		}
		if (loiDetail.getBlDate() != null)
			blDateValue.setValue(sdf.format(loiDetail.getBlDate()));
		blAmountValue.setValue(loiDetail.getBlAmount());
		if (loiDetail.getAgent() != null)
			agentValue.setValue(loiDetail.getAgent().getCompanyName());
		if (loiDetail.getAgentNomination() != null)
			agentNominationValue.setValue(loiDetail.getAgentNomination().getCompanyCode());
		if (loiDetail.getLcCounterparty() != null)
			lcCounterPartyValue.setValue(loiDetail.getLcCounterparty().getCompanyCode());
		if (loiDetail.getLcStatus() != null)
			lcStatusValue.setValue(loiDetail.getLcStatus().getName());
		else
			lcStatusValue.setValue("Not open LC");
		
		if (!ObjectUtils.isEmpty(selectedMap) && selectedMap.containsKey(key.toString())) {
			select.setValue(true);
			loiDetail = selectedMap.get(key.toString());
		}
		
		this.loiDetail = loiDetail;
		
		issuerValue.select(loiDetail.getIssuer());
		
		if (loiDetail.getDeliver() != null) {
			deliverValue.select(loiDetail.getDeliver());
		} else {			
			deliverValue.select(applicationConfiguration.getDefaultIntLE());
		}
		
		if(loiDetail.getLoiStatus() != null 
				&& loiDetail.getLoiStatus().getId().intValue() == ItemEnum.getInstance().LOI_STATUS_CONFIRM.getId()){
			select.setEnabled(false);
			issuerValue.setEnabled(false);
			deliverValue.setEnabled(false);
		}else{
			select.setVisible(true);
			issuerValue.setEnabled(true);
			deliverValue.setEnabled(true);
		}
	}
	
	public LoiDetail getLoiDetail() {
		LoiDetail detail = new LoiDetail();
		
		BeanUtils.copyProperties(loiDetail, detail);
		
		if (issuerValue.getValue() != null)
			detail.setIssuer((Company) issuerValue.getValue());
		else
			detail.setIssuer(null);
		
		if (deliverValue.getValue() != null)
			detail.setDeliver((Company) deliverValue.getValue());
		else
			detail.setDeliver(null);
		
		if (select.getValue())
			return detail;
		else
			return null;
	}
	
	public LoiDetail getSumbitLoiDetail() {
		if(agentValue.getValue()==null){
			NotificationUtil.error("No Port Agent Value.");
			
			select.setValue(false);
			
			return null;
		}
		
		if(agentNominationValue.getValue()==null){
			NotificationUtil.error("No Port Agent Nomination Value.");
			
			select.setValue(false);
			
			return null;
		}
		
		try {
			issuerValue.validate();
			deliverValue.validate();
		} catch (InvalidValueException invalidValueException) {
			NotificationUtil.show(invalidValueException.getMessage());
			
			issuerValue.setValidationVisible(true);
			deliverValue.setValidationVisible(true);
			
			return null;
		}
		
		return getLoiDetail();
	}

	public CheckBox getSelect() {
		return select;
	}

	public void setSelect(CheckBox select) {
		this.select = select;
	}

	public ComboBox getDeliverValue() {
		return deliverValue;
	}

	public void setDeliverValue(ComboBox deliverValue) {
		this.deliverValue = deliverValue;
	}

	public ComboBox getIssuerValue() {
		return issuerValue;
	}

	public void setIssuerValue(ComboBox issuerValue) {
		this.issuerValue = issuerValue;
	}
}
