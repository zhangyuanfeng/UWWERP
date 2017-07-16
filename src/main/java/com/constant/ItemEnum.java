package com.constant;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Item;
import com.bpt.listener.AutowireHelper;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;

public class ItemEnum {

	private static final ItemEnum INSTANCE = new ItemEnum();
	
	// naming convention <group name>_<item name>
	//COST TYPE
	public Content COST_TYPE_PROVISIONAL = new Content ("Provisional Price Cost","Commodity Cost Type");
	public Content COST_TYPE_PRICE_ADJUSTMENT = new Content ("Price Adjustment Cost","Commodity Cost Type");
	public Content COST_TYPE_FINAL = new Content ("Final Price Cost","Commodity Cost Type");
	public Content COST_TYPE_ADVANCE_PAYMENT = new Content ("Advance Payment","Commodity Cost Type");
	public Content COST_TYPE_P_ADJUSTMENT = new Content ("P Adjustment","Commodity Cost Type");
	public Content COST_TYPE_S_ADJUSTMENT = new Content ("S Adjustment","Commodity Cost Type");
	public Content COST_TYPE_SIO2_ADJUSTMENT = new Content ("SiO2 Adjustment","Commodity Cost Type");
	public Content COST_TYPE_MOISTURE_ADJUSTMENT = new Content ("Moisture Adjustment","Commodity Cost Type");
	public Content COST_TYPE_AL2O3_ADJUSTMENT = new Content ("Al2O3 Adjustment","Commodity Cost Type");
	public Content COST_TYPE_LUMP_PREMIUM = new Content ("Lump Premium","Commodity Cost Type");
	public Content COST_TYPE_NI_ADJUSTMENT = new Content ("Ni Adjustment","Commodity Cost Type");
	public Content COST_TYPE_SIZE_ADJUSTMENT = new Content ("Size Adjustment","Commodity Cost Type");
	public Content COST_TYPE_Demurrage = new Content ("Demurrage","Other Cost Type");
	public Content COST_TYPE_Despatch = new Content ("Despatch","Other Cost Type");
	
	
	//INV TYPE
	public Content INV_TYPE_ADVANCE = new Content ("Advance Invoice","Invoice Type");
	public Content INV_TYPE_PROVISIONAL = new Content ("Provision Invoice","Invoice Type");
	public Content INV_TYPE_ADJUSTMENT = new Content ("Adjustment Invoice","Invoice Type");
	public Content INV_TYPE_FINAL = new Content ("Final Invoice","Invoice Type");
	public Content INV_TYPE_DEBIT_NOTE= new Content ("Debit Note","Invoice Type");
	public Content INV_TYPE_CREDIT_NOTE = new Content ("Credit Note","Invoice Type");
	
	public Content PRICE_COMPONENT_TYPE_QUANTITY_COMPONENT = new Content ("Quantity Component","Price Component Type");
	
	//Contract Event
	public Content CONTRACT_EVENT_Nomination = new Content ("Vessel Nomination","Contract Event");
	public Content CONTRACT_EVENT_LAYTIME = new Content ("Laytime","Contract Event");
	public Content CONTRACT_EVENT_Movement = new Content ("Vessel Movement","Contract Event");
	
	public Content CONTRACT_EVENT_DISCHARGE_NOR = new Content ("Discharge Port Nor","Vessel Movement Type");
	
	public Content CONTRACT_COST_STATUS_DRAFT = new Content ("Draft","Cost Status");
	
	public Content CONTRACT_COST_STAGE_OTHER = new Content ("Others","Cost Stage");
	
	public Content CURRENCY_USD = new Content ("USD","Currency Type");
	
	public Content CONTRACT_COST_ROLE_AP = new Content ("AP","Payment Role");
	public Content CONTRACT_COST_ROLE_AR = new Content ("AR","Payment Role");
	
	@Autowired
	private ItemService itemSvc;
	@Autowired
	private ItemGroupService itemGrpSvc;
	
    public static ItemEnum getInstance() {
        return INSTANCE;
    }
	
	private ItemEnum(){
		if(itemSvc == null ){
			AutowireHelper.autowire(this, itemSvc);
		}
		if(itemGrpSvc == null){
			AutowireHelper.autowire(this, itemGrpSvc);
		}
	};
	
	public class Content{
		private int id = -1;
		private String name;
		private String grpName;
		private Item item;
		public Content(String n, String gn){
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
		
		public int getId(){
			if(id==-1){
				Item i = itemSvc.findByItemGroupAndName(itemGrpSvc.findByName(getGrpName()), getName());
				int id = i.getId();
				setId(id);
				setItem(i);
			}
			return id;
		}

		public void setId(int id){
			this.id = id;
		}
		public Item getItem() {
			if(item == null){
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
