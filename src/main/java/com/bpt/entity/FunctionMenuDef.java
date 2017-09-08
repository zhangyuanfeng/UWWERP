package com.bpt.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;

@Entity
@Table(name = "function_menu_def")
public class FunctionMenuDef implements BaseEntity, Serializable {

	@Override
	public boolean entityEqual(Object obj) {
		if(this.id == ((FunctionMenuDef)obj).getId()){
			return true;
		}
		return false;
	}

	@Override
	public Integer getId() {
		return id;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	@Column(name = "menu_view_name")
	private String menuViewName;
	@Column(name = "level")
	private Integer level;
	@Column(name = "basic_function")
	private Integer basic;
	
	public FunctionMenuDef(){
		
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

	public Integer getBasic() {
		return basic;
	}

	public void setBasic(Integer basic) {
		this.basic = basic;
	}

	public void setId(Integer id) {
		this.id = id;
	}
	
	
}
