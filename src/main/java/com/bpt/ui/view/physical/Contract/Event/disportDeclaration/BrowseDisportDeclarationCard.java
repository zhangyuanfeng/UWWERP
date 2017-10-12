package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.text.DecimalFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.DisportDeclaration;
import com.bpt.service.BLDDMappingService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseDisportDeclarationCard extends CustomComponent {

	private Label DisportDeclarationValue;
	private Label DisportAgentValue;
	private Label AgentNominatorValue;
	private Label QtyDeclaredValue;
	private BeanItemContainer<BLDDMapping> blDDMappingContainer;
	private ERPPanel panel;

	@Autowired
	private BLDDMappingService blDDMappingService;

	public BrowseDisportDeclarationCard() {
		
	}
	
	@PostConstruct
	private void init() {
		initUI();
	}

	// 初始化数据
	public void init(DisportDeclaration disportDeclaration) {
		DecimalFormat df = new DecimalFormat("###,###,###.00"); 
		
		if (disportDeclaration.getPort() != null)
			DisportDeclarationValue.setValue(disportDeclaration.getPort().getName());
		
		if (disportDeclaration.getDisportAgent() != null)
			DisportAgentValue.setValue(disportDeclaration.getDisportAgent().getCompanyCode());
		
		if (disportDeclaration.getAgentNominator() != null)
			AgentNominatorValue.setValue(disportDeclaration.getAgentNominator().getCompanyCode());
		
		if (disportDeclaration.getQuantity() != null)
			QtyDeclaredValue.setValue(df.format(disportDeclaration.getQuantity()));
		
		List<BLDDMapping> list = blDDMappingService.findByDisportDeclaration(disportDeclaration);
		
		blDDMappingContainer.removeAllItems();
		blDDMappingContainer.addAll(list);
	}

	private void initUI() {

		// 自定义容器
		panel = new ERPPanel();
		setCompositionRoot(panel);
		
		GridLayout mainInfo = new GridLayout(6, 3);
		panel.addBodyContent(mainInfo);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);

		// ****************************** Line 1 *****************************
		Label DisportDeclaration = new Label(StringConstants.Disport_Declaration);
		DisportDeclaration.addStyleName("erp-control-label");
		DisportDeclarationValue = new Label();
		
		Label DisportAgent = new Label(StringConstants.Disport_Agent);
		DisportAgent.addStyleName("erp-control-label");
		DisportAgentValue = new Label();
		
		Label AgentNominator = new Label(StringConstants.Agent_Nominator);
		AgentNominator.addStyleName("erp-control-label");
		AgentNominatorValue = new Label();

		// ****************************** Line 2 *****************************
		Label QtyDeclared = new Label(StringConstants.Qty_Declared);
		QtyDeclared.addStyleName("erp-control-label");
		QtyDeclaredValue = new Label();
		
		mainInfo.addComponent(DisportDeclaration, 0, 0);
		mainInfo.addComponent(DisportDeclarationValue, 1, 0);
		mainInfo.addComponent(DisportAgent, 2, 0);
		mainInfo.addComponent(DisportAgentValue, 3, 0);
		mainInfo.addComponent(AgentNominator, 4, 0);
		mainInfo.addComponent(AgentNominatorValue, 5, 0);
		
		mainInfo.addComponent(QtyDeclared, 0, 1);
		mainInfo.addComponent(QtyDeclaredValue, 1, 1);
		
		Table table = new Table();
		panel.addBodyContent(table);
		
		blDDMappingContainer = new BeanItemContainer<BLDDMapping>(BLDDMapping.class);
		table.setContainerDataSource(blDDMappingContainer);
		
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(3);
		table.setWidth("100%");
		table.setColumnHeader("blId", StringConstants.Bill_ID);
		table.setColumnHeader("blRef", StringConstants.Bill_Ref);
		table.setColumnHeader("weight", StringConstants.Bill_Qty);
		table.setColumnHeader("amount", StringConstants.Qty);

		table.addGeneratedColumn("blId", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping elementData = (BLDDMapping) itemId;
				
				return new Label(elementData.getBl().getId().toString());
			}
		});
		
		table.addGeneratedColumn("blRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping elementData = (BLDDMapping) itemId;
				
				return new Label(elementData.getBl().getBlRef());
			}
		});
		
		table.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping elementData = (BLDDMapping) itemId;
				
				return new Label(NumberUtils.bigDecimalToString(elementData.getBl().getWeight()));
			}
		});

		table.setVisibleColumns("blId", "blRef", "weight", "amount");
	}
}
