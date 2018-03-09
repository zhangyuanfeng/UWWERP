package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Company;
import com.bpt.entity.Country;
import com.bpt.entity.Port;

/**
 * The persistent class for the commodity database table.
 * 
 */
@Entity
@Cacheable(true)
@NamedQuery(name = "Commodity.findAll", query = "SELECT c FROM Commodity c")
public class Commodity implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "cn_name")
	private String cnName;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "country_id")
	private Country country;

	@Column(name = "description")
	private String description;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "group_id")
	private Item group;

	private String name;

	@Column(name = "short_Name")
	private String shortName;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "manufactory")
	private Company manufactory;

	private String grade;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "load_port_id")
	private Port loadPort;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "discharging_port_id")
	private Port dischargingPort;

	public Commodity() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCnName() {
		return this.cnName;
	}

	public void setCnName(String cnName) {
		this.cnName = cnName;
	}

	public Country getCountry() {
		return country;
	}

	public void setCountry(Country country) {
		this.country = country;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Item getGroup() {
		return group;
	}

	public void setGroup(Item group) {
		this.group = group;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getShortName() {
		return this.shortName;
	}

	public void setShortName(String shortName) {
		this.shortName = shortName;
	}

	public Company getManufactory() {
		return manufactory;
	}

	public void setManufactory(Company manufactory) {
		this.manufactory = manufactory;
	}

	public String getGrade() {
		return grade;
	}

	public void setGrade(String grade) {
		this.grade = grade;
	}

	public Port getLoadPort() {
		return loadPort;
	}

	public void setLoadPort(Port loadPort) {
		this.loadPort = loadPort;
	}

	public Port getDischargingPort() {
		return dischargingPort;
	}

	public void setDischargingPort(Port dischargingPort) {
		this.dischargingPort = dischargingPort;
	}

	@Override
	public int hashCode() {
		final int prime = 35;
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
		Commodity other = (Commodity) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Commodity other = (Commodity) obj;
		if (cnName == null) {
			if (other.cnName != null)
				return false;
		} else if (!cnName.equals(other.cnName))
			return false;
		if (country == null) {
			if (other.country != null)
				return false;
		} else if (!country.equals(other.country))
			return false;
		if (description == null) {
			if (other.description != null)
				return false;
		} else if (!description.equals(other.description))
			return false;
		if (grade == null) {
			if (other.grade != null)
				return false;
		} else if (!grade.equals(other.grade))
			return false;
		if (group == null) {
			if (other.group != null)
				return false;
		} else if (!group.equals(other.group))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (manufactory == null) {
			if (other.manufactory != null)
				return false;
		} else if (!manufactory.equals(other.manufactory))
			return false;
		if (name == null) {
			if (other.name != null)
				return false;
		} else if (!name.equals(other.name))
			return false;
		if (shortName == null) {
			if (other.shortName != null)
				return false;
		} else if (!shortName.equals(other.shortName))
			return false;
		return true;
	}

}