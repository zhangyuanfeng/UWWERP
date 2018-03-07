package com.constant;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;
import com.bpt.listener.AutowireHelper;
import com.bpt.service.PriceIndexService;

public class PriceIndexEnum {

	private static final PriceIndexEnum INSTANCE = new PriceIndexEnum();
	
	// naming convention <group name>_<item name>
	public Content DMT = new Content ("DMT",ItemEnum.getInstance().PRICE_COMPONENT_TYPE_QUANTITY_COMPONENT.getItem());
	
	@Autowired
	private PriceIndexService priceIndexSvc;
	
    public static PriceIndexEnum getInstance() {
        return INSTANCE;
    }
	
	private PriceIndexEnum(){
		if(priceIndexSvc == null ){
			AutowireHelper.autowire(this, priceIndexSvc);
		}
	};
	
	public class Content{
		private int id = -1;
		private String name;
		private PriceIndex priceIndex;
		private Item componentType;
		
		public Content(String n, Item componentType){
			this.name = n;
			this.componentType = componentType;
		}
		public String getName() {
			return name;
		}
		public void setN(String n) {
			this.name = n;
		}
		public int getId(){
			if(id==-1){
				PriceIndex i = priceIndexSvc.findByComponentNameAndComponentType(getName(), componentType) ;
				int id = i.getId();
				setId(id);
				setPriceIndex(i);
			}
			return id;
		}

		public void setId(int id){
			this.id = id;
		}
		public PriceIndex getItem() {
			if(priceIndex == null){
				PriceIndex i = priceIndexSvc.findByComponentNameAndComponentType(getName(), componentType) ;
				setPriceIndex(i);
				setId(i.getId());
			}
			return priceIndex;
		}
		public void setPriceIndex(PriceIndex pi) {
			this.priceIndex = pi;
		}
		
		
	}
	
}
