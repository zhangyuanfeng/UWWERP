SELECT
    cpidTocsid.counterparty_resource AS 's_cpidTocsid',
    contractall.counterparty_name AS 'BUYER',
    contractresource.quantity AS 'S_QTY',
    TRIM(
        CONCAT(
            DATE_FORMAT(
                contractresource.laycan_start_date,
                '%Y-%m-%d'
            ),
            'To',
            DATE_FORMAT(
                contractresource.laycan_end_date,
                '%Y-%m-%d'
            )
        )
    ) AS 'S_Laycan_Date',
    contractresource.price_short_form AS 'S_PRICE_SHORT_FORM',
    cs_price.`name` AS 'S_INCOTERMS',
    contractresource.latest_lc_date AS 'S_latest_lc_date',
    lc.lc_date AS 'S_LC_ISSUE_DATE',
    lc.expiry_date_desc AS 'S_LC_EXPIRY_DATE',
    lc.lc_amount AS 'S_LC_AMOUNT',
    TRIM(
        CONCAT(
            CASE
            WHEN lc.positive_tolerance IS NOT NULL THEN
                CONCAT('+', lc.positive_tolerance)
            ELSE
                ''
            END,
            '/',
            CASE
        WHEN lc.negative_tolerance IS NOT NULL THEN
            CONCAT('-', lc.negative_tolerance)
        ELSE
            ''
        END
        )
    ) AS 'S_tolerance',
    FORMAT(
        provisional_payment.amount,
        2
    ) AS 'S_Provisional_Amount_Cost',
    FORMAT(
        provisional_payment.amount / bls.issue_weight,
        2
    ) AS 'S_Provisional_Unit_Price',
    contractall.dhl_no AS 'S_DHL_No',
    FORMAT(
        adjustment_payment.amount / bls.issue_weight,
        2
    ) AS 'S_Adjustment_Unit_Price',
    provisional_payment.payment_description AS 'S_Provisional_Status',
    FORMAT(
        adjustment_payment.amount,
        2
    ) AS 'S_Adjustment_Amount_Cost',
    adjustment_payment.payment_term AS 'S_Adjustment_Term',
    adjustment_payment.payment_description AS 'S_Adjustment_Status',
    FORMAT(
        final_payment.amount / bls.issue_weight,
        2
    ) AS 'S_Final_Unit_Price',
    final_payment.payment_term AS 'S_Final_Term',
    FORMAT(ddstate.amount, 2) AS 'S_Demurrage_Dispatch_Amount',
    FORMAT(final_payment.amount, 2) AS 'S_Final_Amount_Cost',
    final_payment.payment_description AS 'S_Final_Status',
    contractall.Shipment_Fee AS 'S_Shipment_Fee',
    FORMAT(port_charge.amount, 2) AS 'S_Port_Charge'
FROM
    contractresource
LEFT JOIN (
    SELECT
        contract.*, company.company_code AS 'counterparty_name',
        shipcse.ship_name AS 'ship_name',
        shipcse.ship_parameters AS 'ship_parameters',
        shipcse.dwt,
        ship_dynamic.ship_dynamic AS 'ship_dynamic',
        dhl.dhl_no,
        shipmentFee.amount AS 'Shipment_Fee'
    FROM
        contract
    LEFT JOIN (
        SELECT
            contract_cost.contract_id,
            contract_cost.amount
        FROM
            contract_cost
        WHERE
            contract_cost.cost_status = 129
        AND contract_cost.cost_type = 31
    ) shipmentFee ON shipmentFee.contract_id = contract.id
    LEFT JOIN (
        SELECT
            bl_transfer.contract_id,
            bl_transfer.dhl_no
        FROM
            bl_transfer
        WHERE
            bl_transfer.`status` = 263
    ) dhl ON dhl.contract_id = contract.id
    INNER JOIN company ON company.id = contract.regard_counterparty_id
    LEFT JOIN (
        SELECT DISTINCT
            (
                contract_shipment_event.contract_id
            ),
            ship.`name` AS 'ship_name',
            ship.parameters AS 'ship_parameters',
            ship.dwt
        FROM
            contract_shipment_event
        INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
        WHERE
            contract_shipment_event.event_id = 170
    ) AS shipcse ON contract.id = shipcse.contract_id
    LEFT JOIN (
        SELECT
            contract_shipment_event.contract_id,
            TRIM(
                CONCAT(
                    contract_shipment_event.event_time,
                    '  ',
                    contract_shipment_event.detail
                )
            ) AS 'ship_dynamic'
        FROM
            contract_shipment_event
        WHERE
            contract_shipment_event.event_id = 224
        GROUP BY
            contract_shipment_event.contract_id
    ) ship_dynamic ON ship_dynamic.contract_id = contract.id
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN (
    SELECT
        issue_date,
        SUM(weight) AS issue_weight,
        bl_resource_mapping.resource_id
    FROM
        ladingbill
    INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id
    GROUP BY
        bl_resource_mapping.resource_id
    ORDER BY
        ladingbill.issue_date
) bls ON bls.resource_id = contractresource.id
LEFT JOIN item cs_price ON cs_price.id = contractresource.incoterms_id
LEFT JOIN (
    SELECT
        cr.id AS contractresource_id,
        cr.counterparty_resource,
        lcdate.due_date,
        lcdate.doc_recive_date,
        lcdate.positive_tolerance,
        lcdate.negative_tolerance,
        lcdate.lc_date,
        lcdate.lc_issue_bank,
        lcdate.lc_amount,
        lcdate.lc_reference,
        lcdate.expiry_date_desc
    FROM
        contractresource cr
    INNER JOIN (
        SELECT
            lc.lc_date,
            lc.lc_amount,
            lc.lc_reference,
            lc.expiry_date_desc,
            lc.due_date,
            lc.doc_recive_date,
            lc.positive_tolerance,
            lc.negative_tolerance,
            lrm.resource_id,
            company.company_code AS 'lc_issue_bank'
        FROM
            letterofcredit lc
        INNER JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
        LEFT JOIN company ON company.id = lc.issue_bank_id
        GROUP BY
            lrm.resource_id
    ) lcdate ON lcdate.resource_id = cr.id
    GROUP BY
        cr.id
) lc ON contractresource.id = lc.contractresource_id
LEFT JOIN (
    SELECT
        contractresource_id,
        amount,
        invoice_payment.payment_description AS payment_description
    FROM
        contract_cost
    LEFT JOIN (
        SELECT
            contract_invoice_detail.cost_id,
            item.description,
            payment.description AS payment_description
        FROM
            contract_invoice
        LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
        LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
        LEFT JOIN (
            SELECT
                *
            FROM
                (
                    SELECT
                        contract_payment_detail.contract_invoice_id,
                        item.description,
                        contract_payment.update_time
                    FROM
                        contract_payment
                    INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
                    LEFT JOIN item ON item.id = contract_payment.payment_status
                ) t1
            WHERE
                NOT EXISTS (
                    SELECT
                        *
                    FROM
                        (
                            SELECT
                                contract_payment_detail.contract_invoice_id,
                                item.description,
                                contract_payment.update_time
                            FROM
                                contract_payment
                            INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
                            LEFT JOIN item ON item.id = contract_payment.payment_status
                        ) t2
                    WHERE
                        t2.contract_invoice_id = t1.contract_invoice_id
                    AND t2.update_time > t1.update_time
                )
        ) payment ON payment.contract_invoice_id = contract_invoice.id
        GROUP BY
            contract_invoice_detail.cost_id
    ) invoice_payment ON invoice_payment.cost_id = contract_cost.id
    WHERE
        contract_cost.cost_status = 129
    AND contract_cost.cost_type = 29
    AND contractresource_id IS NOT NULL
    GROUP BY
        contractresource_id
) provisional_payment ON provisional_payment.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        contractresource_id,
        amount,
        invoice_payment.payment_description,
        invoice_payment.payment_term
    FROM
        contract_cost
    LEFT JOIN (
        SELECT
            contract_invoice_detail.cost_id,
            item.description,
            payment.description AS payment_description,
            payment.payment_term AS 'payment_term'
        FROM
            contract_invoice
        LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
        LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
        LEFT JOIN (
            SELECT
                *
            FROM
                (
                    SELECT
                        contract_payment_detail.contract_invoice_id,
                        item.description,
                        term. NAME AS 'payment_term',
                        contract_payment.update_time
                    FROM
                        contract_payment
                    INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
                    LEFT JOIN item ON item.id = contract_payment.payment_status
                    LEFT JOIN item term ON term.id = contract_payment.payment_term
                ) t1
            WHERE
                NOT EXISTS (
                    SELECT
                        *
                    FROM
                        (
                            SELECT
                                contract_payment_detail.contract_invoice_id,
                                item.description,
                                term. NAME AS 'payment_term',
                                contract_payment.update_time
                            FROM
                                contract_payment
                            INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
                            LEFT JOIN item ON item.id = contract_payment.payment_status
                            LEFT JOIN item term ON term.id = contract_payment.payment_term
                        ) t2
                    WHERE
                        t2.contract_invoice_id = t1.contract_invoice_id
                    AND t2.update_time > t1.update_time
                )
        ) payment ON payment.contract_invoice_id = contract_invoice.id
        GROUP BY
            contract_invoice_detail.cost_id
    ) invoice_payment ON invoice_payment.cost_id = contract_cost.id
    WHERE
        contract_cost.cost_status = 129
    AND contract_cost.cost_type = 142
    AND contractresource_id IS NOT NULL
    GROUP BY
        contractresource_id
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        contractresource_id,
        amount,
        invoice_payment.payment_term,
        invoice_payment.payment_description
    FROM
        contract_cost
    LEFT JOIN (
        SELECT
            contract_invoice_detail.cost_id,
            item.description,
            payment.description AS payment_description,
            payment.payment_term AS 'payment_term'
        FROM
            contract_invoice
        LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
        LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
        LEFT JOIN (
            SELECT
                *
            FROM
                (
                    SELECT
                        contract_payment_detail.contract_invoice_id,
                        item.description,
                        term. NAME AS 'payment_term',
                        contract_payment.update_time
                    FROM
                        contract_payment
                    INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
                    LEFT JOIN item ON item.id = contract_payment.payment_status
                    LEFT JOIN item term ON term.id = contract_payment.payment_term
                ) t1
            WHERE
                NOT EXISTS (
                    SELECT
                        *
                    FROM
                        (
                            SELECT
                                contract_payment_detail.contract_invoice_id,
                                item.description,
                                term. NAME AS 'payment_term',
                                contract_payment.update_time
                            FROM
                                contract_payment
                            INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
                            LEFT JOIN item ON item.id = contract_payment.payment_status
                            LEFT JOIN item term ON term.id = contract_payment.payment_term
                        ) t2
                    WHERE
                        t2.contract_invoice_id = t1.contract_invoice_id
                    AND t2.update_time > t1.update_time
                )
        ) payment ON payment.contract_invoice_id = contract_invoice.id
        GROUP BY
            contract_invoice_detail.cost_id
    ) invoice_payment ON invoice_payment.cost_id = contract_cost.id
    WHERE
        contract_cost.cost_status = 129
    AND contract_cost.cost_type = 144
    AND contractresource_id IS NOT NULL
    GROUP BY
        contractresource_id
) final_payment ON final_payment.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        contract_cost.contractresource_id,
        contract_cost.id,
        contract_cost.amount,
        contract_cost.cost_type,
        item.description AS cost_description,
        invoice_payment.description AS invoice_description
    FROM
        contract_cost
    LEFT JOIN (
        SELECT
            contract_invoice_detail.cost_id,
            item.description
        FROM
            contract_invoice
        LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
        LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
        GROUP BY
            contract_invoice_detail.cost_id
    ) invoice_payment ON invoice_payment.cost_id = contract_cost.id
    LEFT JOIN item ON item.id = contract_cost.cost_type
    WHERE
        contract_cost.cost_type = 251
    GROUP BY
        contract_cost.contractresource_id
) ddstate ON ddstate.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        contractresource_id,
        amount
    FROM
        contract_cost
    WHERE
        contract_cost.cost_status = 129
    AND contract_cost.cost_type = 92
    GROUP BY
        contractresource_id
) port_charge ON port_charge.contractresource_id = contractresource.id /*cpidTocsid*/
LEFT JOIN (
    SELECT
        *
    FROM
        (
            SELECT
                contract.id,
                contractresource.id AS ci,
                contractresource.counterparty_resource,
                contract.regard_counterparty_id,
                company.company_name AS username,
                contractresource.price_short_form AS buyPSF
            FROM
                contract
            INNER JOIN contractresource ON contractresource.contract_id = contract.id
            LEFT JOIN company ON company.id = contract.regard_counterparty_id
            WHERE
                contract.role_id = 2
            AND contractresource.counterparty_resource IS NOT NULL
        ) t1
    WHERE
        NOT EXISTS (
            SELECT
                *
            FROM
                (
                    SELECT
                        contract.id,
                        contractresource.id AS ci,
                        contractresource.counterparty_resource,
                        contract.regard_counterparty_id,
                        company.company_name AS username,
                        contractresource.price_short_form AS buyPSF
                    FROM
                        contract
                    INNER JOIN contractresource ON contractresource.contract_id = contract.id
                    LEFT JOIN company ON company.id = contract.regard_counterparty_id
                    WHERE
                        contract.role_id = 2
                    AND contractresource.counterparty_resource IS NOT NULL
                ) t2
            WHERE
                t2.counterparty_resource = t1.ci
        )
) cpidTocsid ON cpidTocsid.ci = contractresource.id
WHERE
    /*contractall.role_id = 2
AND */
    contractresource.id IN (
        SELECT
            counterparty_map.ci
        FROM
            (
                SELECT
                    *
                FROM
                    (
                        SELECT
                            contract.id,
                            contractresource.id AS ci,
                            contractresource.counterparty_resource,
                            contract.regard_counterparty_id,
                            company.company_name AS username,
                            contractresource.price_short_form AS buyPSF
                        FROM
                            contract
                        INNER JOIN contractresource ON contractresource.contract_id = contract.id
                        LEFT JOIN company ON company.id = contract.regard_counterparty_id
                        WHERE
                            contract.role_id = 2
                        AND contractresource.counterparty_resource IS NOT NULL
                    ) t1
                WHERE
                    NOT EXISTS (
                        SELECT
                            *
                        FROM
                            (
                                SELECT
                                    contract.id,
                                    contractresource.id AS ci,
                                    contractresource.counterparty_resource,
                                    contract.regard_counterparty_id,
                                    company.company_name AS username,
                                    contractresource.price_short_form AS buyPSF
                                FROM
                                    contract
                                INNER JOIN contractresource ON contractresource.contract_id = contract.id
                                LEFT JOIN company ON company.id = contract.regard_counterparty_id
                                WHERE
                                    contract.role_id = 2
                                AND contractresource.counterparty_resource IS NOT NULL
                            ) t2
                        WHERE
                            t2.counterparty_resource = t1.ci
                    )
            ) AS counterparty_map
    )
SELECT
	cpidTocsid.counterparty_resource AS 's_cpidTocsid',
	contractall.counterparty_name AS 'BUYER',
	contractresource.quantity AS 'S_QTY',
	TRIM(
		CONCAT(
			DATE_FORMAT(
				contractresource.laycan_start_date,
				'%Y-%m-%d'
			),
			'To',
			DATE_FORMAT(
				contractresource.laycan_end_date,
				'%Y-%m-%d'
			)
		)
	) AS 'S_Laycan_Date',
	contractresource.price_short_form AS 'S_PRICE_SHORT_FORM',
	cs_price.`name` AS 'S_INCOTERMS',
	contractresource.latest_lc_date AS 'S_latest_lc_date',
	lc.lc_date AS 'S_LC_ISSUE_DATE',
	lc.expiry_date_desc AS 'S_LC_EXPIRY_DATE',
	lc.lc_amount AS 'S_LC_AMOUNT',
	TRIM(
		CONCAT(
			CASE
			WHEN lc.positive_tolerance IS NOT NULL THEN
				CONCAT('+', lc.positive_tolerance)
			ELSE
				''
			END,
			'/',
			CASE
		WHEN lc.negative_tolerance IS NOT NULL THEN
			CONCAT('-', lc.negative_tolerance)
		ELSE
			''
		END
		)
	) AS 'S_tolerance',
	FORMAT(
		provisional_payment.amount,
		2
	) AS 'S_Provisional_Amount_Cost',
	FORMAT(
		provisional_payment.amount / bls.issue_weight,
		2
	) AS 'S_Provisional_Unit_Price',
	contractall.dhl_no AS 'S_DHL_No',
	FORMAT(
		adjustment_payment.amount / bls.issue_weight,
		2
	) AS 'S_Adjustment_Unit_Price',
	provisional_payment.payment_description AS 'S_Provisional_Status',
	FORMAT(
		adjustment_payment.amount,
		2
	) AS 'S_Adjustment_Amount_Cost',
	adjustment_payment.payment_term AS 'S_Adjustment_Term',
	adjustment_payment.payment_description AS 'S_Adjustment_Status',
	FORMAT(
		final_payment.amount / bls.issue_weight,
		2
	) AS 'S_Final_Unit_Price',
	final_payment.payment_term AS 'S_Final_Term',
	FORMAT(ddstate.amount, 2) AS 'S_Demurrage_Dispatch_Amount',
	FORMAT(final_payment.amount, 2) AS 'S_Final_Amount_Cost',
	final_payment.payment_description AS 'S_Final_Status',
	contractall.Shipment_Fee AS 'S_Shipment_Fee',
	FORMAT(port_charge.amount, 2) AS 'S_Port_Charge'
FROM
	contractresource
LEFT JOIN (
	SELECT
		contract.*, company.company_code AS 'counterparty_name',
		shipcse.ship_name AS 'ship_name',
		shipcse.ship_parameters AS 'ship_parameters',
		shipcse.dwt,
		ship_dynamic.ship_dynamic AS 'ship_dynamic',
		dhl.dhl_no,
		shipmentFee.amount AS 'Shipment_Fee'
	FROM
		contract
	LEFT JOIN (
		SELECT
			contract_cost.contract_id,
			contract_cost.amount
		FROM
			contract_cost
		WHERE
			contract_cost.cost_status = 129
		AND contract_cost.cost_type = 31
	) shipmentFee ON shipmentFee.contract_id = contract.id
	LEFT JOIN (
		SELECT
			bl_transfer.contract_id,
			bl_transfer.dhl_no
		FROM
			bl_transfer
		WHERE
			bl_transfer.`status` = 263
	) dhl ON dhl.contract_id = contract.id
	INNER JOIN company ON company.id = contract.counterparty_id
	LEFT JOIN (
		SELECT DISTINCT
			(
				contract_shipment_event.contract_id
			),
			ship.`name` AS 'ship_name',
			ship.parameters AS 'ship_parameters',
			ship.dwt
		FROM
			contract_shipment_event
		INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
		WHERE
			contract_shipment_event.event_id = 170
	) AS shipcse ON contract.id = shipcse.contract_id
	LEFT JOIN (
		SELECT
			contract_shipment_event.contract_id,
			TRIM(
				CONCAT(
					contract_shipment_event.event_time,
					'  ',
					contract_shipment_event.detail
				)
			) AS 'ship_dynamic'
		FROM
			contract_shipment_event
		WHERE
			contract_shipment_event.event_id = 224
		GROUP BY
			contract_shipment_event.contract_id
	) ship_dynamic ON ship_dynamic.contract_id = contract.id
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
LEFT JOIN (
	SELECT
		issue_date,
		SUM(weight) AS issue_weight,
		bl_resource_mapping.resource_id
	FROM
		ladingbill
	INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id
	GROUP BY
		bl_resource_mapping.resource_id
	ORDER BY
		ladingbill.issue_date
) bls ON bls.resource_id = contractresource.id
LEFT JOIN item cs_price ON cs_price.id = contractresource.incoterms_id
LEFT JOIN (
	SELECT
		cr.id AS contractresource_id,
		cr.counterparty_resource,
		lcdate.due_date,
		lcdate.doc_recive_date,
		lcdate.positive_tolerance,
		lcdate.negative_tolerance,
		lcdate.lc_date,
		lcdate.lc_issue_bank,
		lcdate.lc_amount,
		lcdate.lc_reference,
		lcdate.expiry_date_desc
	FROM
		contractresource cr
	INNER JOIN (
		SELECT
			lc.lc_date,
			lc.lc_amount,
			lc.lc_reference,
			lc.expiry_date_desc,
			lc.due_date,
			lc.doc_recive_date,
			lc.positive_tolerance,
			lc.negative_tolerance,
			lrm.resource_id,
			company.company_code AS 'lc_issue_bank'
		FROM
			letterofcredit lc
		INNER JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
		LEFT JOIN company ON company.id = lc.issue_bank_id
		GROUP BY
			lrm.resource_id
	) lcdate ON lcdate.resource_id = cr.id
	GROUP BY
		cr.id
) lc ON contractresource.id = lc.contractresource_id
LEFT JOIN (
	SELECT
		contractresource_id,
		amount,
		invoice_payment.payment_description AS payment_description
	FROM
		contract_cost
	LEFT JOIN (
		SELECT
			contract_invoice_detail.cost_id,
			item.description,
			payment.description AS payment_description
		FROM
			contract_invoice
		LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
		LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
		LEFT JOIN (
			SELECT
				*
			FROM
				(
					SELECT
						contract_payment_detail.contract_invoice_id,
						item.description,
						contract_payment.update_time
					FROM
						contract_payment
					INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
					LEFT JOIN item ON item.id = contract_payment.payment_status
				) t1
			WHERE
				NOT EXISTS (
					SELECT
						*
					FROM
						(
							SELECT
								contract_payment_detail.contract_invoice_id,
								item.description,
								contract_payment.update_time
							FROM
								contract_payment
							INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
							LEFT JOIN item ON item.id = contract_payment.payment_status
						) t2
					WHERE
						t2.contract_invoice_id = t1.contract_invoice_id
					AND t2.update_time > t1.update_time
				)
		) payment ON payment.contract_invoice_id = contract_invoice.id
		GROUP BY
			contract_invoice_detail.cost_id
	) invoice_payment ON invoice_payment.cost_id = contract_cost.id
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 29
	AND contractresource_id IS NOT NULL
	GROUP BY
		contractresource_id
) provisional_payment ON provisional_payment.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contractresource_id,
		amount,
		invoice_payment.payment_description,
		invoice_payment.payment_term
	FROM
		contract_cost
	LEFT JOIN (
		SELECT
			contract_invoice_detail.cost_id,
			item.description,
			payment.description AS payment_description,
			payment.payment_term AS 'payment_term'
		FROM
			contract_invoice
		LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
		LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
		LEFT JOIN (
			SELECT
				*
			FROM
				(
					SELECT
						contract_payment_detail.contract_invoice_id,
						item.description,
						term. NAME AS 'payment_term',
						contract_payment.update_time
					FROM
						contract_payment
					INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
					LEFT JOIN item ON item.id = contract_payment.payment_status
					LEFT JOIN item term ON term.id = contract_payment.payment_term
				) t1
			WHERE
				NOT EXISTS (
					SELECT
						*
					FROM
						(
							SELECT
								contract_payment_detail.contract_invoice_id,
								item.description,
								term. NAME AS 'payment_term',
								contract_payment.update_time
							FROM
								contract_payment
							INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
							LEFT JOIN item ON item.id = contract_payment.payment_status
							LEFT JOIN item term ON term.id = contract_payment.payment_term
						) t2
					WHERE
						t2.contract_invoice_id = t1.contract_invoice_id
					AND t2.update_time > t1.update_time
				)
		) payment ON payment.contract_invoice_id = contract_invoice.id
		GROUP BY
			contract_invoice_detail.cost_id
	) invoice_payment ON invoice_payment.cost_id = contract_cost.id
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 142
	AND contractresource_id IS NOT NULL
	GROUP BY
		contractresource_id
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contractresource_id,
		amount,
		invoice_payment.payment_term,
		invoice_payment.payment_description
	FROM
		contract_cost
	LEFT JOIN (
		SELECT
			contract_invoice_detail.cost_id,
			item.description,
			payment.description AS payment_description,
			payment.payment_term AS 'payment_term'
		FROM
			contract_invoice
		LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
		LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
		LEFT JOIN (
			SELECT
				*
			FROM
				(
					SELECT
						contract_payment_detail.contract_invoice_id,
						item.description,
						term. NAME AS 'payment_term',
						contract_payment.update_time
					FROM
						contract_payment
					INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
					LEFT JOIN item ON item.id = contract_payment.payment_status
					LEFT JOIN item term ON term.id = contract_payment.payment_term
				) t1
			WHERE
				NOT EXISTS (
					SELECT
						*
					FROM
						(
							SELECT
								contract_payment_detail.contract_invoice_id,
								item.description,
								term. NAME AS 'payment_term',
								contract_payment.update_time
							FROM
								contract_payment
							INNER JOIN contract_payment_detail ON contract_payment_detail.payment_id = contract_payment.id
							LEFT JOIN item ON item.id = contract_payment.payment_status
							LEFT JOIN item term ON term.id = contract_payment.payment_term
						) t2
					WHERE
						t2.contract_invoice_id = t1.contract_invoice_id
					AND t2.update_time > t1.update_time
				)
		) payment ON payment.contract_invoice_id = contract_invoice.id
		GROUP BY
			contract_invoice_detail.cost_id
	) invoice_payment ON invoice_payment.cost_id = contract_cost.id
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 144
	AND contractresource_id IS NOT NULL
	GROUP BY
		contractresource_id
) final_payment ON final_payment.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contract_cost.contractresource_id,
		contract_cost.id,
		contract_cost.amount,
		contract_cost.cost_type,
		item.description AS cost_description,
		invoice_payment.description AS invoice_description
	FROM
		contract_cost
	LEFT JOIN (
		SELECT
			contract_invoice_detail.cost_id,
			item.description
		FROM
			contract_invoice
		LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
		LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
		GROUP BY
			contract_invoice_detail.cost_id
	) invoice_payment ON invoice_payment.cost_id = contract_cost.id
	LEFT JOIN item ON item.id = contract_cost.cost_type
	WHERE
		contract_cost.cost_type = 251
	GROUP BY
		contract_cost.contractresource_id
) ddstate ON ddstate.contractresource_id = contractresource.id
LEFT JOIN (
	SELECT
		contractresource_id,
		amount
	FROM
		contract_cost
	WHERE
		contract_cost.cost_status = 129
	AND contract_cost.cost_type = 92
	GROUP BY
		contractresource_id
) port_charge ON port_charge.contractresource_id = contractresource.id /*cpidTocsid*/
LEFT JOIN (
	SELECT
		*
	FROM
		(
			SELECT
				contract.id,
				contractresource.id AS ci,
				contractresource.counterparty_resource,
				contract.counterparty_id,
				company.company_name AS username,
				contractresource.price_short_form AS buyPSF
			FROM
				contract
			INNER JOIN contractresource ON contractresource.contract_id = contract.id
			LEFT JOIN company ON company.id = contract.counterparty_id
			WHERE
				contract.role_id = 2
			AND contractresource.counterparty_resource IS NOT NULL
		) t1
	WHERE
		NOT EXISTS (
			SELECT
				*
			FROM
				(
					SELECT
						contract.id,
						contractresource.id AS ci,
						contractresource.counterparty_resource,
						contract.counterparty_id,
						company.company_name AS username,
						contractresource.price_short_form AS buyPSF
					FROM
						contract
					INNER JOIN contractresource ON contractresource.contract_id = contract.id
					LEFT JOIN company ON company.id = contract.counterparty_id
					WHERE
						contract.role_id = 2
					AND contractresource.counterparty_resource IS NOT NULL
				) t2
			WHERE
				t2.counterparty_resource = t1.ci
		)
) cpidTocsid ON cpidTocsid.ci = contractresource.id
WHERE
	/*contractall.role_id = 2
AND */
	contractresource.id IN (
		SELECT
			counterparty_map.ci
		FROM
			(
				SELECT
					*
				FROM
					(
						SELECT
							contract.id,
							contractresource.id AS ci,
							contractresource.counterparty_resource,
							contract.counterparty_id,
							company.company_name AS username,
							contractresource.price_short_form AS buyPSF
						FROM
							contract
						INNER JOIN contractresource ON contractresource.contract_id = contract.id
						LEFT JOIN company ON company.id = contract.counterparty_id
						WHERE
							contract.role_id = 2
						AND contractresource.counterparty_resource IS NOT NULL
					) t1
				WHERE
					NOT EXISTS (
						SELECT
							*
						FROM
							(
								SELECT
									contract.id,
									contractresource.id AS ci,
									contractresource.counterparty_resource,
									contract.counterparty_id,
									company.company_name AS username,
									contractresource.price_short_form AS buyPSF
								FROM
									contract
								INNER JOIN contractresource ON contractresource.contract_id = contract.id
								LEFT JOIN company ON company.id = contract.counterparty_id
								WHERE
									contract.role_id = 2
								AND contractresource.counterparty_resource IS NOT NULL
							) t2
						WHERE
							t2.counterparty_resource = t1.ci
					)
			) AS counterparty_map
	)