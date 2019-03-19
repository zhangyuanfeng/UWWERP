SELECT
    contractresource.id AS 's_cpidTocsid',
    contractall.counterparty_name AS 'BUYER',
    CASE
	WHEN bls.issue_date IS NOT NULL THEN
		ROUND(bls.issue_weight,3)
	ELSE
		ROUND(contractresource.quantity,3)
	END AS 'EXPORT_QTY',
    contractresource.price_short_form AS 'SELL_PRICE_SHORT_FORM',
    FORMAT(
        adjustment_payment.amount / bls.issue_weight,
        2
    ) AS 'S_Adjustment_Unit_Price',
    FORMAT(
        adjustment_payment.amount,
        2
    ) AS 'S_Adjustment_Amount_Cost',
    adjustment_payment.payment_term AS 'S_Adjustment_Term',
    adjustment_payment.payment_description AS 'S_Adjustment_Status',
  CASE WHEN contract_resource_forcast.pricecenter_mtd > 0 THEN '1' ELSE '0' END sell_market_data,
ROUND(CASE WHEN contract_resource_forcast.pricecenter_mtd > 0 THEN contract_resource_forcast.pricecenter_mtd ELSE contract_resource_forcast.final_unit_price END,2) AS export_MTD, IFNULL(invoice_amount.amount,0) AS export_amount,
ur.userid as 'export_ops'
FROM
    contractresource
LEFT JOIN contract_resource_forcast on contract_resource_forcast.contract_resource_id = contractresource.id
LEFT JOIN (
    SELECT
        contract.*, company.company_code AS 'counterparty_name',
        shipcse.ship_name AS 'ship_name',
        shipcse.dwt
    FROM
        contract
    LEFT JOIN company ON company.id = contract.regard_counterparty_id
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
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN `user` ur ON ur.id = contractall.operation_user_id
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
        (contract_cost.cost_status = 129 or contract_cost.cost_status = 374 )
    AND contract_cost.cost_type = 142
    AND contractresource_id IS NOT NULL
    GROUP BY
        contractresource_id
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id /*cpidTocsid*/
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
LEFT JOIN (select contractresource_id, round(sum(amount * (case when payment_role = 192 then 1 else -1 end) ),2) AS amount from
(select DISTINCT contractresource_id,ci.id, ci.amount , ci.payment_role
 from contract_invoice ci
LEFT JOIN contract_invoice_detail cid on cid.invoice_id = ci.id
LEFT JOIN contract_cost cc on  cc.id = cid.cost_id
WHERE  ci.invoice_status_id not in (65,67)) invoice GROUP BY contractresource_id) invoice_amount ON invoice_amount.contractresource_id = contractresource.id
WHERE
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