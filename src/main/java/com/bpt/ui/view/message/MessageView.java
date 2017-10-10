package com.bpt.ui.view.message;

import com.bpt.ui.view.BaseView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = MessageView.MESSAGE_VIEW)
public class MessageView extends CustomComponent implements BaseView {

	public final static String MESSAGE_VIEW = "messageView";

	public MessageView() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block v-scrollable");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 自定义布局
		CssLayout selectLayout = new CssLayout();
		selectLayout.addStyleName("erp-customCardView");
		mainLayout.addComponent(selectLayout);
		mainLayout.setComponentAlignment(selectLayout, Alignment.MIDDLE_CENTER);

		// 添加模块
		for (MessageType manageType : MessageType.values()) {
			selectLayout.addComponent(new MessageCard(manageType));
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.MESSAGE;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.COMMENTING_O;
	}

	@Override
	public String getViewName() {
		return MESSAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

}
