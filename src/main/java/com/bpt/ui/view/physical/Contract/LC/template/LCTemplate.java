package com.bpt.ui.view.physical.Contract.LC.template;

import com.bpt.entity.Letterofcredit;
import com.vaadin.server.StreamResource.StreamSource;

public interface LCTemplate extends StreamSource {

	public void initData(Letterofcredit lc, String templateName);
}
