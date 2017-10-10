package com.bpt.ui.component;

import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

/**
 * 确认对话框
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
public class ConfirmDialog extends Window {

	/**
	 * 当点击“Yes”时，调用该方法。
	 * 
	 * @author 宋永
	 *
	 */
	public interface ConfirmListener {
		public void onConfirm();
	}

	public ConfirmDialog(String info, ConfirmListener listener) {

		// 自身设置
		addStyleName("erp-messageBox");
		setResizable(false);
		setModal(true);
		center();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("400px");
		mainLayout.addStyleName("erp-messageBox-wrap");
		setContent(mainLayout);

		// 信息
		CssLayout messageLayout = buildInfo(info);
		mainLayout.addComponent(messageLayout);
		mainLayout.setExpandRatio(messageLayout, 1f);

		CssLayout btnLayout = buildBtn(listener);
		mainLayout.addComponent(btnLayout);

	}

	private CssLayout buildBtn(ConfirmListener listener) {

		CssLayout mainLayout = new CssLayout();
		mainLayout.addStyleName("erp-messageBox-btnbar");
		mainLayout.setWidth("100%");

		Button yesBtn = new Button("Yes");
		yesBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		yesBtn.addClickListener((e) -> {
			listener.onConfirm();
			close();
		});
		mainLayout.addComponent(yesBtn);

		// 取消
		Button noBtn = new Button("No");
		noBtn.addStyleName("erp-btn erp-secondary erp-pull-left");
		noBtn.addClickListener((e) -> {
			close();
		});

		mainLayout.addComponent(noBtn);

		return mainLayout;
	}

	private CssLayout buildInfo(String info) {

		CssLayout mainLayout = new CssLayout();
		mainLayout.addStyleName("erp-messageBox-content");

		// 图标
		Label messageIcon = new Label();
		messageIcon.addStyleName("erp-messageBox-icon");
		messageIcon.addStyleName("erp-messageBox-icon-confirm");
		mainLayout.addComponents(messageIcon);

		// 提示信息
		Label messageLabel = new Label(info);
		messageLabel.addStyleName("erp-messageBox-msg");
		mainLayout.addComponents(messageLabel);
		return mainLayout;
	}

	public static void confirm(String info, ConfirmListener listener) {
		UI.getCurrent().addWindow(new ConfirmDialog(info, listener));
	}

}
