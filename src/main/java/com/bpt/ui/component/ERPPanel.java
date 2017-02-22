package com.bpt.ui.component;

import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
public class ERPPanel extends VerticalLayout{
	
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
	private Integer headerHeight = 30;//42;
	private CssLayout panelBottom;
	
	public ERPPanel() {
		initUI();
	}
	
	private void initUI() {
		//外框
		//wrappanel = new CssLayout();
		//wrappanel.setWidth("100%");
	//	wrappanel.setHeight("100%");
		//wrappanel.setSizeFull();
		//布局
		panelStyle = new VerticalLayout();
		panelStyle.setWidth("100%");
		panelStyle.addStyleName("erp-card");
		//wrappanel.addComponent(panelStyle);
		//头部
		panelHeader=new CssLayout();
		//panelHeader.setHeight(headerHeight+"px");
		panelHeader.addStyleName("erp-card-header");
		panelHeader.setWidth("100%");
		panelStyle.addComponent(panelHeader);
		phlabel=new Label("");
		phlabel.addStyleName("erp-fs-14 erp-pull-left");
		phlabel.setWidth("");
		panelHeader.addComponents(phlabel);
		//身体
		panelBody = new CssLayout();
		panelBody.addStyleName("erp-card-body");
		panelBody.setWidth("100%");
		panelStyle.addComponent(panelBody);
		panelStyle.setExpandRatio(panelBody, 1.0f);
		//底部
		panelBottom = new CssLayout();
		panelBottom.addStyleName("erp-card-bottom");
		panelBottom.setWidth("100%");
		panelStyle.addComponent(panelBottom);
		
		addComponent(panelStyle);
		setSizeFull();
	}
	
	//设置高度
	public void setPanelHeight(String height){
		if(height.equals("100%")){
			this.setHeight(height);
			panelStyle.setHeight(height);
		}else{
			
			Float headerHeight = panelHeader.getHeight();
			Float bottomHeight = panelBottom.getHeight();
			Float panelHeight = new Float(height);
			panelHeight = headerHeight+bottomHeight;
			this.setHeight(panelHeight+"px");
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
		if(headerTitel.equals("")){
			panelHeader.setHeight("0");
			panelHeader.addStyleName("erp-hidden");
		}else{
			phlabel.setValue(headerTitel);			
		}
	}
	
	//添加头部按钮
	public void addHeaderComponents(Component component){
		//样式
		component.addStyleName("erp-pull-right");
		panelHeader.addComponent(component);
	}
	
	//设置显示内容
	public void addBodyContent(Component bodyCotent){
		VerticalLayout body = new VerticalLayout();
		panelBody.addComponent(body);
		body.addComponent(bodyCotent);
	}
	
	//添加头部按钮
	/**
	 * 
	 * @param component
	 * @param pos  (left,cener,right)
	 */
	public void addBottomComponents(Component component, String pos){
		//样式
		if(pos!=null){
			component.addStyleName("erp-pull-"+pos);
		}else{
			component.addStyleName("erp-pull-left");
		}
		panelBottom.addComponent(component);
	}
	
}
