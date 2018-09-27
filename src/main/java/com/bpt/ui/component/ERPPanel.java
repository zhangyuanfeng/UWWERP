package com.bpt.ui.component;

import com.vaadin.ui.Component;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class ERPPanel extends VerticalLayout {

	@SuppressWarnings("unused")
	private CssLayout wrappanel;
	private VerticalLayout panelStyle;
	private CssLayout panelHeader;
	private CssLayout panelHeaderComponentContainer;
	private Label phlabel;
	private CssLayout panelBody;
	@SuppressWarnings("unused")
	private String panelWidth = "";
	@SuppressWarnings("unused")
	private String paenlHeight = "";
	private CssLayout panelBottom;

	public ERPPanel() {
		initUI();
	}

	private void initUI() {

		// 布局
		panelStyle = new VerticalLayout();
		panelStyle.setWidth("100%");
		panelStyle.addStyleName("erp-card erp-card-footer-hidden");
		// wrappanel.addComponent(panelStyle);
		// 头部
		panelHeader = new CssLayout();
		// panelHeader.setHeight(headerHeight+"px");
		panelHeader.addStyleName("erp-card-header");
		panelHeader.setWidth("100%");
		panelStyle.addComponent(panelHeader);
		phlabel = new Label("",ContentMode.HTML);
		phlabel.addStyleName("erp-fs-14 erp-pull-left");
		phlabel.setWidth("");
		panelHeader.addComponents(phlabel);

		// 头部组件容器
		panelHeaderComponentContainer = new CssLayout();
		panelHeaderComponentContainer.addStyleName("erp-pull-right");
		panelHeader.addComponent(panelHeaderComponentContainer);

		// 身体
		panelBody = new CssLayout();
		panelBody.addStyleName("erp-card-body");
		panelBody.setWidth("100%");
		panelStyle.addComponent(panelBody);
		panelStyle.setExpandRatio(panelBody, 1.0f);
		// 底部
		panelBottom = new CssLayout();
		panelBottom.addStyleName("erp-card-footer");
		panelBottom.setWidth("100%");
		panelStyle.addComponent(panelBottom);

		addComponent(panelStyle);
		setSizeFull();

		initEvent();
	}

	private void initEvent() {
		// 为标题区域添加点击事件，控制body内容是否显示
		panelHeader.addLayoutClickListener(e -> {
			if (isHiddenEnable) {
				if (isHidden) {
					panelBody.removeStyleName("erp-hidden");
					isHidden = false;
				} else {
					panelBody.addStyleName("erp-hidden");
					isHidden = true;
				}
			}
		});
	}

	// 设置高度
	public void setPanelHeight(String height) {
		if (height.equals("100%")) {
			this.setHeight(height);
			panelStyle.setHeight(height);
		} else {

			Float headerHeight = panelHeader.getHeight();
			Float bottomHeight = panelBottom.getHeight();
			Float panelHeight = new Float(height);
			panelHeight = headerHeight + bottomHeight;
			this.setHeight(panelHeight + "px");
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
			phlabel.setValue(headerTitel);;
		}
	}

	// 添加头部按钮
	public void addHeaderComponents(Component component) {
		// 样式
		component.addStyleName("erp-pull-right");
		panelHeaderComponentContainer.addComponent(component);
	}

	// 添加头部组件
	public void removeHeaderComponents(Component component) {
		panelHeaderComponentContainer.removeComponent(component);
	}

	// 删除所有头部组件
	public void removeAllHeaderComponents() {
		panelHeaderComponentContainer.removeAllComponents();
	}

	// 设置显示内容
	public void addBodyContent(Component bodyCotent) {
		VerticalLayout body = new VerticalLayout();
		panelBody.addComponent(body);
		body.addComponent(bodyCotent);
	}

	// 添加头部按钮
	/**
	 * 
	 * @param component
	 * @param pos
	 *            (left,right)
	 */
	public void addBottomComponents(Component component, String pos) {
		panelStyle.removeStyleName("erp-card-footer-hidden");
		// 样式
		if (pos != null) {
			component.addStyleName("erp-pull-" + pos);
		}
		panelBottom.addComponent(component);
	}

	public CssLayout getPanelBody() {
		return panelBody;
	}

	public CssLayout getPanelHeader() {
		return panelHeader;
	}

	private boolean isHidden = false;

	private boolean isHiddenEnable = true;

	public boolean isHiddenEnable() {
		return isHiddenEnable;
	}

	public void setHiddenEnable(boolean isHiddenEnable) {
		this.isHiddenEnable = isHiddenEnable;
	}

}
