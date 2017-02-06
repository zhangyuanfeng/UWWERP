package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Table(name="price_template")
@NamedQuery(name="PriceTemplate.findAll", query="SELECT p FROM PriceTemplate p")
public class PriceTemplate implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name="template_name")
	private String templateName;

	@Column(name="component_detail")
	private String componentDetail;

	@Column(name="component_name")
	private String componentName;
	
	@Column(name="precision")
	private Integer precision;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="price_type")
	private Item priceType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="uom_type")
	private Item uomType;
	

	public PriceTemplate() {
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



	public Integer getPrecision() {
		return precision;
	}



	public void setPrecision(Integer precision) {
		this.precision = precision;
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



	public Item getPriceType() {
		return priceType;
	}



	public void setPriceType(Item priceType) {
		this.priceType = priceType;
	}



	public Item getUomType() {
		return uomType;
	}



	public void setUomType(Item uomType) {
		this.uomType = uomType;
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
		PriceTemplate other = (PriceTemplate) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}