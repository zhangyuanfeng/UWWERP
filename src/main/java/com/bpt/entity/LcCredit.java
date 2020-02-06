package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;

@Entity
@Table(name = "lc_credit")
@NamedQuery(name = "LcCredit.findAll", query = "SELECT c FROM LcCredit c")
public class LcCredit implements Serializable, BaseEntity{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bank_id")
	private Company bank;
	
	@Column(name = "total_credit")
	private BigDecimal totalCredit;
	
	@Column(name = "total_used")
	private BigDecimal totalUsed;
	
	@Column(name = "ftb_credit")
	private BigDecimal ftbCredit;
	
	@Column(name = "ftb_used")
	private BigDecimal ftbUsed;
	
	@Column(name = "btb_credit")
	private BigDecimal btbCredit;
	
	@Column(name = "btb_used")
	private BigDecimal btbUsed;
	
	@Column(name = "da_credit")
	private BigDecimal daCredit;
	
	@Column(name = "da_used")
	private BigDecimal daUsed;
	
	@Column(name = "dp_credit")
	private BigDecimal dpCredit;
	
	@Column(name = "dp_used")
	private BigDecimal dpUsed;
	
	@Column(name = "wc_credit")
	private BigDecimal wcCredit;
	
	@Column(name = "wc_used")
	private BigDecimal wcUsed;
	
	@Column(name = "us_credit")
	private BigDecimal usCredit;
	
	@Column(name = "us_used")
	private BigDecimal usUsed;
	
	@Column(name = "pending_issue")
	private BigDecimal pendingIssue;

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		LcCredit other = (LcCredit) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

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

	public BigDecimal getTotalCredit() {
		return totalCredit;
	}

	public void setTotalCredit(BigDecimal totalCredit) {
		this.totalCredit = totalCredit;
	}

	public BigDecimal getTotalUsed() {
		return totalUsed;
	}

	public void setTotalUsed(BigDecimal totalUsed) {
		this.totalUsed = totalUsed;
	}

	public BigDecimal getFtbCredit() {
		return ftbCredit;
	}

	public void setFtbCredit(BigDecimal ftbCredit) {
		this.ftbCredit = ftbCredit;
	}

	public BigDecimal getFtbUsed() {
		return ftbUsed;
	}

	public void setFtbUsed(BigDecimal ftbUsed) {
		this.ftbUsed = ftbUsed;
	}

	public BigDecimal getBtbCredit() {
		return btbCredit;
	}

	public void setBtbCredit(BigDecimal btbCredit) {
		this.btbCredit = btbCredit;
	}

	public BigDecimal getBtbUsed() {
		return btbUsed;
	}

	public void setBtbUsed(BigDecimal btbUsed) {
		this.btbUsed = btbUsed;
	}

	public BigDecimal getDaCredit() {
		return daCredit;
	}

	public void setDaCredit(BigDecimal daCredit) {
		this.daCredit = daCredit;
	}

	public BigDecimal getDaUsed() {
		return daUsed;
	}

	public void setDaUsed(BigDecimal daUsed) {
		this.daUsed = daUsed;
	}

	public BigDecimal getDpCredit() {
		return dpCredit;
	}

	public void setDpCredit(BigDecimal dpCredit) {
		this.dpCredit = dpCredit;
	}

	public BigDecimal getDpUsed() {
		return dpUsed;
	}

	public void setDpUsed(BigDecimal dpUsed) {
		this.dpUsed = dpUsed;
	}

	public BigDecimal getWcCredit() {
		return wcCredit;
	}

	public void setWcCredit(BigDecimal wcCredit) {
		this.wcCredit = wcCredit;
	}

	public BigDecimal getWcUsed() {
		return wcUsed;
	}

	public void setWcUsed(BigDecimal wcUsed) {
		this.wcUsed = wcUsed;
	}

	public BigDecimal getUsCredit() {
		return usCredit;
	}

	public void setUsCredit(BigDecimal usCredit) {
		this.usCredit = usCredit;
	}

	public BigDecimal getUsUsed() {
		return usUsed;
	}

	public void setUsUsed(BigDecimal usUsed) {
		this.usUsed = usUsed;
	}

	public BigDecimal getPendingIssue() {
		return pendingIssue;
	}

	public void setPendingIssue(BigDecimal pendingIssue) {
		this.pendingIssue = pendingIssue;
	}


}
