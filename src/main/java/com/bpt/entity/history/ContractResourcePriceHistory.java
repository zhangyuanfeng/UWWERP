package com.bpt.entity.history;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractResourcePrice;

/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Table(name = "contractresource_price_history")
public class ContractResourcePriceHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "contractresource_id")
	private Integer contractResourceId;

	@Column(name = "component_detail")
	private String componentDetail;

	@Column(name = "component_name")
	private String componentName;

	@Column(name = "price_type")
	private Integer priceTypeId;

	@Column(name = "uom_type")
	private Integer uomTypeId;

	@Column(name = "value_precision")
	private Integer precision;

	@Column(name = "is_floor_price")
	private Boolean isFloorPrice;

	@Column(name = "contractresource_price_id")
	private Integer contractresourcePriceId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public void setComponentDetail(String componentDetail) {
		this.componentDetail = componentDetail;
	}

	public String getComponentName() {
		return componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	public Integer getContractResourceId() {
		return contractResourceId;
	}

	public void setContractResourceId(Integer contractResourceId) {
		this.contractResourceId = contractResourceId;
	}

	public Integer getPriceTypeId() {
		return priceTypeId;
	}

	public void setPriceTypeId(Integer priceTypeId) {
		this.priceTypeId = priceTypeId;
	}

	public Integer getUomTypeId() {
		return uomTypeId;
	}

	public void setUomTypeId(Integer uomTypeId) {
		this.uomTypeId = uomTypeId;
	}

	public Integer getPrecision() {
		return precision;
	}

	public void setPrecision(Integer precision) {
		this.precision = precision;
	}

	public Boolean getIsFloorPrice() {
		return isFloorPrice;
	}

	public void setIsFloorPrice(Boolean isFloorPrice) {
		this.isFloorPrice = isFloorPrice;
	}

	public Integer getContractresourcePriceId() {
		return contractresourcePriceId;
	}

	public void setContractresourcePriceId(Integer contractresourcePriceId) {
		this.contractresourcePriceId = contractresourcePriceId;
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

	public String getComponentDetail() {
		return componentDetail;
	}

	@Override
	public void paste(Object obj) {
		ContractResourcePrice contractResourcePrice = (ContractResourcePrice) obj;
		this.componentDetail = contractResourcePrice.getComponentDetail();
		this.componentName = contractResourcePrice.getComponentName();
		if (contractResourcePrice.getContractResource() != null) {
			this.contractResourceId = contractResourcePrice.getContractResource().getId();
		} else {
			this.contractResourceId = null;
		}
		this.contractresourcePriceId = contractResourcePrice.getId();
		this.precision = contractResourcePrice.getPrecision();
		if (contractResourcePrice.getPriceType() != null) {
			this.priceTypeId = contractResourcePrice.getPriceType().getId();
		} else {
			this.priceTypeId = null;
		}
		if (contractResourcePrice.getUomType() != null) {
			this.uomTypeId = contractResourcePrice.getUomType().getId();
		} else {
			this.uomTypeId = null;
		}
		this.isFloorPrice = contractResourcePrice.getIsFloorPrice();
		this.databaseId = contractResourcePrice.getDatabaseId();
		this.databaseName = contractResourcePrice.getDatabaseName();
	}

}