package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.CompanyDepartment;

/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name = "company_department_history")
public class CompanyDepartmentHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "company_id")
	private Integer companyId;

	@Column(name = "department_name")
	private String name;

	@Column(name = "department_code")
	private String departmentCode;

	@Column(name = "company_department_id")
	private Integer companyDepartmentId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public CompanyDepartmentHistory() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getDepartmentCode() {
		return departmentCode;
	}

	public void setDepartmentCode(String departmentCode) {
		this.departmentCode = departmentCode;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getCompanyDepartmentId() {
		return companyDepartmentId;
	}

	public void setCompanyDepartmentId(Integer companyDepartmentId) {
		this.companyDepartmentId = companyDepartmentId;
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

	@Override
	public void paste(Object obj) {
		CompanyDepartment companyDepartment = (CompanyDepartment) obj;
		this.companyDepartmentId = companyDepartment.getId();
		if (companyDepartment.getCompany() != null) {
			this.companyId = companyDepartment.getCompany().getId();
		} else {
			this.companyId = null;
		}
		this.departmentCode = companyDepartment.getDepartmentCode();
		this.name = companyDepartment.getName();
	}

}