SELECT
	market_element_data.element_date,
	price_index.index_code,
	market_element_data.element_value
FROM
	market_element_data
LEFT JOIN price_index ON price_index.id = market_element_data.element_id
WHERE
	price_index.index_type_id = 14
