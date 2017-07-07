package com.bpt.ui.view.physical.Contract.loi;

import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.LoiDetail;
import com.bpt.service.CompanyService;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LoiDetailCard extends CustomComponent {
	
	private LoiDetail loiDetail;
	
	private BeanItemContainer<Company> advisingTradeContainer;
	
	private CheckBox select;
	private Label resourceValue;
	private Label disportValue;
	private Label counterpartyValue;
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
		HorizontalLayout cardStyle = new HorizontalLayout();
		cardStyle.setWidth("100%");
		cardStyle.addStyleName("erp-card");
		
		CssLayout cardBody = new CssLayout();
		cardStyle.addComponent(cardBody);
		cardStyle.setExpandRatio(cardBody, 1.0f);
		cardBody.addStyleName("erp-card-body");
		cardBody.setWidth("100%");

		VerticalLayout body = new VerticalLayout();
		cardBody.addComponent(body);
		body.addComponent(buildGridLayout());
		
		setCompositionRoot(cardStyle);
		setSizeFull();
	}
	
	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 2);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		
		// 资源
		Label resourceLabel = new Label(StringConstants.Import_Export);
		resourceLabel.addStyleName("erp-form-label");
		resourceValue = new Label();
		resourceValue.addStyleName("erp-form-control");
		
		// 卸港
		Label disportLabel = new Label(StringConstants.Port_of_Discharge);
		disportLabel.addStyleName("erp-form-label");
		disportValue = new Label();
		disportValue.addStyleName("erp-form-control");
		
		CssLayout btLayout = new CssLayout();
		btLayout.setWidth("100%");
		btLayout.addStyleName("erp-bg-f5 erp-pull-right");
		
		select = new CheckBox();
		btLayout.addComponent(select);
		
		// 合同方
		Label counterpartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterpartyLabel.addStyleName("erp-form-label");
		counterpartyValue = new Label();
		counterpartyValue.addStyleName("erp-form-control");
		
		List<Company> advisingTradeList = companyService.findByCompanyTypeId(ItemEnum.getInstance().COMMERCIAL_TRADER.getId());
		
		advisingTradeContainer = new BeanItemContainer<Company>(Company.class);
		advisingTradeContainer.removeAllItems();
		advisingTradeContainer.addAll(advisingTradeList);
		
		// 下家签发
		Label deliverLabel = new Label(StringConstants.Export_Deliver);
		deliverLabel.addStyleName("erp-form-label");
		
		deliverValue = new ComboBox();
		deliverValue.setContainerDataSource(advisingTradeContainer);
		deliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		deliverValue.setItemCaptionPropertyId("companyCode");
		deliverValue.setNullSelectionAllowed(false);
		
		// 下家接受
		Label issuerLabel = new Label(StringConstants.Export_Issuer);
		issuerLabel.addStyleName("erp-form-label");
		
		issuerValue = new ComboBox();
		issuerValue.setContainerDataSource(advisingTradeContainer);
		issuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		issuerValue.setItemCaptionPropertyId("companyCode");
		issuerValue.setNullSelectionAllowed(false);
		
		gridLayout.addComponent(resourceLabel, 0, 0);
		gridLayout.addComponent(resourceValue, 1, 0);
		gridLayout.addComponent(disportLabel, 2, 0);
		gridLayout.addComponent(disportValue, 3, 0);
		gridLayout.addComponent(btLayout, 4, 0, 5, 0);
		
		gridLayout.addComponent(counterpartyLabel, 0, 1);
		gridLayout.addComponent(counterpartyValue, 1, 1);
		gridLayout.addComponent(deliverLabel, 2, 1);
		gridLayout.addComponent(deliverValue, 3, 1);
		gridLayout.addComponent(issuerLabel, 4, 1);
		gridLayout.addComponent(issuerValue, 5, 1);
		
		return gridLayout;
	}

	public void initData(LoiDetail loiDetail, Map<String, Company> selectedMap) {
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
			.append(loiDetail.getDisport().getId());
		} else {
			key.append("_");
		}
		
		if (selectedMap.containsKey(key.toString())) {
			select.setValue(true);
			
			Company advisingTrade = selectedMap.get(key);
			if (advisingTrade != null) {
				deliverValue.select(advisingTrade);
				issuerValue.select(advisingTrade);
			}
		}
	}
}
