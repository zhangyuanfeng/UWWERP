package com.bpt.ui.view.manage.port.port;

import com.bpt.entity.Place;

public class PlaceVo extends Place {

	private static final long serialVersionUID = 5934831747187869379L;
	
	private Integer id;
	private String indication = "";
	
	public PlaceVo () {
		
	}
	
	public PlaceVo (Place place) {
		if (place != null) {
			
			id = place.getId();

			StringBuffer indication = new StringBuffer();
			
			if (place.getCity() != null && !place.getCity().isEmpty()) {
				indication.append(place.getCity());
			}
			
			if (place.getProvince() != null && !place.getProvince().isEmpty()) {
				indication.append(indication.equals("") ? "" : " , ").append(place.getProvince());
			}
			
			if (place.getCountry() != null && !place.getCountry().isEmpty()) {
				indication.append(indication.equals("") ? "" : " , ").append(place.getCountry());
			}
			
			this.indication = indication.toString();
		}
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getIndication() {
		return indication;
	}

	public void setIndication(String indication) {
		this.indication = indication;
	}
	
	@Override
	public int hashCode() {
		final int prime = 33;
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
		PlaceVo other = (PlaceVo) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}
