package com.bpt.ui.view.physical.Contract.Event.template;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Ship;

@Component
@Scope("prototype")
public class CertOfWeight extends CertFile {

	public CertOfWeight() {
		super();
	}
}
