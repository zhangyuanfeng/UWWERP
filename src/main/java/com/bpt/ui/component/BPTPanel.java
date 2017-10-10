package com.bpt.ui.component;

import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class BPTPanel extends VerticalLayout{
	
	@SuppressWarnings("unused")
	private CssLayout wrappanel;
	private VerticalLayout panelStyle;
	private CssLayout panelHeader;
	private Label phlabel;
	private CssLayout panelBody;
	@SuppressWarnings("unused")
	private String panelWidth = "";
	@SuppressWarnings("unused")
	private String paenlHeight = "";
	private Integer headerHeight = 42;
	
	public BPTPanel() {
		initUI();
	}
	
	private void initUI() {
		//外框
		//布局
		panelStyle = new VerticalLayout();
		panelStyle.setWidth("100%");
		panelStyle.addStyleName("crm-card");
		//wrappanel.addComponent(panelStyle);
		//头部
		panelHeader=new CssLayout();
		panelHeader.setHeight(headerHeight+"px");
		panelHeader.addStyleName("crm-card-header");
		panelHeader.setWidth("100%");
		panelStyle.addComponent(panelHeader);
		//身体
		panelBody = new CssLayout();
		panelBody.addStyleName("crm-card-body");
		panelBody.setWidth("100%");
		panelStyle.addComponent(panelBody);
		panelStyle.setExpandRatio(panelBody, 1.0f);
		
		addComponent(panelStyle);
		setSizeFull();
	}
	
	//设置高度
	public void setPanelHeight(String height){
		if(height.equals("100%")){
			this.setHeight(height);
			panelStyle.setHeight(height);
		}else{
			panelBody.setHeight(height);
		}
	}
	@SuppressWarnings("unused")
	private Float getPanelHeight(){
		return panelStyle.getHeight();
	}
	
	//设置标题
	public void setHeader(String headerTitel){
		//标题
		phlabel=new Label(headerTitel);
		phlabel.addStyleName("crm-fs-14 crm-pull-left");
		phlabel.setWidth("");
		panelHeader.addComponents(phlabel);
	}
	
	//添加按钮
	public void addHeaderBtns(Button btn){
		//标题
		btn.addStyleName("crm-pull-right");
		panelHeader.addComponent(btn);
	}
	
	//设置显示内容
	public void addBodyContent(Component bodyCotent){
		VerticalLayout body = new VerticalLayout();
		panelBody.addComponent(body);
		body.addComponent(bodyCotent);
	}
	
}
