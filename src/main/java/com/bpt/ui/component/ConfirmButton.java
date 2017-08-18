package com.bpt.ui.component;

import com.constant.StringConstants;
import com.vaadin.server.Resource;
import com.vaadin.shared.MouseEventDetails;
import com.vaadin.ui.Button;

/**
 * 确认按钮跟普通按钮的区别在于，点击时首先会有确认提示框，如果选择“是”的话，才会执行该按钮的点击事件。
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
public class ConfirmButton extends Button {

	private String info = StringConstants.COMFIRM_INFO;

	public ConfirmButton() {
		super();
	}

	public ConfirmButton(String caption) {
		super(caption);
	}

	public ConfirmButton(Resource resource, String confirmInfo) {
		super(resource);
		this.info = confirmInfo;
	}

	public ConfirmButton(String caption, String confirmInfo) {
		super(caption);
		this.info = confirmInfo;
	}

	public String getInfo() {
		return info;
	}

	public void setInfo(String info) {
		this.info = info;
	}

	/**
	 * 重写该方法在调用点击事件前进行确认。
	 */
	@Override
	protected void fireClick(MouseEventDetails details) {
		ConfirmDialog.confirm(info, () -> {
			super.fireClick(details);
		});
	}

}
