SELECT
	contractresource.id AS 'ID',
	IFNULL(t0.index_code,t1.index_code) AS 'CODE',
 CASE
WHEN  t2.`value` is not NULL
THEN t2.`value`
ELSE CASE
WHEN t1.`value` is not NULL THEN t1.`value` 
ELSE t0.standard_value END
END  AS 'VALUE',
CASE
WHEN  t2.`value` is not NULL
THEN 'Load'
ELSE CASE
WHEN t1.`value` is not NULL THEN 'Contract'
ELSE 'Typical' END
END  AS 'STAGE'
from contractresource 
LEFT JOIN ( select commodity_id,pi.index_code,cast(standard_value as DECIMAL(10,4)) standard_value from commodity_typical_value
		LEFT JOIN price_index pi ON commodity_typical_value.parameter_code_id = pi.id
		where parameter_code_id IN (2,3,10,11,12,9,243)
		GROUP BY commodity_id,parameter_code_id ) t0 on t0.commodity_id = contractresource.commodity_id
LEFT JOIN ( SELECT
                rc.contractresource_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
						LEFT JOIN price_index pi ON rc.component_id = pi.id
            WHERE rc.component_id IN (2,3,10,11,12,9,243) and rc.component_value_stage like '%Contract%'
            GROUP BY rc.contractresource_id, rc.component_id ) t1 on t1.contractresource_id = contractresource.id and (t1.index_code = t0.index_code or t0.index_code is null )
LEFT JOIN (SELECT
                rc.contractresource_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
						LEFT JOIN price_index pi ON rc.component_id = pi.id
            WHERE
                rc.component_id IN (2,3,10,11,12,9,243)
						and rc.component_value_stage like '%Load%'
            GROUP BY
                rc.contractresource_id,rc.component_id ) t2 on t2.contractresource_id = contractresource.id and t2.index_code = t1.index_code
