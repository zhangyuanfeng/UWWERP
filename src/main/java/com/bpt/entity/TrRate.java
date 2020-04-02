package com.bpt.entity;

import java.math.BigDecimal;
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

@Entity
@Table(name = "tr_rate")
public class TrRate {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bank")
	private Company bank;
	
	@Column(name = "data_date")
	private Date dataDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "data_type")
	private Item dataType;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "sub_type")
	private Item subType;
	
	@Column(name = "value")
	private BigDecimal value;
	
	@Column(name = "create_date")
	private Date createDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Company getBank() {
		return bank;
	}

	public void setBank(Company bank) {
		this.bank = bank;
	}

	public Date getDataDate() {
		return dataDate;
	}

	public void setDataDate(Date dataDate) {
		this.dataDate = dataDate;
	}

	public Item getDataType() {
		return dataType;
	}

	public void setDataType(Item dataType) {
		this.dataType = dataType;
	}

	public Item getSubType() {
		return subType;
	}

	public void setSubType(Item subType) {
		this.subType = subType;
	}

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}
	
	
}
