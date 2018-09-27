package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Cacheable(true)
@Table(name = "price_index")
@NamedQuery(name = "PriceIndex.findAll", query = "SELECT p FROM PriceIndex p")
public class PriceIndex implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "index_code")
	private String componentCode;

	@Column(name = "index_desc")
	private String componentDesc;

	@Column(name = "index_name")
	private String componentName;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "index_type_id")
	private Item componentType;

	@Column(name = "pdf_path_description")
	private String pdfPathDescription;

	@Column(name = "pdf_file_name")
	private String pdfFileName;

	@Column(name = "sort")
	private Integer sort;
	
	@Column(name = "index_precision")
	private Integer precision;
	
	@Column(name = "index_full_name")
	private String componentFullName;
	
	/**
	 * 1:航运数据
	 */
	@Column(name = "ship")
	private Integer ship;
	
	public PriceIndex() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getComponentCode() {
		return this.componentCode;
	}

	public void setComponentCode(String componentCode) {
		this.componentCode = componentCode;
	}

	public String getComponentDesc() {
		return this.componentDesc;
	}

	public void setComponentDesc(String componentDesc) {
		this.componentDesc = componentDesc;
	}

	public String getComponentName() {
		return this.componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	public Item getComponentType() {
		return componentType;
	}

	public void setComponentType(Item componentType) {
		this.componentType = componentType;
	}

	public String getPdfPathDescription() {
		return pdfPathDescription;
	}

	public void setPdfPathDescription(String pdfPathDescription) {
		this.pdfPathDescription = pdfPathDescription;
	}	

	public String getPdfFileName() {
		return pdfFileName;
	}

	public void setPdfFileName(String pdfFileName) {
		this.pdfFileName = pdfFileName;
	}

	public Integer getSort() {
		return sort;
	}

	public void setSort(Integer sort) {
		this.sort = sort;
	}

	public Integer getShip() {
		return ship;
	}

	public void setShip(Integer ship) {
		this.ship = ship;
	}

	public String getComponentFullName() {
		return componentFullName;
	}

	public void setComponentFullName(String componentFullName) {
		this.componentFullName = componentFullName;
	}
	
	public Integer getPrecision() {
		return precision;
	}

	public void setPrecision(Integer precision) {
		this.precision = precision;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		PriceIndex other = (PriceIndex) obj;
		if (componentCode == null) {
			if (other.componentCode != null)
				return false;
		} else if (!componentCode.equals(other.componentCode))
			return false;
		if (componentDesc == null) {
			if (other.componentDesc != null)
				return false;
		} else if (!componentDesc.equals(other.componentDesc))
			return false;
		if (componentName == null) {
			if (other.componentName != null)
				return false;
		} else if (!componentName.equals(other.componentName))
			return false;
		if (componentType == null) {
			if (other.componentType != null)
				return false;
		} else if (!componentType.equals(other.componentType))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public int hashCode() {
		final int prime = 62;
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
		PriceIndex other = (PriceIndex) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}