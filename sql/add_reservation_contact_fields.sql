-- 为预约表添加联系人和联系电话字段
ALTER TABLE t_reservation 
ADD COLUMN contact_person VARCHAR(50) DEFAULT NULL COMMENT '联系人' AFTER remark,
ADD COLUMN contact_phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话' AFTER contact_person;
