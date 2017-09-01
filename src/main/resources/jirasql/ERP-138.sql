/* 新增数据 */
INSERT INTO contract_status(`status_name`,`active_resource_flag`,`status_description`)
VALUES('Long Term Amend', 0, 'Long Term Amend');
INSERT INTO contract_status(`status_name`,`active_resource_flag`,`status_description`)
VALUES('Long Term Amend Cancel', 0, 'Long Term Amend Cancel');
INSERT INTO contract_status(`status_name`,`active_resource_flag`,`status_description`)
VALUES('Long Term Amend Posted', 0, 'Long Term Amend Posted');
INSERT INTO contract_status(`status_name`,`active_resource_flag`,`status_description`)
VALUES('Long Term Amend Rejected', 0, 'Long Term Amend Rejected');

UPDATE `contract_status` SET `status_name`='Long Term Posted' WHERE `status_name`='Long Term Pending Approval';