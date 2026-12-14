-- V21：初始化图形验证码的默认 RESOURCE / SLIDER 素材。
-- 素材随仓库分发在 backend/data/verification/（LocalDataPathResolver 会解析
-- /files/verification/<name> 到 data/verification 或 data/uploads/verification）。
-- 使用 INSERT IGNORE，避免已有手工验证码资源的库因主键冲突升级失败。

INSERT IGNORE INTO `breeze_verification_source` (
  `id`, `create_by`, `create_time`, `delete_flag`, `update_by`, `update_time`, `name`, `resource`, `type`
) VALUES
  (900000000000000001, 'system', NOW(6), b'0', 'system', NOW(6), 'local-bg-1', '/files/verification/bg1.jpg', 'RESOURCE'),
  (900000000000000002, 'system', NOW(6), b'0', 'system', NOW(6), 'local-bg-2', '/files/verification/bg2.jpg', 'RESOURCE'),
  (900000000000000003, 'system', NOW(6), b'0', 'system', NOW(6), 'local-bg-3', '/files/verification/bg3.jpg', 'RESOURCE'),
  (900000000000000011, 'system', NOW(6), b'0', 'system', NOW(6), 'local-slider-1', '/files/verification/slider1.png', 'SLIDER'),
  (900000000000000012, 'system', NOW(6), b'0', 'system', NOW(6), 'local-slider-2', '/files/verification/slider2.png', 'SLIDER'),
  (900000000000000013, 'system', NOW(6), b'0', 'system', NOW(6), 'local-slider-3', '/files/verification/slider3.png', 'SLIDER');
