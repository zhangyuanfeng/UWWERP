package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Commodity;
import com.bpt.listener.ContractresourceListener;
import com.bpt.listener.LTCCommodityListener;

@Entity
@Table(name = "long_term_contract_commodity")
@EntityListeners({ LTCCommodityListener.class })
@NamedQuery(name = "LongTermContractCommodity.findAll", query = "SELECT l FROM LongTermContractCommodity l")
public class LongTermContractCommodity implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "long_term_contract_id")
	private LongTermContract longTermContract;
	
	@Transient
	private Commodity commodity;

	@Column(name = "commodity_id")
	private Integer commodityId;
	
	private BigDecimal quantity;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public LongTermContract getLongTermContract() {
		return longTermContract;
	}

	public void setLongTermContract(LongTermContract longTermContract) {
		this.longTermContract = longTermContract;
	}

	public Commodity getCommodity() {
		return commodity;
	}

	public void setCommodity(Commodity commodity) {
		if(commodity!=null){
			this.commodity = commodity;
			this.commodityId = commodity.getId();
		}else{
			this.commodity = null;
			this.commodityId = null;
		}
	}
	
	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	
	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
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
		LongTermContractCommodity other = (LongTermContractCommodity) obj;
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
		LongTermContractCommodity other = (LongTermContractCommodity) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (longTermContract == null) {
			if (other.longTermContract != null)
				return false;
		} else if (!longTermContract.equals(other.longTermContract))
			return false;
		if (commodity == null) {
			if (other.commodity != null)
				return false;
		} else if (!commodity.equals(other.commodity))
			return false;
		if (quantity == null) {
			if (other.quantity != null)
				return false;
		} else if (!quantity.equals(other.quantity))
			return false;
		return true;
	}
}
