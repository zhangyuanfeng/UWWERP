package com.bpt.ui.view.billland;

import com.bpt.ui.view.finance.blpool.BLPoolView;
import com.bpt.ui.view.physical.Contract.blpool.ContractBLPoolView;
import com.bpt.ui.view.physical.Contract.returnbl.ConfirmBLTransferFileView;
import com.bpt.ui.view.physical.Contract.returnbl.ReturnBLView;
import com.bpt.ui.view.physical.Contract.returnbl.ReturnedBLView;

public enum BLType {
	BL_POOL("BL Pool",ContractBLPoolView.CONTRACT_BL_POLL_VIEW,"BL Pool"),
	RETURN_BL_VIEW("OBL Return", ReturnBLView.RETURN_BL_VIEW, "OBL Return Book"),
	RETURNED_BL_VIEW("OBL Returned", ReturnedBLView.RETURNED_BL_VIEW, "OBL Returned Book"),
	CONFIRM_BL_VIEW("Confirm BL File Transfer", ConfirmBLTransferFileView.CONFIRM_BL_TRANSFER_VIEW, "Confirm BL File Transfer");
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

	private BLType(final String module, final String viewName, final String description) {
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
