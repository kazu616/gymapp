CREATE TABLE IF NOT EXISTS tenant (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, legal_name VARCHAR(200) NOT NULL,
 tax_code VARCHAR(100), billing_address VARCHAR(500), representative_name VARCHAR(200) NOT NULL,
 representative_phone VARCHAR(20) NOT NULL, representative_email VARCHAR(254), is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
);
CREATE TABLE IF NOT EXISTS branch (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, tenant_id BIGINT UNSIGNED NOT NULL, code VARCHAR(100) NOT NULL,
 name VARCHAR(200) NOT NULL, address VARCHAR(500), opened_on DATE NOT NULL, opens_at TIME NOT NULL, closes_at TIME NOT NULL,
 bank_name VARCHAR(100), bank_account_no VARCHAR(34), bank_account_holder VARCHAR(200),
 payment_methods SET('CASH','TRANSFER','CARD') NOT NULL, is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), UNIQUE(tenant_id,code), FOREIGN KEY(tenant_id) REFERENCES tenant(id),
 CHECK(opens_at < closes_at)
);
CREATE TABLE IF NOT EXISTS license_sale (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED NOT NULL, license_uuid CHAR(36) NOT NULL UNIQUE,
 starts_at DATETIME(3) NOT NULL, expires_at DATETIME(3) NOT NULL, amount_vnd DECIMAL(15,0) NOT NULL,
 payment_method ENUM('CASH','TRANSFER','CARD'), paid_at DATETIME(3), issued_at DATETIME(3), signed_payload MEDIUMBLOB,
 revoked_at DATETIME(3), revocation_note VARCHAR(500), created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
 FOREIGN KEY(branch_id) REFERENCES branch(id), INDEX(branch_id,starts_at,expires_at), CHECK(starts_at < expires_at AND amount_vnd >= 0)
);
CREATE TABLE IF NOT EXISTS staff_account (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED, tenant_id BIGINT UNSIGNED, full_name VARCHAR(200) NOT NULL,
 date_of_birth DATE, gender ENUM('FEMALE','MALE','OTHER'), phone VARCHAR(20), email VARCHAR(254), address VARCHAR(500),
 role ENUM('PLATFORM_ADMIN','TENANT_ADMIN','BRANCH_ADMIN','PT','ATTENDANT') NOT NULL, monthly_salary_vnd DECIMAL(15,0), hired_on DATE,
 shift_starts_at TIME, shift_ends_at TIME, nfc_uid VARCHAR(64), username VARCHAR(200) UNIQUE, password_hash VARCHAR(255),
 is_active BOOLEAN NOT NULL DEFAULT TRUE, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
 UNIQUE(branch_id,id), UNIQUE(branch_id,nfc_uid), FOREIGN KEY(branch_id) REFERENCES branch(id),
 FOREIGN KEY(tenant_id) REFERENCES tenant(id),
 CHECK((role='PLATFORM_ADMIN' AND tenant_id IS NULL AND branch_id IS NULL)
    OR (role='TENANT_ADMIN' AND tenant_id IS NOT NULL AND branch_id IS NULL)
    OR (role IN('BRANCH_ADMIN','PT','ATTENDANT') AND tenant_id IS NULL AND branch_id IS NOT NULL)),
 CHECK(role NOT IN('PLATFORM_ADMIN','TENANT_ADMIN') OR username IS NOT NULL),
 CHECK((username IS NULL) = (password_hash IS NULL)),
 CHECK(monthly_salary_vnd IS NULL OR monthly_salary_vnd >= 0)
);
CREATE TABLE IF NOT EXISTS member (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED NOT NULL, coach_staff_id BIGINT UNSIGNED,
 full_name VARCHAR(200) NOT NULL, date_of_birth DATE, gender ENUM('FEMALE','MALE','OTHER'), phone_e164 VARCHAR(20) NOT NULL,
 cccd VARCHAR(12), email VARCHAR(254), address VARCHAR(500), nfc_uid VARCHAR(64), note VARCHAR(500), is_active BOOLEAN NOT NULL DEFAULT TRUE,
 CONSTRAINT uq_member_branch_cccd UNIQUE(branch_id,cccd),
 CONSTRAINT chk_member_cccd CHECK (cccd IS NULL OR cccd REGEXP '^[0-9]{12}$'),
 created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), UNIQUE(branch_id,id), UNIQUE(branch_id,phone_e164),
 UNIQUE(branch_id,nfc_uid), FOREIGN KEY(branch_id) REFERENCES branch(id), FOREIGN KEY(branch_id,coach_staff_id) REFERENCES staff_account(branch_id,id)
);
CREATE TABLE IF NOT EXISTS service (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED NOT NULL, code VARCHAR(100) NOT NULL, name VARCHAR(200) NOT NULL,
 description VARCHAR(500), is_active BOOLEAN NOT NULL DEFAULT TRUE, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
 UNIQUE(branch_id,id), UNIQUE(branch_id,code), FOREIGN KEY(branch_id) REFERENCES branch(id)
);
CREATE TABLE IF NOT EXISTS plan (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED NOT NULL, code VARCHAR(100) NOT NULL, name VARCHAR(200) NOT NULL,
 kind ENUM('DAY_PASS','MEMBERSHIP') NOT NULL, duration_value SMALLINT UNSIGNED NOT NULL, duration_unit ENUM('DAY','MONTH') NOT NULL,
 access_windows SET('AM','PM','ALL_DAY') NOT NULL, list_price_vnd DECIMAL(15,0) NOT NULL, description VARCHAR(500),
 is_active BOOLEAN NOT NULL DEFAULT TRUE, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
 UNIQUE(branch_id,id), UNIQUE(branch_id,code), FOREIGN KEY(branch_id) REFERENCES branch(id),
 CHECK((kind='DAY_PASS' AND duration_unit='DAY' AND duration_value=1) OR
       (kind='MEMBERSHIP' AND duration_unit='MONTH' AND duration_value IN(1,3,6,12))),
 CHECK(list_price_vnd >= 0)
);
CREATE TABLE IF NOT EXISTS plan_service (
 branch_id BIGINT UNSIGNED NOT NULL, plan_id BIGINT UNSIGNED NOT NULL, service_id BIGINT UNSIGNED NOT NULL,
 PRIMARY KEY(plan_id,service_id), FOREIGN KEY(branch_id) REFERENCES branch(id),
 FOREIGN KEY(branch_id,plan_id) REFERENCES plan(branch_id,id), FOREIGN KEY(branch_id,service_id) REFERENCES service(branch_id,id)
);
CREATE TABLE IF NOT EXISTS membership (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED NOT NULL, member_id BIGINT UNSIGNED NOT NULL,
 plan_id BIGINT UNSIGNED NOT NULL, renewed_from_id BIGINT UNSIGNED, buyer_phone_key BINARY(32) NOT NULL,
 starts_at DATETIME(3) NOT NULL, ends_at DATETIME(3) NOT NULL, paid_at DATETIME(3) NOT NULL, paid_amount_vnd DECIMAL(15,0) NOT NULL,
 payment_method ENUM('CASH','TRANSFER','CARD') NOT NULL, voided_at DATETIME(3), void_reason VARCHAR(255),
 live_renewal_id BIGINT UNSIGNED GENERATED ALWAYS AS (IF(voided_at IS NULL,renewed_from_id,NULL)) STORED UNIQUE,
 upgraded_from_id BIGINT UNSIGNED, credit_amount_vnd DECIMAL(15,0) NOT NULL DEFAULT 0,
 superseded_at DATETIME(3),
 CONSTRAINT uq_membership_upgrade UNIQUE(upgraded_from_id),
 CONSTRAINT fk_membership_upgrade FOREIGN KEY(branch_id,upgraded_from_id) REFERENCES membership(branch_id,id),
 CONSTRAINT ck_membership_upgrade CHECK(
   (upgraded_from_id IS NULL AND credit_amount_vnd=0 OR upgraded_from_id IS NOT NULL AND credit_amount_vnd>=0)
   AND (upgraded_from_id IS NULL OR renewed_from_id IS NULL)),
 CONSTRAINT ck_membership_superseded CHECK(superseded_at IS NULL OR superseded_at>=starts_at AND superseded_at<ends_at),
 UNIQUE(branch_id,id), INDEX(branch_id,member_id,starts_at,ends_at), INDEX(branch_id,buyer_phone_key,paid_at),
 FOREIGN KEY(branch_id) REFERENCES branch(id), FOREIGN KEY(branch_id,member_id) REFERENCES member(branch_id,id),
 FOREIGN KEY(branch_id,plan_id) REFERENCES plan(branch_id,id), FOREIGN KEY(branch_id,renewed_from_id) REFERENCES membership(branch_id,id),
 CHECK(starts_at < ends_at AND paid_amount_vnd >= 0)
);
CREATE TABLE IF NOT EXISTS day_pass (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED NOT NULL, plan_id BIGINT UNSIGNED NOT NULL,
 guest_phone_key BINARY(32), nfc_uid VARCHAR(64) NOT NULL, visit_on DATE NOT NULL, paid_at DATETIME(3) NOT NULL,
 paid_amount_vnd DECIMAL(15,0) NOT NULL, payment_method ENUM('CASH','TRANSFER','CARD') NOT NULL, voided_at DATETIME(3), void_reason VARCHAR(255),
 UNIQUE(branch_id,id), INDEX(branch_id,nfc_uid,visit_on), INDEX(branch_id,guest_phone_key,paid_at),
 FOREIGN KEY(branch_id) REFERENCES branch(id), FOREIGN KEY(branch_id,plan_id) REFERENCES plan(branch_id,id), CHECK(paid_amount_vnd >= 0)
);
CREATE TABLE IF NOT EXISTS attendance (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED NOT NULL, membership_id BIGINT UNSIGNED, day_pass_id BIGINT UNSIGNED UNIQUE,
 staff_id BIGINT UNSIGNED, nfc_uid VARCHAR(64) NOT NULL, checked_in_at DATETIME(3) NOT NULL, checked_out_at DATETIME(3),
 open_nfc_uid VARCHAR(64) GENERATED ALWAYS AS (IF(checked_out_at IS NULL,nfc_uid,NULL)) STORED,
 UNIQUE(branch_id,open_nfc_uid), FOREIGN KEY(branch_id) REFERENCES branch(id),
 FOREIGN KEY(branch_id,membership_id) REFERENCES membership(branch_id,id), FOREIGN KEY(branch_id,day_pass_id) REFERENCES day_pass(branch_id,id),
 FOREIGN KEY(branch_id,staff_id) REFERENCES staff_account(branch_id,id),
 CHECK((membership_id IS NOT NULL)+(day_pass_id IS NOT NULL)+(staff_id IS NOT NULL)=1),
 CHECK(checked_out_at IS NULL OR checked_out_at >= checked_in_at)
);
CREATE TABLE IF NOT EXISTS equipment (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED NOT NULL, asset_code VARCHAR(100) NOT NULL,
 name VARCHAR(200) NOT NULL, model_name VARCHAR(200), status ENUM('ACTIVE','OUT_OF_SERVICE','IN_REPAIR','RETIRED') NOT NULL,
 unit_price_vnd DECIMAL(15,0) NOT NULL, purchased_on DATE, note VARCHAR(500), created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
 UNIQUE(branch_id,id), UNIQUE(branch_id,asset_code), FOREIGN KEY(branch_id) REFERENCES branch(id), CHECK(unit_price_vnd >= 0)
);
CREATE TABLE IF NOT EXISTS equipment_repair (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT UNSIGNED NOT NULL, equipment_id BIGINT UNSIGNED NOT NULL,
 started_at DATETIME(3) NOT NULL, finished_at DATETIME(3), cost_vnd DECIMAL(15,0), note VARCHAR(500),
 FOREIGN KEY(branch_id) REFERENCES branch(id), FOREIGN KEY(branch_id,equipment_id) REFERENCES equipment(branch_id,id),
 CHECK(finished_at IS NULL OR finished_at >= started_at), CHECK(cost_vnd IS NULL OR cost_vnd >= 0)
);
CREATE TABLE IF NOT EXISTS branch_month_cost (
 branch_id BIGINT UNSIGNED NOT NULL, period_month DATE NOT NULL, electricity_kwh DECIMAL(12,3) NOT NULL, electricity_rate_vnd DECIMAL(12,2) NOT NULL,
 water_m3 DECIMAL(12,3) NOT NULL, water_rate_vnd DECIMAL(12,2) NOT NULL, payroll_vnd DECIMAL(15,0) NOT NULL,
 other_operating_vnd DECIMAL(15,0) NOT NULL DEFAULT 0, note VARCHAR(500), updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
 PRIMARY KEY(branch_id,period_month), FOREIGN KEY(branch_id) REFERENCES branch(id), CHECK(DAY(period_month)=1),
 CHECK(electricity_kwh >= 0 AND electricity_rate_vnd >= 0 AND water_m3 >= 0 AND water_rate_vnd >= 0 AND payroll_vnd >= 0 AND other_operating_vnd >= 0)
);
CREATE TABLE IF NOT EXISTS payment_order (
 id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
 branch_id BIGINT UNSIGNED NOT NULL, member_id BIGINT UNSIGNED, plan_id BIGINT UNSIGNED NOT NULL,
 previous_membership_id BIGINT UNSIGNED,
 intent ENUM('PURCHASE','RENEW','UPGRADE','DAY_PASS') NOT NULL,
 payment_method ENUM('CASH','TRANSFER','CARD') NOT NULL, provider ENUM('CASH','BANK_QR','VNPAY') NOT NULL,
 request_key CHAR(36) NOT NULL UNIQUE, vnp_txn_ref VARCHAR(100) UNIQUE,
 amount_vnd DECIMAL(15,0) NOT NULL, credit_amount_vnd DECIMAL(15,0) NOT NULL DEFAULT 0,
 request_payload JSON NOT NULL, status VARCHAR(24) NOT NULL,
 provider_transaction_no VARCHAR(64), provider_response_code VARCHAR(8),
 membership_id BIGINT UNSIGNED UNIQUE, day_pass_id BIGINT UNSIGNED UNIQUE,
 created_at DATETIME(3) NOT NULL, expires_at DATETIME(3) NOT NULL, settled_at DATETIME(3),
 UNIQUE(provider,provider_transaction_no),
 INDEX(branch_id,member_id,status,expires_at), INDEX(branch_id,status,expires_at),
 FOREIGN KEY(branch_id) REFERENCES branch(id),
 FOREIGN KEY(branch_id,member_id) REFERENCES member(branch_id,id),
 FOREIGN KEY(branch_id,plan_id) REFERENCES plan(branch_id,id),
 FOREIGN KEY(branch_id,previous_membership_id) REFERENCES membership(branch_id,id),
 FOREIGN KEY(branch_id,membership_id) REFERENCES membership(branch_id,id),
 FOREIGN KEY(branch_id,day_pass_id) REFERENCES day_pass(branch_id,id),
 CHECK(amount_vnd>=0 AND credit_amount_vnd>=0 AND expires_at>created_at),
 CHECK(membership_id IS NULL OR day_pass_id IS NULL),
 CHECK(status IN('PENDING','SUCCEEDED','FAILED','CANCELLED','EXPIRED','REQUIRES_REVIEW')),
 CHECK((intent='DAY_PASS' AND member_id IS NULL AND previous_membership_id IS NULL)
       OR (intent='PURCHASE' AND member_id IS NOT NULL AND previous_membership_id IS NULL)
       OR (intent IN('RENEW','UPGRADE') AND member_id IS NOT NULL AND previous_membership_id IS NOT NULL)),
 CONSTRAINT ck_payment_provider CHECK((payment_method='CASH' AND provider='CASH' AND vnp_txn_ref IS NULL)
       OR (payment_method='TRANSFER' AND provider='BANK_QR' AND vnp_txn_ref IS NULL)
       OR (payment_method IN('TRANSFER','CARD') AND provider='VNPAY' AND vnp_txn_ref IS NOT NULL))
);
