package com.bpt.entity;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;

@SuppressWarnings("serial")
@Entity
@Table(name = "control_group")
public class ControlGroup implements Serializable, BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	private String name;
	private String desc;
	
	public ControlGroup(){
		
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if(id == ((ControlGroup)obj).getId()){
			return true;
		}else{
			return false;
		}
	}
}
