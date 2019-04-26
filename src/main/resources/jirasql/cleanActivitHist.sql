DELETE FROM act_hi_actinst WHERE proc_inst_id_ IN (
	SELECT * FROM (
        select ID_ from act_hi_procinst where proc_def_id_ like 'RemindTask%'
    ) AS p
);

DELETE FROM act_hi_varinst WHERE proc_inst_id_ IN (
    SELECT * FROM (
        select ID_ from act_hi_procinst where proc_def_id_ like 'RemindTask%'
    ) AS p
);

DELETE FROM act_hi_identitylink WHERE proc_inst_id_ IN (
    SELECT * FROM (
        select ID_ from act_hi_procinst where proc_def_id_ like 'RemindTask%'
    ) AS p
);

DELETE FROM act_hi_detail WHERE proc_inst_id_ IN (
    SELECT * FROM (
        select ID_ from act_hi_procinst where proc_def_id_ like 'RemindTask%'
    ) AS p
);


DELETE from act_hi_procinst where proc_def_id_ like 'RemindTask%';

DELETE FROM act_hi_identitylink WHERE TASK_ID_ IN (
    SELECT * FROM (
       select ID_ from act_hi_taskinst where NAME_ = 'RemindTask'
    ) AS p
);


DELETE from act_hi_taskinst where NAME_ = 'RemindTask';

DELETE FROM act_hi_actinst WHERE proc_inst_id_ IN (
	SELECT * FROM (
        select ID_ from act_hi_procinst where proc_def_id_ like 'Notice%'
    ) AS p
);

DELETE FROM act_hi_varinst WHERE proc_inst_id_ IN (
    SELECT * FROM (
        select ID_ from act_hi_procinst where proc_def_id_ like 'Notice%'
    ) AS p
);

DELETE FROM act_hi_identitylink WHERE proc_inst_id_ IN (
    SELECT * FROM (
        select ID_ from act_hi_procinst where proc_def_id_ like 'Notice%'
    ) AS p
);

DELETE FROM act_hi_detail WHERE proc_inst_id_ IN (
    SELECT * FROM (
        select ID_ from act_hi_procinst where proc_def_id_ like 'Notice%'
    ) AS p
);

DELETE from act_hi_procinst where proc_def_id_ like 'Notice%';

DELETE FROM act_hi_identitylink WHERE TASK_ID_ IN (
    SELECT * FROM (
       select ID_ from act_hi_taskinst where NAME_ like 'Notice%'
    ) AS p
);


DELETE from act_hi_taskinst where NAME_ like 'Notice%';