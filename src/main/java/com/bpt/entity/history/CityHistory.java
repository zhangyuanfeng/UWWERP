package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.City;

@Entity
@Table(name = "city_history")
public class CityHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "name", nullable = false, length = 255)
	private String name;

	private String code;

	@Column(name = "province_id")
	private Integer provinceId;

	@Column(name = "description")
	private String desc;

	@Column(name = "city_id")
	private Integer cityId;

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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public Integer getProvinceId() {
		return provinceId;
	}

	public void setProvinceId(Integer provinceId) {
		this.provinceId = provinceId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getCityId() {
		return cityId;
	}

	public void setCityId(Integer cityId) {
		this.cityId = cityId;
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
		City city = (City) obj;
		this.code = city.getCode();
		this.cityId = city.getId();
		this.name = city.getName();
		this.desc = city.getDesc();
		if (city.getProvince() != null) {
			this.provinceId = city.getProvince().getId();
		} else {
			this.provinceId = null;
		}
	}

}
