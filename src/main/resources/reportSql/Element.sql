SELECT
	contractresource.id AS 'ID',
	CASE
WHEN load_fe.contract_id IS NOT NULL THEN
	'Load'
ELSE
	CASE
WHEN FE_DISCHARGE.contract_id IS NOT NULL THEN
	'Typical' END
END AS 'Quality_Status',
 CASE
WHEN  t2.`value` is not NULL
THEN t2.`value`
ELSE t1.`value`
END  AS 'VALUE',
CASE
WHEN  t2.`value` is not NULL
THEN 'Load'
ELSE 'Contract'
END  AS 'STAGE'
from contractresource 
LEFT JOIN (SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            INNER JOIN (
                SELECT
                    price_index.id,
                    price_index.index_code
                FROM
                    price_index
            ) pi ON rc.component_id = pi.id
            WHERE
                rc.component_id IN (2,3,10,11,12,9)
						and rc.component_value_stage like '%Contract%'
            GROUP BY
                contractresource.id,rc.component_id
        ) s1 ) t1 on t1.contractresource_id = contractresource.id
LEFT JOIN (SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            INNER JOIN (
                SELECT
                    price_index.id,
                    price_index.index_code
                FROM
                    price_index
            ) pi ON rc.component_id = pi.id
            WHERE
                rc.component_id IN (2,3,10,11,12,9)
						and rc.component_value_stage like '%Load%'
            GROUP BY
                contractresource.id,rc.component_id
        ) s2 ) t2 on t2.contractresource_id = contractresource.id and t2.index_code = t1.index_code
