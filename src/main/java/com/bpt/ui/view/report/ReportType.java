package com.bpt.ui.view.report;

import com.bpt.ui.view.report.ARAPListing.ARAPListingView;
import com.bpt.ui.view.report.Inventory.InventoryView;
import com.bpt.ui.view.report.PNLAllocation.PNLAllocationView;
import com.bpt.ui.view.report.PNLVessel.PNLVesselView;
import com.bpt.ui.view.report.Resource.ResourceView;
import com.bpt.ui.view.report.Settlement.SettlementView;

public enum ReportType {

//	INVENTORY_VIEW("Inventory",InventoryView.INVENTORY_VIEW,"Inventory Report"),
	RESOURCE_VIEW("Resource", ResourceView.RESOURCE_VIEW, "Resource Report");
//	PNL_ALLOCATION_VIEW("PNLAllocation", PNLAllocationView.PNL_ALLOCATION_VIEW, "PNLAllocation Report"),
//	PNL_VESSEL_VIEW("PNLVessel", PNLVesselView.PNL_VESSEL_VIEW, "PNLVessel Report"),
//	SETTLEMENT_VIEW("Settlement", SettlementView.SETTLEMENT_VIEW, "Settlement Report"),
//	AR_AP_LISTING_VIEW("ARAPListing", ARAPListingView.AR_AP_LISTING_VIEW, "AR_AP_Listing Report");
	/**
	 * 模块
	 */
	private final String module;

	/**
	 * 视图名称
	 */
	private final String viewName;

	/**
	 * 描述
	 */
	private final String description;

	private ReportType(String module, String viewName, String description) {
		this.module = module;
		this.viewName = viewName;
		this.description = description;
	}

	public String getModule() {
		return module;
	}

	public String getViewName() {
		return viewName;
	}

	public String getDescription() {
		return description;
	}

}