package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;
import com.bpt.ui.component.FilteringCaption;

/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name = "company")
@NamedQuery(name = "Company.findAll", query = "SELECT c FROM Company c")
public class Company implements Serializable, BaseEntity, FilteringCaption {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "company_code")
	private String companyCode;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "company_type_id")
	private Item companyType;

	@Column(name = "company_name")
	private String companyName;

	@Column(name = "company_name_cn")
	private String companyNameCn;

	@Column(name = "company_address")
	private String companyAddress;

	@Column(name = "company_phone")
	private String companyPhone;

	@Column(name = "company_fax")
	private String companyFax;

	@Column(name = "company_email")
	private String companyEmail;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "compnay_status")
	private Item companyStatus;

	@Column(name = "customer_code")
	private String customerCode;

	@Column(name = "supplier_code")
	private String supplierCode;
	
	@Column(name = "commission_rate")
	private String commissionRate;
	
	@Column(name = "registered_capital")
	private String registeredCapital;
	
	@Column(name = "registered_place")
	private String registeredPlace;
	
	@Column(name = "start_date")
	private Date startDate;
	
	@Column(name = "expired_date")
	private Date expiredDate;
	
	private String comments;
	
	@Transient
	private String expired;

	public Company() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCompanyCode() {
		return companyCode;
	}

	public void setCompanyCode(String companyCode) {
		this.companyCode = companyCode;
	}

	public Item getCompanyType() {
		return companyType;
	}

	public void setCompanyType(Item companyType) {
		this.companyType = companyType;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getCompanyNameCn() {
		return companyNameCn;
	}

	public void setCompanyNameCn(String companyNameCn) {
		this.companyNameCn = companyNameCn;
	}

	public String getCompanyAddress() {
		return companyAddress;
	}

	public void setCompanyAddress(String companyAddress) {
		this.companyAddress = companyAddress;
	}

	public String getCompanyPhone() {
		return companyPhone;
	}

	public void setCompanyPhone(String companyPhone) {
		this.companyPhone = companyPhone;
	}

	public String getCompanyFax() {
		return companyFax;
	}

	public void setCompanyFax(String companyFax) {
		this.companyFax = companyFax;
	}

	public String getCompanyEmail() {
		return companyEmail;
	}

	public void setCompanyEmail(String companyEmail) {
		this.companyEmail = companyEmail;
	}

	public Item getCompanyStatus() {
		return companyStatus;
	}

	public void setCompanyStatus(Item companyStatus) {
		this.companyStatus = companyStatus;
	}

	public String getCustomerCode() {
		return customerCode;
	}

	public void setCustomerCode(String customerCode) {
		this.customerCode = customerCode;
	}

	public String getSupplierCode() {
		return supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}
	
	

	public String getCommissionRate() {
		return commissionRate;
	}

	public void setCommissionRate(String commissionRate) {
		this.commissionRate = commissionRate;
	}
	
	

	public String getRegisteredCapital() {
		return registeredCapital;
	}

	public void setRegisteredCapital(String registeredCapital) {
		this.registeredCapital = registeredCapital;
	}

	public String getRegisteredPlace() {
		return registeredPlace;
	}

	public void setRegisteredPlace(String registeredPlace) {
		this.registeredPlace = registeredPlace;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public Date getExpiredDate() {
		return expiredDate;
	}

	public void setExpiredDate(Date expiredDate) {
		this.expiredDate = expiredDate;
	}
	
	

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	@Override
	public String getCaption() {
		return companyCode + " -- " + companyName;
	}
	
	

	public String getExpired() {
		return expired;
	}

	public void setExpired(String expired) {
		this.expired = expired;
	}

	@Override
	public int hashCode() {
		final int prime = 32;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Company other = (Company) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Company other = (Company) obj;
		if (companyAddress == null) {
			if (other.companyAddress != null)
				return false;
		} else if (!companyAddress.equals(other.companyAddress))
			return false;
		if (companyCode == null) {
			if (other.companyCode != null)
				return false;
		} else if (!companyCode.equals(other.companyCode))
			return false;
		if (companyEmail == null) {
			if (other.companyEmail != null)
				return false;
		} else if (!companyEmail.equals(other.companyEmail))
			return false;
		if (companyFax == null) {
			if (other.companyFax != null)
				return false;
		} else if (!companyFax.equals(other.companyFax))
			return false;
		if (companyName == null) {
			if (other.companyName != null)
				return false;
		} else if (!companyName.equals(other.companyName))
			return false;
		if (companyNameCn == null) {
			if (other.companyNameCn != null)
				return false;
		} else if (!companyNameCn.equals(other.companyNameCn))
			return false;
		if (supplierCode == null) {
			if (other.supplierCode != null)
				return false;
		} else if (!supplierCode.equals(other.supplierCode))
			return false;
		if (customerCode == null) {
			if (other.customerCode != null)
				return false;
		} else if (!customerCode.equals(other.customerCode))
			return false;
		if (companyPhone == null) {
			if (other.companyPhone != null)
				return false;
		} else if (!companyPhone.equals(other.companyPhone))
			return false;
		if (companyType == null) {
			if (other.companyType != null)
				return false;
		} else if (!companyType.equals(other.companyType))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (companyStatus == null) {
			if (other.companyStatus != null)
				return false;
		} else if (!companyStatus.equals(other.companyStatus))
			return false;
		return true;
	}

}