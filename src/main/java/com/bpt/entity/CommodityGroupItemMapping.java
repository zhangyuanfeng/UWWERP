package com.bpt.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "commodity_group_item_mapping")
public class CommodityGroupItemMapping {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true, nullable = false)
	private Integer id;

	/**
	 * 品种超类
	 */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "commodity_group_id")
	private CommodityGroup commodityGroup;

	/**
	 * 品种大类
	 */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "item_id")
	private Item item;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public CommodityGroup getCommodityGroup() {
		return commodityGroup;
	}

	public void setCommodityGroup(CommodityGroup commodityGroup) {
		this.commodityGroup = commodityGroup;
	}

	public Item getItem() {
		return item;
	}

	public void setItem(Item item) {
		this.item = item;
	}

}
