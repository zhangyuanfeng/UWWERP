package com.bpt.util;

import com.vaadin.server.Page;
import com.vaadin.shared.Position;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Notification.Type;

/**
 * @author 周昌旭    提示信息
 *
 */
public class NotificationUtil {
	/* 成功提示*/
	public static void success(String msg) {
		Notification success = new Notification(msg);
		// 设置显示的时间(毫秒)
		success.setDelayMsec(1000);
		// 设置显示的样式
		success.setStyleName("bar success small");
		// 设置显示的位置
		success.setPosition(Position.BOTTOM_CENTER);
		success.show(Page.getCurrent());
	}
	/* 失败提示*/
	public static void error(String msg) {
		Notification error = new Notification(msg);
		error.setDelayMsec(1000);
		error.setStyleName("bar error small");
		error.setPosition(Position.BOTTOM_CENTER);
		error.show(Page.getCurrent());
	}
	
	/* 一般提示*/
	public static void show(String msg) {
		Notification show = new Notification(msg);
		show.setDelayMsec(800);
		show.setPosition(Position.MIDDLE_CENTER);
		show.show(Page.getCurrent());
	}
	/* 一般提示带类型*/
	public static void show(String msg, Type type) {
		Notification show = new Notification(msg,type);
		show.setDelayMsec(1000);
		show.setPosition(Position.MIDDLE_CENTER);
		show.show(Page.getCurrent());
		
	}
	
	/*  白色
		Notification.TYPE_HUMANIZED_MESSAGE
		右下角弹出
		Notification.TYPE_TRAY_NOTIFICATION
		黄色
		Notification.TYPE_WARNING_MESSAGE 
		红色
		Notification.TYPE_ERROR_MESSAGE*/
	
	/* 失败居中小提示(红色)*/
	public static void errorRedCenter(String msg) {
		@SuppressWarnings("deprecation")
		Notification error = new Notification(msg,Notification.TYPE_ERROR_MESSAGE);
		error.setDelayMsec(500);
		error.show(Page.getCurrent());
	}
	/* 失败居中小提示(黄色)*/
	public static void errorrYellowCenter(String msg) {
		@SuppressWarnings("deprecation")
		Notification error = new Notification(msg,Notification.TYPE_WARNING_MESSAGE);
		error.setDelayMsec(500);
		error.show(Page.getCurrent());

	}
	/* 失败居中小提示(白色)*/
	public static void errorrWhiteCenter(String msg) {
		@SuppressWarnings("deprecation")
		Notification error = new Notification(msg,Notification.TYPE_HUMANIZED_MESSAGE);
		error.setDelayMsec(500);
		error.show(Page.getCurrent());

	}

}
