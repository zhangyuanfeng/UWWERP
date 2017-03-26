package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.aop.history.HistoryServiceClass;
import com.bpt.entity.Country;
import com.bpt.entity.User;
import com.bpt.service.history.CountryHistoryService;

@Entity
@Table(name = "country_history")
@HistoryServiceClass(value = CountryHistoryService.class)
public class CountryHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "country_id")
	private Country country;

	private Integer version;

	@Column(name = "name", nullable = false, length = 255)
	private String name;

	private String code;

	@Column(name = "description")
	private String desc;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_user_id")
	private User updateUser;

	private Date updateDate;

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

	public Country getCountry() {
		return country;
	}

	public void setCountry(Country country) {
		this.country = country;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public User getUpdateUser() {
		return updateUser;
	}

	public void setUpdateUser(User updateUser) {
		this.updateUser = updateUser;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	@Override
	public void paste(Object obj) {
		Country country = (Country) obj;
		setCountry(country);
		this.code = country.getCode();
		this.name = country.getName();
		this.desc = country.getDesc();
		this.name = country.getName();
	}

}
