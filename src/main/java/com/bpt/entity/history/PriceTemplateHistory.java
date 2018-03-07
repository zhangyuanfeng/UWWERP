package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.PriceTemplate;

/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Table(name = "price_template_history")
public class PriceTemplateHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "template_name")
	private String templateName;

	@Column(name = "component_detail")
	private String componentDetail;

	@Column(name = "component_name")
	private String componentName;

	@Column(name = "accuracy")
	private Integer accuracy;

	@Column(name = "price_type")
	private Integer priceTypeId;

	@Column(name = "uom_type")
	private Integer uomTypeId;

	@Column(name = "price_template_id")
	private Integer priceTemplateId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public PriceTemplateHistory() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getTemplateName() {
		return templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

	public Integer getAccuracy() {
		return accuracy;
	}

	public void setAccuracy(Integer accuracy) {
		this.accuracy = accuracy;
	}

	public String getComponentDetail() {
		return componentDetail;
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

	public Integer getPriceTemplateId() {
		return priceTemplateId;
	}

	public void setPriceTemplateId(Integer priceTemplateId) {
		this.priceTemplateId = priceTemplateId;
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
		PriceTemplate priceTemplate = (PriceTemplate) obj;
		this.templateName = priceTemplate.getTemplateName();
		this.componentDetail = priceTemplate.getComponentDetail();
		this.componentName = priceTemplate.getComponentName();
		this.accuracy = priceTemplate.getAccuracy();
		this.priceTemplateId = priceTemplate.getId();
		if (priceTemplate.getPriceType() != null) {
			this.priceTypeId = priceTemplate.getPriceType().getId();
		}
		if (priceTemplate.getUomType() != null) {
			this.uomTypeId = priceTemplate.getUomType().getId();
		}
	}

}