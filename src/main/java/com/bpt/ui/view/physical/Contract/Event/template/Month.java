package com.bpt.ui.view.physical.Contract.Event.template;

public enum Month {
	Jan("January",0),
	Feb("February",1),
	Mar("March",2),
	Apr("April",3),
	May("May",4),
	Jun("June",5),
	Jul("July",6),
	Aug("August",7),
	Sept("September",8),
	Oct("October",9),
	Nov("November",10),
	Dec("December",11);
	
	private final String name;
	private final int index;
	
	private Month(String name, int index) {
		this.name = name;
		this.index = index;
	}

	public String getName() {
		return name;
	}
	
	public static String getName(int index) {
		for (Month m : Month.values()) {
			if (m.getIndex() == index) {
				return m.name;
			}
		}
		
		return "";
	}

	public int getIndex() {
		return index;
	}
}
