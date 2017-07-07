package com.bpt.ui.view.physical.Contract.loi;

import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.LoiDetail;
import com.bpt.service.CompanyService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LoiDetailCard extends CustomComponent {
	
	private LoiDetail loiDetail;
	
	private BeanItemContainer<Company> advisingTradeContainer;
	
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
		
		select = new CheckBox();
		select.addStyleName("erp-btn erp-primary");
		cardStyle.addHeaderComponents(select);
		
		GridLayout info = buildGridLayout();
		cardStyle.addBodyContent(info);
		
		cardStyle.addLayoutClickListener(new LayoutClickListener() {
			@Override
			public void layoutClick(LayoutClickEvent event) {
				if(event.isDoubleClick()) {
					select.setValue(!select.getValue());
				}
			}
		});
	}
	
	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 3);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(true);
		
		// 资源
		Label resourceLabel = new Label(StringConstants.Import_Export);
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
		
		List<Company> advisingTradeList = companyService.findByCompanyTypeId(ItemEnum.getInstance().COMMERCIAL_TRADER.getId());
		
		advisingTradeContainer = new BeanItemContainer<Company>(Company.class);
		advisingTradeContainer.removeAllItems();
		advisingTradeContainer.addAll(advisingTradeList);
		
		// 下家接受
		Label issuerLabel = new Label(StringConstants.Export_Issuer);
		issuerLabel.addStyleName("erp-control-label");
		
		issuerValue = new ComboBox();
		issuerValue.setContainerDataSource(advisingTradeContainer);
		issuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		issuerValue.setItemCaptionPropertyId("companyCode");
		issuerValue.setNullSelectionAllowed(false);
		
		// 下家签发
		Label deliverLabel = new Label(StringConstants.Export_Deliver);
		deliverLabel.addStyleName("erp-control-label");
		
		deliverValue = new ComboBox();
		deliverValue.setContainerDataSource(advisingTradeContainer);
		deliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		deliverValue.setItemCaptionPropertyId("companyCode");
		deliverValue.setNullSelectionAllowed(false);
		
		gridLayout.addComponent(resourceLabel, 0, 0);
		gridLayout.addComponent(resourceValue, 1, 0);
		gridLayout.addComponent(disportLabel, 2, 0);
		gridLayout.addComponent(disportValue, 3, 0);
		gridLayout.addComponent(counterpartyLabel, 4, 0);
		gridLayout.addComponent(counterpartyValue, 5, 0);
		
		gridLayout.addComponent(brandLabel, 0, 1);
		gridLayout.addComponent(brandValue, 1, 1);
		gridLayout.addComponent(vesselLabel, 2, 1);
		gridLayout.addComponent(vesselValue, 3, 1);
		gridLayout.addComponent(vesselMovementLabel, 4, 1);
		gridLayout.addComponent(vesselMovementValue, 5, 1);
		
		gridLayout.addComponent(issuerLabel, 0, 2);
		gridLayout.addComponent(issuerValue, 1, 2);
		gridLayout.addComponent(deliverLabel, 2, 2);
		gridLayout.addComponent(deliverValue, 3, 2);
		
		return gridLayout;
	}

	public void initData(LoiDetail loiDetail, Set<String> selectedSet) {
		this.loiDetail = loiDetail;
		
		StringBuffer key = new StringBuffer();
		
		if (loiDetail.getResource() != null) {
			resourceValue.setValue(loiDetail.getResource().getResourceRef());
			
			key.append(loiDetail.getResource().getId());
		}
		
		if (loiDetail.getDisport() != null) {
			disportValue.setValue(loiDetail.getDisport().getName());
			
			key.append("_")
			.append(loiDetail.getDisport().getId());
		} else {
			key.append("_");
		}
		
		if (loiDetail.getCounterparty() != null) {
			disportValue.setValue(loiDetail.getCounterparty().getCompanyName());
			
			key.append("_")
			.append(loiDetail.getCounterparty().getId());
		} else {
			key.append("_");
		}
		
		issuerValue.select(loiDetail.getIssuer());
		
		if (loiDetail.getDeliver() != null) {
			deliverValue.select(loiDetail.getDeliver());
		} else {
			Company PSU = companyService.findByCode("PSU");
			
			deliverValue.select(PSU);
		}
		
		cardStyle.setHeader(key.toString());
		
		if (selectedSet.contains(key.toString())) {
			select.setValue(true);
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
}
