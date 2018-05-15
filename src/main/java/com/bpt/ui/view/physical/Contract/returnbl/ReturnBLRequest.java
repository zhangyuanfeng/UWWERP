package com.bpt.ui.view.physical.Contract.returnbl;

public class ReturnBLRequest {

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
}
