package com.bpt.ui.component;

import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

/**
 * @author 周昌旭 弹出确认框
 */
@SuppressWarnings("serial")
public class MessageBoxWithTextFieldInput extends Window {

	private VerticalLayout mainLayout;
	private Button btnYes;
	private Button btnNo;
	private Label messageLabel;
	private Label messageIcon;
	private CssLayout btnLayout;
	private TextField input = new TextField();

	public MessageBoxWithTextFieldInput() {
		initUI();
	}

	public MessageBoxWithTextFieldInput(String val) {
		initUI();
		this.input.setValue(val);
		
	}
	public void setInfo(String info){
		messageLabel.setValue(info);
	}
	// 确认图标
	public void setBtnConfirmIcon(){
		messageIcon.addStyleName("erp-messageBox-icon-confirm");
		buildBtn("confirm");
	}
	// 删除图标
	public void setBtnDeleteIcon(){
		messageIcon.addStyleName("erp-messageBox-icon-delete");
		buildBtn("delete");
	}
	// 警示图标
	public void setBtnWarningIcon(){
		messageIcon.addStyleName("erp-messageBox-icon-warning");
		buildBtn("warning");
	}
	// 默认图标
	public void setBtnDefaultIcon(){
		messageIcon.addStyleName("erp-messageBox-icon-default");
		buildBtn("default");
	}

	public void setYesBtnEvent(ClickListener event){		
		btnYes.addClickListener(event);
	}

	public void setNoBtnEvent(ClickListener event){
		btnNo.addClickListener(event);
	}

	private void initUI() {
		this.addStyleName("erp-messageBox");

		// 主布局
		mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-messageBox-wrap");
		setContent(mainLayout);
		mainLayout.setWidth("400px");
		//mainLayout.setHeight("200px");
		setResizable(false);
		setModal(true);
		center();		
		//信息
		CssLayout	messageLayout =buildInfo();
		mainLayout.addComponent(messageLayout);
		mainLayout.setExpandRatio(messageLayout, 1f);

		mainLayout.addComponent(input);
		
		btnLayout = new CssLayout();
		btnLayout.addStyleName("erp-messageBox-btnbar");
		btnLayout.setHeight("");
		btnLayout.setWidth("100%");
		mainLayout.addComponent(btnLayout);
		// 按钮
		buildBtn("");
		
	}
	private void buildBtn(String type){
		btnLayout.removeAllComponents();
		if(type.equals("confirm")){
			// 确定
			btnYes = new Button("Yes");
			btnYes.addStyleName("erp-btn erp-primary erp-pull-right");
			btnLayout.addComponent(btnYes);

			// 取消
			btnNo = new Button("Cancel");
			btnNo.addStyleName("erp-btn erp-secondary erp-pull-left");
			btnLayout.addComponent(btnNo);
		}else if(type.equals("warning")){
			// 确定
			btnYes = new Button("Yes");
			btnYes.addStyleName("erp-btn erp-warning erp-pull-right");
			btnLayout.addComponent(btnYes);

			// 取消
			btnNo = new Button("Cancel");
			btnNo.addStyleName("erp-btn erp-secondary erp-pull-left");
			btnLayout.addComponent(btnNo);
		}else if(type.equals("delete")){
			// 确定
			btnYes = new Button("Yes");
			btnYes.addStyleName("erp-btn erp-danger erp-pull-right");
			btnLayout.addComponent(btnYes);

			// 取消
			btnNo = new Button("Cancel");
			btnNo.addStyleName("erp-btn erp-secondary erp-pull-left");
			btnLayout.addComponent(btnNo);
		}else if(type.equals("default")){
			// 确定
			btnYes = new Button("OK");
			btnYes.addStyleName("erp-btn erp-secondary erp-width-auto");
			btnLayout.addComponent(btnYes);

		}else{
			// 确定
			btnYes = new Button("Yes");
			btnYes.addStyleName("erp-btn erp-primary erp-pull-right");
			btnLayout.addComponent(btnYes);
			// 取消
			btnNo = new Button("Cancel");
			btnNo.addStyleName("erp-btn erp-secondary erp-pull-left");
			btnLayout.addComponent(btnNo);
		}

	}

	private CssLayout buildInfo(){
		// 提示信息
		CssLayout	messageLayout = new CssLayout();
		messageLayout.addStyleName("erp-messageBox-content");

		//不同状态的图标
		messageIcon = new Label();
		messageIcon.addStyleName("erp-messageBox-icon");
		messageLayout.addComponents(messageIcon);

		messageLabel = new Label();
		messageLabel.addStyleName("erp-messageBox-msg");
		messageLayout.addComponents(messageLabel);
		return messageLayout;
	}




}