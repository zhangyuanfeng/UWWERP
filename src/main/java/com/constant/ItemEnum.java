package com.constant;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Item;
import com.bpt.listener.AutowireHelper;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.constant.ItemEnum.Content;

public class ItemEnum {

	// Quantity Type
	public Content QUANTITY_TYPE_WMT = new Content("WMT", "Quantity Type");
	public Content QUANTITY_TYPE_DMT = new Content("DMT", "Quantity Type");
	public Content QUANTITY_TYPE_MT = new Content("MT", "Quantity Type");

	// Email Receiver
	public Content EMAIL_RECEIVER_DEFAULT_RECEIVER = new Content("Default Receiver", "Email Receiver");
	public Content EMAIL_RECEIVER_INSURANCE_RECEIVER = new Content("Insurance Receiver", "Email Receiver");
	public Content EMAIL_RECEIVER_INSURANCE_CC = new Content("Insurance CC", "Email Receiver");
	public Content EMAIL_RECEIVER_PIGIRON = new Content("PIG ORE Receiver", "Email Receiver");
	// naming convention <item name>_<group name>
	// Commodity COST TYPE
	public Content COST_TYPE_OTHERS = new Content("Others Cost", "Commodity Cost Type");
	public Content CONTRACT_COST_STAGE_ADVANCE = new Content("Advance", "Cost Stage");
	public Content CONTRACT_COST_STAGE_PROVISIONAL = new Content("Provisional", "Cost Stage");
	public Content CONTRACT_COST_STAGE_FINAL = new Content("Final", "Cost Stage");

	// Attachment Status
	public Content ATTACHMENT_STATUS_VALID = new Content("Valid", "Attachment Status");
	public Content ATTACHMENT_STATUS_INVALID = new Content("InValid", "Attachment Status");

	// ContactEventFile Status
	public Content CONTRACTEVENTFILE_STATUS_VALID = new Content("Valid", "Attachment Status");

	// Company Type
	public Content COMPANY_TYPE_CHINESE = new Content("Chinese Company", "Company Type");
	public Content COMPANY_TYPE_TRADE_BROKER = new Content("Trade Broker", "Company Type");
	public Content COMPANY_TYPE_INSURANCE = new Content("Insurance", "Company Type");
	public Content COMPANY_TYPE_PORT_AGENCY = new Content("Port Agency", "Company Type");
	public Content COMPANY_TYPE_SHIPMENT_OWNER = new Content("Shipment Owner", "Company Type");
	public Content COMPANY_TYPE_EXCHANGE = new Content("Exchange", "Company Type");

	// BL Status
	public Content BL_READY_FOR_COLLECTION = new Content("Ready For Collection", "BL Status");
	public Content BL_DA = new Content("DA/DP", "BL Status");
	public Content BL_LC = new Content("LC", "BL Status");
	public Content BL_RECEIVED = new Content("Received", "BL Status");
	public Content BL_PENDING_APPROVAL = new Content("Pending Approval", "BL Status");
	public Content BL_IN_TRANSIT = new Content("InTransit", "BL Status");
	public Content BL_COMPLETED = new Content("Completed", "BL Status");

	// Transfer Status
	public Content BL_TRANSFER_STATUS_REJECTED = new Content("Rejected", "B/L Transfer Status");
	public Content BL_TRANSFER_STATUS_COSTOMER_RECIVED = new Content("Costomer Recived", "B/L Transfer Status");
	public Content BL_TRANSFER_STATUS_SEND = new Content("Send", "B/L Transfer Status");
	public Content BL_TRANSFER_STATUS_APPROVED = new Content("Approved", "B/L Transfer Status");
	public Content BL_TRANSFER_STATUS_PENDING_APPROVE = new Content("Pending Approve", "B/L Transfer Status");

	// naming convention <item name>_<group name>
	// Commodity COST TYPE
	public Content COST_TYPE_PROVISIONAL = new Content("Provisional Price Cost", "Commodity Cost Type");
	public Content COST_TYPE_PRICE_ADJUSTMENT = new Content("Price Adjustment Cost", "Commodity Cost Type");
	public Content COST_TYPE_FINAL = new Content("Final Price Cost", "Commodity Cost Type");
	public Content COST_TYPE_ADVANCE_PAYMENT = new Content("Advance Payment", "Commodity Cost Type");
	public Content COST_TYPE_P_ADJUSTMENT = new Content("P Adjustment", "Commodity Cost Type");
	public Content COST_TYPE_S_ADJUSTMENT = new Content("S Adjustment", "Commodity Cost Type");
	public Content COST_TYPE_SIO2_ADJUSTMENT = new Content("SiO2 Adjustment", "Commodity Cost Type");
	public Content COST_TYPE_MOISTURE_ADJUSTMENT = new Content("Moisture Adjustment", "Commodity Cost Type");
	public Content COST_TYPE_AL2O3_ADJUSTMENT = new Content("Al2O3 Adjustment", "Commodity Cost Type");
	public Content COST_TYPE_LUMP_PREMIUM = new Content("Lump Premium", "Commodity Cost Type");
	public Content COST_TYPE_NI_ADJUSTMENT = new Content("Ni Adjustment", "Commodity Cost Type");
	public Content COST_TYPE_SIZE_ADJUSTMENT = new Content("Size Adjustment", "Commodity Cost Type");
	public Content COST_TYPE_FE_ADJUSTMENT = new Content("Fe Adjustment", "Commodity Cost Type");
	public Content COST_TYPE_2nd_PROVISIONAL = new Content("2nd Provisional Price Cost", "Commodity Cost Type");
	
	// Inv Status
	public Content INV_STATUS_DRAFT = new Content("Draft", "Invoice Status");
	public Content INV_STATUS_Completed = new Content("Completed", "Invoice Status");
	public Content INV_STATUS_Approved = new Content("Approved", "Invoice Status");
	public Content INV_STATUS_Received = new Content("Received", "Invoice Status");
	public Content INV_STATUS_Sent = new Content("Sent", "Invoice Status");
	public Content INV_STATUS_Confirmed = new Content("Customer Confirmed", "Invoice Status");
	public Content INV_STATUS_Cancel = new Content("Cancel", "Invoice Status");
	public Content INV_STATUS_Pending = new Content("Pending Approval", "Invoice Status");
	public Content INV_STATUS_Reject = new Content("Rejected", "Invoice Status");
	
	// Other Cost Type
	public Content OTHER_COST_TYPE_COMMISSION_FEE = new Content("Commission Fee", "Other Cost Type");
	public Content OTHER_COST_TYPE_FREIGHT = new Content("Freight", "Other Cost Type");
	public Content OTHER_COST_TYPE_FREIGHT_BALANCE = new Content("Freight Balance", "Other Cost Type");
	public Content OTHER_COST_TYPE_FREIGHT_INITIAL_REVISED = new Content("Freight Initial Revised", "Other Cost Type");
	public Content OTHER_COST_TYPE_OTHERS = new Content("Others", "Other Cost Type");
	public Content OTHER_COST_TYPE_PORT_CHARGE = new Content("Port Charge", "Other Cost Type");
	public Content OTHER_COST_TYPE_PORT_FEE_RETURN = new Content("Port Fee Return", "Other Cost Type");
	public Content OTHER_COST_TYPE_DEMURRAGE = new Content("Demurrage", "Other Cost Type");
	public Content OTHER_COST_TYPE_QUALITY_ADJUSTMENT = new Content("Quality Adjustment", "Other Cost Type");
	public Content OTHER_COST_TYPE_FREIGHT_DIFFERENTIAL = new Content("Freight Differential", "Other Cost Type");
	public Content OTHER_COST_TYPE_FREIGHT_ADJUSTMENT = new Content("Freight Adjustment", "Other Cost Type");
	public Content OTHER_COST_TYPE_FREIGHT_REBATE = new Content("Freight Rebate", "Other Cost Type");
	public Content OTHER_COST_TYPE_PRICE_ADJUSTMENT = new Content("Price Adjustment", "Other Cost Type");
	public Content OTHER_COST_TYPE_DESPATCH = new Content("Despatch", "Other Cost Type");
	public Content OTHER_COST_TYPE_BROKERAGE_FEE = new Content("Brokerage Fee", "Other Cost Type");
	public Content OTHER_COST_TYPE_REBATE = new Content("Rebate", "Other Cost Type");
	public Content OTHER_COST_TYPE_INSPECTION_FEE = new Content("Inspection Fee", "Other Cost Type");
	public Content OTHER_COST_TYPE_INTEREST = new Content("Interest", "Other Cost Type");
	public Content OTHER_COST_TYPE_AGENCY_FEE = new Content("Agency Fee", "Other Cost Type");
	public Content OTHER_COST_TYPE_INSURANCE = new Content("Insurance", "Other Cost Type");

	// INV TYPE
	public Content INV_TYPE_ADVANCE = new Content("Advance Invoice", "Invoice Type");
	public Content INV_TYPE_PROVISIONAL = new Content("Provisional Invoice", "Invoice Type");
	public Content INV_TYPE_ADJUSTMENT = new Content("Adjustment Invoice", "Invoice Type");
	public Content INV_TYPE_FINAL = new Content("Final Invoice", "Invoice Type");
	public Content INV_TYPE_DEBIT_NOTE = new Content("Debit Note", "Invoice Type");
	public Content INV_TYPE_CREDIT_NOTE = new Content("Credit Note", "Invoice Type");
	public Content INV_TYPE_FREIGHT_ADJUSTMENT = new Content("Freight Adjustment", "Invoice Type");
	public Content INV_TYPE_FREIGHT_PRO = new Content("Freight Prov Inv", "Invoice Type");
	public Content INV_TYPE_FREIGHT_FINAL = new Content("Freight Final Inv", "Invoice Type");
	public Content INV_TYPE_COMMERCIAL_INVOICE = new Content("Commercial Invoice", "Invoice Type");
	public Content INV_TYPE_DEMURRAGE = new Content("Demurrage", "Invoice Type");
	public Content INV_TYPE_DESPATCH = new Content("Despatch", "Invoice Type");
	public Content INV_TYPE_FREIGHT = new Content("Freight", "Invoice Type");
	public Content INV_TYPE_2ND_PROV = new Content("2nd Prov Invoice", "Invoice Type");
	
	
	// Price Component Type
	public Content PRICE_COMPONENT_TYPE_QUANTITY_COMPONENT = new Content("Quantity Component", "Price Component Type");
	public Content COMMODITY_COMPONENT = new Content("Commodity Component", "Price Component Type");

	// Contract Event
	public Content CONTRACT_EVENT_NOMINATION = new Content("Vessel Nomination", "Contract Event");
	public Content CONTRACT_EVENT_LAYTIME = new Content("Laytime", "Contract Event");
	public Content CONTRACT_EVENT_MOVEMENT = new Content("Vessel Movement", "Contract Event");
	//public Content CONTRACT_EVENT_ACTUALRESULTS = new Content("Actual Results", "Contract Event");
	public Content LOI = new Content("LOI", "Contract Event");
	public Content CONTRACT_CREATE = new Content("Contract Create", "Contract Event");

	public Content CONTRACT_EVENT_INTERNAL_TRANSFER = new Content("Internal Transfer", "Contract Event");
	public Content CONTRACT_EVENT_LOAD_QUALITY = new Content("Loading Quality", "Contract Event");
	public Content CONTRACT_EVENT_DISPORT_QUALITY = new Content("Disport Results", "Contract Event");
	public Content CONTRACT_EVENT_LOADING_QUANTITY = new Content("Loading Quantity", "Contract Event");
	public Content CONTRACT_EVENT_SETTLEMENT_DATE = new Content("Settlement Date", "Contract Event");
	public Content CONTRACT_EVENT_DISPORT_DECLARATION = new Content("Disport Declaration", "Contract Event");
	//public Content CONTRACT_EVENT_LOAD_QUANTITY = new Content("Loading Quantity", "Contract Event");
	public Content CONTRACT_EVENT_ACTUAL_RESULTS = new Content("Actual Results", "Contract Event");
	public Content CONTRACT_EVENT_OBL_RETURN = new Content("OBL Return", "Contract Event");
	public Content CONTRACT_EVENT_CONFIRM_LC_BANK = new Content("Confirm LC Bank", "Contract Event");
	public Content CONTRACT_EVENT_FTZ_PORT = new Content("FreeTradeZone Disport", "Contract Event");
	public Content CONTRACT_EVENT_NOTICE_OF_ARRIVAL = new Content("Notice of Arrival", "Contract Event");
	public Content CONTRACT_EVENT_DOC_TRANSFER = new Content("Doc Transfer", "Contract Event");
	public Content CONTRACT_EVENT_SGS = new Content("SGS Results", "Contract Event");
	
	public Content CONTRACT_EVENT_SG_ETA = new Content("Singapore ETA","Vessel Movement Type");
	public Content CONTRACT_EVENT_DISCHARGE_ETA = new Content("Discharge Port ETA","Vessel Movement Type");
	// Cost Status
	public Content COST_STATUS_DRAFT = new Content("Draft", "Cost Status");
	public Content COST_STATUS_PENDING_APPROVAL = new Content("Pending Approval", "Cost Status");
	public Content COST_STATUS_CONFIRM = new Content("Confirm", "Cost Status");
	public Content COST_STATUS_REJECTED = new Content("Rejected", "Cost Status");
	public Content COST_STATUS_CANCEL = new Content("Cancel", "Cost Status");
	public Content COST_STATUS_UNCONFIRM = new Content("Unconfirm", "Cost Status");

	// NoticeDebet Status
	public Content NOTICE_DEBET_STATUS_DELETED = new Content("Deleted", "NoticeDebet Status");
	public Content NOTICE_DEBET_STATUS_CREATED = new Content("Created", "NoticeDebet Status");

	// L/C Status
	public Content LC_BANK_CANCEL = new Content("Cancel", "L/C Status");
	public Content LC_BANK_REJECT = new Content("Bank Rejected", "L/C Status");
	public Content LC_BANK_DRAFT = new Content("Draft", "L/C Status");
	public Content LC_BANK_APPROVED = new Content("Approved", "L/C Status");
	public Content LC_BANK_REJECTED = new Content("Rejected", "L/C Status");
	public Content LC_BANK_ISSUED = new Content("Issued", "L/C Status");
	public Content LC_BANK_SUBMITTED = new Content("Application Submitted", "L/C Status");
	public Content LC_BANK_Amend = new Content("Amend", "L/C Status");
	public Content LC_BANK_AmendRejected = new Content("AmendRejected", "L/C Status");
	public Content LC_BANK_EXPIRED = new Content("Expired", "L/C Status");
	public Content LC_BANK_COMPLETED = new Content("Completed", "L/C Status");
	
	// L/C SettelementTimes
	public Content LC_SETTIME_PRO = new Content("provisional", "Settlement Times");
	public Content LC_SETTIME_PROPA = new Content("provisional+adjustment", "Settlement Times");
	public Content LC_SETTIME_PROFA = new Content("provisional+final", "Settlement Times");
	public Content LC_SETTIME_PROPAFA = new Content("provisional+adjustment+final", "Settlement Times");
	public Content LC_SETTIME_FA = new Content("final", "Settlement Times");
	
	//L/C Credit Type
	public Content LC_CREDITTYPE_FTB = new Content("FTB","Bank Credit Type");
	public Content LC_CREDITTYPE_BTB = new Content("BTB","Bank Credit Type");
	public Content LC_CREDITTYPE_DA = new Content("DA","Bank Credit Type");
	public Content LC_CREDITTYPE_DP = new Content("DP","Bank Credit Type");
	public Content LC_CREDITTYPE_TR = new Content("TR","Bank Credit Type");
	public Content LC_CREDITTYPE_WC = new Content("Working Capitcal","Bank Credit Type");
	public Content LC_CREDITTYPE_US = new Content("Unsold","Bank Credit Type");
	public Content LC_CREDITTYPE_All = new Content("All","Bank Credit Type");
	public Content LC_CREDITTYPE_FTBRGL = new Content("FTB-RGL","Bank Credit Type");
	public Content LC_CREDITTYPE_FTB3RD = new Content("FTB-3RD PARTY","Bank Credit Type");
	public Content LC_CREDITTYPE_CLEANLINE = new Content("Clean Line","Bank Credit Type");
	// LOI Status
	public Content LOI_STATUS_CONFIRM = new Content("Confirm", "LOI Status");
	public Content LOI_STATUS_DRAFT = new Content("Draft", "LOI Status");

	// Company Type
	public Content COMPANY_TYPE_COMMERCIAL_TRADER = new Content("Commercial Trader", "Company Type");
	public Content COMPANY_TYPE_BANK = new Content("Bank", "Company Type");
	public Content COMPANY_TYPE_CN = new Content("Chinese Company", "Company Type");

	// Contract Payment Term
	public Content CONTRACT_PAYMENT_TERM_TT = new Content("TT", "Contract Payment Term");
	public Content CONTRACT_PAYMENT_TERM_LC = new Content("L/C", "Contract Payment Term");
	public Content CONTRACT_PAYMENT_TERM_LC_TT = new Content("LC+TT", "Contract Payment Term");
	public Content CONTRACT_PAYMENT_TERM_BANKLOAN = new Content("Bank Loan", "Contract Payment Term");
	public Content CONTRACT_PAYMENT_TERM_CHEQUE = new Content("Cheque", "Contract Payment Term");
	public Content CONTRACT_PAYMENT_TERM_DADP = new Content("DP/DA", "Contract Payment Term");

	// payment term
	public Content PAYMENT_TERM_TT = new Content("TT", "Payment Term");
	public Content PAYMENT_TERM_TR = new Content("TR", "Payment Term");
	public Content PAYMENT_TERM_MIX = new Content("Mix", "Payment Term");
	public Content PAYMENT_TERM_CHEQUE = new Content("Cheque", "Payment Term");
	public Content PAYMENT_TERM_OFFSET = new Content("Offset", "Payment Term");
	
	// payment role
	public Content PAYMENT_ROLE_AR = new Content("AR", "Payment Role");
	public Content PAYMENT_ROLE_AP = new Content("AP", "Payment Role");

	// Export Payment Role
	public Content EXPORT_PAYMENT_TYPE_TT = new Content("TT", "Export Payment Type");
	public Content EXPORT_PAYMENT_TYPE_DISCOUNTED = new Content("Discounted", "Export Payment Type");
	public Content EXPORT_PAYMENT_TYPE_DADISCOUNTED = new Content("DP/DA Discounting", "Export Payment Type");
	public Content EXPORT_PAYMENT_TYPE_LC_AT_SIGHT = new Content("L/C(at sight)", "Export Payment Type");
	public Content EXPORT_PAYMENT_TYPE_LC_90_DAYS_AFTER_SIGHT = new Content("L/C(90 days after sight)",
			"Export Payment Type");
	public Content EXPORT_PAYMENT_TYPE_LC_180_DAYS_AFTER_SIGHT = new Content("L/C(180 days after sight)",
			"Export Payment Type");
	public Content EXPORT_PAYMENT_TYPE_DADP = new Content("DP/DA","Export Payment Type");

	// payment status
	public Content PAYMENT_STATUS_DRAFT = new Content("Draft", "Payment Status");
	public Content PAYMENT_STATUS_PENDING_APPROVAL = new Content("Pending Approval", "Payment Status");
	public Content PAYMENT_STATUS_APPROVED = new Content("Approved", "Payment Status");
	public Content PAYMENT_STATUS_COMPLETED = new Content("Completed", "Payment Status");
	public Content PAYMENT_STATUS_REJECTED = new Content("Rejected", "Payment Status");
	public Content PAYMENT_STATUS_CANCEL = new Content("Cancel", "Payment Status");
	public Content PAYMENT_STATUS_RECEIVED = new Content("Recieved", "Payment Status");

	// Vessel Movement Type
	public Content CONTRACT_EVENT_DISCHARGE_NOR = new Content("Discharge Port Nor", "Vessel Movement Type");

	// Cost Stage
	public Content CONTRACT_COST_STAGE_OTHER = new Content("Others", "Cost Stage");
	public Content CONTRACT_COST_STAGE_PRICE_ADJUSTMENT = new Content("Price Adjustment", "Cost Stage");

	// Currency Type
	public Content CURRENCY_USD = new Content("USD", "Currency Type");
	public Content CURRENCY_SGD = new Content("SGD", "Currency Type");
	public Content CURRENCY_RMB = new Content("CNY", "Currency Type");
	
	//Fe Settlement Type
	public Content FE_SETTLEMENT_TYPE_LP = new Content("LP","Fe Settlement");
	public Content FE_SETTLEMENT_TYPE_LPCIQ = new Content("LP VS CIQ","Fe Settlement");
	
	// Contract Role
	public Content CONTRACT_ROLE_SELLER = new Content("Sell", "Contract Role");
	public Content CONTRACT_ROLE_BUYER = new Content("Buy", "Contract Role");

	// Folder
	public Content SWAP_FOLDER = new Content("Swap数据文件夹路径", "Folder");
	public Content STOCK_FOLDER = new Content("Stock数据文件夹路径", "Folder");
	public Content RMB_USD_FOLDER = new Content("RMB-USD数据文件夹路径", "Folder");
	public Content RMB_HKD_FOLDER = new Content("RMB-HKD数据文件夹路径", "Folder");

	// Derivative Trading Type
	public Content DERIVATIVE_TRADING_TYPE_BUY = new Content("Buy", "Derivative Trading Type");
	public Content DERIVATIVE_TRADING_TYPE_SELL = new Content("Sell", "Derivative Trading Type");

	// Derivative Position Type
	public Content DERIVATIVE_POSITION_TYPE_OPEN = new Content("Open Position", "Derivative Position Type");
	public Content DERIVATIVE_POSITION_TYPE_CLOSE = new Content("Close Position", "Derivative Position Type");

	// Derivative Type
	public Content DERIVATIVE_TYPE_STOCK = new Content("Stock", "Derivative Type");
	public Content DERIVATIVE_PRODUCT_TYPE = new Content("Future", "Derivative Type");

	// Attachment Type
	public Content ATTACHMENT_TYPE_CONTRACT_DRAFT = new Content("Contract Draft", "Attachment Type");
	public Content ATTACHMENT_TYPE_CONTRACT_SIGNED = new Content("Signed Contract", "Attachment Type");
	public Content CONTRACTEVENTFILE_TYPE_MT = new Content("MT", "Attachment Type");
	public Content CONTRACTEVENTFILE_TYPE_MarketIndexAttachment = new Content("Market Index Attachment",
			"Attachment Type");
	public Content ATTACHMENT_TYPE_VESSEL_INFO = new Content("Vessel Info", "Attachment Type");

	public Content ATTACHMENT_TYPE_SIGNED_CONTRACT = new Content("Signed Contract", "Attachment Type");
	public Content ATTACHMENT_TYPE_LC_SWIFT = new Content("LC Swift", "Attachment Type");
	public Content ATTACHMENT_TYPE_LC_ISSUANCE = new Content("LC Issuance", "Attachment Type");
	public Content ATTACHMENT_TYPE_ARRIVAL_NOTICE = new Content("Arrival Notice", "Attachment Type");
	public Content ATTACHMENT_TYPE_LOADING_DOCS = new Content("Loading Docs", "Attachment Type");
	public Content ATTACHMENT_TYPE_INVOICE = new Content("Other Invoice", "Attachment Type");
	public Content ATTACHMENT_TYPE_PRO_INVOICE = new Content("Pro Invoice", "Attachment Type");
	public Content ATTACHMENT_TYPE_PA_INVOICE = new Content("PA Invoice", "Attachment Type");
	public Content ATTACHMENT_TYPE_FINAL_INVOICE = new Content("Final Invoice", "Attachment Type");
	public Content ATTACHMENT_TYPE_PRESENTED_DOCS = new Content("Presented Docs", "Attachment Type");
	public Content ATTACHMENT_TYPE_CIQ = new Content("CIQ", "Attachment Type");
	public Content ATTACHMENT_TYPE_LAYTIME = new Content("Laytime", "Attachment Type");
	public Content ATTACHMENT_TYPE_FRTDIFF = new Content("FrtDiff", "Attachment Type");
	public Content ATTACHMENT_TYPE_OTHERS = new Content("Others", "Attachment Type");
	public Content ATTACHMENT_TYPE_BL_CONFIRM = new Content("BL Transfer Confirm", "Attachment Type");
	
	// Currency Type
	public Content CURRENCY_TYPE_USD = new Content("USD", "Currency Type");
	public Content CURRENCY_TYPE_CNY = new Content("CNY", "Currency Type");
	public Content CURRENCY_TYPE_SGD = new Content("SGD", "Currency Type");
	public Content CURRENCY_TYPE_EUR = new Content("EUR", "Currency Type");
	public Content CURRENCY_TYPE_IDR = new Content("IDR", "Currency Type");
	
	// Incorterm Type
	public Content INCORTERM_TYPE_CFR = new Content("CFR", "Incorterm Type");
	public Content INCORTERM_TYPE_FOB = new Content("FOB", "Incorterm Type");
	public Content INCORTERM_TYPE_CIF = new Content("CIF", "Incorterm Type");

	// bank account type
	public Content ACCOUNT_TYPE_TR = new Content("TR Account", "Bank Account Type");
	public Content ACCOUNT_TYPE_CURRENT = new Content("Current Account", "Bank Account Type");
	public Content ACCOUNT_TYPE_USD = new Content("USD Account", "Bank Account Type");
	public Content ACCOUNT_TYPE_SGD = new Content("SGD Account", "Bank Account Type");
	public Content ACCOUNT_TYPE_EUR = new Content("EUR Account", "Bank Account Type");
	public Content ACCOUNT_TYPE_CNY = new Content("CNY Account", "Bank Account Type");
	public Content ACCOUNT_TYPE_IDR = new Content("IDR Account", "Bank Account Type");
	
	//TR STATUS
	public Content TR_STATUS_ACTIVE = new Content("Active", "TR Status");
	public Content TR_STATUS_SETTLED = new Content("Settled", "TR Status");
	public Content TR_STATUS_PARTIAL_SETTLED = new Content("Partial_Settled", "TR Status");
	
	// Price Formula Type
	public Content PROVISIONAL_PRICE = new Content("Provisional Price", "Price Formula Type");
	public Content FINAL_PRICE = new Content("Final Price", "Price Formula Type");
	public Content FREIGHT_PRICE = new Content("Freight Price", "Price Formula Type");
	public Content COMMISION_PRICE = new Content("Commission Price", "Price Formula Type");
	
	//Trade Menthod
	public Content TRADEMETHOD_OPEN = new Content("公开招标","Trade Method");
	
	
	//Commodity Group
	public Content COMMODITY_GROUP_CR = new Content("CHROME ORE","Commodity Type");
	public Content COMMODITY_GROUP_N = new Content("Nickel","Commodity Type");
	public Content COMMODITY_GROUP_MN = new Content("Manganese Ore","Commodity Type");
	
	public Content TR_EXPIRE_TYPE_NOR = new Content("NOR DATE","TRExpireType");
	public Content TR_EXPIRE_TYPE_LC = new Content("LC ISSUE DATE","TRExpireType");
	public Content TR_EXPIRE_TYPE_PAYMENT = new Content("PAYMENT DATE","TRExpireType");
	public Content TR_EXPIRE_TYPE_DA = new Content("FIXED DA DATE","TRExpireType");
	
	//Item CostStage
	public Content ITEM_COSTSTAGE_PRO = new Content("Provisional","Cost Stage");
	public Content ITEM_COSTSTAGE_ADV = new Content("Advance","Cost Stage");
	public Content ITEM_COSTSTAGE_PA = new Content("Price Adjustment","Cost Stage");
	public Content ITEM_COSTSTAGE_FA = new Content("Final","Cost Stage");
	public Content ITEM_COSTSTAGE_OTHERS = new Content("Others","Cost Stage");
	public Content ITEM_COSTSTAGE_FRE = new Content("Freight","Cost Stage");
	public Content ITEM_COSTSTAGE_COMM = new Content("Commission","Cost Stage");
	
	//Contract Type
	public Content ITEM_CONTRACTTYPE_LC_Agency = new Content("LC Agency","Contract Type");
	
	//LC Type
	
	public Content ITEM_LCTYPE_FTB = new Content("FTB","Bank Credit Type");
	public Content ITEM_LCTYPE_BTB = new Content("BTB","Bank Credit Type");
	public Content ITEM_LCTYPE_DA = new Content("DA","Bank Credit Type");
	public Content ITEM_LCTYPE_DP = new Content("DP","Bank Credit Type");
	public Content ITEM_LCTYPE_TR = new Content("TR","Bank Credit Type");
	public Content ITEM_LCTYPE_WorkingCapital = new Content("Working Capital","Bank Credit Type");
	
	
	@Autowired
	private ItemService itemSvc;
	@Autowired
	private ItemGroupService itemGrpSvc;

	private static final ItemEnum INSTANCE = new ItemEnum();

	public static ItemEnum getInstance() {
		return INSTANCE;
	}

	private ItemEnum() {
		if (itemSvc == null) {
			AutowireHelper.autowire(this, itemSvc);
		}
		if (itemGrpSvc == null) {
			AutowireHelper.autowire(this, itemGrpSvc);
		}
	};

	public class Content {
		private int id = -1;
		private String name;
		private String grpName;
		private Item item;

		public Content(String n, String gn) {
			this.name = n;
			this.grpName = gn;
		}

		public String getName() {
			return name;
		}

		public void setN(String n) {
			this.name = n;
		}

		public String getGrpName() {
			return grpName;
		}

		public void setGrpName(String gn) {
			this.grpName = gn;
		}

		public int getId() {
			if (id == -1) {
				Item i = itemSvc.findByItemGroupAndName(itemGrpSvc.findByName(getGrpName()), getName());
				int id = i.getId();
				setId(id);
				setItem(i);
			}
			return id;
		}

		public void setId(int id) {
			this.id = id;
		}

		public Item getItem() {
			if (item == null) {
				Item i = itemSvc.findByItemGroupAndName(itemGrpSvc.findByName(getGrpName()), getName());
				setItem(i);
				setId(i.getId());
			}
			return item;
		}

		public void setItem(Item item) {
			this.item = item;
		}

	}

}