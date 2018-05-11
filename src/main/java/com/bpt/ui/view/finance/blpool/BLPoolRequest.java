package com.bpt.ui.view.finance.blpool;

import com.bpt.entity.Item;

public class BLPoolRequest {

	private Item status;

	private String resourceRef;

	private String bLRef;

	private Integer companyTeamId;
	
	private Integer currentUserId;

	public Integer getCurrentUserId() {
		return currentUserId;
	}

	public void setCurrentUserId(Integer currentUserId) {
		this.currentUserId = currentUserId;
	}

	public Integer getCompanyTeamId() {
		return companyTeamId;
	}

	public void setCompanyTeamId(Integer companyTeamId) {
		this.companyTeamId = companyTeamId;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public String getbLRef() {
		return bLRef;
	}

	public void setbLRef(String bLRef) {
		this.bLRef = bLRef;
	}

}
