package com.bpt.ui.event;

/**
 * 登录事件，封装用户用于登录的请求信息
 * 
 * @author 宋永
 *
 */
public final class LoginEvent {

	private String account;
	private String password;
	private String keep;
	private String pictureURL;

	public LoginEvent(String account, String password, String keep) {
		super();
		this.account = account;
		this.password = password;
		this.keep = keep;
	}

	public LoginEvent() {
	}

	public LoginEvent(String account, String password) {
		this.account = account;
		this.password = password;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getKeep() {
		return keep;
	}

	public void setKeep(String keep) {
		this.keep = keep;
	}

	public String getPictureURL() {
		return pictureURL;
	}

	public void setPictureURL(String pictureURL) {
		this.pictureURL = pictureURL;
	}

}
