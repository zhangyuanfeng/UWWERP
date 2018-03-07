package com.constant;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.listener.AutowireHelper;
import com.bpt.service.CompanyService;

public class CompanyEnum {

	private static final CompanyEnum INSTANCE = new CompanyEnum();
	
	// naming convention <group name>_<item name>
	public Content COMMERCIAL_TRADER_VALE = new Content ("VALE","Vale International S.A.", ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem());
	
	public Content CHICHESTER = new Content ("CHICHESTER","CHICHESTER METALS PTY LTD", ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem());
	
	@Autowired
	private CompanyService companySvc;
	
    public static CompanyEnum getInstance() {
        return INSTANCE;
    }
	
	private CompanyEnum(){
		if(companySvc == null ){
			AutowireHelper.autowire(this, companySvc);
		}
	};
	
	public class Content{
		private int id = -1;
		private String name;
		private String code;
		private Item companyGroup;
		public String getCode() {
			return code;
		}
		public void setCode(String code) {
			this.code = code;
		}
		public Item getCompanyGroup() {
			return companyGroup;
		}
		public void setCompanyGroup(Item companyGroup) {
			this.companyGroup = companyGroup;
		}
		private Company company;
		
		public Content(String code, String name,Item companyGroup){
			this.name = name;
			this.code = code;
			this.companyGroup = companyGroup;
		}
		public String getName() {
			return name;
		}
		public void setN(String n) {
			this.name = n;
		}
		public int getId(){
			if(id==-1){
				Company i = companySvc.findByCompanyTypeAndCode(getCompanyGroup(), getCode());
				int id = i.getId();
				setId(id);
				setCompany(i);
			}
			return id;
		}

		public void setId(int id){
			this.id = id;
		}
		
		public Company getComapny() {
			if(this.company == null){
				Company i =  companySvc.findByCompanyTypeAndCode(getCompanyGroup(), getCode());
				setCompany(i);
				setId(i.getId());
			}
			return this.company;
		}
		public void setCompany(Company c) {
			this.company = c;
		}
		
		
	}
	
}
