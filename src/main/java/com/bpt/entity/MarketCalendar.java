package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;

import java.util.Date;

/**
 * The persistent class for the place database table.
 * 
 */
@Entity
@Table(name = "market_calendar")
@NamedQuery(name = "MarketCalendar.findAll", query = "SELECT p FROM MarketCalendar p")
public class MarketCalendar implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "date")
	private Date date;

	@Column(name = "date_type")
	private Integer dateType;

	public MarketCalendar() {
	}

	
	public Date getDate() {
		return date;
	}


	public void setDate(Date date) {
		this.date = date;
	}


	public Integer getDateType() {
		return dateType;
	}


	public void setDateType(Integer dateType) {
		this.dateType = dateType;
	}


	public void setId(Integer id) {
		this.id = id;
	}


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}


	@Override
	public boolean entityEqual(Object obj) {
		// TODO Auto-generated method stub
		return false;
	}


	@Override
	public Integer getId() {
		// TODO Auto-generated method stub
		return null;
	}
}