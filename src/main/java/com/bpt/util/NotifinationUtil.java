package com.bpt.util;

import com.vaadin.server.Page;
import com.vaadin.shared.Position;
import com.vaadin.ui.Notification;

public class NotifinationUtil {
	
	public static void info(String msg) {
		Notification success = new Notification(msg);
		success.setDelayMsec(1000);
		success.setStyleName("bar success small");
		success.setPosition(Position.BOTTOM_CENTER);
		success.show(Page.getCurrent());
	}

}
