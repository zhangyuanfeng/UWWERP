package com.bpt.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;


@Entity
@Table(name = "function_menu_def")
@NamedQuery(name = "FunctionMenuDef.findAll", query = "SELECT l FROM FunctionMenuDef l")
public class FunctionMenuDef implements  Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "menu_view_name")
	private String menuViewName;

	@Column(name = "level")
	private Integer level;

	@Column(name = "basic_function")
	private Integer basicFunction;

	//@Override
	public boolean entityEqual(Object obj) {
		if (this.id == ((FunctionMenuDef) obj).getId()) {
			return true;
		}
		return false;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getMenuViewName() {
		return menuViewName;
	}

	public void setMenuViewName(String menuViewName) {
		this.menuViewName = menuViewName;
	}

	public Integer getLevel() {
		return level;
	}

	public void setLevel(Integer level) {
		this.level = level;
	}

	public Integer getBasicFunction() {
		return basicFunction;
	}

	public void setBasicFunction(Integer basicFunction) {
		this.basicFunction = basicFunction;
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
		FunctionMenuDef other = (FunctionMenuDef) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}
