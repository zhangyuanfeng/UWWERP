ALTER TABLE price_index CHANGE `precision` `index_precision` INT (2);
ALTER TABLE price_index_history ADD index_precision INT (2);