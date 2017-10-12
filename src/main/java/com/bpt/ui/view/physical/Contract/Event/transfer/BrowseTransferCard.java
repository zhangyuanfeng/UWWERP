package com.bpt.ui.view.physical.Contract.Event.transfer;

import javax.annotation.PostConstruct;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ContractConfirmedTransfer;
import com.bpt.entity.User;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseTransferCard extends CustomComponent {
	
	private Label traderValue;
	private Label profitCenterValue;
	private Label transferDescriptionValue;
	
	private ERPPanel panel;

	public BrowseTransferCard() {
	}
	
	@PostConstruct
	private void init() {
		initUI();
	}

	/**
	 * 初始化DisportDeclarationCard
	 * @param disportDeclaration
	 * @param countQtyBil
	 * @param DDRefresh
	 */
	public void init(ContractConfirmedTransfer contractConfirmedTransfer) {
		if (contractConfirmedTransfer == null)
			return ;
		
		String txt = "";
		String amendTxt = "";
		if (contractConfirmedTransfer.getTrader() != null) {
			User trader = contractConfirmedTransfer.getTrader();
			
			txt = trader.getUserid();
			if (contractConfirmedTransfer.getLatestTrader() != null 
					&& !trader.equals(contractConfirmedTransfer.getLatestTrader())) {
				amendTxt = contractConfirmedTransfer.getLatestTrader().getUserid();
				traderValue.setValue(this.getAmend(txt, amendTxt));
			} else {
				traderValue.setValue(txt);
			}
		}
		
		txt = "";
		amendTxt = "";
		if (contractConfirmedTransfer.getProfitCenter() != null) {
			CompanyTeam profitCenter = contractConfirmedTransfer.getProfitCenter();
			
			txt = profitCenter.getName();
			if (contractConfirmedTransfer.getLatestProfitCenter() != null 
					&& !profitCenter.equals(contractConfirmedTransfer.getLatestProfitCenter())) {
				amendTxt = contractConfirmedTransfer.getLatestProfitCenter().getName();
				profitCenterValue.setValue(this.getAmend(txt, amendTxt));
			} else {
				profitCenterValue.setValue(txt);
			}
		}
		
		transferDescriptionValue.setValue(StringUtils.ObjectToString(contractConfirmedTransfer.getTransferDescription()));
	}
	
	private void initUI() {
		// 自定义容器
		panel = new ERPPanel();
		setCompositionRoot(panel);
		
		GridLayout mainInfo = new GridLayout(6, 3);
		panel.addBodyContent(mainInfo);
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);
		
		// Trader
		Label traderLabel = new Label(StringConstants.TRADER);
		traderValue = new Label();
		traderValue.setContentMode(ContentMode.HTML);
		
		// profitCenter
		Label profitCenterLabel = new Label(StringConstants.ProfitCenter);
		profitCenterValue = new Label();
		profitCenterValue.setContentMode(ContentMode.HTML);
		
		Label descriptionLabel = new Label(StringConstants.DESCRIPTION);
		transferDescriptionValue = new Label();
		
		mainInfo.setColumnExpandRatio(0, 1.0f);
		mainInfo.setColumnExpandRatio(1, 2.0f);
		
		mainInfo.addComponent(traderLabel, 0, 0);
		mainInfo.addComponent(traderValue, 1, 0);
		mainInfo.addComponent(profitCenterLabel, 0, 1);
		mainInfo.addComponent(profitCenterValue, 1, 1);
		mainInfo.addComponent(descriptionLabel, 0, 2);
		mainInfo.addComponent(transferDescriptionValue, 1, 2);
	}
	
	private String getAmend(String txt, String amendTxt) {
		if (amendTxt != null && !amendTxt.equals("") && !amendTxt.equals(txt)) {
			return "<span class=\"erp-txt-lineth erp-txt-red\">" + amendTxt + "</span>" + txt;
		} else {
			return txt;
		}
	}
}
