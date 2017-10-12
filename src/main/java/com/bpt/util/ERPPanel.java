package com.bpt.util;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class ERPPanel extends VerticalLayout {

	@SuppressWarnings("unused")
	private CssLayout wrappanel;
	private VerticalLayout panelStyle;
	private CssLayout panelHeader;
	private CssLayout panelHeaderComponent;
	private Label phlabel;
	private CssLayout panelBody;
	@SuppressWarnings("unused")
	private String panelWidth = "";
	@SuppressWarnings("unused")
	private String paenlHeight = "";
	private Integer headerHeight = 30;// 42;

	private CssLayout panelFooter;

	public ERPPanel() {
		initUI();
	}

	private void initUI() {
		// 外框
		// wrappanel = new CssLayout();
		// wrappanel.setWidth("100%");
		// wrappanel.setHeight("100%");
		// wrappanel.setSizeFull();
		// 布局
		panelStyle = new VerticalLayout();
		panelStyle.setWidth("100%");
		panelStyle.addStyleName("erp-card");
		// wrappanel.addComponent(panelStyle);
		// 头部
		panelHeader = new CssLayout();
		panelHeader.setHeight(headerHeight + "px");
		panelHeader.addStyleName("erp-card-header");
		panelHeader.setWidth("100%");
		panelStyle.addComponent(panelHeader);
		// 头部组件区
		panelHeaderComponent = new CssLayout();
		panelHeaderComponent.addStyleName("erp-pull-right");
		panelHeader.addComponent(panelHeaderComponent);

		// 身体
		panelBody = new CssLayout();
		panelBody.addStyleName("erp-card-body");
		panelBody.setWidth("100%");
		panelStyle.addComponent(panelBody);
		panelStyle.setExpandRatio(panelBody, 1.0f);
		// 底部控制
		panelFooter = new CssLayout();
		panelFooter.addStyleName("erp-card-footer erp-hidden");
		panelFooter.setWidth("100%");
		panelStyle.addComponent(panelFooter);
		//
		addComponent(panelStyle);
		setSizeFull();
	}

	// 设置高度
	public void setPanelHeight(String height) {
		if (height.equals("100%")) {
			this.setHeight(height);
			panelStyle.setHeight(height);
		} else {
			panelBody.setHeight(height);
		}
	}

	@SuppressWarnings("unused")
	private Float getPanelHeight() {
		return panelStyle.getHeight();
	}

	// 设置标题
	public void setHeader(String headerTitel) {
		// 标题
		if (headerTitel.equals("")) {
			panelHeader.setHeight("0");
			panelHeader.addStyleName("erp-hidden");
		} else {
			if (phlabel != null) {
				panelHeader.removeComponent(phlabel);
			}

			phlabel = new Label(headerTitel);
			phlabel.addStyleName("erp-fs-14 erp-pull-left");
			phlabel.setWidth("");
			panelHeader.addComponents(phlabel);
		}
	}

	// 添加按钮
	public void addHeaderBtns(Button btn) {
		// 标题
		panelHeader.setHeight("");
		panelHeaderComponent.addComponent(btn);
	}

	// 删除所有头部按钮
	public void removeAllHeaderComponents() {
		panelHeaderComponent.removeAllComponents();
	}

	// 设置显示内容
	public void addBodyContent(Component bodyCotent) {
		VerticalLayout body = new VerticalLayout();
		panelBody.addComponent(body);
		body.addComponent(bodyCotent);
	}

	public void removeBodyContent() {
		panelBody.removeAllComponents();
	}

	/**
	 * 底部控制添加组件
	 * 
	 * @param comp
	 * @param pos
	 *            (left,center,right)
	 */
	public void addFooterCompents(Component comp, String pos) {
		panelFooter.removeStyleName("erp-hidden");
		if (pos == null) {
			comp.addStyleName("erp-pull-left");
			panelFooter.addComponent(comp);
		} else {
			comp.addStyleName("erp-pull-" + pos);
			panelFooter.addComponent(comp);
		}
	}
	
	// 删除所有底部按钮
	public void removeAllFooterComponents() {
		panelFooter.removeAllComponents();
	}

	@Override
	public void addStyleName(String style) {
		if (style == null || "".equals(style)) {
			return;
		}
		panelStyle.addStyleName(style);
	}

}
