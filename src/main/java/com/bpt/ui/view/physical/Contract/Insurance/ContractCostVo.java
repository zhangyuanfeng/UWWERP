package com.bpt.ui.view.physical.Contract.Insurance;

import java.io.Serializable;

import com.bpt.entity.ContractCost;

public class ContractCostVo implements Serializable {
	private static final long serialVersionUID = 1L;

	private Integer id;
	private String desc;
	private ContractCost entity;

	public ContractCostVo() {

	}

	public ContractCostVo(ContractCost entity) {
		this.entity = entity;

		if (entity != null) {
			this.id = entity.getId();
			this.desc = parseDetail(entity.getDetail());
		}
	}

	private String parseDetail(String detail) {

		if (detail == null || detail.isEmpty())
			return "";

		int index = detail.indexOf("quantity");
		if (index == -1)
			return "";

		return detail.substring(0, index).trim();
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public ContractCost getEntity() {
		return entity;
	}

	public void setEntity(ContractCost entity) {
		this.entity = entity;
	}

	@Override
	public int hashCode() {
		final int prime = 32;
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
		ContractCostVo other = (ContractCostVo) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}
