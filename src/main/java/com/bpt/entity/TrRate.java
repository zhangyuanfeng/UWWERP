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
import javax.persistence.Transient;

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
	
	@Column(name = "on_value")
	private BigDecimal overNightValue;
	
	@Column(name = "onew_value")
	private BigDecimal oneWeekValue;
	
	@Column(name = "twow_value")
	private BigDecimal twoWeekValue;
	
	@Column(name = "threew_value")
	private BigDecimal threeWeekValue;
	
	@Column(name = "onem_value")
	private BigDecimal oneMonthValue;
	
	@Column(name = "threem_value")
	private BigDecimal threeMonthValue;
	
	@Column(name = "create_date")
	private Date createDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;
	
	@Transient
	private String bankCode;
	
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


	public BigDecimal getOverNightValue() {
		return overNightValue;
	}

	public void setOverNightValue(BigDecimal overNightValue) {
		this.overNightValue = overNightValue;
	}

	public BigDecimal getOneWeekValue() {
		return oneWeekValue;
	}

	public void setOneWeekValue(BigDecimal oneWeekValue) {
		this.oneWeekValue = oneWeekValue;
	}

	public BigDecimal getTwoWeekValue() {
		return twoWeekValue;
	}

	public void setTwoWeekValue(BigDecimal twoWeekValue) {
		this.twoWeekValue = twoWeekValue;
	}

	public BigDecimal getThreeWeekValue() {
		return threeWeekValue;
	}

	public void setThreeWeekValue(BigDecimal threeWeekValue) {
		this.threeWeekValue = threeWeekValue;
	}

	public BigDecimal getOneMonthValue() {
		return oneMonthValue;
	}

	public void setOneMonthValue(BigDecimal oneMonthValue) {
		this.oneMonthValue = oneMonthValue;
	}

	public BigDecimal getThreeMonthValue() {
		return threeMonthValue;
	}

	public void setThreeMonthValue(BigDecimal threeMonthValue) {
		this.threeMonthValue = threeMonthValue;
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

	public String getBankCode() {
		if(bank!=null)
			return bank.getCompanyCode();
		else
			return "";
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}
	
	
}
