package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.PriceFormule;

/**
 * The persistent class for the price_formule database table.
 * 
 */
@Entity
@Table(name = "price_formule_history")
public class PriceFormuleHistory implements BaseEntityHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String desc;

	@Column(name = "price_formule")
	private String priceFormule;

	@Column(name = "price_formule_id")
	private Integer priceFormuleId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public PriceFormuleHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getDesc() {
		return this.desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public String getPriceFormule() {
		return this.priceFormule;
	}

	public void setPriceFormule(String priceFormule) {
		this.priceFormule = priceFormule;
	}

	public Integer getPriceFormuleId() {
		return priceFormuleId;
	}

	public void setPriceFormuleId(Integer priceFormuleId) {
		this.priceFormuleId = priceFormuleId;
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
		PriceFormule priceFormule = (PriceFormule) obj;
		this.desc = priceFormule.getDesc();
		this.priceFormule = priceFormule.getPriceFormule();
		this.priceFormuleId = priceFormule.getId();
	}

}