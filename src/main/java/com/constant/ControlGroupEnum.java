package com.constant;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.ControlGroup;
import com.bpt.listener.AutowireHelper;
import com.bpt.service.ControlGroupService;

public class ControlGroupEnum {

	private static final ControlGroupEnum INSTANCE = new ControlGroupEnum();
	
	// naming convention <group name>_<item name>
	public Content EXCEL_EXPORT = new Content ("EXCEL_EXPORT");
	
	@Autowired
	private ControlGroupService cgSvc;
	
    public static ControlGroupEnum getInstance() {
        return INSTANCE;
    }
	
	private ControlGroupEnum(){
		if(cgSvc == null ){
			AutowireHelper.autowire(this, cgSvc);
		}
	};
	
	public class Content{
		private int id = -1;
		private String name;
		private ControlGroup controlGroup;
		
		public Content(String n){
			this.name = n;
		}
		public String getName() {
			return name;
		}
		public void setN(String n) {
			this.name = n;
		}
		public int getId(){
			if(id==-1){
				ControlGroup i = cgSvc.findByName(getName()) ;
				int id = i.getId();
				setId(id);
				setControlGroup(i);
			}
			return id;
		}

		public void setId(int id){
			this.id = id;
		}
		public ControlGroup getItem() {
			if(controlGroup == null){
				ControlGroup i = cgSvc.findByName(getName()) ;
				setControlGroup(i);
				setId(i.getId());
			}
			return controlGroup;
		}
		public void setControlGroup(ControlGroup pi) {
			this.controlGroup = pi;
		}
		
		
	}
	
}
