SELECT distinct contractresource.id,
    case when contractall.role_id = 1 then 'Buy' else 'Sell' end AS 'BU_SE',
    case when cr.resource_ref is not null then cr.resource_ref else contractresource.resource_ref end AS 'Res_No.',
    contractall.Regard_As,contractall.Contract_Type,
    contractall.team_name 'Profit_Center',
CASE WHEN final.userid is not null THEN final.userid else pa.userid end AS 'PIC',
CASE WHEN final.counterparty IS NOT NULL THEN
    final.counterparty
ELSE CASE WHEN pa.counterparty IS NOT NULL THEN
    pa.counterparty
ELSE CASE WHEN fd.counterparty IS NOT NULL THEN
    fd.counterparty
ELSE CASE WHEN laytime.counterparty IS NOT NULL THEN
    laytime.counterparty
ELSE 
    contractall.coutnerparty
END END END END AS 'Invoice_Party',
 contractresource.ship AS 'Vesl',
 bls.issue_date AS 'BL_Date',
 contractresource.price_short_form AS 'Price',
CASE WHEN final.`status` IS NOT NULL AND pa.`status` IS NULL THEN 0 else
ROUND(case when pa.`status` is not null then IFNULL(pa.amount,0) else 
((case when crf.pricecenter_mtd > 15 then crf.pricecenter_mtd else crf.final_unit_price end) * (crf.pro_price/crf.pricecenter_pro) -
(case when abs(pro.amount) > 20000 then abs(pro.amount) else crf.pro_price end )) *(contractall.role_id*2-3) END - IFNULL(pa.paymentAmount,0),2) END  AS 'pa_Inv',
 case when  pa.`status` is null and final.`status` is null and crf.pricecenter_mtd > 30 then 'MTD' else 
 case when  pa.`status` is null and final.`status` is null then 'Est MTD' else 
 pa.`status` end END AS 'pa_Inv_Status',
 case when final.`status` is null then null else
 ROUND(IFNULL(final.amount,0) - IFNULL(final.paymentAmount,0),2) end AS 'final_Inv',
 final.`status` AS 'final_Inv_Status',final.payment_due_date , final.pendingDate, 
 case when fd.`status` is null then null else
 ROUND(IFNULL(fd.invoiceamount,0) - IFNULL(fd.paymentAmount,0),2) end AS 'fd_Inv',
 concat((case when fd_AF.`invoice_count` is null then '' else '含 ' end),fd.`status`) AS 'fd_Inv_Status',
 case when laytime.`status` is null then null else
 ROUND(IFNULL(laytime.invoiceamount,0) - IFNULL(laytime.paymentAmount,0),2) end  AS 'laytime_Inv',
 concat((case when laytime_AF.`invoice_count` is null then '' else '含 ' end),laytime.`status`) AS 'laytime_Inv_Status',
 case when other.`status` is null then null else
 ROUND(IFNULL(other.invoiceamount,0) - IFNULL(other.paymentAmount,0),2) end AS 'OTHERCOST',
 other.`status` AS 'other_Inv_Status',crf.qp_start_time,crf.qp_end_time,pro.paymentMode proMode,pa.paymentMode paMode,final.paymentMode finalMode
FROM
    contractresource
LEFT JOIN  contractresource cr ON contractresource.counterparty_resource = cr.id
LEFT JOIN contract_resource_forcast crf ON crf.contract_resource_id = contractresource.id
LEFT JOIN (
    SELECT
        contract.id,
        contract.contract_id,
        contract.role_id,
        contract.status_id,
        contract.profit_center_id,
        rc.company_name AS 'Regard_As',
        c.company_name AS 'coutnerparty',
        company_team.team_name,
        item.name AS 'Contract_Type',
        contract.invoice_counterparty_id,
        contract.ship_counterparty_id,
        contract.counterparty_id
    FROM
        contract
    LEFT JOIN company rc ON rc.id = contract.regard_counterparty_id
    LEFT JOIN company c ON c.id = contract.invoice_counterparty_id
    LEFT JOIN item  ON contract_type_id = item.id
    LEFT JOIN company_team ON company_team.id = contract.profit_center_id
WHERE contract.profit_center_id != 41 AND contract.status_id IN (3,4,5,6,7,14,15,17,18,25) 
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN (
    SELECT
        pro.contractresource_id,pro.amount,pro.paymentMode
    FROM
        (
            SELECT
                cid.contractresource_id, SUM(CASE WHEN ci.payment_role=192 THEN 0-ci.amount
                ELSE ci.amount END) AS amount , GROUP_CONCAT(DISTINCT paymentMode ORDER BY paymentMode ASC SEPARATOR '/') AS paymentMode
            FROM
                (
                    SELECT
                        DISTINCT ci.id,cc.contractresource_id
                    FROM
                        contract_invoice_detail
                    LEFT JOIN contract_invoice ci ON ci.id = contract_invoice_detail.invoice_id
                    LEFT JOIN contract_cost cc ON cc.id = contract_invoice_detail.cost_id
                ) cid
            LEFT JOIN (
                SELECT
                    contract_invoice.invoice_status_id,
                    contract_invoice.id,
                    contract_invoice.update_time,
                    contract_invoice.invoice_type_id,
                    contract_invoice.amount,
										contract_invoice.payment_role,
                    ti.description AS 'tid',
										pm.`name` AS 'paymentMode',
                    company.company_code AS 'Invoice_Party'
                FROM
                    contract_invoice
                LEFT JOIN item ti ON ti.id = contract_invoice.invoice_type_id
								LEFT JOIN item pm ON pm.id = contract_invoice.payment_mode_id
                LEFT JOIN company ON company.id = contract_invoice.counterparty_id
            ) ci ON ci.id = cid.id
            WHERE
                ci.invoice_type_id IN (140,141,674) 
            AND ci.invoice_status_id IN (63, 64, 152, 153)
            GROUP BY
                cid.contractresource_id
        ) pro
    GROUP BY
        pro.contractresource_id
) pro ON pro.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        pa2.contractresource_id,
        SUM(pa2.amount) AS 'amount',
        SUM(pa2.paymentamount) AS 'paymentAmount',
        GROUP_CONCAT(pa2.`status` SEPARATOR '\\') AS 'status',
        pa2.update_time,
        pa2.counterparty,
				pa2.counterparty_id,
        pa2.contract_id,
        pa2.userid, GROUP_CONCAT(DISTINCT paymentMode ORDER BY paymentMode ASC SEPARATOR '/') AS paymentMode
    FROM
        (
            SELECT
                contract_cost.contractresource_id,
                CASE WHEN pa1.payment_role=191 THEN 0-contract_invoice.amount
                ELSE contract_invoice.amount END AS 'amount',
                CASE WHEN pa1.payment_role=191 THEN 0-pa1.paymentAmount
                ELSE pa1.paymentAmount END AS 'paymentamount',
                CASE
            WHEN contract_cost.cost_status = 129 THEN
                CONCAT('已确认', pa1.`status`)
            WHEN contract_cost.cost_status = 374 THEN
                CONCAT('未确认', pa1.`status`)
            ELSE
                pa1.`status`
            END AS 'status',
            pa1.update_time,
            pa1.counterparty,
						pa1.counterparty_id,
            pa1.userid,
            contract_cost.contract_id,pm.name AS 'paymentMode'
        FROM
                    contract_invoice
        LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
        RIGHT JOIN (
            SELECT
                contract_invoice.id,
                contract_invoice.amount,
                contract_invoice.update_time,
                contract_invoice.payment_role,
                `user`.userid,
                CASE when IFNULL(payment.paymentAmount,0) <= contract_invoice.amount then
                IFNULL(payment.paymentAmount,0) else contract_invoice.amount end  paymentAmount,
                CASE
            WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount >= contract_invoice.amount THEN
                '已结算'
            ELSE
            CASE WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount < contract_invoice.amount and payment.paymentAmount > 0 THEN
        '部分结算'
            ELSE CASE
            WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
                '已出票'
            ELSE
                '未出票'
            END END 
            END AS 'status',
            company.company_name AS 'counterparty',
						contract_invoice.counterparty_id
        FROM
            contract_invoice
        LEFT JOIN company ON company.id = contract_invoice.counterparty_id
        LEFT JOIN `user` ON contract_invoice.create_by = user.id
        LEFT JOIN (
            SELECT
                contract_payment_detail.contract_invoice_id,
                SUM(contract_payment_detail.amount) paymentAmount
            FROM
                contract_payment_detail
            LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
            WHERE
                contract_payment.payment_status IN (38, 246)
            GROUP BY
                contract_payment_detail.contract_invoice_id
        ) payment ON payment.contract_invoice_id = contract_invoice.id
        WHERE
            invoice_type_id IN (155,681) AND invoice_status_id IN (62, 63, 64, 152, 153)
        ) pa1 ON pa1.id = contract_invoice_detail.invoice_id
        LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
				LEFT JOIN item pm ON pm.id = contract_invoice.payment_mode_id
        WHERE
            contract_cost.contractresource_id IS NOT NULL 
            GROUP BY contract_invoice.id
        ) pa2
    GROUP BY
        pa2.contractresource_id
    ORDER BY
        pa2.contractresource_id
) pa ON pa.contractresource_id = contractresource.id /*β�Ʊ*/
LEFT JOIN (
    SELECT
        final2.contractresource_id,
        SUM(final2.amount) AS 'amount',
        SUM(final2.paymentamount) AS 'paymentAmount',
        GROUP_CONCAT(
            final2.`status` SEPARATOR '\\'
        ) AS 'status',
        final2.update_time,
        final2.counterparty,
				final2.counterparty_id,
        final2.contract_id,
        final2.userid,
final2.payment_due_date,GREATEST(final2.pendingDate,0) pendingDate, GROUP_CONCAT(DISTINCT paymentMode ORDER BY paymentMode ASC SEPARATOR '/') AS paymentMode
    FROM
        (
            SELECT
                contract_cost.contractresource_id,
                CASE WHEN final1.payment_role=191 THEN 0-contract_invoice.amount
                ELSE contract_invoice.amount END AS 'amount',
                CASE WHEN final1.payment_role=191 THEN 0-final1.paymentAmount
                ELSE final1.paymentAmount END AS 'paymentamount',
                CASE
            WHEN contract_cost.cost_status = 129 THEN
                CONCAT(
                    '已确认',
                    final1.`status`
                )
            WHEN contract_cost.cost_status = 374 THEN
                CONCAT(
                    '未确认',
                    final1.`status`
                )
            ELSE
                CONCAT(final1.`status`)
            END AS 'status',
            final1.update_time,
            final1.counterparty,
						final1.counterparty_id,
            final1.userid,
            contract_cost.contract_id,
            MAX(final1.payment_due_date) payment_due_date,paymentDate,
            MAX(final1.pendingDate) pendingDate, pm.name AS 'paymentMode'
        FROM
                    contract_invoice
        LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
				LEFT JOIN item pm ON pm.id = contract_invoice.payment_mode_id
        RIGHT JOIN (
            SELECT
                contract_invoice.id,
                contract_invoice.amount,
                contract_invoice.update_time,
                `user`.userid,
                contract_invoice.payment_role,
                CASE when IFNULL(payment.paymentAmount,0) <= contract_invoice.amount then
                IFNULL(payment.paymentAmount,0) else contract_invoice.amount end  paymentAmount,
                CASE
            WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount >= contract_invoice.amount THEN
                '已结算'
            ELSE
            CASE WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount < contract_invoice.amount and payment.paymentAmount > 0 THEN
        '部分结算'
            ELSE CASE
            WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
                '已出票'
            ELSE
                '未出票'
            END END 
            END AS 'status',
            company.company_name AS 'counterparty',
						contract_invoice.counterparty_id,
            contract_invoice.payment_due_date,payment.paymentDate, DATEDIFF(IFNULL(payment.paymentDate,CURDATE()),payment_due_date) pendingDate
        FROM
            contract_invoice
        LEFT JOIN company ON company.id = contract_invoice.counterparty_id
        LEFT JOIN `user` ON `user`.id = contract_invoice.create_by
        LEFT JOIN (
            SELECT
                contract_payment_detail.contract_invoice_id,
                SUM(contract_payment_detail.amount) paymentAmount,
                MAX(contract_payment.payment_date) paymentDate
            FROM
                contract_payment_detail
            LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
            WHERE
                contract_payment.payment_status IN (38, 246)
            GROUP BY
                contract_payment_detail.contract_invoice_id
        ) payment ON payment.contract_invoice_id = contract_invoice.id
        WHERE
            invoice_type_id = 156 AND invoice_status_id IN (62, 63, 64, 152, 153)
        ) final1 ON final1.id = contract_invoice_detail.invoice_id
        LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
        WHERE
            contract_cost.contractresource_id IS NOT NULL 
            GROUP BY contract_invoice.id
        ) final2
    GROUP BY
        final2.contractresource_id
    ORDER BY
        final2.contractresource_id
) final ON final.contractresource_id = contractresource.id /*FreightDiff*/
LEFT JOIN (
    SELECT
        fd2.contractresource_id,
        SUM(fd2.amount) AS 'amount',
        SUM(fd2.invoiceamount) AS 'invoiceamount',
        SUM(CASE WHEN ABS(fd2.invoiceamount) >= ABS(IFNULL(fd2.paymentamount,0)) THEN fd2.paymentamount
        ELSE fd2.invoiceamount END) AS 'paymentamount',
        GROUP_CONCAT(
            fd2.`status` SEPARATOR '\\'
        ) AS 'status',
        fd2.update_time,
        fd2.counterparty,
        fd2.counterparty_id,
        fd2.contract_id
    FROM
        (
        SELECT
            contract_cost.contractresource_id,
            CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
            ELSE contract_cost.amount END AS 'amount',
            CASE WHEN fd1.invoice_type_id IN (140,141,155,156) THEN 0
            ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
            ELSE contract_cost.amount END END AS 'invoiceamount',
            CASE WHEN fd1.invoice_type_id IN (140,141,155,156) THEN 0
            ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-(contract_invoice_detail.amount*fd1.paymentAmount/fd1.amount)
            ELSE contract_invoice_detail.amount*fd1.paymentAmount/fd1.amount END END AS 'paymentamount',
            CASE
            WHEN contract_cost.cost_status = 129 THEN
                CONCAT('已确认', IF(fd1.`status` is not null,fd1.`status`,'未出票'))
            WHEN contract_cost.cost_status = 374 THEN
                CONCAT('未确认', IF(fd1.`status` is not null,fd1.`status`,'未出票'))
            ELSE
                fd1.`status`
            END AS 'status',
            fd1.update_time,
            fd1.counterparty,
            IFNULL(fd1.counterparty_id,contract_cost.counterparty_id) counterparty_id,
            contract_cost.contract_id
        FROM
        (select contract_cost.* from contract_cost where not exists (select 1 from contract_cost cost where contract_cost.contractresource_id = cost.contractresource_id
        AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id AND cost.cost_status IN (129,374) AND contract_cost.cost_stage_id > 311  ) AND contract_cost.cost_stage_id < 312  AND contract_cost.contractresource_id IS NOT NULL
        AND contract_cost.cost_status IN (129,374) AND contract_cost.cost_type = 288)    contract_cost
        LEFT JOIN (select contract_invoice_detail.cost_id,contract_invoice_detail.amount,contract_invoice_detail.invoice_id from contract_invoice_detail LEFT JOIN contract_invoice ON contract_invoice_detail.invoice_id = contract_invoice.id
    WHERE contract_invoice.invoice_status_id NOT IN (67)) contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
        LEFT JOIN (
            SELECT
                contract_invoice.id,
                contract_invoice.amount,
                contract_invoice.invoice_type_id,
                contract_invoice.invoice_status_id,
                contract_invoice.update_time,
                CASE when IFNULL(payment.paymentAmount,0) <= contract_invoice.amount then
                IFNULL(payment.paymentAmount,0) else contract_invoice.amount end  paymentAmount,
                CASE
            WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount >= contract_invoice.amount THEN
                '已结算'
            ELSE
            CASE WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount < contract_invoice.amount and payment.paymentAmount > 0 THEN
        '部分结算'
            ELSE CASE
            WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
                '已出票'
            ELSE
                '未出票'
            END END 
            END AS 'status',
            company.company_name AS 'counterparty',
            contract_invoice.counterparty_id
        FROM
            contract_invoice
        LEFT JOIN company ON company.id = contract_invoice.counterparty_id
        LEFT JOIN (
            SELECT
                contract_payment_detail.contract_invoice_id,
                SUM(contract_payment_detail.amount) paymentAmount
            FROM
                contract_payment_detail
            LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
            WHERE
                contract_payment.payment_status IN (38, 246)
            GROUP BY
                contract_payment_detail.contract_invoice_id
        ) payment ON payment.contract_invoice_id = contract_invoice.id
        WHERE contract_invoice.invoice_status_id NOT IN (67)
        ) fd1 ON fd1.id = contract_invoice_detail.invoice_id
    ) fd2
    GROUP BY
        fd2.contractresource_id
    ORDER BY
        fd2.contractresource_id
) fd ON fd.contractresource_id = contractresource.id 
LEFT JOIN (
    SELECT
        laytime2.contractresource_id,
        SUM(laytime2.amount) AS 'amount',
        SUM(laytime2.invoiceamount) AS 'invoiceamount',
        SUM(CASE WHEN ABS(laytime2.invoiceamount) >= ABS(IFNULL(laytime2.paymentamount,0)) THEN laytime2.paymentamount
        ELSE laytime2.invoiceamount END) AS 'paymentamount',
        GROUP_CONCAT(
            laytime2.`status` SEPARATOR '\\'
        ) AS 'status',
        laytime2.update_time,
        laytime2.counterparty,
        laytime2.counterparty_id,
        laytime2.contract_id
    FROM
        (
            SELECT
                contract_cost.contractresource_id,
                CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
                ELSE contract_cost.amount END AS 'amount',
                CASE WHEN laytime1.invoice_type_id IN (140,141,155,156) THEN 0
                ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
                ELSE contract_cost.amount END END AS 'invoiceamount',
                CASE WHEN laytime1.invoice_type_id IN (140,141,155,156) THEN 0
                ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-(contract_invoice_detail.amount*laytime1.paymentAmount/laytime1.amount)
                ELSE contract_invoice_detail.amount*laytime1.paymentAmount/laytime1.amount END END AS 'paymentamount',
                CASE
            WHEN contract_cost.cost_status = 129 THEN
                CONCAT('已确认', IF(laytime1.`status` is not null,laytime1.`status`,'未出票'))
            WHEN contract_cost.cost_status = 374 THEN
                CONCAT('未确认', IF(laytime1.`status` is not null,laytime1.`status`,'未出票'))
            ELSE
                laytime1.`status`
            END AS 'status',
            laytime1.update_time,
            laytime1.counterparty,
            IFNULL(laytime1.counterparty_id,contract_cost.counterparty_id) counterparty_id,
            contract_cost.contract_id
        FROM
        (select contract_cost.* from contract_cost where not exists (select 1 from contract_cost cost where contract_cost.contractresource_id = cost.contractresource_id
        AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id AND cost.cost_status IN (129,374) AND cost.cost_status IN (129,374) AND contract_cost.cost_stage_id > 311  ) AND contract_cost.cost_stage_id < 312  AND contract_cost.contractresource_id IS NOT NULL
        AND contract_cost.cost_status IN (129,374) AND contract_cost.cost_type IN (251, 290) )    contract_cost
        LEFT JOIN (select contract_invoice_detail.cost_id,contract_invoice_detail.amount,contract_invoice_detail.invoice_id from contract_invoice_detail LEFT JOIN contract_invoice ON contract_invoice_detail.invoice_id = contract_invoice.id
    WHERE contract_invoice.invoice_status_id NOT IN (67)) contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
        LEFT JOIN (
            SELECT
                contract_invoice.id,
                contract_invoice.counterparty_id,
                contract_invoice.amount,
                contract_invoice.invoice_status_id,
                contract_invoice.invoice_type_id,
                contract_invoice.update_time,
                CASE when IFNULL(payment.paymentAmount,0) <= contract_invoice.amount then
                IFNULL(payment.paymentAmount,0) else contract_invoice.amount end  paymentAmount,
                CASE
            WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount >= contract_invoice.amount THEN
                '已结算'
            ELSE
            CASE WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount < contract_invoice.amount and payment.paymentAmount > 0 THEN
        '部分结算'
            ELSE CASE
            WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
                '已出票'
            ELSE
                '未出票'
            END END 
            END AS 'status',
            company.company_name AS 'counterparty'
        FROM
            contract_invoice
        LEFT JOIN company ON company.id = contract_invoice.counterparty_id
        LEFT JOIN (
            SELECT
                contract_payment_detail.contract_invoice_id,
                SUM(contract_payment_detail.amount) paymentAmount
            FROM
                contract_payment_detail
            LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
            WHERE
                contract_payment.payment_status IN (38, 246)
            GROUP BY
                contract_payment_detail.contract_invoice_id
        ) payment ON payment.contract_invoice_id = contract_invoice.id
        WHERE contract_invoice.invoice_status_id NOT IN (67)
        ) laytime1 ON laytime1.id = contract_invoice_detail.invoice_id
        ) laytime2
    GROUP BY
        laytime2.contractresource_id
    ORDER BY
        laytime2.contractresource_id
) laytime ON laytime.contractresource_id = contractresource.id 
/*OTHER*/
LEFT JOIN (
    SELECT
        other2.contractresource_id,
        SUM(other2.amount) AS 'amount',
        SUM(other2.invoiceamount) AS 'invoiceamount',
        SUM(CASE WHEN ABS(other2.invoiceamount) > ABS(IFNULL(other2.paymentamount,0)) THEN other2.paymentamount
        ELSE other2.invoiceamount END) AS 'paymentamount',
        GROUP_CONCAT(
            other2.`status` SEPARATOR '\\'
        ) AS 'status',
        other2.update_time,
        other2.counterparty,
        other2.counterparty_id,
        other2.contract_id
    FROM
        (
            SELECT
                contract_cost.contractresource_id,
                CASE WHEN contract_cost.payment_role=191 THEN 0-contract_cost.amount
                ELSE contract_cost.amount END AS 'amount',
                CASE WHEN other1.invoice_type_id IN (140,141,155,156,674) THEN 0
                ELSE CASE WHEN other1.payment_role=191 THEN 0- contract_invoice_detail.amount
                ELSE contract_invoice_detail.amount END END AS 'invoiceamount',
            CASE WHEN other1.invoice_type_id IN (140,141,155,156,674) THEN 0
            ELSE CASE WHEN contract_cost.payment_role=191 THEN 0-(contract_invoice_detail.amount*other1.paymentAmount/other1.amount)
            ELSE contract_invoice_detail.amount*other1.paymentAmount/other1.amount END END AS 'paymentamount',
                CASE
            WHEN contract_cost.cost_status = 129 THEN
                CONCAT(
                    '已确认',
                    IFNULL(other1.`status`,'未出票')
                )
            WHEN contract_cost.cost_status = 374 THEN
                CONCAT(
                    '未确认',
                    IFNULL(other1.`status`,'未出票')
                )
            ELSE
                IFNULL(other1.`status`,'未出票')
            END AS 'status',
            other1.update_time,
            other1.counterparty,
            IFNULL(other1.counterparty_id,contract_cost.counterparty_id) counterparty_id,
            contract_cost.contract_id
        FROM
        (select contract_cost.* from contract_cost where not exists (select 1 from contract_cost cost where contract_cost.contractresource_id = cost.contractresource_id
        AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id  ) AND contract_cost.contractresource_id IS NOT NULL
        AND contract_cost.cost_status IN (129,374) AND contract_cost.cost_type NOT IN (288,251,290,29,142,144,252,31,680,305) )    contract_cost
        LEFT JOIN (select contract_invoice_detail.cost_id,contract_invoice_detail.amount,contract_invoice_detail.invoice_id from contract_invoice_detail LEFT JOIN contract_invoice ON contract_invoice_detail.invoice_id = contract_invoice.id
    WHERE contract_invoice.invoice_status_id NOT IN (67)) contract_invoice_detail ON contract_cost.id = contract_invoice_detail.cost_id
        LEFT JOIN (
            SELECT
                contract_invoice.id,
                contract_invoice.amount,
                contract_invoice.update_time,
                contract_invoice.invoice_status_id,
                contract_invoice.invoice_type_id,
                contract_invoice.counterparty_id,
								contract_invoice.payment_role,
                CASE when IFNULL(payment.paymentAmount+IFNULL(offsetinv.offsetAmount,0),0) <= contract_invoice.amount then
                IFNULL(payment.paymentAmount+IFNULL(offsetinv.offsetAmount,0),0) else contract_invoice.amount end  paymentAmount,
                CASE
            WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount+IFNULL(offsetinv.offsetAmount,0) >= contract_invoice.amount THEN
                '已结算'
            ELSE
            CASE WHEN payment.paymentAmount IS NOT NULL and payment.paymentAmount+IFNULL(offsetinv.offsetAmount,0) < contract_invoice.amount and payment.paymentAmount > 0 THEN
                '部分结算'
            ELSE CASE
            WHEN contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) THEN
                '已出票'
            ELSE
                '未出票'
            END END 
            END AS 'status',
            company.company_name AS 'counterparty'
        FROM
            contract_invoice
        LEFT JOIN company ON company.id = contract_invoice.counterparty_id
        LEFT JOIN (
            SELECT
                contract_payment_detail.contract_invoice_id,
                SUM(contract_payment_detail.amount) paymentAmount
            FROM
                contract_payment_detail
            LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
            WHERE
                contract_payment.payment_status IN (38, 246)
            GROUP BY
                contract_payment_detail.contract_invoice_id
        ) payment ON payment.contract_invoice_id = contract_invoice.id
        LEFT JOIN (
            SELECT
                contract_invoice_offset.invoice_id,
                SUM(contract_invoice_offset.amount) offsetAmount
            FROM
                contract_invoice_offset
            LEFT JOIN contract_invoice ON contract_invoice.id = contract_invoice_offset.invoice_id
						LEFT JOIN contract_invoice offinv ON offinv.id = contract_invoice_offset.link_invoice_id
            GROUP BY
                contract_invoice_offset.invoice_id
        ) offsetinv ON offsetinv.invoice_id = contract_invoice.id
        WHERE contract_invoice.invoice_status_id NOT IN (67)
        ) other1 ON other1.id = contract_invoice_detail.invoice_id
        ) other2
    GROUP BY
        other2.contractresource_id
    ORDER BY
        other2.contractresource_id
) other ON other.contractresource_id = contractresource.id  
LEFT JOIN (
    SELECT
        issue_date,
        bl_resource_mapping.resource_id
    FROM
        ladingbill
    INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id
    GROUP BY
        bl_resource_mapping.resource_id
    ORDER BY
        ladingbill.issue_date
) bls ON bls.resource_id = contractresource.id /*H2O*/
left join (
    SELECT
        AF.contractresource_id,
        COUNT(AF.id) invoice_count,
        AF.contract_id
    FROM
        (
            SELECT    contract_invoice.id,
                contract_cost.contractresource_id,    
            contract_cost.contract_id
            FROM contract_invoice
            LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id        
            
            LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
 
            WHERE NOT EXISTS (SELECT 1 FROM contract_cost cost WHERE contract_cost.contractresource_id = cost.contractresource_id
                AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id AND cost.cost_status IN (129,374) 
                AND cost.cost_type = 288) 
                AND contract_cost.contractresource_id IS NOT NULL
                AND contract_cost.cost_status IN (129,374) 
                AND contract_cost.cost_type = 288
                
                AND contract_invoice.invoice_type_id IN (155,156,681) AND contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) 
            GROUP BY contract_invoice.id
        ) AF
    GROUP BY
        AF.contractresource_id
    ORDER BY
        AF.contractresource_id
)fd_AF ON fd_AF.contractresource_id = contractresource.id
-- ERP-518
left join (
    SELECT
        AF.contractresource_id,
        COUNT(AF.id) invoice_count,
        AF.contract_id
    FROM
        (
            SELECT    contract_invoice.id,
                contract_cost.contractresource_id,        
            contract_cost.contract_id
            FROM contract_invoice
            LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id        
            
            LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
 
            WHERE NOT EXISTS (SELECT 1 FROM contract_cost cost WHERE contract_cost.contractresource_id = cost.contractresource_id
                AND contract_cost.cost_type = cost.cost_type AND cost.cost_stage_id > contract_cost.cost_stage_id AND cost.cost_status IN (129,374) 
                AND cost.cost_type IN (251, 290)) 
                AND contract_cost.contractresource_id IS NOT NULL
                AND contract_cost.cost_status IN (129,374) 
                AND contract_cost.cost_type IN (251, 290)
        
                AND contract_invoice.invoice_type_id IN (155,156,681) AND contract_invoice.invoice_status_id IN (62, 63, 64, 152, 153) 
            GROUP BY contract_invoice.id
        ) AF
    GROUP BY
        AF.contractresource_id
    ORDER BY
        AF.contractresource_id
)laytime_AF ON laytime_AF.contractresource_id = contractresource.id
-- ERP-518
WHERE
(contractall.status_id IN (3,4,5,6,14,15,17,18,25) OR (contractresource.resource_ref LIKE 'P21%' AND contractall.status_id = 7 ) ) AND contractall.profit_center_id != 41 
ORDER BY
    contractall.contract_id DESC
