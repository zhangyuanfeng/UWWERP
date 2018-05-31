-- 合同语言、适用法律、仲裁地
ALTER TABLE contract ADD COLUMN contract_language VARCHAR(255) NULL;
ALTER TABLE contract ADD COLUMN applicable_law VARCHAR(255) NULL;
ALTER TABLE contract ADD COLUMN arbitration_place VARCHAR(255) NULL;

-- 合同语言、适用法律、仲裁地
ALTER TABLE contract_amend ADD COLUMN contract_language VARCHAR(255) NULL;
ALTER TABLE contract_amend ADD COLUMN applicable_law VARCHAR(255) NULL;
ALTER TABLE contract_amend ADD COLUMN arbitration_place VARCHAR(255) NULL;

-- 合同语言、适用法律、仲裁地
ALTER TABLE contract_history ADD COLUMN contract_language VARCHAR(255) NULL;
ALTER TABLE contract_history ADD COLUMN applicable_law VARCHAR(255) NULL;
ALTER TABLE contract_history ADD COLUMN arbitration_place VARCHAR(255) NULL;
