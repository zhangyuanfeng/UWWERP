package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.TSISwap;

@Entity
@Table(name = "tsi_swap_history")
public class TSISwapHistory implements BaseEntityHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "swap_date")
	private Date date;

	@Column(name = "swap_value")
	private BigDecimal value;

	@Column(name = "tsi_swap_id")
	private Integer tSISwapId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;
	
	@Column(name = "data_date")
	private Date datadate;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}

	public Integer gettSISwapId() {
		return tSISwapId;
	}

	public void settSISwapId(Integer tSISwapId) {
		this.tSISwapId = tSISwapId;
	}

	public Integer getVersion() {
		return version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	
	public Date getDatadate() {
		return datadate;
	}

	public void setDatadate(Date datadate) {
		this.datadate = datadate;
	}

	@Override
	public void paste(Object obj) {
		TSISwap tsiSwap = (TSISwap) obj;
		this.date = tsiSwap.getDate();
		this.value = tsiSwap.getValue();
		this.tSISwapId = tsiSwap.getId();
		this.datadate = tsiSwap.getDatadate();
	}
}
