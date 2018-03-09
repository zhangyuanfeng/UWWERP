package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Company;

/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name = "company_history")
public class CompanyHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "company_code")
	private String companyCode;

	@Column(name = "company_type_id")
	private Integer companyTypeId;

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

	@Column(name = "company_Id")
	private Integer companyId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;
	
	@Column(name = "customer_code")
	private String customerCode;

	@Column(name = "supplier_code")
	private String supplierCode;
	

	public CompanyHistory() {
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

	public Integer getCompanyTypeId() {
		return companyTypeId;
	}

	public void setCompanyTypeId(Integer companyTypeId) {
		this.companyTypeId = companyTypeId;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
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

	@Override
	public void paste(Object obj) {
		Company company = (Company) obj;
		this.companyId = company.getId();
		this.companyAddress = company.getCompanyAddress();
		this.companyCode = company.getCompanyCode();
		this.companyEmail = company.getCompanyEmail();
		this.companyFax = company.getCompanyFax();
		this.companyName = company.getCompanyName();
		this.companyNameCn = company.getCompanyNameCn();
		this.companyPhone = company.getCompanyPhone();
		if (company.getCompanyType() != null) {
			this.companyTypeId = company.getCompanyType().getId();
		} else {
			this.companyTypeId = null;
		}
	}

}