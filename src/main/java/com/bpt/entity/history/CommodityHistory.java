package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Commodity;

/**
 * The persistent class for the commodity database table.
 * 
 */
@Entity
@Table(name = "commodity_history")
public class CommodityHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "cn_name")
	private String cnName;

	@Column(name = "country_id")
	private Integer countryId;

	@Column(name = "description")
	private String description;

	@Column(name = "group_id")
	private Integer groupId;

	private String name;

	@Column(name = "short_Name")
	private String shortName;

	@Column(name = "manufactory")
	private Integer manufactoryId;

	private String grade;

	@Column(name = "commodity_id")
	private Integer commodityId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCnName() {
		return cnName;
	}

	public void setCnName(String cnName) {
		this.cnName = cnName;
	}

	public Integer getCountryId() {
		return countryId;
	}

	public void setCountryId(Integer countryId) {
		this.countryId = countryId;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Integer getGroupId() {
		return groupId;
	}

	public void setGroupId(Integer groupId) {
		this.groupId = groupId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getShortName() {
		return shortName;
	}

	public void setShortName(String shortName) {
		this.shortName = shortName;
	}

	public Integer getManufactoryId() {
		return manufactoryId;
	}

	public void setManufactoryId(Integer manufactoryId) {
		this.manufactoryId = manufactoryId;
	}

	public String getGrade() {
		return grade;
	}

	public void setGrade(String grade) {
		this.grade = grade;
	}

	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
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
		Commodity commodity = (Commodity) obj;
		if (commodity.getManufactory() != null) {
			this.manufactoryId = commodity.getManufactory().getId();
		} else {
			this.manufactoryId = null;
		}
		this.cnName = commodity.getCnName();
		this.commodityId = commodity.getId();
		if (commodity.getCountry() != null) {
			this.countryId = commodity.getCountry().getId();
		}
		this.description = commodity.getDescription();
		this.grade = commodity.getGrade();
		if (commodity.getGroup() != null) {
			this.groupId = commodity.getGroup().getId();
		} else {
			this.groupId = null;
		}
		this.name = commodity.getName();
		this.shortName = commodity.getShortName();
	}

}