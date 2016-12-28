package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.List;


/**
 * The persistent class for the item_group database table.
 * 
 */
@Entity
@Table(name="item_group")
@NamedQuery(name="ItemGroup.findAll", query="SELECT i FROM ItemGroup i")
public class ItemGroup implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@Column(name="group_desc")
	private String groupDesc;

	@Column(name="group_name")
	private String groupName;

	//bi-directional many-to-one association to Item
	@OneToMany(mappedBy="itemGroup")
	private List<Item> items;

	public ItemGroup() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getGroupDesc() {
		return this.groupDesc;
	}

	public void setGroupDesc(String groupDesc) {
		this.groupDesc = groupDesc;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public List<Item> getItems() {
		return this.items;
	}

	public void setItems(List<Item> items) {
		this.items = items;
	}

	public Item addItem(Item item) {
		getItems().add(item);
		item.setItemGroup(this);

		return item;
	}

	public Item removeItem(Item item) {
		getItems().remove(item);
		item.setItemGroup(null);

		return item;
	}

}