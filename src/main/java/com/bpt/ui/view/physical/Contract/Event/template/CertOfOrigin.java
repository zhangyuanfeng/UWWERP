package com.bpt.ui.view.physical.Contract.Event.template;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class CertOfOrigin extends CertOfWeight {
	
	public CertOfOrigin () {
		super();
	}
}
