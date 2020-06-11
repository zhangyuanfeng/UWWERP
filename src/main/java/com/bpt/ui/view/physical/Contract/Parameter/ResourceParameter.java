package com.bpt.ui.view.physical.Contract.Parameter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ResourceComponentService;
import com.constant.ItemConstants;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.VerticalLayout;

/**
 * 显示资源Parameter界面，每笔资源一个
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ResourceParameter extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	
	private VerticalLayout mainLayout;

	private List<BLParameter> blParameterList;
	
	private ResourceComponentTemplete resourceComponentTemplete;

	// 资源组成
	private List<ResourceComponent> copyComponents = new ArrayList<>();

	// 阶段/船
	private String stageAndPort;

	private Contractresource resource;

	@PostConstruct
	private void initInit() {
		initUI();
	}

	public void setResource(Contractresource resource) {
		this.resource = resource;
		initCaption(resource);
	}

	private void initUI() {
		setSizeFull();

		mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void refreshUI() {	
		mainLayout.removeAllComponents();
		ContractParameter contractParameter = context.getBean(ContractParameter.class, this);
		contractParameter.initData(resource);
		mainLayout.addComponent(contractParameter);
		
		// 提单WMT DMT的汇总值
		BLSummary bLSummary = new BLSummary();
		mainLayout.addComponent(bLSummary);

		if (blParameterList == null) {
			blParameterList = new Vector();
		} else {
			blParameterList.clear();
		}

		resourceComponentTemplete =	new ResourceComponentTemplete();
		resourceComponentTemplete.setComponetList(resourceComponentService.findByContractresource(resource));

		// 找到资源的所有提单
		List<BLResourceMapping> mappings = blResourceMappingService.findByContractResource(resource);
		
		for (BLResourceMapping mapping : mappings) {
			BLParameter bLParameter = context.getBean(BLParameter.class);
			bLParameter.setbLSummary(bLSummary);
			bLParameter.initData(mapping , resourceComponentTemplete);
			bLParameter.initResourceParameterData(this);
			bLParameter.setContractParameter(contractParameter);
			mainLayout.addComponent(bLParameter);
			blParameterList.add(bLParameter);
			
			contractParameter.addBLParameter(bLParameter);
		}
		
		bLSummary.setResourceComponentTemplete(resourceComponentTemplete);
		bLSummary.refreshSummary();
	}

	public void save() {
		for (BLParameter bLParameter : blParameterList) {
			System.out.println("Resource Parameter Save.");
			bLParameter.save();
		}
	}

	public void copyBLParameter(List<ResourceComponent> resourceComponents) {
		for (BLParameter bLParameter : blParameterList) {
			bLParameter.copyData(resourceComponents);
		}
	}

	private void initCaption(Contractresource resource) {
		Contract contract = resource.getContract();
		boolean isSell = contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
		String caption = "";
		// Panel的标题
		if (isSell) {
			if (resource.getCounterpartyResource() != null) {
				caption = "Resource Id:" + resource.getCounterpartyResource().getResourceRef();
			}
		} else {
			caption = "Resource Id:" + resource.getResourceRef();
		}
		setCaption(caption);
	}

	public List<ResourceComponent> getCopyComponents() {
		return copyComponents;
	}

	public void setCopyComponents(List<ResourceComponent> copyComponents) {
		this.copyComponents = copyComponents;
	}

	public String getStageAndPort() {
		return stageAndPort;
	}

	public void setStageAndPort(String stageAndPort) {
		this.stageAndPort = stageAndPort;
	}

	public void copyToAllBL() {
		for (BLParameter bLParameter : blParameterList) {
			bLParameter.pasteComponent();
		}
	}
}
