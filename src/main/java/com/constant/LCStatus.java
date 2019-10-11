package com.constant;

public enum LCStatus {
	
	Draft ("Draft"),
	pendingApproval("Pending Approval"),
	Approval("Approved"),
	Rejected("Rejected"),
	completed ("Completed"),
	Cancel("Cancel"),
	Submit("Application Submitted"),
	bankReject("Bank Rejected"),
	Expired ("Expired"),
	issued ("Issued"),
	recived ("Recived"),
	amend ("Amend"),
	AmendSubmit ("Amend Submitted"),
	AmendReject ("AmendRejected");
	
	private String name;
	
	
	private LCStatus(String name){
		this.name = name;
	}
	public String getName() {
		return name;
	}
	
}
