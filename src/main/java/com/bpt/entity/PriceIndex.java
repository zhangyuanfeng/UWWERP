package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Table(name = "price_index")
@NamedQuery(name = "PriceIndex.findAll", query = "SELECT p FROM PriceIndex p")
public class PriceIndex implements Serializable {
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